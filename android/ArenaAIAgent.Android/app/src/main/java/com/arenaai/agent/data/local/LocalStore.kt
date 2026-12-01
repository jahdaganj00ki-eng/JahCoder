package com.arenaai.agent.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/// Persistenz (SPEC §3.3): arena-open-tabs:v1, app_banner_state.
private val Context.dataStore by preferencesDataStore(name = "arena_prefs")

class LocalStore(private val context: Context) {
    private val openTabs = stringPreferencesKey("arena-open-tabs:v1")
    private val banner = stringPreferencesKey("app_banner_state")

    fun openTabs(): Flow<String?> = context.dataStore.data.map { it[openTabs] }
    fun bannerState(): Flow<String?> = context.dataStore.data.map { it[banner] }

    suspend fun saveOpenTabs(value: String) = context.dataStore.edit { it[openTabs] = value }
    suspend fun saveBannerState(value: String) = context.dataStore.edit { it[banner] = value }
}