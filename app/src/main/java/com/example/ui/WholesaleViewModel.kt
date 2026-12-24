package com.example.ui

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OrderDraft
import com.example.data.OrderRepository
import com.example.data.OrderStatus
import com.example.data.Product
import com.example.data.SettingsStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    HOME,
    ORDERS,
    DASHBOARD,
    SETTINGS
}

enum class OrderFilter {
    ALL,
    PENDING,
    NEEDS_CLARIFICATION,
    APPROVED,
    REJECTED
}

sealed interface AppScreen {
    data object Main : AppScreen
    data object CreateOrder : AppScreen
    data object VoiceOrder : AppScreen
    data object PhotoOrder : AppScreen
    data object SmartCheck : AppScreen
    data object LiveStatus : AppScreen
}

sealed interface UiEvent {
    data class ShowMessage(
        val message: String,
        val undoOrder: OrderDraft? = null
    ) : UiEvent
}

@Immutable
data class WholesaleUiState(
    val orders: List<OrderDraft> = emptyList(),
    val businessName: String = "Demo Wholesale Hub",
    val activeTab: AppTab = AppTab.HOME,
    val currentScreen: AppScreen = AppScreen.Main,
    val orderFilter: OrderFilter = OrderFilter.ALL,
    val isReady: Boolean = false
) {
    val pendingCount: Int get() = orders.count { it.status == OrderStatus.PENDING }
    val clarificationCount: Int get() = orders.count { it.status == OrderStatus.NEEDS_CLARIFICATION }
    val approvedCount: Int get() = orders.count { it.status == OrderStatus.APPROVED }
    val rejectedCount: Int get() = orders.count { it.status == OrderStatus.REJECTED }
    val reviewQueueCount: Int get() = pendingCount + clarificationCount

    val filteredOrders: List<OrderDraft>
        get() = when (orderFilter) {
            OrderFilter.ALL -> orders
            OrderFilter.PENDING -> orders.filter { it.status == OrderStatus.PENDING }
            OrderFilter.NEEDS_CLARIFICATION -> orders.filter { it.status == OrderStatus.NEEDS_CLARIFICATION }
            OrderFilter.APPROVED -> orders.filter { it.status == OrderStatus.APPROVED }
            OrderFilter.REJECTED -> orders.filter { it.status == OrderStatus.REJECTED }
        }
}

private data class NavState(
    val activeTab: AppTab = AppTab.HOME,
    val currentScreen: AppScreen = AppScreen.Main,
    val orderFilter: OrderFilter = OrderFilter.ALL
)

class WholesaleViewModel(
    private val orderRepository: OrderRepository,
    private val settingsStore: SettingsStore
) : ViewModel() {

    private val navState = MutableStateFlow(NavState())
    private val readyState = MutableStateFlow(false)

    private val _events = MutableSharedFlow<UiEvent>()
    val events: SharedFlow<UiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<WholesaleUiState> = combine(
        orderRepository.orders,
        settingsStore.businessName,
        navState,
        readyState
    ) { orders, businessName, nav, isReady ->
        WholesaleUiState(
            orders = orders,
            businessName = businessName,
            activeTab = nav.activeTab,
            currentScreen = nav.currentScreen,
            orderFilter = nav.orderFilter,
            isReady = isReady
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WholesaleUiState()
    )

    init {
        viewModelScope.launch {
            orderRepository.seedIfEmpty()
            readyState.value = true
        }
    }

    fun selectTab(tab: AppTab) {
        navState.value = navState.value.copy(
            activeTab = tab,
            currentScreen = AppScreen.Main
        )
    }

    fun openOrdersWithFilter(filter: OrderFilter) {
        navState.value = navState.value.copy(
            activeTab = AppTab.ORDERS,
            currentScreen = AppScreen.Main,
            orderFilter = filter
        )
    }

    fun setOrderFilter(filter: OrderFilter) {
        navState.value = navState.value.copy(orderFilter = filter)
    }

    fun openScreen(screen: AppScreen) {
        navState.value = navState.value.copy(currentScreen = screen)
    }

    fun navigateBack() {
        navState.value = navState.value.copy(currentScreen = AppScreen.Main)
    }

    fun createOrder(customer: String, product: Product, quantity: Int, enteredUnit: String) {
        viewModelScope.launch {
            val created = orderRepository.createOrder(customer, product, quantity, enteredUnit)
            navState.value = navState.value.copy(
                activeTab = AppTab.ORDERS,
                currentScreen = AppScreen.Main,
                orderFilter = if (created.status == OrderStatus.NEEDS_CLARIFICATION) {
                    OrderFilter.NEEDS_CLARIFICATION
                } else {
                    OrderFilter.ALL
                }
            )
            _events.emit(
                UiEvent.ShowMessage("Draft ${created.referenceCode} created (${created.status.label})")
            )
        }
    }

    fun approveOrder(order: OrderDraft) {
        if (!order.canApprove) return
        viewModelScope.launch {
            orderRepository.updateStatus(order.id, OrderStatus.APPROVED)
            _events.emit(
                UiEvent.ShowMessage(
                    message = "${order.referenceCode} approved",
                    undoOrder = order
                )
            )
        }
    }

    fun rejectOrder(order: OrderDraft) {
        viewModelScope.launch {
            orderRepository.updateStatus(order.id, OrderStatus.REJECTED)
            _events.emit(
                UiEvent.ShowMessage(
                    message = "${order.referenceCode} rejected",
                    undoOrder = order
                )
            )
        }
    }

    fun undoStatusChange(previous: OrderDraft) {
        viewModelScope.launch {
            orderRepository.restoreOrder(previous)
        }
    }

    fun updateOrderUnit(order: OrderDraft, newUnit: String) {
        viewModelScope.launch {
            val updated = orderRepository.updateEnteredUnit(order.id, newUnit)
            if (updated != null) {
                val msg = if (updated.status == OrderStatus.PENDING) {
                    "${updated.referenceCode} unit fixed — ready for approval"
                } else {
                    "${updated.referenceCode} still has a unit mismatch"
                }
                _events.emit(UiEvent.ShowMessage(msg))
            }
        }
    }

    fun updateBusinessName(name: String) {
        viewModelScope.launch {
            settingsStore.setBusinessName(name)
            _events.emit(UiEvent.ShowMessage("Business profile updated"))
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            orderRepository.resetDemoOrders()
            navState.value = navState.value.copy(orderFilter = OrderFilter.ALL)
            _events.emit(UiEvent.ShowMessage("Demo orders restored"))
        }
    }

    class Factory(
        private val orderRepository: OrderRepository,
        private val settingsStore: SettingsStore
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WholesaleViewModel(orderRepository, settingsStore) as T
        }
    }
}
