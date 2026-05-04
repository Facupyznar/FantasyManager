package com.example.fantasy.data.local

import androidx.room.Embedded
import androidx.room.Relation

data class UserWithTeam(
    @Embedded val user: UserEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val team: List<TeamEntity>
)
