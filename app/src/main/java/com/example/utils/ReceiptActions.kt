package com.example.utils

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.text.Html
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.R
import com.example.data.BizInfo
import com.example.data.OrderEntity
import com.example.domain.AnviConstants
import com.example.domain.FormatUtils
import com.example.domain.OrderCalculator
import java.net.URLEncoder

data class SavedPdfResult(
    val uri: Uri,
    val fileName: String,
)

object ReceiptActions {

    fun buildPdfFileName(order: OrderEntity): String {
        val safeNo = order.orderNo.replace(Regex("[^A-Za-z0-9_-]"), "_")
        return "ANVI_FRESH_${safeNo}_${System.currentTimeMillis() % 10000}.pdf"
    }

    /**
     * Saves the receipt PDF directly to the public Downloads folder on Android 10+ (API 29+)
     * with zero storage permissions required. Returns null on API < 29 or on failure.
     */
    fun savePdfToDownloads(
        context: Context,
        order: OrderEntity,
        bizInfo: BizInfo,
    ): SavedPdfResult? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val fileName = buildPdfFileName(order)
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        return try {
            val stream = resolver.openOutputStream(uri) ?: throw IllegalStateException("Unable to open output stream")
            ReceiptPdfGenerator.generateToStream(context, order, bizInfo, stream)
            val publish = ContentValues().apply {
                put(MediaStore.Downloads.IS_PENDING, 0)
            }
            resolver.update(uri, publish, null, null)
            SavedPdfResult(uri = uri, fileName = fileName)
        } catch (_: Exception) {
            resolver.delete(uri, null, null)
            null
        }
    }

    fun writePdfToUri(
        context: Context,
        uri: Uri,
        order: OrderEntity,
        bizInfo: BizInfo,
    ): Boolean {
        return try {
            val stream = context.contentResolver.openOutputStream(uri) ?: return false
            ReceiptPdfGenerator.generateToStream(context, order, bizInfo, stream)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openPdf(context: Context, uri: Uri) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, context.getString(R.string.msg_pdf_no_viewer), Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.msg_pdf_no_viewer), Toast.LENGTH_SHORT).show()
        }
    }

    fun buildWhatsAppMessage(order: OrderEntity, bizInfo: BizInfo): String {
        val bizLines = buildList {
            if (bizInfo.phone.isNotBlank()) add("સંપર્ક: ${bizInfo.phone.trim()}")
            if (bizInfo.address.isNotBlank()) add("સરનામું: ${bizInfo.address.trim()}")
        }.joinToString("\n")

        val isLumpsum = order.flavor == AnviConstants.FLAVOR_LUMPSUM
        val matText = if (isLumpsum) {
            val mat = OrderCalculator.calculateMaterials(order.guests)
            val lines = mat.items.joinToString("\n") { "• ${it.name}: ${it.qtyLabel}" }
            "\n*જરૂરી રો-મટીરીયલ વિગત:*\n$lines\n"
        } else {
            ""
        }

        val sb = StringBuilder()
        sb.appendLine("*ANVI FRESH*")
        sb.appendLine("*(પોપકોર્ન એન્ડ મુખવાસ)*")
        sb.appendLine("શુભ પ્રસંગો માટે તાજા અને ગરમાગરમ પોપકોર્ન")
        if (bizLines.isNotBlank()) {
            sb.appendLine(bizLines)
        }
        sb.appendLine()
        sb.appendLine("ઓર્ડર નં: ${order.orderNo} | તારીખ: ${FormatUtils.formatDateDisplay(order.dateIso)} (${order.timeSlot.ifBlank { "સાંજે" }})")
        sb.appendLine("ઓર્ડર આપનારનું નામ: ${order.customerName}")
        sb.appendLine("મોબાઈલ નંબર: ${order.phone.ifBlank { "--" }}")
        sb.appendLine("શુભ પ્રસંગ: ${order.eventType.ifBlank { "--" }}")
        sb.appendLine("સમય: ${order.timeSlot.ifBlank { "સાંજે" }}")
        sb.appendLine("સ્થળ: ${order.venue.ifBlank { "--" }}")
        sb.appendLine("મહેમાનોની સંખ્યા: ${order.guests} વ્યક્તિ")
        if (matText.isNotBlank()) {
            sb.append(matText)
        }
        sb.appendLine()
        sb.appendLine("આઈટમ: ${order.flavor} (₹${FormatUtils.formatRate(order.rate)} × ${order.guests})")
        sb.appendLine("કુલ રકમ: ${FormatUtils.formatInr(order.revenue)}")
        sb.appendLine("એડવાન્સ જમા: ${FormatUtils.formatInr(order.advance)}")
        sb.append("બાકી રકમ: ${FormatUtils.formatInr(order.balance)}")
        return sb.toString()
    }

    fun shareToWhatsApp(context: Context, order: OrderEntity, bizInfo: BizInfo) {
        val text = buildWhatsAppMessage(order, bizInfo)
        try {
            val encoded = URLEncoder.encode(text, "UTF-8")
            val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(waIntent)
        } catch (_: ActivityNotFoundException) {
            shareViaChooser(context, text)
        } catch (_: Exception) {
            shareViaChooser(context, text)
        }
    }

    private fun shareViaChooser(context: Context, text: String) {
        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, "રસીદ શેર કરો").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.msg_share_error), Toast.LENGTH_SHORT).show()
        }
    }

    // Keep strong reference until print job starts so WebView is not GC'd prematurely
    private var activePrintWebView: WebView? = null

    fun printReceipt(context: Context, order: OrderEntity, bizInfo: BizInfo) {
        val html = buildPrintableHtml(order, bizInfo)
        val webView = WebView(context)
        activePrintWebView = webView
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null && view != null) {
                    val jobName = "ANVI_FRESH_${order.orderNo}"
                    val printAdapter = view.createPrintDocumentAdapter(jobName)
                    printManager.print(
                        jobName,
                        printAdapter,
                        PrintAttributes.Builder().build(),
                    )
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    private fun escape(raw: String): String = Html.escapeHtml(raw)

    private fun buildPrintableHtml(order: OrderEntity, bizInfo: BizInfo): String {
        val isLumpsum = order.flavor == AnviConstants.FLAVOR_LUMPSUM
        val matSection = if (isLumpsum) {
            val mat = OrderCalculator.calculateMaterials(order.guests)
            val rows = mat.items.joinToString("") {
                "<div style='display:flex;justify-content:space-between;border-bottom:1px solid #f2e1b3;padding:3px 0;'>" +
                    "<span style='color:#57534e;'>${escape(it.name)}:</span>" +
                    "<strong style='color:#8b3a00;'>${escape(it.qtyLabel)}</strong></div>"
            }
            """
            <div style="background:#fff8e7;border:1.5px solid #d97706;border-radius:12px;padding:10px;margin:12px 0;">
                <div style="font-weight:800;color:#8b3a00;border-bottom:1px solid #fcd34d;padding-bottom:4px;margin-bottom:6px;display:flex;justify-content:space-between;font-size:12px;">
                    <span>જરૂરી રો-મટીરીયલ વિગત (ગ્રાહકે લાવવાનું):</span>
                    <span>${order.guests} વ્યક્તિ</span>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:4px 16px;font-size:12px;">$rows</div>
            </div>
            """.trimIndent()
        } else {
            ""
        }

        val bizMeta = buildString {
            if (bizInfo.phone.isNotBlank()) {
                append("<div>${escape(bizInfo.phone.trim())}</div>")
            }
            if (bizInfo.address.isNotBlank()) {
                append("<div style='margin-top:3px;'>${escape(bizInfo.address.trim())}</div>")
            }
        }

        return """
        <!DOCTYPE html>
        <html lang="gu">
        <head>
            <meta charset="UTF-8"/>
            <style>
                body { font-family: sans-serif; color: #291807; padding: 18px; margin: 0; background: #fff; }
                .sheet { max-width: 480px; margin: 0 auto; border: 1.5px solid #e6c665; border-radius: 16px; padding: 18px; }
                .header { text-align: center; border-bottom: 1.5px dashed #d97706; padding-bottom: 12px; margin-bottom: 12px; }
                .brand-box { display: inline-block; background: #fff8e7; border: 2px solid #8b3a00; border-radius: 12px; padding: 6px 18px; }
                .brand-title { font-size: 20px; font-weight: 800; color: #8b3a00; letter-spacing: 1px; }
                .brand-sub { font-size: 12px; font-weight: 700; color: #92400e; }
                .tagline { font-size: 11px; color: #57534e; margin: 6px 0; }
                .biz-meta { font-size: 11px; font-weight: 700; background: #fffbeb; border: 1px solid #fde68a; border-radius: 8px; padding: 6px 10px; }
                .meta-row { display: flex; justify-content: space-between; font-size: 13px; font-weight: 800; margin-bottom: 10px; }
                .card { background: #fffdf5; border: 1.5px solid #e6c665; border-radius: 12px; padding: 10px 12px; font-size: 13px; line-height: 1.65; }
                table { width: 100%; border-collapse: collapse; margin-top: 12px; font-size: 13px; }
                th { text-align: left; color: #57534e; border-bottom: 1px solid #d6d3d1; padding: 6px 2px; }
                td { padding: 8px 2px; border-bottom: 1px dashed #d6d3d1; }
                .right { text-align: right; }
                .totals { margin-top: 12px; font-size: 13px; }
                .t-row { display: flex; justify-content: space-between; margin: 5px 0; font-weight: 700; }
                .bal-row { font-size: 16px; color: #8b3a00; font-weight: 800; padding-top: 4px; border-top: 1px solid #f2e1b3; }
            </style>
        </head>
        <body>
            <div class="sheet">
                <div class="header">
                    <div class="brand-box">
                        <div class="brand-title">ANVI FRESH</div>
                        <div class="brand-sub">પોપકોર્ન એન્ડ મુખવાસ</div>
                    </div>
                    <div class="tagline">શુભ પ્રસંગો માટે તાજા અને ગરમાગરમ પોપકોર્ન</div>
                    <div class="biz-meta">$bizMeta</div>
                </div>
                <div class="meta-row">
                    <div>ઓર્ડર નં: ${escape(order.orderNo)}</div>
                    <div>તારીખ: ${escape(FormatUtils.formatDateDisplay(order.dateIso))} (${escape(order.timeSlot.ifBlank { "સાંજે" })})</div>
                </div>
                <div class="card">
                    <div>ઓર્ડર આપનારનું નામ: <strong>${escape(order.customerName)}</strong></div>
                    <div>મોબાઈલ નંબર: <strong>${escape(order.phone.ifBlank { "--" })}</strong></div>
                    <div>શુભ પ્રસંગ: <strong>${escape(order.eventType.ifBlank { "--" })}</strong></div>
                    <div>સમય: <strong>${escape(order.timeSlot.ifBlank { "સાંજે" })}</strong></div>
                    <div>સ્થળ: <strong>${escape(order.venue.ifBlank { "--" })}</strong></div>
                    <div>મહેમાનોની સંખ્યા: <strong>${order.guests} વ્યક્તિ</strong></div>
                </div>
                $matSection
                <table>
                    <thead>
                        <tr><th>ફ્લેવર / આઈટમ</th><th class="right">ભાવ</th><th class="right">રકમ</th></tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td><strong>${escape(order.flavor)}</strong></td>
                            <td class="right">₹${escape(FormatUtils.formatRate(order.rate))} × ${order.guests}</td>
                            <td class="right"><strong>${escape(FormatUtils.formatInr(order.revenue))}</strong></td>
                        </tr>
                    </tbody>
                </table>
                <div class="totals">
                    <div class="t-row"><span>કુલ રકમ:</span><span>${escape(FormatUtils.formatInr(order.revenue))}</span></div>
                    <div class="t-row" style="color:#047857;"><span>એડવાન્સ જમા:</span><span>${escape(FormatUtils.formatInr(order.advance))}</span></div>
                    <div class="t-row bal-row"><span>બાકી રકમ:</span><span>${escape(FormatUtils.formatInr(order.balance))}</span></div>
                </div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }
}
