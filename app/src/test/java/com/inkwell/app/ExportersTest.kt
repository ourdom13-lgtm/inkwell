package com.inkwell.app

import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Exporters
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The exporters write the file formats by hand, so the tests unzip what they produce
 * and check the parts a reader actually requires. A malformed EPUB is rejected by
 * e-readers with no useful error, which is exactly the bug a test should catch.
 */
class ExportersTest {

    private val book = Book(
        title = "The Road & the River",
        author = "Sopheak",
        chapters = listOf(
            Chapter(title = "1. Dawn", body = "The bus left early.\n\nBehind her, the market woke."),
            Chapter(title = "2. Dusk", body = "He drove like the road owed him money.")
        )
    )

    private fun entries(bytes: ByteArray): List<Pair<String, ByteArray>> {
        val out = mutableListOf<Pair<String, ByteArray>>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                out += entry.name to zip.readBytes()
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return out
    }

    @Test
    fun epubHasTheMandatoryFirstEntryUncompressed() {
        val parts = entries(Exporters.epub(book))
        assertEquals("mimetype", parts.first().first)
        assertEquals("application/epub+zip", String(parts.first().second))
        // readers reject the file if the mimetype entry was deflated
        ZipInputStream(ByteArrayInputStream(Exporters.epub(book))).use { zip ->
            val first = zip.nextEntry
            assertEquals(0, first.method)   // ZipEntry.STORED
        }
    }

    @Test
    fun epubContainsOneDocumentPerChapterInOrder() {
        val parts = entries(Exporters.epub(book))
        val names = parts.map { it.first }
        assertTrue(names.contains("META-INF/container.xml"))
        assertTrue(names.contains("OEBPS/content.opf"))
        assertTrue(names.contains("OEBPS/nav.xhtml"))
        assertTrue(names.contains("OEBPS/chapter-1.xhtml"))
        assertTrue(names.contains("OEBPS/chapter-2.xhtml"))
        val opf = parts.first { it.first == "OEBPS/content.opf" }.second.decodeToString()
        assertEquals(2, Regex("<itemref").findAll(opf).count())
        // XML escaping: an ampersand in the title must not break the package document
        assertTrue(opf.contains("The Road &amp; the River"))
    }

    @Test
    fun docxHasThePartsWordRequires() {
        val parts = entries(Exporters.docx(book))
        val names = parts.map { it.first }
        assertTrue(names.contains("[Content_Types].xml"))
        assertTrue(names.contains("_rels/.rels"))
        assertTrue(names.contains("word/document.xml"))
        val doc = parts.first { it.first == "word/document.xml" }.second.decodeToString()
        assertTrue(doc.contains("The Road &amp; the River"))
        assertTrue(doc.contains("1. Dawn"))
        assertTrue(doc.contains("Behind her, the market woke."))
        // title + author + 2 headings + (2 paragraphs + 1 paragraph): blank lines
        // separate paragraphs rather than becoming empty ones
        assertEquals(7, Regex("<w:p>").findAll(doc).count())
    }
}
