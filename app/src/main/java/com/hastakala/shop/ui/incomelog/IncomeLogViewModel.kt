package com.hastakala.shop.ui.incomelog

import android.content.Context
import android.content.Intent
import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Sale
import com.hastakala.shop.data.repository.SaleRepository
import com.hastakala.shop.utils.DateUtils
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class IncomeLogViewModel : ViewModel() {

    private val repository: SaleRepository = HastaKalaApp.repository

    val selectedFilter = MutableLiveData<String>("This Week")

    val sales: LiveData<List<Sale>> = selectedFilter.switchMap { filter ->
        val (start, end) = when (filter) {
            "This Week" -> getWeekStart() to Long.MAX_VALUE
            "This Month" -> getMonthStart() to Long.MAX_VALUE
            else -> getWeekStart() to Long.MAX_VALUE
        }
        repository.getSalesByDateRange(start, end)
    }

    val totalIncome: LiveData<Double> = sales.map { list ->
        list.sumOf { it.totalAmount }
    }

    val totalSalesCount: LiveData<Int> = sales.map { it.size }

    fun setFilter(filter: String) {
        selectedFilter.value = filter
    }

    fun refresh() {
        viewModelScope.launch {
            repository.syncAll()
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            repository.deleteSale(sale)
        }
    }

    fun shareSummary(context: Context) {
        val incomeStr = formatIndianRupees(totalIncome.value ?: 0.0)
        val count = totalSalesCount.value ?: 0
        val filter = selectedFilter.value ?: "This Week"
        
        val shareText = "My Hasta-Kala Shop earned $incomeStr this $filter! $count sales logged. 🎉 #HastaKalaShop"
        
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share Income Summary"))
    }

    fun formatIndianRupees(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
        format.maximumFractionDigits = 0
        return format.format(amount)
    }

    fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    private fun getWeekStart(): Long = DateUtils.startOfWeek()
    private fun getMonthStart(): Long = DateUtils.startOfMonth()
}
