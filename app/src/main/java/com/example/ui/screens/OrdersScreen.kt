package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalogue
import com.example.data.OrderDraft
import com.example.data.OrderStatus
import com.example.data.SmartUnitValidator
import com.example.ui.OrderFilter
import com.example.ui.WholesaleUiState
import com.example.ui.components.AsyncLocalImage
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SkuBadge
import com.example.ui.components.SmartCheckPreviewBanner
import com.example.ui.components.StatusPill
import com.example.ui.theme.LocalWholesaleColors
import com.example.ui.theme.MonoFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OrdersScreen(
    uiState: WholesaleUiState,
    onSelectFilter: (OrderFilter) -> Unit,
    onApprove: (OrderDraft) -> Unit,
    onReject: (OrderDraft) -> Unit,
    onUpdateUnit: (OrderDraft, String) -> Unit,
    onCreateNew: () -> Unit
) {
    val ext = LocalWholesaleColors.current
    var orderToFix by remember { mutableStateOf<OrderDraft?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.orders_title),
            subtitle = stringResource(R.string.orders_subtitle)
        )

        // Filter Chip Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(OrderFilter.ALL, stringResource(R.string.orders_filter_all), uiState.orders.size),
                Triple(OrderFilter.PENDING, stringResource(R.string.orders_filter_pending), uiState.pendingCount),
                Triple(OrderFilter.NEEDS_CLARIFICATION, stringResource(R.string.orders_filter_clarify), uiState.clarificationCount),
                Triple(OrderFilter.APPROVED, stringResource(R.string.orders_filter_approved), uiState.approvedCount),
                Triple(OrderFilter.REJECTED, stringResource(R.string.orders_filter_rejected), uiState.rejectedCount)
            ).forEach { (filter, label, count) ->
                FilterChip(
                    selected = uiState.orderFilter == filter,
                    onClick = { onSelectFilter(filter) },
                    label = { Text("$label ($count)") },
                    modifier = Modifier.testTag("orders_filter_${filter.name.lowercase()}")
                )
            }
        }

        val displayed = uiState.filteredOrders
        if (displayed.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.widthIn(max = 360.dp)
                ) {
                    AsyncLocalImage(
                        resId = R.drawable.img_empty_orders,
                        contentDescription = stringResource(R.string.cd_empty_orders),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .aspectRatio(4f / 3f)
                            .clip(MaterialTheme.shapes.large)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.orders_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.orders_empty_sub),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedInk,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onCreateNew,
                        modifier = Modifier.testTag("empty_create_order_btn")
                    ) {
                        Text(stringResource(R.string.home_create_fab))
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(displayed, key = { it.id }) { order ->
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        OrderDraftCard(
                            order = order,
                            onApprove = { onApprove(order) },
                            onReject = { onReject(order) },
                            onFixUnit = { orderToFix = order },
                            modifier = Modifier.widthIn(max = 720.dp)
                        )
                    }
                }
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Text(
                            text = stringResource(R.string.orders_persistence_note),
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.mutedInk,
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }

    orderToFix?.let { targetOrder ->
        FixUnitBottomSheet(
            order = targetOrder,
            onDismiss = { orderToFix = null },
            onSave = { updatedUnit ->
                onUpdateUnit(targetOrder, updatedUnit)
                orderToFix = null
            }
        )
    }
}

@Composable
private fun OrderDraftCard(
    order: OrderDraft,
    onApprove: () -> Unit,
    onReject: () -> Unit,
    onFixUnit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalWholesaleColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("order_card_${order.id}"),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (order.status == OrderStatus.NEEDS_CLARIFICATION) {
                ext.warning.copy(alpha = 0.45f)
            } else {
                ext.cardBorder
            }
        ),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = order.referenceCode,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                StatusPill(status = order.status)
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text = order.customer,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SkuBadge(sku = order.product.sku)
                Text(
                    text = "${order.quantity} ${order.enteredUnit} • ${order.product.name}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.mutedInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (order.issue != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = ext.warningContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = ext.warning,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = order.issue,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = ext.onWarningContainer
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.orders_approval_disabled),
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onWarningContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (order.status == OrderStatus.PENDING) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        colors = ButtonDefaults.buttonColors(containerColor = ext.success),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("approve_order_${order.id}")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.orders_approve))
                    }
                    OutlinedButton(
                        onClick = onReject,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.danger),
                        border = BorderStroke(1.dp, ext.danger.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reject_order_${order.id}")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.orders_reject))
                    }
                }
            } else if (order.status == OrderStatus.NEEDS_CLARIFICATION) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onFixUnit,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("fix_unit_${order.id}")
                    ) {
                        Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.orders_fix_unit))
                    }
                    OutlinedButton(
                        onClick = onReject,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ext.danger),
                        border = BorderStroke(1.dp, ext.danger.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("reject_order_${order.id}")
                    ) {
                        Text(stringResource(R.string.orders_reject))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FixUnitBottomSheet(
    order: OrderDraft,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    val ext = LocalWholesaleColors.current
    var selectedUnit by remember(order.id) { mutableStateOf(order.product.unit) }
    val check = remember(order.product, selectedUnit) {
        SmartUnitValidator.validate(order.product, selectedUnit)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = stringResource(R.string.orders_fix_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(
                    R.string.orders_fix_sheet_sub,
                    order.product.unit,
                    order.product.name,
                    order.product.sku
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = ext.mutedInk
            )
            Spacer(Modifier.height(14.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AppCatalogue.unitOptions.forEach { unit ->
                    val isCatalogueUnit = unit.equals(order.product.unit, ignoreCase = true)
                    FilterChip(
                        selected = selectedUnit == unit,
                        onClick = { selectedUnit = unit },
                        label = {
                            Text(if (isCatalogueUnit) "$unit ★" else unit)
                        },
                        modifier = Modifier.testTag("fix_unit_chip_${unit.lowercase()}")
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            SmartCheckPreviewBanner(
                isValid = check.isValid,
                title = stringResource(R.string.create_smart_check_title),
                body = if (check.isValid) {
                    stringResource(R.string.create_smart_check_ok)
                } else {
                    stringResource(R.string.create_smart_check_mismatch, order.product.unit, selectedUnit)
                }
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onSave(selectedUnit) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("fix_unit_save_button")
            ) {
                Text(stringResource(R.string.orders_save_unit))
            }
        }
    }
}
