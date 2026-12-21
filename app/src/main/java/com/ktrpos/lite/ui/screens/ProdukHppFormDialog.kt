package com.ktrpos.lite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ktrpos.lite.data.local.IngredientEntity
import com.ktrpos.lite.data.local.MasterIngredientEntity
import com.ktrpos.lite.data.local.ProductEntity
import com.ktrpos.lite.data.local.ProductWithIngredients
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald700
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Emerald900
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.util.CurrencyFormatter
import java.util.Locale
import kotlin.math.round
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private class IngredientDraft(
    id: Long = 0L,
    name: String = "",
    purchasePrice: String = "",
    packageQuantity: String = "",
    unit: String = "gram",
    usedQuantity: String = ""
) {
    val draftId: Long = id
    var name by mutableStateOf(name)
    var purchasePrice by mutableStateOf(purchasePrice)
    var packageQuantity by mutableStateOf(packageQuantity)
    var unit by mutableStateOf(unit)
    var usedQuantity by mutableStateOf(usedQuantity)

    val costPerBatch: Double
        get() {
            val price = CurrencyFormatter.parseDoubleSafe(purchasePrice)
            val pkgQty = CurrencyFormatter.parseDecimalInput(packageQuantity)
            val used = CurrencyFormatter.parseDecimalInput(usedQuantity)
            return if (pkgQty > 0.0) (used / pkgQty) * price else 0.0
        }
}

private val INGREDIENT_UNITS = listOf("gram", "ml", "pcs", "meter", "menit", "jam")

private enum class PricingInputMode(val label: String) {
    SLIDER("Slider Persentase (%)"),
    MANUAL("Input Manual (Rp)")
}

internal fun roundToNearest500(value: Double): Double {
    if (value <= 0.0) return 0.0
    return round(value / 500.0) * 500.0
}

