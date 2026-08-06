package com.example.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.FoodDeliveryApp
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.UserRepository
import com.example.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val isDarkMode: StateFlow<Boolean> = userPreferencesRepository.darkModeEnabled
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    init {
        viewModelScope.launch {
            userRepository.users.collect { users ->
                val currentUser = users.firstOrNull() ?: User(
                    id = "user1",
                    name = "John Doe",
                    email = "john@example.com",
                    role = "Customer"
                ).also { userRepository.saveUser(it) }
                
                _uiState.update { it.copy(user = currentUser, isLoading = false) }
            }
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.setDarkModeEnabled(enabled)
        }
    }

    fun addAddress(address: String) {
        val user = _uiState.value.user ?: return
        val newAddresses = user.addresses + address
        viewModelScope.launch {
            userRepository.saveUser(user.copy(addresses = newAddresses))
        }
    }
    
    fun removeAddress(address: String) {
        val user = _uiState.value.user ?: return
        val newAddresses = user.addresses - address
        viewModelScope.launch {
            userRepository.saveUser(user.copy(addresses = newAddresses))
        }
    }

    fun updateProfilePicture(uri: String) {
        val user = _uiState.value.user ?: return
        viewModelScope.launch {
            userRepository.saveUser(user.copy(profilePictureUri = uri))
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as FoodDeliveryApp)
                ProfileViewModel(
                    application.container.userRepository,
                    application.container.userPreferencesRepository
                )
            }
        }
    }
}
