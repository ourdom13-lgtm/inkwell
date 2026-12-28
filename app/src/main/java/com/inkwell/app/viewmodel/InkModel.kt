package com.inkwell.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.inkwell.app.data.Book
import com.inkwell.app.data.Character
import com.inkwell.app.data.Event
import com.inkwell.app.data.Prop
import com.inkwell.app.data.Relation
import com.inkwell.app.data.Theme
import com.inkwell.app.data.Place
import com.inkwell.app.data.Status
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Ink
import com.inkwell.app.data.Options
import com.inkwell.app.data.Snapshot
import com.inkwell.app.data.countWords
import com.inkwell.app.data.demoInk
import com.inkwell.app.data.newBook
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

/**
 * All of the writer's data, in one JSON file next to the app.
 *
 * No database, no account, no network. A manuscript is a handful of megabytes of
 * text at most, so a single file that can be copied off the device by hand is worth
 * more to a writer than a schema. Every write goes through [update], which debounces
 * and writes atomically (temp file + rename) so a kill mid-save cannot truncate a
 * book.
 */
class InkModel(app: Application) : AndroidViewModel(app) {

    private val file = File(app.filesDir, "inkwell.json")
    private val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val writeLock = Mutex()
    private var saveJob: Job? = null

    private val _ink = MutableStateFlow(Ink())
    val ink: StateFlow<Ink> = _ink.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    /** True while there are unsaved keystrokes; the editor shows "Saving…". */
    private val _dirty = MutableStateFlow(false)
    val dirty: StateFlow<Boolean> = _dirty.asStateFlow()

