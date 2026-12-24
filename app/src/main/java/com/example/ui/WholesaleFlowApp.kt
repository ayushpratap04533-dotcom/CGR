package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.screens.CreateOrderScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveStatusScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PhotoOrderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartCheckScreen
import com.example.ui.screens.VoiceOrderScreen
import com.example.ui.theme.LocalWholesaleColors

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val navDestinations = listOf(
    NavDestination(AppTab.HOME, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    NavDestination(AppTab.ORDERS, R.string.nav_orders, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_orders"),
    NavDestination(AppTab.DASHBOARD, R.string.nav_dashboard, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_dashboard"),
    NavDestination(AppTab.SETTINGS, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

@Composable
fun WholesaleFlowApp(viewModel: WholesaleViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = LocalWholesaleColors.current
    val snackbarHostState = remember { SnackbarHostState() }

    val undoLabel = stringResource(R.string.orders_undo)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.currentSnackbarData?.dismiss()
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.undoOrder != null) undoLabel else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoOrder != null) {
                        viewModel.undoStatusChange(event.undoOrder)
                    }
                }
            }
        }
    }

    val isMainShell = uiState.currentScreen is AppScreen.Main
    val showFab = isMainShell && (uiState.activeTab == AppTab.HOME || uiState.activeTab == AppTab.ORDERS)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (showFab) {
                    ExtendedFloatingActionButton(
                        onClick = { viewModel.openScreen(AppScreen.CreateOrder) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.home_create_fab)) },
                        containerColor = ext.success,
                        contentColor = ext.onHeader,
                        modifier = Modifier.testTag("fab_create_order")
                    )
                }
            },
            bottomBar = {
                if (isMainShell && !useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 2.dp
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            val badgeCount = if (dest.tab == AppTab.ORDERS) uiState.reviewQueueCount else 0
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(
                                                    containerColor = ext.warning,
                                                    contentColor = ext.onHeader
                                                ) {
                                                    Text(badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isMainShell && useNavRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(Modifier.weight(1f))
                        navDestinations.forEach { dest ->
                            val selected = uiState.activeTab == dest.tab
                            val badgeCount = if (dest.tab == AppTab.ORDERS) uiState.reviewQueueCount else 0
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    BadgedBox(
                                        badge = {
                                            if (badgeCount > 0) {
                                                Badge(
                                                    containerColor = ext.warning,
                                                    contentColor = ext.onHeader
                                                ) {
                                                    Text(badgeCount.toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    }
                                },
                                label = { Text(stringResource(dest.labelRes), maxLines = 1) },
                                modifier = Modifier.testTag(dest.tag)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                    }
                    Spacer(Modifier.width(1.dp))
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = Pair(uiState.currentScreen, uiState.activeTab),
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "appScreenTransition"
                    ) { (screen, tab) ->
                        when (screen) {
                            is AppScreen.CreateOrder -> CreateOrderScreen(
                                onBack = viewModel::navigateBack,
                                onCreate = viewModel::createOrder
                            )
                            is AppScreen.VoiceOrder -> VoiceOrderScreen(
                                onBack = viewModel::navigateBack,
                                onCreateManually = { viewModel.openScreen(AppScreen.CreateOrder) }
                            )
                            is AppScreen.PhotoOrder -> PhotoOrderScreen(
                                onBack = viewModel::navigateBack,
                                onCreateManually = { viewModel.openScreen(AppScreen.CreateOrder) }
                            )
                            is AppScreen.SmartCheck -> SmartCheckScreen(
                                onBack = viewModel::navigateBack,
                                onCreateManually = { viewModel.openScreen(AppScreen.CreateOrder) }
                            )
                            is AppScreen.LiveStatus -> LiveStatusScreen(
                                uiState = uiState,
                                onBack = viewModel::navigateBack,
                                onOpenOrderFilter = viewModel::openOrdersWithFilter
                            )
                            is AppScreen.Main -> when (tab) {
                                AppTab.HOME -> HomeScreen(
                                    uiState = uiState,
                                    onOpenScreen = viewModel::openScreen,
                                    onOpenOrdersFilter = viewModel::openOrdersWithFilter
                                )
                                AppTab.ORDERS -> OrdersScreen(
                                    uiState = uiState,
                                    onSelectFilter = viewModel::setOrderFilter,
                                    onApprove = viewModel::approveOrder,
                                    onReject = viewModel::rejectOrder,
                                    onUpdateUnit = viewModel::updateOrderUnit,
                                    onCreateNew = { viewModel.openScreen(AppScreen.CreateOrder) }
                                )
                                AppTab.DASHBOARD -> DashboardScreen(
                                    uiState = uiState,
                                    onOpenOrdersFilter = viewModel::openOrdersWithFilter
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    uiState = uiState,
                                    onUpdateBusinessName = viewModel::updateBusinessName,
                                    onResetDemoData = viewModel::resetDemoData
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
