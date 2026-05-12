package com.hastakala.shop.ui.productmanagement

import androidx.lifecycle.*
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.repository.SaleRepository
import kotlinx.coroutines.launch

class ProductManagementViewModel : ViewModel() {
    private val repository: SaleRepository = HastaKalaApp.repository

    val allProducts = repository.getAllProducts()

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }
}
