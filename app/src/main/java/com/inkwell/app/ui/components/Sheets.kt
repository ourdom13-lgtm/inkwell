package com.inkwell.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import com.inkwell.app.data.Snapshot
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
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
fun ExportSheet(onDismiss: () -> Unit, onPick: (Boolean) -> Unit) {
    InkSheet(onDismiss) {
        SheetTitle(tr("Export"), onDismiss)
        ActionRow(tr("Plain text"), { onPick(false) }, detail = ".txt")
        ActionRow(tr("Markdown"), { onPick(true) }, detail = ".md")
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
