package com.example.focusquest.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey
    val userId: String,
    val name: String,
    val hobby: String,       // "Soccer", "Cooking", "Music"
    val grade: Int,
    val totalXp: Int = 0,
    val streakDays: Int = 0
)