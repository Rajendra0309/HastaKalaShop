package com.hastakala.shop.ui.stockalert

import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Stock
import kotlinx.coroutines.launch

class StockAlertViewModel : ViewModel() {
    private val repository by lazy { HastaKalaApp.repository }

    val selectedFilter = MutableLiveData<String>("All Stock")
    val allStock = repository.getAllStock()
    val lowStock = repository.getLowStockItems()
    val lowStockCount = repository.getLowStockCount()

    val stockItems = MediatorLiveData<List<Stock>>().apply {
        // Use postValue for initial set to ensure thread safety
        postValue(emptyList())
        addSource(selectedFilter) { updateItems() }
        addSource(allStock) { updateItems() }
        addSource(lowStock) { updateItems() }
    }

    private fun updateItems() {
        val filter = selectedFilter.value ?: "All Stock"
        val currentList = if (filter == "Low Stock") lowStock.value else allStock.value
        // Safe update using postValue if not on main thread
        stockItems.value = currentList ?: emptyList()
    }

    val showThresholdDialog = MutableLiveData<Boolean>(false)
    val selectedStockForThreshold = MutableLiveData<Stock?>(null)
    val currentThresholdValue = MutableLiveData<Int>(5)
    val currentStockValue = MutableLiveData<Int>(0)

    fun setFilter(filter: String) {
        selectedFilter.value = filter
    }

    fun showThresholdDialog(stock: Stock) {
        selectedStockForThreshold.value = stock
        currentThresholdValue.value = stock.minimumThreshold
        currentStockValue.value = stock.currentStock
        showThresholdDialog.value = true
    }

    fun dismissDialog() {
        showThresholdDialog.value = false
    }

    fun incrementThreshold() {
        val current = currentThresholdValue.value ?: 5
        if (current < 99) {
            currentThresholdValue.value = current + 1
        }
    }

    fun decrementThreshold() {
        val current = currentThresholdValue.value ?: 5
        if (current > 0) {
            currentThresholdValue.value = current - 1
        }
    }

    fun incrementStock() {
        val current = currentStockValue.value ?: 0
        if (current < 999) {
            currentStockValue.value = current + 1
        }
    }

    fun decrementStockValue() {
        val current = currentStockValue.value ?: 0
        if (current > 0) {
            currentStockValue.value = current - 1
        }
    }

    fun saveStockUpdate() {
        val stock = selectedStockForThreshold.value ?: return
        val newThreshold = currentThresholdValue.value ?: 5
        val newStock = currentStockValue.value ?: 0
        
        viewModelScope.launch {
            repository.updateStock(stock.copy(
                minimumThreshold = newThreshold,
                currentStock = newStock
            ))
            dismissDialog()
        }
    }

    suspend fun refresh() {
        repository.syncAll()
    }
}
