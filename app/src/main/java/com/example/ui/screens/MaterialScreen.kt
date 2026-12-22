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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Engineering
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.FormatUtils
import com.example.ui.OrderFormState
import com.example.ui.components.AnviBadge
import com.example.ui.components.AnviCard
import com.example.ui.components.AnviSectionHeader
import com.example.ui.components.AnviTextField
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.EspressoText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.StoneBg
import com.example.ui.theme.StoneBorder
import com.example.ui.theme.StoneMuted

@Composable
fun MaterialScreen(
    formState: OrderFormState,
    onWorkersChange: (String) -> Unit,
    onMachinesChange: (String) -> Unit,
    onVehicleCostChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = formState.stats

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
            // Card 1: Raw Material Calculation Table
            AnviCard {
                AnviSectionHeader(
                    title = stringResource(R.string.sec_material_title),
                    trailingContent = {
                        AnviBadge(
                            text = "મહેમાન: ${stats.guests}",
                            containerColor = AmberSoft,
                            contentColor = RoastedBrown,
                            borderColor = AmberBorder,
                        )
                    },
                )

                if (stats.isLumpsum) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CreamWarmCard)
                            .border(1.dp, AmberGold, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.note_lumpsum_material),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = RoastedBrown,
                        )
                    }
                }

                // Table header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(CreamWarmCard)
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.col_item),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoastedBrown,
                        modifier = Modifier.weight(1.1f),
                    )
                    Text(
                        text = stringResource(R.string.col_rate),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoastedBrown,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.col_qty),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoastedBrown,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1.1f),
                    )
                    Text(
                        text = stringResource(R.string.col_amount),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = RoastedBrown,
                        textAlign = TextAlign.End,
                        modifier = Modifier.weight(1f),
                    )
                }

                stats.materialBreakdown.items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = EspressoText,
                            modifier = Modifier.weight(1.1f),
                        )
                        Text(
                            text = item.rateLabel,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = InterFontFamily),
                            color = StoneMuted,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = item.qtyLabel,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = RoastedBrown,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1.1f),
                        )
                        Text(
                            text = FormatUtils.formatInr(if (stats.isLumpsum) 0 else item.cost),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = EspressoText,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (index < stats.materialBreakdown.items.lastIndex) {
                        HorizontalDivider(color = AmberSoft, thickness = 1.dp)
                    }
                }

                // Total bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoastedBrown)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.lbl_total_mat_cost),
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberSoft,
                    )
                    Text(
                        text = FormatUtils.formatInr(stats.matCost),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = AmberLight,
                    )
                }
            }

            // Card 2: Labor, Machine & Vehicle Expense Card
            AnviCard(containerColor = CreamWarmCard, borderColor = AmberBorder) {
                AnviSectionHeader(
                    title = stringResource(R.string.sec_ops_title),
                    icon = Icons.Rounded.Engineering,
                )

                // Workers row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, AmberBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_workers),
                        value = formState.workersText,
                        onValueChange = onWorkersChange,
                        keyboardType = KeyboardType.Number,
                        textColor = RoastedBrown,
                        borderColor = AmberGold,
                        containerColor = CreamWarmCard,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1.1f),
                        testTag = "input_workers",
                    )
                    ReadOnlyValueBox(
                        label = stringResource(R.string.lbl_workers_total),
                        value = FormatUtils.formatInr(stats.workerCost),
                        modifier = Modifier.weight(0.9f),
                    )
                }

                // Machines row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, AmberBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_machines),
                        value = formState.machinesText,
                        onValueChange = onMachinesChange,
                        keyboardType = KeyboardType.Number,
                        textColor = RoastedBrown,
                        borderColor = AmberGold,
                        containerColor = CreamWarmCard,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1.1f),
                        testTag = "input_machines",
                    )
                    ReadOnlyValueBox(
                        label = stringResource(R.string.lbl_machines_total),
                        value = FormatUtils.formatInr(stats.machineCost),
                        modifier = Modifier.weight(0.9f),
                    )
                }

                // Vehicle cost
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(1.dp, AmberBorder, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_vehicle),
                        value = formState.vehicleCostText,
                        onValueChange = onVehicleCostChange,
                        keyboardType = KeyboardType.Number,
                        textColor = RoastedBrown,
                        borderColor = AmberGold,
                        containerColor = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        testTag = "input_vehicle",
                    )
                }

                // Ops Total bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(RoastedBrown)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.lbl_ops_total),
                        style = MaterialTheme.typography.labelLarge,
                        color = AmberSoft,
                    )
                    Text(
                        text = FormatUtils.formatInr(stats.opsCost),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = AmberLight,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun ReadOnlyValueBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = StoneMuted,
            maxLines = 1,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(StoneBg)
                .border(1.dp, StoneBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.5.sp,
                ),
                color = EspressoText,
            )
        }
    }
}
