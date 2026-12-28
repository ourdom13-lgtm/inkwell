package com.inkwell.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.ConfirmSheet
import com.inkwell.app.ui.components.ExportSheet
import com.inkwell.app.ui.components.GoalSheet
import com.inkwell.app.ui.components.PillButton
import com.inkwell.app.ui.components.RenameBookSheet
import com.inkwell.app.ui.components.WordBar
import com.inkwell.app.ui.components.WordLine
import com.inkwell.app.ui.components.pageMargin
import com.inkwell.app.ui.theme.Sun
import com.inkwell.app.ui.theme.noteKey
import com.inkwell.app.ui.theme.noteSharedBounds
import com.inkwell.app.ui.theme.pressScale
import com.inkwell.app.viewmodel.InkModel

@Composable
fun BookScreen(
    model: InkModel,
    book: Book,
    onBack: () -> Unit,
    onOpenChapter: (Chapter) -> Unit,
    onExport: (markdown: Boolean) -> Unit
) {
    val margin = pageMargin()
    var menu by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var goal by remember { mutableStateOf(false) }
    var export by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var renameChapter by remember { mutableStateOf<Chapter?>(null) }
    var confirmDeleteChapter by remember { mutableStateOf<Chapter?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = margin - 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleAction(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back"), onBack)
            Spacer(Modifier.size(4.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    book.title.ifBlank { tr("Untitled book") },
                    style = MaterialTheme.typography.titleLarge, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (book.author.isNotBlank()) {
                    Text(
                        book.author, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                CircleAction(Icons.Rounded.MoreVert, tr("Book options"), { menu = true })
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(tr("Rename")) },
                        leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                        onClick = { menu = false; rename = true }
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Set a word goal")) },
                        leadingIcon = { Icon(Icons.Rounded.Flag, null) },
                        onClick = { menu = false; goal = true }
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Export book")) },
                        leadingIcon = { Icon(Icons.Rounded.IosShare, null) },
                        onClick = { menu = false; export = true }
                    )
                    DropdownMenuItem(
                        text = { Text(tr("Delete book"), color = MaterialTheme.colorScheme.error) },
                        leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error) },
                        onClick = { menu = false; confirmDelete = true }
                    )
                }
            }
        }

        // progress toward the goal, right under the title
        Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {
            if (book.goal > 0) {
                Spacer(Modifier.height(6.dp))
                WordBar(book.progress, height = 6.dp)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        "${(book.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "${book.words.grouped()} / ${book.goal.grouped()} ${tr("words")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Spacer(Modifier.height(8.dp))
                WordLine(book.words, book.chapters.size)
            }
        }

        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = margin, end = margin, top = 16.dp, bottom = 40.dp)
        ) {
            itemsIndexed(book.sorted, key = { _, c -> c.id }) { index, chapter ->
                ChapterRow(
                    chapter = chapter,
                    index = index,
                    canUp = index > 0,
                    canDown = index < book.chapters.size - 1,
                    onOpen = { onOpenChapter(chapter) },
                    onRename = { renameChapter = chapter },
                    onUp = { model.moveChapter(book.id, chapter.id, up = true) },
                    onDown = { model.moveChapter(book.id, chapter.id, up = false) },
                    onDelete = { confirmDeleteChapter = chapter }
                )
                Spacer(Modifier.height(10.dp))
            }
            item {
                Spacer(Modifier.height(4.dp))
                PillButton(
                    tr("New chapter"),
                    { model.addChapter(book.id)?.let(onOpenChapter) },
                    Icons.Rounded.Add
                )
            }
        }
    }

    if (rename) RenameBookSheet(book, { rename = false }) { title, author ->
        model.renameBook(book.id, title, author); rename = false
    }
    if (goal) GoalSheet(book, { goal = false }) { model.setGoal(book.id, it); goal = false }
    if (export) ExportSheet({ export = false }) { md -> export = false; onExport(md) }
    if (confirmDelete) {
        ConfirmSheet(
            title = tr("Delete book"),
            body = tr("Delete this book and all its chapters?") + " " + tr("This cannot be undone."),
            confirmLabel = tr("Delete"),
            onDismiss = { confirmDelete = false },
            onConfirm = { confirmDelete = false; model.deleteBook(book.id); onBack() }
        )
    }
    renameChapter?.let { chapter ->
        var title by remember(chapter.id) { mutableStateOf(chapter.title) }
        com.inkwell.app.ui.components.InkSheet({ renameChapter = null }) {
            com.inkwell.app.ui.components.SheetTitle(tr("Rename"), { renameChapter = null })
            com.inkwell.app.ui.components.InkField(
                tr("Chapter title"), title, { title = it }, placeholder = tr("Untitled chapter")
            )
            Spacer(Modifier.height(22.dp))
            PillButton(tr("Save"), {
                model.renameChapter(book.id, chapter.id, title); renameChapter = null
            })
        }
    }
    confirmDeleteChapter?.let { chapter ->
        ConfirmSheet(
            title = tr("Delete"),
            body = (chapter.title.ifBlank { tr("Untitled chapter") }) + " · " +
                tr("This cannot be undone."),
            confirmLabel = tr("Delete"),
            onDismiss = { confirmDeleteChapter = null },
            onConfirm = {
                model.deleteChapter(book.id, chapter.id); confirmDeleteChapter = null
            }
        )
    }
}

@Composable
private fun ChapterRow(
    chapter: Chapter,
    index: Int,
    canUp: Boolean,
    canDown: Boolean,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onDelete: () -> Unit
) {
    val source = remember { MutableInteractionSource() }
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth()
            // The same key the writing page claims, so the row becomes the page.
            .noteSharedBounds(noteKey(chapter.id))
            .clip(RoundedCornerShape(20.dp))
            .pressScale(source, pressed = .985f)
            .clickable(source, indication = null) { onOpen() }
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            (index + 1).toString().padStart(2, '0'),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(width = 26.dp, height = 18.dp)
        )
        Column(Modifier.weight(1f)) {
            Text(
                chapter.title.ifBlank { tr("Untitled chapter") },
                style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if (chapter.words == 0) tr("Start writing…")
                else "${chapter.words.grouped()} ${tr("words")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box {
            CircleAction(Icons.Rounded.MoreVert, tr("Book options"), { menu = true })
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(tr("Rename")) },
                    leadingIcon = { Icon(Icons.Rounded.DriveFileRenameOutline, null) },
                    onClick = { menu = false; onRename() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Move up")) },
                    enabled = canUp,
                    leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null) },
                    onClick = { menu = false; onUp() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Move down")) },
                    enabled = canDown,
                    leadingIcon = { Icon(Icons.Rounded.ArrowDownward, null) },
                    onClick = { menu = false; onDown() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Delete"), color = MaterialTheme.colorScheme.error) },
                    leadingIcon = { Icon(Icons.Rounded.Delete, null, tint = MaterialTheme.colorScheme.error) },
                    onClick = { menu = false; onDelete() }
                )
            }
        }
    }
}
