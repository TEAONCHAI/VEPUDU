package com.example.ui.screens.orderhistory

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.CartRepository
import com.example.data.repository.OrderRepository
import com.example.domain.model.CartItem
import com.example.domain.model.Order
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class OrderFilter {
    ALL, PROCESSING, DELIVERED, CANCELLED, UNRATED
}

class OrderHistoryViewModel(
    private val orderRepository: OrderRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val firestore = FirebaseFirestore.getInstance()
    private var firestoreListener: ListenerRegistration? = null

    private val _filter = MutableStateFlow(OrderFilter.ALL)
    private val _searchQuery = MutableStateFlow("")
    private val _userMessage = MutableStateFlow<String?>(null)
    private val _isLoading = MutableStateFlow(false)

    val filter: StateFlow<OrderFilter> = _filter
    val searchQuery: StateFlow<String> = _searchQuery
    val userMessage: StateFlow<String?> = _userMessage
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        listenToFirestoreOrders()
    }

    private fun listenToFirestoreOrders() {
        _isLoading.value = true
        firestoreListener?.remove()
        
        firestoreListener = firestore.collection("orders")
            .addSnapshotListener { snapshot, error ->
                _isLoading.value = false
                if (error != null) {
                    Log.w("OrderHistoryVM", "Listen failed.", error)
                    ensureSeedOrdersIfEmpty()
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val firestoreOrders = snapshot.documents.mapNotNull { doc ->
                        parseFirestoreOrder(doc)
                    }
                    if (firestoreOrders.isNotEmpty()) {
                        viewModelScope.launch {
                            orderRepository.saveOrders(firestoreOrders)
                        }
                    } else {
                        ensureSeedOrdersIfEmpty()
                    }
                } else {
                    ensureSeedOrdersIfEmpty()
                }
            }
    }

    private fun ensureSeedOrdersIfEmpty() {
        viewModelScope.launch {
            val existing = orderRepository.orders.first()
            if (existing.isEmpty()) {
                val seedOrders = listOf(
                    Order(
                        id = "ORD-8921",
                        items = listOf(
                            CartItem("m1", "r1", "Butter Chicken", 320.0, 1),
                            CartItem("m2", "r1", "Garlic Naan", 60.0, 2)
                        ),
                        subtotal = 440.0,
                        tax = 35.2,
                        deliveryFee = 30.0,
                        total = 505.2,
                        address = "123 Green Park, Block B, New Delhi",
                        paymentMethod = "UPI",
                        status = "Delivered",
                        rating = 5,
                        review = "Delicious food and super fast delivery!"
                    ),
                    Order(
                        id = "ORD-7432",
                        items = listOf(
                            CartItem("m3", "r2", "Paneer Tikka Masala", 280.0, 1),
                            CartItem("m4", "r2", "Jeera Rice", 140.0, 1)
                        ),
                        subtotal = 420.0,
                        tax = 33.6,
                        deliveryFee = 30.0,
                        total = 483.6,
                        address = "456 Cyber City, Tower A, Gurgaon",
                        paymentMethod = "Card",
                        status = "Processing",
                        instructions = "Please don't ring the bell, leave at door."
                    ),
                    Order(
                        id = "ORD-6109",
                        items = listOf(
                            CartItem("m5", "r3", "Veg Deluxe Burger", 180.0, 2),
                            CartItem("m6", "r3", "Peri Peri Fries", 120.0, 1)
                        ),
                        subtotal = 480.0,
                        tax = 38.4,
                        deliveryFee = 30.0,
                        total = 548.4,
                        address = "789 Park Street, Flat 402, Bengaluru",
                        paymentMethod = "Cash on Delivery",
                        status = "Cancelled",
                        instructions = "Cancelled by user"
                    ),
                    Order(
                        id = "ORD-5284",
                        items = listOf(
                            CartItem("m7", "r4", "Masala Dosa", 150.0, 1),
                            CartItem("m8", "r4", "Filter Coffee", 50.0, 1)
                        ),
                        subtotal = 200.0,
                        tax = 16.0,
                        deliveryFee = 30.0,
                        total = 246.0,
                        address = "123 Green Park, Block B, New Delhi",
                        paymentMethod = "UPI",
                        status = "Delivered"
                    )
                )
                orderRepository.saveOrders(seedOrders)
                // Write seed orders to Firestore for sync
                try {
                    seedOrders.forEach { seed ->
                        val map = hashMapOf(
                            "id" to seed.id,
                            "status" to seed.status,
                            "subtotal" to seed.subtotal,
                            "tax" to seed.tax,
                            "deliveryFee" to seed.deliveryFee,
                            "total" to seed.total,
                            "address" to seed.address,
                            "paymentMethod" to seed.paymentMethod,
                            "rating" to seed.rating,
                            "review" to seed.review,
                            "items" to seed.items.map { item ->
                                mapOf(
                                    "menuItemId" to item.menuItemId,
                                    "restaurantId" to item.restaurantId,
                                    "name" to item.name,
                                    "price" to item.price,
                                    "quantity" to item.quantity
                                )
                            }
                        )
                        firestore.collection("orders").document(seed.id).set(map)
                    }
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }
    }

    private fun parseFirestoreOrder(doc: com.google.firebase.firestore.DocumentSnapshot): Order? {
        return try {
            val id = doc.getString("id") ?: doc.id
            val status = doc.getString("status") ?: "Processing"
            val subtotal = (doc.get("subtotal") as? Number)?.toDouble() ?: 0.0
            val tax = (doc.get("tax") as? Number)?.toDouble() ?: 0.0
            val deliveryFee = (doc.get("deliveryFee") as? Number)?.toDouble() ?: 30.0
            val total = (doc.get("total") as? Number)?.toDouble() ?: (subtotal + tax + deliveryFee)
            val address = doc.getString("address") ?: "Address not provided"
            val paymentMethod = doc.getString("paymentMethod") ?: "Card"
            val instructions = doc.getString("instructions")
            val rating = (doc.get("rating") as? Number)?.toInt()
            val review = doc.getString("review")

            @Suppress("UNCHECKED_CAST")
            val rawItems = doc.get("items") as? List<Map<String, Any>> ?: emptyList()
            val items = rawItems.map { map ->
                CartItem(
                    menuItemId = map["menuItemId"] as? String ?: UUID.randomUUID().toString(),
                    restaurantId = map["restaurantId"] as? String ?: "rest_1",
                    name = map["name"] as? String ?: "Item",
                    price = (map["price"] as? Number)?.toDouble() ?: 0.0,
                    quantity = (map["quantity"] as? Number)?.toInt() ?: 1
                )
            }

            Order(
                id = id,
                items = items,
                subtotal = subtotal,
                tax = tax,
                deliveryFee = deliveryFee,
                total = total,
                address = address,
                paymentMethod = paymentMethod,
                status = status,
                rating = rating,
                review = review,
                instructions = instructions,
                isSynced = true
            )
        } catch (e: Exception) {
            null
        }
    }

    val orders: StateFlow<List<Order>> = combine(
        orderRepository.orders,
        _filter,
        _searchQuery
    ) { allOrders, filter, query ->
        allOrders.filter { order ->
            val matchesFilter = when (filter) {
                OrderFilter.ALL -> true
                OrderFilter.PROCESSING -> order.status in listOf("Processing", "Confirmed", "Preparing", "Out for Delivery", "Pending", "Picked Up")
                OrderFilter.DELIVERED -> order.status == "Delivered"
                OrderFilter.CANCELLED -> order.status == "Cancelled"
                OrderFilter.UNRATED -> order.status == "Delivered" && order.rating == null
            }
            val matchesSearch = query.isBlank() ||
                    order.id.contains(query, ignoreCase = true) ||
                    order.items.any { it.name.contains(query, ignoreCase = true) }
            matchesFilter && matchesSearch
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun setFilter(filter: OrderFilter) {
        _filter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun submitRating(order: Order, rating: Int, review: String) {
        submitRating(orderId = order.id, rating = rating, review = review)
    }

    fun submitRating(orderId: String, rating: Int, review: String) {
        if (rating !in 1..5) {
            _userMessage.value = "Please select a rating between 1 and 5 stars."
            return
        }
        viewModelScope.launch {
            val existingOrder = orderRepository.getOrderById(orderId)
            if (existingOrder != null) {
                val updatedOrder = existingOrder.copy(
                    rating = rating,
                    review = review.trim().ifEmpty { null }
                )
                orderRepository.saveOrder(updatedOrder)
                try {
                    firestore.collection("orders").document(orderId).update(
                        mapOf(
                            "rating" to rating,
                            "review" to review.trim().ifEmpty { null }
                        )
                    )
                } catch (e: Exception) {
                    // Ignore
                }
                _userMessage.value = "Thank you for rating your order!"
            } else {
                _userMessage.value = "Order not found."
            }
        }
    }

    fun deleteRating(orderId: String) {
        viewModelScope.launch {
            val existingOrder = orderRepository.getOrderById(orderId)
            if (existingOrder != null) {
                val updatedOrder = existingOrder.copy(rating = null, review = null)
                orderRepository.saveOrder(updatedOrder)
                try {
                    firestore.collection("orders").document(orderId).update(
                        mapOf(
                            "rating" to null,
                            "review" to null
                        )
                    )
                } catch (e: Exception) {
                    // Ignore
                }
                _userMessage.value = "Rating removed."
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun reorder(order: Order, onNavigateToCart: () -> Unit) {
        viewModelScope.launch {
            order.items.forEach { item ->
                cartRepository.addCartItem(item)
            }
            onNavigateToCart()
        }
    }

    override fun onCleared() {
        super.onCleared()
        firestoreListener?.remove()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                OrderHistoryViewModel(
                    application.container.orderRepository,
                    application.container.cartRepository
                )
            }
        }
    }
}
