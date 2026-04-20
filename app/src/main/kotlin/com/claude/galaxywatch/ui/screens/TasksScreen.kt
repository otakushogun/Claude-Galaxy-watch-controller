package com.claude.galaxywatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.claude.galaxywatch.ui.components.TaskItem
import com.claude.galaxywatch.viewmodel.TaskViewModel

// Pebble analogy: MenuLayer with title rows ↔ ScalingLazyColumn of Chips.
// Tap a task to reveal Done/Pin/Del action row (mirrors Pebble's BACK-button secondary action).
@Composable
fun TasksScreen(
    onBack: () -> Unit,
    viewModel: TaskViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberScalingLazyListState()

    if (uiState.showAddDialog) {
        Alert(
            title = { Text("Add Task", style = MaterialTheme.typography.title3) },
            negativeButton = {
                Button(
                    onClick = { viewModel.showAddDialog(false) },
                    colors = ButtonDefaults.secondaryButtonColors()
                ) { Text("Cancel") }
            },
            positiveButton = {
                Button(onClick = {
                    viewModel.addTask("Task ${uiState.tasks.size + 1}")
                    viewModel.showAddDialog(false)
                }) { Text("Add") }
            }
        ) {
            Text(
                "A placeholder task is added. Edit its name via the companion app or voice.",
                style = MaterialTheme.typography.body2
            )
        }
        return
    }

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
        timeText = { TimeText() }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp, start = 8.dp, end = 8.dp)
        ) {
            item {
                ListHeader { Text("Cowork Tasks", style = MaterialTheme.typography.title3) }
            }

            if (uiState.tasks.isEmpty()) {
                item {
                    Text(
                        "No tasks yet. Tap + to add one.",
                        style = MaterialTheme.typography.caption2,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }

            items(uiState.tasks) { task ->
                TaskItem(
                    task = task,
                    onComplete = { viewModel.completeTask(task.id) },
                    onDelete = { viewModel.deleteTask(task) },
                    onSetActive = { viewModel.setActiveTask(task.id) }
                )
            }

            item {
                Chip(
                    onClick = { viewModel.showAddDialog(true) },
                    label = { Text("+ Add Task") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
