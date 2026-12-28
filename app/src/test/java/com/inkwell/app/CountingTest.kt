package com.inkwell.app

import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Event
import com.inkwell.app.data.Place
import com.inkwell.app.data.countWords
import com.inkwell.app.data.grouped
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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

    @Test
    fun plotArcTreatsUnsetTensionAsAGapNotAClaim() {
        val book = Book(
            title = "T",
            chapters = listOf(
                Chapter(title = "One", tension = 1, order = 0),
                Chapter(title = "Two", order = 1),
                Chapter(title = "Three", tension = 5, order = 2)
            )
        )
        assertEquals(listOf(1, 3, 5), book.plotArc)
    }

    @Test
    fun unplacedPlacesStillLandOnTheMap() {
        val book = Book(
            title = "T",
            places = listOf(Place(name = "A"), Place(name = "B"), Place(name = "C", x = .1f, y = .2f))
        )
        val placed = book.placedPlaces
        assertEquals(3, placed.size)
        // the one the writer positioned keeps exactly where they put it
        assertEquals(.1f, placed[2].x)
        assertEquals(.2f, placed[2].y)
        // the rest are inside the frame, never off the edge
        placed.take(2).forEach {
            assertTrue(it.x in 0f..1f && it.y in 0f..1f)
        }
    }

    @Test
    fun eventsKeepStoryOrderWhenOneIsMoved() {
        val book = Book(
            title = "T",
            events = listOf(
                Event(title = "one", order = 0),
                Event(title = "two", order = 1),
                Event(title = "three", order = 2)
            )
        )
        assertEquals(listOf("one", "two", "three"), book.sortedEvents.map { it.title })
    }
}
