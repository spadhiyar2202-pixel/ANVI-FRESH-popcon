package com.example.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.BizInfo
import com.example.data.OrderEntity
import com.example.domain.AnviConstants
import com.example.domain.FormatUtils
import com.example.domain.OrderCalculator
import java.io.OutputStream
import kotlin.math.max

/**
 * Generates a crisp A4 vector PDF receipt matching the ANVI FRESH letterhead
 * using the bundled Noto Sans Gujarati typeface and StaticLayout for accurate
 * Gujarati ligature shaping.
 */
object ReceiptPdfGenerator {

    private const val PAGE_WIDTH = 595 // A4 width in pt (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in pt (72 dpi)
    private const val SHEET_MARGIN = 34f
    private const val SHEET_PADDING = 24f

    // Brand colors matching ReceiptDialog / HTML
    private const val COLOR_BROWN = 0xFF8B3A00.toInt()
    private const val COLOR_AMBER_RICH = 0xFFB45309.toInt()
    private const val COLOR_AMBER_GOLD = 0xFFD97706.toInt()
    private const val COLOR_AMBER_BORDER = 0xFFF2E1B3.toInt()
    private const val COLOR_RECEIPT_BORDER = 0xFFE6C665.toInt()
    private const val COLOR_WARM_CARD = 0xFFFFF8E7.toInt()
    private const val COLOR_RECEIPT_CARD = 0xFFFFFDF5.toInt()
    private const val COLOR_SOFT_META = 0xFFFEF3C7.toInt()
    private const val COLOR_TEXT = 0xFF291807.toInt()
    private const val COLOR_MUTED = 0xFF57534E.toInt()
    private const val COLOR_STONE_BORDER = 0xFFD6D3D1.toInt()
    private const val COLOR_EMERALD = 0xFF047857.toInt()
    private const val COLOR_WHITE = 0xFFFFFFFF.toInt()

