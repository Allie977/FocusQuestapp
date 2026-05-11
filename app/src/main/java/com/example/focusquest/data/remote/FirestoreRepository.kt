package com.example.focusquest.data.remote

import com.example.focusquest.data.local.entities.GameSessionEntity
import com.example.focusquest.data.local.entities.UserProfileEntity
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()

    // ── Collections ───────────────────────────────────────────────────────────
    private fun userDoc(userId: String)    = db.collection("users").document(userId)
    private fun sessionsCol(userId: String) = userDoc(userId).collection("game_sessions")

    // ── Profile ───────────────────────────────────────────────────────────────

    suspend fun saveProfile(profile: UserProfileEntity) {
        val data = mapOf(
            "userId"     to profile.userId,
            "name"       to profile.name,
            "hobby"      to profile.hobby,
            "grade"      to profile.grade,
            "totalXp"    to profile.totalXp,
            "streakDays" to profile.streakDays
        )
        userDoc(profile.userId).set(data).await()
    }

    suspend fun loadProfile(userId: String): UserProfileEntity? {
        val snap = userDoc(userId).get().await()
        if (!snap.exists()) return null
        return UserProfileEntity(
            userId     = snap.getString("userId")    ?: userId,
            name       = snap.getString("name")      ?: "",
            hobby      = snap.getString("hobby")     ?: "Soccer",
            grade      = (snap.getLong("grade")      ?: 1L).toInt(),
            totalXp    = (snap.getLong("totalXp")    ?: 0L).toInt(),
            streakDays = (snap.getLong("streakDays") ?: 0L).toInt()
        )
    }

    suspend fun deleteProfile(userId: String) {
        userDoc(userId).delete().await()
    }

    // ── Game Sessions ─────────────────────────────────────────────────────────

    suspend fun saveSession(session: GameSessionEntity) {
        val data = mapOf(
            "sessionId"      to session.sessionId,
            "userId"         to session.userId,
            "subject"        to session.subject,
            "topic"          to session.topic,
            "score"          to session.score,
            "totalQuestions" to session.totalQuestions,
            "xpEarned"       to session.xpEarned,
            "hobby"          to session.hobby,
            "isCompleted"    to session.isCompleted,
            "timestamp"      to session.timestamp
        )
        sessionsCol(session.userId).document(session.sessionId).set(data).await()
    }

    suspend fun loadSessions(userId: String): List<GameSessionEntity> {
        val snap = sessionsCol(userId).get().await()
        return snap.documents.mapNotNull { doc ->
            try {
                GameSessionEntity(
                    sessionId      = doc.getString("sessionId")      ?: doc.id,
                    userId         = doc.getString("userId")         ?: userId,
                    subject        = doc.getString("subject")        ?: "",
                    topic          = doc.getString("topic")          ?: "",
                    score          = (doc.getLong("score")           ?: 0L).toInt(),
                    totalQuestions = (doc.getLong("totalQuestions")  ?: 0L).toInt(),
                    xpEarned       = (doc.getLong("xpEarned")       ?: 0L).toInt(),
                    hobby          = doc.getString("hobby")          ?: "Soccer",
                    isCompleted    = doc.getBoolean("isCompleted")   ?: false,
                    timestamp      = doc.getLong("timestamp")        ?: 0L
                )
            } catch (e: Exception) {
                null
            }
        }
    }

    suspend fun deleteAllSessions(userId: String) {
        val snap = sessionsCol(userId).get().await()
        snap.documents.forEach { it.reference.delete().await() }
    }
}
