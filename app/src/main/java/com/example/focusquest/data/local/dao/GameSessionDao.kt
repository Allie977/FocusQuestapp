package com.example.focusquest.data.local.dao

import androidx.room.*
import com.example.focusquest.data.local.entities.GameSessionEntity

@Dao
interface GameSessionDao {

    @Insert
    suspend fun createSession(session: GameSessionEntity)

    @Query("SELECT * FROM game_sessions WHERE userId = :userId ORDER BY timestamp DESC")
    suspend fun getSessionsByUser(userId: String): List<GameSessionEntity>

    @Update
    suspend fun updateSession(session: GameSessionEntity)

    @Query("DELETE FROM game_sessions WHERE isCompleted = 1 AND timestamp < :before")
    suspend fun deleteOldSessions(before: Long)

    /** Wipe ALL sessions for a user — used when deleting account */
    @Query("DELETE FROM game_sessions WHERE userId = :userId")
    suspend fun deleteAllSessionsByUser(userId: String)
}