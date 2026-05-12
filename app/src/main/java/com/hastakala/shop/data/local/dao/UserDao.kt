package com.hastakala.shop.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.hastakala.shop.data.local.entity.User

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    @Query("SELECT * FROM user_profile WHERE id = :uid LIMIT 1")
    fun getUser(uid: String): LiveData<User?>

    @Query("SELECT * FROM user_profile WHERE id = :uid LIMIT 1")
    suspend fun getUserSync(uid: String): User?

    @Query("DELETE FROM user_profile")
    suspend fun clearAllUsers()
}
