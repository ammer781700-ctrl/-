package com.example.data.document

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import java.util.zip.ZipInputStream

data class ExtractedDocument(
    val fileName: String,
    val extension: String,
    val text: String,
    val infoMessage: String
)

object DocumentExtractor {

    suspend fun extractFromUri(context: Context, uri: Uri): Result<ExtractedDocument> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fileName = resolveFileName(context, uri)
                val extension = fileName.substringAfterLast('.', "").lowercase()
                val mimeType = context.contentResolver.getType(uri).orEmpty().lowercase()

                when {
                    extension in listOf("txt", "md", "csv", "json", "log") || mimeType.startsWith("text/") -> {
                        val content = context.contentResolver.openInputStream(uri)?.use { readPlainText(it) }
                            ?: error("تعذّر فتح الملف النصي.")
                        ExtractedDocument(
                            fileName = fileName,
                            extension = extension.ifBlank { "txt" },
                            text = content.take(60_000),
                            infoMessage = "تم استيراد الملف النصي بنجاح (${countWords(content)} كلمة)."
                        )
                    }

                    extension == "docx" || mimeType.contains("wordprocessingml") -> {
                        val content = context.contentResolver.openInputStream(uri)?.use { readDocxText(it) }
                            ?: error("تعذّر قراءة ملف DOCX.")
                        if (content.isBlank()) {
                            ExtractedDocument(
                                fileName = fileName,
                                extension = "docx",
                                text = "",
                                infoMessage = "تم فتح ملف DOCX لكن لم يُعثر على نص مقروء داخله."
                            )
                        } else {
                            ExtractedDocument(
                                fileName = fileName,
                                extension = "docx",
                                text = content.take(60_000),
                                infoMessage = "تم استخراج نص مستند Word بنجاح (${countWords(content)} كلمة)."
                            )
                        }
                    }

                    extension == "pdf" || mimeType == "application/pdf" -> {
                        val pageCount = countPdfPages(context, uri)
                        val info = if (pageCount > 0) {
                            "تم التعرّف على ملف PDF من $pageCount صفحة. لاستخلاص نص عربي دقيق من ملفات PDF بدون خدمات سحابية، يُرجى لصق النص المراد تحليله أدناه."
                        } else {
                            "تم اختيار ملف PDF. يمكنك لصق النص المراد تحليله أدناه للحصول على نتائج منظمة."
                        }
                        ExtractedDocument(
                            fileName = fileName,
                            extension = "pdf",
                            text = "",
                            infoMessage = info
                        )
                    }

                    else -> {
                        val fallback = context.contentResolver.openInputStream(uri)?.use { readPlainText(it) }.orEmpty()
                        ExtractedDocument(
                            fileName = fileName,
                            extension = extension.ifBlank { "file" },
                            text = fallback.take(20_000),
                            infoMessage = "تم فتح الملف ($fileName). يدعم التطبيق ملفات TXT وDOCX وPDF."
                        )
                    }
                }
            }
        }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) return cursor.getString(idx) ?: "document"
                }
            }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "document"
    }

    private fun readPlainText(stream: InputStream): String {
        return BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
    }

    private fun readDocxText(stream: InputStream): String {
        val sb = StringBuilder()
        ZipInputStream(stream).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                if (entry.name == "word/document.xml") {
                    val parser = Xml.newPullParser()
                    parser.setInput(zis, "UTF-8")
                    var eventType = parser.eventType
                    var inTextNode = false
                    while (eventType != XmlPullParser.END_DOCUMENT) {
                        when (eventType) {
                            XmlPullParser.START_TAG -> {
                                if (parser.name == "t" || parser.name.endsWith(":t")) {
                                    inTextNode = true
                                }
                            }
                            XmlPullParser.TEXT -> {
                                if (inTextNode) sb.append(parser.text)
                            }
                            XmlPullParser.END_TAG -> {
                                if (parser.name == "t" || parser.name.endsWith(":t")) {
                                    inTextNode = false
                                } else if (parser.name == "p" || parser.name.endsWith(":p")) {
                                    sb.append("\n")
                                }
                            }
                        }
                        eventType = parser.next()
                    }
                    break
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }
        return sb.toString().trim()
    }

    private fun countPdfPages(context: Context, uri: Uri): Int {
        return runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer -> renderer.pageCount }
            } ?: 0
        }.getOrDefault(0)
    }

    fun countWords(text: String): Int =
        text.trim().split(Regex("\\s+")).count { it.isNotBlank() }
}
