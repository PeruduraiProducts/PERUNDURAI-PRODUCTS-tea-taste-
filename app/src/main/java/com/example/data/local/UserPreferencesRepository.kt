package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.teaCaddyDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tea_caddy_prefs"
)

data class UserPreferences(
    val useFahrenheit: Boolean = false,
    val lowStockNotificationsEnabled: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
        val LOW_STOCK_NOTIFICATIONS_ENABLED = booleanPreferencesKey("low_stock_notifications_enabled")
    }

    val preferences: Flow<UserPreferences> = context.teaCaddyDataStore.data.map { prefs ->
        UserPreferences(
            useFahrenheit = prefs[Keys.USE_FAHRENHEIT] ?: false,
            lowStockNotificationsEnabled = prefs[Keys.LOW_STOCK_NOTIFICATIONS_ENABLED] ?: true
        )
    }

    suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
        context.teaCaddyDataStore.edit { prefs ->
            prefs[Keys.USE_FAHRENHEIT] = useFahrenheit
        }
    }

    suspend fun setLowStockNotificationsEnabled(enabled: Boolean) {
        context.teaCaddyDataStore.edit { prefs ->
            prefs[Keys.LOW_STOCK_NOTIFICATIONS_ENABLED] = enabled
        }
    }
}
