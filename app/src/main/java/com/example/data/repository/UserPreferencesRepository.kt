package com.example.data.repository

import com.example.data.local.SelectedMode
import com.example.data.local.SessionManager
import kotlinx.coroutines.flow.Flow

class UserPreferencesRepository(
    private val sessionManager: SessionManager
) {
    val selectedMode: Flow<SelectedMode> = sessionManager.selectedMode
    val authToken: Flow<String?> = sessionManager.authToken
    val refreshToken: Flow<String?> = sessionManager.refreshToken
    val isLoggedIn: Flow<Boolean> = sessionManager.isLoggedIn
    val userRole: Flow<String?> = sessionManager.userRole
    val pushNotificationsEnabled: Flow<Boolean> = sessionManager.pushNotificationsEnabled
    val darkModeEnabled: Flow<Boolean> = sessionManager.darkModeEnabled

    suspend fun setSelectedMode(mode: SelectedMode) {
        sessionManager.setSelectedMode(mode)
    }

    suspend fun saveAuthTokens(authToken: String, refreshToken: String? = null) {
        sessionManager.saveAuthTokens(authToken, refreshToken)
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        sessionManager.setPushNotificationsEnabled(enabled)
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        sessionManager.setDarkModeEnabled(enabled)
    }

    suspend fun clearSession() {
        sessionManager.clearSession()
    }
}
