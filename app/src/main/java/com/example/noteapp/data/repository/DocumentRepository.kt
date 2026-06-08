package com.example.noteapp.data.repository

import com.example.noteapp.data.db.DocumentDao
import com.example.noteapp.data.entity.Document
import kotlinx.coroutines.flow.Flow

class DocumentRepository(private val dao: DocumentDao) {

    fun getByNotebook(notebookId: Long): Flow<List<Document>> = dao.getByNotebook(notebookId)

    suspend fun getById(id: Long): Document? = dao.getById(id)

    suspend fun insert(doc: Document): Long = dao.insert(doc)

    suspend fun update(doc: Document) = dao.update(doc)

    suspend fun delete(doc: Document) = dao.delete(doc)

    suspend fun deleteByNotebook(notebookId: Long) = dao.deleteByNotebook(notebookId)

    suspend fun updatePage(id: Long, page: Int) = dao.updatePage(id, page)
}
