package com.claude.galaxywatch.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.items
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material.*
import com.claude.galaxywatch.ui.components.ChatBubble
import com.claude.galaxywatch.ui.components.VoiceInputButton
import com.claude.galaxywatch.viewmodel.ChatViewModel

// Pebble analogy:
//   ScalingLazyColumn  ↔  ScrollLayer / TextLayer (scrolling text area)
//   CompactChip row    ↔  ActionBarLayer (bottom button row)
//   VoiceInputButton   ↔  SELECT button handler → action callback
@Composable
fun HomeScreen(
    onNavigateToTasks: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberScalingLazyListState()
    val context = LocalContext.current

    LaunchedEffect(uiState.messages.size) {
        if (uiState.messages.isNotEmpty()) {
            listState.animateScrollToItem(uiState.messages.size - 1)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* permission result handled in next interaction */ }

    Scaffold(
        positionIndicator = { PositionIndicator(scalingLazyListState = listState) },
        timeText = { TimeText() }
    ) {
        ScalingLazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 40.dp, bottom = 80.dp, start = 8.dp, end = 8.dp
            )
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompactChip(
                        onClick = onNavigateToTasks,
                        label = { Text("Tasks", style = MaterialTheme.typography.caption3) },
                        modifier = Modifier.weight(1f)
                    )
                    CompactChip(
                        onClick = onNavigateToSettings,
                        label = { Text("Settings", style = MaterialTheme.typography.caption3) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (uiState.messages.isEmpty()) {
                item {
                    Text(
                        text = "Ask Claude anything...",
                        style = MaterialTheme.typography.body2,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            items(uiState.messages) { message ->
                ChatBubble(message = message)
            }

            if (uiState.isLoading) {
                item {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(24.dp)
                            .padding(4.dp)
                    )
                }
            }

            uiState.errorMessage?.let { error ->
                item {
                    Text(
                        text = error,
                        style = MaterialTheme.typography.caption2,
                        color = MaterialTheme.colors.error,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }

            item {
                VoiceInputButton(
                    isListening = uiState.isListening,
                    onStartListening = {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        viewModel.setListening(true)
                        startSpeechRecognition(context) { result ->
                            viewModel.setListening(false)
                            viewModel.sendMessage(result)
                        }
                    },
                    onStopListening = { viewModel.setListening(false) }
                )
            }
        }
    }
}

// SpeechRecognizer must be called and receive callbacks on the main thread.
// Kept here rather than in ViewModel to satisfy that constraint.
private fun startSpeechRecognition(context: Context, onResult: (String) -> Unit) {
    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
    }

    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onError(error: Int) { recognizer.destroy() }
        override fun onResults(results: Bundle?) {
            val text = results
                ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                ?.firstOrNull() ?: ""
            if (text.isNotBlank()) onResult(text)
            recognizer.destroy()
        }
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    recognizer.startListening(intent)
}
