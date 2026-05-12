package com.hastakala.shop.ui.addproduct

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.local.entity.Stock
import com.hastakala.shop.data.repository.SaleRepository
import kotlinx.coroutines.launch

class AddProductViewModel : ViewModel() {

    private val repository: SaleRepository = HastaKalaApp.repository

    val saveSuccess = MutableLiveData(false)
    val errorMessage = MutableLiveData<String?>()

    val defaultColors = listOf("Red", "Blue", "Green", "Yellow", "Pink",
        "Orange", "Purple", "Brown", "Teal", "White")

    private var editingProductId: Long? = null
    val editingProduct = MutableLiveData<Product?>()
    val editingStocks = MutableLiveData<List<Stock>>()
    val isLoading = MutableLiveData(false)

    fun loadProduct(id: Long) {
        if (id == 0L) return
        editingProductId = id
        isLoading.value = true
        viewModelScope.launch {
            // Wait for userId if it's currently empty (transient state)
            var currentUid = repository.userId
            var attempts = 0
            while ((currentUid == null || currentUid.isBlank()) && attempts < 15) {
                kotlinx.coroutines.delay(100)
                currentUid = repository.userId
                attempts++
            }

            val product = repository.getProductById(id)
            if (product != null) {
                editingProduct.value = product
                // Load associated stocks directly for this product
                val stocks = repository.getAllStockSync().filter { it.productId == id }
                editingStocks.value = stocks
            }
            isLoading.value = false
        }
    }

    fun saveProduct(
        name: String,
        category: String,
        priceText: String,
        costText: String,
        iconEmoji: String,
        colorStocks: List<ColorStock>
    ) {
        if (name.isBlank()) { errorMessage.value = "Product name is required"; return }
        if (category.isBlank()) { errorMessage.value = "Category is required"; return }
        val price = priceText.toDoubleOrNull()
        if (price == null || price < 0) { errorMessage.value = "Enter a valid price"; return }
        val cost = costText.toDoubleOrNull() ?: 0.0

        viewModelScope.launch {
            if (editingProductId != null) {
                // Update existing product
                val existing = repository.getProductById(editingProductId!!)
                if (existing != null) {
                    val updated = existing.copy(
                        name = name.trim(),
                        category = category.trim(),
                        iconEmoji = iconEmoji.ifBlank { existing.iconEmoji },
                        pricePerUnit = price,
                        costPrice = cost
                    )
                    repository.updateProduct(updated)
                    repository.updateSalesCostForProduct(updated.id, cost)
                    
                    // 1. Get current stocks for this product
                    val currentStocks = repository.getAllStockSync().filter { it.productId == updated.id }
                    val newColors = colorStocks.map { it.color }
                    
                    // 2. Delete stocks for colors no longer in the list
                    currentStocks.forEach { oldStock ->
                        if (oldStock.color !in newColors) {
                            repository.deleteStock(oldStock.id)
                        }
                    }

                    // 3. Update/Add stock entries for selected colors
                    colorStocks.forEach { cs ->
                        val existingStock = currentStocks.find { it.color == cs.color }
                        if (existingStock != null) {
                            repository.updateStock(existingStock.copy(
                                currentStock = cs.stock,
                                minimumThreshold = cs.threshold
                            ))
                        } else {
                            repository.insertStock(Stock(
                                productId = updated.id,
                                productName = updated.name,
                                productEmoji = updated.iconEmoji,
                                color = cs.color,
                                currentStock = cs.stock,
                                minimumThreshold = cs.threshold
                            ))
                        }
                    }
                }
            } else {
                // Create new product
                val product = Product(
                    name = name.trim(),
                    category = category.trim(),
                    iconEmoji = iconEmoji.ifBlank { "🎨" },
                    pricePerUnit = price,
                    costPrice = cost
                )
                val productId = repository.insertProduct(product)

                // Seed stock entries only for selected colors
                colorStocks.forEach { cs ->
                    repository.insertStock(
                        Stock(
                            productId   = productId,
                            productName = product.name,
                            productEmoji = product.iconEmoji,
                            color       = cs.color,
                            currentStock = cs.stock,
                            minimumThreshold = cs.threshold
                        )
                    )
                }
            }
            saveSuccess.value = true
        }
    }
    fun reset() {
        saveSuccess.value  = false
        errorMessage.value = null
    }
}

data class ColorStock(
    val color: String,
    val stock: Int,
    val threshold: Int
)
