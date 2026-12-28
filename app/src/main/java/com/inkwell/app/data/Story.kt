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
enum class Status(val label: String) { Draft("Draft"), Revised("Revised"), Done("Done") }

@Serializable
data class Chapter(
    val id: String = newId(),
    val title: String = "",
    val body: String = "",
    /** One line of what happens here — the outline is built from these. */
    val synopsis: String = "",
    val status: Status = Status.Draft,
    /** 1 calm … 5 peak. 0 means the writer has not set it. Drawn as the plot arc. */
    val tension: Int = 0,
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

/**
 * A person in the manuscript. Deliberately not a wiki: name, role, one line you can
 * read while writing, and somewhere to keep longer notes.
 */
@Serializable
data class Character(
    val id: String = newId(),
    val name: String = "",
    val role: String = "",
    val summary: String = "",
    val notes: String = "",
    /** 0 none, 1 sun, 2 heart — colour-coding with the colours we already own. */
    val tint: Int = 0,
    /** A walk-on: named so the prose stays consistent, not someone the book follows. */
    val minor: Boolean = false
)

@Serializable
data class Place(
    val id: String = newId(),
    val name: String = "",
    val summary: String = "",
    val notes: String = "",
    val tint: Int = 0,
    /** Position on the book's own map, 0..1 across and down. Negative means unplaced. */
    val x: Float = -1f,
    val y: Float = -1f
)

/** An object the story turns on: the ring, the letter, the knife in the drawer. */
@Serializable
data class Prop(
    val id: String = newId(),
    val name: String = "",
    val summary: String = "",
    val notes: String = "",
    val tint: Int = 0
)

/** What the book is arguing. Name is the idea, statement is how the story makes it. */
@Serializable
data class Theme(
    val id: String = newId(),
    val name: String = "",
    val statement: String = "",
    val notes: String = ""
)

/** One thing that happens, in story order. Optionally pinned to a chapter. */
@Serializable
data class Event(
    val id: String = newId(),
    val title: String = "",
    /** Free text, because fiction time is not a date: "Day three, before dawn". */
    val whenLabel: String = "",
    val summary: String = "",
    val chapterId: String = "",
    val order: Int = 0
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
    val snapshots: List<Snapshot> = emptyList(),
    val characters: List<Character> = emptyList(),
    val places: List<Place> = emptyList(),
    val props: List<Prop> = emptyList(),
    val relations: List<Relation> = emptyList(),
    val themes: List<Theme> = emptyList(),
    val events: List<Event> = emptyList(),
    /** What the whole book is about, in the writer's own words. */
    val synopsis: String = ""
) {
    val words: Int get() = chapters.sumOf { it.words }
    val sorted: List<Chapter> get() = chapters.sortedBy { it.order }
    fun chapter(id: String): Chapter? = chapters.firstOrNull { it.id == id }
    val done: Int get() = chapters.count { it.status == Status.Done }

    /** The chapter the writer touched last — the one "continue" should open. */
    val lastTouched: Chapter? get() = chapters.maxByOrNull { it.updated }

    /** Silent reading of 240 words a minute, rounded up, in minutes. */
    val readingMinutes: Int get() = ((words + 239) / 240)

    val cast: List<Character> get() = characters.filterNot { it.minor }
    val extras: List<Character> get() = characters.filter { it.minor }
    val sortedEvents: List<Event> get() = events.sortedBy { it.order }

    /**
     * Places with a position, giving anything the writer has not placed yet a spot on
     * a ring, so the map is never an empty grid when there is something to show.
     */
    val placedPlaces: List<Place>
        get() = places.mapIndexed { index, place ->
            if (place.x >= 0f && place.y >= 0f) place
            else {
                val angle = (index.toFloat() / places.size.coerceAtLeast(1)) * 2f * Math.PI.toFloat()
                place.copy(
                    x = 0.5f + kotlin.math.cos(angle) * 0.3f,
                    y = 0.5f + kotlin.math.sin(angle) * 0.3f
                )
            }
        }

    /** The plot arc, in reading order. Unset tension sits at three: not a claim, a gap. */
    val plotArc: List<Int> get() = sorted.map { if (it.tension == 0) 3 else it.tension }
    val progress: Float get() = if (goal <= 0) 0f else (words.toFloat() / goal).coerceIn(0f, 1f)
}

@Serializable
enum class Appearance(val label: String) { System("System"), Light("Light"), Dark("Dark") }

@Serializable
enum class TextScale(val label: String, val size: Int) {
    Small("Small", 22), Default("Default", 26), Large("Large", 29), Larger("Larger", 32)
}

@Serializable
enum class LineSpacing(val label: String, val ratio: Float) {
    Tight("Tight", 1.24f), Normal("Normal", 1.38f), Airy("Airy", 1.62f)
}

@Serializable
enum class SnapshotCadence(val label: String, val minutes: Int) {
    Off("Off", 0), Ten("10 min", 10), Thirty("30 min", 30), Sixty("60 min", 60)
}

@Serializable
enum class MotionPref(val label: String) { System("System"), Full("Always"), Reduced("Reduced") }

@Serializable
data class Options(
    val appearance: Appearance = Appearance.System,
    val language: Language = Language.System,
    /** Words per day the writer is aiming for. */
    val dailyGoal: Int = 500,
    // --- the page
    val textScale: TextScale = TextScale.Default,
    val lineSpacing: LineSpacing = LineSpacing.Normal,
    // --- behaviour
    val snapshots: SnapshotCadence = SnapshotCadence.Ten,
    val keepAwake: Boolean = true,
    val hideChromeOnType: Boolean = false,
    val motion: MotionPref = MotionPref.System
) {
    /** The manuscript size, and the line height that goes with it. */
    val manuscriptSize: Int get() = textScale.size
    val manuscriptLineHeight: Int get() = (textScale.size * lineSpacing.ratio).toInt()
    val snapshotIntervalMs: Long get() = snapshots.minutes * 60_000L
}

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
private fun isKhmerVowelOrMark(c: Char): Boolean = c.code in 0x17B4..0x17D3 || c == '\u17D2'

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
                Chapter(
                    title = "", order = 2, synopsis = "Sopheak arrives, and the temple is not what she expected.",
                    status = Status.Draft
                )
            ),
            synopsis = "A flower seller takes a borrowed bus to Angkor and comes back " +
                "with a story her mother will not believe.",
            characters = listOf(
                Character(
                    name = "Sopheak", role = "Protagonist",
                    summary = "Thirty-one, runs her mother's flower shop. Counts things when she is afraid."
                ),
                Character(
                    name = "The driver", role = "Guide",
                    summary = "Never gives his name. Knows the road and the temple's real history."
                )
            ),
            props = listOf(
                Prop(
                    name = "Her mother's key", tint = 1,
                    summary = "Opens the shop, and nothing else. She keeps testing that."
                )
            ),
            themes = listOf(
                Theme(
                    name = "Inheritance", statement = "What a mother hands down is not always wanted."
                )
            ),
            events = listOf(
                Event(title = "The bus leaves", whenLabel = "Day one, before dawn", order = 0,
                    summary = "Sopheak leaves without telling anyone."),
                Event(title = "The driver tells the wrong story", whenLabel = "Day one, noon", order = 1,
                    summary = "First lie, and the one the ending turns on.")
            ),
            places = listOf(
                Place(name = "The night market", summary = "Where the story opens, before dawn.",
                    x = 0.24f, y = 0.3f),
                Place(name = "Angkor", summary = "Arrived at with wrong expectations; the turning point.",
                    x = 0.66f, y = 0.62f)
            )
        )
    )
)
