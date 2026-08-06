package com.example.ui.screens.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.CartRepository
import com.example.data.repository.MenuRepository
import com.example.domain.model.MenuItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductDetailViewModel(
    private val menuRepository: MenuRepository,
    private val cartRepository: CartRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String = checkNotNull(savedStateHandle["productId"])

    private val _menuItem = MutableStateFlow<MenuItem?>(null)
    val menuItem: StateFlow<MenuItem?> = _menuItem.asStateFlow()

    init {
        viewModelScope.launch {
            menuRepository.getMenuItemById(productId).collect { item ->
                _menuItem.value = item
            }
        }
    }

    fun addToCart() {
        val item = _menuItem.value ?: return
        viewModelScope.launch {
            cartRepository.addToCart(item)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                ProductDetailViewModel(
                    application.container.menuRepository,
                    application.container.cartRepository,
                    this.createSavedStateHandle()
                )
            }
        }
    }
}
