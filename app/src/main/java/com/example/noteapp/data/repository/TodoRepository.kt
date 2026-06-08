package com.example.noteapp.data.repository

import com.example.noteapp.data.db.TodoDao
import com.example.noteapp.data.entity.Todo
import kotlinx.coroutines.flow.Flow

class TodoRepository(private val todoDao: TodoDao) {

    fun getAllTodos(): Flow<List<Todo>> = todoDao.getAllTodos()

    fun getActiveTodos(): Flow<List<Todo>> = todoDao.getActiveTodos()

    fun getCompletedTodos(): Flow<List<Todo>> = todoDao.getCompletedTodos()

    suspend fun getTodoById(id: Long): Todo? = todoDao.getTodoById(id)

    suspend fun insertTodo(todo: Todo): Long = todoDao.insertTodo(todo)

    suspend fun updateTodo(todo: Todo) = todoDao.updateTodo(todo)

    suspend fun deleteTodo(todo: Todo) = todoDao.deleteTodo(todo)

    suspend fun softDelete(id: Long, now: Long = System.currentTimeMillis()) =
        todoDao.softDelete(id, now)

    suspend fun restore(id: Long) = todoDao.restore(id)

    suspend fun purgeOldDeleted(threshold: Long) = todoDao.purgeOldDeleted(threshold)

    fun getDeletedTodos(): Flow<List<Todo>> = todoDao.getDeletedTodos()

    suspend fun toggleComplete(id: Long, isCompleted: Boolean) {
        android.util.Log.d("TodoRepository", "toggleComplete: id=$id, isCompleted=$isCompleted")
        todoDao.toggleComplete(id, isCompleted)
        android.util.Log.d("TodoRepository", "toggleComplete DAO executed")
    }

    // ── 统计 ──
    fun getActiveTodoCount(): Flow<Int> = todoDao.getActiveTodoCount()

    fun getCompletedTodoCount(): Flow<Int> = todoDao.getCompletedTodoCount()

    suspend fun getAllActivityDates(): List<Long> = todoDao.getAllActivityDates()
}
