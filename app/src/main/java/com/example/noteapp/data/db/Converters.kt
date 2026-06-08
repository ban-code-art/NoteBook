package com.example.noteapp.data.db

import androidx.room.TypeConverter
import com.example.noteapp.data.entity.DocType
import com.example.noteapp.data.entity.NotebookType

class Converters {
    @TypeConverter
    fun fromNotebookType(type: NotebookType): String = type.name

    @TypeConverter
    fun toNotebookType(value: String): NotebookType = NotebookType.valueOf(value)

    @TypeConverter
    fun fromDocType(type: DocType): String = type.name

    @TypeConverter
    fun toDocType(value: String): DocType = DocType.valueOf(value)
}
