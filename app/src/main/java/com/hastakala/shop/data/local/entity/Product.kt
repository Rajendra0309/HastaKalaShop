package com.hastakala.shop.data.local.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String = "",
    val category: String = "",
    val iconEmoji: String = "",
    val pricePerUnit: Double = 0.0,
    val costPrice: Double = 0.0,
    val userId: String = ""
) : Parcelable
