package com.claude.galaxywatch.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Colors

// Pebble used a minimal 2-bit palette; here we use a minimal dark palette
// that reads well on a round AMOLED display with pure black background.
private val WatchColors = Colors(
    primary = Color(0xFF4FC3F7),        // sky blue, Claude-adjacent
    primaryVariant = Color(0xFF0288D1),
    secondary = Color(0xFF81C784),      // green for task completion
    background = Color.Black,
    surface = Color(0xFF1A1A1A),
    onPrimary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    error = Color(0xFFCF6679)
)

@Composable
fun WatchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = WatchColors,
        content = content
    )
}
