package com.inkwell.app

import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.countWords
import com.inkwell.app.data.grouped
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The word count is the number a writer checks constantly, so it gets tests.
 * The Khmer cases are the ones that matter: a naive space split reports one word
 * for an entire Khmer paragraph.
 */
class CountingTest {

    @Test
    fun latinCountsBySpace() {
        assertEquals(0, countWords(""))
        assertEquals(0, countWords("   "))
        assertEquals(5, countWords("The bus left before dawn."))
        assertEquals(2, countWords("one\ntwo"))
    }

    @Test
    fun khmerCountsByClusterNotBySpace() {
        // សួ = consonant + vowel (1), ស្តី = base + coeng + base + vowel (2)
        assertEquals(3, countWords("សួស្តី"))
        // a whole sentence with no spaces must not be 1
        assertEquals(true, countWords("កំណត់ត្រារបស់អ្នកគួរតែស្អាត") > 5)
    }

    @Test
    fun mixedScriptsAddUp() {
        assertEquals(5, countWords("Hello សួស្តី world"))
    }

    @Test
    fun chapterWordCountUsesTheSameCounter() {
        assertEquals(5, Chapter(title = "x", body = "The bus left before dawn.").words)
    }

    @Test
    fun thousandsAreGrouped() {
        assertEquals("0", 0.grouped())
        assertEquals("999", 999.grouped())
        assertEquals("1,000", 1000.grouped())
        assertEquals("24,180", 24180.grouped())
    }

    @Test
    fun frontPageNumbersRoundUpAndPointAtTheLastChapter() {
        val early = Chapter(title = "One", body = "a b c", updated = 1_000L)
        val late = Chapter(title = "Two", body = "d e f", updated = 5_000L)
        val book = Book(title = "T", chapters = listOf(early, late))
        assertEquals("Two", book.lastTouched?.title)
        // six words is not zero minutes
        assertEquals(1, book.readingMinutes)
        // 480 words at 240 a minute is exactly two
        val page = Book(title = "P", chapters = listOf(Chapter(body = (1..480).joinToString(" "))))
        assertEquals(2, page.readingMinutes)
    }
}
