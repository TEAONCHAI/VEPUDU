package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

enum class SelectedMode {
    RESTAURANT,
    HOME_KITCHEN
}

class SessionManager(private val context: Context) {

    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val USER_ROLE = stringPreferencesKey("user_role")
        val USER_TOKEN = stringPreferencesKey("user_token")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val SELECTED_MODE = stringPreferencesKey("selected_mode") // "RESTAURANT" or "HOME_KITCHEN"
        val PUSH_NOTIFICATIONS_ENABLED = booleanPreferencesKey("push_notifications_enabled")
        val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_LOGGED_IN] ?: false
    }

    val userRole: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[USER_ROLE]
    }

    val authToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[AUTH_TOKEN] ?: preferences[USER_TOKEN]
    }

    val refreshToken: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[REFRESH_TOKEN]
    }

    val selectedMode: Flow<SelectedMode> = context.dataStore.data.map { preferences ->
        val modeStr = preferences[SELECTED_MODE] ?: SelectedMode.RESTAURANT.name
        try {
            SelectedMode.valueOf(modeStr)
        } catch (e: Exception) {
            SelectedMode.RESTAURANT
        }
    }

    val pushNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PUSH_NOTIFICATIONS_ENABLED] ?: true
    }

    val darkModeEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[DARK_MODE_ENABLED] ?: false
    }

    suspend fun saveSession(token: String, role: String, refreshToken: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[IS_LOGGED_IN] = true
            preferences[USER_TOKEN] = token
            preferences[AUTH_TOKEN] = token
            preferences[USER_ROLE] = role
            if (refreshToken != null) {
                preferences[REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun saveAuthTokens(authToken: String, refreshToken: String? = null) {
        context.dataStore.edit { preferences ->
            preferences[AUTH_TOKEN] = authToken
            preferences[USER_TOKEN] = authToken
            if (refreshToken != null) {
                preferences[REFRESH_TOKEN] = refreshToken
            }
        }
    }

    suspend fun setSelectedMode(mode: SelectedMode) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_MODE] = mode.name
        }
    }

    suspend fun setPushNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PUSH_NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[DARK_MODE_ENABLED] = enabled
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}

