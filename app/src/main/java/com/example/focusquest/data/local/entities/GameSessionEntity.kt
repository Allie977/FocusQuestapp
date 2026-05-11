package com.example.focusquest.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_sessions")
data class GameSessionEntity(
    @PrimaryKey
    val sessionId: String,
    val userId: String,
    val subject: String,
    val topic: String,
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val xpEarned: Int = 0,
    val hobby: String = "Soccer",
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)