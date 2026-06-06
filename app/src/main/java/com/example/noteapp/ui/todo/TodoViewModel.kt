package com.example.noteapp.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.noteapp.data.entity.SubtaskItem
import com.example.noteapp.data.entity.Todo
import com.example.noteapp.data.repository.TodoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {

    // ── 列表状态 ──
    data class TodoListState(
        val activeTodos: List<Todo> = emptyList(),
        val completedTodos: List<Todo> = emptyList(),
        val isLoading: Boolean = true
    )

    private val _listState = MutableStateFlow(TodoListState())
    val listState: StateFlow<TodoListState> = _listState.asStateFlow()

    // ── 编辑弹窗状态 ──
    data class TodoEditState(
        val isSheetVisible: Boolean = false,
        val editingTodo: Todo? = null,
        val title: String = "",
        val priority: Int = 2,
        val dueDate: Long? = null,
        val subtasks: List<SubtaskItem> = emptyList(),
        val repeatType: Int = 0    // 0=无 1=每天 2=每周 3=每月
    )

    private val _editState = MutableStateFlow(TodoEditState())
    val editState: StateFlow<TodoEditState> = _editState.asStateFlow()

    init {
        loadTodos()
    }

    // ── 数据加载 ──

    private fun loadTodos() {
        viewModelScope.launch {
            repository.getActiveTodos().collect { active ->
                _listState.update { it.copy(activeTodos = active) }
            }
        }
        viewModelScope.launch {
            repository.getCompletedTodos().collect { completed ->
                _listState.update { it.copy(completedTodos = completed, isLoading = false) }
            }
        }
    }

    // ── 列表操作 ──

    fun toggleComplete(todo: Todo) {
        viewModelScope.launch {
            repository.toggleComplete(todo.id, !todo.isCompleted)

            // 重复任务：完成时创建下一个实例
            if (!todo.isCompleted && todo.repeatType > 0 && todo.dueDate != null) {
                val nextDueDate = when (todo.repeatType) {
                    1 -> todo.dueDate + 24 * 60 * 60 * 1000L      // 每天
                    2 -> todo.dueDate + 7 * 24 * 60 * 60 * 1000L  // 每周
                    3 -> {                                          // 每月
                        val date = java.time.Instant.ofEpochMilli(todo.dueDate)
                            .atZone(ZoneId.systemDefault()).toLocalDate()
                        date.plusMonths(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                    }
                    else -> null
                }
                if (nextDueDate != null) {
                    repository.insertTodo(
                        todo.copy(
                            id = 0,
                            isCompleted = false,
                            dueDate = nextDueDate
                        )
                    )
                }
            }
        }
    }

    fun deleteTodo(todo: Todo) {
        viewModelScope.launch {
            repository.softDelete(todo.id)
        }
    }

    // ── 编辑弹窗操作 ──

    fun showNewSheet() {
        _editState.update {
            TodoEditState(isSheetVisible = true)
        }
    }

    fun showEditSheet(todo: Todo) {
        _editState.update {
            TodoEditState(
                isSheetVisible = true,
                editingTodo = todo,
                title = todo.title,
                priority = todo.priority,
                dueDate = todo.dueDate,
                subtasks = todo.parsedSubtasks(),
                repeatType = todo.repeatType
            )
        }
    }

    fun hideSheet() {
        _editState.update { TodoEditState() }
    }

    fun updateTitle(title: String) {
        _editState.update { it.copy(title = title) }
    }

    fun updatePriority(priority: Int) {
        _editState.update { it.copy(priority = priority) }
    }

    fun updateDueDate(date: Long?) {
        _editState.update { it.copy(dueDate = date) }
    }

    fun updateSubtasks(subtasks: List<SubtaskItem>) {
        _editState.update { it.copy(subtasks = subtasks) }
    }

    fun updateRepeatType(repeatType: Int) {
        _editState.update { it.copy(repeatType = repeatType) }
    }

    fun saveTodo() {
        val state = _editState.value
        if (state.title.isBlank()) return

        viewModelScope.launch {
            val existing = state.editingTodo
            if (existing != null) {
                repository.updateTodo(
                    existing.copy(
                        title = state.title,
                        priority = state.priority,
                        dueDate = state.dueDate
                    ).withSubtasks(state.subtasks)
                        .copy(repeatType = state.repeatType)
                )
            } else {
                repository.insertTodo(
                    Todo(
                        title = state.title,
                        priority = state.priority,
                        dueDate = state.dueDate,
                        repeatType = state.repeatType
                    ).withSubtasks(state.subtasks)
                )
            }
            hideSheet()
        }
    }

    // ── Factory ──

    class Factory(private val repository: TodoRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TodoViewModel(repository) as T
        }
    }
}
