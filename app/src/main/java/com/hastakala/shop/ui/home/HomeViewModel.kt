package com.hastakala.shop.ui.home

import android.util.Log
import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.dao.SaleGroupResult
import com.hastakala.shop.utils.DateUtils
import java.util.Calendar

class HomeViewModel : ViewModel() {

    private val TAG = "HomeViewModel"
    private val repository = HastaKalaApp.repository

    val userProfile = repository.getUser()

    val todayIncome: LiveData<Double> = repository.getTotalIncomeByDateRange(
        DateUtils.startOfDay(), Long.MAX_VALUE
    ).map { it ?: 0.0 }

    val todaySalesCount: LiveData<Int> = repository.getSalesCountByDateRange(
        DateUtils.startOfDay(), Long.MAX_VALUE
    )

    val weekIncome: LiveData<Double> = repository.getTotalIncomeByDateRange(
        DateUtils.startOfWeek(), Long.MAX_VALUE
    ).map { it ?: 0.0 }

    val weekSalesCount: LiveData<Int> = repository.getSalesCountByDateRange(
        DateUtils.startOfWeek(), Long.MAX_VALUE
    )

    val bestSellers: LiveData<List<SaleGroupResult>> = repository.getSalesGroupedByColorAndProduct(
        DateUtils.startOfWeek(), Long.MAX_VALUE
    )

    val salesGrouped: LiveData<List<SaleGroupResult>> = repository.getSalesGroupedByColorAndProduct(
        0L, Long.MAX_VALUE
    )

    val topSellers: LiveData<List<SaleGroupResult>> = salesGrouped.map { list ->
        list.sortedByDescending { it.totalQuantity }.take(3)
    }

    init {
        Log.d(TAG, "HomeViewModel init")
    }

    fun getTodayStart(): Long = DateUtils.startOfDay()
    
    fun getTodayEnd(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        return cal.timeInMillis
    }

    fun getWeekStart(): Long = DateUtils.startOfWeek()
}
