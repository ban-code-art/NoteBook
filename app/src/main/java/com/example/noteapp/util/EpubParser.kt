package com.example.noteapp.util

import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.zip.ZipFile

data class EpubChapter(
    val title: String,
    val html: String,
    val index: Int
)

data class EpubData(
    val title: String,
    val chapters: List<EpubChapter>
)

object EpubParser {

    fun parse(filePath: String): EpubData? {
        return try {
            val zipFile = ZipFile(File(filePath))
            // 1. 解析 META-INF/container.xml，找到 opf 文件路径
            val opfPath = getOpfPath(zipFile) ?: return null
            // 2. 解析 opf 文件，获取元数据和章节列表
            parseOpf(zipFile, opfPath)
        } catch (e: Exception) {
            null
        }
    }

    private fun getOpfPath(zipFile: ZipFile): String? {
        return try {
            val entry = zipFile.getEntry("META-INF/container.xml") ?: return null
            val xml = zipFile.getInputStream(entry).readBytes()
            val parser = XmlPullParserFactory.newInstance().newPullParser()
            parser.setInput(ByteArrayInputStream(xml), "UTF-8")

            var opfPath: String? = null
            var eventType = parser.eventType
            while (eventType != XmlPullParser.END_DOCUMENT) {
                if (eventType == XmlPullParser.START_TAG && parser.name == "rootfile") {
                    opfPath = parser.getAttributeValue(null, "full-path")
                    break
                }
                eventType = parser.next()
            }
            opfPath
        } catch (e: Exception) {
            null
        }
    }

    private fun parseOpf(zipFile: ZipFile, opfPath: String): EpubData {
        val entry = zipFile.getEntry(opfPath) ?: return EpubData("", emptyList())
        val xml = zipFile.getInputStream(entry).readBytes()
        val parser = XmlPullParserFactory.newInstance().newPullParser()
        parser.setInput(ByteArrayInputStream(xml), "UTF-8")

        val basePath = opfPath.substringBeforeLast('/') + "/"
        var title = "未命名电子书"
        val manifest = mutableMapOf<String, String>() // id → href
        val spine = mutableListOf<String>()           // idref 顺序
        var currentTag = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    when (currentTag) {
                        "title" -> {
                            // dc:title — 直接跳转到文本
                        }
                        "item" -> {
                            val id = parser.getAttributeValue(null, "id") ?: ""
                            val href = parser.getAttributeValue(null, "href") ?: ""
                            if (id.isNotEmpty() && href.isNotEmpty()) manifest[id] = href
                        }
                        "itemref" -> {
                            val idref = parser.getAttributeValue(null, "idref") ?: ""
                            if (idref.isNotEmpty()) spine.add(idref)
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    if (currentTag == "title" && parser.text != null) {
                        title = parser.text.trim()
                    }
                }
                XmlPullParser.END_TAG -> {
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }

        // 读取章节内容
        val chapters = spine.mapIndexed { index, idref ->
            val href = manifest[idref] ?: return@mapIndexed EpubChapter("章节 ${index + 1}", "", index)
            val chapterPath = if (href.startsWith("/")) href.trimStart('/') else basePath + href
            val html = readChapterContent(zipFile, chapterPath)
            EpubChapter(
                title = html.extractTitle() ?: "章节 ${index + 1}",
                html = cleanupHtml(html),
                index = index
            )
        }

        return EpubData(title, chapters.ifEmpty {
            listOf(EpubChapter("内容", "暂无内容", 0))
        })
    }

    private fun readChapterContent(zipFile: ZipFile, path: String): String {
        return try {
            val entry = zipFile.getEntry(path)
                ?: zipFile.getEntry(path.substringAfter('/'))
                ?: return "<p>无法加载章节内容</p>"
            String(zipFile.getInputStream(entry).readBytes(), StandardCharsets.UTF_8)
        } catch (e: Exception) {
            "<p>章节加载失败: ${e.message}</p>"
        }
    }

    private fun String.extractTitle(): String? {
        val regex = Regex("<title[^>]*>(.*?)</title>", RegexOption.IGNORE_CASE)
        return regex.find(this)?.groupValues?.get(1)?.trim()
    }

    private fun cleanupHtml(html: String): String {
        return html
            .replace(Regex("(?s)<html[^>]*>.*?<body[^>]*>"), "<div>")
            .replace(Regex("(?s)</body>.*?</html>"), "</div>")
            .replace(Regex("<script[^>]*>.*?</script>", RegexOption.IGNORE_CASE), "")
            .replace(Regex("<style[^>]*>.*?</style>", RegexOption.IGNORE_CASE), "")
    }
}
