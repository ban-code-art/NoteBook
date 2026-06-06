package com.example.noteapp.ui.notebook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.entity.Notebook
import com.example.noteapp.data.entity.NotebookType
import com.example.noteapp.data.repository.NotebookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotebookViewModel(private val repository: NotebookRepository) : ViewModel() {

    // ── 列表状态 ──
    data class NotebookListState(
        val notebooks: List<Notebook> = emptyList(),
        val noteCounts: Map<Long, Int> = emptyMap(),
        val isLoading: Boolean = true
    )

    private val _listState = MutableStateFlow(NotebookListState())
    val listState: StateFlow<NotebookListState> = _listState.asStateFlow()

    // ── 编辑状态 ──
    data class NotebookEditState(
        val isSheetVisible: Boolean = false,
        val editingNotebook: Notebook? = null,  // null = 新建模式
        val name: String = "",
        val type: NotebookType = NotebookType.NOTEBOOK,
        val colorIndex: Int = 0,
        val iconIndex: Int = 0
    )

    private val _editState = MutableStateFlow(NotebookEditState())
    val editState: StateFlow<NotebookEditState> = _editState.asStateFlow()

    init {
        loadNotebooks()
    }

    fun loadNotebooks() {
        viewModelScope.launch {
            repository.getAll().collect { notebooks ->
                val counts = mutableMapOf<Long, Int>()
                notebooks.forEach { nb ->
                    counts[nb.id] = repository.getNoteCount(nb.id)
                }
                _listState.update { it.copy(notebooks = notebooks, noteCounts = counts, isLoading = false) }
            }
        }
    }

    // ── 编辑弹窗 ──

    fun showNewSheet() {
        _editState.update { NotebookEditState(isSheetVisible = true) }
    }

    fun showEditSheet(notebook: Notebook) {
        _editState.update {
            NotebookEditState(
                isSheetVisible = true,
                editingNotebook = notebook,
                name = notebook.name,
                type = notebook.type,
                colorIndex = notebook.colorIndex,
                iconIndex = notebook.iconIndex
            )
        }
    }

    fun hideSheet() {
        _editState.update { NotebookEditState() }
    }

    fun updateName(name: String) {
        _editState.update { it.copy(name = name) }
    }

    fun updateType(type: NotebookType) {
        _editState.update { it.copy(type = type) }
    }

    fun updateColor(index: Int) {
        _editState.update { it.copy(colorIndex = index) }
    }

    fun updateIcon(index: Int) {
        _editState.update { it.copy(iconIndex = index) }
    }

    fun saveNotebook() {
        val state = _editState.value
        if (state.name.isBlank()) return

        viewModelScope.launch {
            val existing = state.editingNotebook
            if (existing != null) {
                repository.update(
                    existing.copy(
                        name = state.name,
                        type = state.type,
                        colorIndex = state.colorIndex,
                        iconIndex = state.iconIndex,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                repository.insert(
                    Notebook(
                        name = state.name,
                        type = state.type,
                        colorIndex = state.colorIndex,
                        iconIndex = state.iconIndex
                    )
                )
            }
            hideSheet()
        }
    }

    fun deleteNotebook(notebook: Notebook) {
        viewModelScope.launch {
            repository.delete(notebook)
        }
    }

    // ── Factory ──

    class Factory(private val repository: NotebookRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NotebookViewModel(repository) as T
        }
    }
}
