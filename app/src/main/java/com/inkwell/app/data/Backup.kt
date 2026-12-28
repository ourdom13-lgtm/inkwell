package com.inkwell.app.data

import kotlinx.serialization.json.Json

/**
 * The whole library as text, and back again.
 *
 * Kept apart from the Android file plumbing so the round trip can be tested: a backup
 * that cannot be read back is worse than no backup, and the writer only finds out on
 * the day they need it.
 */
object Backup {

    private val codec = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun encode(ink: Ink): String = codec.encodeToString(Ink.serializer(), ink)

    /** null when the text is not a backup at all. */
    fun decode(text: String): Ink? = runCatching {
        codec.decodeFromString(Ink.serializer(), text)
    }.getOrNull()

    /**
     * Readings for the settings screen: how much is in here, in words and books. A
     * writer wants to know their library has weight, not how many bytes it is.
     */
    fun summarise(ink: Ink): String {
        val words = ink.books.sumOf { it.words }
        val chapters = ink.books.sumOf { it.chapters.size }
        return "${ink.books.size} ${if (ink.books.size == 1) "book" else "books"} · " +
            "$chapters ${if (chapters == 1) "chapter" else "chapters"} · " +
            "$words ${if (words == 1) "word" else "words"}"
    }
}
