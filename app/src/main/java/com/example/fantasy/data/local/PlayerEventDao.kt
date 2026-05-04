package com.example.fantasy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
@Dao
interface PlayerEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerEvents(events: List<PlayerEventEntity>)

    @Query(
        """
        SELECT player_events.*
        FROM player_events
        INNER JOIN matches ON matches.matchId = player_events.matchId
        WHERE player_events.playerId IN (:playerIds) AND matches.matchday = :matchday
        """
    )
    suspend fun getPlayerEventsForPlayersAndMatchday(
        playerIds: List<Int>,
        matchday: Int
    ): List<PlayerEventEntity>

    @Query("SELECT DISTINCT playerId FROM player_events")
    suspend fun getTrackedPlayerIds(): List<Int>

    @Query("DELETE FROM player_events")
    suspend fun clearPlayerEvents()
}
