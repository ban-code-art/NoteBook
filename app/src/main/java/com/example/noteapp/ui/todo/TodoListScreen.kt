package com.example.noteapp.ui.todo

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.SubtaskItem
import com.example.noteapp.data.entity.Todo
import com.example.noteapp.ui.theme.PriorityHigh
import com.example.noteapp.ui.theme.PriorityLow
import com.example.noteapp.ui.theme.PriorityMedium
import com.example.noteapp.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    viewModel: TodoViewModel,
    onOpenEditSheet: (Todo?) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    var completedExpanded by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showNewSheet(); onOpenEditSheet(null) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建待办", modifier = Modifier.size(26.dp))
            }
        }
    ) { padding ->
        if (listState.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("加载中...", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else if (listState.activeTodos.isEmpty() && listState.completedTodos.isEmpty()) {
            EmptyTodoState(Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                // ── 标题 ──
                item {
                    Text(
                        text = "计划",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
                    )
                }

                // ── 今日概览卡片 ──
                item {
                    TodayOverviewCard(
                        activeTodos = listState.activeTodos,
                        completedTodos = listState.completedTodos
                    )
                }

                // ── 活跃待办（按日期分组）──
                val grouped = groupTodosByDate(listState.activeTodos)
                val groupOrder = listOf("已过期", "今天", "明天", "更晚")

                for (label in groupOrder) {
                    val todos = grouped[label] ?: continue
                    item {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (label == "已过期")
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "${todos.size}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            )
                        }
                    }
                    items(todos, key = { it.id }) { todo ->
                        TodoItem(
                            todo = todo,
                            onToggle = { viewModel.toggleComplete(todo) },
                            onClick = {
                                viewModel.showEditSheet(todo)
                                onOpenEditSheet(todo)
                            },
                            onDelete = { viewModel.deleteTodo(todo) }
                        )
                    }
                }

                // ── 已完成待办 ──
                if (listState.completedTodos.isNotEmpty()) {
                    android.util.Log.d("TodoListScreen", "Rendering completed section: count=${listState.completedTodos.size}, expanded=$completedExpanded")
                    item { Spacer(Modifier.height(8.dp)) }
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { completedExpanded = !completedExpanded }
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    "已完成 ${listState.completedTodos.size} 项",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                )
                            }
                            Icon(
                                if (completedExpanded) Icons.Default.ExpandLess
                                else Icons.Default.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }

                    if (completedExpanded) {
                        items(listState.completedTodos, key = { it.id }) { todo ->
                            CompletedTodoItem(
                                todo = todo,
                                onDelete = { viewModel.deleteTodo(todo) },
                                onToggle = { viewModel.toggleComplete(todo) }
                            )
                        }
                    }
                }

                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }
}

