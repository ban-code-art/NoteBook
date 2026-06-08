package com.example.noteapp.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.Document
import com.example.noteapp.ui.note.MarkdownRenderer

@Composable
fun MdReaderView(doc: Document, modifier: Modifier = Modifier) {
    MarkdownRenderer(
        markdown = doc.content.ifBlank { "# ${doc.title}\n\n暂无内容" },
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    )
}
