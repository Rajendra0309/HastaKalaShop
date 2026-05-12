package com.hastakala.shop.ui.saledetail

import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Sale
import kotlinx.coroutines.launch

class SaleDetailViewModel : ViewModel() {
    private val repository = HastaKalaApp.repository

    val sale = MutableLiveData<Sale?>()
    val showDeleteDialog = MutableLiveData(false)
    val isDeleting = MutableLiveData(false)

    fun loadSale(saleId: Long) {
        viewModelScope.launch {
            sale.postValue(repository.getSaleById(saleId))
        }
    }

    fun showDeleteConfirmation() {
        showDeleteDialog.value = true
    }

    fun dismissDialog() {
        showDeleteDialog.value = false
    }

    fun deleteSale(onSuccess: () -> Unit) {
        val currentSale = sale.value ?: return
        viewModelScope.launch {
            isDeleting.value = true
            repository.deleteSale(currentSale)
            isDeleting.value = false
            dismissDialog()
            onSuccess()
        }
    }
}
