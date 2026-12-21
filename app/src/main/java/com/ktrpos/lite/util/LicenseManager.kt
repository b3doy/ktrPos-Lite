package com.ktrpos.lite.util

import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import com.ktrpos.lite.AppConfig
import java.security.MessageDigest
import java.util.Locale

object LicenseManager {

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context): String {
        val rawAndroidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        )?.takeIf { it.isNotBlank() } ?: "KTRPOS_FALLBACK_DEVICE"

        val hash = sha256Hex(rawAndroidId).take(8).uppercase(Locale.US)
        return "KTR-$hash"
    }

    fun generateLicenseKeyForDeviceId(deviceId: String): String {
        val normalizedId = deviceId.trim().uppercase(Locale.US)
        val payload = normalizedId + AppConfig.LICENSE_SALT
        return sha256Hex(payload).take(8).uppercase(Locale.US)
    }

    fun validateLicenseKey(deviceId: String, inputKey: String): Boolean {
        val cleanedInput = inputKey.trim().uppercase(Locale.US).replace("-", "").replace(" ", "")
        if (cleanedInput.length != 8) return false
        val expected = generateLicenseKeyForDeviceId(deviceId)
        return cleanedInput == expected
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02X".format(Locale.US, it) }
    }
}