    private val _lastSaved = MutableStateFlow(0L)
    val lastSaved: StateFlow<Long> = _lastSaved.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loadedInk = runCatching {
                if (file.exists()) codec.decodeFromString(Ink.serializer(), file.readText()) else demoInk()
            }.getOrElse { Ink() }
            _ink.value = loadedInk
            _loaded.value = true
        }
    }

    fun book(id: String): Book? = _ink.value.book(id)

    // ---------------------------------------------------------------- books

    fun addBook(title: String, author: String = "", goal: Int = 0): Book {
        val book = newBook(title.ifBlank { "Untitled book" }, author, goal)
        update { it.copy(books = it.books + book) }
        return book
    }

    fun deleteBook(id: String) = update { ink -> ink.copy(books = ink.books.filterNot { it.id == id }) }

    fun renameBook(id: String, title: String, author: String) = mutateBook(id) {
        it.copy(title = title.ifBlank { "Untitled book" }, author = author, updated = System.currentTimeMillis())
    }

    fun setGoal(id: String, goal: Int) = mutateBook(id) { it.copy(goal = goal.coerceAtLeast(0)) }

    // ------------------------------------------------------------- chapters

    fun addChapter(bookId: String): Chapter? {
        var made: Chapter? = null
        mutateBook(bookId) { book ->
            val next = (book.chapters.maxOfOrNull { it.order } ?: -1) + 1
            val chapter = Chapter(title = "", order = next)
            made = chapter
            book.copy(chapters = book.chapters + chapter, updated = System.currentTimeMillis())
        }
        return made
    }

    fun deleteChapter(bookId: String, chapterId: String) = mutateBook(bookId) { book ->
        book.copy(
            chapters = book.chapters.filterNot { it.id == chapterId },
            snapshots = book.snapshots.filterNot { it.chapterId == chapterId },
            updated = System.currentTimeMillis()
        )
    }

    fun renameChapter(bookId: String, chapterId: String, title: String) = mutateBook(bookId) { book ->
        book.copy(chapters = book.chapters.map { if (it.id == chapterId) it.copy(title = title) else it })
    }

    /** Swaps a chapter with its neighbour. Identity is preserved, only `order` moves. */
    fun moveChapter(bookId: String, chapterId: String, up: Boolean) = mutateBook(bookId) { book ->
        val ordered = book.sorted.toMutableList()
        val i = ordered.indexOfFirst { it.id == chapterId }
        val j = if (up) i - 1 else i + 1
        if (i < 0 || j < 0 || j >= ordered.size) return@mutateBook book
        val tmp = ordered[i]
        ordered[i] = ordered[j]
        ordered[j] = tmp
        book.copy(chapters = ordered.mapIndexed { index, c -> c.copy(order = index) })
    }

    /**
     * Saves a chapter's text. Called on every keystroke from the editor, so it is
     * cheap: the state updates immediately and the disk write is debounced.
     */
    fun writeChapter(bookId: String, chapterId: String, title: String, body: String) {
        val before = _ink.value.book(bookId)?.chapter(chapterId) ?: return
        // Skip work when nothing actually changed (cursor moves, recompositions).
        if (before.title == title && before.body == body) return
        mutateBook(bookId, touch = false) { book ->
            book.copy(
                updated = System.currentTimeMillis(),
                chapters = book.chapters.map {
                    if (it.id == chapterId) it.copy(title = title, body = body, updated = System.currentTimeMillis())
                    else it
                }
            )
        }
    }

    // ------------------------------------------------------- people & places

    fun saveCharacter(bookId: String, character: Character) = mutateBook(bookId) { book ->
        val exists = book.characters.any { it.id == character.id }
        book.copy(
            characters = if (exists) book.characters.map { if (it.id == character.id) character else it }
            else book.characters + character
        )
    }

    fun deleteCharacter(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(
            characters = book.characters.filterNot { it.id == id },
            // a line to someone who is gone is a dangling line
            relations = book.relations.filterNot { it.fromId == id || it.toId == id }
        )
    }

    fun savePlace(bookId: String, place: Place) = mutateBook(bookId) { book ->
        val exists = book.places.any { it.id == place.id }
        book.copy(
            places = if (exists) book.places.map { if (it.id == place.id) place else it }
            else book.places + place
        )
    }

    fun deletePlace(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(places = book.places.filterNot { it.id == id })
    }

    fun setBookSynopsis(bookId: String, synopsis: String) = mutateBook(bookId) { book ->
        book.copy(synopsis = synopsis)
    }

    fun setCharacterTint(bookId: String, id: String, tint: Int) = mutateBook(bookId) { book ->
        book.copy(characters = book.characters.map { if (it.id == id) it.copy(tint = tint) else it })
    }

    fun setPlaceTint(bookId: String, id: String, tint: Int) = mutateBook(bookId) { book ->
        book.copy(places = book.places.map { if (it.id == id) it.copy(tint = tint) else it })
    }

    fun saveProp(bookId: String, prop: Prop) = mutateBook(bookId) { book ->
        val exists = book.props.any { it.id == prop.id }
        book.copy(props = if (exists) book.props.map { if (it.id == prop.id) prop else it } else book.props + prop)
    }

    fun deleteProp(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(props = book.props.filterNot { it.id == id })
    }

    fun saveTheme(bookId: String, theme: Theme) = mutateBook(bookId) { book ->
        val exists = book.themes.any { it.id == theme.id }
        book.copy(themes = if (exists) book.themes.map { if (it.id == theme.id) theme else it } else book.themes + theme)
    }

    fun deleteTheme(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(themes = book.themes.filterNot { it.id == id })
    }

    // --------------------------------------------------------------- relations

    fun saveRelation(bookId: String, relation: Relation) = mutateBook(bookId) { book ->
        if (relation.fromId.isEmpty() || relation.toId.isEmpty() || relation.fromId == relation.toId) book
        else {
            val exists = book.relations.any { it.id == relation.id }
            // the same pair in the same direction twice is a mistake, not a fact
            val duplicate = book.relations.any {
                it.id != relation.id && it.fromId == relation.fromId &&
                    it.toId == relation.toId && it.kind == relation.kind
            }
            when {
                duplicate -> book
                exists -> book.copy(relations = book.relations.map { if (it.id == relation.id) relation else it })
                else -> book.copy(relations = book.relations + relation)
            }
        }
    }

    fun deleteRelation(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(relations = book.relations.filterNot { it.id == id })
    }

    // --------------------------------------------------------------- timeline

    fun saveEvent(bookId: String, event: Event) = mutateBook(bookId) { book ->
        val exists = book.events.any { it.id == event.id }
        book.copy(
            events = if (exists) book.events.map { if (it.id == event.id) event else it }
            else book.events + event.copy(order = book.events.size)
        )
    }

    fun deleteEvent(bookId: String, id: String) = mutateBook(bookId) { book ->
        book.copy(events = book.events.filterNot { it.id == id })
    }

    /** Move an event one place earlier or later in story time. */
    fun moveEvent(bookId: String, id: String, up: Boolean) = mutateBook(bookId) { book ->
        val ordered = book.events.sortedBy { it.order }.toMutableList()
        val at = ordered.indexOfFirst { it.id == id }
        val to = if (up) at - 1 else at + 1
        if (at < 0 || to !in ordered.indices) book
        else {
            ordered.add(to, ordered.removeAt(at))
            book.copy(events = ordered.mapIndexed { index, event -> event.copy(order = index) })
        }
    }

    // ------------------------------------------------------------ plot and map

    fun setTension(bookId: String, chapterId: String, tension: Int) = mutateBook(bookId) { book ->
        book.copy(chapters = book.chapters.map {
            if (it.id == chapterId) it.copy(tension = tension) else it
        })
    }

    fun placeOnMap(bookId: String, placeId: String, x: Float, y: Float) = mutateBook(bookId) { book ->
        book.copy(places = book.places.map {
            if (it.id == placeId) it.copy(x = x, y = y) else it
        })
    }

    fun setMinor(bookId: String, id: String, minor: Boolean) = mutateBook(bookId) { book ->
        book.copy(characters = book.characters.map { if (it.id == id) it.copy(minor = minor) else it })
    }

    // ------------------------------------------------------------- structure

    fun setSynopsis(bookId: String, chapterId: String, synopsis: String) = mutateBook(bookId) { book ->
        book.copy(chapters = book.chapters.map {
            if (it.id == chapterId) it.copy(synopsis = synopsis) else it
        })
    }

    fun setStatus(bookId: String, chapterId: String, status: Status) = mutateBook(bookId) { book ->
        book.copy(chapters = book.chapters.map {
            if (it.id == chapterId) it.copy(status = status) else it
        })
    }

    // --------------------------------------------------------- find & replace

    /**
     * Replace across the whole book. Returns how many occurrences changed, so the UI
     * can say "23 replaced" instead of quietly doing something large.
     */
    fun replaceAll(bookId: String, find: String, replace: String, matchCase: Boolean): Int {
        if (find.isEmpty()) return 0
        var count = 0
        val before = _ink.value.book(bookId) ?: return 0
        // Snapshot every chapter that will change before touching it.
        mutateBook(bookId) { book ->
            val changed = book.chapters.map { chapter ->
                val regex = Regex(Regex.escape(find), if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE))
                val hits = regex.findAll(chapter.body).count()
                if (hits == 0) chapter else {
                    count += hits
                    chapter.copy(body = regex.replace(chapter.body, Regex.escapeReplacement(replace)))
                }
            }
            book.copy(chapters = changed)
        }
        if (count > 0) {
            before.chapters.forEach { model ->
                val after = _ink.value.book(bookId)?.chapter(model.id) ?: return@forEach
                if (after.body != model.body) {
                    mutateBook(bookId) { book ->
                        book.copy(snapshots = book.snapshots + com.inkwell.app.data.Snapshot(
                            chapterId = model.id, body = model.body, words = model.words,
                            manual = true
                        ))
                    }
                }
            }
        }
        return count
    }

    // ------------------------------------------------------------ snapshots

    /**
     * Keeps a copy of the text as it is now. Manual snapshots are never pruned; the
     * automatic ones keep the most recent [AUTO_SNAPSHOTS] per chapter.
     */
    fun snapshot(bookId: String, chapterId: String, manual: Boolean) = mutateBook(bookId) { book ->
        val chapter = book.chapter(chapterId) ?: return@mutateBook book
        if (chapter.body.isBlank()) return@mutateBook book
        val last = book.snapshots.filter { it.chapterId == chapterId }.maxByOrNull { it.at }
        // Do not stack identical copies.
        if (last != null && last.body == chapter.body) return@mutateBook book
        val snap = Snapshot(
            chapterId = chapterId, body = chapter.body,
            words = countWords(chapter.body), manual = manual
        )
        val kept = (book.snapshots + snap).let { all ->
            val mine = all.filter { it.chapterId == chapterId }
            val auto = mine.filterNot { it.manual }
            val drop = if (auto.size > AUTO_SNAPSHOTS) auto.sortedByDescending { it.at }.drop(AUTO_SNAPSHOTS) else emptyList()
            all - drop.toSet()
        }
        book.copy(snapshots = kept)
    }

    fun restore(bookId: String, chapterId: String, snapshotId: String) = mutateBook(bookId) { book ->
        val snap = book.snapshots.firstOrNull { it.id == snapshotId } ?: return@mutateBook book
        val chapter = book.chapter(chapterId) ?: return@mutateBook book
        // Always keep what is about to be replaced, marked as automatic.
        val safety = Snapshot(chapterId = chapterId, body = chapter.body, words = countWords(chapter.body))
        book.copy(
            chapters = book.chapters.map {
                if (it.id == chapterId) it.copy(body = snap.body, updated = System.currentTimeMillis()) else it
            },
            snapshots = book.snapshots + safety
        )
    }

    // --------------------------------------------------------------- options

    fun setOptions(block: (Options) -> Options) = update { it.copy(options = block(it.options)) }

    // ------------------------------------------------------------------- data

    fun clearSnapshots() = update { ink ->
        ink.copy(books = ink.books.map { it.copy(snapshots = emptyList()) })
    }

    fun deleteAllBooks() = update { ink ->
        ink.copy(books = emptyList())
    }

    /** Everything, as text, for the writer to keep somewhere they trust. */
    fun backupText(): String = com.inkwell.app.data.Backup.encode(_ink.value)

    fun librarySummary(): String = com.inkwell.app.data.Backup.summarise(_ink.value)

    /**
     * Replaces the library with a backup. Returns false if the text is not a backup,
     * so the caller can say so instead of silently wiping a writer's work.
     */
    fun restoreBackup(text: String): Boolean {
        val ink = com.inkwell.app.data.Backup.decode(text) ?: return false
        update { ink }
        return true
    }

    // ---------------------------------------------------------------- plumbing

    private fun mutateBook(bookId: String, touch: Boolean = true, block: (Book) -> Book) =
        update { ink ->
            ink.copy(books = ink.books.map { if (it.id == bookId) block(it) else it })
        }.also { if (touch) touchBook(bookId) }

    private fun touchBook(bookId: String) = update { ink ->
        ink.copy(books = ink.books.map { if (it.id == bookId) it.copy(updated = System.currentTimeMillis()) else it })
    }

    private fun update(block: (Ink) -> Ink) {
        _ink.value = block(_ink.value)
        schedule()
    }

    private fun schedule() {
        _dirty.value = true
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(SAVE_DEBOUNCE_MS)
            persist()
        }
    }

    /** Writes immediately. Called when leaving a screen, and on stop. */
    fun flush() {
        saveJob?.cancel()
        viewModelScope.launch(Dispatchers.IO) { persist() }
    }

    private suspend fun persist() = writeLock.withLock {
        runCatching {
            val json = codec.encodeToString(Ink.serializer(), _ink.value)
            val tmp = File(file.parentFile, "${file.name}.tmp")
            tmp.writeText(json)
            if (file.exists()) file.delete()
            tmp.renameTo(file)          // atomic-ish replace: never a half-written book
            _dirty.value = false
            _lastSaved.value = System.currentTimeMillis()
        }
    }

    // ---------------------------------------------------------------- export

    /** The whole book as plain text or Markdown, in reading order. */
    fun exportText(book: Book, markdown: Boolean): String = buildString {
        if (markdown) append("# ").append(book.title).append("\n\n")
        else append(book.title).append("\n\n")
        if (book.author.isNotBlank()) append(book.author).append("\n\n")
        book.sorted.forEach { chapter ->
            val heading = chapter.title.ifBlank { "Untitled chapter" }
            append(if (markdown) "## $heading" else heading).append("\n\n")
            append(chapter.body.trim()).append("\n\n")
        }
        append("— ").append(countWords(book.chapters.joinToString("\n\n") { it.body }).let { "${it} words" })
    }

    fun epub(book: Book): ByteArray = com.inkwell.app.data.Exporters.epub(book)
    fun docx(book: Book): ByteArray = com.inkwell.app.data.Exporters.docx(book)

    fun fileName(book: Book, extension: String): String {
        val safe = book.title.replace(Regex("[^\\p{L}\\p{N} _-]"), "").trim().ifBlank { "book" }
        return "$safe.$extension"
    }

    fun fileName(book: Book, markdown: Boolean): String {
        val safe = book.title.replace(Regex("[^\\p{L}\\p{N} _-]"), "").trim().ifBlank { "book" }
        return "$safe.${if (markdown) "md" else "txt"}"
    }

    companion object {
        private const val SAVE_DEBOUNCE_MS = 600L
        private const val AUTO_SNAPSHOTS = 20
    }
}
