package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Store
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BizInfo
import com.example.domain.DashboardSummary
import com.example.domain.FormatUtils
import com.example.ui.components.AnviBadge
import com.example.ui.components.AnviCard
import com.example.ui.components.AnviSectionHeader
import com.example.ui.components.AnviTextField
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberRich
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldLightText
import com.example.ui.theme.EspressoText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.RoseBorder
import com.example.ui.theme.RoseDark
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.StoneMuted

@Composable
fun DashboardScreen(
    summary: DashboardSummary,
    bizInfo: BizInfo,
    onBizPhoneChange: (String) -> Unit,
    onBizAddressChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Card 1: Total Accounting Dashboard (2x2 Grid)
            AnviCard {
                AnviSectionHeader(title = stringResource(R.string.sec_dashboard_title))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DashStatTile(
                        label = stringResource(R.string.lbl_dash_rev),
                        value = FormatUtils.formatInr(summary.totalRevenue),
                        containerColor = CreamWarmCard,
                        borderColor = AmberBorder,
                        labelColor = StoneMuted,
                        valueColor = RoastedBrown,
                        modifier = Modifier.weight(1f),
                    )
                    DashStatTile(
                        label = stringResource(R.string.lbl_dash_mat),
                        value = FormatUtils.formatInr(summary.totalMaterialCost),
                        containerColor = AmberSoft.copy(alpha = 0.65f),
                        borderColor = AmberBorder,
                        labelColor = Color(0xFF78350F),
                        valueColor = AmberRich,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DashStatTile(
                        label = stringResource(R.string.lbl_dash_ops),
                        value = FormatUtils.formatInr(summary.totalOpsCost),
                        containerColor = RoseSoft,
                        borderColor = RoseBorder,
                        labelColor = RoseDark,
                        valueColor = RosePrimary,
                        modifier = Modifier.weight(1f),
                    )
                    DashStatTile(
                        label = stringResource(R.string.lbl_dash_net),
                        value = FormatUtils.formatInr(summary.totalNetProfit),
                        containerColor = EmeraldDark,
                        borderColor = EmeraldDark,
                        labelColor = EmeraldLightText,
                        valueColor = AmberLight,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Card 2: Monthly Machine Rent Report
            AnviCard(containerColor = CreamWarmCard, borderColor = AmberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.sec_monthly_mach_title),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoastedBrown,
                        modifier = Modifier.weight(1f),
                    )
                    AnviBadge(
                        text = "કુલ મશીન ભાડું: ${FormatUtils.formatInr(summary.totalMachineRent)}",
                        containerColor = RoastedBrown,
                        contentColor = AmberLight,
                        borderColor = null,
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, AmberBorder, RoundedCornerShape(12.dp)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AmberSoft.copy(alpha = 0.8f))
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.col_month),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoastedBrown,
                            modifier = Modifier.weight(1.2f),
                        )
                        Text(
                            text = stringResource(R.string.col_orders),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoastedBrown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.75f),
                        )
                        Text(
                            text = stringResource(R.string.col_machines),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoastedBrown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(0.75f),
                        )
                        Text(
                            text = stringResource(R.string.col_mach_rent),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = RoastedBrown,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1.1f),
                        )
                    }

                    if (summary.monthlyReports.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.empty_mach_report),
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = StoneMuted.copy(alpha = 0.65f),
                            )
                        }
                    } else {
                        summary.monthlyReports.forEachIndexed { idx, row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = row.monthKey,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = EspressoText,
                                    modifier = Modifier.weight(1.2f),
                                )
                                Text(
                                    text = row.orderCount.toString(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = EspressoText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(0.75f),
                                )
                                Text(
                                    text = row.machineCount.toString(),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = RoastedBrown,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(0.75f),
                                )
                                Text(
                                    text = FormatUtils.formatInr(row.machineRent),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = InterFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = RoastedBrown,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(1.1f),
                                )
                            }
                            if (idx < summary.monthlyReports.lastIndex) {
                                HorizontalDivider(color = AmberSoft)
                            }
                        }
                    }
                }
            }

            // Card 3: Business Letterhead Settings
            AnviCard {
                AnviSectionHeader(
                    title = stringResource(R.string.sec_biz_settings_title),
                    icon = Icons.Rounded.Store,
                )

                AnviTextField(
                    label = stringResource(R.string.lbl_biz_phone),
                    value = bizInfo.phone,
                    onValueChange = onBizPhoneChange,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 4,
                    fontWeight = FontWeight.Bold,
                    testTag = "input_biz_phone",
                )

                AnviTextField(
                    label = stringResource(R.string.lbl_biz_address),
                    value = bizInfo.address,
                    onValueChange = onBizAddressChange,
                    singleLine = false,
                    minLines = 1,
                    maxLines = 3,
                    fontWeight = FontWeight.Bold,
                    testTag = "input_biz_address",
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun DashStatTile(
    label: String,
    value: String,
    containerColor: Color,
    borderColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            maxLines = 1,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
            ),
            color = valueColor,
            maxLines = 1,
        )
    }
}
