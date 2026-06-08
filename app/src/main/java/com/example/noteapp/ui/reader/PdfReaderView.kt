package com.example.noteapp.ui.reader

import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.repository.DocumentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun PdfReaderView(
    doc: Document,
    documentRepo: DocumentRepository,
    modifier: Modifier = Modifier
) {
    var currentPage by remember { mutableIntStateOf(doc.currentPage.coerceAtLeast(0)) }
    var totalPages by remember { mutableIntStateOf(doc.totalPages) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var renderError by remember { mutableStateOf<String?>(null) }

    val file = remember(doc.filePath) { File(doc.filePath) }

    val renderer = remember(file) {
        if (!file.exists()) {
            renderError = "文件不存在，可能已被删除"
            return@remember null
        }
        try {
            val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            PdfRenderer(fd)
        } catch (e: Exception) {
            renderError = "无法打开此 PDF 文件"
            null
        }
    }

    LaunchedEffect(renderer) {
        renderer?.let {
            totalPages = it.pageCount
            if (currentPage >= it.pageCount) currentPage = 0
        }
    }

    // 渲染当前页
    LaunchedEffect(currentPage, renderer) {
        renderer?.let {
            if (currentPage in 0 until it.pageCount) {
                val page = withContext(Dispatchers.IO) {
                    val p = it.openPage(currentPage)
                    val bitmap = Bitmap.createBitmap(p.width * 2, p.height * 2, Bitmap.Config.ARGB_8888)
                    p.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    p.close()
                    bitmap
                }
                pageBitmap = page
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            kotlinx.coroutines.runBlocking {
                documentRepo.updatePage(doc.id, currentPage)
            }
            renderer?.close()
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        if (renderError != null) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(renderError!!, color = MaterialTheme.colorScheme.error)
            }
        } else {
            // PDF 页面渲染区
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.TopCenter
            ) {
                pageBitmap?.let { bitmap ->
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "第 ${currentPage + 1} 页",
                        modifier = Modifier.padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            HorizontalDivider()

            // 翻页控制栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = { if (currentPage > 0) currentPage-- },
                    enabled = currentPage > 0
                ) { Text("◀ 上一页") }

                Spacer(Modifier.weight(1f))

                Text(
                    text = "${currentPage + 1} / $totalPages",
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.weight(1f))

                TextButton(
                    onClick = { if (totalPages > 0 && currentPage < totalPages - 1) currentPage++ },
                    enabled = totalPages > 0 && currentPage < totalPages - 1
                ) { Text("下一页 ▶") }
            }
        }
    }
}
