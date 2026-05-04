package com.example.fantasy.di

import android.content.Context
import androidx.room.Room
import com.example.fantasy.data.local.AppDatabase
import com.example.fantasy.data.local.MatchDao
import com.example.fantasy.data.local.PlayerDao
import com.example.fantasy.data.local.PlayerEventDao
import com.example.fantasy.data.local.TeamDao
import com.example.fantasy.data.local.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fantasy_database"
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideTeamDao(
        appDatabase: AppDatabase
    ): TeamDao = appDatabase.teamDao()

    @Provides
    @Singleton
    fun provideUserDao(
        appDatabase: AppDatabase
    ): UserDao = appDatabase.userDao()

    @Provides
    @Singleton
    fun providePlayerDao(
        appDatabase: AppDatabase
    ): PlayerDao = appDatabase.playerDao()

    @Provides
    @Singleton
    fun provideMatchDao(
        appDatabase: AppDatabase
    ): MatchDao = appDatabase.matchDao()

    @Provides
    @Singleton
    fun providePlayerEventDao(
        appDatabase: AppDatabase
    ): PlayerEventDao = appDatabase.playerEventDao()
}
