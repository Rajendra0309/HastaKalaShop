package com.hastakala.shop.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.hastakala.shop.data.local.entity.Stock

@Dao
interface StockDao {

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertStock(stock: Stock): Long

    @Query("SELECT * FROM stock WHERE id = :id AND userId = :userId")
    suspend fun getStockById(id: Long, userId: String): Stock?

    @Update
    suspend fun updateStock(stock: Stock)

    @Delete
    suspend fun deleteStock(stock: Stock)

    @Query("SELECT * FROM stock WHERE userId = :userId ORDER BY productName ASC")
    fun getAllStock(userId: String): LiveData<List<Stock>>

    @Query("SELECT * FROM stock WHERE userId = :userId")
    suspend fun getAllStockSync(userId: String): List<Stock>

    @Query("SELECT * FROM stock WHERE userId = :userId AND productId = :productId AND color = :color LIMIT 1")
    suspend fun getStockByProductAndColor(userId: String, productId: Long, color: String): Stock?

    @Query("SELECT * FROM stock WHERE userId = :userId AND currentStock <= minimumThreshold ORDER BY currentStock ASC")
    fun getLowStockItems(userId: String): LiveData<List<Stock>>

    @Query("SELECT COUNT(*) FROM stock WHERE userId = :userId AND currentStock <= minimumThreshold")
    fun getLowStockCount(userId: String): LiveData<Int>

    @Query("SELECT COUNT(*) FROM stock WHERE userId = :userId AND currentStock <= minimumThreshold")
    suspend fun getLowStockCountSync(userId: String): Int

    @Query("UPDATE stock SET currentStock = currentStock - :quantity WHERE userId = :userId AND productId = :productId AND color = :color")
    suspend fun decrementStock(userId: String, productId: Long, color: String, quantity: Int)

    @Query("UPDATE stock SET minimumThreshold = :newThreshold WHERE userId = :userId AND id = :stockId")
    suspend fun updateThreshold(userId: String, stockId: Long, newThreshold: Int)

    @Query("DELETE FROM stock WHERE userId = :userId")
    suspend fun clearAllStocks(userId: String)
}