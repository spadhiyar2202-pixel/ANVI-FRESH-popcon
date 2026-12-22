package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.OrderEntity
import com.example.domain.FormatUtils
import com.example.ui.components.AnviBadge
import com.example.ui.components.AnviCard
import com.example.ui.theme.AmberBorder
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberLight
import com.example.ui.theme.AmberSoft
import com.example.ui.theme.CreamWarmCard
import com.example.ui.theme.EmeraldStrong
import com.example.ui.theme.EspressoText
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.RoastedBrown
import com.example.ui.theme.RoseBorder
import com.example.ui.theme.RosePrimary
import com.example.ui.theme.RoseSoft
import com.example.ui.theme.StoneBg
import com.example.ui.theme.StoneBorder
import com.example.ui.theme.StoneMuted

@Composable
fun OrderBookScreen(
    orders: List<OrderEntity>,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onViewReceipt: (OrderEntity) -> Unit,
    onEditOrder: (OrderEntity) -> Unit,
    onDeleteClick: (OrderEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                AnviCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.sec_orders_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = RoastedBrown,
                            modifier = Modifier.weight(1f),
                        )
                        AnviBadge(
                            text = "${orders.size} ઓર્ડર",
                            containerColor = AmberSoft,
                            contentColor = RoastedBrown,
                            borderColor = AmberBorder,
                            modifier = Modifier.testTag("orders_count_badge"),
                        )
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.hint_search_orders),
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneMuted.copy(alpha = 0.7f),
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = RoastedBrown,
                            )
                        },
                        trailingIcon = if (searchQuery.isNotEmpty()) {
                            {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search),
                                        tint = StoneMuted,
                                    )
                                }
                            }
                        } else null,
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StoneBg,
                            unfocusedContainerColor = StoneBg,
                            focusedBorderColor = AmberGold,
                            unfocusedBorderColor = StoneBorder,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("orders_search_input"),
                    )
                }
            }

            if (orders.isEmpty()) {
                item {
                    AnviCard(contentPadding = PaddingValues(28.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = AmberGold.copy(alpha = 0.7f),
                                modifier = Modifier.size(44.dp),
                            )
                            Text(
                                text = stringResource(R.string.empty_orders),
                                style = MaterialTheme.typography.titleSmall,
                                color = StoneMuted,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(R.string.empty_orders_tip),
                                style = MaterialTheme.typography.bodySmall,
                                color = StoneMuted.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            } else {
                items(orders, key = { it.id }) { order ->
                    OrderItemCard(
                        order = order,
                        onViewReceipt = { onViewReceipt(order) },
                        onEditOrder = { onEditOrder(order) },
                        onDeleteClick = { onDeleteClick(order) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderItemCard(
    order: OrderEntity,
    onViewReceipt: () -> Unit,
    onEditOrder: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    AnviCard(modifier = Modifier.testTag("order_card_${order.orderNo}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AnviBadge(
                        text = order.orderNo,
                        containerColor = RoastedBrown,
                        contentColor = AmberLight,
                        borderColor = null,
                    )
                    Text(
                        text = "${FormatUtils.formatDateDisplay(order.dateIso)} • ${order.timeSlot.ifBlank { "સાંજે" }}",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = InterFontFamily),
                        color = StoneMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = EspressoText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                val detailLine = buildString {
                    append("${order.guests} વ્યક્તિ")
                    if (order.flavor.isNotBlank()) append(" • ${order.flavor}")
                }
                Text(
                    text = detailLine,
                    style = MaterialTheme.typography.bodySmall,
                    color = RoastedBrown,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (order.venue.isNotBlank()) {
                    Text(
                        text = order.venue,
                        style = MaterialTheme.typography.bodySmall,
                        color = StoneMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = FormatUtils.formatInr(order.revenue),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                    ),
                    color = RoastedBrown,
                )
                Text(
                    text = "નફો: ${FormatUtils.formatInr(order.profit)}",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = if (order.profit >= 0) EmeraldStrong else RosePrimary,
                )
                if (order.balance > 0) {
                    Text(
                        text = "બાકી: ${FormatUtils.formatInr(order.balance)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = InterFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = StoneMuted,
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onViewReceipt,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = CreamWarmCard,
                    contentColor = RoastedBrown,
                ),
                border = BorderStroke(1.dp, AmberGold),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("view_receipt_btn_${order.orderNo}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_preview_receipt),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.5.sp),
                )
            }

            Surface(
                onClick = onEditOrder,
                shape = RoundedCornerShape(12.dp),
                color = AmberSoft,
                border = BorderStroke(1.dp, AmberBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("edit_order_btn_${order.orderNo}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.cd_edit_order),
                        tint = RoastedBrown,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Surface(
                onClick = onDeleteClick,
                shape = RoundedCornerShape(12.dp),
                color = RoseSoft,
                border = BorderStroke(1.dp, RoseBorder),
                modifier = Modifier
                    .size(48.dp)
                    .testTag("delete_order_btn_${order.orderNo}"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_order),
                        tint = RosePrimary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
