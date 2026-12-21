package com.ktrpos.lite.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.ktrpos.lite.data.local.TransactionEntity
import com.ktrpos.lite.data.local.TransactionItemEntity
import com.ktrpos.lite.data.local.TransactionWithItems
import com.ktrpos.lite.data.prefs.StoreProfile
import java.io.File
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptHelper {

    fun buildReceiptText(
        storeProfile: StoreProfile,
        transaction: TransactionEntity,
        items: List<TransactionItemEntity>
    ): String {
        val sb = StringBuilder()
        sb.appendLine("*${storeProfile.storeName.uppercase(Locale("id", "ID"))}*")
        if (storeProfile.storeAddress.isNotBlank()) {
            sb.appendLine(storeProfile.storeAddress)
        }
        if (storeProfile.storeWhatsapp.isNotBlank()) {
            sb.appendLine("WA: ${storeProfile.storeWhatsapp}")
        }
        sb.appendLine("================================")
        sb.appendLine("No. Invoice : ${transaction.invoiceNumber}")
        sb.appendLine("Waktu       : ${CurrencyFormatter.formatDateTime(transaction.timestamp)}")
        sb.appendLine("Metode      : ${transaction.paymentMethod}")
        sb.appendLine("--------------------------------")
        for (item in items) {
            val lineTotal = item.quantity * item.unitPrice
            sb.appendLine(item.productName)
            sb.appendLine(
                "  ${item.quantity} x ${CurrencyFormatter.formatRupiah(item.unitPrice)} = ${CurrencyFormatter.formatRupiah(lineTotal)}"
            )
        }
        sb.appendLine("--------------------------------")
        sb.appendLine("*TOTAL   : ${CurrencyFormatter.formatRupiah(transaction.totalRevenue)}*")
        sb.appendLine("Bayar    : ${CurrencyFormatter.formatRupiah(transaction.cashReceived)}")
        sb.appendLine("Kembali  : ${CurrencyFormatter.formatRupiah(transaction.changeAmount)}")
        sb.appendLine("================================")
        sb.appendLine("Terima kasih telah berbelanja!")
        sb.append("_Struk dari KTRPOS Lite_")
        return sb.toString()
    }

    fun sendReceiptToWhatsApp(context: Context, receiptText: String) {
        try {
            val encoded = URLEncoder.encode(receiptText, "UTF-8")
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(waIntent)
        } catch (_: ActivityNotFoundException) {
            sharePlainText(context, receiptText, "Kirim Struk Pembelian")
        } catch (_: Exception) {
            sharePlainText(context, receiptText, "Kirim Struk Pembelian")
        }
    }

    fun sharePlainText(context: Context, text: String, chooserTitle: String) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(chooser)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membagikan teks", Toast.LENGTH_SHORT).show()
        }
    }

    fun buildReportSummaryText(
        storeProfile: StoreProfile,
        periodLabel: String,
        totalRevenue: Double,
        totalHpp: Double,
        netProfit: Double,
        transactionCount: Int
    ): String {
        val sb = StringBuilder()
        sb.appendLine("*LAPORAN KEUANGAN - ${storeProfile.storeName.uppercase(Locale("id", "ID"))}*")
        sb.appendLine("Periode: $periodLabel")
        sb.appendLine("================================")
        sb.appendLine("Jumlah Transaksi : $transactionCount")
        sb.appendLine("Total Omzet      : ${CurrencyFormatter.formatRupiah(totalRevenue)}")
        sb.appendLine("Total Modal (HPP): ${CurrencyFormatter.formatRupiah(totalHpp)}")
        sb.appendLine("*Laba Bersih     : ${CurrencyFormatter.formatRupiah(netProfit)}*")
        sb.appendLine("================================")
        sb.append("_Diekspor dari KTRPOS Lite_")
        return sb.toString()
    }

    fun exportTransactionsToCsv(
        context: Context,
        periodLabel: String,
        transactions: List<TransactionWithItems>
    ) {
        try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val csvFile = File(exportDir, "laporan_ktrpos_$stamp.csv")

            val sb = StringBuilder()
            sb.appendLine("No Invoice,Waktu,Metode Pembayaran,Total Omzet,Total HPP,Laba Bersih,Bayar,Kembalian,Rincian Item")
            for (entry in transactions) {
                val tx = entry.transaction
                val itemSummary = entry.items.joinToString(" | ") { "${it.productName} (${it.quantity})" }
                    .replace("\"", "\"\"")
                sb.appendLine(
                    listOf(
                        tx.invoiceNumber,
                        "\"${CurrencyFormatter.formatDateTime(tx.timestamp)}\"",
                        tx.paymentMethod,
                        tx.totalRevenue.toLong().toString(),
                        tx.totalHpp.toLong().toString(),
                        tx.netProfit.toLong().toString(),
                        tx.cashReceived.toLong().toString(),
                        tx.changeAmount.toLong().toString(),
                        "\"$itemSummary\""
                    ).joinToString(",")
                )
            }
            csvFile.writeText(sb.toString(), Charsets.UTF_8)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                csvFile
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_SUBJECT, "Laporan $periodLabel - KTRPOS Lite")
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Ekspor Laporan CSV"))
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "Gagal mengekspor CSV: ${e.message ?: "kesalahan tidak diketahui"}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openExternalUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "Browser tidak ditemukan untuk membuka tautan", Toast.LENGTH_SHORT).show()
        }
    }

    fun contactAdminViaWhatsApp(context: Context, deviceId: String) {
        val message = "Halo Admin KTRPOS Lite, saya butuh bantuan teknis.\nDevice ID: $deviceId"
        try {
            val encoded = URLEncoder.encode(message, "UTF-8")
            val number = com.ktrpos.lite.AppConfig.ADMIN_WHATSAPP_NUMBER.filter { it.isDigit() }
            val uri = Uri.parse("https://wa.me/$number?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            sharePlainText(context, message, "Hubungi Admin KTRPOS Lite")
        } catch (_: Exception) {
            sharePlainText(context, message, "Hubungi Admin KTRPOS Lite")
        }
    }
}
