package com.hastakala.shop.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class User(
    @PrimaryKey
    val id: String = "", // Firebase UID
    val fullName: String = "",
    val email: String = "",
    val gender: String = "", // Male, Female, Other
    val dob: Long = 0L,
    val phoneNumber: String = "",
    val address: String = ""
)
