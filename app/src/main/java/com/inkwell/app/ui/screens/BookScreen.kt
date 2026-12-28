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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Character
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Place
import com.inkwell.app.data.Status
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.BookSynopsisSheet
import com.inkwell.app.ui.components.CharacterSheet
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.ConfirmSheet
import com.inkwell.app.ui.components.ExportSheet
import com.inkwell.app.ui.components.FindReplaceSheet
import com.inkwell.app.ui.components.GoalSheet
import com.inkwell.app.ui.components.InkField
import com.inkwell.app.ui.components.InkSheet
import com.inkwell.app.ui.components.PillButton
import com.inkwell.app.ui.components.PlaceSheet
import com.inkwell.app.ui.components.RenameBookSheet
import com.inkwell.app.ui.components.Segmented
import com.inkwell.app.ui.components.SheetTitle
import com.inkwell.app.ui.components.SynopsisSheet
import com.inkwell.app.ui.components.WordBar
import com.inkwell.app.ui.components.WordLine
import com.inkwell.app.ui.components.pageMargin
import com.inkwell.app.ui.theme.Heart
import com.inkwell.app.ui.theme.Sun
import com.inkwell.app.ui.theme.noteKey
import com.inkwell.app.ui.theme.noteSharedBounds
import com.inkwell.app.ui.theme.pressScale
import com.inkwell.app.viewmodel.InkModel

private enum class Tab(val label: String) {
    Overview("Overview"), Outline("Outline"), Cast("Characters"), Places("Places")
}

