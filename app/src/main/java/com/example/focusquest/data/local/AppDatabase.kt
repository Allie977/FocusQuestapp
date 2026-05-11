package com.example.focusquest.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.focusquest.data.local.dao.UserDao
import com.example.focusquest.data.local.dao.GameSessionDao
import com.example.focusquest.data.local.entities.UserProfileEntity
import com.example.focusquest.data.local.entities.GameSessionEntity

@Database(
    entities = [UserProfileEntity::class, GameSessionEntity::class],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun gameSessionDao(): GameSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "focusquest_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}