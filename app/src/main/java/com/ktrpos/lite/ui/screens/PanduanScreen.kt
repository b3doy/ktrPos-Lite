package com.ktrpos.lite.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.ktrpos.lite.AppConfig
import com.ktrpos.lite.data.remote.AppUpdateState
import com.ktrpos.lite.ui.components.ProStatusBadge
import com.ktrpos.lite.ui.theme.Amber100
import com.ktrpos.lite.ui.theme.Amber600
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald700
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Emerald900
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.util.ReceiptHelper

private data class GuideStep(
    val number: Int,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val points: List<String>,
    val tipText: String
)

private val guideSteps = listOf(
    GuideStep(
        number = 1,
        title = "Cara Menghitung HPP & Harga Jual",
        subtitle = "Hitung modal bersih akurat + simulasi harga ojol",
        icon = Icons.Rounded.Calculate,
        points = listOf(
            "Buka tab Produk lalu tekan tombol Tambah Produk. Isi Nama Produk, Stok Awal, dan Hasil Produksi per Batch (misal 1 kali masak menghasilkan 10 cup).",
            "Di bagian Bahan Baku & Ongkos Pengerjaan, isi harga beli kemasan utuh / tarif dasar (misal Rp 19.000 untuk 1000 ml susu), lalu isi takaran pakai per batch.",
            "Anda juga bisa memasukkan ongkos tenaga kerja, gas, atau listrik menggunakan satuan menit atau jam (contoh: Tarif Rp 15.000 per 1 jam × lama kerja 1,5 jam = Rp 22.500; atau Gas Rp 22.000 per 600 menit × 30 menit = Rp 1.100).",
            "Semua bahan dan ongkos yang pernah disimpan otomatis masuk ke Master Tersimpan, sehingga saat membuat produk baru cukup tekan Pilih dari Master Tersimpan.",
            "Tambahkan Biaya Kemasan per unit (cup/plastik/sedotan) dan Biaya Operasional tambahan per batch. Pilih mode Slider Persentase (%) atau Input Manual (Rp) lengkap dengan pembulatan kelipatan Rp 500.",
            "Gunakan slider Potongan Aplikasi Ojol (GoFood/ShopeeFood/GrabFood 0%–35%) untuk melihat Harga Jual Markup agar keuntungan bersih Anda tetap utuh meski dipotong komisi."
        ),
        tipText = "Tips: Dengan memasukkan ongkos tenaga kerja, gas, dan listrik (satuan menit/jam), seluruh biaya produksi tercatat akurat sehingga harga jual benar-benar aman."
    ),
    GuideStep(
        number = 2,
        title = "Cara Pakai Kasir & Kirim Nota WA",
        subtitle = "Transaksi cepat & struk rapi tanpa perlu printer",
        icon = Icons.Rounded.PointOfSale,
        points = listOf(
            "Di tab Kasir, ketuk kartu produk untuk memasukkannya ke keranjang belanja. Gunakan kolom pencarian bila menu sudah banyak.",
            "Ketuk bar hijau Lihat Keranjang di bagian bawah. Atur jumlah pesanan dengan tombol + atau - sesuai permintaan pembeli.",
            "Pilih metode pembayaran Tunai atau QRIS. Untuk pembayaran Tunai, tekan tombol cepat (Uang Pas, Rp 20.000, Rp 50.000, Rp 100.000) atau ketik nominal uang — kembalian dihitung otomatis.",
            "Tekan Simpan & Kirim Struk WA. Transaksi langsung tersimpan di HP dan WhatsApp terbuka dengan format struk rapi lengkap dengan nama & alamat toko Anda."
        ),
        tipText = "Tips: Ubah Nama Toko dan Alamat Toko di tab Laporan agar header struk WhatsApp sesuai dengan usaha Anda."
    ),
    GuideStep(
        number = 3,
        title = "Cara Pantau Stok & Laba Bersih",
        subtitle = "Cegah kehabisan stok & bedakan Omzet vs Laba",
        icon = Icons.Rounded.Assessment,
        points = listOf(
            "Setiap transaksi selesai disimpan, stok produk otomatis berkurang. Badge stok berubah merah saat stok menipis (di bawah batas peringatan), dan produk tidak bisa dipilih saat stok 0.",
            "Untuk menambah stok setelah produksi baru, cukup buka tab Produk lalu tekan tombol + atau - langsung pada kartu produk.",
            "Di tab Laporan, pilih periode Hari Ini atau Bulan Ini untuk melihat 3 angka penting: Total Omzet (uang masuk kotor), Total Modal/HPP (modal barang terjual), dan Laba Bersih (Omzet dikurangi Modal).",
            "Ketuk riwayat transaksi mana saja untuk melihat rincian item atau mengirim ulang struk WA. Gunakan tombol Ekspor CSV atau Kirim WA untuk menyimpan rekap laporan."
        ),
        tipText = "Tips: Jangan mencampur uang Omzet dengan uang pribadi — pisahkan modal HPP agar uang belanja bahan baku besok tetap aman."
    ),
    GuideStep(
        number = 4,
        title = "Cara Upgrade ke Versi Pro (Sekali Bayar)",
        subtitle = "Buka batas produk & transaksi harian selamanya",
        icon = Icons.Rounded.Star,
        points = listOf(
            "Versi Gratis mendukung hingga ${AppConfig.FREE_MAX_PRODUCTS} produk dan ${AppConfig.FREE_MAX_DAILY_TRANSACTIONS} transaksi per hari — sangat cukup untuk mencoba alur kasir dan hitung HPP.",
            "Untuk membuka batas produk & transaksi tanpa batas selamanya (sekali bayar tanpa biaya bulanan), ketuk banner Upgrade ke KTRPOS Lite Pro di tab Laporan atau tombol di bawah ini.",
            "Salin Device ID unik perangkat Anda (format KTR-XXXXXXXX), lalu tekan Beli Kode Lisensi via QRIS untuk melakukan pembayaran.",
            "Masukkan 8 karakter Kode Lisensi Pro yang diterima ke kolom aktivasi lalu tekan Aktifkan Sekarang. Status Pro langsung aktif selamanya secara 100% offline."
        ),
        tipText = "Tips: Kode Lisensi terikat pada Device ID perangkat Anda. Simpan bukti pembelian dengan baik."
    )
)

