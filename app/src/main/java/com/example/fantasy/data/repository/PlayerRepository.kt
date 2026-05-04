package com.example.fantasy.data.repository

import androidx.room.withTransaction
import com.example.fantasy.data.local.AppDatabase
import com.example.fantasy.data.local.MatchDao
import com.example.fantasy.data.local.MatchEntity
import com.example.fantasy.data.local.PlayerDao
import com.example.fantasy.data.local.PlayerEntity
import com.example.fantasy.data.local.PlayerEventDao
import com.example.fantasy.data.local.PlayerEventEntity
import com.example.fantasy.data.local.TeamDao
import com.example.fantasy.data.local.TeamEntity
import com.example.fantasy.data.local.UserDao
import com.example.fantasy.data.model.Player
import com.example.fantasy.data.remote.FixtureDto
import com.example.fantasy.data.remote.FixturePlayerTeamDto
import com.example.fantasy.data.remote.FootballApiService
import com.example.fantasy.data.remote.SquadPlayerDto
import com.example.fantasy.ui.viewmodel.TeamSlot
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class PlayerRepository @Inject constructor(
    private val footballApiService: FootballApiService,
    private val appDatabase: AppDatabase,
    private val playerDao: PlayerDao,
    private val matchDao: MatchDao,
    private val playerEventDao: PlayerEventDao,
    private val teamDao: TeamDao,
    private val userDao: UserDao,
    private val authRepository: AuthRepository
) {
    fun observeMarket(): Flow<List<Player>> =
        playerDao.observePlayers().map { players ->
            players.map { player -> player.toDomain() }
        }

    fun observeMatches(): Flow<List<MatchEntity>> = matchDao.observeMatches()

    fun observeSelectedTeam(): Flow<Map<TeamSlot, Player?>> =
        authRepository.activeUser.flatMapLatest { activeUser ->
            if (activeUser == null) {
                flowOf(TeamSlot.entries.associateWith { null as Player? })
            } else {
                teamDao.observeTeamPlayers(activeUser.id).map { teamPlayers ->
                    val baseTeam = TeamSlot.entries.associateWith { null as Player? }.toMutableMap()
                    teamPlayers.forEach { teamPlayer ->
                        val slot = TeamSlot.entries.firstOrNull { it.name == teamPlayer.slot } ?: return@forEach
                        baseTeam[slot] = Player(
                            id = teamPlayer.playerId,
                            name = teamPlayer.name,
                            position = teamPlayer.position,
                            team = teamPlayer.teamName
                        )
                    }
                    baseTeam.toMap()
                }
            }
        }

    suspend fun refreshMarket() {
        val market = TEAM_IDS.entries.flatMap { (teamName, teamId) ->
            fetchTeamPlayers(teamName, teamId)
        }

        playerDao.insertPlayers(market)
    }

    suspend fun refreshResults() {
        val matches = footballApiService.getFixtures(
            league = LEAGUE_ID,
            season = SEASON,
            last = 20
        ).response.mapNotNull { fixture -> fixture.toEntity() }

        if (matches.isEmpty()) {
            return
        }

        val currentMatchday = matches.maxOfOrNull(MatchEntity::matchday) ?: return
        val currentMatches = matches.filter { it.matchday == currentMatchday }
        val events = currentMatches.flatMap { match ->
            footballApiService.getFixturePlayers(match.matchId)
                .response
                .toPlayerEventEntities(match.matchId)
        }
        val previousPlayerIds = playerEventDao.getTrackedPlayerIds()

        appDatabase.withTransaction {
            playerEventDao.clearPlayerEvents()
            matchDao.clearMatches()
            matchDao.insertMatches(matches)
            upsertPlayerEvents(
                events = events,
                previousPlayerIds = previousPlayerIds
            )
        }
    }

    suspend fun saveTeam(team: Map<TeamSlot, Player?>) {
        val activeUser = authRepository.activeUser.value ?: return
        val entities = team.mapNotNull { (slot, player) ->
            player?.let {
                TeamEntity(
                    userId = activeUser.id,
                    playerId = it.id,
                    slot = slot.name
                )
            }
        }
        appDatabase.withTransaction {
            teamDao.clearTeam(activeUser.id)
            if (entities.isNotEmpty()) {
                teamDao.insertTeam(entities)
            }
            updateUserPoints(activeUser.id)
        }
    }

    suspend fun updateUserPoints(userId: Long) {
        val totalPoints = calculateUserPoints(userId)
        userDao.updateTotalPoints(userId, totalPoints)
    }

    suspend fun updateAllUserPoints() {
        val userIds = authRepository.getAllUsers().map { it.id }
        appDatabase.withTransaction {
            userIds.forEach { userId ->
                updateUserPoints(userId)
            }
        }
    }

    suspend fun calculateUserPoints(userId: Long): Int {
        val currentMatchday = matchDao.getCurrentMatchday() ?: return 0
        val team = teamDao.getTeam(userId)
        if (team.isEmpty()) {
            return 0
        }

        return playerEventDao.getPlayerEventsForPlayersAndMatchday(
            playerIds = team.map(TeamEntity::playerId),
            matchday = currentMatchday
        ).sumOf(::calculateEventPoints)
    }

    suspend fun calculateActiveUserPoints(): Int {
        val activeUserId = authRepository.activeUser.value?.id ?: return 0
        return calculateUserPoints(activeUserId)
    }

    private suspend fun fetchTeamPlayers(teamName: String, teamId: Int): List<PlayerEntity> {
        val players = fetchSquadPlayers(teamId)
        return buildFilteredTeam(teamName, players)
    }

    private suspend fun fetchSquadPlayers(teamId: Int): List<SquadPlayerDto> =
        footballApiService.getSquad(teamId)
            .response
            .firstOrNull()
            ?.players
            .orEmpty()
            .distinctBy { it.id }

    private fun buildFilteredTeam(
        teamName: String,
        players: List<SquadPlayerDto>
    ): List<PlayerEntity> {
        val grouped = players.groupBy { player ->
            normalizePositionOrNull(player.position) ?: PositionType.UNKNOWN
        }

        val market = mutableListOf<PlayerEntity>()
        market += grouped[PositionType.GOALKEEPER].orEmpty().take(1).map { it.toEntity(teamName, "POR") }
        market += grouped[PositionType.DEFENDER].orEmpty().take(4).mapIndexed { index, dto ->
            dto.toEntity(teamName, listOf("LI", "DFC", "DFC", "LD")[index])
        }
        market += grouped[PositionType.MIDFIELDER].orEmpty().take(3).mapIndexed { index, dto ->
            dto.toEntity(teamName, listOf("MC", "MCD", "MCO")[index])
        }
        market += grouped[PositionType.FORWARD].orEmpty().take(3).mapIndexed { index, dto ->
            dto.toEntity(teamName, listOf("EI", "DC", "ED")[index])
        }
        return market
    }

    private fun SquadPlayerDto.toEntity(teamName: String, position: String): PlayerEntity =
        PlayerEntity(
            id = id,
            name = name,
            position = position,
            teamName = teamName
        )

    private fun PlayerEntity.toDomain(): Player =
        Player(
            id = id,
            name = name,
            position = position,
            team = teamName
        )

    private fun FixtureDto.toEntity(): MatchEntity? {
        val matchId = fixture.id ?: return null
        return MatchEntity(
            matchId = matchId,
            homeTeam = teams.home.name.orEmpty(),
            awayTeam = teams.away.name.orEmpty(),
            homeGoals = goals.home ?: 0,
            awayGoals = goals.away ?: 0,
            matchday = league.round.extractMatchday()
        )
    }

    private fun List<FixturePlayerTeamDto>.toPlayerEventEntities(matchId: Int): List<PlayerEventEntity> =
        flatMap { team ->
            team.players.mapNotNull { playerStats ->
                val playerId = playerStats.player.id ?: return@mapNotNull null
                val stats = playerStats.statistics.firstOrNull() ?: return@mapNotNull null
                PlayerEventEntity(
                    eventId = matchId.toLong() * EVENT_MULTIPLIER + playerId,
                    playerId = playerId,
                    matchId = matchId,
                    goals = stats.goals.total ?: 0,
                    assists = stats.goals.assists ?: 0,
                    yellowCards = stats.cards?.yellow ?: 0,
                    redCards = stats.cards?.red ?: 0
                )
            }
        }

    private suspend fun upsertPlayerEvents(
        events: List<PlayerEventEntity>,
        previousPlayerIds: List<Int>
    ) {
        val affectedUserIds = mutableSetOf<Long>()
        if (previousPlayerIds.isNotEmpty()) {
            affectedUserIds += teamDao.getUserIdsByPlayerIds(previousPlayerIds)
        }

        if (events.isNotEmpty()) {
            playerEventDao.insertPlayerEvents(events)
            affectedUserIds += teamDao.getUserIdsByPlayerIds(events.map(PlayerEventEntity::playerId).distinct())
        }

        for (userId in affectedUserIds) {
            updateUserPoints(userId)
        }
    }

    private fun calculateEventPoints(event: PlayerEventEntity): Int =
        event.goals * GOAL_POINTS +
            event.assists * ASSIST_POINTS +
            event.yellowCards * YELLOW_CARD_POINTS +
            event.redCards * RED_CARD_POINTS

    private fun String?.extractMatchday(): Int =
        this?.substringAfterLast("-")
            ?.trim()
            ?.toIntOrNull()
            ?: 0

    private fun normalizePositionOrNull(position: String?): PositionType? {
        val normalized = position
            ?.trim()
            ?.lowercase()
            ?.replace(".", "")
            ?: return null

        return when {
            normalized in setOf("goalkeeper", "g", "por", "goalkeepers") -> PositionType.GOALKEEPER
            normalized in setOf("defender", "d", "def", "centre-back", "center-back", "full-back") -> PositionType.DEFENDER
            normalized in setOf("midfielder", "m", "mid", "midfield") -> PositionType.MIDFIELDER
            normalized in setOf("attacker", "f", "att", "forward", "striker", "winger") -> PositionType.FORWARD
            else -> null
        }
    }

    private enum class PositionType {
        GOALKEEPER,
        DEFENDER,
        MIDFIELDER,
        FORWARD,
        UNKNOWN
    }

    private companion object {
        const val LEAGUE_ID = 128
        const val SEASON = 2025
        const val GOAL_POINTS = 2
        const val ASSIST_POINTS = 1
        const val YELLOW_CARD_POINTS = -1
        const val RED_CARD_POINTS = -2
        const val EVENT_MULTIPLIER = 1_000_000L

        val TEAM_IDS = linkedMapOf(
            "San Lorenzo" to 460,
            "River Plate" to 435,
            "Boca Juniors" to 451,
            "Racing Club" to 436,
            "Independiente" to 453
        )
    }
}
