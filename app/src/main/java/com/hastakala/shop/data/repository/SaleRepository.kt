package com.hastakala.shop.data.repository

import androidx.lifecycle.LiveData
import androidx.room.withTransaction
import com.hastakala.shop.HastaKalaApp
import com.hastakala.shop.data.local.dao.ProductDao
import com.hastakala.shop.data.local.dao.SaleDao
import com.hastakala.shop.data.local.dao.SaleGroupResult
import com.hastakala.shop.data.local.dao.StockDao
import com.hastakala.shop.data.local.dao.UserDao
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.local.entity.Sale
import com.hastakala.shop.data.local.entity.Stock
import com.hastakala.shop.data.local.entity.User

import androidx.lifecycle.MediatorLiveData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import androidx.lifecycle.asLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap

class SaleRepository private constructor(
	private val productDao: ProductDao,
	private val saleDao: SaleDao,
	private val stockDao: StockDao,
    private val userDao: UserDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    // Reactive userId source
    private val _userId = MutableStateFlow(auth.currentUser?.uid)
    val userIdFlow = _userId.asStateFlow()
    val userId: String? get() = _userId.value ?: auth.currentUser?.uid ?: ""

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _userId.value = firebaseAuth.currentUser?.uid
        }
    }

    // Helper for LiveData transformations
    private fun <T> withUserId(block: (String) -> LiveData<T>): LiveData<T> {
        return _userId.asLiveData().switchMap { uid: String? ->
            val effectiveUid = uid ?: auth.currentUser?.uid
            if (effectiveUid != null) {
                block(effectiveUid)
            } else {
                MutableLiveData()
            }
        }
    }

    // USER PROFILE OPERATIONS
    fun getUser() = userDao.getUser(userId ?: "")
    fun getUserProfile(uid: String) = userDao.getUser(uid)
    suspend fun updateUserProfile(user: User) {
        userDao.insertUser(user)
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .collection("profile").document("current")
                .set(user).await()
        }
    }

	// PRODUCT OPERATIONS
	fun getAllProducts(): LiveData<List<Product>> = withUserId { uid -> productDao.getAllProducts(uid) }

	suspend fun getProductById(id: Long): Product? = productDao.getProductById(id, userId ?: "")

	suspend fun insertProduct(product: Product): Long {
        val pWithUser = product.copy(userId = userId ?: "")
        val id = productDao.insertProduct(pWithUser)
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .collection("products").document(id.toString())
                .set(pWithUser.copy(id = id)).await()
        }
        return id
    }

	suspend fun updateProduct(product: Product) {
        val pWithUser = if (product.userId.isBlank()) product.copy(userId = userId ?: "") else product
        productDao.updateProduct(pWithUser)
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .collection("products").document(pWithUser.id.toString())
                .set(pWithUser).await()
        }
    }

    suspend fun deleteProduct(product: Product) {
        productDao.deleteProduct(product)
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .collection("products").document(product.id.toString())
                .delete().await()
            
            // Also delete associated stocks in cloud
            val stocksSnapshot = firestore.collection("users").document(uid)
                .collection("stocks").whereEqualTo("productId", product.id).get().await()
            stocksSnapshot.forEach { it.reference.delete().await() }
        }
    }

	// SALE OPERATIONS
	fun getAllSales(): LiveData<List<Sale>> = withUserId { uid -> saleDao.getAllSales(uid) }

	suspend fun getSaleById(id: Long): Sale? = saleDao.getSaleById(id, userId ?: "")

	fun getSalesByDateRange(startDate: Long, endDate: Long): LiveData<List<Sale>> =
		withUserId { uid -> saleDao.getSalesByDateRange(uid, startDate, endDate) }

	fun getTotalIncomeByDateRange(startDate: Long, endDate: Long): LiveData<Double?> =
		withUserId { uid -> saleDao.getTotalIncomeByDateRange(uid, startDate, endDate) }

	fun getSalesCountByDateRange(startDate: Long, endDate: Long): LiveData<Int> =
		withUserId { uid -> saleDao.getSalesCountByDateRange(uid, startDate, endDate) }

	fun getSalesGroupedByColorAndProduct(startDate: Long, endDate: Long): LiveData<List<SaleGroupResult>> =
		withUserId { uid -> saleDao.getSalesGroupedByColorAndProduct(uid, startDate, endDate) }

	suspend fun insertSale(sale: Sale): Long {
        val sWithUser = sale.copy(userId = userId ?: "")
        return saleDao.insertSale(sWithUser)
    }

	suspend fun updateSale(sale: Sale) {
        val sWithUser = if (sale.userId.isBlank()) sale.copy(userId = userId ?: "") else sale
        saleDao.updateSale(sWithUser)
        userId?.let { uid ->
            firestore.collection("users").document(uid)
                .collection("sales").document(sWithUser.id.toString())
                .set(sWithUser).await()
        }
    }

	suspend fun deleteSale(sale: Sale) = saleDao.deleteSale(sale)

    suspend fun updateSalesCostForProduct(productId: Long, newCost: Double) = withContext(Dispatchers.IO) {
        val currentUid = userId ?: return@withContext
        val sales = saleDao.getAllSalesSync(currentUid).filter { it.productId == productId }
        sales.forEach { sale ->
            val updatedSale = sale.copy(
                costPriceAtSale = newCost,
                totalCost = sale.quantity * newCost,
                profit = sale.totalAmount - (sale.quantity * newCost)
            )
            updateSale(updatedSale)
        }
    }

	// STOCK OPERATIONS
	fun getAllStock(): LiveData<List<Stock>> = withUserId { uid -> stockDao.getAllStock(uid) }
    suspend fun getAllStockSync(): List<Stock> {
        val uid = userId ?: auth.currentUser?.uid ?: return emptyList()
        return stockDao.getAllStockSync(uid)
    }

	suspend fun getStockByProductAndColor(productId: Long, color: String): Stock? =
		stockDao.getStockByProductAndColor(userId ?: auth.currentUser?.uid ?: "", productId, color)

	fun getLowStockItems(): LiveData<List<Stock>> = withUserId { uid -> stockDao.getLowStockItems(uid) }

	fun getLowStockCount(): LiveData<Int> = withUserId { uid -> stockDao.getLowStockCount(uid) }

    suspend fun getLowStockCountSync(): Int = stockDao.getLowStockCountSync(userId ?: "")

	suspend fun insertStock(stock: Stock): Long {
        val uid = userId ?: auth.currentUser?.uid ?: "default"
        val sWithUser = stock.copy(userId = uid)
        val id = stockDao.insertStock(sWithUser)
        firestore.collection("users").document(uid)
            .collection("stocks").document(id.toString())
            .set(sWithUser.copy(id = id)).await()
        return id
    }

	suspend fun updateStock(stock: Stock) {
        val uid = userId ?: auth.currentUser?.uid ?: "default"
        val sWithUser = if (stock.userId.isBlank()) stock.copy(userId = uid) else stock
        stockDao.updateStock(sWithUser)
        firestore.collection("users").document(uid)
            .collection("stocks").document(sWithUser.id.toString())
            .set(sWithUser).await()
    }

    suspend fun deleteStock(stockId: Long) {
        val uid = userId ?: auth.currentUser?.uid ?: return
        val stock = stockDao.getStockById(stockId, uid)
        stock?.let {
            stockDao.deleteStock(it)
            firestore.collection("users").document(uid)
                .collection("stocks").document(it.id.toString())
                .delete().await()
        }
    }

	suspend fun decrementStock(productId: Long, color: String, quantity: Int) =
		stockDao.decrementStock(userId ?: "", productId, color, quantity)

	suspend fun updateThreshold(stockId: Long, newThreshold: Int) {
        val currentUid = userId ?: return
		stockDao.updateThreshold(currentUid, stockId, newThreshold)
        userId?.let { uid ->
            val stock = stockDao.getStockById(stockId, uid)
            stock?.let {
                firestore.collection("users").document(uid)
                    .collection("stocks").document(it.id.toString())
                    .set(it).await()
            }
        }
    }

    suspend fun saveSaleAndUpdateStock(sale: Sale) {
        val currentUid = userId ?: return
        HastaKalaApp.database.withTransaction {
            val sWithUser = sale.copy(userId = currentUid)
            val saleId = saleDao.insertSale(sWithUser)
            stockDao.decrementStock(currentUid, sWithUser.productId, sWithUser.color, sWithUser.quantity)
            
            // Sync to Firestore
            userId?.let { uid ->
                val saleRef = firestore.collection("users").document(uid)
                    .collection("sales").document(saleId.toString())
                saleRef.set(sWithUser.copy(id = saleId))
                
                // Also update stock in cloud
                val stock = stockDao.getStockByProductAndColor(uid, sWithUser.productId, sWithUser.color)
                stock?.let {
                    firestore.collection("users").document(uid)
                        .collection("stocks").document(it.id.toString())
                        .set(it)
                }
            }
        }
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        val currentUid = userId ?: return@withContext
        HastaKalaApp.database.withTransaction {
            saleDao.clearAllSales(currentUid)
            productDao.clearAllProducts(currentUid)
            stockDao.clearAllStocks(currentUid)
            userDao.clearAllUsers()
        }
    }

    suspend fun deleteUserCloudData() = withContext(Dispatchers.IO) {
        val uid = userId ?: return@withContext
        try {
            // Delete subcollections (Firestore client SDK doesn't support recursive delete easily, 
            // so we delete the ones we know)
            val collections = listOf("products", "sales", "stocks", "profile")
            collections.forEach { coll ->
                val docs = firestore.collection("users").document(uid).collection(coll).get().await()
                docs.forEach { it.reference.delete().await() }
            }
            // Delete user document
            firestore.collection("users").document(uid).delete().await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncAll() = withContext(Dispatchers.IO) {
        val uid = userId ?: return@withContext
        
        try {
            // 0. Sync Profile
            val profileSnapshot = firestore.collection("users").document(uid)
                .collection("profile").document("current").get().await()
            profileSnapshot.toObject(com.hastakala.shop.data.local.entity.User::class.java)?.let { userDao.insertUser(it) }

            // 1. Sync Products
            val productsSnapshot = firestore.collection("users").document(uid)
                .collection("products").get().await()
            val products = productsSnapshot.toObjects(Product::class.java)
            products.forEach { productDao.insertProduct(it) }

            // 2. Sync Sales
            val salesSnapshot = firestore.collection("users").document(uid)
                .collection("sales").get().await()
            val sales = salesSnapshot.toObjects(Sale::class.java)
            sales.forEach { saleDao.insertSale(it) }

            // 3. Sync Stocks
            val stocksSnapshot = firestore.collection("users").document(uid)
                .collection("stocks").get().await()
            val stocks = stocksSnapshot.toObjects(Stock::class.java)
            stocks.forEach { stockDao.insertStock(it) }
            
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

	companion object {
		@Volatile
		private var INSTANCE: SaleRepository? = null

		fun getInstance(
			productDao: ProductDao,
			saleDao: SaleDao,
			stockDao: StockDao,
            userDao: UserDao
		): SaleRepository {
			return INSTANCE ?: synchronized(this) {
				INSTANCE ?: SaleRepository(productDao, saleDao, stockDao, userDao).also { INSTANCE = it }
			}
		}
	}
}