@Composable
fun BookScreen(
    model: InkModel,
    book: Book,
    onBack: () -> Unit,
    onOpenChapter: (Chapter) -> Unit,
    onExport: (format: String) -> Unit
) {
    val margin = pageMargin()
    var tab by remember { mutableStateOf(Tab.Overview) }
    var editSynopsis by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var goal by remember { mutableStateOf(false) }
    var export by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var findReplace by remember { mutableStateOf(false) }
    var replaceResult by remember { mutableStateOf<Int?>(null) }
    var renameChapter by remember { mutableStateOf<Chapter?>(null) }
    var confirmDeleteChapter by remember { mutableStateOf<Chapter?>(null) }
    var synopsisFor by remember { mutableStateOf<Chapter?>(null) }
    var editingCharacter by remember { mutableStateOf<Character?>(null) }
    var newCharacter by remember { mutableStateOf(false) }
    var editingPlace by remember { mutableStateOf<Place?>(null) }
    var newPlace by remember { mutableStateOf(false) }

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
                        text = { Text(tr("Find & replace")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        onClick = { menu = false; findReplace = true }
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

        Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {
            if (book.goal > 0) {
                Spacer(Modifier.height(4.dp))
                WordBar(book.progress, height = 6.dp)
                Spacer(Modifier.height(7.dp))
                Row(Modifier.fillMaxWidth()) {
                    Text(
                        "${(book.progress * 100).toInt()}%  ·  ${book.done}/${book.chapters.size} ${tr("done")}",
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
                Spacer(Modifier.height(6.dp))
                WordLine(book.words, book.chapters.size)
            }
            Spacer(Modifier.height(14.dp))
            Segmented(Tab.entries.map { tr(it.label) }, tab.ordinal, { tab = Tab.entries[it] })
            Spacer(Modifier.height(6.dp))
        }

        when (tab) {
            Tab.Overview -> OverviewList(
                model, book, margin, onOpenChapter,
                onRename = { renameChapter = it },
                onDelete = { confirmDeleteChapter = it },
                onEditSynopsis = { editSynopsis = true }
            )
            Tab.Outline -> OutlineList(
                model, book, margin,
                onEdit = { synopsisFor = it },
                onOpen = onOpenChapter
            )
            Tab.Cast -> CharacterList(
                model, book, margin,
                onEdit = { editingCharacter = it },
                onAdd = { newCharacter = true }
            )
            Tab.Places -> PlaceList(
                model, book, margin,
                onEdit = { editingPlace = it },
                onAdd = { newPlace = true }
            )
        }
    }

    if (editSynopsis) {
        BookSynopsisSheet(book.synopsis, { editSynopsis = false }) { model.setBookSynopsis(book.id, it); editSynopsis = false }
    }
    if (rename) RenameBookSheet(book, { rename = false }) { title, author ->
        model.renameBook(book.id, title, author); rename = false
    }
    if (goal) GoalSheet(book, { goal = false }) { model.setGoal(book.id, it); goal = false }
    if (export) ExportSheet({ export = false }) { format -> export = false; onExport(format) }
    if (confirmDelete) {
        ConfirmSheet(
            title = tr("Delete book"),
            body = tr("Delete this book and all its chapters?") + " " + tr("This cannot be undone."),
            confirmLabel = tr("Delete"),
            onDismiss = { confirmDelete = false },
            onConfirm = { confirmDelete = false; model.deleteBook(book.id); onBack() }
        )
    }
    if (findReplace) {
        FindReplaceSheet({ findReplace = false }) { find, replace, matchCase ->
            replaceResult = model.replaceAll(book.id, find, replace, matchCase)
            findReplace = false
        }
    }
    replaceResult?.let { count ->
        ConfirmSheet(
            title = tr("Replace all"),
            body = "$count × " + tr("replaced"),
            confirmLabel = tr("Done"),
            onDismiss = { replaceResult = null },
            onConfirm = { replaceResult = null }
        )
    }
    renameChapter?.let { chapter ->
        var title by remember(chapter.id) { mutableStateOf(chapter.title) }
        InkSheet({ renameChapter = null }) {
            SheetTitle(tr("Rename"), { renameChapter = null })
            InkField(tr("Chapter title"), title, { title = it }, placeholder = tr("Untitled chapter"))
            Spacer(Modifier.height(22.dp))
            PillButton(tr("Save"), {
                model.renameChapter(book.id, chapter.id, title); renameChapter = null
            })
        }
    }
    synopsisFor?.let { chapter ->
        SynopsisSheet(
            title = chapter.title.ifBlank { tr("Untitled chapter") },
            synopsis = chapter.synopsis,
            status = chapter.status,
            onDismiss = { synopsisFor = null },
            onSave = { text, status ->
                model.setSynopsis(book.id, chapter.id, text)
                model.setStatus(book.id, chapter.id, status)
                synopsisFor = null
            }
        )
    }
    if (newCharacter) {
        CharacterSheet(null, { newCharacter = false }, { model.saveCharacter(book.id, it); newCharacter = false })
    }
    editingCharacter?.let { person ->
        CharacterSheet(
            person, { editingCharacter = null },
            onSave = { model.saveCharacter(book.id, it); editingCharacter = null },
            onDelete = { model.deleteCharacter(book.id, person.id); editingCharacter = null }
        )
    }
    if (newPlace) {
        PlaceSheet(null, { newPlace = false }, { model.savePlace(book.id, it); newPlace = false })
    }
    editingPlace?.let { place ->
        PlaceSheet(
            place, { editingPlace = null },
            onSave = { model.savePlace(book.id, it); editingPlace = null },
            onDelete = { model.deletePlace(book.id, place.id); editingPlace = null }
        )
    }
    confirmDeleteChapter?.let { chapter ->
        ConfirmSheet(
            title = tr("Delete"),
            body = (chapter.title.ifBlank { tr("Untitled chapter") }) + " · " + tr("This cannot be undone."),
            confirmLabel = tr("Delete"),
            onDismiss = { confirmDeleteChapter = null },
            onConfirm = { model.deleteChapter(book.id, chapter.id); confirmDeleteChapter = null }
        )
    }
}

// ------------------------------------------------------------------- overview

/**
 * The project's front page: what the book is about, where the work stands, and the
 * way back into it. Chapter rows live here rather than behind their own tab, because
 * opening a chapter is the one thing a writer does constantly.
 */
@Composable
private fun OverviewList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onOpen: (Chapter) -> Unit,
    onRename: (Chapter) -> Unit,
    onDelete: (Chapter) -> Unit,
    onEditSynopsis: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        // what the book is about
        item {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onEditSynopsis() }
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(16.dp)
            ) {
                Text(
                    tr("Synopsis").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    book.synopsis.ifBlank { tr("What is this book about?") },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (book.synopsis.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                    else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(12.dp))
        }

        // where the work stands
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(book.words.grouped(), tr("words"), Modifier.weight(1f))
                StatTile("${book.done}/${book.chapters.size}", tr("done"), Modifier.weight(1f))
                StatTile("${book.readingMinutes}", "${tr("Read time").take(4)} ${tr("min")}", Modifier.weight(1f))
            }
            Spacer(Modifier.height(14.dp))
        }

        // the way back in
        book.lastTouched?.let { chapter ->
            item {
                val source = remember { MutableInteractionSource() }
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .pressScale(source, pressed = .985f)
                        .clickable(source, indication = null) { onOpen(chapter) }
                        .background(Sun)
                        .padding(16.dp)
                ) {
                    Text(
                        tr("Continue writing").uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF3B3524).copy(alpha = .75f)
                    )
                    Spacer(Modifier.height(7.dp))
                    Text(
                        chapter.title.ifBlank { tr("Untitled chapter") },
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF3B3524), maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        "${chapter.words.grouped()} ${tr("words")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF3B3524).copy(alpha = .7f)
                    )
                }
                Spacer(Modifier.height(18.dp))
            }
        }

        item {
            Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Chapters").uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${book.chapters.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        itemsIndexed(book.sorted, key = { _, c -> c.id }) { index, chapter ->
            ChapterRow(
                chapter = chapter, index = index,
                canUp = index > 0, canDown = index < book.chapters.size - 1,
                onOpen = { onOpen(chapter) },
                onRename = { onRename(chapter) },
                onUp = { model.moveChapter(book.id, chapter.id, up = true) },
                onDown = { model.moveChapter(book.id, chapter.id, up = false) },
                onDelete = { onDelete(chapter) }
            )
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(4.dp))
            PillButton(tr("New chapter"), { model.addChapter(book.id)?.let(onOpen) }, Icons.Rounded.Add)
        }
    }
}

