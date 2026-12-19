package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.vpnDataStore: DataStore<Preferences> by preferencesDataStore(name = "techvpn_prefs")

class VpnPreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val settingsKey = stringPreferencesKey("vpn_settings_json")

    val settingsFlow: Flow<VpnSettings> = context.vpnDataStore.data.map { prefs ->
        val raw = prefs[settingsKey]
        if (raw.isNullOrBlank()) {
            VpnSettings()
        } else {
            runCatching { json.decodeFromString<VpnSettings>(raw) }
                .getOrElse { VpnSettings() }
        }
    }

    suspend fun updateSettings(transform: (VpnSettings) -> VpnSettings) {
        context.vpnDataStore.edit { prefs ->
            val current = prefs[settingsKey]?.let {
                runCatching { json.decodeFromString<VpnSettings>(it) }.getOrNull()
            } ?: VpnSettings()
            val updated = transform(current)
            prefs[settingsKey] = json.encodeToString(updated)
        }
    }
}
