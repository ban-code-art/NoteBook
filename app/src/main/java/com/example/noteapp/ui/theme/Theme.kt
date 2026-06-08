package com.example.noteapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

@Composable
fun NoteAppTheme(
    darkTheme: Boolean = false,
    themeColorIndex: Int = 0,
    customColorHex: String? = null,
    fontSizeLevel: Int = 1,
    content: @Composable () -> Unit
) {
    val colors = ThemePresets.getOrElse(themeColorIndex) { ThemePresets[0] }

    // 如果选择了"自定义"选项且有自定义颜色，使用自定义颜色
    val primary = if (themeColorIndex == ThemePresets.lastIndex && customColorHex != null) {
        hexToColor(customColorHex) ?: colors.getPrimary(darkTheme)
    } else {
        colors.getPrimary(darkTheme)
    }

    val colorScheme = if (darkTheme) darkColorScheme(
        primary = primary,
        onPrimary = DarkOnPrimary,
        primaryContainer = colors.getPrimaryContainer(true),
        onPrimaryContainer = colors.getOnPrimaryContainer(true),
        secondary = DarkSecondary,
        onSecondary = DarkOnSecondary,
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        error = DarkError,
        onError = DarkOnError,
        outline = DarkOutline
    ) else lightColorScheme(
        primary = primary,
        onPrimary = LightOnPrimary,
        primaryContainer = colors.getPrimaryContainer(false),
        onPrimaryContainer = colors.getOnPrimaryContainer(false),
        secondary = LightSecondary,
        onSecondary = LightOnSecondary,
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        error = LightError,
        onError = LightOnError,
        outline = LightOutline
    )

    val typography = scaledTypography(fontSizeLevel)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}

private fun scaledTypography(level: Int): Typography {
    val scale = when (level) {
        0 -> 0.88f
        1 -> 1.0f
        2 -> 1.12f
        else -> 1.0f
    }
    return Typography(
        displayLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = (48 * scale).sp, lineHeight = (56 * scale).sp, letterSpacing = (-0.5).sp),
        headlineLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = (34 * scale).sp, lineHeight = (42 * scale).sp, letterSpacing = (-0.5).sp),
        headlineMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = (28 * scale).sp, lineHeight = (36 * scale).sp),
        headlineSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = (24 * scale).sp, lineHeight = (32 * scale).sp),
        titleLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = (22 * scale).sp, lineHeight = (28 * scale).sp),
        titleMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = (16 * scale).sp, lineHeight = (24 * scale).sp, letterSpacing = 0.15.sp),
        titleSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = (14 * scale).sp, lineHeight = (20 * scale).sp, letterSpacing = 0.1.sp),
        bodyLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = (16 * scale).sp, lineHeight = (26 * scale).sp, letterSpacing = 0.15.sp),
        bodyMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = (14 * scale).sp, lineHeight = (22 * scale).sp, letterSpacing = 0.15.sp),
        bodySmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Normal, fontSize = (12 * scale).sp, lineHeight = (18 * scale).sp, letterSpacing = 0.2.sp),
        labelLarge = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = (14 * scale).sp, lineHeight = (20 * scale).sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = (12 * scale).sp, lineHeight = (16 * scale).sp, letterSpacing = 0.5.sp),
        labelSmall = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Medium, fontSize = (11 * scale).sp, lineHeight = (16 * scale).sp, letterSpacing = 0.5.sp)
    )
}

// 十六进制颜色转换工具
private fun hexToColor(hex: String): androidx.compose.ui.graphics.Color? {
    return try {
        val cleanHex = hex.removePrefix("#")
        if (cleanHex.length == 6) {
            androidx.compose.ui.graphics.Color(
                android.graphics.Color.parseColor("#$cleanHex")
            )
        } else null
    } catch (e: Exception) {
        null
    }
}
