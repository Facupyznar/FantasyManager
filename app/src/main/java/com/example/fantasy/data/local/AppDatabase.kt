package com.example.fantasy.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        PlayerEntity::class,
        MatchEntity::class,
        PlayerEventEntity::class,
        TeamEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun playerDao(): PlayerDao
    abstract fun matchDao(): MatchDao
    abstract fun playerEventDao(): PlayerEventDao
    abstract fun teamDao(): TeamDao
}
