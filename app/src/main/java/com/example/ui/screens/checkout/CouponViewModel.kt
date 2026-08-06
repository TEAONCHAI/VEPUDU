package com.example.ui.screens.checkout

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CouponState(
    val code: String = "",
    val discountPercent: Double = 0.0,
    val message: String? = null,
    val isError: Boolean = false
)

class CouponViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(CouponState())
    val uiState: StateFlow<CouponState> = _uiState.asStateFlow()

    fun applyCoupon(code: String) {
        when (code.uppercase()) {
            "SAVE10" -> _uiState.update { it.copy(code = code, discountPercent = 0.10, message = "10% off applied!", isError = false) }
            "SAVE20" -> _uiState.update { it.copy(code = code, discountPercent = 0.20, message = "20% off applied!", isError = false) }
            "HALF50" -> _uiState.update { it.copy(code = code, discountPercent = 0.50, message = "50% off applied!", isError = false) }
            else -> _uiState.update { it.copy(code = "", discountPercent = 0.0, message = "Invalid promo code", isError = true) }
        }
    }
    
    fun removeCoupon() {
        _uiState.update { it.copy(code = "", discountPercent = 0.0, message = null, isError = false) }
    }
}
