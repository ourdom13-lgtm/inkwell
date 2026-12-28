package com.inkwell.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.Character
import com.inkwell.app.data.Event
import com.inkwell.app.data.Prop
import com.inkwell.app.data.RelKind
import com.inkwell.app.data.Relation
import com.inkwell.app.data.Theme
import com.inkwell.app.data.Place
import com.inkwell.app.data.Snapshot
import com.inkwell.app.data.Status
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.theme.Heart
import com.inkwell.app.ui.theme.Sun
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InkSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(top = 20.dp, bottom = 30.dp)
                .heightIn(max = 620.dp).verticalScroll(rememberScrollState()),
            content = content
        )
    }
}

@Composable
fun SheetTitle(title: String, onDismiss: () -> Unit, subtitle: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                title, style = MaterialTheme.typography.titleLarge,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(Modifier.height(3.dp))
                Text(
                    subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            tr("Cancel"), style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp).clickable { onDismiss() }
        )
    }
    Spacer(Modifier.height(18.dp))
}

@Composable
fun ActionRow(label: String, onClick: () -> Unit, danger: Boolean = false, detail: String? = null) {
    Row(
        Modifier.fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                label, style = MaterialTheme.typography.bodyLarge,
                color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            if (detail != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    detail, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun NewBookSheet(onDismiss: () -> Unit, onCreate: (String, String, Int) -> Unit) {
    var title by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    InkSheet(onDismiss) {
        SheetTitle(tr("New book"), onDismiss)
        InkField(tr("Title"), title, { title = it }, placeholder = tr("Untitled book"))
        Spacer(Modifier.height(16.dp))
        InkField(tr("Author"), author, { author = it }, placeholder = tr("Optional"))
        Spacer(Modifier.height(16.dp))
        InkField(tr("Set a word goal"), goal, { g -> goal = g.filter { it.isDigit() }.take(8) },
            placeholder = tr("No goal"))
        Spacer(Modifier.height(22.dp))
        PillButton(
            tr("Create"), { onCreate(title, author, goal.toIntOrNull() ?: 0) },
            enabled = title.isNotBlank()
        )
    }
}

@Composable
fun RenameBookSheet(book: Book, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf(book.title) }
    var author by remember { mutableStateOf(book.author) }
    InkSheet(onDismiss) {
        SheetTitle(tr("Rename"), onDismiss)
        InkField(tr("Title"), title, { title = it }, placeholder = tr("Untitled book"))
        Spacer(Modifier.height(16.dp))
        InkField(tr("Author"), author, { author = it }, placeholder = tr("Optional"))
        Spacer(Modifier.height(22.dp))
        PillButton(tr("Save"), { onSave(title, author) }, enabled = title.isNotBlank())
    }
}

@Composable
fun GoalSheet(book: Book, onDismiss: () -> Unit, onSet: (Int) -> Unit) {
    var goal by remember { mutableStateOf(if (book.goal > 0) book.goal.toString() else "") }
    InkSheet(onDismiss) {
        SheetTitle(tr("Set a word goal"), onDismiss, subtitle = "${book.words.grouped()} ${tr("words")}")
        InkField(tr("Goal"), goal, { g -> goal = g.filter { it.isDigit() }.take(8) }, placeholder = tr("No goal"))
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), { onSet(goal.toIntOrNull() ?: 0) })
            PillButton(tr("No goal"), { onSet(0) },
                tint = MaterialTheme.colorScheme.surfaceContainerHighest)
        }
    }
}

