package com.example.focusquest.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focusquest.FocusQuestApplication
import com.example.focusquest.data.local.entities.GameSessionEntity
import com.example.focusquest.data.remote.FirestoreRepository
import kotlinx.coroutines.launch
import java.util.UUID

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val gameSessionDao = (application as FocusQuestApplication).database.gameSessionDao()
    private val firestore      = FirestoreRepository()

    fun saveGameResult(
        userId:         String,
        subject:        String,
        topic:          String,
        score:          Int,
        totalQuestions: Int,
        hobby:          String
    ) {
        viewModelScope.launch {
            val session = GameSessionEntity(
                sessionId      = UUID.randomUUID().toString(),
                userId         = userId,
                subject        = subject,
                topic          = topic,
                score          = score,
                totalQuestions = totalQuestions,
                xpEarned       = score * 50,
                hobby          = hobby,
                isCompleted    = true
            )

            // Save to Room
            gameSessionDao.createSession(session)

            // Save to Firestore
            try {
                firestore.saveSession(session)
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firestore session save failed: ${e.message}")
            }

            android.util.Log.d("FOCUSQUEST", "Game saved: $subject, Score: $score/$totalQuestions, XP: ${score * 50}")
        }
    }

    fun getTotalXp(userId: String, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val sessions = gameSessionDao.getSessionsByUser(userId)
            val totalXp  = sessions.sumOf { it.xpEarned }
            onResult(totalXp)
        }
    }
}