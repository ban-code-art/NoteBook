package com.example.noteapp.ui.note

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.entity.Note
import com.example.noteapp.data.repository.NoteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NoteViewModel(private val repository: NoteRepository) : ViewModel() {

    // ── 列表状态 ──
    data class NoteListState(
        val notes: List<Note> = emptyList(),
        val searchQuery: String = "",
        val selectedTag: String? = null,
        val notebookId: Long? = null,
        val isSearchActive: Boolean = false,
        val isLoading: Boolean = true
    )

    private val _listState = MutableStateFlow(NoteListState())
    val listState: StateFlow<NoteListState> = _listState.asStateFlow()

    // ── 编辑状态 ──
    data class NoteEditState(
        val noteId: Long = 0,
        val title: String = "",
        val content: String = "",
        val tags: List<String> = emptyList(),
        val isNew: Boolean = true,
        val isSaved: Boolean = false
    )

    private val _editState = MutableStateFlow(NoteEditState())
    val editState: StateFlow<NoteEditState> = _editState.asStateFlow()

    // ── 自动保存 ──
    private var saveJob: Job? = null

    init {
        loadNotes()
    }

    // ── 列表操作 ──

    fun loadNotes() {
        viewModelScope.launch {
            val notebookId = _listState.value.notebookId
            val flow = if (notebookId != null) {
                repository.getNotesByNotebook(notebookId)
            } else {
                repository.getAllNotes()
            }
            flow.collect { notes ->
                _listState.update { it.copy(notes = notes, isLoading = false) }
            }
        }
    }

    fun setNotebookId(notebookId: Long?) {
        _listState.update { it.copy(notebookId = notebookId) }
        loadNotes()
    }

    fun searchNotes(query: String) {
        _listState.update { it.copy(searchQuery = query) }
        viewModelScope.launch {
            if (query.isBlank()) {
                loadNotes()
            } else {
                val notebookId = _listState.value.notebookId
                val flow = if (notebookId != null) {
                    repository.searchNotesByNotebook(notebookId, query)
                } else {
                    repository.searchNotes(query)
                }
                flow.collect { notes ->
                    _listState.update { it.copy(notes = notes) }
                }
            }
        }
    }

    fun toggleSearch() {
        _listState.update {
            if (it.isSearchActive) {
                // 关闭搜索，恢复完整列表
                it.copy(isSearchActive = false, searchQuery = "")
            } else {
                it.copy(isSearchActive = true)
            }
        }
        if (!_listState.value.isSearchActive) {
            loadNotes()
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.togglePin(note.id, !note.isPinned)
        }
    }

    fun deleteNote(note: Note) {
        viewModelScope.launch {
            repository.softDelete(note.id)
        }
    }

    // ── 标签操作 ──

    fun filterByTag(tagName: String) {
        _listState.update { it.copy(selectedTag = tagName) }
        viewModelScope.launch {
            repository.getNotesByTag(tagName).collect { notes ->
                _listState.update { it.copy(notes = notes) }
            }
        }
    }

    fun clearTagFilter() {
        _listState.update { it.copy(selectedTag = null) }
        loadNotes()
    }

    fun updateNoteTags(tags: List<String>) {
        _editState.update { it.copy(tags = tags, isSaved = false) }
        scheduleAutoSave()
    }

    // ── 编辑操作 ──

    fun startNewNote() {
        _editState.update {
            NoteEditState(isNew = true)
        }
    }

    fun loadNoteForEdit(noteId: Long) {
        viewModelScope.launch {
            val note = repository.getNoteById(noteId)
            if (note != null) {
                _editState.update {
                    NoteEditState(
                        noteId = note.id,
                        title = note.title,
                        content = note.content,
                        tags = note.parsedTags(),
                        isNew = false,
                        isSaved = true
                    )
                }
            }
        }
    }

    fun updateTitle(title: String) {
        _editState.update { it.copy(title = title, isSaved = false) }
        scheduleAutoSave()
    }

    fun updateContent(content: String) {
        _editState.update { it.copy(content = content, isSaved = false) }
        scheduleAutoSave()
    }

    fun saveNote() {
        val state = _editState.value
        if (state.title.isBlank() && state.content.isBlank()) return

        viewModelScope.launch {
            if (state.isNew) {
                val notebookId = _listState.value.notebookId ?: 0L
                val note = Note(
                    title = state.title,
                    content = state.content,
                    notebookId = notebookId
                ).withTags(state.tags)
                val newId = repository.insertNote(note)
                _editState.update { it.copy(noteId = newId, isNew = false, isSaved = true) }
            } else {
                val existing = repository.getNoteById(state.noteId) ?: return@launch
                val updated = existing.copy(
                    title = state.title,
                    content = state.content,
                    updatedAt = System.currentTimeMillis()
                ).withTags(state.tags)
                repository.updateNote(updated)
                _editState.update { it.copy(isSaved = true) }
            }
        }
    }

    private fun scheduleAutoSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(2000)
            saveNote()
        }
    }

    fun forceSave() {
        saveJob?.cancel()
        saveNote()
    }

    // ── Factory ──

    class Factory(private val repository: NoteRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NoteViewModel(repository) as T
        }
    }
}
