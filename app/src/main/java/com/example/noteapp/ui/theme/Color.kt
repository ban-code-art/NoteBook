package com.example.noteapp.ui.theme

import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════
//  主题色预设 — 暖调编辑美学
// ═══════════════════════════════════════════
data class ThemeColors(
    val label: String,
    val lightPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val darkPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color
)

val ThemePresets = listOf(
    ThemeColors(
        label = "暖褐",
        lightPrimary = Color(0xFF5B4F47),
        lightPrimaryContainer = Color(0xFFEBE4DD),
        lightOnPrimaryContainer = Color(0xFF2C2420),
        darkPrimary = Color(0xFFC4B8AB),
        darkPrimaryContainer = Color(0xFF3D352F),
        darkOnPrimaryContainer = Color(0xFFEBE4DD)
    ),
    ThemeColors(
        label = "靛青",
        lightPrimary = Color(0xFF3D4F6B),
        lightPrimaryContainer = Color(0xFFDEE5F0),
        lightOnPrimaryContainer = Color(0xFF1A2433),
        darkPrimary = Color(0xFFA3B8D8),
        darkPrimaryContainer = Color(0xFF2A3547),
        darkOnPrimaryContainer = Color(0xFFDEE5F0)
    ),
    ThemeColors(
        label = "苔绿",
        lightPrimary = Color(0xFF4D6B5A),
        lightPrimaryContainer = Color(0xFFD9EBE1),
        lightOnPrimaryContainer = Color(0xFF1C2E23),
        darkPrimary = Color(0xFFA3CCB3),
        darkPrimaryContainer = Color(0xFF334A3C),
        darkOnPrimaryContainer = Color(0xFFD9EBE1)
    ),
    ThemeColors(
        label = "陶土",
        lightPrimary = Color(0xFF8B5042),
        lightPrimaryContainer = Color(0xFFF5E4DE),
        lightOnPrimaryContainer = Color(0xFF3D1D16),
        darkPrimary = Color(0xFFE0A99B),
        darkPrimaryContainer = Color(0xFF5E332A),
        darkOnPrimaryContainer = Color(0xFFF5E4DE)
    ),
    ThemeColors(
        label = "暖灰",
        lightPrimary = Color(0xFF6B5E53),
        lightPrimaryContainer = Color(0xFFEDE5DD),
        lightOnPrimaryContainer = Color(0xFF2C2420),
        darkPrimary = Color(0xFFC4B8AB),
        darkPrimaryContainer = Color(0xFF4A3F36),
        darkOnPrimaryContainer = Color(0xFFEDE5DD)
    ),
    ThemeColors(
        label = "玫瑰",
        lightPrimary = Color(0xFF8B5B6B),
        lightPrimaryContainer = Color(0xFFF0DDE5),
        lightOnPrimaryContainer = Color(0xFF361F28),
        darkPrimary = Color(0xFFE0B5C5),
        darkPrimaryContainer = Color(0xFF583643),
        darkOnPrimaryContainer = Color(0xFFF8E8F0)
    ),
    ThemeColors(
        label = "橙辉",
        lightPrimary = Color(0xFFB8762F),
        lightPrimaryContainer = Color(0xFFFFE8D0),
        lightOnPrimaryContainer = Color(0xFF3D2200),
        darkPrimary = Color(0xFFFFCC95),
        darkPrimaryContainer = Color(0xFF935B18),
        darkOnPrimaryContainer = Color(0xFFFFE8D0)
    ),
    ThemeColors(
        label = "青石",
        lightPrimary = Color(0xFF3F6B72),
        lightPrimaryContainer = Color(0xFFC4E8EF),
        lightOnPrimaryContainer = Color(0xFF002022),
        darkPrimary = Color(0xFFA8CCD2),
        darkPrimaryContainer = Color(0xFF255159),
        darkOnPrimaryContainer = Color(0xFFC4E8EF)
    ),
    ThemeColors(
        label = "深紫",
        lightPrimary = Color(0xFF6B5B8B),
        lightPrimaryContainer = Color(0xFFE5DDF0),
        lightOnPrimaryContainer = Color(0xFF281F38),
        darkPrimary = Color(0xFFC5B5E0),
        darkPrimaryContainer = Color(0xFF433658),
        darkOnPrimaryContainer = Color(0xFFF0E8F8)
    ),
    ThemeColors(
        label = "赤茶",
        lightPrimary = Color(0xFFA0563F),
        lightPrimaryContainer = Color(0xFFFFDDD4),
        lightOnPrimaryContainer = Color(0xFF3A1505),
        darkPrimary = Color(0xFFFFB5A0),
        darkPrimaryContainer = Color(0xFF7F3526),
        darkOnPrimaryContainer = Color(0xFFFFDDD4)
    ),
    ThemeColors(
        label = "自定义",
        lightPrimary = Color(0xFF5B4F47),  // 默认值，会被用户选择覆盖
        lightPrimaryContainer = Color(0xFFEBE4DD),
        lightOnPrimaryContainer = Color(0xFF2C2420),
        darkPrimary = Color(0xFFC4B8AB),
        darkPrimaryContainer = Color(0xFF3D352F),
        darkOnPrimaryContainer = Color(0xFFEBE4DD)
    )
)

fun ThemeColors.getPrimary(dark: Boolean) = if (dark) darkPrimary else lightPrimary
fun ThemeColors.getPrimaryContainer(dark: Boolean) = if (dark) darkPrimaryContainer else lightPrimaryContainer
fun ThemeColors.getOnPrimaryContainer(dark: Boolean) = if (dark) darkOnPrimaryContainer else lightOnPrimaryContainer

// ═══════════════════════════════════════════
//  浅色模式 — 暖调编辑色板
// ═══════════════════════════════════════════
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFF8B7E74)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightBackground = Color(0xFFFBF9F6)
val LightOnBackground = Color(0xFF2C2420)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF2C2420)
val LightSurfaceVariant = Color(0xFFF2EEE9)
val LightOnSurfaceVariant = Color(0xFF8B7E74)
val LightError = Color(0xFFC85A4A)
val LightOnError = Color(0xFFFFFFFF)
val LightOutline = Color(0xFFE8E3DD)

// ═══════════════════════════════════════════
//  深色模式 — 暖调暗色
// ═══════════════════════════════════════════
val DarkOnPrimary = Color(0xFF2C2420)
val DarkSecondary = Color(0xFFA99D94)
val DarkOnSecondary = Color(0xFF2C2420)
val DarkBackground = Color(0xFF1A1614)
val DarkOnBackground = Color(0xFFF4EDE6)
val DarkSurface = Color(0xFF2C2420)
val DarkOnSurface = Color(0xFFF4EDE6)
val DarkSurfaceVariant = Color(0xFF3D352F)
val DarkOnSurfaceVariant = Color(0xFFB8AEA4)
val DarkError = Color(0xFFE8A499)
val DarkOnError = Color(0xFF3D1D16)
val DarkOutline = Color(0xFF4A3F36)

// ═══════════════════════════════════════════
//  优先级色标
// ═══════════════════════════════════════════
val PriorityHigh = Color(0xFFC85A4A)
val PriorityMedium = Color(0xFFD4953A)
val PriorityLow = Color(0xFF6D9B7D)
