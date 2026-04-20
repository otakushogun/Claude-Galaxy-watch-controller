package com.claude.galaxywatch.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.claude.galaxywatch.data.datastore.SettingsDataStore
import com.claude.galaxywatch.viewmodel.SettingsViewModel
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberScalingLazyListState()

    LaunchedEffect(uiState.saved) {
        if (uiState.saved) {
            delay(1500)
            viewModel.clearSaved()
            onBack()
        }
    }

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
        timeText = { TimeText() }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 24.dp, bottom = 40.dp, start = 8.dp, end = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                ListHeader { Text("Settings", style = MaterialTheme.typography.title3) }
            }

            item {
                Text(
                    "API Key",
                    style = MaterialTheme.typography.caption1,
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                )
            }

            item {
                val keyPreview = if (uiState.apiKey.isBlank()) "Tap to enter"
                    else "sk-ant-...${uiState.apiKey.takeLast(4)}"
                Chip(
                    onClick = { /* Production: launch RemoteInput for keyboard/voice entry */ },
                    label = { Text(keyPreview, style = MaterialTheme.typography.caption2) },
                    secondaryLabel = { Text("Anthropic API Key") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Text(
                    "Model",
                    style = MaterialTheme.typography.caption1,
                    modifier = Modifier.padding(top = 12.dp, bottom = 4.dp)
                )
            }

            // Haiku — fast, low-latency, ideal for a wearable
            item {
                Chip(
                    onClick = { viewModel.saveModel(SettingsDataStore.DEFAULT_MODEL) },
                    label = { Text("Haiku (fast)") },
                    colors = if (uiState.model == SettingsDataStore.DEFAULT_MODEL)
                        ChipDefaults.primaryChipColors()
                    else ChipDefaults.secondaryChipColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Sonnet — smarter, slightly slower
            item {
                Chip(
                    onClick = { viewModel.saveModel("claude-sonnet-4-6") },
                    label = { Text("Sonnet (smart)") },
                    colors = if (uiState.model == "claude-sonnet-4-6")
                        ChipDefaults.primaryChipColors()
                    else ChipDefaults.secondaryChipColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Button(
                    onClick = { viewModel.saveApiKey(uiState.apiKey) },
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(if (uiState.saved) "Saved!" else "Save")
                }
            }
        }
    }
}
