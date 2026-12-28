package com.inkwell.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Appearance
import com.inkwell.app.data.Language
import com.inkwell.app.data.LineSpacing
import com.inkwell.app.data.MotionPref
import com.inkwell.app.data.Options
import com.inkwell.app.data.SnapshotCadence
import com.inkwell.app.data.TextScale
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.ConfirmSheet
import com.inkwell.app.ui.components.InkField
import com.inkwell.app.ui.components.InkSheet
import com.inkwell.app.ui.components.PillButton
import com.inkwell.app.ui.components.SheetTitle
import com.inkwell.app.ui.components.manuscriptStyle
import com.inkwell.app.ui.components.pageMargin
import com.inkwell.app.ui.theme.Sun

/**
 * Every switch the writer owns. Nothing here is decorative: each row changes something
 * the app actually does, and the two that destroy work ask first.
 */
@Composable
fun SettingsScreen(
    options: Options,
    version: String,
    librarySummary: String,
    onBack: () -> Unit,
    onChange: ((Options) -> Options) -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onClearSnapshots: () -> Unit,
    onDeleteAll: () -> Unit
) {
    val margin = pageMargin()
    val context = LocalContext.current
    var goal by remember(options.dailyGoal) { mutableStateOf(options.dailyGoal.toString()) }
    var whatsNew by remember { mutableStateOf(false) }
    var privacy by remember { mutableStateOf(false) }
    var licences by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDeleteAll by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = margin - 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircleAction(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back"), onBack)
            Text(
                tr("Settings"), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Column(Modifier.fillMaxWidth().padding(horizontal = margin)) {

            // ------------------------------------------------------------ writing
            Section(tr("Writing"))

            Label(tr("Text size"))
            ChoiceRow(
                options.textScale, TextScale.entries, { tr(it.label) },
                { onChange { o -> o.copy(textScale = it) } }
            )
            Spacer(Modifier.height(14.dp))

            Label(tr("Line spacing"))
            ChoiceRow(
                options.lineSpacing, LineSpacing.entries, { tr(it.label) },
                { onChange { o -> o.copy(lineSpacing = it) } }
            )
            Spacer(Modifier.height(12.dp))

            // a live page, so the two settings above are not abstract
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer)
                    .padding(16.dp)
            ) {
                Text(
                    "The bus left before the market woke.",
                    style = manuscriptStyle(
                        size = options.manuscriptSize,
                        lineHeight = options.manuscriptLineHeight
                    ),
                    maxLines = 3
                )
            }
            Spacer(Modifier.height(18.dp))

            InkField(
                tr("Daily goal"), goal, { g ->
                    goal = g.filter { it.isDigit() }.take(5)
                    onChange { o -> o.copy(dailyGoal = goal.toIntOrNull() ?: 0) }
                },
                placeholder = "500"
            )
            Spacer(Modifier.height(16.dp))

            Label(tr("Auto-snapshot"))
            ChoiceRow(
                options.snapshots, SnapshotCadence.entries, { tr(it.label) },
                { onChange { o -> o.copy(snapshots = it) } }
            )
            Spacer(Modifier.height(14.dp))

            ToggleRow(
                title = tr("Keep the screen awake"),
                detail = "While a chapter is open, so the page does not dim mid-sentence.",
                checked = options.keepAwake,
                onChange = { on -> onChange { it.copy(keepAwake = on) } }
            )
            ToggleRow(
                title = tr("Hide the toolbar while typing"),
                detail = "It comes back when you stop, or when you tap the margin.",
                checked = options.hideChromeOnType,
                onChange = { on -> onChange { it.copy(hideChromeOnType = on) } }
            )

            // --------------------------------------------------------- appearance
            Spacer(Modifier.height(22.dp))
            Section(tr("Appearance"))
            Label(tr("Theme"))
            ChoiceRow(
                options.appearance, Appearance.entries, { tr(it.label) },
                { onChange { o -> o.copy(appearance = it) } }
            )
            Spacer(Modifier.height(14.dp))

            Label(tr("Reduce motion"))
            ChoiceRow(
                options.motion, MotionPref.entries, { tr(it.label) },
                { onChange { o -> o.copy(motion = it) } }
            )
            Spacer(Modifier.height(14.dp))

            // ----------------------------------------------------------- language
            Section(tr("Language"))
            ChoiceRow(
                options.language, Language.entries, { tr(it.label()) },
                { onChange { o -> o.copy(language = it) } }
            )

            // --------------------------------------------------------------- data
            Spacer(Modifier.height(22.dp))
            Section(tr("Your words"))
            Text(
                librarySummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            ActionRow(
                title = tr("Back up everything"),
                detail = "One file you can keep wherever you trust.",
                onClick = onBackup
            )
            ActionRow(
                title = tr("Restore from a backup"),
                detail = "Replaces the library with the file you pick.",
                onClick = onRestore
            )
            ActionRow(
                title = tr("Clear snapshots"),
                detail = "Keeps your text; loses the older versions of it.",
                onClick = { confirmClear = true }
            )
            ActionRow(
                title = tr("Delete every book"),
                detail = "Not recoverable. Take a backup first.",
                danger = true,
                onClick = { confirmDeleteAll = true }
            )

            // -------------------------------------------------------------- about
            Spacer(Modifier.height(22.dp))
            Section(tr("About"))
            ActionRow(tr("What's new"), "Inkwell $version", onClick = { whatsNew = true })
            ActionRow(tr("Privacy"), tr("Offline. No account."), onClick = { privacy = true })
            ActionRow(tr("Licences"), "Koh Santepheap · DM Sans · Compose", onClick = { licences = true })
            ActionRow(
                tr("Share Inkwell"),
                "Tell another writer.",
                onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(
                            Intent.EXTRA_TEXT,
                            "Inkwell — a quiet writing app for novels. Offline, no account: " +
                                "https://github.com/ourdom13-lgtm/inkwell"
                        )
                    }
                    context.startActivity(Intent.createChooser(send, null))
                }
            )
            ActionRow(
                tr("Open source"),
                "github.com/ourdom13-lgtm/inkwell",
                onClick = {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/ourdom13-lgtm/inkwell")
                            )
                        )
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Inkwell $version · made to be read back",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f)
            )
            Spacer(Modifier.height(60.dp))
        }
    }

    if (whatsNew) {
        InkSheet({ whatsNew = false }) {
            SheetTitle(tr("What's new"), { whatsNew = false }, subtitle = "Inkwell $version")
            ChangelogRow("1.1", "Character relations: a family tree with labelled lines.")
            ChangelogRow("1.0", "Bible, timeline, plot arc and map. The plotting suite.")
            ChangelogRow("0.3", "The project front page, and colour labels.")
            ChangelogRow("0.2", "Characters and places, outline, find & replace, DOCX and EPUB.")
            ChangelogRow("0.1", "Chapters, word counts, snapshots, Khmer and English.")
            Spacer(Modifier.height(20.dp))
            PillButton(tr("Done"), { whatsNew = false })
        }
    }
    if (privacy) {
        InkSheet({ privacy = false }) {
            SheetTitle(tr("Privacy"), { privacy = false })
            Body("Inkwell has no account, no server and no analytics. Everything you type is " +
                "written to one file inside this app's storage, and a backup only leaves the " +
                "device when you export it yourself.")
            Spacer(Modifier.height(12.dp))
            Body("No spell-check or dictionary is uploaded; nothing in this app makes a " +
                "network call while you write.")
            Spacer(Modifier.height(20.dp))
            PillButton(tr("Done"), { privacy = false })
        }
    }
    if (licences) {
        InkSheet({ licences = false }) {
            SheetTitle(tr("Licences"), { licences = false })
            Body("Koh Santepheap — SIL Open Font License. The Khmer face this app is built around.")
            Spacer(Modifier.height(10.dp))
            Body("DM Sans — SIL Open Font License. The interface face.")
            Spacer(Modifier.height(10.dp))
            Body("Jetpack Compose and AndroidX — Apache License 2.0.")
            Spacer(Modifier.height(20.dp))
            PillButton(tr("Done"), { licences = false })
        }
    }
    if (confirmClear) {
        ConfirmSheet(
            title = tr("Clear snapshots"),
            body = tr("Older versions of every chapter are deleted. Your current text stays."),
            confirmLabel = tr("Clear"),
            onDismiss = { confirmClear = false },
            onConfirm = { confirmClear = false; onClearSnapshots() }
        )
    }
    if (confirmDeleteAll) {
        ConfirmSheet(
            title = tr("Delete every book"),
            body = tr("Every book, chapter and snapshot goes. This cannot be undone."),
            confirmLabel = tr("Delete"),
            onDismiss = { confirmDeleteAll = false },
            onConfirm = { confirmDeleteAll = false; onDeleteAll() }
        )
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title.uppercase(), style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun Label(title: String) {
    Text(
        title, style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface
    )
    Spacer(Modifier.height(7.dp))
}

@Composable
private fun Body(text: String) {
    Text(
        text, style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ToggleRow(
    title: String,
    detail: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onChange(!checked) }
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(start = 15.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(3.dp))
            Text(
                detail, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ActionRow(
    title: String,
    detail: String,
    danger: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 8.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() }
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 15.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title, style = MaterialTheme.typography.bodyLarge,
                color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(3.dp))
            Text(
                detail, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            "→", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .5f)
        )
    }
}

@Composable
private fun ChangelogRow(version: String, line: String) {
    Row(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(
            version, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(38.dp)
        )
        Text(
            line, style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun <T> ChoiceRow(
    selected: T,
    values: List<T>,
    label: (T) -> String,
    onPick: (T) -> Unit
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        values.forEach { value ->
            val on = value == selected
            Box(
                Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                    .background(if (on) Sun else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onPick(value) }
                    .padding(vertical = 11.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label(value),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (on) androidx.compose.ui.graphics.Color(0xFF3B3524)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}
