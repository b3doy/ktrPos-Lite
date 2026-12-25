package com.ktrpos.lite.data.remote

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object SupabaseSync {
    private const val TAG = "SupabaseSync"
    private const val SUPABASE_URL = "https://gpfsoqoisujzpgsctohk.supabase.co"
    private val supabaseAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY

    private fun requireAnonKey(): String {
        val key = supabaseAnonKey.trim()
        if (key.isBlank()) {
            throw IllegalStateException("SUPABASE_ANON_KEY belum dikonfigurasi di BuildConfig.")
        }
        return key
    }

    private fun verifySuccessResponse(conn: HttpURLConnection, action: String) {
        val code = conn.responseCode
        if (code !in 200..299) {
            val errorBody = runCatching {
                conn.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            }.getOrDefault("")
            Log.e(TAG, "$action gagal (HTTP $code): $errorBody")
            throw IOException("Supabase $action HTTP $code: $errorBody")
        }
    }

    suspend fun upsertProduct(
        storeSlug: String,
        posProductId: Long,
        name: String,
        price: Double,
        stock: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = requireAnonKey()
            val url = URL("$SUPABASE_URL/rest/v1/products?on_conflict=store_slug,pos_product_id")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Prefer", "resolution=merge-duplicates")
            }

            try {
                val body = JSONObject().apply {
                    put("store_slug", storeSlug)
                    put("pos_product_id", posProductId)
                    put("name", name)
                    put("price", price.toInt())
                    put("stock", stock)
                    put("status", if (stock > 0) "Ready Stock" else "Pre-Order 3-5 hari")
                }.toString()

                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                verifySuccessResponse(conn, "upsertProduct")
            } finally {
                conn.disconnect()
            }
        }
    }

    suspend fun updateStock(
        storeSlug: String,
        posProductId: Long,
        newStock: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = requireAnonKey()
            val encodedSlug = URLEncoder.encode(storeSlug, Charsets.UTF_8.name())
            val url = URL("$SUPABASE_URL/rest/v1/products?store_slug=eq.$encodedSlug&pos_product_id=eq.$posProductId")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "PATCH"
                doOutput = true
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Content-Type", "application/json")
            }

            try {
                val body = JSONObject().apply {
                    put("stock", newStock)
                    put("status", if (newStock > 0) "Ready Stock" else "Pre-Order 3-5 hari")
                }.toString()

                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                verifySuccessResponse(conn, "updateStock")
            } finally {
                conn.disconnect()
            }
        }
    }
}
