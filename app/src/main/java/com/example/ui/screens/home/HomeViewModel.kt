package com.example.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.RestaurantRepository
import com.example.domain.model.Restaurant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val localizationManager: com.example.data.local.LocalizationManager,
    private val repository: RestaurantRepository,
    private val remoteConfigManager: com.example.util.RemoteConfigManager
) : ViewModel() {

    val promotionalBannerUrl: StateFlow<String?> = remoteConfigManager.promotionalBannerUrl

    private val _isHomeKitchenFilter = MutableStateFlow(false)
    val isHomeKitchenFilter: StateFlow<Boolean> = _isHomeKitchenFilter
    
    private val _isVeganFilter = MutableStateFlow(false)
    val isVeganFilter: StateFlow<Boolean> = _isVeganFilter
    
    private val _isGlutenFreeFilter = MutableStateFlow(false)
    val isGlutenFreeFilter: StateFlow<Boolean> = _isGlutenFreeFilter
    
    private val _isKetoFilter = MutableStateFlow(false)
    val isKetoFilter: StateFlow<Boolean> = _isKetoFilter

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedCuisine = MutableStateFlow<String?>(null)
    val selectedCuisine: StateFlow<String?> = _selectedCuisine

    val cuisines: StateFlow<List<String>> = repository.restaurants
        .map { restaurants -> restaurants.map { it.cuisine }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val uiState: StateFlow<List<Restaurant>> = combine(
        repository.restaurants,
        _isHomeKitchenFilter,
        _searchQuery,
        _selectedCuisine,
        _isVeganFilter,
        _isGlutenFreeFilter,
        _isKetoFilter
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val restaurants = args[0] as List<Restaurant>
        val isHomeKitchen = args[1] as Boolean
        val query = args[2] as String
        val cuisine = args[3] as String?
        val isVegan = args[4] as Boolean
        val isGlutenFree = args[5] as Boolean
        val isKeto = args[6] as Boolean
        
        var filtered = if (isHomeKitchen) {
            restaurants.filter { it.isHomeKitchen }
        } else {
            restaurants.filter { !it.isHomeKitchen }
        }
        
        if (isVegan) {
            filtered = filtered.filter { it.isVegan }
        }
        if (isGlutenFree) {
            filtered = filtered.filter { it.isGlutenFree }
        }
        if (isKeto) {
            filtered = filtered.filter { it.isKeto }
        }
        if (cuisine != null) {
            filtered = filtered.filter { it.cuisine == cuisine }
        }
        
        if (query.isNotBlank()) {
            filtered = filtered.filter { it.name.contains(query, ignoreCase = true) }
        }
        
        filtered
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        refresh()
    }

    val currentLanguage: StateFlow<String> = localizationManager.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "en")

    fun setLanguage(language: String) {
        viewModelScope.launch {
            localizationManager.setLanguage(language)
        }
    }

    fun setHomeKitchenFilter(isHome: Boolean) {
        _isHomeKitchenFilter.value = isHome
    }
    
    fun toggleVeganFilter() {
        _isVeganFilter.value = !_isVeganFilter.value
    }
    
    fun toggleGlutenFreeFilter() {
        _isGlutenFreeFilter.value = !_isGlutenFreeFilter.value
    }
    
    fun toggleKetoFilter() {
        _isKetoFilter.value = !_isKetoFilter.value
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCuisine(cuisine: String?) {
        _selectedCuisine.value = cuisine
    }

    private fun refresh() {
        viewModelScope.launch {
            repository.refreshRestaurants()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                HomeViewModel(
                    application.container.localizationManager,
                    application.container.restaurantRepository,
                    application.container.remoteConfigManager
                )
            }
        }
    }
}
