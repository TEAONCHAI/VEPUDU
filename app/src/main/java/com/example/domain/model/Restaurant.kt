package com.example.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

data class Restaurant(
    val id: String,
    val name: String,
    val rating: Double,
    val imageUrl: String,
    val isHomeKitchen: Boolean,
    val cuisine: String,
    val isVegan: Boolean = false,
    val isGlutenFree: Boolean = false,
    val isKeto: Boolean = false
)

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey val id: String,
    val name: String,
    val rating: Double,
    val imageUrl: String,
    val isHomeKitchen: Boolean,
    val cuisine: String,
    val isVegan: Boolean = false,
    val isGlutenFree: Boolean = false,
    val isKeto: Boolean = false
)

fun RestaurantEntity.toDomain() = Restaurant(id, name, rating, imageUrl, isHomeKitchen, cuisine, isVegan, isGlutenFree, isKeto)
fun Restaurant.toEntity() = RestaurantEntity(id, name, rating, imageUrl, isHomeKitchen, cuisine, isVegan, isGlutenFree, isKeto)