@Composable
private fun StatTile(value: String, caption: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 14.dp, horizontal = 12.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(3.dp))
        Text(
            caption, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
            overflow = TextOverflow.Ellipsis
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
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusDot(chapter.status)
                Spacer(Modifier.size(6.dp))
                Text(
                    if (chapter.words == 0) tr("Start writing…")
                    else "${chapter.words.grouped()} ${tr("words")}",
                    style = MaterialTheme.typography.bodySmall,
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
                    onClick = { menu = false; onRename() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Move up")) }, enabled = canUp,
                    leadingIcon = { Icon(Icons.Rounded.ArrowUpward, null) },
                    onClick = { menu = false; onUp() }
                )
                DropdownMenuItem(
                    text = { Text(tr("Move down")) }, enabled = canDown,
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

@Composable
private fun StatusDot(status: Status) {
    val color = when (status) {
        Status.Draft -> MaterialTheme.colorScheme.onSurface.copy(alpha = .22f)
        Status.Revised -> Sun
        Status.Done -> MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)
    }
    Box(Modifier.size(7.dp).clip(CircleShape).background(color))
}

// -------------------------------------------------------------------- outline

@Composable
private fun OutlineList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEdit: (Chapter) -> Unit,
    onOpen: (Chapter) -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        items(book.sorted, key = { it.id }) { chapter ->
            val index = book.sorted.indexOf(chapter)
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onEdit(chapter) }
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        (index + 1).toString().padStart(2, '0'),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.size(10.dp))
                    Text(
                        chapter.title.ifBlank { tr("Untitled chapter") },
                        style = MaterialTheme.typography.titleSmall, maxLines = 1,
                        overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    StatusChip(chapter.status)
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    chapter.synopsis.ifBlank { tr("What happens in this chapter?") },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (chapter.synopsis.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${chapter.words.grouped()} ${tr("words")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "·",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .5f)
                    )
                    Text(
                        tr("Open"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable { onOpen(chapter) }
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        "↑", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (index > 0) 1f else .25f
                        ),
                        modifier = Modifier.clickable(enabled = index > 0) {
                            model.moveChapter(book.id, chapter.id, up = true)
                        }
                    )
                    Text(
                        "↓", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (index < book.chapters.size - 1) 1f else .25f
                        ),
                        modifier = Modifier.clickable(enabled = index < book.chapters.size - 1) {
                            model.moveChapter(book.id, chapter.id, up = false)
                        }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StatusChip(status: Status) {
    val done = status == Status.Done
    Box(
        Modifier.clip(CircleShape)
            .background(if (done) MaterialTheme.colorScheme.onSurface.copy(alpha = .08f) else MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            tr(status.label), style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun tintColour(tint: Int, alpha: Float) = when (tint) {
    1 -> Sun.copy(alpha = alpha)
    2 -> Heart.copy(alpha = alpha)
    else -> MaterialTheme.colorScheme.onSurface.copy(alpha = .18f)
}

// ---------------------------------------------------------- people and places

@Composable
private fun CharacterList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEdit: (Character) -> Unit,
    onAdd: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        item {
            Text(
                "Every name you will forget on page 90, kept where you can reach it.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }
        items(book.characters, key = { it.id }) { person ->
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onEdit(person) }
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(tintColour(person.tint, .55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            person.name.take(1).uppercase(),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(person.name, style = MaterialTheme.typography.titleSmall)
                        if (person.role.isNotBlank()) {
                            Text(
                                person.role, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (person.summary.isNotBlank()) {
                    Spacer(Modifier.height(9.dp))
                    Text(
                        person.summary, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(4.dp))
            PillButton(tr("New character"), onAdd, Icons.Rounded.Add)
        }
    }
}

@Composable
private fun PlaceList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEdit: (Place) -> Unit,
    onAdd: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        items(book.places, key = { it.id }) { place ->
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onEdit(place) }
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(7.dp).clip(CircleShape).background(tintColour(place.tint, 1f)))
                    Spacer(Modifier.size(8.dp))
                    Text(place.name, style = MaterialTheme.typography.titleSmall)
                }
                if (place.summary.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        place.summary, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Spacer(Modifier.height(4.dp))
            PillButton(tr("New place"), onAdd, Icons.Rounded.Add)
        }
    }
}
