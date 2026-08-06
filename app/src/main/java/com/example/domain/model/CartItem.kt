package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class CartItem(
    val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val price: Double,
    val quantity: Int
)

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val menuItemId: String,
    val restaurantId: String,
    val name: String,
    val price: Double,
    val quantity: Int
)

fun CartItemEntity.toDomain() = CartItem(menuItemId, restaurantId, name, price, quantity)
fun CartItem.toEntity() = CartItemEntity(menuItemId, restaurantId, name, price, quantity)
