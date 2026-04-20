package com.claude.galaxywatch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.galaxywatch.GalaxyWatchApp
import com.claude.galaxywatch.data.db.MessageEntity
import com.claude.galaxywatch.data.network.ApiResult
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ChatUiState(
    val messages: List<MessageEntity> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isListening: Boolean = false
)

// Pebble analogy: worker task (background C process) ↔ coroutine in viewModelScope
// UI reacts to StateFlow rather than polling, mirroring Pebble's event-driven layer callbacks.
class ChatViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as GalaxyWatchApp).conversationRepository

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.messages.collect { msgs ->
                _uiState.update { it.copy(messages = msgs) }
            }
        }
    }

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repo.sendMessage(text)) {
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = result.message)
                }
                is ApiResult.Success -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = null)
                }
            }
        }
    }

    fun setListening(listening: Boolean) {
        _uiState.update { it.copy(isListening = listening) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun clearHistory() {
        viewModelScope.launch { repo.clearHistory() }
    }
}
