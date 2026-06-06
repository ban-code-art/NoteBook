package com.example.noteapp.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

@Entity(tableName = "todos")
data class Todo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "title")
    val title: String = "",

    @ColumnInfo(name = "is_completed")
    val isCompleted: Boolean = false,

    @ColumnInfo(name = "priority")
    val priority: Int = 2,

    @ColumnInfo(name = "due_date")
    val dueDate: Long? = null,

    @ColumnInfo(name = "subtasks")
    val subtasks: String = "[]",

    @ColumnInfo(name = "repeat_type")
    val repeatType: Int = 0,  // 0=无 1=每天 2=每周 3=每月

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean = false,

    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long? = null,

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
) {
    fun parsedSubtasks(): List<SubtaskItem> {
        val type = object : TypeToken<List<SubtaskItem>>() {}.type
        return Gson().fromJson(subtasks, type) ?: emptyList()
    }

    fun withSubtasks(newSubtasks: List<SubtaskItem>): Todo =
        copy(subtasks = Gson().toJson(newSubtasks))
}

data class SubtaskItem(
    val key: String = UUID.randomUUID().toString(),
    val title: String = "",
    val isCompleted: Boolean = false,
    val order: Int = 0
)
