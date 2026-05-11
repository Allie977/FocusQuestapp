package com.example.focusquest.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focusquest.FocusQuestApplication
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val db = (application as FocusQuestApplication).database
    private val userDao = db.userDao()
    private val gameSessionDao = db.gameSessionDao()

    fun loadDashboard(
        userId: String,
        onResult: (Int, Int, List<String>, Map<String, Int>) -> Unit
    ) {
        viewModelScope.launch {
            val user = userDao.getUserById(userId)
            val sessions = gameSessionDao.getSessionsByUser(userId)

            val totalXp = sessions.sumOf { it.xpEarned }
            val streakDays = user?.streakDays ?: 0

            // Calculate badges
            val badges = mutableListOf<String>()
            if (sessions.isNotEmpty()) badges.add("🎮 First Game")
            if (streakDays >= 3) badges.add("🔥 3-Day Streak")
            if (streakDays >= 5) badges.add("🔥🔥 5-Day Streak")
            if (sessions.any { it.score == it.totalQuestions }) badges.add("💯 Perfect Round")
            if (sessions.size >= 10) badges.add("📚 Scholar")

            // Calculate subject mastery
            val subjectMap = sessions.groupBy { it.subject }
            val mastery = subjectMap.mapValues { (_, sessions) ->
                val totalCorrect = sessions.sumOf { it.score }
                val totalQuestions = sessions.sumOf { it.totalQuestions }
                if (totalQuestions > 0) (totalCorrect * 100) / totalQuestions else 0
            }

            onResult(totalXp, streakDays, badges, mastery)
        }
    }
}