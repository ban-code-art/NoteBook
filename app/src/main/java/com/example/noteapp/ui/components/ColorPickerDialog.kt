package com.example.noteapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlin.math.*

@Composable
fun ColorPickerDialog(
    initialColor: Color,
    onDismiss: () -> Unit,
    onColorSelected: (Color) -> Unit
) {
    var selectedColor by remember { mutableStateOf(initialColor) }
    var hue by remember { mutableStateOf(rgbToHsv(initialColor)[0]) }
    var saturation by remember { mutableStateOf(rgbToHsv(initialColor)[1]) }
    var value by remember { mutableStateOf(rgbToHsv(initialColor)[2]) }

    var hexInput by remember {
        mutableStateOf(colorToHex(initialColor))
    }

    // 根据 HSV 更新颜色
    LaunchedEffect(hue, saturation, value) {
        selectedColor = hsvToColor(hue, saturation, value)
        hexInput = colorToHex(selectedColor)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.width(320.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "自定义颜色",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(20.dp))

                // 颜色预览
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(selectedColor)
                        .border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f), CircleShape)
                )

                Spacer(Modifier.height(20.dp))

                // 色相环
                HueWheel(
                    selectedHue = hue,
                    onHueChange = { hue = it },
                    modifier = Modifier.size(200.dp)
                )

                Spacer(Modifier.height(16.dp))

                // 饱和度滑块
                Text(
                    "饱和度",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                GradientSlider(
                    value = saturation,
                    onValueChange = { saturation = it },
                    startColor = Color.White,
                    endColor = hsvToColor(hue, 1f, value)
                )

                Spacer(Modifier.height(12.dp))

                // 明度滑块
                Text(
                    "明度",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                GradientSlider(
                    value = value,
                    onValueChange = { value = it },
                    startColor = Color.Black,
                    endColor = hsvToColor(hue, saturation, 1f)
                )

                Spacer(Modifier.height(16.dp))

                // 十六进制输入
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "HEX",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    BasicTextField(
                        value = hexInput,
                        onValueChange = { input ->
                            hexInput = input.take(7)
                            if (input.matches(Regex("^#[0-9A-Fa-f]{6}$"))) {
                                val color = hexToColor(input)
                                if (color != null) {
                                    val hsv = rgbToHsv(color)
                                    hue = hsv[0]
                                    saturation = hsv[1]
                                    value = hsv[2]
                                }
                            }
                        },
                        textStyle = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                MaterialTheme.colorScheme.surfaceVariant,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                // 按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            onColorSelected(selectedColor)
                            onDismiss()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("确定")
                    }
                }
            }
        }
    }
}

@Composable
private fun HueWheel(
    selectedHue: Float,
    onHueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = offset.x - center.x
                        val dy = offset.y - center.y
                        val angle = atan2(dy, dx)
                        val hue = ((angle * 180 / PI + 360) % 360).toFloat()
                        onHueChange(hue)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val dx = change.position.x - center.x
                        val dy = change.position.y - center.y
                        val angle = atan2(dy, dx)
                        val hue = ((angle * 180 / PI + 360) % 360).toFloat()
                        onHueChange(hue)
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f

            // 绘制色相环
            for (i in 0..360) {
                val angle = i * PI / 180
                val color = hsvToColor(i.toFloat(), 1f, 1f)
                drawArc(
                    color = color,
                    startAngle = i.toFloat() - 0.5f,
                    sweepAngle = 1f,
                    useCenter = false,
                    style = Stroke(width = radius * 0.3f)
                )
            }

            // 绘制选中指示器
            val selectedAngle = selectedHue * PI / 180
            val indicatorRadius = radius * 0.85f
            val indicatorX = center.x + indicatorRadius * cos(selectedAngle).toFloat()
            val indicatorY = center.y + indicatorRadius * sin(selectedAngle).toFloat()

            drawCircle(
                color = Color.White,
                radius = 12f,
                center = Offset(indicatorX, indicatorY),
                style = Stroke(width = 3f)
            )
        }
    }
}

@Composable
private fun GradientSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    startColor: Color,
    endColor: Color
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
    ) {
        val sliderWidthPx = with(LocalDensity.current) { (maxWidth - 20.dp).toPx() }
        val offsetX = with(LocalDensity.current) { (value * sliderWidthPx).toDp() }

        // 渐变背景
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(12.dp)
                .align(Alignment.Center)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(startColor, endColor)
                    )
                )
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                    RoundedCornerShape(6.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val newValue = (offset.x / size.width).coerceIn(0f, 1f)
                        onValueChange(newValue)
                    }
                }
                .pointerInput(Unit) {
                    detectDragGestures { change, _ ->
                        val newValue = (change.position.x / size.width).coerceIn(0f, 1f)
                        onValueChange(newValue)
                    }
                }
        )

        // 滑块指示器
        Box(
            modifier = Modifier
                .offset(x = offsetX, y = 0.dp)
                .size(20.dp)
                .align(Alignment.CenterStart)
                .clip(CircleShape)
                .background(Color.White)
                .border(2.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), CircleShape)
        )
    }
}

// ═══════════════════════════════════════════
//  颜色转换工具函数
// ═══════════════════════════════════════════

private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val hi = floor(h / 60.0).toInt() % 6
    val f = (h / 60.0f - floor(h / 60.0).toFloat())
    val p = v * (1 - s)
    val q = v * (1 - f * s)
    val t = v * (1 - (1 - f) * s)

    val rF: Float
    val gF: Float
    val bF: Float
    when (hi) {
        0 -> { rF = v; gF = t; bF = p }
        1 -> { rF = q; gF = v; bF = p }
        2 -> { rF = p; gF = v; bF = t }
        3 -> { rF = p; gF = q; bF = v }
        4 -> { rF = t; gF = p; bF = v }
        else -> { rF = v; gF = p; bF = q }
    }

    // Convert to 0-255 range for Int constructor
    val red = ((rF * 255f).toInt()).coerceAtLeast(0).coerceAtMost(255)
    val green = ((gF * 255f).toInt()).coerceAtLeast(0).coerceAtMost(255)
    val blue = ((bF * 255f).toInt()).coerceAtLeast(0).coerceAtMost(255)

    return Color(red, green, blue, 255)
}

private fun rgbToHsv(color: Color): FloatArray {
    val r = color.red
    val g = color.green
    val b = color.blue

    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min

    val h = when {
        delta == 0f -> 0f
        max == r -> 60 * (((g - b) / delta) % 6)
        max == g -> 60 * (((b - r) / delta) + 2)
        else -> 60 * (((r - g) / delta) + 4)
    }.let { if (it < 0) it + 360 else it }

    val s = if (max == 0f) 0f else delta / max
    val v = max

    return floatArrayOf(h, s, v)
}

private fun colorToHex(color: Color): String {
    val r = (color.red * 255).toInt()
    val g = (color.green * 255).toInt()
    val b = (color.blue * 255).toInt()
    return "#%02X%02X%02X".format(r, g, b)
}

private fun hexToColor(hex: String): Color? {
    return try {
        val cleanHex = hex.removePrefix("#")
        if (cleanHex.length == 6) {
            Color(
                android.graphics.Color.parseColor("#$cleanHex")
            )
        } else null
    } catch (e: Exception) {
        null
    }
}
