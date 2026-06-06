package com.example.noteapp.data.repository

import com.example.noteapp.data.db.NoteDao
import com.example.noteapp.data.db.NotebookDao
import com.example.noteapp.data.entity.Notebook
import kotlinx.coroutines.flow.Flow

class NotebookRepository(
    private val dao: NotebookDao,
    private val noteDao: NoteDao
) {

    fun getAll(): Flow<List<Notebook>> = dao.getAll()

    suspend fun getById(id: Long): Notebook? = dao.getById(id)

    suspend fun insert(notebook: Notebook): Long = dao.insert(notebook)

    suspend fun update(notebook: Notebook) = dao.update(notebook)

    suspend fun delete(notebook: Notebook) {
        // 先删除笔记本内所有笔记
        noteDao.deleteNotesByNotebook(notebook.id)
        // 再删除笔记本
        dao.delete(notebook)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun getNoteCount(notebookId: Long): Int = dao.getNoteCount(notebookId)
}
