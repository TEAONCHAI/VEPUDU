package com.example.ui.screens.restaurant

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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RestaurantViewModel(
    savedStateHandle: SavedStateHandle,
    private val menuRepository: MenuRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    private val restaurantId: String = checkNotNull(savedStateHandle["restaurantId"])

    val menuItems: StateFlow<List<MenuItem>> = menuRepository.getMenuForRestaurant(restaurantId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            menuRepository.refreshMenu(restaurantId)
        }
    }

    fun addToCart(menuItem: MenuItem) {
        viewModelScope.launch {
            cartRepository.addToCart(menuItem)
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                val savedStateHandle = createSavedStateHandle()
                RestaurantViewModel(
                    savedStateHandle,
                    application.container.menuRepository,
                    application.container.cartRepository
                )
            }
        }
    }
}
