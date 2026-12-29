package com.inkwell.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Lang
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.EmptyState
import com.inkwell.app.ui.components.InkField
import com.inkwell.app.ui.components.NewBookSheet
import com.inkwell.app.ui.components.PillButton
import com.inkwell.app.ui.components.WordBar
import com.inkwell.app.ui.components.pageMargin
import com.inkwell.app.ui.theme.Calm
import com.inkwell.app.ui.theme.LocalDark
import com.inkwell.app.ui.theme.Sun
import com.inkwell.app.ui.theme.bouncy
import com.inkwell.app.ui.theme.calmFade
import com.inkwell.app.ui.theme.calmTravel
import com.inkwell.app.ui.theme.pressScale
import com.inkwell.app.ui.theme.rememberEntranceFade
import com.inkwell.app.ui.theme.rememberEntranceProgress
import com.inkwell.app.ui.theme.rememberReduceMotion
import com.inkwell.app.viewmodel.InkModel
import androidx.compose.runtime.CompositionLocalProvider

/** The shelf of books. A writer with one project should still feel the room. */
@Composable
fun LibraryScreen(
    model: InkModel,
    books: List<Book>,
    onOpen: (Book) -> Unit,
    onSettings: () -> Unit
) {
    var creating by remember { mutableStateOf(false) }
    val margin = pageMargin()
    val totalWords = books.sumOf { it.words }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = margin, end = margin, top = 18.dp, bottom = 120.dp
            )
        ) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text("Inkwell", style = MaterialTheme.typography.headlineMedium)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (books.isEmpty()) tr("Every story starts with one chapter.")
                                else "${books.size} ${tr(if (books.size == 1) "Books" else "Books")}  ·  ${totalWords.grouped()} ${tr("words")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CircleAction(Icons.Rounded.Settings, tr("Settings"), onSettings)
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }

            itemsIndexed(books, key = { _, b -> b.id }) { index, book ->
                BookCard(book, index, onClick = { onOpen(book) })
                Spacer(Modifier.height(14.dp))
            }

            item {
                if (books.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    PillButton(tr("New book"), { creating = true }, Icons.Rounded.Add)
                }
            }
        }

        if (books.isEmpty()) {
            EmptyState(
                title = tr("Start a book"),
                subtitle = tr("Every story starts with one chapter."),
                buttonText = tr("New book"),
                onClick = { creating = true }
            )
        }

        // the + sits where the thumb is, above the list
        NewBookButton(
            onClick = { creating = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = margin + 4.dp, bottom = 32.dp)
        )
    }

    if (creating) {
        NewBookSheet(
            onDismiss = { creating = false },
            onCreate = { title, author, goal ->
                creating = false
                val book = model.addBook(title, author, goal)
                model.flush()
                onOpen(book)
            }
        )
    }
}

@Composable
private fun BookCard(book: Book, index: Int, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val reduce = rememberReduceMotion()
    val arrived = rememberEntranceProgress(animate = true, order = index)
    val faded = rememberEntranceFade(animate = true, order = index)
    val tint = bookTint(book.id)
    Column(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                alpha = if (reduce) faded else arrived
                if (!reduce) {
                    translationY = (1f - arrived) * 18f
                    val s = Calm.ENTER_SCALE + (1f - Calm.ENTER_SCALE) * arrived
                    scaleX = s; scaleY = s
                }
            }
            .clip(RoundedCornerShape(26.dp))
            .pressScale(source, pressed = .98f)
            .clickable(source, indication = null) { onClick() }
            .background(tint)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BookSpine(book)
            Spacer(Modifier.size(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    book.title.ifBlank { tr("Untitled book") },
                    style = MaterialTheme.typography.titleMedium, maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.author.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        book.author, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "${book.chapters.size} ${tr(if (book.chapters.size == 1) "chapter" else "chapters")}  ·  " +
                        "${book.words.grouped()} ${tr("words")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (book.goal > 0) {
                    Spacer(Modifier.height(10.dp))
                    WordBar(book.progress)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${(book.progress * 100).toInt()}% · ${book.words.grouped()} / ${book.goal.grouped()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** A small drawn spine: title initial on a paper strip. Cheap, and it reads as a book. */
@Composable
private fun BookSpine(book: Book) {
    val letter = book.title.trim().take(1).uppercase().ifBlank { "·" }
    // A strip of paper in daylight, a strip of the same card holder at night: a white
    // overlay on a dark card is a hole, not a spine.
    val strip = if (LocalDark.current) Color.White.copy(alpha = .07f) else Color.White.copy(alpha = .55f)
    Box(
        Modifier.size(width = 46.dp, height = 62.dp).clip(RoundedCornerShape(8.dp))
            .background(strip),
        contentAlignment = Alignment.Center
    ) {
        Text(
            letter, style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)
        )
    }
}

/**
 * The same eight bookshelf colours in two lights. The pastel set only works on paper:
 * in the dark theme its cards stayed light while the text turned near-white, which is
 * white on pale yellow. The dark set is the same hues taken down to where light text
 * belongs on them.
 */
private val bookTintsLight = listOf(
    Color(0xFFFFF0C4), Color(0xFFDDF3E4), Color(0xFFFCDCDA), Color(0xFFE7E0FE),
    Color(0xFFD9ECFF), Color(0xFFFDE3CE), Color(0xFFE8F5C8), Color(0xFFF3EADB)
)

private val bookTintsDark = listOf(
    Color(0xFF3A3218), Color(0xFF1D332A), Color(0xFF3A2224), Color(0xFF2A2440),
    Color(0xFF1E2E3D), Color(0xFF3A2A1B), Color(0xFF2B3520), Color(0xFF322C22)
)

@Composable
private fun bookTint(id: String): Color {
    val palette = if (LocalDark.current) bookTintsDark else bookTintsLight
    return palette[id.hashCode().absoluteValue % palette.size]
}

private val Int.absoluteValue: Int get() = if (this < 0) -this else this

@Composable
private fun NewBookButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val reduce = rememberReduceMotion()
    val pop = remember { androidx.compose.animation.core.Animatable(if (reduce) 1f else 0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (!reduce) {
            kotlinx.coroutines.delay(160)
            pop.animateTo(1f, bouncy())
        }
    }
    val source = remember { MutableInteractionSource() }
    Box(
        modifier
            .graphicsLayer { scaleX = pop.value; scaleY = pop.value }
            .size(62.dp)
            .clip(CircleShape)
            .pressScale(source, pressed = .94f)
            .clickable(source, indication = null) { onClick() }
            .background(Sun),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Add, tr("New book"), Modifier.size(26.dp), tint = Color(0xFF3B3524))
    }
}
