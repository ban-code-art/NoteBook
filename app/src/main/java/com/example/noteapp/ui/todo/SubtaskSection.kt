package com.example.noteapp.ui.todo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.SubtaskItem
import com.example.noteapp.ui.theme.PriorityLow

@Composable
fun SubtaskSection(
    subtasks: List<SubtaskItem>,
    onSubtasksChange: (List<SubtaskItem>) -> Unit
) {
    var newSubtask by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth()) {
        // 已添加的子任务
        subtasks.forEachIndexed { index, item ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val updated = subtasks.toMutableList()
                        updated[index] = item.copy(isCompleted = !item.isCompleted)
                        onSubtasksChange(updated)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        Icons.Outlined.Circle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (item.isCompleted) PriorityLow
                               else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (item.isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onSubtasksChange(subtasks.filterIndexed { i, _ -> i != index })
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "删除",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f))
                }
            }
        }

        // 添加新子任务
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newSubtask,
                onValueChange = { newSubtask = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("添加子任务...", style = MaterialTheme.typography.bodySmall) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp)
            )
            Spacer(Modifier.width(4.dp))
            IconButton(
                onClick = {
                    val trimmed = newSubtask.trim()
                    if (trimmed.isNotEmpty()) {
                        val updated = subtasks.toMutableList()
                        updated.add(SubtaskItem(title = trimmed, order = updated.size))
                        onSubtasksChange(updated)
                        newSubtask = ""
                    }
                },
                enabled = newSubtask.isNotBlank(),
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "添加",
                    modifier = Modifier.size(18.dp),
                    tint = if (newSubtask.isNotBlank()) MaterialTheme.colorScheme.primary
                           else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f))
            }
        }
    }
}
