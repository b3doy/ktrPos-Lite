package com.ktrpos.lite

import com.ktrpos.lite.data.local.IngredientEntity
import com.ktrpos.lite.util.CurrencyFormatter
import com.ktrpos.lite.util.LicenseManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KtrPosLogicTest {

    @Test
    fun formatRupiah_usesIndonesianThousandSeparator() {
        assertEquals("Rp 15.000", CurrencyFormatter.formatRupiah(15000.0))
        assertEquals("Rp 1.250.000", CurrencyFormatter.formatRupiah(1250000.0))
        assertEquals("-Rp 5.000", CurrencyFormatter.formatRupiah(-5000.0))
        assertEquals("Rp 0", CurrencyFormatter.formatRupiah(0.0))
    }

    @Test
    fun ingredientCostPerBatch_calculatesAccurately() {
        val susu = IngredientEntity(
            name = "Susu UHT",
            purchasePrice = 20000.0,
            packageQuantity = 1000.0,
            unit = "ml",
            usedQuantity = 250.0
        )
        assertEquals(5000.0, susu.costPerBatch, 0.01)
    }

    @Test
    fun licenseManager_validatesSha256KeyMatchingDeviceId() {
        val deviceId = "KTR-1234ABCD"
        val validKey = LicenseManager.generateLicenseKeyForDeviceId(deviceId)
        assertEquals(8, validKey.length)
        assertTrue(LicenseManager.validateLicenseKey(deviceId, validKey))
        assertTrue(LicenseManager.validateLicenseKey(deviceId, validKey.lowercase()))
        assertFalse(LicenseManager.validateLicenseKey(deviceId, "WRONGKEY"))
        assertFalse(LicenseManager.validateLicenseKey("KTR-9999ZZZZ", validKey))
    }

    @Test
    fun marketplaceMarkupFormula_preservesNetProfit() {
        val normalPrice = 20000.0
        val feePercent = 20.0
        val markupPrice = normalPrice / (1.0 - (feePercent / 100.0))
        assertEquals(25000.0, markupPrice, 0.01)
        val afterFee = markupPrice * (1.0 - feePercent / 100.0)
        assertEquals(normalPrice, afterFee, 0.01)
    }

    @Test
    fun roundToNearest500_roundsCleanlyForCashTransactions() {
        assertEquals(20000.0, com.ktrpos.lite.ui.screens.roundToNearest500(20032.0), 0.01)
        assertEquals(20500.0, com.ktrpos.lite.ui.screens.roundToNearest500(20260.0), 0.01)
        assertEquals(0.0, com.ktrpos.lite.ui.screens.roundToNearest500(0.0), 0.01)
    }

    @Test
    fun calculateEffectiveMarginPercent_handlesProfitAndLoss() {
        assertEquals(60.0, com.ktrpos.lite.ui.screens.calculateEffectiveMarginPercent(16000.0, 10000.0), 0.01)
        assertEquals(-20.0, com.ktrpos.lite.ui.screens.calculateEffectiveMarginPercent(8000.0, 10000.0), 0.01)
        assertEquals(0.0, com.ktrpos.lite.ui.screens.calculateEffectiveMarginPercent(10000.0, 0.0), 0.01)
    }

    @Test
    fun timeBasedIngredientCost_calculatesLaborAndGasAccurately() {
        val tenagaKerja = IngredientEntity(
            name = "Ongkos Jahit",
            purchasePrice = 15000.0,
            packageQuantity = 1.0,
            unit = "jam",
            usedQuantity = 1.5
        )
        val gasElpiji = IngredientEntity(
            name = "Gas Elpiji",
            purchasePrice = 22000.0,
            packageQuantity = 600.0,
            unit = "menit",
            usedQuantity = 30.0
        )
        assertEquals(22500.0, tenagaKerja.costPerBatch, 0.01)
        assertEquals(1100.0, gasElpiji.costPerBatch, 0.01)
    }
}