@Composable
fun HistorySheet(
    snapshots: List<Snapshot>,
    onDismiss: () -> Unit,
    onRestore: (Snapshot) -> Unit
) {
    val fmt = remember { SimpleDateFormat("d MMM · HH:mm", Locale.getDefault()) }
    InkSheet(onDismiss) {
        SheetTitle(tr("Snapshots"), onDismiss, subtitle = tr("Restoring replaces the chapter text. A snapshot of the current text is kept first."))
        if (snapshots.isEmpty()) {
            Text(
                tr("No snapshots yet."), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        snapshots.sortedByDescending { it.at }.forEach { snap ->
            ActionRow(
                label = fmt.format(Date(snap.at)),
                detail = "${snap.words.grouped()} ${tr("words")}",
                onClick = { onRestore(snap) }
            )
        }
    }
}

@Composable
fun ExportSheet(onDismiss: () -> Unit, onPick: (String) -> Unit) {
    InkSheet(onDismiss) {
        SheetTitle(tr("Export"), onDismiss)
        ActionRow(tr("Plain text"), { onPick("txt") }, detail = ".txt")
        ActionRow(tr("Markdown"), { onPick("md") }, detail = ".md")
        // The two formats the outside world asks a writer for.
        ActionRow("Word document", { onPick("docx") }, detail = ".docx — for an editor")
        ActionRow("EPUB", { onPick("epub") }, detail = ".epub — for an e-reader")
    }
}

/** Three taps of colour, using only the colours this app already has. */
@Composable
fun TintPicker(selected: Int, onSelect: (Int) -> Unit) {
    val colours = listOf(
        0 to MaterialTheme.colorScheme.onSurface.copy(alpha = .22f),
        1 to Sun,
        2 to Heart
    )
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            tr("Label"), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        colours.forEach { (value, colour) ->
            val on = value == selected
            Box(
                Modifier.size(if (on) 22.dp else 18.dp).clip(CircleShape).background(colour)
                    .clickable { onSelect(value) }
                    .then(
                        if (on) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        else Modifier
                    )
            )
        }
    }
}

@Composable
fun BookSynopsisSheet(
    synopsis: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var text by remember { mutableStateOf(synopsis) }
    InkSheet(onDismiss) {
        SheetTitle(tr("Synopsis"), onDismiss)
        InkField(tr("What is this book about?"), text, { text = it }, singleLine = false)
        Spacer(Modifier.height(22.dp))
        PillButton(tr("Save"), { onSave(text) })
    }
}

@Composable
fun CharacterSheet(
    initial: Character?,
    onDismiss: () -> Unit,
    onSave: (Character) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val editing = initial != null
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var role by remember { mutableStateOf(initial?.role ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var tint by remember { mutableStateOf(initial?.tint ?: 0) }
    var minor by remember { mutableStateOf(initial?.minor ?: false) }
    InkSheet(onDismiss) {
        SheetTitle(if (editing) tr("Character") else tr("New character"), onDismiss)
        InkField(tr("Name"), name, { name = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("Role"), role, { role = it }, placeholder = "Protagonist, antagonist, guide…")
        Spacer(Modifier.height(14.dp))
        TintPicker(tint, { tint = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("One line"), summary, { summary = it }, placeholder = "What you need to remember mid-chapter", singleLine = false)
        Spacer(Modifier.height(14.dp))
        InkField("Notes", notes, { notes = it }, singleLine = false)
        Spacer(Modifier.height(12.dp))
        ActionRow(tr("Extra"), { minor = !minor }, detail = if (minor) "✓" else "—")
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), {
                onSave(
                    (initial ?: Character()).copy(
                        name = name.ifBlank { "Unnamed" }, role = role, summary = summary,
                        notes = notes, tint = tint, minor = minor
                    )
                )
            }, enabled = name.isNotBlank())
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun PlaceSheet(
    initial: Place?,
    onDismiss: () -> Unit,
    onSave: (Place) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    val editing = initial != null
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var tint by remember { mutableStateOf(initial?.tint ?: 0) }
    InkSheet(onDismiss) {
        SheetTitle(if (editing) tr("Place") else tr("New place"), onDismiss)
        InkField(tr("Name"), name, { name = it })
        Spacer(Modifier.height(14.dp))
        TintPicker(tint, { tint = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("One line"), summary, { summary = it }, singleLine = false)
        Spacer(Modifier.height(14.dp))
        InkField("Notes", notes, { notes = it }, singleLine = false)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), {
                onSave(
                    (initial ?: Place()).copy(
                        name = name.ifBlank { "Unnamed" }, summary = summary, notes = notes, tint = tint
                    )
                )
            }, enabled = name.isNotBlank())
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun SynopsisSheet(
    title: String,
    synopsis: String,
    status: Status,
    onDismiss: () -> Unit,
    onSave: (String, Status) -> Unit
) {
    var text by remember { mutableStateOf(synopsis) }
    var state by remember { mutableStateOf(status) }
    InkSheet(onDismiss) {
        SheetTitle(title, onDismiss)
        InkField(tr("One line"), text, { text = it }, singleLine = false)
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Status.entries.forEach { option ->
                val on = option == state
                Box(
                    Modifier.clip(CircleShape)
                        .background(if (on) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceContainerHighest)
                        .clickable { state = option }
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Text(
                        tr(option.label), style = MaterialTheme.typography.labelMedium,
                        color = if (on) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        PillButton(tr("Save"), { onSave(text, state) })
    }
}

@Composable
fun FindReplaceSheet(
    onDismiss: () -> Unit,
    onApply: (find: String, replace: String, matchCase: Boolean) -> Unit
) {
    var find by remember { mutableStateOf("") }
    var replace by remember { mutableStateOf("") }
    var matchCase by remember { mutableStateOf(false) }
    InkSheet(onDismiss) {
        SheetTitle(tr("Find & replace"), onDismiss)
        InkField(tr("Find"), find, { find = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("Replace with"), replace, { replace = it })
        Spacer(Modifier.height(14.dp))
        ActionRow(
            label = tr("Match case"),
            onClick = { matchCase = !matchCase },
            detail = if (matchCase) "Aa" else "aa"
        )
        Spacer(Modifier.height(12.dp))
        PillButton(tr("Replace all"), { onApply(find, replace, matchCase) }, enabled = find.isNotBlank())
    }
}

@Composable
fun PropSheet(
    initial: Prop?,
    onDismiss: () -> Unit,
    onSave: (Prop) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    var tint by remember { mutableStateOf(initial?.tint ?: 0) }
    InkSheet(onDismiss) {
        SheetTitle(if (initial != null) tr("Props") else tr("New prop"), onDismiss)
        InkField(tr("Name"), name, { name = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("One line"), summary, { summary = it }, singleLine = false)
        Spacer(Modifier.height(14.dp))
        TintPicker(tint, { tint = it })
        Spacer(Modifier.height(14.dp))
        InkField("Notes", notes, { notes = it }, singleLine = false)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), {
                onSave(
                    (initial ?: Prop()).copy(
                        name = name.ifBlank { "Unnamed" }, summary = summary, notes = notes, tint = tint
                    )
                )
            }, enabled = name.isNotBlank())
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun ThemeSheet(
    initial: Theme?,
    onDismiss: () -> Unit,
    onSave: (Theme) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var statement by remember { mutableStateOf(initial?.statement ?: "") }
    var notes by remember { mutableStateOf(initial?.notes ?: "") }
    InkSheet(onDismiss) {
        SheetTitle(if (initial != null) tr("Themes") else tr("New theme"), onDismiss)
        InkField(tr("Name"), name, { name = it }, placeholder = "Inheritance, grief, the sea…")
        Spacer(Modifier.height(14.dp))
        InkField(tr("Statement"), statement, { statement = it }, singleLine = false)
        Spacer(Modifier.height(14.dp))
        InkField("Notes", notes, { notes = it }, singleLine = false)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), {
                onSave((initial ?: Theme()).copy(name = name.ifBlank { "Untitled" }, statement = statement, notes = notes))
            }, enabled = name.isNotBlank())
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun EventSheet(
    initial: Event?,
    chapters: List<Chapter>,
    onDismiss: () -> Unit,
    onSave: (Event) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var whenLabel by remember { mutableStateOf(initial?.whenLabel ?: "") }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var chapterId by remember { mutableStateOf(initial?.chapterId ?: "") }
    InkSheet(onDismiss) {
        SheetTitle(if (initial != null) tr("Events") else tr("Add event"), onDismiss)
        InkField(tr("Name"), title, { title = it })
        Spacer(Modifier.height(14.dp))
        InkField(tr("When"), whenLabel, { whenLabel = it }, placeholder = "Day three, before dawn")
        Spacer(Modifier.height(14.dp))
        InkField(tr("One line"), summary, { summary = it }, singleLine = false)
        Spacer(Modifier.height(16.dp))
        // Which chapter it belongs to, kept to numbers so the row of chips stays short.
        Text(
            tr("Chapter"), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("" to "—").plus(chapters.sortedBy { it.order }.map { it.id to "" }).forEachIndexed { index, (id, _) ->
                val on = chapterId == id
                Box(
                    Modifier.clip(CircleShape)
                        .background(
                            if (on) MaterialTheme.colorScheme.onSurface
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        .clickable { chapterId = id }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        if (id.isEmpty()) "—" else "${index}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (on) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(tr("Save"), {
                onSave(
                    (initial ?: Event()).copy(
                        title = title.ifBlank { "Untitled event" }, whenLabel = whenLabel,
                        summary = summary, chapterId = chapterId
                    )
                )
            }, enabled = title.isNotBlank())
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/**
 * Draws one line between two people. Both ends are chosen from the cast, so a relation
 * can never point at nobody.
 */
@Composable
fun RelationSheet(
    initial: Relation?,
    people: List<Character>,
    onDismiss: () -> Unit,
    onSave: (Relation) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var from by remember { mutableStateOf(initial?.fromId ?: "") }
    var to by remember { mutableStateOf(initial?.toId ?: "") }
    var kind by remember { mutableStateOf(initial?.kind ?: RelKind.Parent) }
    var note by remember { mutableStateOf(initial?.note ?: "") }
    InkSheet(onDismiss) {
        SheetTitle(if (initial != null) tr("Relations") else tr("Add relation"), onDismiss)

        @Composable
        fun picker(title: String, selected: String, onPick: (String) -> Unit, exclude: String) {
            Text(
                title.uppercase(), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                people.forEach { person ->
                    val on = person.id == selected
                    val blocked = person.id == exclude
                    Box(
                        Modifier.clip(CircleShape)
                            .background(
                                if (on) MaterialTheme.colorScheme.onSurface
                                else MaterialTheme.colorScheme.surfaceContainerHighest
                            )
                            .clickable(enabled = !blocked) { onPick(person.id) }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            person.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                on -> MaterialTheme.colorScheme.surface
                                blocked -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .3f)
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }

        picker(tr("From"), from, { from = it }, exclude = to)
        picker(tr("To"), to, { to = it }, exclude = from)

        Text(
            tr("Kind").uppercase(), style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RelKind.entries.forEach { option ->
                val on = option == kind
                Box(
                    Modifier.clip(CircleShape)
                        .background(
                            if (on) Sun else MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                        .clickable { kind = option }
                        .padding(horizontal = 14.dp, vertical = 9.dp)
                ) {
                    Text(
                        tr(option.label), style = MaterialTheme.typography.labelMedium,
                        color = if (on) Color(0xFF3B3524) else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        InkField("Notes", note, { note = it }, singleLine = false)
        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(
                tr("Save"),
                { onSave((initial ?: Relation()).copy(fromId = from, toId = to, kind = kind, note = note)) },
                enabled = from.isNotEmpty() && to.isNotEmpty() && from != to
            )
            if (onDelete != null) {
                PillButton(tr("Delete"), onDelete, tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

/** What the writer needs mid-chapter: the cast, one line each, without leaving. */
@Composable
fun CastSheet(book: Book, onDismiss: () -> Unit) {
    InkSheet(onDismiss) {
        SheetTitle(tr("Characters"), onDismiss, subtitle = book.title)
        if (book.characters.isEmpty() && book.places.isEmpty()) {
            Text(
                tr("No characters yet."), style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        book.cast.forEach { person ->
            Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(person.name, style = MaterialTheme.typography.bodyLarge)
                    if (person.role.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            person.role, style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (person.summary.isNotBlank()) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        person.summary, style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        if (book.places.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                tr("Places").uppercase(), style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            book.places.forEach { place ->
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text(place.name, style = MaterialTheme.typography.bodyLarge)
                    if (place.summary.isNotBlank()) {
                        Text(
                            place.summary, style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmSheet(
    title: String,
    body: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    InkSheet(onDismiss) {
        SheetTitle(title, onDismiss)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(confirmLabel, onConfirm, tint = MaterialTheme.colorScheme.error)
            PillButton(tr("Cancel"), onDismiss, tint = MaterialTheme.colorScheme.surfaceContainerHighest)
        }
    }
}
