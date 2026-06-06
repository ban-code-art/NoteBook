package com.example.noteapp.util

import android.content.Context
import android.net.Uri
import com.example.noteapp.data.entity.Note
import com.example.noteapp.data.entity.Tag
import com.example.noteapp.data.entity.Todo
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.first

object ExportManager {

    private val gson = Gson()

    data class ExportData(
        val version: Int = 1,
        val exportedAt: Long = System.currentTimeMillis(),
        val notes: List<ExportNote> = emptyList(),
        val todos: List<ExportTodo> = emptyList(),
        val tags: List<ExportTag> = emptyList()
    )

    data class ExportNote(
        val title: String, val content: String, val tags: List<String>,
        val isPinned: Boolean, val createdAt: Long, val updatedAt: Long
    )

    data class ExportTodo(
        val title: String, val isCompleted: Boolean, val priority: Int,
        val dueDate: Long?, val subtasks: String, val repeatType: Int, val createdAt: Long
    )

    data class ExportTag(val name: String)

    suspend fun exportAsJson(
        context: Context,
        uri: Uri,
        notes: List<Note>,
        todos: List<Todo>,
        tags: List<Tag>
    ) {
        val data = ExportData(
            notes = notes.filter { !it.isDeleted }.map {
                ExportNote(it.title, it.content, it.parsedTags(), it.isPinned, it.createdAt, it.updatedAt)
            },
            todos = todos.filter { !it.isDeleted }.map {
                ExportTodo(it.title, it.isCompleted, it.priority, it.dueDate, it.subtasks, it.repeatType, it.createdAt)
            },
            tags = tags.map { ExportTag(it.name) }
        )
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(gson.toJson(data).toByteArray())
        }
    }

    suspend fun exportAsTxt(
        context: Context,
        uri: Uri,
        notes: List<Note>
    ) {
        val sb = StringBuilder()
        notes.filter { !it.isDeleted }.forEach { note ->
            sb.appendLine("标题：${note.title.ifBlank { "无标题" }}")
            sb.appendLine("时间：${DateUtils.formatDate(note.updatedAt)}")
            sb.appendLine("---")
            sb.appendLine(note.content)
            sb.appendLine()
            sb.appendLine("==========")
            sb.appendLine()
        }
        context.contentResolver.openOutputStream(uri)?.use { stream ->
            stream.write(sb.toString().toByteArray())
        }
    }
}
