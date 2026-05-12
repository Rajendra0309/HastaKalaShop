package com.hastakala.shop.data.local.entity

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(
    tableName = "stock",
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
data class Stock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val productId: Long = 0L,
    val productName: String = "",
    val productEmoji: String = "",
    val color: String = "",
    val currentStock: Int = 10,
    val minimumThreshold: Int = 5,
    val userId: String = ""
) : Parcelable {
    @get:Ignore
    val isLowStock: Boolean
        get() = currentStock <= minimumThreshold
}