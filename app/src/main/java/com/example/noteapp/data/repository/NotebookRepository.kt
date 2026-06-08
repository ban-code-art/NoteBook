package com.example.noteapp.data.repository

import com.example.noteapp.data.db.DocumentDao
import com.example.noteapp.data.db.NoteDao
import com.example.noteapp.data.db.NotebookDao
import com.example.noteapp.data.entity.Notebook
import kotlinx.coroutines.flow.Flow
import java.io.File

class NotebookRepository(
    private val dao: NotebookDao,
    private val noteDao: NoteDao,
    private val documentDao: DocumentDao
) {

    fun getAll(): Flow<List<Notebook>> = dao.getAll()

    suspend fun getById(id: Long): Notebook? = dao.getById(id)

    suspend fun insert(notebook: Notebook): Long = dao.insert(notebook)

    suspend fun update(notebook: Notebook) = dao.update(notebook)

    suspend fun delete(notebook: Notebook) {
        // 删除关联的文档物理文件
        val docs = documentDao.getByNotebookSync(notebook.id)
        docs.forEach { doc ->
            if (doc.filePath.isNotEmpty()) File(doc.filePath).delete()
        }
        // 删除文档记录
        documentDao.deleteByNotebook(notebook.id)
        // 删除笔记
        noteDao.deleteNotesByNotebook(notebook.id)
        // 删除笔记本
        dao.delete(notebook)
    }

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun getNoteCount(notebookId: Long): Int = dao.getNoteCount(notebookId)
}
