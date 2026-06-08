package com.example.noteapp.ui.reader

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.DocType
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.repository.DocumentRepository
import com.example.noteapp.util.formatFileSize
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentReaderScreen(
    documentId: Long,
    documentRepo: DocumentRepository,
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val doc by produceState<Document?>(null, documentId) {
        value = documentRepo.getById(documentId)
    }

    DisposableEffect(doc) {
        onDispose {
            // 退出时保存文档元数据（页码已在各 Reader 内保存）
        }
    }

    doc?.let { document ->
        ReaderScaffold(
            title = document.title,
            subtitle = formatFileSize(document.fileSize),
            onBack = {
                scope.launch {
                    documentRepo.update(document.copy(updatedAt = System.currentTimeMillis()))
                    onNavigateBack()
                }
            }
        ) { contentModifier ->
            when (document.type) {
                DocType.MD -> MdReaderView(document, contentModifier)
                DocType.TXT -> TxtReaderView(document, contentModifier)
                DocType.PDF -> PdfReaderView(document, documentRepo, contentModifier)
                DocType.EPUB -> EpubReaderView(document, documentRepo, contentModifier)
            }
        }
    } ?: Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderScaffold(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        content(Modifier.padding(innerPadding))
    }
}
