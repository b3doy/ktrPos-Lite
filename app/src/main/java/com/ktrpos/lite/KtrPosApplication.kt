package com.ktrpos.lite

import android.app.Application
import com.ktrpos.lite.data.local.KtrPosLiteDatabase
import com.ktrpos.lite.data.prefs.StorePreferences
import com.ktrpos.lite.data.repository.KtrPosRepository

class KtrPosApplication : Application() {
    val database: KtrPosLiteDatabase by lazy { KtrPosLiteDatabase.getInstance(this) }
    val storePreferences: StorePreferences by lazy { StorePreferences(this) }
    val repository: KtrPosRepository by lazy {
        KtrPosRepository(
            productDao = database.productDao(),
            masterIngredientDao = database.masterIngredientDao(),
            transactionDao = database.transactionDao(),
            storePreferences = storePreferences
        )
    }
}
