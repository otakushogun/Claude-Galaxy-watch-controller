package com.claude.galaxywatch.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.claude.galaxywatch.data.db.MessageEntity

// Pebble analogy: TextLayer with left/right alignment per message role
@Composable
fun ChatBubble(message: MessageEntity) {
    val isUser = message.role == "user"
    val bgColor = if (isUser)
        MaterialTheme.colors.primary.copy(alpha = 0.2f)
    else
        MaterialTheme.colors.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .background(bgColor, RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.caption2,
                color = if (isUser)
                    MaterialTheme.colors.primary
                else
                    MaterialTheme.colors.onSurface
            )
        }
    }
}
