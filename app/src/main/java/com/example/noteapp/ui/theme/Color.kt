package com.example.noteapp.ui.theme

import androidx.compose.ui.graphics.Color

// ═══════════════════════════════════════════
//  主题色预设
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
        label = "默认",
        lightPrimary = Color(0xFF4F46E5),
        lightPrimaryContainer = Color(0xFFE0E7FF),
        lightOnPrimaryContainer = Color(0xFF1E1B4B),
        darkPrimary = Color(0xFFA5B4FC),
        darkPrimaryContainer = Color(0xFF3730A3),
        darkOnPrimaryContainer = Color(0xFFE0E7FF)
    ),
    ThemeColors(
        label = "海洋蓝",
        lightPrimary = Color(0xFF0284C7),
        lightPrimaryContainer = Color(0xFFE0F2FE),
        lightOnPrimaryContainer = Color(0xFF0C4A6E),
        darkPrimary = Color(0xFF38BDF8),
        darkPrimaryContainer = Color(0xFF075985),
        darkOnPrimaryContainer = Color(0xFFE0F2FE)
    ),
    ThemeColors(
        label = "森林绿",
        lightPrimary = Color(0xFF059669),
        lightPrimaryContainer = Color(0xFFD1FAE5),
        lightOnPrimaryContainer = Color(0xFF064E3B),
        darkPrimary = Color(0xFF34D399),
        darkPrimaryContainer = Color(0xFF065F46),
        darkOnPrimaryContainer = Color(0xFFD1FAE5)
    ),
    ThemeColors(
        label = "日落橙",
        lightPrimary = Color(0xFFEA580C),
        lightPrimaryContainer = Color(0xFFFFEDD5),
        lightOnPrimaryContainer = Color(0xFF7C2D12),
        darkPrimary = Color(0xFFFB923C),
        darkPrimaryContainer = Color(0xFF9A3412),
        darkOnPrimaryContainer = Color(0xFFFFEDD5)
    ),
    ThemeColors(
        label = "樱花粉",
        lightPrimary = Color(0xFFDB2777),
        lightPrimaryContainer = Color(0xFFFCE7F3),
        lightOnPrimaryContainer = Color(0xFF831843),
        darkPrimary = Color(0xFFF472B6),
        darkPrimaryContainer = Color(0xFF9D174D),
        darkOnPrimaryContainer = Color(0xFFFCE7F3)
    )
)

fun ThemeColors.getPrimary(dark: Boolean) = if (dark) darkPrimary else lightPrimary
fun ThemeColors.getPrimaryContainer(dark: Boolean) = if (dark) darkPrimaryContainer else lightPrimaryContainer
fun ThemeColors.getOnPrimaryContainer(dark: Boolean) = if (dark) darkOnPrimaryContainer else lightOnPrimaryContainer

// ═══════════════════════════════════════════
//  浅色模式基础色
// ═══════════════════════════════════════════
val LightOnPrimary = Color(0xFFFFFFFF)
val LightSecondary = Color(0xFF6B7280)
val LightOnSecondary = Color(0xFFFFFFFF)
val LightBackground = Color(0xFFF3F4F6)
val LightOnBackground = Color(0xFF111827)
val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF111827)
val LightSurfaceVariant = Color(0xFFE5E7EB)
val LightOnSurfaceVariant = Color(0xFF6B7280)
val LightError = Color(0xFFDC2626)
val LightOnError = Color(0xFFFFFFFF)
val LightOutline = Color(0xFFD1D5DB)

// ═══════════════════════════════════════════
//  深色模式基础色
// ═══════════════════════════════════════════
val DarkOnPrimary = Color(0xFF1E1B4B)
val DarkSecondary = Color(0xFF9CA3AF)
val DarkOnSecondary = Color(0xFF1F2937)
val DarkBackground = Color(0xFF09090B)
val DarkOnBackground = Color(0xFFF4F4F5)
val DarkSurface = Color(0xFF18181B)
val DarkOnSurface = Color(0xFFF4F4F5)
val DarkSurfaceVariant = Color(0xFF27272A)
val DarkOnSurfaceVariant = Color(0xFFA1A1AA)
val DarkError = Color(0xFFFCA5A5)
val DarkOnError = Color(0xFF450A0A)
val DarkOutline = Color(0xFF3F3F46)

// ═══════════════════════════════════════════
//  优先级色标
// ═══════════════════════════════════════════
val PriorityHigh = Color(0xFFEF4444)
val PriorityMedium = Color(0xFFF59E0B)
val PriorityLow = Color(0xFF10B981)
