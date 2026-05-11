package com.example.focusquest.data.local.dao


import androidx.room.*
import com.example.focusquest.data.local.entities.UserProfileEntity

@Dao
interface UserDao {
    @Insert
    suspend fun createUser(user: UserProfileEntity)

    @Query("SELECT * FROM user_profiles WHERE userId = :id")
    suspend fun getUserById(id: String): UserProfileEntity?

    @Update
    suspend fun updateUser(user: UserProfileEntity)

    @Query("DELETE FROM user_profiles WHERE userId = :id")
    suspend fun deleteUser(id: String)
}
