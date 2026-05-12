package com.hastakala.shop.data.local.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "sales",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class Sale(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val productId: Long = 0L,
    val productName: String = "",
    val productEmoji: String = "",
    val color: String = "",
    val quantity: Int = 0,
    val pricePerItem: Double = 0.0,
    val costPriceAtSale: Double = 0.0,
    val totalAmount: Double = quantity * pricePerItem,
    val totalCost: Double = quantity * costPriceAtSale,
    val profit: Double = totalAmount - totalCost,
    val saleDate: Long = System.currentTimeMillis(),
    val customerName: String? = null,
    val customerPhone: String? = null,
    val userId: String = ""
) : Parcelable
