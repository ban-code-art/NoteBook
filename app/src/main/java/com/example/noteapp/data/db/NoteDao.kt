package com.example.noteapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.noteapp.data.entity.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    @Query("SELECT * FROM notes WHERE is_deleted = 0 AND notebook_id = :notebookId ORDER BY is_pinned DESC, updated_at DESC")
    fun getNotesByNotebook(notebookId: Long): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE is_deleted = 0 AND notebook_id = :notebookId AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') ORDER BY is_pinned DESC, updated_at DESC")
    fun searchNotesByNotebook(notebookId: Long, query: String): Flow<List<Note>>

    // ── 活跃笔记（不含已删除）──
    @Query("SELECT * FROM notes WHERE is_deleted = 0 ORDER BY is_pinned DESC, updated_at DESC")
    fun getAllNotes(): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE is_deleted = 0 AND (title LIKE '%' || :query || '%' OR content LIKE '%' || :query || '%') ORDER BY is_pinned DESC, updated_at DESC")
    fun searchNotes(query: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE is_deleted = 0 AND tags LIKE '%' || :tagName || '%' ORDER BY is_pinned DESC, updated_at DESC")
    fun getNotesByTag(tagName: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getNoteById(id: Long): Note?

    // ── 回收站 ──
    @Query("SELECT * FROM notes WHERE is_deleted = 1 ORDER BY deleted_at DESC")
    fun getDeletedNotes(): Flow<List<Note>>

    @Query("UPDATE notes SET is_deleted = 1, deleted_at = :now WHERE id = :id")
    suspend fun softDelete(id: Long, now: Long)

    @Query("UPDATE notes SET is_deleted = 0, deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM notes WHERE is_deleted = 1 AND deleted_at IS NOT NULL AND deleted_at < :threshold")
    suspend fun purgeOldDeleted(threshold: Long)

    // ── 基础操作 ──
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("UPDATE notes SET is_pinned = :isPinned WHERE id = :id")
    suspend fun togglePin(id: Long, isPinned: Boolean)

    @Query("DELETE FROM notes WHERE notebook_id = :notebookId")
    suspend fun deleteNotesByNotebook(notebookId: Long)

    // ── 统计 ──
    @Query("SELECT COUNT(*) FROM notes WHERE is_deleted = 0")
    fun getActiveNoteCount(): Flow<Int>

    @Query("SELECT DISTINCT created_at FROM notes WHERE is_deleted = 0 ORDER BY created_at DESC")
    suspend fun getAllActivityDates(): List<Long>
}
