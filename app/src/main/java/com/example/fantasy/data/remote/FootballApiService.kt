package com.example.fantasy.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

data class ApiFootballResponse<T>(
    val response: List<T>,
    val paging: PagingDto? = null
)

data class ApiFootballEnvelope<T>(
    val response: List<T>
)

data class PagingDto(
    val current: Int = 1,
    val total: Int = 1
)

data class PlayerResponseDto(
    val player: PlayerDto,
    val statistics: List<PlayerStatisticsDto>
)

data class PlayerDto(
    val id: Int,
    val name: String
)

data class TeamDto(
    val id: Int,
    val name: String
)

data class FixtureValueDto(
    val id: Int?
)

data class FixtureGoalsDto(
    val home: Int?,
    val away: Int?
)

data class FixtureTeamSideDto(
    val id: Int?,
    val name: String?
)

data class FixtureTeamsDto(
    val home: FixtureTeamSideDto,
    val away: FixtureTeamSideDto
)

data class FixtureLeagueDto(
    val round: String?
)

data class FixtureDto(
    val fixture: FixtureValueDto,
    val league: FixtureLeagueDto,
    val teams: FixtureTeamsDto,
    val goals: FixtureGoalsDto
)

data class FixturePlayerGoalsDto(
    val total: Int?,
    val assists: Int?
)

data class FixturePlayerCardsDto(
    val yellow: Int?,
    val red: Int?
)

data class FixturePlayerStatisticsDto(
    val goals: FixturePlayerGoalsDto,
    val cards: FixturePlayerCardsDto?
)

data class FixturePlayerDto(
    val id: Int?
)

data class FixturePlayerStatsDto(
    val player: FixturePlayerDto,
    val statistics: List<FixturePlayerStatisticsDto>
)

data class FixturePlayerTeamDto(
    val team: TeamDto,
    val players: List<FixturePlayerStatsDto>
)

data class PlayerStatisticsDto(
    val team: TeamDto,
    val games: PlayerGamesDto
)

data class PlayerGamesDto(
    val position: String?
)

data class SquadResponseDto(
    val team: TeamDto,
    val players: List<SquadPlayerDto>
)

data class SquadPlayerDto(
    val id: Int,
    val name: String,
    val position: String?,
    val photo: String? = null
)

interface FootballApiService {
    @GET("players")
    suspend fun getPlayers(
        @Query("league") league: Int,
        @Query("season") season: Int,
        @Query("team") team: Int,
        @Query("page") page: Int = 1
    ): ApiFootballResponse<PlayerResponseDto>

    @GET("players/squads")
    suspend fun getSquad(
        @Query("team") team: Int
    ): ApiFootballEnvelope<SquadResponseDto>

    @GET("players/squads")
    suspend fun getPlayersByTeam(
        @Query("team") teamId: Int
    ): ApiFootballEnvelope<SquadResponseDto>

    @GET("fixtures")
    suspend fun getFixtures(
        @Query("league") league: Int,
        @Query("season") season: Int,
        @Query("last") last: Int
    ): ApiFootballEnvelope<FixtureDto>

    @GET("fixtures/players")
    suspend fun getFixturePlayers(
        @Query("fixture") fixtureId: Int
    ): ApiFootballEnvelope<FixturePlayerTeamDto>
}
