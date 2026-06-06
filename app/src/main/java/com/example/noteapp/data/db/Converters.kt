package com.example.noteapp.data.db

import androidx.room.TypeConverter
import com.example.noteapp.data.entity.NotebookType

class Converters {
    @TypeConverter
    fun fromNotebookType(type: NotebookType): String = type.name

    @TypeConverter
    fun toNotebookType(value: String): NotebookType = NotebookType.valueOf(value)
}