internal fun calculateEffectiveMarginPercent(sellingPrice: Double, hppPerUnit: Double): Double {
    if (hppPerUnit <= 0.0) return 0.0
    return ((sellingPrice - hppPerUnit) / hppPerUnit) * 100.0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukHppFormDialog(
    initial: ProductWithIngredients?,
    masterIngredients: List<MasterIngredientEntity>,
    onDeleteMasterIngredient: (MasterIngredientEntity) -> Unit,
    onDismiss: () -> Unit,
    onSave: (ProductEntity, List<IngredientEntity>) -> Unit
) {
    var showMasterPicker by remember { mutableStateOf(false) }
    val existingProduct = initial?.product
    var name by remember { mutableStateOf(existingProduct?.name.orEmpty()) }
    var currentStock by remember { mutableStateOf((existingProduct?.currentStock ?: 10).toString()) }
    var minStockAlert by remember { mutableStateOf((existingProduct?.minStockAlert ?: 5).toString()) }
    var batchYield by remember { mutableStateOf((existingProduct?.batchYield ?: 10).toString()) }
    var packagingCost by remember {
        mutableStateOf(
            if (existingProduct != null) existingProduct.packagingCostPerUnit.roundToLong().toString()
            else "1000"
        )
    }
    var operationalCost by remember {
        mutableStateOf(
            if (existingProduct != null) existingProduct.operationalCostPerBatch.roundToLong().toString()
            else "5000"
        )
    }
    var pricingMode by remember { mutableStateOf(PricingInputMode.SLIDER) }
    var roundTo500 by remember { mutableStateOf(true) }
    var targetMarginPercent by remember {
        mutableDoubleStateOf(existingProduct?.targetMarginPercent ?: 60.0)
    }
    var manualPriceInput by remember {
        mutableStateOf(
            if (existingProduct != null && existingProduct.sellingPrice > 0.0) {
                existingProduct.sellingPrice.roundToLong().toString()
            } else {
                ""
            }
        )
    }
    var marketplaceFeePercent by remember {
        mutableDoubleStateOf(existingProduct?.marketplaceFeePercent ?: 20.0)
    }
    var useMarkupAsSellingPrice by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf<String?>(null) }

    val ingredients = remember {
        mutableStateListOf<IngredientDraft>().apply {
            val existingList = initial?.ingredients.orEmpty()
            if (existingList.isNotEmpty()) {
                existingList.forEachIndexed { idx, ing ->
                    add(
                        IngredientDraft(
                            id = idx.toLong() + 1L,
                            name = ing.name,
                            purchasePrice = ing.purchasePrice.roundToLong().toString(),
                            packageQuantity = CurrencyFormatter.formatDecimalClean(ing.packageQuantity),
                            unit = ing.unit,
                            usedQuantity = CurrencyFormatter.formatDecimalClean(ing.usedQuantity)
                        )
                    )
                }
            } else {
                add(IngredientDraft(id = 1L, unit = "gram"))
            }
        }
    }
    var nextIngredientId by remember { mutableStateOf((ingredients.size + 2).toLong()) }

    val parsedYield = (batchYield.toIntOrNull() ?: 1).coerceAtLeast(1)
    val parsedPackaging = CurrencyFormatter.parseDoubleSafe(packagingCost)
    val parsedOperational = CurrencyFormatter.parseDoubleSafe(operationalCost)
    val ingredientsTotalCost = ingredients.sumOf { it.costPerBatch }
    val totalModalPerBatch = ingredientsTotalCost + parsedOperational + (parsedPackaging * parsedYield)
    val hppPerUnit = ((ingredientsTotalCost + parsedOperational) / parsedYield) + parsedPackaging
    val rawSliderNormalPrice = hppPerUnit * (1.0 + targetMarginPercent / 100.0)
    val sliderNormalPrice = if (roundTo500) roundToNearest500(rawSliderNormalPrice) else rawSliderNormalPrice
    val parsedManualPrice = manualPriceInput.toDoubleOrNull() ?: 0.0
    val normalPrice = if (pricingMode == PricingInputMode.SLIDER) sliderNormalPrice else parsedManualPrice
    val estimatedUnitProfit = normalPrice - hppPerUnit
    val effectiveMarginPercent = calculateEffectiveMarginPercent(normalPrice, hppPerUnit)
    val isLossPrice = (pricingMode == PricingInputMode.MANUAL && manualPriceInput.isNotBlank() && estimatedUnitProfit < 0.0) ||
        (pricingMode == PricingInputMode.SLIDER && normalPrice > 0.0 && estimatedUnitProfit < 0.0)
    val rawMarkupPrice = if (marketplaceFeePercent < 100.0) {
        normalPrice / (1.0 - (marketplaceFeePercent / 100.0))
    } else normalPrice
    val markupPrice = if (roundTo500) roundToNearest500(rawMarkupPrice) else rawMarkupPrice
    val finalSellingPrice = if (useMarkupAsSellingPrice) markupPrice else normalPrice

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "Tutup form")
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text(
                                text = if (existingProduct == null) "Tambah Produk & HPP" else "Edit Produk & HPP",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Kalkulator HPP real-time per batch",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                HorizontalDivider()

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Basic Info Card
                    FormSectionCard(title = "Informasi Produk") {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                nameError = null
                            },
                            label = { Text("Nama Produk") },
                            placeholder = { Text("Misal: Es Matcha Latte") },
                            isError = nameError != null,
                            supportingText = nameError?.let { msg -> { Text(msg) } },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_name_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = currentStock,
                                onValueChange = { currentStock = it.filter { c -> c.isDigit() } },
                                label = { Text("Stok Awal") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("product_stock_input")
                            )
                            OutlinedTextField(
                                value = batchYield,
                                onValueChange = { batchYield = it.filter { c -> c.isDigit() } },
                                label = { Text("Hasil / Batch") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("product_yield_input")
                            )
                            OutlinedTextField(
                                value = minStockAlert,
                                onValueChange = { minStockAlert = it.filter { c -> c.isDigit() } },
                                label = { Text("Alert Stok") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Dynamic Ingredients & Time-Based Costs Section
                    FormSectionCard(title = "Bahan Baku & Ongkos Pengerjaan") {
                        OutlinedButton(
                            onClick = { showMasterPicker = true },
                            enabled = masterIngredients.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_master_ingredient_picker_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LibraryBooks,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pilih dari Master Tersimpan (${masterIngredients.size})",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        if (masterIngredients.isEmpty()) {
                            Text(
                                text = "Bahan & ongkos yang Anda simpan akan otomatis masuk ke daftar Master agar bisa dipakai ulang di produk lain.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        ingredients.forEachIndexed { index, draft ->
                            IngredientRowEditor(
                                index = index + 1,
                                draft = draft,
                                canDelete = ingredients.size > 1,
                                onDelete = { ingredients.remove(draft) }
                            )
                            if (index < ingredients.lastIndex) {
                                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                ingredients.add(IngredientDraft(id = nextIngredientId++, unit = "gram"))
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_ingredient_row_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tambah Baris Bahan / Ongkos")
                        }
                    }

                    // Packaging & Operational Costs
                    FormSectionCard(title = "Kemasan & Operasional") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = packagingCost,
                                onValueChange = { packagingCost = it.filter { c -> c.isDigit() } },
                                label = { Text("Kemasan / Unit (Rp)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = operationalCost,
                                onValueChange = { operationalCost = it.filter { c -> c.isDigit() } },
                                label = { Text("Operasional / Batch (Rp)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Real-Time HPP Summary Highlight Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(Emerald900, Emerald800, Emerald700)))
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Calculate,
                                    contentDescription = null,
                                    tint = Emerald100,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Ringkasan HPP Otomatis",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Emerald100
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Total Modal / Batch ($parsedYield unit)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Emerald100
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(totalModalPerBatch),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "HPP Bersih / Unit",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Emerald100
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(hppPerUnit),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Margin & Marketplace Fee Simulator
                    FormSectionCard(title = "Target Margin & Simulasi Ojol / Marketplace") {
                        // 2-Mode Toggle (Segmented Control)
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pricing_mode_segmented_row")
                        ) {
                            PricingInputMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = pricingMode == mode,
                                    onClick = {
                                        if (pricingMode != mode) {
                                            if (mode == PricingInputMode.MANUAL) {
                                                // Seed manual input from current slider result so user tweaks easily
                                                manualPriceInput = sliderNormalPrice.roundToLong()
                                                    .takeIf { it > 0L }?.toString().orEmpty()
                                            } else {
                                                // Sync slider margin to effective margin within 0..200%
                                                val synced = calculateEffectiveMarginPercent(
                                                    parsedManualPrice,
                                                    hppPerUnit
                                                ).coerceIn(0.0, 200.0)
                                                targetMarginPercent = synced.roundToInt().toDouble()
                                            }
                                            pricingMode = mode
                                        }
                                    },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = PricingInputMode.entries.size
                                    ),
                                    modifier = Modifier.testTag("pricing_mode_${mode.name.lowercase()}")
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        maxLines = 2,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Mode A: Slider Persentase (%)
                        val sliderEnabled = pricingMode == PricingInputMode.SLIDER
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (sliderEnabled) 1f else 0.45f)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Target Margin Keuntungan",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "${targetMarginPercent.roundToInt()}%",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Slider(
                                value = targetMarginPercent.toFloat(),
                                onValueChange = { targetMarginPercent = it.roundToInt().toDouble() },
                                valueRange = 0f..200f,
                                enabled = sliderEnabled,
                                modifier = Modifier.testTag("target_margin_slider")
                            )
                        }

                        // Mode B: Input Manual Rupiah (Rp)
                        val manualEnabled = pricingMode == PricingInputMode.MANUAL
                        OutlinedTextField(
                            value = if (manualEnabled) {
                                manualPriceInput
                            } else {
                                if (sliderNormalPrice > 0.0) CurrencyFormatter.formatNumber(sliderNormalPrice) else "0"
                            },
                            onValueChange = { raw ->
                                if (manualEnabled) {
                                    manualPriceInput = raw.filter { it.isDigit() }
                                }
                            },
                            enabled = manualEnabled,
                            readOnly = !manualEnabled,
                            label = { Text("Harga Jual Normal (Rp)") },
                            placeholder = { Text("Misal: 20000") },
                            prefix = {
                                Text(
                                    text = "Rp ",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            },
                            singleLine = true,
                            isError = isLossPrice,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("manual_normal_price_input")
                        )

                        // Rounding to Rp 500 Chip
                        FilterChip(
                            selected = roundTo500,
                            onClick = { roundTo500 = !roundTo500 },
                            label = {
                                Text(
                                    text = "Bulatkan ke kelipatan Rp 500",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            leadingIcon = if (roundTo500) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            } else null,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("round_500_chip")
                        )

                        // Summary & Profit / Loss Feedback Card
                        Surface(
                            color = if (isLossPrice) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.75f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = if (isLossPrice) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                            } else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Harga Jual Normal",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (pricingMode == PricingInputMode.SLIDER && roundTo500 &&
                                            rawSliderNormalPrice.roundToLong() != sliderNormalPrice.roundToLong()
                                        ) {
                                            Text(
                                                text = "Dari ${CurrencyFormatter.formatRupiah(rawSliderNormalPrice)} → dibulatkan",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(normalPrice),
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isLossPrice) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                HorizontalDivider()

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Estimasi Untung Bersih / Unit",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isLossPrice) MaterialTheme.colorScheme.onErrorContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = CurrencyFormatter.formatRupiah(estimatedUnitProfit),
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isLossPrice) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Persentase Margin Efektif",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isLossPrice) MaterialTheme.colorScheme.onErrorContainer
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${String.format(Locale.US, "%.1f", effectiveMarginPercent)}%",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontFamily = JetBrainsMono,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isLossPrice) MaterialTheme.colorScheme.error
                                        else MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (isLossPrice) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(top = 2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Warning,
                                            contentDescription = "Peringatan rugi",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Peringatan: Harga jual di bawah HPP! Potensi rugi ${CurrencyFormatter.formatRupiah(-estimatedUnitProfit)}/unit.",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.SemiBold
                                            ),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Potongan Aplikasi Ojol", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "${marketplaceFeePercent.roundToInt()}%",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Slider(
                            value = marketplaceFeePercent.toFloat(),
                            onValueChange = { marketplaceFeePercent = it.roundToInt().toDouble() },
                            valueRange = 0f..35f
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Harga Jual Markup", style = MaterialTheme.typography.bodyMedium)
                                    val markupSubtitle = buildString {
                                        append("Untung bersih tetap ${CurrencyFormatter.formatRupiah(estimatedUnitProfit.coerceAtLeast(0.0))}")
                                        if (roundTo500 && rawMarkupPrice.roundToLong() != markupPrice.roundToLong()) {
                                            append(" (dari ${CurrencyFormatter.formatRupiah(rawMarkupPrice)})")
                                        }
                                    }
                                    Text(
                                        text = markupSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = CurrencyFormatter.formatRupiah(markupPrice),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Gunakan harga markup di Kasir",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Switch(
                                checked = useMarkupAsSellingPrice,
                                onCheckedChange = { useMarkupAsSellingPrice = it }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Bottom Save Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Harga Jual Disimpan",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = CurrencyFormatter.formatRupiah(finalSellingPrice),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Button(
                            onClick = {
                                val cleanName = name.trim()
                                if (cleanName.isBlank()) {
                                    nameError = "Nama produk wajib diisi"
                                    return@Button
                                }
                                val productEntity = ProductEntity(
                                    id = existingProduct?.id ?: 0L,
                                    name = cleanName,
                                    batchYield = parsedYield,
                                    packagingCostPerUnit = parsedPackaging,
                                    operationalCostPerBatch = parsedOperational,
                                    hppPerUnit = hppPerUnit,
                                    targetMarginPercent = effectiveMarginPercent.coerceAtLeast(0.0),
                                    marketplaceFeePercent = marketplaceFeePercent,
                                    sellingPrice = finalSellingPrice,
                                    currentStock = currentStock.toIntOrNull() ?: 0,
                                    minStockAlert = (minStockAlert.toIntOrNull() ?: 5).coerceAtLeast(1)
                                )
                                val ingredientEntities = ingredients
                                    .filter { it.name.isNotBlank() || it.costPerBatch > 0.0 }
                                    .map { d ->
                                        IngredientEntity(
                                            name = d.name.trim().ifBlank { "Bahan" },
                                            purchasePrice = CurrencyFormatter.parseDoubleSafe(d.purchasePrice),
                                            packageQuantity = CurrencyFormatter.parseDecimalInput(d.packageQuantity).coerceAtLeast(0.01),
                                            unit = d.unit,
                                            usedQuantity = CurrencyFormatter.parseDecimalInput(d.usedQuantity)
                                        )
                                    }
                                onSave(productEntity, ingredientEntities)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(50.dp)
                                .testTag("save_product_hpp_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Produk")
                        }
                    }
                }
            }
        }
    }

    if (showMasterPicker) {
        MasterIngredientPickerDialog(
            masterIngredients = masterIngredients,
            onDismiss = { showMasterPicker = false },
            onSelect = { selected ->
                val newDraft = IngredientDraft(
                    id = nextIngredientId++,
                    name = selected.name,
                    purchasePrice = selected.purchasePrice.roundToLong().toString(),
                    packageQuantity = CurrencyFormatter.formatDecimalClean(selected.packageQuantity),
                    unit = if (selected.unit in INGREDIENT_UNITS) selected.unit else "gram",
                    usedQuantity = ""
                )
                // Replace single blank starter row instead of leaving an empty row above it
                if (ingredients.size == 1 &&
                    ingredients[0].name.isBlank() &&
                    ingredients[0].purchasePrice.isBlank() &&
                    ingredients[0].packageQuantity.isBlank() &&
                    ingredients[0].usedQuantity.isBlank()
                ) {
                    ingredients[0] = newDraft
                } else {
                    ingredients.add(newDraft)
                }
            },
            onDelete = onDeleteMasterIngredient
        )
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IngredientRowEditor(
    index: Int,
    draft: IngredientDraft,
    canDelete: Boolean,
    onDelete: () -> Unit
) {
    var unitExpanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Komponen #$index  •  ${CurrencyFormatter.formatRupiah(draft.costPerBatch)}",
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.primary
            )
            if (canDelete) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus komponen",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        OutlinedTextField(
            value = draft.name,
            onValueChange = { draft.name = it },
            label = { Text("Nama Komponen") },
            placeholder = { Text("Contoh: Gula Aren / Ongkos Jahit / Gas") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draft.purchasePrice,
                onValueChange = { draft.purchasePrice = it.filter { c -> c.isDigit() } },
                label = { Text("Harga Beli / Tarif Dasar (Rp)") },
                placeholder = { Text("Contoh: 25000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = draft.packageQuantity,
                onValueChange = { draft.packageQuantity = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text("Isi Kemasan / Durasi Dasar") },
                placeholder = { Text("Contoh: 1000 (gram) atau 1 (jam)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft.usedQuantity,
                onValueChange = { draft.usedQuantity = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                label = { Text("Takaran / Lama Pakai per Batch") },
                placeholder = { Text("Contoh: 50 (gram) atau 30 (menit)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            )
            ExposedDropdownMenuBox(
                expanded = unitExpanded,
                onExpandedChange = { unitExpanded = !unitExpanded },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = draft.unit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Satuan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitExpanded) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                )
                ExposedDropdownMenu(
                    expanded = unitExpanded,
                    onDismissRequest = { unitExpanded = false }
                ) {
                    INGREDIENT_UNITS.forEach { u ->
                        DropdownMenuItem(
                            text = { Text(u) },
                            onClick = {
                                draft.unit = u
                                unitExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}
