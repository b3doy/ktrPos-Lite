package com.ktrpos.lite

import com.ktrpos.lite.data.remote.AppUpdateChecker
import com.ktrpos.lite.data.remote.AppUpdateState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `parseUpdateJson parses valid version payload with changelog`() {
        val json = """
            {
              "latestVersionCode": 2,
              "latestVersionName": "1.0.1",
              "minSupportedVersionCode": 1,
              "forceUpdate": false,
              "apkUrl": "https://b3doy.github.io/ktrpos-lite/ktrpos-lite-latest.apk",
              "releasePageUrl": "https://b3doy.github.io/ktrpos-lite/",
              "changelog": [
                "In-app update checker via GitHub Pages"
              ],
              "publishedAt": "2026-12-21"
            }
        """.trimIndent()

        val info = AppUpdateChecker.parseUpdateJson(json)
        assertNotNull(info)
        requireNotNull(info)
        assertEquals(2, info.latestVersionCode)
        assertEquals("1.0.1", info.latestVersionName)
        assertFalse(info.forceUpdate)
        assertEquals(1, info.changelog.size)
    }

    @Test
    fun `parseUpdateJson returns null on invalid json`() {
        assertNull(AppUpdateChecker.parseUpdateJson(""))
        assertNull(AppUpdateChecker.parseUpdateJson("invalid"))
        assertNull(AppUpdateChecker.parseUpdateJson("""{"latestVersionCode": 0}"""))
    }

    @Test
    fun `evaluateUpdate detects optional, mandatory, and up-to-date`() {
        val info = AppUpdateChecker.parseUpdateJson(
            """
            {
              "latestVersionCode": 3,
              "latestVersionName": "1.0.2",
              "minSupportedVersionCode": 2,
              "forceUpdate": false,
              "apkUrl": "https://b3doy.github.io/ktrpos-lite/ktrpos-lite-latest.apk"
            }
            """.trimIndent()
        )!!

        val optional = AppUpdateChecker.evaluateUpdate(info, 2, "1.0.1")
        assertTrue(optional is AppUpdateState.UpdateAvailable)
        assertFalse((optional as AppUpdateState.UpdateAvailable).isMandatory)

        val mandatory = AppUpdateChecker.evaluateUpdate(info, 1, "1.0.0")
        assertTrue(mandatory is AppUpdateState.UpdateAvailable)
        assertTrue((mandatory as AppUpdateState.UpdateAvailable).isMandatory)

        val upToDate = AppUpdateChecker.evaluateUpdate(info, 3, "1.0.2")
        assertTrue(upToDate is AppUpdateState.UpToDate)
    }
}
