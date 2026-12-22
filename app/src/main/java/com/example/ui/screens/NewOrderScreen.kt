package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AnviConstants
import com.example.domain.FormatUtils
import com.example.ui.OrderFormState
import com.example.ui.components.AnviBadge
import com.example.ui.components.AnviCard
import com.example.ui.components.AnviDropdownField
import com.example.ui.components.AnviSectionHeader
import com.example.ui.components.AnviTextField
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberRich
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.EmeraldBorder
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldSoft
import com.example.ui.theme.EmeraldStrong
import com.example.ui.theme.EspressoText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.StoneBorder
import com.example.ui.theme.StoneMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewOrderScreen(
    formState: OrderFormState,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onDateChange: (String) -> Unit,
    onTimeChange: (String) -> Unit,
    onEventTypeChange: (String) -> Unit,
    onVenueChange: (String) -> Unit,
    onGuestsChange: (String) -> Unit,
    onFlavorChange: (String) -> Unit,
    onRateChange: (String) -> Unit,
    onAdvanceChange: (String) -> Unit,
    onPreviewReceipt: () -> Unit,
    onSaveOrder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stats = formState.stats
    var showDatePicker by remember { mutableStateOf(false) }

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
            // Card 1: Customer & Event Form
            AnviCard {
                AnviSectionHeader(
                    title = stringResource(R.string.sec_customer_title),
                    icon = Icons.Rounded.EditNote,
                    trailingContent = {
                        AnviBadge(
                            text = formState.orderNo,
                            containerColor = AmberSoft,
                            contentColor = RoastedBrown,
                            borderColor = AmberGold,
                            modifier = Modifier.testTag("order_no_badge"),
                        )
                    },
                )

                // Customer Name + Phone
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_customer_name),
                        value = formState.customerName,
                        onValueChange = onNameChange,
                        placeholder = stringResource(R.string.hint_customer_name),
                        modifier = Modifier.weight(1f),
                        testTag = "input_customer_name",
                    )
                    AnviTextField(
                        label = stringResource(R.string.lbl_phone),
                        value = formState.phone,
                        onValueChange = onPhoneChange,
                        placeholder = stringResource(R.string.hint_phone),
                        keyboardType = KeyboardType.Phone,
                        modifier = Modifier.weight(1f),
                        testTag = "input_phone",
                    )
                }

                // Event Date + Time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DatePickerField(
                        label = stringResource(R.string.lbl_event_date),
                        dateIso = formState.dateIso,
                        onClick = { showDatePicker = true },
                        modifier = Modifier.weight(1f),
                    )
                    AnviDropdownField(
                        label = stringResource(R.string.lbl_event_time),
                        selectedValue = formState.timeSlot,
                        options = AnviConstants.TIME_SLOTS,
                        onOptionSelected = onTimeChange,
                        modifier = Modifier.weight(1f),
                        testTag = "dropdown_time_slot",
                    )
                }

                // Guests + Event Type
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_guests),
                        value = formState.guestsText,
                        onValueChange = onGuestsChange,
                        keyboardType = KeyboardType.Number,
                        textColor = RoastedBrown,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                        testTag = "input_guests",
                    )
                    AnviDropdownField(
                        label = stringResource(R.string.lbl_event_type),
                        selectedValue = formState.eventType,
                        options = AnviConstants.EVENT_TYPES,
                        onOptionSelected = onEventTypeChange,
                        modifier = Modifier.weight(1f),
                        testTag = "dropdown_event_type",
                    )
                }

                // Venue
                AnviTextField(
                    label = stringResource(R.string.lbl_venue),
                    value = formState.venue,
                    onValueChange = onVenueChange,
                    placeholder = stringResource(R.string.hint_venue),
                    singleLine = false,
                    minLines = 1,
                    maxLines = 2,
                    testTag = "input_venue",
                )

                // Flavor / Item Dropdown (full width for readability on Gujarati labels)
                AnviDropdownField(
                    label = stringResource(R.string.lbl_flavor),
                    selectedValue = formState.flavor,
                    options = AnviConstants.FLAVORS,
                    onOptionSelected = onFlavorChange,
                    textColor = EspressoText,
                    testTag = "dropdown_flavor",
                )

                // Rate + Advance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnviTextField(
                        label = stringResource(R.string.lbl_rate),
                        value = formState.rateText,
                        onValueChange = onRateChange,
                        keyboardType = KeyboardType.Decimal,
                        labelColor = RoastedBrown,
                        textColor = RoastedBrown,
                        borderColor = AmberGold,
                        focusedBorderColor = RoastedBrown,
                        containerColor = CreamWarmCard,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                        testTag = "input_rate",
                    )
                    AnviTextField(
                        label = stringResource(R.string.lbl_advance),
                        value = formState.advanceText,
                        onValueChange = onAdvanceChange,
                        keyboardType = KeyboardType.Number,
                        labelColor = EmeraldStrong,
                        textColor = EmeraldDark,
                        borderColor = EmeraldBorder,
                        focusedBorderColor = EmeraldStrong,
                        containerColor = EmeraldSoft.copy(alpha = 0.55f),
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f),
                        testTag = "input_advance",
                    )
                }
            }

            // Card 2: Lumpsum Calculation Card (Shown ONLY when "ઉચક મજૂરી" is selected)
            AnimatedVisibility(
                visible = stats.isLumpsum,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                AnviCard(
                    containerColor = CreamWarmCard,
                    borderColor = AmberGold,
                    borderWidth = 1.5.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.lbl_lumpsum_calc_title),
                            style = MaterialTheme.typography.labelLarge,
                            color = RoastedBrown,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        AnviBadge(
                            text = FormatUtils.formatInr(stats.revenue),
                            containerColor = Color.White,
                            contentColor = RoastedBrown,
                            borderColor = AmberGold,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .border(1.dp, AmberBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.lbl_lumpsum_net),
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = StoneMuted,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = FormatUtils.formatInr(stats.lumpsumNet),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = if (stats.lumpsumNet >= 0) EmeraldStrong else RosePrimary,
                        )
                    }
                }
            }

            // Card 3: Order Summary & Action Buttons
            AnviCard {
                SummaryRow(
                    label = stringResource(R.string.lbl_total_bill),
                    value = FormatUtils.formatInr(stats.revenue),
                    labelColor = StoneMuted,
                    valueColor = EspressoText,
                )

                AnimatedVisibility(visible = !stats.isLumpsum) {
                    SummaryRow(
                        label = stringResource(R.string.lbl_raw_material_cost),
                        value = "- ${FormatUtils.formatInr(stats.matCost)}",
                        labelColor = AmberRich,
                        valueColor = AmberRich,
                    )
                }

                SummaryRow(
                    label = stringResource(R.string.lbl_ops_cost),
                    value = "- ${FormatUtils.formatInr(stats.opsCost)}",
                    labelColor = RosePrimary,
                    valueColor = RosePrimary,
                )

                // Highlighted Net Profit Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (stats.profit >= 0) EmeraldSoft else Color(0xFFFFF1F2))
                        .border(
                            1.dp,
                            if (stats.profit >= 0) EmeraldBorder else Color(0xFFFECDD3),
                            RoundedCornerShape(12.dp),
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = stringResource(R.string.lbl_net_profit),
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.5.sp),
                        color = if (stats.profit >= 0) EmeraldDark else Color(0xFF881337),
                    )
                    Text(
                        text = FormatUtils.formatInr(stats.profit),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                        ),
                        color = if (stats.profit >= 0) EmeraldStrong else RosePrimary,
                        modifier = Modifier.testTag("output_net_profit"),
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onPreviewReceipt,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CreamWarmCard,
                            contentColor = RoastedBrown,
                        ),
                        border = BorderStroke(1.2.dp, AmberGold),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_receipt_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.btn_preview_receipt),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onSaveOrder,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RoastedBrown,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("save_order_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (formState.editingOrderId != null) R.string.btn_update_order
                                else R.string.btn_save_order,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(formState.dateIso) {
            FormatUtils.isoToMillis(formState.dateIso)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onDateChange(FormatUtils.millisToIso(millis))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("પસંદ કરો", fontWeight = FontWeight.ExtraBold, color = RoastedBrown)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_cancel), color = StoneMuted)
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun DatePickerField(
    label: String,
    dateIso: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = StoneMuted,
            maxLines = 1,
        )
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            color = Color.White,
            border = BorderStroke(1.dp, StoneBorder),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("date_picker_button"),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = FormatUtils.formatDateDisplay(dateIso),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                    ),
                    color = EspressoText,
                    maxLines = 1,
                )
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_pick_date),
                    tint = RoastedBrown,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    labelColor: Color,
    valueColor: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            color = labelColor,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
            ),
            color = valueColor,
        )
    }
}
