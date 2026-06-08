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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.setValue
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.noteapp.NoteApp
import com.example.noteapp.ui.components.ColorPickerDialog
import com.example.noteapp.ui.theme.ThemePresets
import com.example.noteapp.util.ExportManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    isDarkMode: Boolean,
    themeColorIndex: Int,
    fontSizeLevel: Int,
    customColorHex: String?,
    onToggleDarkMode: () -> Unit,
    onThemeColorChange: (Int) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCustomColorChange: (String) -> Unit,
    onNavigateToTagManager: () -> Unit = {},
    onNavigateToTrash: () -> Unit = {},
    settingsViewModel: SettingsViewModel? = null
) {
    val context = LocalContext.current
    val app = context.applicationContext as NoteApp
    val stats by (settingsViewModel?.stats?.collectAsState() ?: remember { mutableStateOf(null) })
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
        Text("我的", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 16.dp))

        // ── 统计卡片 ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(24.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem("${stats?.noteCount ?: 0}", "笔记")
            StatItem("${stats?.completionRate ?: 0}%", "完成率")
            StatItem("${stats?.consecutiveDays ?: 0}", "连续天数")
        }

        Spacer(Modifier.height(32.dp))

        // ── 外观 ──
        SectionLabel("外观")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // 深色模式
            SettingRow(
                title = "深色模式",
                subtitle = "切换浅色 / 深色外观",
                trailing = {
                    Switch(checked = isDarkMode, onCheckedChange = { onToggleDarkMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurface,
                            uncheckedTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        ))
                }
            )
            HDiv()
            // 主题色
            var showColorPicker by remember { mutableStateOf(false) }

            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text("主题色", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    ThemePresets.forEachIndexed { i, p ->
                        val sel = i == themeColorIndex
                        val isCustom = i == ThemePresets.lastIndex

                        // 显示颜色：如果是自定义且有颜色，显示自定义颜色；否则显示预设
                        val displayColor = if (isCustom && customColorHex != null) {
                            try {
                                Color(android.graphics.Color.parseColor(customColorHex))
                            } catch (e: Exception) {
                                p.lightPrimary
                            }
                        } else {
                            p.lightPrimary
                        }

                        Box(
                            Modifier
                                .size(if (isCustom) 36.dp else 30.dp)
                                .clip(CircleShape)
                                .background(displayColor)
                                .then(
                                    if (sel) Modifier.border(
                                        2.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                        CircleShape
                                    ) else Modifier.border(
                                        1.dp,
                                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                        CircleShape
                                    )
                                )
                                .clickable {
                                    if (isCustom) {
                                        showColorPicker = true
                                    } else {
                                        onThemeColorChange(i)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCustom) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "自定义颜色",
                                    modifier = Modifier.size(18.dp),
                                    tint = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }
            }

            if (showColorPicker) {
                val initialColor = if (customColorHex != null) {
                    try {
                        Color(android.graphics.Color.parseColor(customColorHex))
                    } catch (e: Exception) {
                        ThemePresets.first().lightPrimary
                    }
                } else {
                    ThemePresets.first().lightPrimary
                }

                ColorPickerDialog(
                    initialColor = initialColor,
                    onDismiss = { showColorPicker = false },
                    onColorSelected = { color ->
                        val hex = "#%02X%02X%02X".format(
                            (color.red * 255).toInt(),
                            (color.green * 255).toInt(),
                            (color.blue * 255).toInt()
                        )
                        onCustomColorChange(hex)
                        onThemeColorChange(ThemePresets.lastIndex)
                    }
                )
            }
            HDiv()
            // 字体
            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Text("字体大小", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("小" to 0, "中" to 1, "大" to 2).forEach { (l, v) ->
                        FilterChip(selected = fontSizeLevel == v, onClick = { onFontSizeChange(v) },
                            label = { Text(l, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // ── 管理 ──
        SectionLabel("数据")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            SettingRow(title = "导出备份", subtitle = "JSON 格式完整备份",
                onClick = { exportJsonLauncher.launch("随手记_备份.json") })
            HDiv()
            SettingRow(title = "导出 TXT", subtitle = "笔记纯文本导出",
                onClick = { exportTxtLauncher.launch("随手记_笔记.txt") })
            HDiv()
            SettingRow(title = "标签管理", subtitle = "管理笔记标签", onClick = onNavigateToTagManager)
            HDiv()
            SettingRow(title = "回收站", subtitle = "删除的内容可恢复", onClick = onNavigateToTrash,
                titleColor = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
        }

        Spacer(Modifier.height(28.dp))

        // ── 关于 ──
        SectionLabel("关于")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            SettingRow(title = "版本号", subtitle = "1.1.0")
        }

        Spacer(Modifier.height(40.dp))
        Text("随手记 · 本地优先的个人笔记工具", style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            modifier = Modifier.padding(horizontal = 20.dp))
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun StatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium.copy(
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    ),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp).padding(bottom = 8.dp))
}

@Composable
private fun HDiv() = HorizontalDivider(
    modifier = Modifier.padding(horizontal = 16.dp),
    thickness = 0.5.dp,
    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
)

@Composable
private fun SettingRow(
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    titleColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = titleColor)
            Spacer(Modifier.height(2.dp))
            Text(subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f))
        }
        if (trailing != null) trailing()
        else if (onClick != null) Text("→",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f))
    }
}
