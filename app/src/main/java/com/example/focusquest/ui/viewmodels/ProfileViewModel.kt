package com.example.focusquest.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.focusquest.FocusQuestApplication
import com.example.focusquest.data.local.entities.UserProfileEntity
import com.example.focusquest.data.remote.FirestoreRepository
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao   = (application as FocusQuestApplication).database.userDao()
    private val firestore = FirestoreRepository()

    fun createProfile(userId: String, name: String, hobby: String, grade: Int) {
        viewModelScope.launch {
            val existing = userDao.getUserById(userId)
            val profile  = UserProfileEntity(
                userId     = userId,
                name       = name,
                hobby      = hobby,
                grade      = grade,
                totalXp    = 0,
                streakDays = 0
            )
            if (existing == null) {
                userDao.createUser(profile)
            } else {
                userDao.updateUser(profile)
            }

            // Save to Firestore
            try {
                firestore.saveProfile(profile)
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firestore createProfile failed: ${e.message}")
            }
        }
    }

    fun updateHobby(userId: String, hobby: String) {
        viewModelScope.launch {
            val user = userDao.getUserById(userId) ?: return@launch
            val updated = user.copy(hobby = hobby)
            userDao.updateUser(updated)

            // Sync to Firestore
            try {
                firestore.saveProfile(updated)
            } catch (e: Exception) {
                android.util.Log.d("FOCUSQUEST", "Firestore updateHobby failed: ${e.message}")
            }
        }
    }
}