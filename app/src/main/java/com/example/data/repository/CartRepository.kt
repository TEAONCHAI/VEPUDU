package com.example.data.repository

import com.example.data.local.CartDao
import com.example.domain.model.CartItem
import com.example.domain.model.MenuItem
import com.example.domain.model.toDomain
import com.example.domain.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

open class CartRepository(
    private val dao: CartDao
) {
    open val cartItems: Flow<List<CartItem>> = dao.getCartItems().map { entities ->
        entities.map { it.toDomain() }
    }

    open suspend fun addToCart(menuItem: MenuItem, quantity: Int = 1) {
        val existingItem = dao.getCartItemById(menuItem.id)
        val newQuantity = (existingItem?.quantity ?: 0) + quantity
        val cartItem = CartItem(
            menuItemId = menuItem.id,
            restaurantId = menuItem.restaurantId,
            name = menuItem.name,
            price = menuItem.price,
            quantity = newQuantity
        )
        dao.insertOrUpdate(cartItem.toEntity())
    }

    open suspend fun addCartItem(cartItem: CartItem) {
        val existingItem = dao.getCartItemById(cartItem.menuItemId)
        val newQuantity = (existingItem?.quantity ?: 0) + cartItem.quantity
        val updatedCartItem = cartItem.copy(quantity = newQuantity)
        dao.insertOrUpdate(updatedCartItem.toEntity())
    }

    open suspend fun updateQuantity(menuItemId: String, quantity: Int) {
        if (quantity <= 0) {
            dao.deleteItem(menuItemId)
        } else {
            dao.updateQuantity(menuItemId, quantity)
        }
    }

    open suspend fun clearCart() {
        dao.clearCart()
    }
}
