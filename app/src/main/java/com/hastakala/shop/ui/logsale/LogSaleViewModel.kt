package com.hastakala.shop.ui.logsale

import androidx.lifecycle.*
import androidx.lifecycle.map
import androidx.lifecycle.switchMap
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.local.entity.Sale
import kotlinx.coroutines.launch

data class SaleVariation(
    val color: String = "",
    val quantity: Int = 1,
    val pricePerItem: Double = 0.0
)

class LogSaleViewModel : ViewModel() {

    private val repository = HastaKalaApp.repository

    val products: LiveData<List<Product>> = repository.getAllProducts()

    val selectedProduct = MutableLiveData<Product?>(null)
    
    private val _variations = MutableLiveData<List<SaleVariation>>(listOf(SaleVariation()))
    val variations: LiveData<List<SaleVariation>> = _variations

    val totalAmount = MediatorLiveData<Double>().apply {
        addSource(variations) { list ->
            value = list.sumOf { it.quantity * it.pricePerItem }
        }
    }

    val availableColors: LiveData<List<String>> = selectedProduct.switchMap { product ->
        if (product == null) {
            MutableLiveData(emptyList())
        } else {
            repository.getAllStock().map { stocks ->
                stocks.filter { it.productId == product.id }.map { it.color }
            }
        }
    }

    val customerName = MutableLiveData<String>("")
    val customerPhone = MutableLiveData<String>("")

    val saveSuccess = MutableLiveData<Boolean>(false)
    val errorMessage = MutableLiveData<String?>(null)
    val isSaving = MutableLiveData<Boolean>(false)
    private var currentSaleId: Long? = null

    fun loadSale(id: Long) {
        if (currentSaleId == id) return
        viewModelScope.launch {
            repository.getSaleById(id)?.let { sale ->
                currentSaleId = sale.id
                _variations.value = listOf(SaleVariation(sale.color, sale.quantity, sale.pricePerItem))
                customerName.value = sale.customerName ?: ""
                customerPhone.value = sale.customerPhone ?: ""
                // Find and select the product
                repository.getProductById(sale.productId)?.let { prod ->
                    selectedProduct.value = prod
                }
            }
        }
    }

    fun selectProduct(product: Product) {
        selectedProduct.value = product
        // Update all existing variations with the product price if they are 0
        val current = _variations.value ?: listOf(SaleVariation())
        _variations.value = current.map { it.copy(pricePerItem = product.pricePerUnit) }
    }

    fun addVariation() {
        val current = _variations.value ?: emptyList()
        val defaultPrice = selectedProduct.value?.pricePerUnit ?: 0.0
        _variations.value = current + SaleVariation(pricePerItem = defaultPrice)
    }

    fun removeVariation(index: Int) {
        val current = _variations.value ?: return
        if (current.size > 1) {
            _variations.value = current.filterIndexed { i, _ -> i != index }
        }
    }

    fun updateVariation(index: Int, variation: SaleVariation) {
        val current = _variations.value?.toMutableList() ?: return
        if (index in current.indices) {
            current[index] = variation
            _variations.value = current
        }
    }

    fun saveSale() {
        val product = selectedProduct.value
        val items = variations.value ?: emptyList()
        val cName = customerName.value?.takeIf { it.isNotBlank() }
        val cPhone = customerPhone.value?.takeIf { it.isNotBlank() }

        if (product == null) {
            errorMessage.value = "Please select a product"
            return
        }
        if (items.any { it.color.isBlank() }) {
            errorMessage.value = "Please select a color for all items"
            return
        }

        isSaving.value = true
        viewModelScope.launch {
            try {
                if (currentSaleId != null) {
                    // Update single sale (edit mode only supports first variation for now)
                    val item = items.first()
                    val existingSale = repository.getSaleById(currentSaleId!!)
                    if (existingSale != null) {
                        val updatedSale = existingSale.copy(
                            productId = product.id,
                            productName = product.name,
                            productEmoji = product.iconEmoji,
                            color = item.color,
                            quantity = item.quantity,
                            pricePerItem = item.pricePerItem,
                            costPriceAtSale = product.costPrice,
                            totalAmount = item.quantity * item.pricePerItem,
                            totalCost = item.quantity * product.costPrice,
                            profit = (item.quantity * item.pricePerItem) - (item.quantity * product.costPrice),
                            customerName = cName,
                            customerPhone = cPhone
                        )
                        repository.updateSale(updatedSale)
                    }
                } else {
                    // Insert multiple sales
                    items.forEach { item ->
                        val sale = Sale(
                            productId = product.id,
                            productName = product.name,
                            productEmoji = product.iconEmoji,
                            color = item.color,
                            quantity = item.quantity,
                            pricePerItem = item.pricePerItem,
                            costPriceAtSale = product.costPrice,
                            totalAmount = item.quantity * item.pricePerItem,
                            totalCost = item.quantity * product.costPrice,
                            profit = (item.quantity * item.pricePerItem) - (item.quantity * product.costPrice),
                            saleDate = System.currentTimeMillis(),
                            customerName = cName,
                            customerPhone = cPhone
                        )
                        repository.saveSaleAndUpdateStock(sale)
                    }
                }
                isSaving.value = false
                saveSuccess.value = true
            } catch (e: Exception) {
                isSaving.value = false
                errorMessage.value = "Error saving sale: ${e.message}"
            }
        }
    }
    
    fun clearError() {
        errorMessage.value = null
    }
}
