package com.inkwell.app.data

import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Real manuscript formats, written directly.
 *
 * .docx and .epub are both zip files of XML, and both are what the outside world
 * asks a writer for: an editor wants .docx, an e-reader wants .epub. Pulling in a
 * library for either would be more code than writing the XML, and this way the
 * output is inspectable.
 */
object Exporters {

    // ------------------------------------------------------------------ DOCX

    /**
     * A Word document with a title page, one heading per chapter and the prose as
     * normal paragraphs. Blank-line separated blocks become paragraphs, which is what
     * a writer's draft already means.
     */
    fun docx(book: Book): ByteArray {
        val body = StringBuilder()
        body.append(para(book.title.ifBlank { "Untitled" }, style = "Title"))
        if (book.author.isNotBlank()) body.append(para(book.author, style = "Subtitle"))
        book.sorted.forEach { chapter ->
            body.append(para(chapter.title.ifBlank { "Untitled chapter" }, style = "Heading1"))
            paragraphsOf(chapter.body).forEach { body.append(para(it)) }
        }
        val document = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:body>$body<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1440" w:right="1440" w:bottom="1440" w:left="1440"/></w:sectPr></w:body>
</w:document>"""
        val styles = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:styles xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
<w:style w:type="paragraph" w:styleId="Title"><w:name w:val="Title"/><w:rPr><w:b/><w:sz w:val="56"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Subtitle"><w:name w:val="Subtitle"/><w:rPr><w:i/><w:sz w:val="26"/></w:rPr></w:style>
<w:style w:type="paragraph" w:styleId="Heading1"><w:name w:val="heading 1"/><w:rPr><w:b/><w:sz w:val="36"/></w:rPr></w:style>
</w:styles>"""
        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
<Override PartName="/word/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.styles+xml"/>
</Types>"""
        val rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""
        return zip(
            listOf(
                "[Content_Types].xml" to contentTypes.toByteArray(),
                "_rels/.rels" to rels.toByteArray(),
                "word/document.xml" to document.toByteArray(),
                "word/styles.xml" to styles.toByteArray()
            )
        )
    }

    private fun para(text: String, style: String? = null): String {
        val pPr = if (style != null) """<w:pPr><w:pStyle w:val="$style"/></w:pPr>""" else ""
        val run = if (text.isEmpty()) "" else
            """<w:r><w:t xml:space="preserve">${esc(text)}</w:t></w:r>"""
        return "<w:p>$pPr$run</w:p>"
    }

    // ------------------------------------------------------------------ EPUB

    /**
     * EPUB 3. The mimetype entry must be first and stored uncompressed, or readers
     * refuse the file — the one part of this format that bites.
     */
    fun epub(book: Book): ByteArray {
        val title = book.title.ifBlank { "Untitled" }
        val chapters = book.sorted.ifEmpty { listOf(Chapter(title = "Chapter 1")) }

        val container = """<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
<rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles>
</container>"""

        val manifest = chapters.mapIndexed { i, _ ->
            """<item id="c${i + 1}" href="chapter-${i + 1}.xhtml" media-type="application/xhtml+xml"/>"""
        }.joinToString("")
        val spine = chapters.indices.joinToString("") { i -> """<itemref idref="c${i + 1}"/>""" }
        val navItems = chapters.mapIndexed { i, c ->
            """<li><a href="chapter-${i + 1}.xhtml">${esc(c.title.ifBlank { "Chapter ${i + 1}" })}</a></li>"""
        }.joinToString("")

        val opf = """<?xml version="1.0" encoding="UTF-8"?>
<package xmlns="http://www.idpf.org/2007/opf" version="3.0" unique-identifier="bookid">
<metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
<dc:identifier id="bookid">urn:uuid:${book.id}</dc:identifier>
<dc:title>${esc(title)}</dc:title>
<dc:language>${if (Lang.khmer()) "km" else "en"}</dc:language>
${if (book.author.isNotBlank()) "<dc:creator>${esc(book.author)}</dc:creator>" else ""}
<meta property="dcterms:modified">${java.time.Instant.now().toString().substringBefore('.')}Z</meta>
</metadata>
<manifest>
<item id="nav" href="nav.xhtml" media-type="application/xhtml+xml" properties="nav"/>
<item id="css" href="style.css" media-type="text/css"/>
$manifest
</manifest>
<spine>$spine</spine>
</package>"""

        val nav = """<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml" xmlns:epub="http://www.idpf.org/2007/ops">
<head><title>${esc(title)}</title></head>
<body><nav epub:type="toc"><h1>${esc(title)}</h1><ol>$navItems</ol></nav></body></html>"""

        val css = """body{font-family:serif;line-height:1.6;margin:5%}h1{font-size:1.4em;margin:1.2em 0 .8em}p{margin:0 0 .9em;text-indent:1.4em}p:first-of-type{text-indent:0}"""

        val chapterFiles = chapters.mapIndexed { i, c ->
            val paras = paragraphsOf(c.body).joinToString("") { "<p>${esc(it)}</p>" }
            "OEBPS/chapter-${i + 1}.xhtml" to ("""<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml"><head><title>${esc(c.title)}</title>
<link rel="stylesheet" type="text/css" href="style.css"/></head>
<body><h1>${esc(c.title.ifBlank { "Chapter ${i + 1}" })}</h1>$paras</body></html>""").toByteArray()
        }

        return zip(
            listOf("mimetype" to "application/epub+zip".toByteArray()) +
                listOf(
                    "META-INF/container.xml" to container.toByteArray(),
                    "OEBPS/content.opf" to opf.toByteArray(),
                    "OEBPS/nav.xhtml" to nav.toByteArray(),
                    "OEBPS/style.css" to css.toByteArray()
                ) + chapterFiles,
            storedFirst = true
        )
    }

    // ------------------------------------------------------------- plumbing

    private fun paragraphsOf(text: String): List<String> =
        text.split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.isNotEmpty() }

    private fun zip(entries: List<Pair<String, ByteArray>>, storedFirst: Boolean = false): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            entries.forEachIndexed { index, (name, bytes) ->
                val entry = ZipEntry(name)
                if (storedFirst && index == 0) {
                    val crc = CRC32().apply { update(bytes) }
                    entry.method = ZipEntry.STORED
                    entry.size = bytes.size.toLong()
                    entry.compressedSize = bytes.size.toLong()
                    entry.crc = crc.value
                }
                zip.putNextEntry(entry)
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun esc(text: String): String = text
        .replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;")
}
