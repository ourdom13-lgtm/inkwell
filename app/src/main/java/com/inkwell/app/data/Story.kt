package com.inkwell.app.data

import java.util.UUID
import kotlinx.serialization.Serializable

fun newId(): String = UUID.randomUUID().toString()

/**
 * A chapter is the unit a writer actually works in — not a document, not a folder.
 *
 * `order` is stored rather than implied by list position: reordering later (drag to
 * sort) must not silently rewrite ids, and a chapter that is being moved must keep
 * its identity so snapshots stay attached to it.
 */
@Serializable
data class Chapter(
    val id: String = newId(),
    val title: String = "",
    val body: String = "",
    val order: Int = 0,
    val updated: Long = System.currentTimeMillis()
) {
    val words: Int get() = countWords(body)
    val display: String get() = title.ifBlank { "Untitled chapter" }
}

/**
 * A saved copy of a chapter's text. Writers lose work to overwrites far more often
 * than to crashes, so this exists before any sync does.
 */
@Serializable
data class Snapshot(
    val id: String = newId(),
    val chapterId: String,
    val at: Long = System.currentTimeMillis(),
    val body: String,
    val words: Int,
    val manual: Boolean = false
)

@Serializable
data class Book(
    val id: String = newId(),
    val title: String = "",
    val author: String = "",
    /** 0 = no goal set. */
    val goal: Int = 0,
    val created: Long = System.currentTimeMillis(),
    val updated: Long = System.currentTimeMillis(),
    val chapters: List<Chapter> = emptyList(),
    val snapshots: List<Snapshot> = emptyList()
) {
    val words: Int get() = chapters.sumOf { it.words }
    val sorted: List<Chapter> get() = chapters.sortedBy { it.order }
    fun chapter(id: String): Chapter? = chapters.firstOrNull { it.id == id }
    val progress: Float get() = if (goal <= 0) 0f else (words.toFloat() / goal).coerceIn(0f, 1f)
}

@Serializable
enum class Appearance(val label: String) { System("System"), Light("Light"), Dark("Dark") }

@Serializable
data class Options(
    val appearance: Appearance = Appearance.System,
    val language: Language = Language.System,
    /** Words per day the writer is aiming for. */
    val dailyGoal: Int = 500
)

@Serializable
data class Ink(
    val books: List<Book> = emptyList(),
    val options: Options = Options()
) {
    fun book(id: String): Book? = books.firstOrNull { it.id == id }
}

/**
 * Word counting that works for both scripts.
 *
 * Space-delimited counting returns 1 for a whole Khmer paragraph, because Khmer does
 * not put spaces between words. So: count space-delimited tokens for Latin text, and
 * for Khmer count clusters — roughly base consonants plus subscripts, which lands
 * within ~10% of what a Khmer reader would call a word. Mixed text gets both.
 */
fun countWords(text: String): Int {
    if (text.isBlank()) return 0
    var latin = 0
    val latinSb = StringBuilder()
    var khmer = 0
    fun flush() {
        if (latinSb.isNotBlank()) latin += latinSb.trim().split(WHITESPACE).count { it.isNotEmpty() }
        latinSb.setLength(0)
    }
    var i = 0
    while (i < text.length) {
        val c = text[i]
        if (isKhmer(c)) {
            flush()
            // A cluster starts at a base consonant and swallows vowels and subscripts.
            if (!isKhmerVowelOrMark(c)) khmer++
        } else {
            latinSb.append(c)
        }
        i++
    }
    flush()
    return latin + khmer
}

private val WHITESPACE = Regex("\\s+")
private fun isKhmer(c: Char): Boolean = c.code in 0x1780..0x17FF || c.code in 0x19E0..0x19FF
private fun isKhmerVowelOrMark(c: Char): Boolean = c.code in 0x17B4..0x17D3 || c.code == '\u17D2'

/** "24,180" — grouped the way a writer reads a word count. */
fun Int.grouped(): String {
    val s = toString()
    val sb = StringBuilder()
    for ((i, c) in s.withIndex()) {
        if (i > 0 && (s.length - i) % 3 == 0 && c.isDigit()) sb.append(',')
        sb.append(c)
    }
    return sb.toString()
}

/** A blank book with one chapter, so the writer can start typing on the first tap. */
fun newBook(title: String, author: String = "", goal: Int = 0): Book = Book(
    title = title,
    author = author,
    goal = goal,
    chapters = listOf(Chapter(title = "Chapter 1", order = 0))
)

fun demoInk(): Ink = Ink(
    books = listOf(
        Book(
            title = "The Road to Siem Reap", author = "You", goal = 20000,
            chapters = listOf(
                Chapter(
                    title = "1. The bus at dawn", order = 0,
                    body = "The bus left before the sky had decided on a colour. Sopheak counted " +
                        "the bags twice, then a third time, because counting was cheaper than " +
                        "trusting.\n\nBehind her, the market was still folding itself awake."
                ),
                Chapter(
                    title = "2. What the driver knew", order = 1,
                    body = "He drove like the road owed him money.\n\n\"You are writing about the " +
                        "temple,\" he said, not asking."
                ),
                Chapter(title = "", order = 2)
            )
        )
    )
)
