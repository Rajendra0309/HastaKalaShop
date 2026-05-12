package com.hastakala.shop

import android.app.Application
import com.hastakala.shop.data.local.database.HastaKalaDatabase
import com.hastakala.shop.data.repository.SaleRepository

class HastaKalaApp : Application() {

	companion object {
		lateinit var database: HastaKalaDatabase
		lateinit var repository: SaleRepository
	}

	override fun onCreate() {
		super.onCreate()
		database = HastaKalaDatabase.getInstance(this)
		repository = SaleRepository.getInstance(
			database.productDao(),
			database.saleDao(),
			database.stockDao(),
            database.userDao()
		)
	}
}