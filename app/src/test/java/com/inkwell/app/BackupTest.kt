package com.inkwell.app

import com.inkwell.app.data.Backup
import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Ink
import com.inkwell.app.data.LineSpacing
import com.inkwell.app.data.Options
import com.inkwell.app.data.RelKind
import com.inkwell.app.data.Relation
import com.inkwell.app.data.SnapshotCadence
import com.inkwell.app.data.TextScale
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Settings and backups are the two places where being wrong costs a writer real work.
 * The backup round trip is the one that matters most: a restore that silently drops a
 * field turns "I have a backup" into a lie.
 */
class BackupTest {

    private fun library() = Ink(
        books = listOf(
            Book(
                title = "The Road to Siem Reap",
                chapters = listOf(
                    Chapter(title = "1. Dawn", body = "The bus left early. សួស្តី"),
                    Chapter(title = "2. Dusk", body = "He drove.", tension = 4)
                ),
                relations = listOf(Relation(fromId = "a", toId = "b", kind = RelKind.Parent))
            )
        )
    )

    @Test
    fun aBackupComesBackWithEverythingInIt() {
        val original = library()
        val restored = Backup.decode(Backup.encode(original))
        assertNotNull(restored)
        assertEquals(original.books.size, restored!!.books.size)
        val book = restored.books.first()
        assertEquals("The Road to Siem Reap", book.title)
        assertEquals(2, book.chapters.size)
        assertEquals("The bus left early. សួស្តី", book.chapters[0].body)
        assertEquals(4, book.chapters[1].tension)
        assertEquals(RelKind.Parent, book.relations.single().kind)
    }

    @Test
    fun settingsSurviveTheRoundTrip() {
        val original = Ink(
            options = Options(
                textScale = TextScale.Larger,
                lineSpacing = LineSpacing.Airy,
                snapshots = SnapshotCadence.Off,
                keepAwake = false
            )
        )
        val restored = Backup.decode(Backup.encode(original))!!
        assertEquals(TextScale.Larger, restored.options.textScale)
        assertEquals(LineSpacing.Airy, restored.options.lineSpacing)
        assertEquals(SnapshotCadence.Off, restored.options.snapshots)
        assertEquals(false, restored.options.keepAwake)
    }

    @Test
    fun somethingThatIsNotABackupIsRefusedNotGuessed() {
        assertNull(Backup.decode("not json at all"))
        assertNull(Backup.decode("""{"books": "this should be a list"}"""))
        assertNull(Backup.decode(""))
    }

    @Test
    fun unknownFieldsFromANewerVersionDoNotBreakTheRestore() {
        // a backup written after a future release must still open on this one
        val text = Backup.encode(library()).replaceFirst("{", """{"somethingNew": 42,""")
        val restored = Backup.decode(text)
        assertNotNull(restored)
        assertEquals(1, restored!!.books.size)
    }

    @Test
    fun theSummarySaysWhatTheWriterHas() {
        // four English words plus the Khmer cluster (three words, not one) in chapter
        // one, and two in chapter two
        assertEquals("1 book · 2 chapters · 9 words", Backup.summarise(library()))
        assertTrue(Backup.summarise(Ink()).startsWith("0 books"))
    }

    @Test
    fun theManuscriptSizeFollowsBothSettings() {
        val tight = Options(textScale = TextScale.Default, lineSpacing = LineSpacing.Tight)
        val airy = Options(textScale = TextScale.Default, lineSpacing = LineSpacing.Airy)
        assertEquals(26, tight.manuscriptSize)
        assertTrue(airy.manuscriptLineHeight > tight.manuscriptLineHeight)
        assertEquals(0L, Options(snapshots = SnapshotCadence.Off).snapshotIntervalMs)
        assertEquals(600_000L, Options(snapshots = SnapshotCadence.Ten).snapshotIntervalMs)
    }
}
