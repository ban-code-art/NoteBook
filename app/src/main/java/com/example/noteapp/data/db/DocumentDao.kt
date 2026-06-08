package com.example.noteapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.noteapp.data.entity.Document
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Query("SELECT * FROM documents WHERE notebook_id = :notebookId ORDER BY updated_at DESC")
    fun getByNotebook(notebookId: Long): Flow<List<Document>>

    @Query("SELECT * FROM documents WHERE notebook_id = :notebookId ORDER BY updated_at DESC")
    suspend fun getByNotebookSync(notebookId: Long): List<Document>

    @Query("SELECT * FROM documents WHERE id = :id")
    suspend fun getById(id: Long): Document?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(doc: Document): Long

    @Update
    suspend fun update(doc: Document)

    @Delete
    suspend fun delete(doc: Document)

    @Query("DELETE FROM documents WHERE notebook_id = :notebookId")
    suspend fun deleteByNotebook(notebookId: Long)

    @Query("UPDATE documents SET current_page = :page WHERE id = :id")
    suspend fun updatePage(id: Long, page: Int)
}
