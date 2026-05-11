package com.example.focusquest.ui.viewmodels

import kotlinx.coroutines.tasks.await
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focusquest.FocusQuestApplication
import com.example.focusquest.data.local.entities.UserProfileEntity
import com.example.focusquest.data.remote.FirestoreRepository
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val gameSessionDao = (application as FocusQuestApplication).database.gameSessionDao()
    private val userDao        = (application as FocusQuestApplication).database.userDao()
    private val auth           = FirebaseAuth.getInstance()
    private val firestore      = FirestoreRepository()

    /**
     * Load profile + XP. Tries Room first. If not found, falls back to
     * Firestore and saves to Room for future offline use.
     */
    fun loadUserData(
        userId:   String,
        onResult: (name: String, hobby: String, grade: Int, xp: Int) -> Unit
    ) {
        viewModelScope.launch {
            var user = userDao.getUserById(userId)

            // Not in Room — try Firestore
            if (user == null) {
                val remote = firestore.loadProfile(userId)
                if (remote != null) {
                    userDao.createUser(remote)
                    user = remote

                    // Also restore game sessions from Firestore into Room
                    val remoteSessions = firestore.loadSessions(userId)
                    remoteSessions.forEach { session ->
                        try { gameSessionDao.createSession(session) } catch (e: Exception) { /* skip duplicates */ }
                    }
                }
            }

            if (user != null) {
                val sessions = gameSessionDao.getSessionsByUser(userId)
                val totalXp  = sessions.sumOf { it.xpEarned }
                onResult(user.name, user.hobby, user.grade, totalXp)
            }
        }
    }

    /** Update name, hobby and grade in both Room and Firestore */
    fun updateProfile(
        userId: String,
        name:   String,
        hobby:  String,
        grade:  Int
    ) {
        viewModelScope.launch {
            val existing = userDao.getUserById(userId)
            val updated  = if (existing != null) {
                existing.copy(name = name, hobby = hobby, grade = grade)
            } else {
                UserProfileEntity(userId = userId, name = name, hobby = hobby, grade = grade)
            }

            if (existing != null) {
                userDao.updateUser(updated)
            } else {
                userDao.createUser(updated)
            }

            // Sync to Firestore
            try {
                firestore.saveProfile(updated)
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firestore profile update failed: ${e.message}")
            }

            android.util.Log.d("FOCUSQUEST", "Profile updated: $name / $hobby")
        }
    }

    /**
     * Re-authenticates, then deletes everything from Room, Firestore,
     * and Firebase Auth.
     */
    fun deleteAccount(
        userId:   String,
        password: String,
        onDone:   () -> Unit,
        onError:  (String) -> Unit
    ) {
        viewModelScope.launch {
            val user  = auth.currentUser
            val email = user?.email

            if (user == null || email == null) {
                onError("No signed-in user found.")
                return@launch
            }

            // Step 1 — Re-authenticate
            try {
                val credential = EmailAuthProvider.getCredential(email, password)
                user.reauthenticate(credential).await()
            } catch (e: Exception) {
                onError("Incorrect password. Please try again.")
                return@launch
            }

            // Step 2 — Wipe Room
            gameSessionDao.deleteAllSessionsByUser(userId)
            userDao.deleteUser(userId)

            // Step 3 — Wipe Firestore
            try {
                firestore.deleteAllSessions(userId)
                firestore.deleteProfile(userId)
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firestore delete failed: ${e.message}")
            }

            // Step 4 — Delete Firebase Auth account
            try {
                user.delete().await()
                android.util.Log.d("FOCUSQUEST", "Firebase account deleted: $userId")
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firebase Auth delete failed: ${e.message}")
                auth.signOut()
            }

            onDone()
        }
    }

    /** Sign out */
    fun logout() {
        auth.signOut()
    }

    /** Load profile to pre-fill edit form */
    fun loadProfile(userId: String, onResult: (UserProfileEntity?) -> Unit) {
        viewModelScope.launch {
            var profile = userDao.getUserById(userId)
            if (profile == null) {
                // Try Firestore as fallback
                try {
                    profile = firestore.loadProfile(userId)
                    if (profile != null) userDao.createUser(profile)
                } catch (e: Exception) {
                    android.util.Log.d("FOCUSQUEST", "Firestore loadProfile failed: ${e.message}")
                }
            }
            onResult(profile)
        }
    }
}