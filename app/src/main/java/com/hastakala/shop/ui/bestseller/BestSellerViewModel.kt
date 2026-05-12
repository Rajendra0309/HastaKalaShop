package com.hastakala.shop.ui.bestseller

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.*
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.dao.SaleGroupResult
import com.hastakala.shop.data.repository.SaleRepository
import com.hastakala.shop.utils.DateUtils

class BestSellerViewModel : ViewModel() {

    private val repository: SaleRepository = HastaKalaApp.repository

    val selectedFilter = MutableLiveData<String>("This Week")

    // Reacts to selectedFilter changes
    val salesGrouped: LiveData<List<SaleGroupResult>> = selectedFilter.switchMap { filter ->
        val (start, end) = when (filter) {
            "This Week" -> DateUtils.startOfWeek() to Long.MAX_VALUE
            "This Month" -> DateUtils.startOfMonth() to Long.MAX_VALUE
            "All Time" -> 0L to Long.MAX_VALUE
            else -> DateUtils.startOfWeek() to Long.MAX_VALUE
        }
        repository.getSalesGroupedByColorAndProduct(start, end)
    }

    // Comparison Logic: Month-over-Month
    val monthlyComparison: LiveData<ComparisonResult> = repository.getAllSales().map { allSales ->
        val now = System.currentTimeMillis()
        val currentMonthStart = DateUtils.startOfMonth()
        val prevMonthStart = DateUtils.startOfPreviousMonth()
        
        val currentMonthTotal = allSales.filter { it.saleDate >= currentMonthStart && it.saleDate <= now }.sumOf { it.totalAmount }
        val prevMonthTotal = allSales.filter { it.saleDate >= prevMonthStart && it.saleDate < currentMonthStart }.sumOf { it.totalAmount }
        
        val isFirstMonth = prevMonthTotal == 0.0 && currentMonthTotal > 0
        val percentage = if (prevMonthTotal > 0) {
            ((currentMonthTotal - prevMonthTotal) / prevMonthTotal * 100).toInt()
        } else {
            0
        }
        
        ComparisonResult(
            currentTotal = currentMonthTotal,
            prevTotal = prevMonthTotal,
            percentageChange = percentage,
            isIncrease = currentMonthTotal >= prevMonthTotal,
            isFirstMonth = isFirstMonth
        )
    }

    val topRanked: LiveData<List<SaleGroupResult>> = salesGrouped.map { list ->
        list.sortedByDescending { it.totalQuantity }.take(3)
    }

    val totalSalesCount: LiveData<Int> = salesGrouped.map { list ->
        list.sumOf { it.totalQuantity }
    }

    fun setFilter(filter: String) {
        selectedFilter.value = filter
    }

    fun getColorForName(colorName: String): Color {
        return when (colorName.lowercase().trim()) {
            "red" -> Color(0xFFE53935)
            "blue" -> Color(0xFF1E88E5)
            "green" -> Color(0xFF43A047)
            "yellow" -> Color(0xFFFBC02D)
            "orange" -> Color(0xFFFB8C00)
            "purple" -> Color(0xFF8E24AA)
            "pink" -> Color(0xFFF06292)
            "brown" -> Color(0xFF795548)
            "teal" -> Color(0xFF00ACC1)
            "white" -> Color(0xFFEEEEEE)
            "black" -> Color(0xFF212121)
            else -> Color(0xFFBDBDBD)
        }
    }

    private fun getWeekStart(): Long = DateUtils.startOfWeek()
    private fun getMonthStart(): Long = DateUtils.startOfMonth()
}

data class ComparisonResult(
    val currentTotal: Double,
    val prevTotal: Double,
    val percentageChange: Int,
    val isIncrease: Boolean,
    val isFirstMonth: Boolean = false
)