// ── 今日概览卡片（暖调深色面板）──
@Composable
private fun TodayOverviewCard(
    activeTodos: List<Todo>,
    completedTodos: List<Todo>
) {
    val todayTodos = activeTodos.filter { it.dueDate != null && DateUtils.isToday(it.dueDate) }
    val total = todayTodos.size + completedTodos.size
    val done = completedTodos.size
    val progress = if (total > 0) done.toFloat() / total else 0f

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF2C2420))
            .padding(20.dp)
    ) {
        Column {
            Text(
                "今日概览",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                color = Color(0xFFC4B8AB)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "完成 $done / 总共 $total",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                if (progress >= 1f) "全部完成 🎉" else "已完成 ${(progress * 100).toInt()}%，加油",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFA99D94)
            )
            Spacer(Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFC4B8AB),
                trackColor = Color(0xFF5B4F47),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

// ── 活跃待办条目（暖调扁平设计 + 防抖 + 左滑删除）──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TodoItem(
    todo: Todo,
    onToggle: () -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (todo.priority) {
        1 -> PriorityHigh
        3 -> PriorityLow
        else -> PriorityMedium
    }
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    // 本地状态：防止快速重复点击
    var isToggling by remember(todo.id) { mutableStateOf(false) }

    LaunchedEffect(todo.isCompleted) {
        // 当 Flow 推送新状态时，解除禁用
        isToggling = false
    }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                android.util.Log.d("TodoItem", "Swipe delete triggered for id=${todo.id}")
                onDelete()
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "删除",
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("删除", style = MaterialTheme.typography.labelMedium,
                        color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        },
        enableDismissFromStartToEnd = false
    ) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .drawBehind {
                drawLine(
                    color = outlineColor,
                    start = Offset(size.width * 0.06f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 0.5.dp.toPx()
                )
            }
            .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 优先级色点
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(priorityColor)
            )
            Spacer(Modifier.width(6.dp))

            // 勾选框 — 点击切换完成状态（带防抖）
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !isToggling) {
                        android.util.Log.d("TodoItem", "Circle clicked: id=${todo.id}, isCompleted=${todo.isCompleted}, isToggling=$isToggling")
                        isToggling = true
                        onToggle()
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (todo.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                    contentDescription = if (todo.isCompleted) "取消完成" else "标记完成",
                    tint = if (todo.isCompleted) priorityColor
                           else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(4.dp))

            // 内容
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            todo.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (todo.repeatType > 0) {
                            Spacer(Modifier.width(4.dp))
                            Text(
                                when (todo.repeatType) { 1 -> "↻" 2 -> "↻↻" 3 -> "↻↻↻" else -> "" },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        }
                    }
                    // 子任务进度
                    val subtasks = todo.parsedSubtasks()
                    if (subtasks.isNotEmpty()) {
                        val completed = subtasks.count { it.isCompleted }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "☑ $completed/${subtasks.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (completed == subtasks.size) PriorityLow
                                   else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                    if (todo.dueDate != null) {
                        Spacer(Modifier.height(2.dp))
                        val isOverdue = DateUtils.isOverdue(todo.dueDate)
                        Text(
                            when {
                                DateUtils.isToday(todo.dueDate) -> "今天 ${DateUtils.formatTime(todo.dueDate)}"
                                DateUtils.isTomorrow(todo.dueDate) -> "明天 ${DateUtils.formatTime(todo.dueDate)}"
                                else -> DateUtils.formatDate(todo.dueDate)
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isOverdue) FontWeight.Medium else FontWeight.Normal
                            ),
                            color = if (isOverdue) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }  // SwipeToDismissBox
}

// ── 已完成待办条目（暖调扁平设计 + 滑动撤销）──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompletedTodoItem(
    todo: Todo,
    onDelete: () -> Unit,
    onToggle: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onToggle()  // 滑动撤销完成状态
                true
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = "撤销完成",
                        modifier = Modifier.size(18.dp),
                        tint = Color.White
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("撤销", style = MaterialTheme.typography.labelMedium,
                        color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        },
        enableDismissFromStartToEnd = false
    ) {
        val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .drawBehind {
                    drawLine(
                        color = outlineColor,
                        start = Offset(size.width * 0.06f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggle, modifier = Modifier.size(26.dp)) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "取消完成",
                    modifier = Modifier.size(20.dp),
                    tint = PriorityLow.copy(alpha = 0.7f)
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                todo.title,
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = TextDecoration.LineThrough,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// ── 日期分组 ──
private fun groupTodosByDate(todos: List<Todo>): Map<String, List<Todo>> {
    val grouped = LinkedHashMap<String, MutableList<Todo>>()
    grouped["已过期"] = mutableListOf()
    grouped["今天"] = mutableListOf()
    grouped["明天"] = mutableListOf()
    grouped["更晚"] = mutableListOf()

    for (todo in todos) {
        when {
            todo.dueDate == null -> grouped["更晚"]?.add(todo)
            DateUtils.isOverdue(todo.dueDate) -> grouped["已过期"]?.add(todo)
            DateUtils.isToday(todo.dueDate) -> grouped["今天"]?.add(todo)
            DateUtils.isTomorrow(todo.dueDate) -> grouped["明天"]?.add(todo)
            else -> grouped["更晚"]?.add(todo)
        }
    }
    return grouped.filter { it.value.isNotEmpty() }
}

// ── 空状态 ──
@Composable
private fun EmptyTodoState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.TaskAlt,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
            )
            Spacer(Modifier.height(20.dp))
            Text(
                "今天没有待办事项",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "好好享受这一天",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}
