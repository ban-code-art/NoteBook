package com.example.noteapp.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.noteapp.data.entity.Todo
import kotlinx.coroutines.flow.Flow

@Dao
interface TodoDao {

    // ── 活跃待办（不含已删除）──
    @Query("SELECT * FROM todos WHERE is_deleted = 0 ORDER BY due_date ASC, priority ASC, created_at DESC")
    fun getAllTodos(): Flow<List<Todo>>

    @Query("SELECT * FROM todos WHERE is_deleted = 0 AND is_completed = 0 ORDER BY due_date ASC, priority ASC, created_at DESC")
    fun getActiveTodos(): Flow<List<Todo>>

    @Query("SELECT * FROM todos WHERE is_deleted = 0 AND is_completed = 1 ORDER BY created_at DESC")
    fun getCompletedTodos(): Flow<List<Todo>>

    @Query("SELECT * FROM todos WHERE id = :id")
    suspend fun getTodoById(id: Long): Todo?

    // ── 回收站 ──
    @Query("SELECT * FROM todos WHERE is_deleted = 1 ORDER BY deleted_at DESC")
    fun getDeletedTodos(): Flow<List<Todo>>

    @Query("UPDATE todos SET is_deleted = 1, deleted_at = :now WHERE id = :id")
    suspend fun softDelete(id: Long, now: Long)

    @Query("UPDATE todos SET is_deleted = 0, deleted_at = NULL WHERE id = :id")
    suspend fun restore(id: Long)

    @Query("DELETE FROM todos WHERE is_deleted = 1 AND deleted_at IS NOT NULL AND deleted_at < :threshold")
    suspend fun purgeOldDeleted(threshold: Long)

    // ── 基础操作 ──
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: Todo): Long

    @Update
    suspend fun updateTodo(todo: Todo)

    @Delete
    suspend fun deleteTodo(todo: Todo)

    @Query("UPDATE todos SET is_completed = :isCompleted WHERE id = :id")
    suspend fun toggleComplete(id: Long, isCompleted: Boolean)

    // ── 统计 ──
    @Query("SELECT COUNT(*) FROM todos WHERE is_deleted = 0 AND is_completed = 0")
    fun getActiveTodoCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM todos WHERE is_deleted = 0 AND is_completed = 1")
    fun getCompletedTodoCount(): Flow<Int>

    @Query("SELECT DISTINCT created_at FROM todos WHERE is_deleted = 0 ORDER BY created_at DESC")
    suspend fun getAllActivityDates(): List<Long>
}
