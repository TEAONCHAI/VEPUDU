package com.example.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID

import com.example.data.model.PlacePrediction
import com.example.data.model.GeocodedLocation
import com.example.data.repository.PlacesRepository
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

data class CheckoutUiState(
    val address: String = "123 Main St, Apartment 4B",
    val selectedLocation: GeocodedLocation? = null,
    val placePredictions: List<PlacePrediction> = emptyList(),
    val isSearchingPlaces: Boolean = false,
    val isGeocodingLocation: Boolean = false,
    val paymentMethod: String = "Stripe", // "Stripe" or "Razorpay"
    val couponCode: String = "",
    val discount: Double = 0.0,
    val tipAmount: Double = 0.0,
    val showPaymentGateway: Boolean = false,
    val isProcessing: Boolean = false,
    val orderId: String? = null,
    val instructions: String = "",
    val error: String? = null
)

class CheckoutViewModel(
    private val cartRepository: CartRepository,
    private val orderRepository: com.example.data.repository.OrderRepository,
    private val remoteConfigManager: com.example.util.RemoteConfigManager,
    private val placesRepository: PlacesRepository? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState

    val orderSummary = combine(
        cartRepository.cartItems, 
        _uiState,
        remoteConfigManager.deliveryFee
    ) { items, state, remoteDeliveryFee ->
        val subtotal = items.sumOf { it.price * it.quantity }
        val discountAmount = if (state.discount > 0) subtotal * state.discount else 0.0
        val tax = (subtotal - discountAmount) * 0.08
        val deliveryFee = if (subtotal > 0) remoteDeliveryFee else 0.0
        val tip = state.tipAmount
        val total = subtotal - discountAmount + tax + deliveryFee + tip
        
        mapOf(
            "subtotal" to subtotal,
            "discount" to discountAmount,
            "tax" to tax,
            "delivery" to deliveryFee,
            "tip" to tip,
            "total" to total
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = mapOf("subtotal" to 0.0, "discount" to 0.0, "tax" to 0.0, "delivery" to 0.0, "tip" to 0.0, "total" to 0.0)
    )

    fun searchPlaces(query: String) {
        if (query.isBlank()) {
            _uiState.update { it.copy(placePredictions = emptyList(), isSearchingPlaces = false) }
            return
        }
        _uiState.update { it.copy(isSearchingPlaces = true) }
        viewModelScope.launch {
            val results = placesRepository?.searchPlaces(query) ?: emptyList()
            _uiState.update { it.copy(placePredictions = results, isSearchingPlaces = false) }
        }
    }

    fun selectPlacePrediction(prediction: PlacePrediction) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeocodingLocation = true) }
            val geocoded = placesRepository?.getPlaceDetails(prediction.placeId, prediction.fullText)
                ?: GeocodedLocation(
                    formattedAddress = prediction.fullText,
                    street = prediction.primaryText,
                    city = prediction.secondaryText,
                    state = "",
                    postalCode = "",
                    latitude = 37.7749,
                    longitude = -122.4194
                )
            _uiState.update { 
                it.copy(
                    address = geocoded.formattedAddress,
                    selectedLocation = geocoded,
                    placePredictions = emptyList(),
                    isGeocodingLocation = false
                ) 
            }
        }
    }

    fun reverseGeocodeCoordinates(lat: Double, lng: Double) {
        _uiState.update { it.copy(isGeocodingLocation = true) }
        viewModelScope.launch {
            val geocoded = placesRepository?.reverseGeocode(lat, lng)
                ?: GeocodedLocation(
                    formattedAddress = "Pinned Location ($lat, $lng)",
                    street = "Pinned Location",
                    city = "City",
                    state = "CA",
                    postalCode = "94103",
                    latitude = lat,
                    longitude = lng
                )
            _uiState.update {
                it.copy(
                    address = geocoded.formattedAddress,
                    selectedLocation = geocoded,
                    isGeocodingLocation = false
                )
            }
        }
    }

    fun updateInstructions(instructions: String) {
        _uiState.update { it.copy(instructions = instructions) }
    }

    fun updateAddress(address: String) {
        _uiState.update { it.copy(address = address) }
    }

    fun updatePaymentMethod(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun setDiscount(discount: Double, code: String) {
        _uiState.update { it.copy(discount = discount, couponCode = code, error = null) }
    }

    fun setTipAmount(tip: Double) {
        _uiState.update { it.copy(tipAmount = tip) }
    }

    fun initiatePayment() {
        _uiState.update { it.copy(showPaymentGateway = true) }
    }

    fun cancelPayment() {
        _uiState.update { it.copy(showPaymentGateway = false) }
    }

    fun placeOrder() {
        _uiState.update { it.copy(isProcessing = true, error = null, showPaymentGateway = false) }
        
        viewModelScope.launch {
            // Simulate payment processing delay
            kotlinx.coroutines.delay(2000)
            
            // Mock success
            val newOrderId = UUID.randomUUID().toString().take(8)
            val items = cartRepository.cartItems.first()
            val summary = orderSummary.value
            
            val order = com.example.domain.model.Order(
                id = newOrderId,
                items = items,
                subtotal = summary["subtotal"] ?: 0.0,
                tax = summary["tax"] ?: 0.0,
                deliveryFee = summary["delivery"] ?: 0.0,
                total = summary["total"] ?: 0.0,
                address = _uiState.value.address,
                paymentMethod = _uiState.value.paymentMethod,
                status = "Confirmed",
                instructions = _uiState.value.instructions
            )
            orderRepository.saveOrder(order)
            
            // Sync to Firestore
            try {
                val firestore = FirebaseFirestore.getInstance()
                val orderMap = hashMapOf(
                    "id" to newOrderId,
                    "status" to "Confirmed",
                    "subtotal" to order.subtotal,
                    "tax" to order.tax,
                    "deliveryFee" to order.deliveryFee,
                    "total" to order.total,
                    "address" to order.address,
                    "paymentMethod" to order.paymentMethod,
                    "instructions" to (order.instructions ?: ""),
                    "timestamp" to System.currentTimeMillis(),
                    "items" to items.map { item ->
                        mapOf(
                            "menuItemId" to item.menuItemId,
                            "restaurantId" to item.restaurantId,
                            "name" to item.name,
                            "price" to item.price,
                            "quantity" to item.quantity
                        )
                    }
                )
                firestore.collection("orders").document(newOrderId).set(orderMap, SetOptions.merge())
            } catch (e: Exception) {
                // Ignore offline or failure
            }
            
            cartRepository.clearCart()
            _uiState.update { it.copy(isProcessing = false, orderId = newOrderId) }
        }
    }

    fun resetState() {
        _uiState.value = CheckoutUiState()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                CheckoutViewModel(
                    application.container.cartRepository,
                    application.container.orderRepository,
                    application.container.remoteConfigManager,
                    application.container.placesRepository
                )
            }
        }
    }
}
