package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Order(
    val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val tax: Double,
    val deliveryFee: Double,
    val total: Double,
    val address: String,
    val paymentMethod: String,
    val status: String,
    val rating: Int? = null,
    val review: String? = null,
    val instructions: String? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val items: List<CartItem>,
    val subtotal: Double,
    val tax: Double,
    val deliveryFee: Double,
    val total: Double,
    val address: String,
    val paymentMethod: String,
    val status: String,
    val rating: Int? = null,
    val review: String? = null,
    val instructions: String? = null,
    val isSynced: Boolean = false
)

fun OrderEntity.toDomain() = Order(id, items, subtotal, tax, deliveryFee, total, address, paymentMethod, status, rating, review, instructions, isSynced)

fun Order.toEntity() = OrderEntity(id, items, subtotal, tax, deliveryFee, total, address, paymentMethod, status, rating, review, instructions, isSynced)
