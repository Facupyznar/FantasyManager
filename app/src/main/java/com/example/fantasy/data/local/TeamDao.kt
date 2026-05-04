package com.example.fantasy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TeamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeam(team: List<TeamEntity>)

    @Query("SELECT * FROM team WHERE userId = :userId ORDER BY slot")
    fun observeTeam(userId: Long): Flow<List<TeamEntity>>

    @Query("SELECT * FROM team WHERE userId = :userId ORDER BY slot")
    suspend fun getTeam(userId: Long): List<TeamEntity>

    @Query("SELECT DISTINCT userId FROM team WHERE playerId IN (:playerIds)")
    suspend fun getUserIdsByPlayerIds(playerIds: List<Int>): List<Long>

    @Query(
        """
        SELECT team.slot AS slot, players.id AS playerId, players.name AS name, players.position AS position, players.teamName AS teamName
        FROM team
        INNER JOIN players ON players.id = team.playerId
        WHERE team.userId = :userId
        ORDER BY team.slot
        """
    )
    fun observeTeamPlayers(userId: Long): Flow<List<TeamPlayerEntity>>

    @Query("DELETE FROM team WHERE userId = :userId")
    suspend fun clearTeam(userId: Long)
}
