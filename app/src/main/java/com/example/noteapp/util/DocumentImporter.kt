package com.example.noteapp.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.noteapp.data.entity.DocType
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.repository.DocumentRepository
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader

class UnsupportedFormatException(extension: String) :
    Exception("不支持的文件格式: $extension，请选择 TXT / MD / EPUB / PDF 文件")

class FileTooLargeException(size: Long) :
    Exception("文件过大: ${formatFileSize(size)}，最大支持 50MB")

object DocumentImporter {

    private const val MAX_FILE_SIZE = 50L * 1024 * 1024 // 50MB

    suspend fun importFile(
        context: Context,
        uri: Uri,
        notebookId: Long,
        documentRepo: DocumentRepository
    ): Document {
        // 1. 获取文件名和大小
        val fileName = getFileName(context, uri)
        val fileSize = getFileSize(context, uri)
        val extension = fileName.substringAfterLast('.').uppercase()

        // 2. 检查文件大小
        if (fileSize > MAX_FILE_SIZE) throw FileTooLargeException(fileSize)

        // 3. 识别文档类型
        val docType = when (extension) {
            "TXT" -> DocType.TXT
            "MD", "MARKDOWN" -> DocType.MD
            "EPUB" -> DocType.EPUB
            "PDF" -> DocType.PDF
            else -> throw UnsupportedFormatException(extension)
        }

        // 4. 复制文件到 App 私有目录
        val destPath = copyToAppStorage(context, uri, notebookId, fileName)

        // 5. 读取文本内容（仅 TXT/MD）
        val content = if (docType == DocType.TXT || docType == DocType.MD) {
            readTextContent(context, uri)
        } else ""

        // 6. 创建 Document 并写入数据库
        val doc = Document(
            title = fileName.substringBeforeLast('.'),
            type = docType,
            filePath = destPath,
            content = content,
            fileSize = fileSize,
            notebookId = notebookId
        )
        val id = documentRepo.insert(doc)
        return documentRepo.getById(id)!!
    }

    private fun getFileName(context: Context, uri: Uri): String {
        var name = "未命名文件"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                name = cursor.getString(nameIndex)
            }
        }
        return name
    }

    private fun getFileSize(context: Context, uri: Uri): Long {
        var size = 0L
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex >= 0 && cursor.moveToFirst()) {
                size = cursor.getLong(sizeIndex)
            }
        }
        return size
    }

    private fun copyToAppStorage(
        context: Context,
        uri: Uri,
        notebookId: Long,
        fileName: String
    ): String {
        val dir = File(context.getExternalFilesDir(null), "documents")
        if (!dir.exists()) dir.mkdirs()
        val destFile = File(dir, "${notebookId}_$fileName")

        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        } ?: throw IllegalStateException("无法读取文件")

        return destFile.absolutePath
    }

    private fun readTextContent(context: Context, uri: Uri): String {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
        } ?: ""
    }
}

fun formatFileSize(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "${"%.1f".format(bytes.toDouble() / (1024 * 1024))} MB"
}
