package com.ktrpos.lite.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ktrpos.lite.ui.theme.Amber100
import com.ktrpos.lite.ui.theme.Amber600
import com.ktrpos.lite.ui.theme.Amber800
import com.ktrpos.lite.ui.theme.Emerald100
import com.ktrpos.lite.ui.theme.Emerald800
import com.ktrpos.lite.ui.theme.Indigo100
import com.ktrpos.lite.ui.theme.Indigo700
import com.ktrpos.lite.ui.theme.JetBrainsMono
import com.ktrpos.lite.ui.theme.Rose100
import com.ktrpos.lite.ui.theme.Rose600
import com.ktrpos.lite.ui.theme.Slate200
import com.ktrpos.lite.ui.theme.Slate600
import com.ktrpos.lite.ui.theme.Teal100
import com.ktrpos.lite.ui.theme.Teal700
import kotlin.math.abs

internal fun extractProductInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "PR"
        words.size >= 2 -> "${words[0].first()}${words[1].first()}".uppercase()
        words[0].length >= 2 -> words[0].take(2).uppercase()
        else -> words[0].uppercase()
    }
}

@Composable
fun ProductInitialBadge(
    productName: String,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val initials = remember(productName) { extractProductInitials(productName) }
    val paletteIndex = remember(productName) { abs(productName.trim().lowercase().hashCode()) % 4 }

    val (bgColor, fgColor) = when (paletteIndex) {
        0 -> if (isDark) Emerald800 to Emerald100 else Emerald100 to Emerald800
        1 -> if (isDark) Teal700 to Teal100 else Teal100 to Teal700
        2 -> if (isDark) Amber800 to Amber100 else Amber100 to Amber800
        else -> if (isDark) Indigo700 to Indigo100 else Indigo100 to Indigo700
    }

    Box(
        modifier = modifier
            .size(44.dp)
            .background(bgColor, RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold
            ),
            color = fgColor,
            maxLines = 1
        )
    }
}

@Composable
fun StockBadge(
    currentStock: Int,
    minStockAlert: Int,
    modifier: Modifier = Modifier
) {
    val isOut = currentStock <= 0
    val isLow = currentStock in 1..minStockAlert

    val bgColor = when {
        isOut -> MaterialTheme.colorScheme.errorContainer
        isLow -> Rose100
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val fgColor = when {
        isOut -> MaterialTheme.colorScheme.error
        isLow -> Rose600
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }
    val text = when {
        isOut -> "Habis"
        isLow -> "Sisa: $currentStock"
        else -> "Stok: $currentStock"
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(7.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = fgColor,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ProStatusBadge(
    isPro: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isPro) Amber100 else Slate200.copy(alpha = 0.8f),
        shape = CircleShape,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isPro) Icons.Rounded.Star else Icons.Rounded.Storefront,
                contentDescription = if (isPro) "Status Pro Aktif" else "Versi Gratis",
                tint = if (isPro) Amber600 else Slate600,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = if (isPro) "PRO" else "GRATIS",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isPro) Amber800 else Slate600
            )
        }
    }
}

@Composable
fun CompactKpiHeaderBadge(label: String, value: String) {
    Surface(
        color = Color.White.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Emerald100
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
fun EmptyProductsState(
    title: String = "Belum ada produk tersimpan",
    subtitle: String = "Tambahkan produk pertama lengkap dengan hitungan HPP agar siap berjualan dan mencatat laba bersih otomatis.",
    ctaTestTag: String = "add_first_product_button",
    onAddFirstProduct: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(24.dp),
            tonalElevation = 1.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primaryContainer,
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onAddFirstProduct,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag(ctaTestTag)
                ) {
                    Text(
                        text = "+ Tambah Produk Pertama",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
