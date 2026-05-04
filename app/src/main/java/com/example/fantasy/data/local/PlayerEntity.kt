package com.example.fantasy.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val position: String,
    val teamName: String
)
