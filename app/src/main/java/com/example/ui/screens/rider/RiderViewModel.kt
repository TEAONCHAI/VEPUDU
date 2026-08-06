package com.example.ui.screens.rider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.domain.model.Order
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class RiderUiState(
    val activeDelivery: Order? = null,
    val pendingDeliveries: List<Order> = emptyList(),
    val isOnline: Boolean = false,
    val todayEarnings: Double = 0.0,
    val deliveriesCompleted: Int = 0,
    val codPendingDeposit: Double = 84.50,
    val codReconciledTotal: Double = 320.00,
    val isGpsServiceActive: Boolean = true
)

class RiderViewModel(private val orderRepository: com.example.data.repository.OrderRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RiderUiState())
    val uiState: StateFlow<RiderUiState> = _uiState.asStateFlow()

    init {
        loadDashboard()
    }

    fun reconcileCodCash() {
        _uiState.update { state ->
            state.copy(
                codReconciledTotal = state.codReconciledTotal + state.codPendingDeposit,
                codPendingDeposit = 0.0
            )
        }
    }

    fun toggleGpsService() {
        _uiState.update { it.copy(isGpsServiceActive = !it.isGpsServiceActive) }
    }

    private fun loadDashboard() {
        viewModelScope.launch {
            // Flow orders from repository
            orderRepository.orders.collect { orders ->
                val active = orders.find { it.status == "Picked Up" }
                val pending = orders.filter { it.status == "Ready for Pickup" || it.status == "Pending" }
                _uiState.update { 
                    it.copy(
                        activeDelivery = active,
                        pendingDeliveries = pending,
                        todayEarnings = 42.50, // mock
                        deliveriesCompleted = 7 // mock
                    )
                }
            }
        }
    }

    fun toggleOnlineStatus() {
        _uiState.update { it.copy(isOnline = !it.isOnline) }
    }

    fun acceptDelivery(order: Order) {
        viewModelScope.launch {
            orderRepository.saveOrder(order.copy(status = "Picked Up"))
        }
    }

    fun completeDelivery() {
        viewModelScope.launch {
            _uiState.value.activeDelivery?.let { delivery ->
                orderRepository.saveOrder(delivery.copy(status = "Delivered"))
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                RiderViewModel(application.container.orderRepository)
            }
        }
    }
}
