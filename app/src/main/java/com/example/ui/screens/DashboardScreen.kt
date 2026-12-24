package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppCatalogue
import com.example.ui.OrderFilter
import com.example.ui.WholesaleUiState
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SkuBadge
import com.example.ui.components.SummaryKpiCard
import com.example.ui.theme.LocalWholesaleColors
import com.example.ui.theme.MonoFontFamily

@Composable
fun DashboardScreen(
    uiState: WholesaleUiState,
    onOpenOrdersFilter: (OrderFilter) -> Unit
) {
    val ext = LocalWholesaleColors.current
    val total = uiState.orders.size.coerceAtLeast(1)
    val approvedFraction = uiState.approvedCount.toFloat() / total
    val pendingFraction = uiState.pendingCount.toFloat() / total
    val clarifyFraction = uiState.clarificationCount.toFloat() / total
    val rejectedFraction = uiState.rejectedCount.toFloat() / total

    val readyCount = uiState.approvedCount + uiState.pendingCount
    val readyRatio by animateFloatAsState(
        targetValue = if (uiState.orders.isEmpty()) 0f else readyCount.toFloat() / uiState.orders.size,
        animationSpec = tween(550),
        label = "readyRatio"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTopBar(
            title = stringResource(R.string.dashboard_title),
            subtitle = stringResource(R.string.dashboard_subtitle)
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 104.dp)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 720.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryKpiCard(
                            label = stringResource(R.string.home_summary_total),
                            value = uiState.orders.size.toString(),
                            accent = ext.infoAccent,
                            icon = Icons.Default.ReceiptLong,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dashboard_total_card"),
                            onClick = { onOpenOrdersFilter(OrderFilter.ALL) }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryKpiCard(
                                label = stringResource(R.string.home_summary_approved),
                                value = uiState.approvedCount.toString(),
                                accent = ext.success,
                                icon = Icons.Default.CheckCircle,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenOrdersFilter(OrderFilter.APPROVED) }
                            )
                            SummaryKpiCard(
                                label = stringResource(R.string.home_summary_pending),
                                value = uiState.pendingCount.toString(),
                                accent = ext.pendingAccent,
                                icon = Icons.Default.Schedule,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenOrdersFilter(OrderFilter.PENDING) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SummaryKpiCard(
                                label = stringResource(R.string.home_summary_clarify),
                                value = uiState.clarificationCount.toString(),
                                accent = ext.warning,
                                icon = Icons.Default.WarningAmber,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenOrdersFilter(OrderFilter.NEEDS_CLARIFICATION) }
                            )
                            SummaryKpiCard(
                                label = stringResource(R.string.orders_filter_rejected),
                                value = uiState.rejectedCount.toString(),
                                accent = ext.danger,
                                icon = Icons.Default.Cancel,
                                modifier = Modifier.weight(1f),
                                onClick = { onOpenOrdersFilter(OrderFilter.REJECTED) }
                            )
                        }

                        // Status Donut Breakdown Card
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = stringResource(R.string.dashboard_breakdown_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(Modifier.height(16.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(126.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        val segments = listOf(
                                            approvedFraction to ext.success,
                                            pendingFraction to ext.pendingAccent,
                                            clarifyFraction to ext.warning,
                                            rejectedFraction to ext.danger
                                        )
                                        val trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val strokeWidth = 18.dp.toPx()
                                            val diameter = size.minDimension - strokeWidth
                                            val topLeft = Offset(
                                                (size.width - diameter) / 2f,
                                                (size.height - diameter) / 2f
                                            )
                                            val arcSize = Size(diameter, diameter)
                                            drawArc(
                                                color = trackColor,
                                                startAngle = 0f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokeWidth)
                                            )
                                            var startAngle = -90f
                                            segments.forEach { (fraction, color) ->
                                                val sweep = fraction * 360f
                                                if (sweep > 0.5f) {
                                                    drawArc(
                                                        color = color,
                                                        startAngle = startAngle,
                                                        sweepAngle = sweep,
                                                        useCenter = false,
                                                        topLeft = topLeft,
                                                        size = arcSize,
                                                        style = Stroke(
                                                            width = strokeWidth,
                                                            cap = StrokeCap.Butt
                                                        )
                                                    )
                                                    startAngle += sweep
                                                }
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = uiState.orders.size.toString(),
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "Orders",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.mutedInk
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        LegendRow(stringResource(R.string.orders_filter_approved), uiState.approvedCount, ext.success)
                                        LegendRow(stringResource(R.string.orders_filter_pending), uiState.pendingCount, ext.pendingAccent)
                                        LegendRow(stringResource(R.string.orders_filter_clarify), uiState.clarificationCount, ext.warning)
                                        LegendRow(stringResource(R.string.orders_filter_rejected), uiState.rejectedCount, ext.danger)
                                    }
                                }
                            }
                        }

                        // Approval Readiness Card
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.dashboard_recent_title),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${(readyRatio * 100).toInt()}%",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = ext.success
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                LinearProgressIndicator(
                                    progress = { readyRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(10.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                    color = ext.success,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "$readyCount of ${uiState.orders.size} drafts pass strict catalogue unit validation.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedInk
                                )
                            }
                        }

                        // Units by SKU Card
                        Surface(
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, ext.cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.dashboard_catalogue_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val skuTotals = AppCatalogue.products.map { product ->
                                    product to uiState.orders
                                        .filter { it.product.sku == product.sku }
                                        .sumOf { it.quantity }
                                }
                                val maxQty = skuTotals.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1

                                skuTotals.forEach { (product, qty) ->
                                    val barFraction by animateFloatAsState(
                                        targetValue = qty.toFloat() / maxQty,
                                        animationSpec = tween(500),
                                        label = "skuBar_${product.sku}"
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            SkuBadge(sku = product.sku)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = product.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = "$qty ${product.unit}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                                color = ext.mutedInk
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { barFraction },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(7.dp)
                                                .clip(RoundedCornerShape(999.dp)),
                                            color = MaterialTheme.colorScheme.primary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(
    label: String,
    count: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
