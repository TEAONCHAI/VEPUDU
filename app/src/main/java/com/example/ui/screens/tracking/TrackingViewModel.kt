package com.example.ui.screens.tracking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.OrderRepository
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TrackingUiState(
    val orderId: String = "",
    val status: String = "Confirmed", // Confirmed, Preparing, Out for Delivery, Delivered
    val eta: String = "25 mins",
    val driverName: String = "Alex",
    val riderLocation: LatLng = LatLng(37.7749, -122.4194),
    val destinationLocation: LatLng = LatLng(37.7833, -122.4167),
    val route: List<LatLng> = emptyList(),
    val hasRated: Boolean = false,
    val isFirestoreConnected: Boolean = true,
    val lastUpdatedText: String? = null
)

class TrackingViewModel(
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TrackingUiState())
    val uiState: StateFlow<TrackingUiState> = _uiState.asStateFlow()

    private var trackingJob: Job? = null
    private var dbObservationJob: Job? = null
    private var firestoreListener: ListenerRegistration? = null

    private val kitchenLocation = LatLng(37.7749, -122.4194)
    private val userLocation = LatLng(37.7833, -122.4167)

    private val mockRoute = listOf(
        kitchenLocation,
        LatLng(37.7755, -122.4185),
        LatLng(37.7765, -122.4180),
        LatLng(37.7775, -122.4175),
        LatLng(37.7785, -122.4170),
        LatLng(37.7795, -122.4175),
        LatLng(37.7810, -122.4170),
        LatLng(37.7820, -122.4165),
        userLocation
    )
    
    init {
        _uiState.update { it.copy(route = mockRoute, riderLocation = kitchenLocation, destinationLocation = userLocation) }
    }

    fun startTracking(orderId: String) {
        _uiState.update { it.copy(orderId = orderId) }

        // Step 1: Subscribe to local Room DB updates
        dbObservationJob?.cancel()
        dbObservationJob = viewModelScope.launch {
            orderRepository.getOrderFlowById(orderId).collect { order ->
                if (order != null) {
                    _uiState.update { 
                        it.copy(
                            status = order.status,
                            hasRated = order.rating != null,
                            eta = if (order.status == "Delivered") "0 mins" else if (order.status == "Cancelled") "-" else it.eta
                        ) 
                    }
                    if (order.status == "Delivered" || order.status == "Cancelled") {
                        _uiState.update { it.copy(riderLocation = userLocation) }
                        trackingJob?.cancel()
                    }
                }
            }
        }

        // Step 2: Attach Real-Time Firebase Firestore Document Snapshot Listener
        listenToFirestoreOrderUpdates(orderId)
        
        // Step 3: Simulation fallback if needed
        trackingJob?.cancel()
        trackingJob = viewModelScope.launch {
            try {
                val order = orderRepository.getOrderById(orderId)
                if (order?.status == "Delivered" || order?.status == "Cancelled") {
                    return@launch
                }

                // Initial seed to Firestore if not present
                seedFirestoreOrder(orderId, order?.status ?: "Confirmed")

                // Simulate progress if Firestore is not pushing updates externally
                delay(3000)
                orderRepository.getOrderById(orderId)?.let { currentOrder ->
                    if (currentOrder.status == "Confirmed") {
                        updateStatusInFirestore(orderId, "Preparing")
                    }
                }
                
                delay(4000)
                orderRepository.getOrderById(orderId)?.let { currentOrder ->
                    if (currentOrder.status == "Preparing") {
                        updateStatusInFirestore(orderId, "Out for Delivery")
                    }
                }

                // Simulate moving along route
                for ((index, point) in mockRoute.withIndex()) {
                    _uiState.update { it.copy(riderLocation = point) }
                    val etaMins = ((mockRoute.size - 1 - index) * 2).coerceAtLeast(1)
                    if (index < mockRoute.size - 1) {
                        _uiState.update { it.copy(eta = "$etaMins mins") }
                        delay(2000)
                    }
                }
                
                orderRepository.getOrderById(orderId)?.let { currentOrder ->
                    if (currentOrder.status == "Out for Delivery") {
                        updateStatusInFirestore(orderId, "Delivered")
                    }
                }
            } catch (e: CancellationException) {
                // Job cancelled
            }
        }
    }

    private fun listenToFirestoreOrderUpdates(orderId: String) {
        firestoreListener?.remove()
        try {
            val docRef = FirebaseFirestore.getInstance().collection("orders").document(orderId)
            firestoreListener = docRef.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    _uiState.update { it.copy(isFirestoreConnected = false) }
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val remoteStatus = snapshot.getString("status")
                    val remoteEta = snapshot.getString("eta")
                    val remoteDriver = snapshot.getString("driverName")
                    val lat = snapshot.getDouble("riderLat")
                    val lng = snapshot.getDouble("riderLng")

                    val formattedTime = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())

                    _uiState.update { state ->
                        state.copy(
                            status = remoteStatus ?: state.status,
                            eta = remoteEta ?: state.eta,
                            driverName = remoteDriver ?: state.driverName,
                            riderLocation = if (lat != null && lng != null) LatLng(lat, lng) else state.riderLocation,
                            isFirestoreConnected = true,
                            lastUpdatedText = formattedTime
                        )
                    }

                    // Sync to local Room database
                    if (remoteStatus != null) {
                        viewModelScope.launch {
                            orderRepository.getOrderById(orderId)?.let { currentOrder ->
                                if (currentOrder.status != remoteStatus) {
                                    orderRepository.saveOrder(currentOrder.copy(status = remoteStatus))
                                }
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(isFirestoreConnected = false) }
        }
    }

    private fun seedFirestoreOrder(orderId: String, initialStatus: String) {
        try {
            val initialData = mapOf(
                "orderId" to orderId,
                "status" to initialStatus,
                "eta" to "20 mins",
                "driverName" to "Alex",
                "riderLat" to kitchenLocation.latitude,
                "riderLng" to kitchenLocation.longitude,
                "updatedAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance().collection("orders").document(orderId)
                .set(initialData, SetOptions.merge())
        } catch (e: Exception) {
            // Ignore if Firebase offline
        }
    }

    fun updateStatusInFirestore(orderId: String, newStatus: String) {
        viewModelScope.launch {
            val eta = when (newStatus) {
                "Confirmed" -> "25 mins"
                "Preparing" -> "20 mins"
                "Out for Delivery" -> "12 mins"
                "Delivered" -> "0 mins"
                else -> "-"
            }

            try {
                val updates = mapOf(
                    "status" to newStatus,
                    "eta" to eta,
                    "updatedAt" to System.currentTimeMillis()
                )
                FirebaseFirestore.getInstance().collection("orders").document(orderId)
                    .set(updates, SetOptions.merge())
            } catch (e: Exception) {
                // Fallback to local repo update
            }

            orderRepository.getOrderById(orderId)?.let { currentOrder ->
                orderRepository.saveOrder(currentOrder.copy(status = newStatus))
            }
        }
    }

    fun cancelOrder(orderId: String, reason: String) {
        trackingJob?.cancel()
        updateStatusInFirestore(orderId, "Cancelled")
        viewModelScope.launch {
            orderRepository.getOrderById(orderId)?.let { order ->
                orderRepository.saveOrder(order.copy(status = "Cancelled", review = "Cancel Reason: $reason"))
                _uiState.update { it.copy(status = "Cancelled", eta = "-") }
            }
        }
    }

    fun submitRating(orderId: String, rating: Int, review: String) {
        viewModelScope.launch {
            orderRepository.getOrderById(orderId)?.let { order ->
                orderRepository.saveOrder(order.copy(rating = rating, review = review))
                _uiState.update { it.copy(hasRated = true) }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        firestoreListener?.remove()
        firestoreListener = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                TrackingViewModel(application.container.orderRepository)
            }
        }
    }
}