@Composable
fun PanduanScreen(
    deviceId: String,
    isProActive: Boolean,
    onOpenProDialog: () -> Unit,
    appUpdateState: AppUpdateState = AppUpdateState.Idle,
    onCheckForUpdate: () -> Unit = {}
) {
    val context = LocalContext.current
    var expandedStep by remember { mutableIntStateOf(1) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panduan Penggunaan",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                    Text(
                        text = "Langkah praktis memakai KTRPOS Lite",
                        style = MaterialTheme.typography.bodySmall,
                        color = Emerald100
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                ProStatusBadge(isPro = isProActive)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Ketuk setiap langkah di bawah untuk membuka panduan lengkap. Seluruh data tersimpan 100% offline di HP Anda.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            itemsIndexed(guideSteps, key = { _, step -> step.number }) { _, step ->
                val isExpanded = expandedStep == step.number
                GuideAccordionCard(
                    step = step,
                    isExpanded = isExpanded,
                    onToggle = {
                        expandedStep = if (isExpanded) -1 else step.number
                    },
                    extraContent = if (step.number == 4) {
                        {
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = onOpenProDialog,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("panduan_open_pro_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Amber600,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isProActive) "Lihat Status Pro Aktif" else "Buka Aktivasi Pro",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    } else null
                )
            }

            // App Update Checker Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = "Pembaruan aplikasi",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Pembaruan Aplikasi",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Versi terpasang: ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        val updateStatusText = when (appUpdateState) {
                            AppUpdateState.Idle -> null
                            AppUpdateState.Checking -> "Memeriksa pembaruan..."
                            is AppUpdateState.UpToDate ->
                                "Aplikasi sudah menggunakan versi terbaru (${appUpdateState.currentVersionName})."
                            is AppUpdateState.UpdateAvailable ->
                                "Tersedia versi baru ${appUpdateState.info.latestVersionName}!"
                            is AppUpdateState.Error -> appUpdateState.message
                        }

                        if (!updateStatusText.isNullOrBlank()) {
                            Text(
                                text = updateStatusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = when (appUpdateState) {
                                    is AppUpdateState.Error -> MaterialTheme.colorScheme.error
                                    is AppUpdateState.UpdateAvailable -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = onCheckForUpdate,
                                enabled = appUpdateState !is AppUpdateState.Checking,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("panduan_check_update_button")
                            ) {
                                Text(
                                    if (appUpdateState is AppUpdateState.Checking) {
                                        "Memeriksa..."
                                    } else {
                                        "Cek Pembaruan"
                                    }
                                )
                            }

                            if (appUpdateState is AppUpdateState.UpdateAvailable) {
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse(appUpdateState.info.apkUrl))
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Download v${appUpdateState.info.latestVersionName}")
                                }
                            }
                        }
                    }
                }
            }

            // Quick Admin Support Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SupportAgent,
                                    contentDescription = "Bantuan teknis",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Butuh Bantuan Teknis?",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "Device ID: $deviceId",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Jika mengalami kendala aktivasi kode lisensi atau cara hitung HPP, silakan hubungi admin langsung lewat WhatsApp.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { ReceiptHelper.contactAdminViaWhatsApp(context, deviceId) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("contact_admin_wa_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SupportAgent,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Hubungi Admin via WhatsApp",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun GuideAccordionCard(
    step: GuideStep,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    extraContent: (@Composable () -> Unit)? = null
) {
    val arrowRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "accordion_arrow"
    )

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isExpanded) 1.5.dp else 1.dp,
            color = if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_step_card_${step.number}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = if (isExpanded) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = step.icon,
                        contentDescription = null,
                        tint = if (isExpanded) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "LANGKAH ${step.number}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = step.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Tutup langkah" else "Buka langkah",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(24.dp)
                        .rotate(arrowRotation)
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    HorizontalDivider(modifier = Modifier.padding(bottom = 12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        step.points.forEach { point ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(top = 2.dp)
                                        .size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        color = Amber100.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Amber600,
                                modifier = Modifier
                                    .padding(top = 1.dp)
                                    .size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step.tipText,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF78350F)
                            )
                        }
                    }

                    extraContent?.invoke()
                }
            }
        }
    }
}
