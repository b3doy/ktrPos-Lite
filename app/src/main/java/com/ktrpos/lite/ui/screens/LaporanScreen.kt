package com.ktrpos.lite.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ktrpos.lite.AppConfig
import com.ktrpos.lite.data.local.TransactionWithItems
import com.ktrpos.lite.data.prefs.StoreProfile
import com.ktrpos.lite.ui.components.ProStatusBadge
import com.ktrpos.lite.ui.components.TransactionDetailDialog
import com.ktrpos.lite.ui.theme.Amber100
import com.ktrpos.lite.ui.theme.Amber600
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald600
import com.ktrpos.lite.ui.theme.Emerald700
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Emerald900
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.ui.viewmodel.ReportPeriod
import com.ktrpos.lite.ui.viewmodel.ReportSummary
import com.ktrpos.lite.util.CurrencyFormatter
import com.ktrpos.lite.util.ReceiptHelper

@Composable
fun LaporanScreen(
    storeProfile: StoreProfile,
    isProActive: Boolean,
    reportSummary: ReportSummary,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSaveStoreProfile: (String, String, String) -> Unit,
    onOpenProDialog: () -> Unit,
    onOpenDevKeygen: () -> Unit
) {
    val context = LocalContext.current
    var storeNameInput by remember(storeProfile.storeName) { mutableStateOf(storeProfile.storeName) }
    var storeAddressInput by remember(storeProfile.storeAddress) { mutableStateOf(storeProfile.storeAddress) }
    var storeWhatsappInput by remember(storeProfile.storeWhatsapp) { mutableStateOf(storeProfile.storeWhatsapp) }
    var selectedTransaction by remember { mutableStateOf<TransactionWithItems?>(null) }
    var versionTapCount by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(Emerald900, Emerald800, Emerald700)))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Laporan & Lisensi Pro",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Pantau omzet, modal HPP, dan laba bersih",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald100
                    )
                }
                ProStatusBadge(isPro = isProActive)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Period Filter
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReportPeriod.entries.forEach { period ->
                        FilterChip(
                            selected = reportSummary.period == period,
                            onClick = { onSelectPeriod(period) },
                            label = {
                                Text(
                                    text = period.label,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("period_chip_${period.name.lowercase()}")
                        )
                    }
                }
            }

            // 3 Metric Cards
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Highlight Net Profit Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth(),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .background(Brush.linearGradient(listOf(Emerald800, Emerald600)))
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Laba Bersih (${reportSummary.period.label})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Emerald100
                                )
                                Icon(
                                    imageVector = Icons.Rounded.TrendingUp,
                                    contentDescription = null,
                                    tint = Emerald100
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.formatRupiah(reportSummary.netProfit),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val ratio = if (reportSummary.totalRevenue > 0.0) {
                                (reportSummary.netProfit / reportSummary.totalRevenue).toFloat().coerceIn(0f, 1f)
                            } else 0f
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(Color.White)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${reportSummary.transactionCount} transaksi tercatat",
                                style = MaterialTheme.typography.labelSmall,
                                color = Emerald100
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SmallMetricCard(
                            label = "Total Omzet",
                            value = CurrencyFormatter.formatRupiah(reportSummary.totalRevenue),
                            icon = Icons.Rounded.AccountBalanceWallet,
                            modifier = Modifier.weight(1f)
                        )
                        SmallMetricCard(
                            label = "Total Modal (HPP)",
                            value = CurrencyFormatter.formatRupiah(reportSummary.totalHpp),
                            icon = Icons.Rounded.ReceiptLong,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Export Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            ReceiptHelper.exportTransactionsToCsv(
                                context = context,
                                periodLabel = reportSummary.period.label,
                                transactions = reportSummary.transactions
                            )
                        },
                        enabled = reportSummary.transactions.isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_csv_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ekspor CSV")
                    }
                    Button(
                        onClick = {
                            val summaryText = ReceiptHelper.buildReportSummaryText(
                                storeProfile = storeProfile,
                                periodLabel = reportSummary.period.label,
                                totalRevenue = reportSummary.totalRevenue,
                                totalHpp = reportSummary.totalHpp,
                                netProfit = reportSummary.netProfit,
                                transactionCount = reportSummary.transactionCount
                            )
                            ReceiptHelper.sendReceiptToWhatsApp(context, summaryText)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("export_wa_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kirim WA")
                    }
                }
            }

            // Pro Upgrade / Status Card
            item {
                Card(
                    onClick = onOpenProDialog,
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isProActive) MaterialTheme.colorScheme.primaryContainer
                        else Amber100.copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("laporan_pro_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(Color.White, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Lisensi Pro",
                                tint = if (isProActive) MaterialTheme.colorScheme.primary else Amber600
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isProActive) "KTRPOS Lite Pro Aktif" else "Upgrade ke KTRPOS Lite Pro",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isProActive) "Produk & transaksi harian tanpa batas."
                                else "Sekali bayar • Buka batas 5 produk & 15 tx/hari.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null
                        )
                    }
                }
            }

            // Transaction History Section Title
            item {
                Text(
                    text = "Riwayat Transaksi (${reportSummary.period.label})",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (reportSummary.transactions.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Belum ada transaksi di periode ini",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(reportSummary.transactions, key = { it.transaction.id }) { entry ->
                    val tx = entry.transaction
                    Card(
                        onClick = { selectedTransaction = entry },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tx_item_${tx.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.invoiceNumber,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatDateTime(tx.timestamp)} • ${tx.paymentMethod}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.formatRupiah(tx.totalRevenue),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Laba ${CurrencyFormatter.formatRupiah(tx.netProfit)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Store Profile Settings Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Pengaturan Header Struk WA",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        OutlinedTextField(
                            value = storeNameInput,
                            onValueChange = { storeNameInput = it },
                            label = { Text("Nama Toko") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("store_name_input")
                        )
                        OutlinedTextField(
                            value = storeAddressInput,
                            onValueChange = { storeAddressInput = it },
                            label = { Text("Alamat Toko") },
                            maxLines = 2,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("store_address_input")
                        )
                        OutlinedTextField(
                            value = storeWhatsappInput,
                            onValueChange = { storeWhatsappInput = it.filter { c -> c.isDigit() || c == '+' } },
                            label = { Text("Nomor WA Toko") },
                            placeholder = { Text("Contoh: 6281234567890 (opsional)") },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("store_whatsapp_input")
                        )
                        Button(
                            onClick = { onSaveStoreProfile(storeNameInput, storeAddressInput, storeWhatsappInput) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_store_profile_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Simpan Profil Toko")
                        }
                    }
                }
            }

            // Hidden Developer Keygen trigger footer (5 taps on version text)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${AppConfig.APP_NAME} ${AppConfig.APP_VERSION}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                versionTapCount += 1
                                if (versionTapCount >= 5) {
                                    versionTapCount = 0
                                    onOpenDevKeygen()
                                }
                            }
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .testTag("app_version_footer")
                    )
                }
            }
        }
    }

    selectedTransaction?.let { entry ->
        TransactionDetailDialog(
            entry = entry,
            onDismiss = { selectedTransaction = null },
            onResendWhatsApp = {
                val receiptText = ReceiptHelper.buildReceiptText(
                    storeProfile = storeProfile,
                    transaction = entry.transaction,
                    items = entry.items
                )
                ReceiptHelper.sendReceiptToWhatsApp(context, receiptText)
            }
        )
    }
}

@Composable
private fun SmallMetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
        }
    }
}
