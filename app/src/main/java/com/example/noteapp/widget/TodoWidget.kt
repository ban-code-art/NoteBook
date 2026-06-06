package com.example.noteapp.widget

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.unit.dp
import android.content.Intent
import com.example.noteapp.MainActivity
import com.example.noteapp.data.db.AppDatabase
import kotlinx.coroutines.flow.first

class TodoWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = TodoWidget()
}

class TodoWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = AppDatabase.getInstance(context)
        val todos = db.todoDao().getActiveTodos().first().take(3)

        val dark = android.graphics.Color.parseColor("#18181B")
        val white = android.graphics.Color.WHITE
        val gray = android.graphics.Color.parseColor("#9CA3AF")
        val accent = android.graphics.Color.parseColor("#A5B4FC")

        provideContent {
            val intent = Intent(context, MainActivity::class.java)
            Column(
                modifier = GlanceModifier.fillMaxSize().background(dark).padding(12.dp)
            ) {
                Text("今日待办", style = TextStyle(color = ColorProvider(white)))
                Spacer(modifier = GlanceModifier.height(6.dp))
                if (todos.isEmpty()) {
                    Text("今天没有待办", style = TextStyle(color = ColorProvider(gray)))
                } else {
                    todos.forEach { todo ->
                        Row(
                            modifier = GlanceModifier.fillMaxWidth().padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("○ ", style = TextStyle(color = ColorProvider(gray)))
                            Text(todo.title, style = TextStyle(color = ColorProvider(white)), maxLines = 1)
                        }
                    }
                }
                Spacer(modifier = GlanceModifier.height(6.dp))
                Text("查看全部 →", style = TextStyle(color = ColorProvider(accent)),
                    modifier = GlanceModifier.clickable(actionStartActivity(intent)))
            }
        }
    }
}
