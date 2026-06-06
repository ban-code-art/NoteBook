package com.example.noteapp.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object ImageManager {

    private const val IMAGE_DIR = "images"

    fun saveImage(context: Context, uri: Uri): String {
        val filename = "${UUID.randomUUID()}.jpg"
        val dir = File(context.filesDir, IMAGE_DIR)
        dir.mkdirs()
        val file = File(dir, filename)
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        return filename
    }

    fun getImageFile(context: Context, filename: String): File =
        File(context.filesDir, "$IMAGE_DIR/$filename")

    fun deleteImage(context: Context, filename: String) {
        getImageFile(context, filename).delete()
    }

    /** 解析正文中的图片标记：[image:filename.jpg] */
    private val imagePattern = Regex("""\[image:(.+?)]""")

    fun extractImageFilenames(content: String): List<String> =
        imagePattern.findAll(content).map { it.groupValues[1] }.toList()
}
