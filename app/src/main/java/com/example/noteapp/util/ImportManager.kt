package com.example.noteapp.util

import android.content.Context
import android.net.Uri
import com.example.noteapp.data.entity.Note
import com.example.noteapp.data.entity.Tag
import com.example.noteapp.data.entity.Todo
import com.example.noteapp.data.repository.NoteRepository
import com.example.noteapp.data.repository.TagRepository
import com.example.noteapp.data.repository.TodoRepository
import com.google.gson.Gson
import kotlinx.coroutines.flow.first
import java.io.BufferedReader
import java.io.InputStreamReader

object ImportManager {

    private val gson = Gson()

    data class ImportPreview(val notesCount: Int = 0, val todosCount: Int = 0, val tagsCount: Int = 0)

    fun parsePreview(context: Context, uri: Uri): ImportPreview? {
        return try {
            val json = context.contentResolver.openInputStream(uri)?.use { stream ->
                BufferedReader(InputStreamReader(stream)).readText()
            } ?: return null
            val data = gson.fromJson(json, ExportManager.ExportData::class.java)
            ImportPreview(data.notes.size, data.todos.size, data.tags.size)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun importFromJson(
        context: Context,
        uri: Uri,
        noteRepo: NoteRepository,
        todoRepo: TodoRepository,
        tagRepo: TagRepository
    ): ImportPreview {
        val json = context.contentResolver.openInputStream(uri)?.use { stream ->
            BufferedReader(InputStreamReader(stream)).readText()
        } ?: return ImportPreview()
        val data = gson.fromJson(json, ExportManager.ExportData::class.java)

        // 导入标签（按名称去重）
        for (tag in data.tags) {
            val existing = tagRepo.getTagByName(tag.name)
            if (existing == null) tagRepo.insertTag(Tag(name = tag.name))
        }

        // 导入笔记（不按 ID 去重，直接插入）
        var notesCount = 0
        for (note in data.notes) {
            noteRepo.insertNote(
                Note(
                    title = note.title,
                    content = note.content,
                    isPinned = note.isPinned,
                    createdAt = note.createdAt,
                    updatedAt = note.updatedAt
                ).withTags(note.tags)
            )
            notesCount++
        }

        // 导入待办
        var todosCount = 0
        for (todo in data.todos) {
            todoRepo.insertTodo(
                Todo(
                    title = todo.title,
                    isCompleted = todo.isCompleted,
                    priority = todo.priority,
                    dueDate = todo.dueDate,
                    subtasks = todo.subtasks,
                    repeatType = todo.repeatType,
                    createdAt = todo.createdAt
                )
            )
            todosCount++
        }

        return ImportPreview(notesCount, todosCount, data.tags.size)
    }
}
