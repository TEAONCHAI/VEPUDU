package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.localizationDataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class LocalizationManager(private val context: Context) {

    companion object {
        val LANGUAGE_KEY = stringPreferencesKey("language_key")
    }

    val languageFlow: Flow<String> = context.localizationDataStore.data.map { preferences ->
        preferences[LANGUAGE_KEY] ?: "en"
    }

    suspend fun setLanguage(languageCode: String) {
        context.localizationDataStore.edit { preferences ->
            preferences[LANGUAGE_KEY] = languageCode
        }
    }
}
