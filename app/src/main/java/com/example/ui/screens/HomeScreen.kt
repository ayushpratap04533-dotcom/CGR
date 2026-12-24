package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrderStatus
import com.example.ui.AppScreen
import com.example.ui.OrderFilter
import com.example.ui.WholesaleUiState
import com.example.ui.components.AsyncLocalImage
import com.example.ui.components.StatusPill
import com.example.ui.components.SummaryKpiCard
import com.example.ui.theme.LocalWholesaleColors
import com.example.ui.theme.MonoFontFamily

private data class QuickActionItem(
    val titleRes: Int,
    val subtitleRes: Int,
    val icon: ImageVector,
    val tag: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: WholesaleUiState,
    onOpenScreen: (AppScreen) -> Unit,
    onOpenOrdersFilter: (OrderFilter) -> Unit
) {
    val ext = LocalWholesaleColors.current
    var showAlertsSheet by remember { mutableStateOf(false) }

    val quickActions = listOf(
        QuickActionItem(
            titleRes = R.string.action_one_tap_title,
            subtitleRes = R.string.action_one_tap_sub,
            icon = Icons.Default.Bolt,
            tag = "action_one_tap",
            onClick = { onOpenScreen(AppScreen.CreateOrder) }
        ),
        QuickActionItem(
            titleRes = R.string.action_voice_title,
            subtitleRes = R.string.action_voice_sub,
            icon = Icons.Default.Mic,
            tag = "action_voice",
            onClick = { onOpenScreen(AppScreen.VoiceOrder) }
        ),
        QuickActionItem(
            titleRes = R.string.action_photo_title,
            subtitleRes = R.string.action_photo_sub,
            icon = Icons.Default.PhotoCamera,
            tag = "action_photo",
            onClick = { onOpenScreen(AppScreen.PhotoOrder) }
        ),
        QuickActionItem(
            titleRes = R.string.action_smart_check_title,
            subtitleRes = R.string.action_smart_check_sub,
            icon = Icons.Default.AutoAwesome,
            tag = "action_smart_check",
            onClick = { onOpenScreen(AppScreen.SmartCheck) }
        ),
        QuickActionItem(
            titleRes = R.string.action_approval_title,
            subtitleRes = R.string.action_approval_sub,
            icon = Icons.Default.VerifiedUser,
            tag = "action_approval",
            onClick = {
                val target = if (uiState.clarificationCount > 0) {
                    OrderFilter.NEEDS_CLARIFICATION
                } else {
                    OrderFilter.PENDING
                }
                onOpenOrdersFilter(target)
            }
        ),
        QuickActionItem(
            titleRes = R.string.action_live_status_title,
            subtitleRes = R.string.action_live_status_sub,
            icon = Icons.Default.Timeline,
            tag = "action_live_status",
            onClick = { onOpenScreen(AppScreen.LiveStatus) }
        )
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 104.dp)
    ) {
        item {
            HeroBrandHeader(
                businessName = uiState.businessName,
                alertCount = uiState.reviewQueueCount,
                onNotificationsClick = { showAlertsSheet = true }
            )
        }

        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.home_greeting)} 👋",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = stringResource(R.string.home_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = ext.mutedInk
                    )

                    Spacer(Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryKpiCard(
                            label = stringResource(R.string.home_summary_pending),
                            value = uiState.pendingCount.toString(),
                            accent = ext.pendingAccent,
                            icon = Icons.Default.Schedule,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_pending"),
                            onClick = { onOpenOrdersFilter(OrderFilter.PENDING) }
                        )
                        SummaryKpiCard(
                            label = stringResource(R.string.home_summary_clarify),
                            value = uiState.clarificationCount.toString(),
                            accent = ext.warning,
                            icon = Icons.Default.WarningAmber,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("kpi_clarify"),
                            onClick = { onOpenOrdersFilter(OrderFilter.NEEDS_CLARIFICATION) }
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    // Secondary compact approved pill
                    Surface(
                        onClick = { onOpenOrdersFilter(OrderFilter.APPROVED) },
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, ext.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kpi_approved_bar")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(ext.successContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ext.success,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.home_summary_approved),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${uiState.approvedCount} / ${uiState.orders.size}",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                color = ext.success
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = ext.mutedInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Text(
                        text = stringResource(R.string.home_quick_actions),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.home_quick_actions_sub),
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedInk
                    )
                    Spacer(Modifier.height(12.dp))

                    quickActions.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { action ->
                                QuickActionCard(
                                    item = action,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    Spacer(Modifier.height(6.dp))

                    FlowShieldBannerCard(
                        onClick = { onOpenScreen(AppScreen.SmartCheck) }
                    )

                    Spacer(Modifier.height(14.dp))

                    Text(
                        text = stringResource(R.string.home_offline_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.mutedInk,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
    }

    if (showAlertsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAlertsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = stringResource(R.string.home_notifications_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(12.dp))
                val actionable = uiState.orders.filter {
                    it.status == OrderStatus.NEEDS_CLARIFICATION || it.status == OrderStatus.PENDING
                }
                if (actionable.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_notifications_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.mutedInk
                    )
                } else {
                    actionable.take(5).forEachIndexed { idx, order ->
                        if (idx > 0) HorizontalDivider(color = ext.cardBorder)
                        Surface(
                            onClick = {
                                showAlertsSheet = false
                                val target = if (order.status == OrderStatus.NEEDS_CLARIFICATION) {
                                    OrderFilter.NEEDS_CLARIFICATION
                                } else {
                                    OrderFilter.PENDING
                                }
                                onOpenOrdersFilter(target)
                            },
                            color = Color.Transparent,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${order.referenceCode} • ${order.customer}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = order.issue ?: "${order.quantity} ${order.enteredUnit} ${order.product.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (order.issue != null) ext.warning else ext.mutedInk,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(8.dp))
                                StatusPill(status = order.status)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroBrandHeader(
    businessName: String,
    alertCount: Int,
    onNotificationsClick: () -> Unit
) {
    val ext = LocalWholesaleColors.current
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(
                    colors = listOf(ext.headerContainerDeep, ext.headerContainer)
                )
            )
    ) {
        AsyncLocalImage(
            resId = R.drawable.img_hero_wholesale,
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
        )
        // Subtle dark readability scrim on the left where brand text sits
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            ext.headerContainerDeep.copy(alpha = 0.88f),
                            ext.headerContainer.copy(alpha = 0.50f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 18.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncLocalImage(
                resId = R.drawable.ic_wholesaleflow_fg,
                contentDescription = stringResource(R.string.cd_brand_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.onHeader,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = ext.onHeaderMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = businessName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onNotificationsClick,
                modifier = Modifier.testTag("home_notifications_button")
            ) {
                BadgedBox(
                    badge = {
                        if (alertCount > 0) {
                            Badge(
                                containerColor = ext.pendingAccent,
                                contentColor = ext.headerContainerDeep
                            ) {
                                Text(alertCount.toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsNone,
                        contentDescription = stringResource(R.string.cd_notifications),
                        tint = ext.onHeader,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    item: QuickActionItem,
    modifier: Modifier = Modifier
) {
    val ext = LocalWholesaleColors.current
    Surface(
        onClick = item.onClick,
        modifier = modifier
            .height(126.dp)
            .testTag(item.tag),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = ext.success,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = ext.mutedInk.copy(alpha = 0.6f),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column {
                Text(
                    text = stringResource(item.titleRes),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(item.subtitleRes),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.mutedInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FlowShieldBannerCard(onClick: () -> Unit) {
    val ext = LocalWholesaleColors.current
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = ext.headerContainer,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_flow_shield_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncLocalImage(
                resId = R.drawable.img_flow_shield,
                contentDescription = stringResource(R.string.cd_shield_emblem),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_shield_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.onHeader
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.home_shield_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.onHeaderMuted
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = ext.onHeaderMuted,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
