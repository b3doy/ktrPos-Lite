package com.ktrpos.lite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ktrpos.lite.AppConfig
import com.ktrpos.lite.data.local.IngredientEntity
import com.ktrpos.lite.data.local.MasterIngredientEntity
import com.ktrpos.lite.data.local.ProductEntity
import com.ktrpos.lite.data.local.ProductWithIngredients
import com.ktrpos.lite.ui.components.CompactKpiHeaderBadge
import com.ktrpos.lite.ui.components.EmptyProductsState
import com.ktrpos.lite.ui.components.ProductInitialBadge
import com.ktrpos.lite.ui.components.StockBadge
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald700
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Emerald900
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun ProdukHppScreen(
    products: List<ProductWithIngredients>,
    masterIngredients: List<MasterIngredientEntity>,
    isProActive: Boolean,
    openAddFormPending: Boolean = false,
    onConsumeOpenAddForm: () -> Unit = {},
    onRequestAddProduct: (onAllowed: () -> Unit) -> Unit,
    onSaveProduct: (ProductEntity, List<IngredientEntity>, onSuccess: () -> Unit) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onDeleteMasterIngredient: (MasterIngredientEntity) -> Unit,
    onAdjustStock: (Long, Int) -> Unit
) {
    var editingProduct by remember { mutableStateOf<ProductWithIngredients?>(null) }
    var showFormDialog by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ProductEntity?>(null) }
    val sortedProducts = remember(products) { products.sortedBy { it.product.name.lowercase() } }

    LaunchedEffect(openAddFormPending) {
        if (openAddFormPending) {
            onConsumeOpenAddForm()
            onRequestAddProduct {
                editingProduct = null
                showFormDialog = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Emerald900, Emerald800, Emerald700)))
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Produk & Hitung HPP",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Atur stok, resep bahan baku, dan margin keuntungan",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald100
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompactKpiHeaderBadge(
                            label = "Kuota Produk",
                            value = if (isProActive) "${products.size} / ∞" else "${products.size} / ${AppConfig.FREE_MAX_PRODUCTS}"
                        )
                    }
                }
            }

            if (products.isEmpty()) {
                EmptyProductsState(
                    title = "Belum ada produk tersimpan",
                    subtitle = "Mulai dengan menambah produk pertama Anda untuk menghitung HPP, margin keuntungan, dan simulasi harga ojol.",
                    ctaTestTag = "produk_add_first_product_button",
                    onAddFirstProduct = {
                        onRequestAddProduct {
                            editingProduct = null
                            showFormDialog = true
                        }
                    }
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedProducts, key = { it.product.id }) { item ->
                        ProductHppCard(
                            item = item,
                            onEdit = {
                                editingProduct = item
                                showFormDialog = true
                            },
                            onDelete = { pendingDelete = item.product },
                            onAdjustStock = { delta -> onAdjustStock(item.product.id, delta) }
                        )
                    }
                }
            }
        }

        if (products.isNotEmpty()) {
            ExtendedFloatingActionButton(
                onClick = {
                    onRequestAddProduct {
                        editingProduct = null
                        showFormDialog = true
                    }
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Tambah Produk") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .testTag("add_product_fab")
            )
        }
    }

    if (showFormDialog) {
        ProdukHppFormDialog(
            initial = editingProduct,
            masterIngredients = masterIngredients,
            onDeleteMasterIngredient = onDeleteMasterIngredient,
            onDismiss = { showFormDialog = false },
            onSave = { product, ingredients ->
                onSaveProduct(product, ingredients) {
                    showFormDialog = false
                }
            }
        )
    }

    pendingDelete?.let { productToDelete ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus Produk?") },
            text = {
                Text("Produk \"${productToDelete.name}\" beserta daftar bahan bakunya akan dihapus.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(productToDelete)
                        pendingDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ProductHppCard(
    item: ProductWithIngredients,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onAdjustStock: (Int) -> Unit
) {
    val p = item.product
    val unitProfit = (p.sellingPrice - p.hppPerUnit).coerceAtLeast(0.0)
    val marginPct = if (p.hppPerUnit > 0) ((unitProfit / p.hppPerUnit) * 100.0).roundToInt() else 0

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("produk_card_${p.id}")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProductInitialBadge(productName = p.name)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = p.name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StockBadge(currentStock = p.currentStock, minStockAlert = p.minStockAlert)
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(7.dp)
                        ) {
                            Text(
                                text = "Margin $marginPct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // HPP & Price Strip
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "HPP / Unit",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.formatRupiah(p.hppPerUnit),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Harga Jual",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.formatRupiah(p.sellingPrice),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Quick Stock & Action Row (48dp touch targets)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Stok:",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    IconButton(
                        onClick = { onAdjustStock(-1) },
                        enabled = p.currentStock > 0,
                        modifier = Modifier.testTag("stock_minus_${p.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Kurangi stok"
                        )
                    }
                    Text(
                        text = "${p.currentStock}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    IconButton(
                        onClick = { onAdjustStock(1) },
                        modifier = Modifier.testTag("stock_plus_${p.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah stok",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("edit_product_${p.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit produk & HPP",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_product_${p.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus produk",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
