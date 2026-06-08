package com.example.noteapp

import android.app.Application
import com.example.noteapp.data.db.AppDatabase
import com.example.noteapp.data.repository.DocumentRepository
import com.example.noteapp.data.repository.NoteRepository
import com.example.noteapp.data.repository.NotebookRepository
import com.example.noteapp.data.repository.TagRepository
import com.example.noteapp.data.repository.TodoRepository
import com.example.noteapp.util.PreferencesManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NoteApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy {
        AppDatabase.getInstance(this)
    }

    val noteRepository: NoteRepository by lazy {
        NoteRepository(database.noteDao())
    }

    val todoRepository: TodoRepository by lazy {
        TodoRepository(database.todoDao())
    }

    val tagRepository: TagRepository by lazy {
        TagRepository(database.tagDao())
    }

    val notebookRepository: NotebookRepository by lazy {
        NotebookRepository(database.notebookDao(), database.noteDao(), database.documentDao())
    }

    val documentRepository: DocumentRepository by lazy {
        DocumentRepository(database.documentDao())
    }

    val preferencesManager: PreferencesManager by lazy {
        PreferencesManager(this)
    }

    override fun onCreate() {
        super.onCreate()
        purgeOldDeletedItems()
    }

    private fun purgeOldDeletedItems() {
        applicationScope.launch {
            val threshold = System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000
            database.noteDao().purgeOldDeleted(threshold)
            database.todoDao().purgeOldDeleted(threshold)
        }
    }
}
