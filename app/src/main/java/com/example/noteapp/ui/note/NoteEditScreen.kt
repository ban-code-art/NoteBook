package com.example.noteapp.ui.note

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.noteapp.NoteApp
import com.example.noteapp.data.entity.Note
import com.example.noteapp.util.ImageManager
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun NoteEditScreen(
    noteId: Long,
    viewModel: NoteViewModel,
    onNavigateBack: () -> Unit
) {
    val editState by viewModel.editState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showTagSheet by remember { mutableStateOf(false) }
    var titleValue by remember { mutableStateOf(TextFieldValue("")) }
    var contentValue by remember { mutableStateOf(TextFieldValue("")) }
    val titleFocus = remember { FocusRequester() }
    var initialized by remember { mutableStateOf(false) }
    var isPreviewMode by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val tagRepository = (context.applicationContext as NoteApp).tagRepository
    var viewerImage by remember { mutableStateOf<String?>(null) }

    // 图片选择器
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val filename = ImageManager.saveImage(context, it)
            val marker = "\n[image:$filename]\n"
            val text = contentValue.text
            val pos = contentValue.selection.start
            val newText = text.substring(0, pos) + marker + text.substring(pos)
            contentValue = contentValue.copy(text = newText, selection = TextRange(pos + marker.length))
            viewModel.updateContent(newText)
        }
    }

    LaunchedEffect(noteId) {
        if (!initialized) {
            if (noteId == 0L) viewModel.startNewNote()
            else viewModel.loadNoteForEdit(noteId)
            initialized = true
        }
    }

    LaunchedEffect(editState.noteId, editState.isNew) {
        if (!editState.isNew) {
            titleValue = TextFieldValue(editState.title)
            contentValue = TextFieldValue(editState.content)
        } else if (initialized && editState.isNew) {
            titleValue = TextFieldValue("")
            contentValue = TextFieldValue("")
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.forceSave() }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除笔记") },
            text = { Text("确定要删除这条笔记吗？此操作不可撤销。") },
            confirmButton = {
                TextButton(onClick = {
                    if (!editState.isNew) {
                        viewModel.deleteNote(
                            Note(id = editState.noteId, title = editState.title, content = editState.content)
                        )
                    }
                    showDeleteDialog = false
                    onNavigateBack()
                }) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("取消") }
            }
        )
    }

    Scaffold(
        topBar = {
            // ── 自定义顶栏（暖调编辑风格）──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.forceSave(); onNavigateBack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.weight(1f))
                // 保存状态
                if (editState.isSaved) {
                    Text(
                        "✓ 已保存",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(12.dp))
                }
                // 预览/编辑切换
                IconButton(onClick = { isPreviewMode = !isPreviewMode }) {
                    Icon(
                        if (isPreviewMode) Icons.Default.Edit else Icons.Default.Visibility,
                        contentDescription = if (isPreviewMode) "编辑" else "预览",
                        tint = if (isPreviewMode) MaterialTheme.colorScheme.primary
                               else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
                // 更多菜单
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "更多",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("删除笔记") },
                            onClick = { showMenu = false; showDeleteDialog = true },
                            leadingIcon = {
                                Icon(Icons.Default.Delete, contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error)
                            }
                        )
                    }
                }
            }
        },
        bottomBar = {
            Column {
                // ── 标签区 ──
                if (editState.tags.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        editState.tags.forEach { tag ->
                            AssistChip(
                                onClick = { },
                                label = { Text(tag, style = MaterialTheme.typography.labelSmall) },
                                shape = RoundedCornerShape(8.dp)
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showTagSheet = true }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Label, contentDescription = "管理标签",
                                modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), thickness = 0.5.dp)
                Row(
                    modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FormatButton(Icons.Default.FormatBold, "加粗") {
                        insertMarker(contentValue, "**") { contentValue = it; viewModel.updateContent(it.text) }
                    }
                    FormatButton(Icons.Default.FormatItalic, "斜体") {
                        insertMarker(contentValue, "*") { contentValue = it; viewModel.updateContent(it.text) }
                    }
                    FormatButton(Icons.Default.FormatUnderlined, "下划线") {
                        insertMarker(contentValue, "~") { contentValue = it; viewModel.updateContent(it.text) }
                    }
                    FormatButton(Icons.Default.FormatListBulleted, "列表") {
                        insertMarker(contentValue, "- ") { contentValue = it; viewModel.updateContent(it.text) }
                    }
                    FormatButton(Icons.Default.AddPhotoAlternate, "图片") {
                        imagePickerLauncher.launch("image/*")
                    }
                    Spacer(Modifier.weight(1f))
                    FormatButton(Icons.Default.Label, "标签") { showTagSheet = true }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            TextField(
                value = titleValue,
                onValueChange = { value ->
                    titleValue = value
                    viewModel.updateTitle(value.text)
                },
                modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                placeholder = {
                    Text("无标题", style = MaterialTheme.typography.headlineSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f), fontWeight = FontWeight.Bold))
                },
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = MaterialTheme.colorScheme.primary
                ), singleLine = false, maxLines = 3
            )

            // ── 图片缩略图行 ──
            val imageFiles = ImageManager.extractImageFilenames(contentValue.text)
            if (imageFiles.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(imageFiles) { filename ->
                        val file = ImageManager.getImageFile(context, filename)
                        Box {
                            AsyncImage(
                                model = if (file.exists()) file else null,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .combinedClickable(
                                        onClick = { viewerImage = filename },
                                        onLongClick = {
                                            val text = contentValue.text.replace("\n[image:$filename]\n", "")
                                                .replace("[image:$filename]", "")
                                            contentValue = contentValue.copy(text = text)
                                            viewModel.updateContent(text)
                                        }
                                    ),
                                contentScale = ContentScale.Crop
                            )
                            // 删除按钮
                            IconButton(
                                onClick = {
                                    ImageManager.deleteImage(context, filename)
                                    val text = contentValue.text.replace("\n[image:$filename]\n", "")
                                        .replace("[image:$filename]", "")
                                    contentValue = contentValue.copy(text = text)
                                    viewModel.updateContent(text)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(20.dp)
                                    .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            ) {
                                Icon(Icons.Default.Delete, "删除图片",
                                    modifier = Modifier.size(14.dp), tint = Color.White)
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            if (isPreviewMode) {
                // ── 预览模式 ──
                MarkdownRenderer(
                    markdown = contentValue.text,
                    modifier = Modifier.weight(1f)
                )
            } else {
                // ── 编辑模式 ──
                TextField(
                    value = contentValue,
                    onValueChange = { value ->
                        contentValue = value
                        viewModel.updateContent(value.text)
                    },
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    placeholder = {
                        Text("开始输入...", style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)))
                    },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    // ── 标签弹窗 ──
    if (showTagSheet) {
        TagSelectorSheet(
            selectedTags = editState.tags,
            tagRepository = tagRepository,
            onDismiss = { showTagSheet = false },
            onConfirm = { tags -> viewModel.updateNoteTags(tags); showTagSheet = false }
        )
    }

    // ── 图片查看器 ──
    viewerImage?.let { filename ->
        ImageViewerDialog(filename = filename, onDismiss = { viewerImage = null })
    }
}

@Composable
private fun FormatButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .padding(3.dp)
            .size(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Icon(icon, label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp))
    }
}

private fun insertMarker(
    currentValue: TextFieldValue,
    marker: String,
    onUpdate: (TextFieldValue) -> Unit
) {
    val text = currentValue.text
    val selection = currentValue.selection
    val newValue = if (selection.collapsed) {
        val newText = text.substring(0, selection.start) + marker + marker + text.substring(selection.start)
        currentValue.copy(text = newText, selection = TextRange(selection.start + marker.length))
    } else {
        val selectedText = text.substring(selection.start, selection.end)
        val newText = text.substring(0, selection.start) + marker + selectedText + marker + text.substring(selection.end)
        currentValue.copy(text = newText, selection = TextRange(selection.start, selection.end + marker.length * 2))
    }
    onUpdate(newValue)
}
