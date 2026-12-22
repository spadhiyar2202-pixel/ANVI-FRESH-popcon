package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BizInfo
import com.example.data.OrderEntity
import com.example.domain.AnviConstants
import com.example.domain.FormatUtils
import com.example.domain.OrderCalculator
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberReceiptBorder
import com.example.ui.theme.AmberRich
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CreamReceiptCard
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EmeraldStrong
import com.example.ui.theme.EspressoText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.StoneBg
import com.example.ui.theme.StoneBorder
import com.example.ui.theme.StoneMuted

@Composable
fun ReceiptDialog(
    order: OrderEntity,
    bizInfo: BizInfo,
    isGeneratingPdf: Boolean = false,
    onDownloadPdf: () -> Unit,
    onPrint: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onDismiss: () -> Unit,
) {
    val isLumpsum = order.flavor == AnviConstants.FLAVOR_LUMPSUM
    val materialBreakdown = if (isLumpsum) OrderCalculator.calculateMaterials(order.guests) else null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            border = BorderStroke(1.dp, AmberBorder),
            shadowElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("receipt_modal"),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Scrollable Receipt Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Letterhead
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CreamWarmCard,
                            border = BorderStroke(2.dp, RoastedBrown),
                            shadowElevation = 1.dp,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.brand_title),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.2.sp,
                                    ),
                                    color = RoastedBrown,
                                )
                                Text(
                                    text = "પોપકોર્ન એન્ડ મુખવાસ",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = AmberRich,
                                )
                            }
                        }

                        Text(
                            text = stringResource(R.string.brand_tagline),
                            style = MaterialTheme.typography.labelMedium,
                            color = StoneMuted,
                            textAlign = TextAlign.Center,
                        )

                        if (bizInfo.phone.isNotBlank() || bizInfo.address.isNotBlank()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AmberSoft.copy(alpha = 0.55f))
                                    .border(1.dp, AmberBorder, RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                if (bizInfo.phone.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Phone,
                                            contentDescription = null,
                                            tint = AmberRich,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = bizInfo.phone.trim(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                            color = EspressoText,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                                if (bizInfo.address.isNotBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = AmberRich,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = bizInfo.address.trim(),
                                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                                            color = EspressoText,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    DashedDivider(color = AmberGold)

                    // Order No & Date row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${stringResource(R.string.rec_order_no)} ${order.orderNo}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = EspressoText,
                        )
                        Text(
                            text = "${stringResource(R.string.rec_date)} ${FormatUtils.formatDateDisplay(order.dateIso)} (${order.timeSlot.ifBlank { "સાંજે" }})",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = EspressoText,
                        )
                    }

                    // Customer Info Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(CreamReceiptCard)
                            .border(1.5.dp, AmberReceiptBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ReceiptInfoLine("ઓર્ડર આપનારનું નામ:", order.customerName)
                        ReceiptInfoLine("મોબાઈલ નંબર:", order.phone.ifBlank { "--" })
                        ReceiptInfoLine("શુભ પ્રસંગ:", order.eventType.ifBlank { "--" })
                        ReceiptInfoLine("સમય:", order.timeSlot.ifBlank { "સાંજે" })
                        ReceiptInfoLine("સ્થળ:", order.venue.ifBlank { "--" })
                        ReceiptInfoLine("મહેમાનોની સંખ્યા:", "${order.guests} વ્યક્તિ")
                    }

                    // Conditional Raw Material List (ONLY when "ઉચક મજૂરી" is selected)
                    if (isLumpsum && materialBreakdown != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(CreamWarmCard)
                                .border(1.dp, AmberGold, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Inventory2,
                                        contentDescription = null,
                                        tint = RoastedBrown,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = stringResource(R.string.rec_mat_title),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = RoastedBrown,
                                    )
                                }
                                AnviBadge(
                                    text = "${order.guests} વ્યક્તિ",
                                    containerColor = Color.White,
                                    contentColor = RoastedBrown,
                                    borderColor = AmberGold,
                                )
                            }
                            HorizontalDivider(color = AmberBorder)

                            val rows = materialBreakdown.items.chunked(2)
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    pair.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 2.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "${item.name}:",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = StoneMuted,
                                            )
                                            Text(
                                                text = item.qtyLabel,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontFamily = InterFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                ),
                                                color = RoastedBrown,
                                            )
                                        }
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    // Line item table
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.rec_col_flavor),
                                style = MaterialTheme.typography.labelMedium,
                                color = StoneMuted,
                                modifier = Modifier.weight(1.6f),
                            )
                            Text(
                                text = stringResource(R.string.rec_col_price),
                                style = MaterialTheme.typography.labelMedium,
                                color = StoneMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = stringResource(R.string.rec_col_amt),
                                style = MaterialTheme.typography.labelMedium,
                                color = StoneMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.95f),
                            )
                        }
                        HorizontalDivider(color = StoneBorder)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = order.flavor,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = EspressoText,
                                modifier = Modifier.weight(1.6f),
                            )
                            Text(
                                text = "₹${FormatUtils.formatRate(order.rate)} × ${order.guests}",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                                color = StoneMuted,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = FormatUtils.formatInr(order.revenue),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = EspressoText,
                                textAlign = TextAlign.End,
                                modifier = Modifier.weight(0.95f),
                            )
                        }
                        DashedDivider(color = StoneBorder)
                    }

                    // Totals
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        ReceiptTotalRow(
                            label = stringResource(R.string.rec_total),
                            value = FormatUtils.formatInr(order.revenue),
                            color = EspressoText,
                            isEmphasis = false,
                        )
                        ReceiptTotalRow(
                            label = stringResource(R.string.rec_advance),
                            value = FormatUtils.formatInr(order.advance),
                            color = EmeraldStrong,
                            isEmphasis = false,
                        )
                        ReceiptTotalRow(
                            label = stringResource(R.string.rec_balance),
                            value = FormatUtils.formatInr(order.balance),
                            color = RoastedBrown,
                            isEmphasis = true,
                        )
                    }
                }

                // Bottom Modal Actions (2x2 clean grid for comfortable Gujarati labels)
                HorizontalDivider(color = StoneBorder)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StoneBg)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onDownloadPdf,
                            enabled = !isGeneratingPdf,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberRich,
                                contentColor = Color.White,
                                disabledContainerColor = AmberRich.copy(alpha = 0.6f),
                                disabledContentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 48.dp)
                                .testTag("receipt_pdf_download_button"),
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_download_pdf),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                maxLines = 1,
                            )
                        }

                        Button(
                            onClick = onShareWhatsApp,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("receipt_whatsapp_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_whatsapp),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = InterFontFamily,
                                    fontSize = 12.5.sp,
                                ),
                                maxLines = 1,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onPrint,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoastedBrown,
                                contentColor = Color.White,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.15f)
                                .heightIn(min = 48.dp)
                                .testTag("receipt_print_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Print,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_print),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                maxLines = 1,
                            )
                        }

                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFE7E5E4),
                                contentColor = EspressoText,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("receipt_close_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.btn_close),
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReceiptInfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "$label ",
            style = MaterialTheme.typography.bodySmall,
            color = StoneMuted,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = EspressoText,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ReceiptTotalRow(
    label: String,
    value: String,
    color: Color,
    isEmphasis: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (isEmphasis) 3.dp else 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (isEmphasis) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold)
            else MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = color,
        )
        Text(
            text = value,
            style = (if (isEmphasis) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall).copy(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = color,
        )
    }
}

@Composable
private fun DashedDivider(color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
        )
    }
}
