package com.hastakala.shop.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hastakala.shop.data.local.entity.Sale

data class SaleGroupResult(
    val productName: String,
    val productEmoji: String,
    val color: String,
    val totalQuantity: Int
)

@Dao
interface SaleDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertSale(sale: Sale): Long

    @Update
    suspend fun updateSale(sale: Sale)

    @Delete
    suspend fun deleteSale(sale: Sale)

    @Query("SELECT * FROM sales WHERE userId = :userId ORDER BY saleDate DESC")
    fun getAllSales(userId: String): LiveData<List<Sale>>

    @Query("SELECT * FROM sales WHERE userId = :userId")
    suspend fun getAllSalesSync(userId: String): List<Sale>

    @Query("SELECT * FROM sales WHERE id = :saleId AND userId = :userId LIMIT 1")
    suspend fun getSaleById(saleId: Long, userId: String): Sale?

    @Query("SELECT * FROM sales WHERE userId = :userId AND saleDate BETWEEN :startDate AND :endDate ORDER BY saleDate DESC")
    fun getSalesByDateRange(userId: String, startDate: Long, endDate: Long): LiveData<List<Sale>>

    @Query("SELECT SUM(totalAmount) FROM sales WHERE userId = :userId AND saleDate BETWEEN :startDate AND :endDate")
    fun getTotalIncomeByDateRange(userId: String, startDate: Long, endDate: Long): LiveData<Double?>

    @Query("SELECT COUNT(*) FROM sales WHERE userId = :userId AND saleDate BETWEEN :startDate AND :endDate")
    fun getSalesCountByDateRange(userId: String, startDate: Long, endDate: Long): LiveData<Int>

    @Query(
        """
        SELECT productName, productEmoji, color, SUM(quantity) AS totalQuantity
        FROM sales
        WHERE userId = :userId AND saleDate BETWEEN :startDate AND :endDate
        GROUP BY productName, productEmoji, color
        ORDER BY productName ASC, color ASC
        """
    )
    fun getSalesGroupedByColorAndProduct(userId: String, startDate: Long, endDate: Long): LiveData<List<SaleGroupResult>>

    @Query("DELETE FROM sales WHERE userId = :userId")
    suspend fun clearAllSales(userId: String)
}