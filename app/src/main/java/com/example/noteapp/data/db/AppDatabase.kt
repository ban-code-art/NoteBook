package com.example.noteapp.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.noteapp.data.entity.Document
import com.example.noteapp.data.entity.Note
import com.example.noteapp.data.entity.Notebook
import com.example.noteapp.data.entity.Tag
import com.example.noteapp.data.entity.Todo

@Database(
    entities = [Note::class, Todo::class, Tag::class, Notebook::class, Document::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao
    abstract fun todoDao(): TodoDao
    abstract fun tagDao(): TagDao
    abstract fun notebookDao(): NotebookDao
    abstract fun documentDao(): DocumentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE notes ADD COLUMN tags TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE notes ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE notes ADD COLUMN deleted_at INTEGER DEFAULT NULL")

                db.execSQL("ALTER TABLE todos ADD COLUMN subtasks TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE todos ADD COLUMN repeat_type INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE todos ADD COLUMN is_deleted INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE todos ADD COLUMN deleted_at INTEGER DEFAULT NULL")

                db.execSQL("""
                    CREATE TABLE tags (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                """)
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL("ALTER TABLE notes ADD COLUMN notebook_id INTEGER NOT NULL DEFAULT 0")
                    db.execSQL("""
                        CREATE TABLE notebooks (
                            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                            name TEXT NOT NULL,
                            type TEXT NOT NULL,
                            color_index INTEGER NOT NULL DEFAULT 0,
                            icon_index INTEGER NOT NULL DEFAULT 0,
                            created_at INTEGER NOT NULL,
                            updated_at INTEGER NOT NULL
                        )
                    """)
                    // 创建默认笔记本并迁移已有笔记
                    val now = System.currentTimeMillis()
                    db.execSQL(
                        "INSERT INTO notebooks (name, type, color_index, icon_index, created_at, updated_at) VALUES ('默认笔记本', 'NOTEBOOK', 0, 0, $now, $now)"
                    )
                    // 将所有已有笔记迁移到默认笔记本（ID=1）
                    db.execSQL("UPDATE notes SET notebook_id = 1")
                }
            }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("""
                    CREATE TABLE documents (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        type TEXT NOT NULL,
                        file_path TEXT NOT NULL DEFAULT '',
                        content TEXT NOT NULL DEFAULT '',
                        file_size INTEGER NOT NULL DEFAULT 0,
                        notebook_id INTEGER NOT NULL DEFAULT 0,
                        current_page INTEGER NOT NULL DEFAULT 0,
                        total_pages INTEGER NOT NULL DEFAULT 0,
                        created_at INTEGER NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                """)
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "note_app.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
