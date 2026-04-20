package com.claude.galaxywatch.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.claude.galaxywatch.R

@Composable
fun VoiceInputButton(
    isListening: Boolean,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit
) {
    Button(
        onClick = if (isListening) onStopListening else onStartListening,
        colors = if (isListening)
            ButtonDefaults.primaryButtonColors(backgroundColor = MaterialTheme.colors.error)
        else
            ButtonDefaults.primaryButtonColors(),
        modifier = Modifier.size(ButtonDefaults.LargeButtonSize)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_mic),
            contentDescription = if (isListening) "Stop listening" else "Start voice input",
            modifier = Modifier.size(24.dp)
        )
    }
}
