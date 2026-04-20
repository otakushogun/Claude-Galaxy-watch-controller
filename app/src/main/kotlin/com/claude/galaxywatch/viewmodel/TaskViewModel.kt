package com.claude.galaxywatch.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.claude.galaxywatch.GalaxyWatchApp
import com.claude.galaxywatch.data.db.TaskEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<TaskEntity> = emptyList(),
    val showAddDialog: Boolean = false
)

class TaskViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = (app as GalaxyWatchApp).taskRepository

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.allTasks.collect { tasks ->
                _uiState.update { it.copy(tasks = tasks) }
            }
        }
    }

    fun addTask(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch { repo.addTask(title) }
    }

    fun completeTask(id: Long) {
        viewModelScope.launch { repo.completeTask(id) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { repo.deleteTask(task) }
    }

    fun setActiveTask(id: Long) {
        viewModelScope.launch { repo.setActiveTask(id) }
    }

    fun showAddDialog(show: Boolean) {
        _uiState.update { it.copy(showAddDialog = show) }
    }
}
