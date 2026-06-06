package com.example.noteapp.ui.note

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownRenderer(
    markdown: String,
    modifier: Modifier = Modifier
) {
    val lines = markdown.split("\n")
    var inCodeBlock = false
    val codeBlockLines = mutableListOf<String>()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(4.dp)
    ) {
        lines.forEachIndexed { index, rawLine ->
            val line = rawLine.trimEnd()

            // 代码块
            if (line.startsWith("```")) {
                if (inCodeBlock) {
                    // 结束代码块
                    if (codeBlockLines.isNotEmpty()) {
                        CodeBlock(codeBlockLines.joinToString("\n"))
                        codeBlockLines.clear()
                        Spacer(Modifier.height(8.dp))
                    }
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                }
                return@forEachIndexed
            }

            if (inCodeBlock) {
                codeBlockLines.add(rawLine)
                return@forEachIndexed
            }

            // 空行
            if (line.isBlank()) {
                Spacer(Modifier.height(8.dp))
                return@forEachIndexed
            }

            // 标题
            when {
                line.startsWith("# ") -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = parseInlineFormatting(line.removePrefix("# ")),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold, fontSize = 22.sp
                        )
                    )
                    Spacer(Modifier.height(8.dp))
                }
                line.startsWith("## ") -> {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = parseInlineFormatting(line.removePrefix("## ")),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(Modifier.height(6.dp))
                }
                // 引用
                line.startsWith("> ") -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(32.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = parseInlineFormatting(line.removePrefix("> ")),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                }
                // 无序列表
                line.startsWith("- ") || line.startsWith("* ") -> {
                    val content = line.removePrefix("- ").removePrefix("* ")
                    Row {
                        Text("•  ", color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = parseInlineFormatting(content),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
                // 有序列表
                Regex("""^\d+\.\s""").find(line) != null -> {
                    val match = Regex("""^\d+\.\s""").find(line)!!
                    val prefix = match.value
                    val content = line.substring(match.range.last + 1)
                    Row {
                        Text(prefix, color = MaterialTheme.colorScheme.primary)
                        Text(
                            text = parseInlineFormatting(content),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                }
                // 分割线
                line.matches(Regex("""^-{3,}$""")) || line.matches(Regex("""^\*{3,}$""")) -> {
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Spacer(Modifier.height(8.dp))
                }
                // 普通段落
                else -> {
                    Text(
                        text = parseInlineFormatting(line),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(2.dp))
                }
            }
        }

        // 未闭合的代码块
        if (inCodeBlock && codeBlockLines.isNotEmpty()) {
            CodeBlock(codeBlockLines.joinToString("\n"))
        }
    }
}

// ── 代码块 ──
@Composable
private fun CodeBlock(code: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                RoundedCornerShape(8.dp)
            )
            .padding(12.dp)
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ── 行内格式解析 ──
@Composable
private fun parseInlineFormatting(text: String): androidx.compose.ui.text.AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            when {
                // **加粗**
                text.startsWith("**", i) -> {
                    val end = text.indexOf("**", i + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(text.substring(i + 2, end))
                        }
                        i = end + 2
                    } else { append(text[i]); i++ }
                }
                // *斜体*
                text.startsWith("*", i) && !text.startsWith("**", i) -> {
                    val end = text.indexOf("*", i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else { append(text[i]); i++ }
                }
                // `行内代码`
                text.startsWith("`", i) -> {
                    val end = text.indexOf("`", i + 1)
                    if (end != -1) {
                        withStyle(SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = Color.Gray.copy(alpha = 0.15f)
                        )) {
                            append(text.substring(i + 1, end))
                        }
                        i = end + 1
                    } else { append(text[i]); i++ }
                }
                // [链接](url)
                text.startsWith("[", i) -> {
                    val closeBracket = text.indexOf("](", i + 1)
                    val closeParen = if (closeBracket != -1) text.indexOf(")", closeBracket + 2) else -1
                    if (closeBracket != -1 && closeParen != -1) {
                        val linkText = text.substring(i + 1, closeBracket)
                        val url = text.substring(closeBracket + 2, closeParen)
                        val primaryColor = MaterialTheme.colorScheme.primary
                        withStyle(SpanStyle(
                            color = primaryColor,
                            textDecoration = TextDecoration.Underline
                        )) {
                            append(linkText)
                        }
                        i = closeParen + 1
                    } else { append(text[i]); i++ }
                }
                else -> { append(text[i]); i++ }
            }
        }
    }
}

/** 去除 Markdown 标记，用于列表摘要 */
fun stripMarkdown(markdown: String): String {
    return markdown
        .replace(Regex("""\[image:.*?]"""), "")  // 去掉图片标记
        .replace(Regex("""#{1,6}\s"""), "")       // 去掉标题标记
        .replace(Regex("""\*{1,2}(.*?)\*{1,2}"""), "$1")  // 去掉加粗/斜体
        .replace(Regex("""`{1,3}.*?`{1,3}"""), "")        // 去掉代码
        .replace(Regex("""\[(.*?)]\(.*?\)"""), "$1")       // 链接保留文字
        .replace(Regex("""^[>-]\s"""), "")        // 去掉引用/列表标记
        .replace(Regex("""-{3,}"""), "")           // 去掉分割线
        .replace(Regex("""\n{2,}"""), " ")         // 多个换行变空格
        .trim()
        .take(100)
}
