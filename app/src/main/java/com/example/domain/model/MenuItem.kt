package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class MenuItem(
    val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val isAvailable: Boolean
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey val id: String,
    val restaurantId: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val isAvailable: Boolean
)

fun MenuItemEntity.toDomain() = MenuItem(id, restaurantId, name, description, price, imageUrl, category, isAvailable)
fun MenuItem.toEntity() = MenuItemEntity(id, restaurantId, name, description, price, imageUrl, category, isAvailable)
