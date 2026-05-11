package com.example.focusquest

import android.app.Application
import com.example.focusquest.data.local.AppDatabase

class FocusQuestApplication : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
}