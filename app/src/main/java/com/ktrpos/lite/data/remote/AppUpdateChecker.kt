package com.ktrpos.lite.data.remote

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val minSupportedVersionCode: Int = 1,
    val forceUpdate: Boolean = false,
    val apkUrl: String,
    val releasePageUrl: String,
    val changelog: List<String> = emptyList(),
    val publishedAt: String? = null
)

sealed class AppUpdateState {
    data object Idle : AppUpdateState()
    data object Checking : AppUpdateState()
    data class UpToDate(
        val currentVersionName: String,
        val currentVersionCode: Int
    ) : AppUpdateState()

    data class UpdateAvailable(
        val info: AppUpdateInfo,
        val isMandatory: Boolean
    ) : AppUpdateState()

    data class Error(val message: String) : AppUpdateState()
}

class AppUpdateChecker(
    private val updateJsonUrl: String = DEFAULT_UPDATE_JSON_URL,
    private val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    private val currentVersionName: String = BuildConfig.VERSION_NAME
) {
    suspend fun checkForUpdate(): AppUpdateState = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL(updateJsonUrl)
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 10000
                useCaches = false
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Accept", "application/json")
            }

            val statusCode = connection.responseCode
            if (statusCode !in 200..299) {
                return@withContext AppUpdateState.Error(
                    "Gagal memeriksa pembaruan (HTTP $statusCode)."
                )
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val info = parseUpdateJson(body)
                ?: return@withContext AppUpdateState.Error(
                    "Format informasi pembaruan tidak valid."
                )

            evaluateUpdate(
                info = info,
                currentVersionCode = currentVersionCode,
                currentVersionName = currentVersionName
            )
        } catch (_: IOException) {
            AppUpdateState.Error("Tidak dapat terhubung ke server pembaruan.")
        } catch (e: Exception) {
            AppUpdateState.Error(e.message ?: "Gagal memeriksa pembaruan.")
        } finally {
            connection?.disconnect()
        }
    }

    companion object {
        const val DEFAULT_UPDATE_JSON_URL =
            "https://b3doy.github.io/ktrpos-lite/version.json"
        const val DEFAULT_RELEASE_PAGE_URL =
            "https://b3doy.github.io/ktrpos-lite/"

        fun parseUpdateJson(rawJson: String): AppUpdateInfo? {
            if (rawJson.isBlank()) return null
            val root = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
            val latestCode = root.optInt("latestVersionCode", 0)
            val latestName = root.optString("latestVersionName").trim()
            val apkUrl = root.optString("apkUrl").trim()
            val releasePageUrl = root.optString("releasePageUrl").trim()
                .ifEmpty { DEFAULT_RELEASE_PAGE_URL }

            if (latestCode <= 0 || latestName.isEmpty() || apkUrl.isEmpty()) {
                return null
            }

            val minSupported = root.optInt("minSupportedVersionCode", 1).coerceAtLeast(1)
            val forceUpdate = root.optBoolean("forceUpdate", false)
            val publishedAt = root.optString("publishedAt").trim().takeIf { it.isNotEmpty() }

            val changelogArray = root.optJSONArray("changelog")
            val changelog = buildList {
                if (changelogArray != null) {
                    for (i in 0 until changelogArray.length()) {
                        val item = changelogArray.optString(i).trim()
                        if (item.isNotEmpty()) add(item)
                    }
                }
            }

            return AppUpdateInfo(
                latestVersionCode = latestCode,
                latestVersionName = latestName,
                minSupportedVersionCode = minSupported,
                forceUpdate = forceUpdate,
                apkUrl = apkUrl,
                releasePageUrl = releasePageUrl,
                changelog = changelog,
                publishedAt = publishedAt
            )
        }

        fun evaluateUpdate(
            info: AppUpdateInfo,
            currentVersionCode: Int,
            currentVersionName: String
        ): AppUpdateState {
            return if (info.latestVersionCode > currentVersionCode) {
                val isMandatory = info.forceUpdate ||
                    currentVersionCode < info.minSupportedVersionCode
                AppUpdateState.UpdateAvailable(
                    info = info,
                    isMandatory = isMandatory
                )
            } else {
                AppUpdateState.UpToDate(
                    currentVersionName = currentVersionName,
                    currentVersionCode = currentVersionCode
                )
            }
        }
    }
}
