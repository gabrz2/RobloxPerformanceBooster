package com.amora.rpb.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rpb_settings")

class SettingsRepository(private val context: Context) {
    private val profileKey = stringPreferencesKey("profile")
    val profile = context.dataStore.data.map { prefs ->
        runCatching { PerformanceProfile.valueOf(prefs[profileKey] ?: PerformanceProfile.BALANCED.name) }
            .getOrDefault(PerformanceProfile.BALANCED)
    }
    suspend fun setProfile(profile: PerformanceProfile) {
        context.dataStore.edit { it[profileKey] = profile.name }
    }
}
