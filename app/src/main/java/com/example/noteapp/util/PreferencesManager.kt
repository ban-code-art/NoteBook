package com.example.noteapp.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val THEME_COLOR_INDEX = intPreferencesKey("theme_color_index")
        val FONT_SIZE_LEVEL = intPreferencesKey("font_size_level")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val CUSTOM_COLOR = stringPreferencesKey("custom_color")  // 存储自定义颜色的十六进制值
    }

    val themeColorIndex: Flow<Int> = context.dataStore.data.map { it[THEME_COLOR_INDEX] ?: 0 }
    val fontSizeLevel: Flow<Int> = context.dataStore.data.map { it[FONT_SIZE_LEVEL] ?: 1 }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE] ?: false }
    val customColor: Flow<String?> = context.dataStore.data.map { it[CUSTOM_COLOR] }

    suspend fun setThemeColorIndex(index: Int) {
        context.dataStore.edit { it[THEME_COLOR_INDEX] = index }
    }

    suspend fun setFontSizeLevel(level: Int) {
        context.dataStore.edit { it[FONT_SIZE_LEVEL] = level }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setCustomColor(hexColor: String) {
        context.dataStore.edit { it[CUSTOM_COLOR] = hexColor }
    }
}
