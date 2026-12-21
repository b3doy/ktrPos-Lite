package com.ktrpos.lite.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.ktrpos.lite.AppConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class StoreProfile(
    val storeName: String = AppConfig.DEFAULT_STORE_NAME,
    val storeAddress: String = AppConfig.DEFAULT_STORE_ADDRESS,
    val storeWhatsapp: String = AppConfig.DEFAULT_STORE_WHATSAPP
)

class StorePreferences(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    private val _storeProfile = MutableStateFlow(loadCleanProfile())
    val storeProfile: StateFlow<StoreProfile> = _storeProfile.asStateFlow()

    private val _isProActive = MutableStateFlow(prefs.getBoolean(KEY_IS_PRO, false))
    val isProActive: StateFlow<Boolean> = _isProActive.asStateFlow()

    private fun loadCleanProfile(): StoreProfile {
        val rawName = prefs.getString(KEY_STORE_NAME, "").orEmpty().trim()
        val rawAddress = prefs.getString(KEY_STORE_ADDRESS, "").orEmpty().trim()
        val rawWhatsapp = prefs.getString(KEY_STORE_WHATSAPP, "").orEmpty().trim()

        val cleanedName = if (rawName.isBlank() || rawName.equals("Kedai Kopi Nusantara", ignoreCase = true)) {
            AppConfig.DEFAULT_STORE_NAME
        } else {
            rawName
        }
        val cleanedAddress = if (rawAddress.equals("Jl. Melati No. 12, Kota Anda", ignoreCase = true)) {
            ""
        } else {
            rawAddress
        }
        return StoreProfile(
            storeName = cleanedName,
            storeAddress = cleanedAddress,
            storeWhatsapp = rawWhatsapp
        )
    }

    fun updateStoreProfile(name: String, address: String, whatsapp: String = _storeProfile.value.storeWhatsapp) {
        val cleanName = name.trim().ifBlank { AppConfig.DEFAULT_STORE_NAME }
        val cleanAddress = address.trim()
        val cleanWhatsapp = whatsapp.trim()
        prefs.edit()
            .putString(KEY_STORE_NAME, cleanName)
            .putString(KEY_STORE_ADDRESS, cleanAddress)
            .putString(KEY_STORE_WHATSAPP, cleanWhatsapp)
            .apply()
        _storeProfile.value = StoreProfile(
            storeName = cleanName,
            storeAddress = cleanAddress,
            storeWhatsapp = cleanWhatsapp
        )
    }

    fun setProActive(active: Boolean, licenseKey: String = "") {
        prefs.edit()
            .putBoolean(KEY_IS_PRO, active)
            .putString(KEY_LICENSE_CODE, licenseKey)
            .apply()
        _isProActive.value = active
    }

    fun getSavedLicenseKey(): String = prefs.getString(KEY_LICENSE_CODE, "").orEmpty()

    companion object {
        private const val PREFS_NAME = "ktrpos_lite_prefs"
        private const val KEY_STORE_NAME = "store_name"
        private const val KEY_STORE_ADDRESS = "store_address"
        private const val KEY_STORE_WHATSAPP = "store_whatsapp"
        private const val KEY_IS_PRO = "is_pro_active"
        private const val KEY_LICENSE_CODE = "license_code"
    }
}
