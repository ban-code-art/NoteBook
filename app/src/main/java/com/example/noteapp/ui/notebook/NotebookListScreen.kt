package com.example.noteapp.ui.notebook

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Note
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Create
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Note
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.Notebook
import com.example.noteapp.data.entity.NotebookType

// ── 封面颜色预设（10种暖调）──
val notebookColors = listOf(
    Color(0xFF5B4F47), // 暖褐
    Color(0xFFC85A4A), // 陶土
    Color(0xFF6D9B7D), // 苔绿
    Color(0xFF3D4F6B), // 靛青
    Color(0xFFD4953A), // 琥珀
    Color(0xFF8B5042), // 赭石
    Color(0xFF4D6B5A), // 墨绿
    Color(0xFF6B5E53), // 暖灰
    Color(0xFF8B6D5A), // 驼色
    Color(0xFF4A5568)  // 蓝灰
)

// ── 笔记本图标预设 ──
data class NotebookIcon(val selected: ImageVector, val unselected: ImageVector, val label: String)

val notebookIcons = listOf(
    NotebookIcon(Icons.Filled.Book, Icons.Outlined.Book, "书本"),
    NotebookIcon(Icons.Filled.Create, Icons.Outlined.Create, "笔记"),
    NotebookIcon(Icons.Filled.AutoStories, Icons.Outlined.AutoStories, "日记"),
    NotebookIcon(Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "手册"),
    NotebookIcon(Icons.Filled.Star, Icons.Outlined.Star, "收藏"),
    NotebookIcon(Icons.Filled.Note, Icons.Outlined.Note, "便签")
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotebookListScreen(
    viewModel: NotebookViewModel,
    onNavigateToNotebook: (notebookId: Long, notebookName: String) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val editState by viewModel.editState.collectAsState()
    var menuExpandedFor by remember { mutableStateOf<Long?>(null) }
    var showDeleteDialog by remember { mutableStateOf<Notebook?>(null) }

    // ── 删除确认弹窗 ──
    showDeleteDialog?.let { notebook ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除笔记本") },
            text = {
                Text("确定要删除「${notebook.name}」吗？\n笔记本内的所有笔记将被永久删除。")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteNotebook(notebook)
                    showDeleteDialog = null
                }) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) {
                    Text("取消")
                }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showNewSheet() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建笔记本", modifier = Modifier.size(26.dp))
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // ── 标题 ──
            Text(
                text = "笔记本",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
            )

            if (listState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("加载中...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (listState.notebooks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            "还没有笔记本",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "点击右下角 + 创建第一个笔记本",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(listState.notebooks, key = { it.id }) { notebook ->
                        NotebookCard(
                            notebook = notebook,
                            noteCount = listState.noteCounts[notebook.id] ?: 0,
                            onLongClick = { menuExpandedFor = notebook.id },
                            menuExpanded = menuExpandedFor == notebook.id,
                            onDismissMenu = { menuExpandedFor = null },
                            onEdit = {
                                menuExpandedFor = null
                                viewModel.showEditSheet(notebook)
                            },
                            onDelete = {
                                menuExpandedFor = null
                                showDeleteDialog = notebook
                            },
                            onClick = {
                                onNavigateToNotebook(notebook.id, notebook.name)
                            }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    // ── 编辑弹窗 ──
    if (editState.isSheetVisible) {
        NotebookEditSheet(
            viewModel = viewModel
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NotebookCard(
    notebook: Notebook,
    noteCount: Int,
    onLongClick: () -> Unit,
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    val color = notebookColors[notebook.colorIndex.coerceIn(0, notebookColors.size - 1)]
    val icon = notebookIcons[notebook.iconIndex.coerceIn(0, notebookIcons.size - 1)]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // ── 封面区域 ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon.selected,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = Color.White.copy(alpha = 0.9f)
                )
            }

            // ── 信息区域 ──
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = notebook.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "$noteCount 篇笔记",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                )
            }
        }

        // ── 长按菜单 ──
        DropdownMenu(expanded = menuExpanded, onDismissRequest = onDismissMenu) {
            DropdownMenuItem(
                text = { Text("编辑") },
                onClick = onEdit,
                leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
            )
            DropdownMenuItem(
                text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                onClick = onDelete,
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null,
                        tint = MaterialTheme.colorScheme.error)
                }
            )
        }
    }
}
