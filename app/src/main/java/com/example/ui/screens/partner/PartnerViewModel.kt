package com.example.ui.screens.partner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.MenuRepository
import com.example.domain.model.MenuItem
import com.example.domain.model.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PartnerUiState(
    val activeOrders: List<Order> = emptyList(),
    val menuItems: List<MenuItem> = emptyList(),
    val isLoading: Boolean = false,
    val currentTab: Int = 0, // 0: Orders, 1: Menu, 2: Analytics
    val isKitchenPaused: Boolean = false,
    val pauseRemainingMinutes: Int = 0,
    val printingReceiptOrder: Order? = null
)

class PartnerViewModel(
    private val menuRepository: MenuRepository,
    private val orderRepository: com.example.data.repository.OrderRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(PartnerUiState())
    val uiState: StateFlow<PartnerUiState> = _uiState.asStateFlow()
    private val mockRestaurantId = "partner_1"

    init {
        loadDashboard()
    }

    fun toggleKitchenPause(paused: Boolean, durationMins: Int = 30) {
        _uiState.update {
            it.copy(
                isKitchenPaused = paused,
                pauseRemainingMinutes = if (paused) durationMins else 0
            )
        }
    }

    fun showThermalReceipt(order: Order) {
        _uiState.update { it.copy(printingReceiptOrder = order) }
    }

    fun dismissThermalReceipt() {
        _uiState.update { it.copy(printingReceiptOrder = null) }
    }

    private fun loadDashboard() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            // Setup mock orders if empty
            launch {
                orderRepository.orders.collect { orders ->
                    if (orders.isEmpty()) {
                        val mockOrder = Order(
                            id = UUID.randomUUID().toString().take(8),
                            items = emptyList(),
                            subtotal = 25.0,
                            tax = 2.0,
                            deliveryFee = 5.0,
                            total = 32.0,
                            address = "123 Customer St",
                            paymentMethod = "Stripe",
                            status = "Pending"
                        )
                        orderRepository.saveOrder(mockOrder)
                    } else {
                        _uiState.update { it.copy(activeOrders = orders) }
                    }
                }
            }

            // Mock Menu
            menuRepository.refreshMenu(mockRestaurantId)
            launch {
                menuRepository.getMenuForRestaurant(mockRestaurantId).collect { menu ->
                    _uiState.update { it.copy(menuItems = menu, isLoading = false) }
                }
            }
        }
    }

    fun setTab(index: Int) {
        _uiState.update { it.copy(currentTab = index) }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        viewModelScope.launch {
            val order = orderRepository.getOrderById(orderId)
            if (order != null) {
                orderRepository.saveOrder(order.copy(status = newStatus))
            }
        }
    }

    fun toggleMenuItemAvailability(itemId: String) {
        viewModelScope.launch {
            // Assuming there's a way to update the menu item
            // This is mocked for now as MenuRepository lacks updateMenuItem
            _uiState.update { state ->
                val updatedMenu = state.menuItems.map {
                    if (it.id == itemId) it.copy(isAvailable = !it.isAvailable) else it
                }
                state.copy(menuItems = updatedMenu)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                PartnerViewModel(
                    application.container.menuRepository,
                    application.container.orderRepository
                )
            }
        }
    }
}
