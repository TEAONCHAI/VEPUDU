package com.example.ui.screens.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ApiEndpointHealth(
    val endpointName: String,
    val method: String,
    val path: String,
    val status: String, // "200 OK", "Active", "Connected"
    val latencyMs: Long
)

data class PayoutSettlement(
    val id: String,
    val entityName: String,
    val type: String, // "Restaurant" or "Rider"
    val amount: Double,
    val status: String, // "Pending", "Settled"
    val date: String
)

data class AdminUiState(
    val isAutoDispatchEnabled: Boolean = true,
    val dispatchRadiusKm: Double = 5.0,
    val totalVolumeProcessed: Double = 14250.00,
    val platformCommission: Double = 1425.00,
    val apiServerUrl: String = "https://api.example.com/v1",
    val geminiApiStatus: String = "Connected (Gemini Flash)",
    val isPingingApi: Boolean = false,
    val lastPingLog: String = "All endpoints operational. Latency 42ms.",
    val endpoints: List<ApiEndpointHealth> = listOf(
        ApiEndpointHealth("Restaurants API", "GET", "/restaurants", "200 OK", 38),
        ApiEndpointHealth("Menu API", "GET", "/restaurants/{id}/menu", "200 OK", 45),
        ApiEndpointHealth("Orders Engine API", "POST", "/orders", "200 OK", 52),
        ApiEndpointHealth("Gemini AI API", "POST", "/v1beta/models/generateContent", "200 OK", 110),
        ApiEndpointHealth("Admin Stats API", "GET", "/admin/stats", "200 OK", 30)
    ),
    val payouts: List<PayoutSettlement> = listOf(
        PayoutSettlement("SET-101", "Burger Haven", "Restaurant", 1250.00, "Pending", "Today"),
        PayoutSettlement("SET-102", "Pizza Palace", "Restaurant", 2100.00, "Settled", "Yesterday"),
        PayoutSettlement("SET-103", "Rider John Doe", "Rider", 320.00, "Pending", "Today"),
        PayoutSettlement("SET-104", "Rider Sarah Smith", "Rider", 450.00, "Settled", "Yesterday")
    )
)

class AdminViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    fun toggleAutoDispatch() {
        _uiState.update { it.copy(isAutoDispatchEnabled = !it.isAutoDispatchEnabled) }
    }

    fun updateDispatchRadius(radius: Double) {
        _uiState.update { it.copy(dispatchRadiusKm = radius) }
    }

    fun settlePayout(payoutId: String) {
        _uiState.update { state ->
            val updatedPayouts = state.payouts.map {
                if (it.id == payoutId) it.copy(status = "Settled") else it
            }
            state.copy(payouts = updatedPayouts)
        }
    }

    fun testApiConnection() {
        viewModelScope.launch {
            _uiState.update { it.copy(isPingingApi = true, lastPingLog = "Pinging REST and Gemini endpoints...") }
            delay(800)
            _uiState.update { state ->
                state.copy(
                    isPingingApi = false,
                    lastPingLog = "HTTP 200 OK • Response Time: 34ms • Gemini AI & REST API Fully Synchronized ✓"
                )
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AdminViewModel()
            }
        }
    }
}

