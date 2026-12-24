package com.ktrpos.lite.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ktrpos.lite.AppConfig
import com.ktrpos.lite.data.local.ProductEntity
import com.ktrpos.lite.data.local.ProductWithIngredients
import com.ktrpos.lite.data.prefs.StoreProfile
import com.ktrpos.lite.ui.components.CompactKpiHeaderBadge
import com.ktrpos.lite.ui.components.EditStoreProfileDialog
import com.ktrpos.lite.ui.components.EmptyProductsState
import com.ktrpos.lite.ui.components.ProStatusBadge
import com.ktrpos.lite.ui.components.ProductInitialBadge
import com.ktrpos.lite.ui.components.StockBadge
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald700
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Emerald900
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.ui.viewmodel.CartEntry
import com.ktrpos.lite.util.CurrencyFormatter
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirScreen(
    storeProfile: StoreProfile,
    isProActive: Boolean,
    todayTxCount: Int,
    searchQuery: String,
    products: List<ProductWithIngredients>,
    cartEntries: List<CartEntry>,
    cartItemCount: Int,
    cartTotal: Double,
    isSavingCheckout: Boolean,
    onSearchChange: (String) -> Unit,
    onAddToCart: (ProductEntity) -> Unit,
    onDecrementCart: (Long) -> Unit,
    onClearCart: () -> Unit,
    onCompleteCheckout: (paymentMethod: String, cashReceived: Double) -> Unit,
    onOpenProDialog: () -> Unit,
    onNavigateToAddFirstProduct: () -> Unit,
    onUpdateStoreProfile: (
        name: String,
        address: String,
        whatsapp: String,
        webSyncEnabled: Boolean,
        webStoreSlug: String
    ) -> Unit
) {
    var showCartSheet by remember { mutableStateOf(false) }
    var showEditStoreDialog by remember { mutableStateOf(false) }
    val cartMap = remember(cartEntries) { cartEntries.associate { it.product.id to it.quantity } }
    val sortedProducts = remember(products) { products.sortedBy { it.product.name.lowercase() } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Emerald Brand Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Emerald900, Emerald800, Emerald700)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showEditStoreDialog = true }
                                .padding(vertical = 2.dp)
                                .testTag("kasir_edit_store_header"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = storeProfile.storeName.ifBlank { AppConfig.DEFAULT_STORE_NAME },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit Nama Usaha",
                                        tint = Emerald100,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = storeProfile.storeAddress.ifBlank { "Ketuk untuk atur profil & alamat toko" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Emerald100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = onOpenProDialog,
                            color = Color.Transparent,
                            modifier = Modifier.testTag("kasir_pro_badge")
                        ) {
                            ProStatusBadge(isPro = isProActive)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactKpiHeaderBadge(
                            label = "Tx Hari Ini",
                            value = if (isProActive) "$todayTxCount / ∞" else "$todayTxCount / ${AppConfig.FREE_MAX_DAILY_TRANSACTIONS}"
                        )
                        CompactKpiHeaderBadge(
                            label = "Produk Aktif",
                            value = "${products.size}"
                        )
                    }
                }
            }

            // Search Field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari nama produk...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("kasir_search_input")
            )

            if (products.isEmpty()) {
                if (searchQuery.isBlank()) {
                    EmptyProductsState(
                        title = "Belum ada produk tersimpan",
                        subtitle = "Tambahkan produk pertama lengkap dengan hitungan HPP agar siap berjualan di Kasir.",
                        ctaTestTag = "kasir_add_first_product_button",
                        onAddFirstProduct = onNavigateToAddFirstProduct
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Produk tidak ditemukan",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            TextButton(onClick = { onSearchChange("") }) {
                                Text("Hapus pencarian")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 2.dp,
                        bottom = if (cartItemCount > 0) 96.dp else 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(sortedProducts, key = { it.product.id }) { item ->
                        val p = item.product
                        val qtyInCart = cartMap[p.id] ?: 0
                        KasirProductRowCard(
                            product = p,
                            qtyInCart = qtyInCart,
                            onAdd = { onAddToCart(p) },
                            onDecrement = { onDecrementCart(p.id) }
                        )
                    }
                }
            }
        }

        // Floating Cart Summary Bar
        AnimatedVisibility(
            visible = cartItemCount > 0,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Surface(
                onClick = { showCartSheet = true },
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_cart_bar_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color.White.copy(alpha = 0.2f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$cartItemCount",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Lihat Keranjang",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Text(
                                text = "$cartItemCount item dipilih",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald100
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = CurrencyFormatter.formatRupiah(cartTotal),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCartCheckout,
                            contentDescription = "Buka keranjang",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    if (showEditStoreDialog) {
        EditStoreProfileDialog(
            storeProfile = storeProfile,
            onDismiss = { showEditStoreDialog = false },
            onSave = onUpdateStoreProfile
        )
    }

    if (showCartSheet && cartEntries.isNotEmpty()) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCartSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            CheckoutBottomSheetContent(
                cartEntries = cartEntries,
                cartTotal = cartTotal,
                isSaving = isSavingCheckout,
                onIncrement = onAddToCart,
                onDecrement = onDecrementCart,
                onClearCart = {
                    onClearCart()
                    showCartSheet = false
                },
                onSubmit = { method, cash ->
                    onCompleteCheckout(method, cash)
                    showCartSheet = false
                }
            )
        }
    }
}

@Composable
private fun KasirProductRowCard(
    product: ProductEntity,
    qtyInCart: Int,
    onAdd: () -> Unit,
    onDecrement: () -> Unit
) {
    val isOut = product.currentStock <= 0
    val isAtMaxStock = qtyInCart >= product.currentStock
    val borderStroke = if (qtyInCart > 0) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (isOut) 0.58f else 1f)
            .clickable(enabled = !isOut, onClick = onAdd)
            .testTag("kasir_product_card_${product.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = borderStroke,
        elevation = CardDefaults.cardElevation(defaultElevation = if (qtyInCart > 0) 2.dp else 0.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: 44dp initial badge
            ProductInitialBadge(productName = product.name)

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: Name + Price & Stock Badge
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = CurrencyFormatter.formatRupiah(product.sellingPrice),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    StockBadge(
                        currentStock = product.currentStock,
                        minStockAlert = product.minStockAlert
                    )
                }
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Right: Single + button or inline [ - ] qty [ + ] stepper (48dp touch targets, 38dp visuals)
            if (qtyInCart <= 0) {
                IconButton(
                    onClick = onAdd,
                    enabled = !isOut,
                    modifier = Modifier.testTag("kasir_add_btn_${product.id}")
                ) {
                    Surface(
                        color = if (!isOut) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Tambah ${product.name} ke keranjang",
                                tint = if (!isOut) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    IconButton(
                        onClick = onDecrement,
                        modifier = Modifier.testTag("kasir_inline_minus_${product.id}")
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Kurangi ${product.name}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "$qtyInCart",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(
                        onClick = onAdd,
                        enabled = !isAtMaxStock,
                        modifier = Modifier.testTag("kasir_inline_plus_${product.id}")
                    ) {
                        Surface(
                            color = if (!isAtMaxStock) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah ${product.name}",
                                    tint = if (!isAtMaxStock) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutBottomSheetContent(
    cartEntries: List<CartEntry>,
    cartTotal: Double,
    isSaving: Boolean,
    onIncrement: (ProductEntity) -> Unit,
    onDecrement: (Long) -> Unit,
    onClearCart: () -> Unit,
    onSubmit: (paymentMethod: String, cashReceived: Double) -> Unit
) {
    var paymentMethod by remember { mutableStateOf("Tunai") }
    var cashInput by remember(cartTotal) { mutableStateOf(cartTotal.roundToLong().toString()) }

    val cashReceivedValue = if (paymentMethod == "QRIS") cartTotal else CurrencyFormatter.parseDoubleSafe(cashInput)
    val changeAmount = (cashReceivedValue - cartTotal).coerceAtLeast(0.0)
    val isCashSufficient = paymentMethod == "QRIS" || cashReceivedValue >= cartTotal

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Keranjang Belanja",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            TextButton(onClick = onClearCart) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Kosongkan",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Kosongkan")
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height((cartEntries.size * 72).coerceAtMost(216).dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(cartEntries, key = { it.product.id }) { entry ->
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.product.name,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${CurrencyFormatter.formatRupiah(entry.product.sellingPrice)} × ${entry.quantity} = ${CurrencyFormatter.formatRupiah(entry.subtotal)}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDecrement(entry.product.id) },
                                modifier = Modifier.testTag("cart_minus_${entry.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Remove,
                                    contentDescription = "Kurangi",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Text(
                                text = "${entry.quantity}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            IconButton(
                                onClick = { onIncrement(entry.product) },
                                modifier = Modifier.testTag("cart_plus_${entry.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Tambah",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

        // Metode Pembayaran
        Text(
            text = "Metode Pembayaran",
            style = MaterialTheme.typography.labelLarge
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = paymentMethod == "Tunai",
                onClick = { paymentMethod = "Tunai" },
                label = { Text("Tunai") },
                leadingIcon = {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("payment_tunai_chip")
            )
            FilterChip(
                selected = paymentMethod == "QRIS",
                onClick = { paymentMethod = "QRIS" },
                label = { Text("QRIS") },
                leadingIcon = {
                    Icon(Icons.Rounded.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("payment_qris_chip")
            )
        }

        if (paymentMethod == "Tunai") {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = cashInput,
                onValueChange = { raw -> cashInput = raw.filter { it.isDigit() } },
                label = { Text("Uang Diterima (Rp)") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cash_received_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            val quickNominals = listOf(
                "Uang Pas" to cartTotal.roundToLong(),
                "Rp 20.000" to 20000L,
                "Rp 50.000" to 50000L,
                "Rp 100.000" to 100000L
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickNominals) { (label, amount) ->
                    OutlinedButton(
                        onClick = { cashInput = amount.toString() },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(label, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Summary Box
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Tagihan", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = CurrencyFormatter.formatRupiah(cartTotal),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isCashSufficient) "Kembalian" else "Kurang Bayar",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isCashSufficient) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = if (isCashSufficient) {
                            CurrencyFormatter.formatRupiah(changeAmount)
                        } else {
                            CurrencyFormatter.formatRupiah(cartTotal - cashReceivedValue)
                        },
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isCashSufficient) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = { onSubmit(paymentMethod, cashReceivedValue) },
            enabled = isCashSufficient && !isSaving,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("checkout_submit_wa_button")
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSaving) "Menyimpan..." else "Simpan & Kirim Struk WA",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
