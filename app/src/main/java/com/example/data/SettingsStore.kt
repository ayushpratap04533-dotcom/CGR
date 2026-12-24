package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.wholesaleDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "wholesaleflow_settings"
)

class SettingsStore(private val context: Context) {
    private val businessNameKey = stringPreferencesKey("business_name")

    val businessName: Flow<String> = context.wholesaleDataStore.data.map { prefs ->
        prefs[businessNameKey]?.takeIf { it.isNotBlank() } ?: "Demo Wholesale Hub"
    }

    suspend fun setBusinessName(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            context.wholesaleDataStore.edit { prefs ->
                prefs[businessNameKey] = trimmed
            }
        }
    }
}
