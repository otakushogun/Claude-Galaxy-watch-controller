package com.claude.galaxywatch.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    companion object {
        val API_KEY = stringPreferencesKey("claude_api_key")
        val CLAUDE_MODEL = stringPreferencesKey("claude_model")
        // Haiku is ideal for watch — fast, low latency, keeps responses concise
        const val DEFAULT_MODEL = "claude-haiku-4-5-20251001"
    }

    val apiKeyFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[API_KEY] ?: "" }

    val modelFlow: Flow<String> = context.dataStore.data
        .map { prefs -> prefs[CLAUDE_MODEL] ?: DEFAULT_MODEL }

    suspend fun setApiKey(key: String) {
        context.dataStore.edit { it[API_KEY] = key }
    }

    suspend fun setModel(model: String) {
        context.dataStore.edit { it[CLAUDE_MODEL] = model }
    }
}
