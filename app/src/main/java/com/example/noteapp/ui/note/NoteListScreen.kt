package com.example.noteapp.ui.note

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TextSnippet
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.NoteAlt
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.noteapp.NoteApp
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.entity.Note
import com.example.noteapp.util.DateUtils
import com.example.noteapp.util.formatFileSize

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NoteListScreen(
    viewModel: NoteViewModel,
    notebookName: String? = null,
    documents: List<Document> = emptyList(),
    onImportDocument: () -> Unit = {},
    onDocumentClick: (Long) -> Unit = {},
    onDeleteDocument: (Document) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToEdit: (noteId: Long) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf<Note?>(null) }
    var menuExpandedFor by remember { mutableStateOf<Long?>(null) }
    val tagRepository = (LocalContext.current.applicationContext as NoteApp).tagRepository

    showDeleteDialog?.let { note ->
        AlertDialog(
            onDismissRequest = { showDeleteDialog = null },
            title = { Text("删除笔记") },
            text = { Text("确定要删除「${note.title.ifBlank { "无标题" }}」吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteNote(note)
                    showDeleteDialog = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = null }) { Text("取消") }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.startNewNote()
                    onNavigateToEdit(0)
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(26.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "新建笔记", modifier = Modifier.size(26.dp))
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            AnimatedVisibility(
                visible = listState.isSearchActive,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SearchBar(
                    query = listState.searchQuery,
                    onQueryChange = { viewModel.searchNotes(it) },
                    onClose = { viewModel.toggleSearch() }
                )
            }

            // ── 标签筛选栏 ──
            TagFilterBar(
                viewModel = viewModel,
                tagRepository = tagRepository,
                selectedTag = listState.selectedTag
            )

            if (listState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("加载中...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else if (listState.notes.isEmpty() && documents.isEmpty()) {
                EmptyState(
                    isSearching = listState.isSearchActive,
                    searchQuery = listState.searchQuery
                )
            } else {
                NoteList(
                    notes = listState.notes,
                    isSearchActive = listState.isSearchActive,
                    notebookName = notebookName,
                    documents = documents,
                    onImportDocument = onImportDocument,
                    onDocumentClick = onDocumentClick,
                    onDeleteDocument = onDeleteDocument,
                    onNavigateBack = onNavigateBack,
                    onNoteClick = { onNavigateToEdit(it.id) },
                    onTogglePin = { viewModel.togglePin(it) },
                    onDeleteRequest = { showDeleteDialog = it },
                    menuExpandedFor = menuExpandedFor,
                    onMenuToggle = { menuExpandedFor = it },
                    onToggleSearch = { viewModel.toggleSearch() }
                )
            }
        }
    }
}

// ── 标签筛选栏 ──
@Composable
private fun TagFilterBar(
    viewModel: NoteViewModel,
    tagRepository: com.example.noteapp.data.repository.TagRepository,
    selectedTag: String?
) {
    val tags by tagRepository.getAllTags().collectAsState(initial = emptyList())
    if (tags.isEmpty()) return

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(tags, key = { it.id }) { tag ->
            FilterChip(
                selected = selectedTag == tag.name,
                onClick = {
                    if (selectedTag == tag.name) {
                        viewModel.clearTagFilter()
                    } else {
                        viewModel.filterByTag(tag.name)
                    }
                },
                label = { Text(tag.name) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}

// ── 搜索栏 ──
@Composable
private fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onClose: () -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("搜索笔记...", color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)) },
        leadingIcon = {
            Icon(Icons.Default.Search, contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Close, contentDescription = "清除")
                }
            }
        },
        singleLine = true,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

