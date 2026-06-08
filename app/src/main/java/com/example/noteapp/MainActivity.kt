package com.example.noteapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.noteapp.ui.navigation.AppNavigation
import com.example.noteapp.ui.theme.NoteAppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val app = application as NoteApp
            val prefs = app.preferencesManager
            val scope = rememberCoroutineScope()

            val systemDarkMode = isSystemInDarkTheme()
            var isDarkMode by remember { mutableStateOf(systemDarkMode) }
            var themeColorIndex by remember { mutableIntStateOf(0) }
            var fontSizeLevel by remember { mutableIntStateOf(1) }
            var customColorHex by remember { mutableStateOf<String?>(null) }

            // 启动时从 DataStore 恢复偏好
            LaunchedEffect(Unit) {
                isDarkMode = prefs.darkMode.first()
                themeColorIndex = prefs.themeColorIndex.first()
                fontSizeLevel = prefs.fontSizeLevel.first()
                customColorHex = prefs.customColor.first()
            }

            NoteAppTheme(
                darkTheme = isDarkMode,
                themeColorIndex = themeColorIndex,
                customColorHex = customColorHex,
                fontSizeLevel = fontSizeLevel
            ) {
                AppNavigation(
                    isDarkMode = isDarkMode,
                    themeColorIndex = themeColorIndex,
                    fontSizeLevel = fontSizeLevel,
                    customColorHex = customColorHex,
                    onToggleDarkMode = {
                        isDarkMode = !isDarkMode
                        scope.launch { prefs.setDarkMode(isDarkMode) }
                    },
                    onThemeColorChange = {
                        themeColorIndex = it
                        scope.launch { prefs.setThemeColorIndex(it) }
                    },
                    onFontSizeChange = {
                        fontSizeLevel = it
                        scope.launch { prefs.setFontSizeLevel(it) }
                    },
                    onCustomColorChange = {
                        customColorHex = it
                        scope.launch { prefs.setCustomColor(it) }
                    }
                )
            }
        }
    }
}
