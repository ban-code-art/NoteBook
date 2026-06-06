package com.example.noteapp.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Label
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.noteapp.NoteApp
import com.example.noteapp.ui.theme.ThemePresets
import com.example.noteapp.util.ExportManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    themeColorIndex: Int,
    fontSizeLevel: Int,
    onToggleDarkMode: () -> Unit,
    onThemeColorChange: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onNavigateToTagManager: () -> Unit = {},
    onNavigateToTrash: () -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as NoteApp
    val scope = rememberCoroutineScope()

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let {
        scope.launch {
            ExportManager.exportAsJson(context, it,
                app.noteRepository.getAllNotes().first(),
                app.todoRepository.getAllTodos().first(),
                app.tagRepository.getAllTags().first())
            Toast.makeText(context, "已导出", Toast.LENGTH_SHORT).show()
        }
    }}

    val exportTxtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain")
    ) { uri -> uri?.let {
        scope.launch {
            ExportManager.exportAsTxt(context, it, app.noteRepository.getAllNotes().first())
            Toast.makeText(context, "已导出为 TXT", Toast.LENGTH_SHORT).show()
        }
    }}

    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Text("我的", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp))

        // ── 外观 ──
        SectionLabel("外观")
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            // 深色模式
            SettingRow(icon = { Icon(Icons.Default.DarkMode, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) },
                title = "深色模式", subtitle = "切换浅色 / 深色外观",
                trailing = { Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() },
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primaryContainer)) })
            HDiv()
            // 主题色
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("主题色", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ThemePresets.forEachIndexed { i, p ->
                        val sel = i == themeColorIndex
                        val primaryColor = if (isDarkMode) p.darkPrimary else p.lightPrimary
                        Box(
                            Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(primaryColor.value))
                                .then(
                                    if (sel) Modifier.border(
                                        3.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                        CircleShape
                                    ) else Modifier
                                )
                                .clickable { onThemeColorChange(i) }
                        )
                    }
                }
            }
            HDiv()
            // 字体
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("字体大小", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("小" to 0, "中" to 1, "大" to 2).forEach { (l, v) ->
                        FilterChip(selected = fontSizeLevel == v, onClick = { onFontSizeChange(v) },
                            label = { Text(l) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer))
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── 管理 ──
        SectionLabel("管理")
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            SettingRow(
                icon = { Icon(Icons.Default.Label, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) },
                title = "标签管理", subtitle = "管理笔记标签",
                onClick = onNavigateToTagManager)
            HDiv()
            SettingRow(
                icon = { Icon(Icons.Default.Delete, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)) },
                title = "回收站", subtitle = "删除的内容保留 30 天",
                onClick = onNavigateToTrash)
        }

        Spacer(Modifier.height(24.dp))

        // ── 数据 ──
        SectionLabel("数据")
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            SettingRow(
                icon = { Icon(Icons.Default.FileDownload, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) },
                title = "导出 JSON", subtitle = "完整数据备份",
                onClick = { exportJsonLauncher.launch("随手记_备份.json") })
            HDiv()
            SettingRow(
                icon = { Icon(Icons.Default.FileUpload, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary) },
                title = "导出 TXT", subtitle = "笔记纯文本",
                onClick = { exportTxtLauncher.launch("随手记_笔记.txt") })
        }

        Spacer(Modifier.height(24.dp))

        // ── 关于 ──
        SectionLabel("关于")
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            SettingRow(
                title = "版本号", subtitle = "1.1.0",
                icon = { Icon(Icons.Default.Info, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant) })
        }

        Spacer(Modifier.height(40.dp))
        Text("随手记 · 本地优先的个人笔记工具", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}

@Composable
private fun HDiv() = HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))

@Composable
private fun SettingRow(
    icon: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.invoke()
        if (icon != null) Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (trailing != null) trailing()
        else if (onClick != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
    }
}