// ── 笔记列表 ──
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun NoteList(
    notes: List<Note>,
    isSearchActive: Boolean,
    notebookName: String? = null,
    documents: List<Document> = emptyList(),
    onImportDocument: () -> Unit = {},
    onDocumentClick: (Long) -> Unit = {},
    onDeleteDocument: (Document) -> Unit = {},
    onNavigateBack: (() -> Unit)? = null,
    onNoteClick: (Note) -> Unit,
    onTogglePin: (Note) -> Unit,
    onDeleteRequest: (Note) -> Unit,
    menuExpandedFor: Long?,
    onMenuToggle: (Long?) -> Unit,
    onToggleSearch: () -> Unit
) {
    val pinnedNotes = notes.filter { it.isPinned }
    val unpinnedNotes = notes.filter { !it.isPinned }
    val groupedByDate = unpinnedNotes.groupBy { DateUtils.formatDate(it.updatedAt) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // ── 顶部标题栏 ──
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (onNavigateBack != null) 4.dp else 20.dp, end = 8.dp, top = 20.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onNavigateBack != null) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Text(
                    text = notebookName ?: "笔记",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleSearch) {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = "搜索",
                        tint = if (isSearchActive)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // ── 文档列表区（仅在笔记本内显示）──
        if (onNavigateBack != null) {
            item {
                DocumentListSection(
                    documents = documents,
                    onImportClick = onImportDocument,
                    onDocumentClick = onDocumentClick,
                    onDeleteDocument = onDeleteDocument
                )
            }
        }

        // ── 置顶区 ──
        if (pinnedNotes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "置顶",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${pinnedNotes.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }
            }
            items(pinnedNotes, key = { "pinned_${it.id}" }) { note ->
                NoteCard(
                    note = note,
                    isPinned = true,
                    showDate = true,
                    onClick = { onNoteClick(note) },
                    onLongClick = { onMenuToggle(note.id) },
                    onDelete = { onDeleteRequest(note) },
                    onTogglePin = { onTogglePin(note) },
                    menuExpanded = menuExpandedFor == note.id,
                    onDismissMenu = { onMenuToggle(null) }
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        // ── 按日期分组 ──
        for ((dateLabel, dateNotes) in groupedByDate) {
            item {
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                )
            }
            items(dateNotes, key = { it.id }) { note ->
                NoteCard(
                    note = note,
                    isPinned = false,
                    showDate = false,
                    onClick = { onNoteClick(note) },
                    onLongClick = { onMenuToggle(note.id) },
                    onDelete = { onDeleteRequest(note) },
                    onTogglePin = { onTogglePin(note) },
                    menuExpanded = menuExpandedFor == note.id,
                    onDismissMenu = { onMenuToggle(null) }
                )
            }
        }

        item { Spacer(Modifier.height(80.dp)) }
    }
}

// ── 笔记卡片（暖调编辑风格）──
@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun NoteCard(
    note: Note,
    isPinned: Boolean,
    showDate: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
    onTogglePin: () -> Unit,
    menuExpanded: Boolean,
    onDismissMenu: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                false
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f))
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Icon(Icons.Default.Delete, "删除", tint = MaterialTheme.colorScheme.onError)
            }
        },
        enableDismissFromStartToEnd = false
    ) {
        // 置顶卡片有左侧色条 + 浅底色
        val primaryColor = MaterialTheme.colorScheme.primary
        val pinnedMod = if (isPinned) {
            Modifier
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                .padding(start = 3.dp)
                .drawBehind {
                    drawRect(
                        color = primaryColor,
                        topLeft = Offset(0f, size.height * 0.15f),
                        size = Size(3.dp.toPx(), size.height * 0.7f),
                    )
                }
        } else {
            Modifier.background(MaterialTheme.colorScheme.surface)
        }

        val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 0.dp)
                .combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .then(pinnedMod)
                .padding(start = if (isPinned) 13.dp else 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp)
                .drawBehind {
                    drawLine(
                        color = outlineColor,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 0.5.dp.toPx()
                    )
                }
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // 标题行
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isPinned) {
                            Icon(
                                Icons.Outlined.PushPin,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = note.title.ifBlank { "无标题" },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (showDate) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = DateUtils.formatRelative(note.updatedAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }

                // 内容预览
                if (note.content.isNotBlank()) {
                    Spacer(Modifier.height(5.dp))
                    Text(
                        text = stripMarkdown(note.content),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = MaterialTheme.typography.bodySmall.lineHeight
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 底部：标签 + 时间
                val tags = note.parsedTags()
                if (tags.isNotEmpty() || !showDate) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tags.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                tags.take(3).forEach { tag ->
                                    Text(
                                        tag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (tags.size > 3) {
                                    Text(
                                        "+${tags.size - 3}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        if (!showDate) {
                            Text(
                                text = DateUtils.formatRelative(note.updatedAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            DropdownMenu(expanded = menuExpanded, onDismissRequest = onDismissMenu) {
                DropdownMenuItem(
                    text = { Text(if (note.isPinned) "取消置顶" else "置顶") },
                    onClick = { onTogglePin(); onDismissMenu() },
                    leadingIcon = { Icon(Icons.Default.PushPin, contentDescription = null) }
                )
                DropdownMenuItem(
                    text = { Text("删除") },
                    onClick = { onDelete(); onDismissMenu() },
                    leadingIcon = {
                        Icon(Icons.Default.Delete, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error)
                    }
                )
            }
        }
    }
}

// ── 空状态 ──
@Composable
private fun EmptyState(isSearching: Boolean, searchQuery: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Outlined.NoteAlt,
                contentDescription = null,
                modifier = Modifier.size(72.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f)
            )
            Spacer(Modifier.height(20.dp))
            if (isSearching && searchQuery.isNotBlank()) {
                Text(
                    "没有找到相关笔记",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "试试其他关键词？",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            } else {
                Text(
                    "还没有笔记",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "点击右下角 + 开始记录第一条笔记",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

// ── 文档列表区 ──
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentListSection(
    documents: List<Document>,
    onImportClick: () -> Unit,
    onDocumentClick: (Long) -> Unit,
    onDeleteDocument: (Document) -> Unit
) {
    var showDeleteDocDialog by remember { mutableStateOf<Document?>(null) }

    showDeleteDocDialog?.let { doc ->
        AlertDialog(
            onDismissRequest = { showDeleteDocDialog = null },
            title = { Text("删除文档") },
            text = { Text("确定要删除「${doc.title}」吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteDocument(doc)
                    showDeleteDocDialog = null
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDocDialog = null }) { Text("取消") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "文档 (${documents.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
            )
            TextButton(onClick = onImportClick) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("导入文件", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(Modifier.height(4.dp))

        documents.forEach { doc ->
            DocumentCard(
                doc = doc,
                onClick = { onDocumentClick(doc.id) },
                onLongClick = { showDeleteDocDialog = doc }
            )
            Spacer(Modifier.height(6.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentCard(
    doc: Document,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (doc.type) {
                    com.example.noteapp.data.entity.DocType.MD -> Icons.Outlined.Description
                    com.example.noteapp.data.entity.DocType.TXT -> Icons.Default.TextSnippet
                    com.example.noteapp.data.entity.DocType.EPUB -> Icons.Outlined.AutoStories
                    com.example.noteapp.data.entity.DocType.PDF -> Icons.Outlined.PictureAsPdf
                },
                contentDescription = doc.type.name,
                modifier = Modifier.size(24.dp),
                tint = when (doc.type) {
                    com.example.noteapp.data.entity.DocType.MD -> MaterialTheme.colorScheme.primary
                    com.example.noteapp.data.entity.DocType.TXT -> MaterialTheme.colorScheme.onSurfaceVariant
                    com.example.noteapp.data.entity.DocType.EPUB -> MaterialTheme.colorScheme.error
                    com.example.noteapp.data.entity.DocType.PDF -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                }
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = formatFileSize(doc.fileSize),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(5.dp))
                val progress = if (doc.totalPages > 0) doc.currentPage.toFloat() / doc.totalPages else 0f
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(2.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}
