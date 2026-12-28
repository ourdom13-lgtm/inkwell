package com.inkwell.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Character
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Event
import com.inkwell.app.data.Place
import com.inkwell.app.data.Prop
import com.inkwell.app.data.RelKind
import com.inkwell.app.data.Relation
import com.inkwell.app.data.RelationLayout
import com.inkwell.app.data.Theme
import com.inkwell.app.data.Status
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.BookSynopsisSheet
import com.inkwell.app.ui.components.CharacterSheet
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.ConfirmSheet
import com.inkwell.app.ui.components.ExportSheet
import com.inkwell.app.ui.components.EventSheet
import com.inkwell.app.ui.components.FindReplaceSheet
import com.inkwell.app.ui.components.GoalSheet
import com.inkwell.app.ui.components.InkField
import com.inkwell.app.ui.components.InkSheet
import com.inkwell.app.ui.components.PillButton
import com.inkwell.app.ui.components.PlaceSheet
import com.inkwell.app.ui.components.PropSheet
import com.inkwell.app.ui.components.RelationSheet
import com.inkwell.app.ui.components.RenameBookSheet
import com.inkwell.app.ui.components.Segmented
import com.inkwell.app.ui.components.SheetTitle
import com.inkwell.app.ui.components.SynopsisSheet
import com.inkwell.app.ui.components.ThemeSheet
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
    Overview("Overview"), Plot("Plot"), Bible("Bible"), Timeline("Timeline"),
    Map("Map"), Relations("Relations")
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
    var editingProp by remember { mutableStateOf<Prop?>(null) }
    var newProp by remember { mutableStateOf(false) }
    var editingTheme by remember { mutableStateOf<Theme?>(null) }
    var newTheme by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<Event?>(null) }
    var newEvent by remember { mutableStateOf(false) }
    var editingRelation by remember { mutableStateOf<Relation?>(null) }
    var newRelation by remember { mutableStateOf(false) }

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
            Tab.Plot -> PlotView(
                model, book, margin,
                onEditSynopsis = { synopsisFor = it },
                onOpen = onOpenChapter
            )
            Tab.Bible -> BibleList(
                model, book, margin,
                onCharacter = { editingCharacter = it },
                onNewCharacter = { newCharacter = true },
                onPlace = { editingPlace = it },
                onNewPlace = { newPlace = true },
                onProp = { editingProp = it },
                onNewProp = { newProp = true },
                onTheme = { editingTheme = it },
                onNewTheme = { newTheme = true }
            )
            Tab.Timeline -> TimelineList(
                model, book, margin,
                onEdit = { editingEvent = it },
                onAdd = { newEvent = true }
            )
            Tab.Map -> MapView(
                model, book, margin,
                onEditPlace = { editingPlace = it },
                onNewPlace = { newPlace = true }
            )
            Tab.Relations -> RelationsView(
                model, book, margin,
                onRelation = { editingRelation = it },
                onNewRelation = { newRelation = true },
                onPerson = { editingCharacter = it }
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
    if (newProp) {
        PropSheet(null, { newProp = false }, { model.saveProp(book.id, it); newProp = false })
    }
    editingProp?.let { prop ->
        PropSheet(
            prop, { editingProp = null },
            onSave = { model.saveProp(book.id, it); editingProp = null },
            onDelete = { model.deleteProp(book.id, prop.id); editingProp = null }
        )
    }
    if (newTheme) {
        ThemeSheet(null, { newTheme = false }, { model.saveTheme(book.id, it); newTheme = false })
    }
    editingTheme?.let { theme ->
        ThemeSheet(
            theme, { editingTheme = null },
            onSave = { model.saveTheme(book.id, it); editingTheme = null },
            onDelete = { model.deleteTheme(book.id, theme.id); editingTheme = null }
        )
    }
    if (newRelation) {
        RelationSheet(null, book.characters, { newRelation = false }, {
            model.saveRelation(book.id, it); newRelation = false
        })
    }
    editingRelation?.let { relation ->
        RelationSheet(
            relation, book.characters, { editingRelation = null },
            onSave = { model.saveRelation(book.id, it); editingRelation = null },
            onDelete = { model.deleteRelation(book.id, relation.id); editingRelation = null }
        )
    }
    if (newEvent) {
        EventSheet(null, book.sorted, { newEvent = false }, { model.saveEvent(book.id, it); newEvent = false })
    }
    editingEvent?.let { event ->
        EventSheet(
            event, book.sorted, { editingEvent = null },
            onSave = { model.saveEvent(book.id, it); editingEvent = null },
            onDelete = { model.deleteEvent(book.id, event.id); editingEvent = null }
        )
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

/**
 * The bible: everyone and everything the book has to keep consistent. Sections rather
 * than tabs, because flicking between categories is the whole point of a bible.
 */
@Composable
private fun BibleList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onCharacter: (Character) -> Unit,
    onNewCharacter: () -> Unit,
    onPlace: (Place) -> Unit,
    onNewPlace: () -> Unit,
    onProp: (Prop) -> Unit,
    onNewProp: () -> Unit,
    onTheme: (Theme) -> Unit,
    onNewTheme: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        section(tr("Characters"), onAdd = onNewCharacter) {
            items(book.cast, key = { it.id }) { person ->
                PersonRow(person, onClick = { onCharacter(person) })
            }
            if (book.cast.isEmpty()) item { EmptyLine(tr("No characters yet.")) }
        }
        section(tr("Extras"), onAdd = onNewCharacter) {
            items(book.extras, key = { it.id }) { person ->
                PersonRow(person, onClick = { onCharacter(person) })
            }
            if (book.extras.isEmpty()) item {
                EmptyLine("Walk-on parts, named so the prose stays consistent.")
            }
        }
        section(tr("Props"), onAdd = onNewProp) {
            items(book.props, key = { it.id }) { prop ->
                SimpleRow(prop.name, prop.summary, prop.tint, onClick = { onProp(prop) })
            }
            if (book.props.isEmpty()) item { EmptyLine("The ring, the letter, the knife in the drawer.") }
        }
        section(tr("Themes"), onAdd = onNewTheme) {
            items(book.themes, key = { it.id }) { theme ->
                SimpleRow(theme.name, theme.statement, 0, onClick = { onTheme(theme) })
            }
            if (book.themes.isEmpty()) item { EmptyLine("What the book is arguing.") }
        }
        section(tr("Places"), onAdd = onNewPlace) {
            items(book.places, key = { it.id }) { place ->
                SimpleRow(
                    place.name, place.summary, place.tint,
                    detail = if (place.x >= 0f) tr("Map") else null,
                    onClick = { onPlace(place) }
                )
            }
            if (book.places.isEmpty()) item { EmptyLine("Where it happens.") }
        }
        item { Spacer(Modifier.height(6.dp)) }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.section(
    title: String,
    onAdd: () -> Unit,
    body: androidx.compose.foundation.lazy.LazyListScope.() -> Unit
) {
    item {
        Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                title.uppercase(), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainer)
                    .clickable { onAdd() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, title, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
    body()
}

@Composable
private fun EmptyLine(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun PersonRow(person: Character, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(tintColour(person.tint, .55f)),
            contentAlignment = Alignment.Center
        ) {
            Text(person.name.take(1).uppercase(), style = MaterialTheme.typography.labelLarge)
        }
        Spacer(Modifier.size(12.dp))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(person.name, style = MaterialTheme.typography.titleSmall)
                if (person.role.isNotBlank()) {
                    Spacer(Modifier.size(8.dp))
                    Text(
                        person.role, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (person.summary.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    person.summary, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SimpleRow(
    name: String,
    summary: String,
    tint: Int,
    detail: String? = null,
    onClick: () -> Unit
) {
    Column(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(7.dp).clip(CircleShape).background(tintColour(tint, 1f)))
            Spacer(Modifier.size(8.dp))
            Text(name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            if (detail != null) {
                Text(
                    detail, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (summary.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(
                summary, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ------------------------------------------------------------------- timeline

@Composable
private fun TimelineList(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEdit: (Event) -> Unit,
    onAdd: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        item {
            Text(
                "Story time, not screen time: the order things happen in the world.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(14.dp))
        }
        itemsIndexed(book.sortedEvents, key = { _, e -> e.id }) { index, event ->
            val events = book.sortedEvents
            Row(Modifier.fillMaxWidth()) {
                // the rail
                Column(Modifier.width(26.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(9.dp).clip(CircleShape)
                            .background(if (index == 0) Sun else MaterialTheme.colorScheme.onSurface.copy(alpha = .3f))
                    )
                    Box(
                        Modifier.width(1.dp).height(if (index == events.lastIndex) 18.dp else 78.dp)
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .1f))
                    )
                }
                Column(
                    Modifier.weight(1f).padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { onEdit(event) }
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(14.dp)
                ) {
                    if (event.whenLabel.isNotBlank()) {
                        Text(
                            event.whenLabel.uppercase(), style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(5.dp))
                    }
                    Text(event.title, style = MaterialTheme.typography.titleSmall)
                    if (event.summary.isNotBlank()) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            event.summary, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(Modifier.padding(top = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                        val chapter = book.chapter(event.chapterId)
                        if (chapter != null) {
                            Text(
                                chapter.title.ifBlank { tr("Untitled chapter") },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            Spacer(Modifier.weight(1f))
                        }
                        Text(
                            "↑", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (index > 0) 1f else .25f),
                            modifier = Modifier.clickable(enabled = index > 0) {
                                model.moveEvent(book.id, event.id, up = true)
                            }
                        )
                        Spacer(Modifier.size(12.dp))
                        Text(
                            "↓", style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (index < events.lastIndex) 1f else .25f
                            ),
                            modifier = Modifier.clickable(enabled = index < events.lastIndex) {
                                model.moveEvent(book.id, event.id, up = false)
                            }
                        )
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(4.dp))
            PillButton(tr("Add event"), onAdd, Icons.Rounded.Add)
        }
    }
}

// ----------------------------------------------------------------------- plot

/**
 * The roadmap of the book: tension across the chapters, then each chapter's own line
 * so the arc and the outline are one screen instead of two.
 */
@Composable
private fun PlotView(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEditSynopsis: (Chapter) -> Unit,
    onOpen: (Chapter) -> Unit
) {
    val ink = MaterialTheme.colorScheme.onSurface
    val arc = book.plotArc
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        item {
            Text(
                tr("Plot arc").uppercase(), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer).padding(12.dp)
            ) {
                if (arc.size < 2) {
                    Text(
                        "Two chapters and a tension each, and this draws itself.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Canvas(Modifier.fillMaxWidth().height(104.dp)) {
                        val stepX = size.width / (arc.size - 1)
                        val top = 8.dp.toPx()
                        val bottom = size.height - 8.dp.toPx()
                        fun y(value: Int) = bottom - ((value - 1) / 4f) * (bottom - top)
                        for (i in 0 until arc.size - 1) {
                            drawLine(
                                color = ink.copy(alpha = .25f),
                                start = Offset(stepX * i, bottom),
                                end = Offset(stepX * (i + 1), bottom),
                                strokeWidth = 1f
                            )
                            drawLine(
                                color = ink,
                                start = Offset(stepX * i, y(arc[i])),
                                end = Offset(stepX * (i + 1), y(arc[i + 1])),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                        arc.forEachIndexed { i, value ->
                            drawCircle(color = ink, radius = 3.5.dp.toPx(), center = Offset(stepX * i, y(value)))
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("1 calm", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("5 peak", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        items(book.sorted, key = { it.id }) { chapter ->
            Column(
                Modifier.fillMaxWidth().padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(15.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    style = MaterialTheme.typography.bodySmall,
                    color = if (chapter.synopsis.isBlank())
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .55f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onEditSynopsis(chapter) }
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // five steps of tension, tapped straight onto the arc
                    (1..5).forEach { step ->
                        val on = step <= chapter.tension
                        Box(
                            Modifier.padding(end = 6.dp).width(26.dp).height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (on) ink.copy(alpha = .75f) else ink.copy(alpha = .12f))
                                .clickable { model.setTension(book.id, chapter.id, if (chapter.tension == step) 0 else step) }
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        tr("Open"), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable { onOpen(chapter) }
                    )
                }
            }
        }
    }
}

// ------------------------------------------------------------------------ map

@Composable
private fun MapView(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onEditPlace: (Place) -> Unit,
    onNewPlace: () -> Unit
) {
    val places = book.placedPlaces
    var dragId by remember { mutableStateOf<String?>(null) }
    var drag by remember { mutableStateOf(Offset.Zero) }

    Column(Modifier.fillMaxSize().padding(horizontal = margin)) {
        Spacer(Modifier.height(10.dp))
        Text(
            if (places.isEmpty()) "Add a place and drop it on the map."
            else tr("Drag a pin to place it."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        BoxWithConstraints(
            Modifier.fillMaxWidth().weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .pointerInput(places) {
                    detectDragGestures(
                        onDragStart = { start ->
                            val hit = places.minByOrNull { place ->
                                val dx = place.x * size.width - start.x
                                val dy = place.y * size.height - start.y
                                dx * dx + dy * dy
                            }
                            if (hit != null) {
                                val dx = hit.x * size.width - start.x
                                val dy = hit.y * size.height - start.y
                                if (dx * dx + dy * dy < (140f * 140f)) {
                                    dragId = hit.id
                                    drag = Offset(hit.x, hit.y)
                                }
                            }
                        },
                        onDrag = { change, amount ->
                            if (dragId != null) {
                                change.consume()
                                drag = Offset(
                                    drag.x + amount.x / size.width,
                                    drag.y + amount.y / size.height
                                )
                            }
                        },
                        onDragEnd = {
                            dragId?.let { id ->
                                model.placeOnMap(
                                    book.id, id,
                                    drag.x.coerceIn(.08f, .92f),
                                    drag.y.coerceIn(.06f, .94f)
                                )
                            }
                            dragId = null
                        },
                        onDragCancel = { dragId = null }
                    )
                }
        ) {
            val w = maxWidth
            val h = maxHeight
            // a faint grid, so the pin positions read as a map and not as scatter
            repeat(4) { i ->
                Box(
                    Modifier.offset(y = h * (i + 1) / 5f).fillMaxWidth().height(1.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .05f))
                )
            }
            repeat(3) { i ->
                Box(
                    Modifier.offset(x = w * (i + 1) / 4f).width(1.dp).height(h)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .05f))
                )
            }
            places.forEach { place ->
                val nx = if (place.id == dragId) drag.x else place.x
                val ny = if (place.id == dragId) drag.y else place.y
                Column(
                    Modifier.width(96.dp)
                        .offset(x = w * nx - 48.dp, y = h * ny - 18.dp)
                        .clickable { onEditPlace(place) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(if (place.id == dragId) 15.dp else 12.dp)
                            .clip(CircleShape)
                            .background(
                                when (place.tint) {
                                    1 -> Sun
                                    2 -> Heart
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                            )
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        place.name, style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface, maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().padding(bottom = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            PillButton(tr("New place"), onNewPlace, Icons.Rounded.Add)
            Spacer(Modifier.weight(1f))
            Text(
                "${places.size}", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ------------------------------------------------------------------ relations

/**
 * The family tree, drawn like a person would draw it on paper: a face per person with
 * their name and role underneath, and a line to everyone they are connected to, with
 * the connection written on the line.
 *
 * Rows are generations, worked out from the parent lines, so a blood family reads top
 * to bottom without the writer placing anything. Everything that is not a parent is a
 * dashed line; the ones with a direction get an arrowhead.
 */
@Composable
private fun RelationsView(
    model: InkModel,
    book: Book,
    margin: androidx.compose.ui.unit.Dp,
    onRelation: (Relation) -> Unit,
    onNewRelation: () -> Unit,
    onPerson: (Character) -> Unit
) {
    val nodes = RelationLayout.tree(book)
    val edges = RelationLayout.edges(book)
    val ink = MaterialTheme.colorScheme.onSurface
    val byId = nodes.associateBy { it.character.id }
    val rows = nodes.groupBy { it.generation }
    val perRow = rows.values.maxOfOrNull { it.size } ?: 1

    val circle = 42.dp
    val nodeWidth = 104.dp
    val rowHeight = 128.dp

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = margin, end = margin, top = 10.dp, bottom = 40.dp)
    ) {
        item {
            Text(
                if (nodes.size < 2) "Two people and a line between them, and the tree draws itself."
                else "Rows are generations. Solid lines are family; the rest are dashed, and named.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }

        if (nodes.size >= 1) {
            item {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val screenWidth = maxWidth
                    // a name needs room; the tree scrolls sideways before it crowds
                    val graphWidth = maxOf(screenWidth, (perRow * 118).dp)
                    val graphHeight = (rows.size.coerceAtLeast(1) * rowHeight.value).dp

                    Box(Modifier.horizontalScroll(rememberScrollState())) {
                        Box(
                            Modifier.width(graphWidth).height(graphHeight)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                        ) {
                            val radius = circle / 2
                            Canvas(Modifier.matchParentSize()) {
                                fun DrawScope.head(from: Offset, to: Offset, colour: Color, width: Float) {
                                    val dx = to.x - from.x
                                    val dy = to.y - from.y
                                    val length = kotlin.math.sqrt(dx * dx + dy * dy)
                                    if (length < 1f) return
                                    val ux = dx / length
                                    val uy = dy / length
                                    val headSize = 8.dp.toPx()
                                    val wing = 0.55f
                                    drawLine(
                                        colour,
                                        to,
                                        Offset(to.x - ux * headSize - uy * headSize * wing,
                                            to.y - uy * headSize + ux * headSize * wing),
                                        width
                                    )
                                    drawLine(
                                        colour,
                                        to,
                                        Offset(to.x - ux * headSize + uy * headSize * wing,
                                            to.y - uy * headSize - ux * headSize * wing),
                                        width
                                    )
                                }

                                // family: elbows, like a tree drawn by hand
                                edges.filter { it.kind == RelKind.Parent }.forEach { relation ->
                                    val parent = byId[relation.fromId] ?: return@forEach
                                    val child = byId[relation.toId] ?: return@forEach
                                    val x1 = parent.x * size.width
                                    val y1 = parent.y * size.height + radius.toPx()
                                    val x2 = child.x * size.width
                                    val y2 = child.y * size.height - radius.toPx()
                                    val midY = (y1 + y2) / 2f
                                    val colour = ink.copy(alpha = .4f)
                                    val stroke = 1.8.dp.toPx()
                                    drawLine(colour, Offset(x1, y1), Offset(x1, midY), stroke)
                                    drawLine(colour, Offset(x1, midY), Offset(x2, midY), stroke)
                                    drawLine(colour, Offset(x2, midY), Offset(x2, y2), stroke)
                                    head(Offset(x2, midY), Offset(x2, y2), colour, stroke)
                                }

                                // everything else: dashed, coloured by what it is
                                edges.filter { it.kind != RelKind.Parent }.forEach { relation ->
                                    val a = byId[relation.fromId] ?: return@forEach
                                    val b = byId[relation.toId] ?: return@forEach
                                    val colour = when (relation.kind) {
                                        RelKind.Married, RelKind.Lover, RelKind.Rival -> Heart.copy(alpha = .6f)
                                        RelKind.Friend -> Sun
                                        RelKind.Mentor -> ink.copy(alpha = .5f)
                                        else -> ink.copy(alpha = .3f)
                                    }
                                    val from = Offset(a.x * size.width, a.y * size.height)
                                    val to = Offset(b.x * size.width, b.y * size.height)
                                    val stroke = 1.4.dp.toPx()
                                    drawLine(
                                        color = colour, start = from, end = to, strokeWidth = stroke,
                                        pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(6.dp.toPx(), 5.dp.toPx())
                                        )
                                    )
                                    if (relation.kind.directional) head(from, to, colour, stroke)
                                }
                            }

                            // the connection written on the line, like the reference
                            edges.forEach { relation ->
                                val a = byId[relation.fromId] ?: return@forEach
                                val b = byId[relation.toId] ?: return@forEach
                                val midX = (a.x + b.x) / 2f
                                val midY = (a.y + b.y) / 2f
                                Box(
                                    Modifier.width(96.dp)
                                        .offset(
                                            x = graphWidth * midX - 48.dp,
                                            y = graphHeight * midY - 9.dp
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        tr(relation.kind.label),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // a face per person
                            nodes.forEach { node ->
                                Column(
                                    Modifier.width(nodeWidth)
                                        .offset(
                                            x = graphWidth * node.x - nodeWidth / 2,
                                            y = graphHeight * node.y - radius
                                        )
                                        .clickable { onPerson(node.character) },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        Modifier.size(circle).clip(CircleShape)
                                            .background(
                                                if (node.character.minor) MaterialTheme.colorScheme.surface
                                                else Sun.copy(alpha = .85f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            node.character.name.take(1).uppercase(),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF3B3524)
                                        )
                                    }
                                    Spacer(Modifier.height(5.dp))
                                    Text(
                                        node.character.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ink, maxLines = 1, overflow = TextOverflow.Ellipsis
                                    )
                                    if (node.character.role.isNotBlank()) {
                                        Text(
                                            node.character.role,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1, overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }

        item {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tr("Relations").uppercase(), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                Text(
                    "${edges.size}", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(edges, key = { it.id }) { relation ->
            val from = book.characters.firstOrNull { it.id == relation.fromId }
            val to = book.characters.firstOrNull { it.id == relation.toId }
            Column(
                Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onRelation(relation) }
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    tr(relation.kind.label), style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${from?.name ?: "?"}  →  ${to?.name ?: "?"}",
                    style = MaterialTheme.typography.bodyLarge, maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (relation.note.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        relation.note, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            PillButton(tr("Add relation"), onNewRelation, Icons.Rounded.Add)
        }
    }
}
