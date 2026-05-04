package com.example.fantasy.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Query("SELECT * FROM matches ORDER BY matchday DESC, matchId DESC")
    fun observeMatches(): Flow<List<MatchEntity>>

    @Query("SELECT MAX(matchday) FROM matches")
    suspend fun getCurrentMatchday(): Int?

    @Query("DELETE FROM matches")
    suspend fun clearMatches()
}
