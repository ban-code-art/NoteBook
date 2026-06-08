package com.example.noteapp.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.noteapp.data.entity.Document

@Composable
fun TxtReaderView(doc: Document, modifier: Modifier = Modifier) {
    Text(
        text = doc.content.ifBlank { "（空文件）" },
        style = MaterialTheme.typography.bodyLarge.copy(
            lineHeight = 28.sp
        ),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    )
}
