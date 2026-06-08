package com.example.noteapp.ui.reader

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.repository.DocumentRepository
import com.example.noteapp.util.EpubParser
import kotlinx.coroutines.launch

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun EpubReaderView(
    doc: Document,
    documentRepo: DocumentRepository,
    modifier: Modifier = Modifier
) {
    var currentChapter by remember { mutableIntStateOf(doc.currentPage.coerceAtLeast(0)) }
    val scope = rememberCoroutineScope()

    val epubData = remember(doc.filePath) { EpubParser.parse(doc.filePath) }

    if (epubData == null || epubData.chapters.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("无法解析 EPUB 文件，文件可能已损坏", color = MaterialTheme.colorScheme.error)
        }
        return
    }

    // 确保当前章节在有效范围
    if (currentChapter >= epubData.chapters.size) currentChapter = 0

    DisposableEffect(Unit) {
        onDispose {
            kotlinx.coroutines.runBlocking {
                documentRepo.updatePage(doc.id, currentChapter)
            }
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // 章节标题
        Text(
            text = epubData.chapters[currentChapter].title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // WebView 渲染章节内容
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = false
                    settings.defaultTextEncodingName = "UTF-8"
                    webViewClient = WebViewClient()
                }
            },
            update = { webView ->
                val chapter = epubData.chapters[currentChapter]
                val styledHtml = buildString {
                    append("<html><head><meta charset='UTF-8'>")
                    append("<meta name='viewport' content='width=device-width,initial-scale=1.0'>")
                    append("<style>")
                    append("body { font-size: 16px; line-height: 1.8; padding: 16px; color: #333; }")
                    append("h1,h2,h3 { color: #222; }")
                    append("img { max-width: 100%; height: auto; }")
                    append("</style></head><body>")
                    append(chapter.html)
                    append("</body></html>")
                }
                webView.loadDataWithBaseURL(null, styledHtml, "text/html", "UTF-8", null)
            },
            modifier = Modifier.weight(1f)
        )

        HorizontalDivider()

        // 章节切换控制栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { if (currentChapter > 0) currentChapter-- },
                enabled = currentChapter > 0
            ) { Text("◀ 上一章") }

            Spacer(Modifier.weight(1f))

            Text(
                text = "${currentChapter + 1} / ${epubData.chapters.size}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.weight(1f))

            TextButton(
                onClick = { if (currentChapter < epubData.chapters.size - 1) currentChapter++ },
                enabled = currentChapter < epubData.chapters.size - 1
            ) { Text("下一章 ▶") }
        }
    }
}