    fun generateToStream(
        context: Context,
        order: OrderEntity,
        bizInfo: BizInfo,
        outputStream: OutputStream,
    ) {
        val gujRegular = ResourcesCompat.getFont(context, R.font.noto_sans_gujarati) ?: Typeface.SANS_SERIF
        val gujBold = Typeface.create(gujRegular, Typeface.BOLD)
        val interRegular = ResourcesCompat.getFont(context, R.font.inter) ?: Typeface.SANS_SERIF
        val interBold = Typeface.create(interRegular, Typeface.BOLD)

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        // White background
        canvas.drawColor(COLOR_WHITE)

        val contentLeft = SHEET_MARGIN + SHEET_PADDING
        val contentRight = PAGE_WIDTH - SHEET_MARGIN - SHEET_PADDING
        val contentWidth = (contentRight - contentLeft).toInt()

        var y = SHEET_MARGIN + SHEET_PADDING

        // --- Letterhead Brand Box ---
        val brandTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = interBold
            textSize = 22f
            color = COLOR_BROWN
            letterSpacing = 0.06f
            textAlign = Paint.Align.CENTER
        }
        val brandSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gujBold
            textSize = 11.5f
            color = COLOR_AMBER_RICH
            textAlign = Paint.Align.CENTER
        }

        val brandBoxWidth = 220f
        val brandBoxHeight = 56f
        val brandBoxLeft = (PAGE_WIDTH - brandBoxWidth) / 2f
        val brandRect = RectF(brandBoxLeft, y, brandBoxLeft + brandBoxWidth, y + brandBoxHeight)
        drawRoundedBox(canvas, brandRect, 14f, COLOR_WARM_CARD, COLOR_BROWN, 2f)

        canvas.drawText("ANVI FRESH", PAGE_WIDTH / 2f, y + 27f, brandTitlePaint)
        canvas.drawText("પોપકોર્ન એન્ડ મુખવાસ", PAGE_WIDTH / 2f, y + 45f, brandSubPaint)
        y += brandBoxHeight + 12f

        // Tagline
        y = drawStaticText(
            canvas = canvas,
            text = "શુભ પ્રસંગો માટે તાજા અને ગરમાગરમ પોપકોર્ન",
            x = contentLeft,
            y = y,
            width = contentWidth,
            textSize = 10.5f,
            color = COLOR_MUTED,
            typeface = gujRegular,
            alignment = Layout.Alignment.ALIGN_CENTER,
        ) + 8f

        // Biz phone & address pill
        val metaLines = buildList {
            if (bizInfo.phone.isNotBlank()) add("સંપર્ક: ${bizInfo.phone.trim()}")
            if (bizInfo.address.isNotBlank()) add("સરનામું: ${bizInfo.address.trim()}")
        }
        if (metaLines.isNotEmpty()) {
            val metaText = metaLines.joinToString("\n")
            val metaPaint = createTextPaint(10.5f, COLOR_TEXT, gujBold)
            val metaInnerWidth = contentWidth - 24
            val metaLayout = buildLayout(metaText, metaPaint, metaInnerWidth, Layout.Alignment.ALIGN_CENTER, 1.25f)
            val metaHeight = metaLayout.height + 16f
            val metaRect = RectF(contentLeft, y, contentRight, y + metaHeight)
            drawRoundedBox(canvas, metaRect, 10f, COLOR_SOFT_META, COLOR_AMBER_BORDER, 1f)
            canvas.save()
            canvas.translate(contentLeft + 12f, y + 8f)
            metaLayout.draw(canvas)
            canvas.restore()
            y += metaHeight + 14f
        } else {
            y += 6f
        }

        // Dashed Amber Divider
        drawDashedLine(canvas, contentLeft, y, contentRight, COLOR_AMBER_GOLD, 1.5f)
        y += 14f

        // Order No & Date Row
        val metaRowPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gujBold
            textSize = 11.5f
            color = COLOR_TEXT
        }
        canvas.drawText("ઓર્ડર નં: ${order.orderNo}", contentLeft, y + 12f, metaRowPaint)
        val dateText = "તારીખ: ${FormatUtils.formatDateDisplay(order.dateIso)} (${order.timeSlot.ifBlank { "સાંજે" }})"
        val dateWidth = metaRowPaint.measureText(dateText)
        canvas.drawText(dateText, contentRight - dateWidth, y + 12f, metaRowPaint)
        y += 28f

        // --- Customer Info Card ---
        val infoPairs = listOf(
            "ઓર્ડર આપનારનું નામ:" to order.customerName,
            "મોબાઈલ નંબર:" to order.phone.ifBlank { "--" },
            "શુભ પ્રસંગ:" to order.eventType.ifBlank { "--" },
            "સમય:" to order.timeSlot.ifBlank { "સાંજે" },
            "સ્થળ:" to order.venue.ifBlank { "--" },
            "મહેમાનોની સંખ્યા:" to "${order.guests} વ્યક્તિ",
        )
        val cardInnerLeft = contentLeft + 16f
        val cardInnerWidth = contentWidth - 32
        var infoHeight = 14f
        val infoLayouts = infoPairs.map { (label, value) ->
            val labelText = "$label "
            val labelPaint = createTextPaint(11.5f, COLOR_MUTED, gujRegular)
            val valPaint = createTextPaint(11.5f, COLOR_TEXT, gujBold)
            val labelW = labelPaint.measureText(labelText)
            val availW = max(80, (cardInnerWidth - labelW).toInt())
            val valLayout = buildLayout(value, valPaint, availW, Layout.Alignment.ALIGN_NORMAL, 1.15f)
            infoHeight += max(18f, valLayout.height.toFloat()) + 6f
            Triple(labelText, labelPaint, labelW to valLayout)
        }
        infoHeight += 8f

        val infoRect = RectF(contentLeft, y, contentRight, y + infoHeight)
        drawRoundedBox(canvas, infoRect, 14f, COLOR_RECEIPT_CARD, COLOR_RECEIPT_BORDER, 1.4f)

        var rowY = y + 14f
        for ((labelText, labelPaint, pair) in infoLayouts) {
            val (labelW, valLayout) = pair
            val baselineOffset = -valLayout.getLineAscent(0).toFloat()
            canvas.drawText(labelText, cardInnerLeft, rowY + baselineOffset, labelPaint)
            canvas.save()
            canvas.translate(cardInnerLeft + labelW, rowY)
            valLayout.draw(canvas)
            canvas.restore()
            rowY += max(18f, valLayout.height.toFloat()) + 6f
        }
        y += infoHeight + 16f

        // --- Conditional Raw Material Checklist (ONLY for ઉચક મજૂરી) ---
        val isLumpsum = order.flavor == AnviConstants.FLAVOR_LUMPSUM
        if (isLumpsum) {
            val mat = OrderCalculator.calculateMaterials(order.guests)
            val rows = mat.items.chunked(2)
            val boxHeaderHeight = 28f
            val rowHeight = 20f
            val matBoxHeight = boxHeaderHeight + rows.size * rowHeight + 14f
            val matRect = RectF(contentLeft, y, contentRight, y + matBoxHeight)
            drawRoundedBox(canvas, matRect, 12f, COLOR_WARM_CARD, COLOR_AMBER_GOLD, 1.2f)

            val matTitlePaint = createTextPaint(10.5f, COLOR_BROWN, gujBold)
            canvas.drawText(
                "જરૂરી રો-મટીરીયલ વિગત (ગ્રાહકે લાવવાનું):",
                contentLeft + 12f,
                y + 18f,
                matTitlePaint,
            )
            val guestBadgeText = "${order.guests} વ્યક્તિ"
            val guestBadgePaint = createTextPaint(10f, COLOR_BROWN, gujBold)
            val gW = guestBadgePaint.measureText(guestBadgeText) + 14f
            val badgeRect = RectF(contentRight - 12f - gW, y + 6f, contentRight - 12f, y + 23f)
            drawRoundedBox(canvas, badgeRect, 5f, COLOR_WHITE, COLOR_AMBER_GOLD, 0.8f)
            canvas.drawText(guestBadgeText, badgeRect.left + 7f, y + 18f, guestBadgePaint)

            val linePaint = Paint().apply {
                color = COLOR_AMBER_BORDER
                strokeWidth = 1f
            }
            canvas.drawLine(contentLeft + 10f, y + 28f, contentRight - 10f, y + 28f, linePaint)

            var matY = y + 44f
            val colGap = 20f
            val colW = (contentWidth - 24f - colGap) / 2f
            val matNamePaint = createTextPaint(10.5f, COLOR_MUTED, gujRegular)
            val matQtyPaint = createTextPaint(10.5f, COLOR_BROWN, interBold)

            for (pair in rows) {
                pair.forEachIndexed { idx, item ->
                    val colLeft = contentLeft + 12f + idx * (colW + colGap)
                    val colRight = colLeft + colW
                    canvas.drawText("${item.name}:", colLeft, matY, matNamePaint)
                    val qW = matQtyPaint.measureText(item.qtyLabel)
                    canvas.drawText(item.qtyLabel, colRight - qW, matY, matQtyPaint)
                }
                matY += rowHeight
            }
            y += matBoxHeight + 16f
        }

        // --- Line Item Table ---
        val colHeaderPaint = createTextPaint(11f, COLOR_MUTED, gujBold)
        canvas.drawText("ફ્લેવર / આઈટમ", contentLeft, y + 12f, colHeaderPaint)
        val priceHeader = "ભાવ"
        val amtHeader = "રકમ"
        val amtColRight = contentRight
        val priceColRight = contentRight - 110f
        canvas.drawText(priceHeader, priceColRight - colHeaderPaint.measureText(priceHeader), y + 12f, colHeaderPaint)
        canvas.drawText(amtHeader, amtColRight - colHeaderPaint.measureText(amtHeader), y + 12f, colHeaderPaint)
        y += 20f

        val solidLinePaint = Paint().apply {
            color = COLOR_STONE_BORDER
            strokeWidth = 1f
        }
        canvas.drawLine(contentLeft, y, contentRight, y, solidLinePaint)
        y += 12f

        val itemNamePaint = createTextPaint(12f, COLOR_TEXT, gujBold)
        val itemLayout = buildLayout(order.flavor, itemNamePaint, (contentWidth - 210), Layout.Alignment.ALIGN_NORMAL, 1.15f)
        canvas.save()
        canvas.translate(contentLeft, y)
        itemLayout.draw(canvas)
        canvas.restore()

        val rateQtyText = "₹${FormatUtils.formatRate(order.rate)} × ${order.guests}"
        val rateQtyPaint = createTextPaint(11.5f, COLOR_MUTED, interRegular)
        val amtText = FormatUtils.formatInr(order.revenue)
        val amtPaint = createTextPaint(12f, COLOR_TEXT, interBold)

        val baseline = y - itemLayout.getLineAscent(0).toFloat()
        canvas.drawText(rateQtyText, priceColRight - rateQtyPaint.measureText(rateQtyText), baseline, rateQtyPaint)
        canvas.drawText(amtText, amtColRight - amtPaint.measureText(amtText), baseline, amtPaint)

        y += max(22f, itemLayout.height.toFloat()) + 12f
        drawDashedLine(canvas, contentLeft, y, contentRight, COLOR_STONE_BORDER, 1f)
        y += 18f

        // --- Totals Section ---
        y = drawTotalRow(canvas, "કુલ રકમ:", FormatUtils.formatInr(order.revenue), contentLeft, contentRight, y, COLOR_TEXT, 12.5f, gujBold, interBold)
        y = drawTotalRow(canvas, "એડવાન્સ જમા:", FormatUtils.formatInr(order.advance), contentLeft, contentRight, y, COLOR_EMERALD, 12.5f, gujBold, interBold)
        y += 6f
        canvas.drawLine(contentLeft, y - 6f, contentRight, y - 6f, Paint().apply {
            color = COLOR_AMBER_BORDER
            strokeWidth = 1f
        })
        y = drawTotalRow(canvas, "બાકી રકમ:", FormatUtils.formatInr(order.balance), contentLeft, contentRight, y + 4f, COLOR_BROWN, 15.5f, gujBold, interBold)

        // Footer inside sheet
        val sheetBottom = max(y + 32f, 440f).coerceAtMost(PAGE_HEIGHT - SHEET_MARGIN)
        val sheetRect = RectF(SHEET_MARGIN, SHEET_MARGIN, PAGE_WIDTH - SHEET_MARGIN, sheetBottom)
        // Draw outer receipt card border on top (stroke only)
        val outerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = COLOR_RECEIPT_BORDER
            strokeWidth = 1.6f
        }
        canvas.drawRoundRect(sheetRect, 18f, 18f, outerBorderPaint)

        // Subtle footer credit
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = gujRegular
            textSize = 9.5f
            color = COLOR_MUTED
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "આભાર! • ANVI FRESH - પોપકોર્ન એન્ડ મુખવાસ • પાલનપુર",
            PAGE_WIDTH / 2f,
            sheetBottom - 14f,
            footerPaint,
        )

        document.finishPage(page)
        outputStream.use { out ->
            document.writeTo(out)
        }
        document.close()
    }

    private fun drawTotalRow(
        canvas: Canvas,
        label: String,
        value: String,
        left: Float,
        right: Float,
        y: Float,
        color: Int,
        textSize: Float,
        labelTypeface: Typeface,
        valueTypeface: Typeface,
    ): Float {
        val lPaint = createTextPaint(textSize, color, labelTypeface)
        val vPaint = createTextPaint(textSize, color, valueTypeface)
        val baseline = y + textSize
        canvas.drawText(label, left, baseline, lPaint)
        canvas.drawText(value, right - vPaint.measureText(value), baseline, vPaint)
        return y + textSize + 12f
    }

    private fun drawRoundedBox(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        fillColor: Int,
        strokeColor: Int,
        strokeWidth: Float,
    ) {
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = fillColor
        }
        canvas.drawRoundRect(rect, radius, radius, fillPaint)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = strokeColor
            this.strokeWidth = strokeWidth
        }
        canvas.drawRoundRect(rect, radius, radius, strokePaint)
    }

    private fun drawDashedLine(
        canvas: Canvas,
        startX: Float,
        y: Float,
        endX: Float,
        color: Int,
        strokeWidth: Float,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.color = color
            this.strokeWidth = strokeWidth
            pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
        }
        canvas.drawLine(startX, y, endX, y, paint)
    }

    private fun createTextPaint(size: Float, color: Int, typeface: Typeface): TextPaint {
        return TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.textSize = size
            this.color = color
            this.typeface = typeface
        }
    }

    private fun buildLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        lineSpacingMult: Float,
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, max(1, width))
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
    }

    private fun drawStaticText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        textSize: Float,
        color: Int,
        typeface: Typeface,
        alignment: Layout.Alignment,
    ): Float {
        val paint = createTextPaint(textSize, color, typeface)
        val layout = buildLayout(text, paint, width, alignment, 1.2f)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height
    }
}
