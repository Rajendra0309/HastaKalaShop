package com.hastakala.shop.data.local.database

import android.content.Context
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.hastakala.shop.data.local.entity.Product
import com.hastakala.shop.data.local.entity.Stock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class DatabaseSeeder(private val context: Context) : RoomDatabase.Callback() {

	override fun onCreate(db: SupportSQLiteDatabase) {
		super.onCreate(db)

		CoroutineScope(Dispatchers.IO).launch {
			val database = HastaKalaDatabase.getInstance(context)
			val productDao = database.productDao()
			val stockDao = database.stockDao()

			val colors = listOf("Red", "Blue", "Green", "Yellow", "Pink")

			val defaultProducts = listOf(
				Product(
					name = "Banana Fiber Bag",
					category = "Bag",
					iconEmoji = "👜",
					pricePerUnit = 250.0
				),
				Product(
					name = "Keychain",
					category = "Keychain",
					iconEmoji = "🔑",
					pricePerUnit = 50.0
				),
				Product(
					name = "Wallet",
					category = "Wallet",
					iconEmoji = "👛",
					pricePerUnit = 150.0
				),
				Product(
					name = "Bracelet",
					category = "Bracelet",
					iconEmoji = "📿",
					pricePerUnit = 80.0
				),
				Product(
					name = "Notebook Cover",
					category = "Notebook",
					iconEmoji = "📓",
					pricePerUnit = 120.0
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
		}
	}
}