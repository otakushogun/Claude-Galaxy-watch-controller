package com.claude.galaxywatch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.galaxywatch.GalaxyWatchApp
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiKey: String = "",
    val model: String = "",
    val saved: Boolean = false
)

class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val ds = (app as GalaxyWatchApp).settingsDataStore

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(ds.apiKeyFlow, ds.modelFlow) { key, model ->
                SettingsUiState(apiKey = key, model = model)
            }.collect { state -> _uiState.value = state }
        }
    }

    fun saveApiKey(key: String) {
        viewModelScope.launch {
            ds.setApiKey(key)
            _uiState.update { it.copy(saved = true) }
        }
    }

    fun saveModel(model: String) {
        viewModelScope.launch { ds.setModel(model) }
    }

    fun clearSaved() {
        _uiState.update { it.copy(saved = false) }
    }
}
