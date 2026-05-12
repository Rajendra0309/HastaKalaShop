package com.hastakala.shop.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.hastakala.shop.data.local.dao.ProductDao
import com.hastakala.shop.data.local.dao.SaleDao
import com.hastakala.shop.data.local.dao.StockDao
import com.hastakala.shop.data.local.dao.UserDao
import com.hastakala.shop.data.local.entity.User
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.local.entity.Sale
import com.hastakala.shop.data.local.entity.Stock
import kotlinx.coroutines.launch

@Database(
	entities = [Product::class, Sale::class, Stock::class, User::class],
	version = 3,
	exportSchema = false
)
abstract class HastaKalaDatabase : RoomDatabase() {

	abstract fun productDao(): ProductDao

	abstract fun saleDao(): SaleDao

	abstract fun stockDao(): StockDao

    abstract fun userDao(): UserDao

	companion object {
		@Volatile
		private var INSTANCE: HastaKalaDatabase? = null

		fun getInstance(context: Context): HastaKalaDatabase {
			return INSTANCE ?: synchronized(this) {
				INSTANCE ?: run {
					// detect whether the database file exists already (to decide seeding)
					val dbFile = context.applicationContext.getDatabasePath(DATABASE_NAME)
					val isNewDatabase = !dbFile.exists()

					val db = Room.databaseBuilder(
						context.applicationContext,
						HastaKalaDatabase::class.java,
						DATABASE_NAME
					)
						.fallbackToDestructiveMigration()
						.build()

					INSTANCE = db

					if (isNewDatabase) {
						// seed data off the main thread after instance is assigned
						kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
							try {
								val productDao = db.productDao()
								val stockDao = db.stockDao()

								val colors = listOf("Red", "Blue", "Green", "Yellow", "Pink")

								val defaultProducts = listOf(
									Product(
										name = "Banana Fiber Bag",
										category = "Bag",
										iconEmoji = "👜",
										pricePerUnit = 250.0,
										costPrice = 120.0
									),
									Product(
										name = "Sandalwood Keychain",
										category = "Keychain",
										iconEmoji = "🔑",
										pricePerUnit = 50.0,
										costPrice = 15.0
									),
									Product(
										name = "Leather Wallet",
										category = "Wallet",
										iconEmoji = "👛",
										pricePerUnit = 150.0,
										costPrice = 65.0
									),
									Product(
										name = "Terracotta Bracelet",
										category = "Bracelet",
										iconEmoji = "📿",
										pricePerUnit = 80.0,
										costPrice = 30.0
									),
									Product(
										name = "Handmade Notebook",
										category = "Notebook",
										iconEmoji = "📓",
										pricePerUnit = 120.0,
										costPrice = 45.0
									)
								)

								defaultProducts.forEach { product ->
									val productId = productDao.insertProduct(product)
									colors.forEach { color ->
										stockDao.insertStock(
											Stock(
												productId = productId,
												productName = product.name,
												productEmoji = product.iconEmoji,
												color = color,
												currentStock = 10,
												minimumThreshold = 5
											)
										)
									}
								}
							} catch (t: Throwable) {
								// avoid crashing app if seeding fails; log to stdout
								t.printStackTrace()
							}
						}
					}

					db
				}
			}
		}

		private const val DATABASE_NAME = "hastakala_database"
	}
}