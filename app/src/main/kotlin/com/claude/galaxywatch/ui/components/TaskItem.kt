package com.claude.galaxywatch.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.*
import com.claude.galaxywatch.R
import com.claude.galaxywatch.data.db.TaskEntity

// Pebble analogy: MenuLayer row with select_click → reveal action row,
// matching Pebble's back-button secondary action pattern.
@Composable
fun TaskItem(
    task: TaskEntity,
    onComplete: () -> Unit,
    onDelete: () -> Unit,
    onSetActive: () -> Unit
) {
    var showActions by remember { mutableStateOf(false) }

    if (showActions) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            CompactChip(
                onClick = { onComplete(); showActions = false },
                label = { Text("Done") },
                colors = ChipDefaults.primaryChipColors(),
                modifier = Modifier.weight(1f)
            )
            CompactChip(
                onClick = { onSetActive(); showActions = false },
                label = { Text("Pin") },
                colors = ChipDefaults.secondaryChipColors(),
                modifier = Modifier.weight(1f)
            )
            CompactChip(
                onClick = { onDelete(); showActions = false },
                label = { Text("Del") },
                colors = ChipDefaults.chipColors(backgroundColor = MaterialTheme.colors.error),
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        Chip(
            onClick = { showActions = true },
            label = {
                Text(
                    task.title,
                    style = MaterialTheme.typography.caption1,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                )
            },
            secondaryLabel = if (task.isActive) {
                { Text("On Tile", style = MaterialTheme.typography.caption3) }
            } else null,
            icon = if (task.isCompleted) {
                {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = "Completed",
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else null,
            colors = if (task.isActive)
                ChipDefaults.primaryChipColors()
            else
                ChipDefaults.secondaryChipColors(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
