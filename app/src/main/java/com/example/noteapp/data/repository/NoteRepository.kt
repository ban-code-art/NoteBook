package com.example.noteapp.data.repository

import com.example.noteapp.data.db.NoteDao
import com.example.noteapp.data.entity.Note
import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {

    fun getAllNotes(): Flow<List<Note>> = noteDao.getAllNotes()

    fun getNotesByNotebook(notebookId: Long): Flow<List<Note>> = noteDao.getNotesByNotebook(notebookId)

    fun searchNotesByNotebook(notebookId: Long, query: String): Flow<List<Note>> = noteDao.searchNotesByNotebook(notebookId, query)

    fun searchNotes(query: String): Flow<List<Note>> = noteDao.searchNotes(query)

    fun getNotesByTag(tagName: String): Flow<List<Note>> = noteDao.getNotesByTag(tagName)

    suspend fun getNoteById(id: Long): Note? = noteDao.getNoteById(id)

    suspend fun insertNote(note: Note): Long = noteDao.insertNote(note)

    suspend fun updateNote(note: Note) = noteDao.updateNote(note)

    suspend fun deleteNote(note: Note) = noteDao.deleteNote(note)

    suspend fun softDelete(id: Long, now: Long = System.currentTimeMillis()) =
        noteDao.softDelete(id, now)

    suspend fun restore(id: Long) = noteDao.restore(id)

    suspend fun purgeOldDeleted(threshold: Long) = noteDao.purgeOldDeleted(threshold)

    fun getDeletedNotes(): Flow<List<Note>> = noteDao.getDeletedNotes()

    suspend fun togglePin(id: Long, isPinned: Boolean) = noteDao.togglePin(id, isPinned)

    // ── 统计 ──
    fun getActiveNoteCount(): Flow<Int> = noteDao.getActiveNoteCount()

    suspend fun getAllActivityDates(): List<Long> = noteDao.getAllActivityDates()
}
