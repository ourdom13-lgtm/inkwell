package com.inkwell.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inkwell.app.data.Book
import com.inkwell.app.data.Chapter
import com.inkwell.app.data.countWords
import com.inkwell.app.data.grouped
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.ExportSheet
import com.inkwell.app.ui.components.CastSheet
import com.inkwell.app.ui.components.HistorySheet
import com.inkwell.app.ui.components.WordBar
import com.inkwell.app.ui.components.manuscriptStyle
import com.inkwell.app.ui.theme.Sun
import com.inkwell.app.ui.theme.calmFade
import com.inkwell.app.ui.theme.calmTravel
import com.inkwell.app.ui.theme.noteKey
import com.inkwell.app.ui.theme.noteSharedBounds
import com.inkwell.app.ui.theme.rememberReduceMotion
import com.inkwell.app.viewmodel.InkModel
import kotlinx.coroutines.delay

/**
 * The writing surface.
 *
 * Design decisions worth naming, because they are the ones a writer feels:
 *  - the manuscript is set in a serif in both languages (see [manuscriptStyle]);
 *  - the text sits in a narrow measure (~34 characters is too narrow, full width is
 *    too wide; this is capped at roughly 65 characters whatever the screen size);
 *  - chrome disappears while typing and comes back on a tap, so the "focus" state is
 *    not a mode you enter and forget, it is the default state of writing;
 *  - every keystroke is saved, and the only thing the UI ever says about saving is
 *    one quiet word.
 */
@Composable
fun WriteScreen(
    model: InkModel,
    book: Book,
    chapter: Chapter,
    dirty: Boolean,
    onBack: () -> Unit,
    onExport: (format: String) -> Unit
) {
    var title by remember(chapter.id) { mutableStateOf(chapter.title) }
    var body by remember(chapter.id) { mutableStateOf(TextFieldValue(chapter.body)) }
    var showChrome by remember { mutableStateOf(true) }
    var menu by remember { mutableStateOf(false) }
    var history by remember { mutableStateOf(false) }
    var cast by remember { mutableStateOf(false) }
    var export by remember { mutableStateOf(false) }
    val sessionStart = remember(chapter.id) { chapter.words }
    val focus = remember { FocusRequester() }
    val reduce = rememberReduceMotion()
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val options = model.ink.value.options
    // the title is one step up from the body, so both follow the same two settings
    val bodySize = options.manuscriptSize
    val bodyLine = options.manuscriptLineHeight
    val titleSize = (bodySize * 1.36f).toInt()
    val titleLine = (titleSize * options.lineSpacing.ratio).toInt()

    // Every keystroke goes to the model; it debounces the disk write and skips
    // updates that changed nothing.
    LaunchedEffect(title, body.text) {
        model.writeChapter(book.id, chapter.id, title, body.text)
    }

    // A safety copy when opening a chapter that has not been snapshotted recently —
    // writers lose work to their own edits, not only to crashes.
    LaunchedEffect(chapter.id) {
        val every = options.snapshotIntervalMs
        if (every > 0) {
            val last = book.snapshots.filter { it.chapterId == chapter.id }.maxByOrNull { it.at }
            if (last == null || System.currentTimeMillis() - last.at > every) {
                if (chapter.body.isNotBlank()) model.snapshot(book.id, chapter.id, manual = false)
            }
        }
    }

    // The screen stays lit while the page is open, if the writer asked for that.
    val view = LocalView.current
    DisposableEffect(options.keepAwake) {
        view.keepScreenOn = options.keepAwake
        onDispose { view.keepScreenOn = false }
    }

    // A toolbar that gets out of the way on its own, for writers who would rather not
    // tap the margin every time a sentence starts.
    LaunchedEffect(body.text) {
        if (options.hideChromeOnType && body.text.isNotEmpty()) {
            delay(2200)
            showChrome = false
        }
    }

    // Leaving: flush the debounce and keep a copy of what is on screen.
    DisposableEffect(Unit) {
        onDispose {
            model.writeChapter(book.id, chapter.id, title, body.text)
            model.flush()
        }
    }

    val words = countWords(body.text)
    val sessionWords = (words - sessionStart).coerceAtLeast(0)

    // The page grows out of the chapter row it was opened from.
    Box(
        Modifier.fillMaxSize()
            .noteSharedBounds(noteKey(chapter.id))
            .background(MaterialTheme.colorScheme.background)
    ) {

        Column(
            Modifier.fillMaxSize()
                .statusBarsPadding().navigationBarsPadding().imePadding()
        ) {
            AnimatedVisibility(
                visible = showChrome,
                enter = fadeIn(calmFade()) + slideInVertically(calmTravel()) { -it / 3 },
                exit = fadeOut(calmFade()) + slideOutVertically(calmFade()) { -it / 3 }
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleAction(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back"), {
                        model.writeChapter(book.id, chapter.id, title, body.text)
                        model.flush()
                        onBack()
                    })
                    Column(Modifier.weight(1f).padding(start = 4.dp)) {
                        Text(
                            book.title.ifBlank { tr("Untitled book") },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            when {
                                dirty -> tr("Saving…")
                                else -> tr("Saved")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f)
                        )
                    }
                    // The cast is one tap away, so a writer never has to leave the
                    // chapter to remember who someone is.
                    CircleAction(Icons.Rounded.People, tr("Characters"), { cast = true })
                    CircleAction(Icons.Rounded.Visibility, tr("Focus mode"), { showChrome = false })
                    Box {
                        CircleAction(Icons.Rounded.MoreVert, tr("Book options"), { menu = true })
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text(tr("Take a snapshot")) },
                                leadingIcon = { Icon(Icons.Rounded.PhotoCamera, null) },
                                onClick = {
                                    menu = false
                                    model.snapshot(book.id, chapter.id, manual = true)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Snapshots")) },
                                leadingIcon = { Icon(Icons.Rounded.History, null) },
                                onClick = { menu = false; history = true }
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Export chapter")) },
                                leadingIcon = { Icon(Icons.Rounded.IosShare, null) },
                                onClick = { menu = false; export = true }
                            )
                        }
                    }
                }
            }

            // The page. Tapping the empty margins brings the chrome back.
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll)
                    .clickable(
                        remember { MutableInteractionSource() },
                        indication = null
                    ) { showChrome = !showChrome }
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = manuscriptStyle(size = titleSize, lineHeight = titleLine),
                    cursorBrush = SolidColor(Sun),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Next
                    ),
                    decorationBox = { inner ->
                        Box {
                            if (title.isEmpty()) {
                                Text(
                                    tr("Chapter title"),
                                    style = manuscriptStyle(size = titleSize, lineHeight = titleLine).copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .45f)
                                    )
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(18.dp))
                BasicTextField(
                    value = body,
                    onValueChange = { body = it },
                    textStyle = manuscriptStyle(size = bodySize, lineHeight = bodyLine),
                    cursorBrush = SolidColor(Sun),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Default
                    ),
                    decorationBox = { inner ->
                        Box {
                            if (body.text.isEmpty()) {
                                Text(
                                    tr("Start writing…"),
                                    style = manuscriptStyle(size = bodySize, lineHeight = bodyLine).copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .45f)
                                    )
                                )
                            }
                            inner()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = with(density) { 420.dp })
                        .focusRequester(focus)
                )
                Spacer(Modifier.height(140.dp))
            }
        }

        // footer: the only numbers a writer needs while writing
        AnimatedVisibility(
            visible = showChrome,
            enter = fadeIn(calmFade()), exit = fadeOut(calmFade()),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "${words.grouped()} ${tr("words")}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (sessionWords > 0) {
                    Text(
                        "+${sessionWords.grouped()}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "${(words / 200).coerceAtLeast(1)} ${tr("min")} ${tr("Read time").lowercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .8f)
                )
            }
        }

        // In focus mode a single quiet handle brings the chrome back.
        AnimatedVisibility(
            visible = !showChrome,
            enter = fadeIn(calmFade()), exit = fadeOut(calmFade()),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Box(
                Modifier.navigationBarsPadding().padding(bottom = 18.dp)
                    .size(width = 56.dp, height = 6.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .18f))
                    .clickable { showChrome = true }
            )
        }
    }

    if (cast) CastSheet(book, { cast = false })

    if (history) {
        HistorySheet(
            snapshots = book.snapshots.filter { it.chapterId == chapter.id },
            onDismiss = { history = false },
            onRestore = { snap ->
                model.restore(book.id, chapter.id, snap.id)
                model.book(book.id)?.chapter(chapter.id)?.let { body = TextFieldValue(it.body) }
                history = false
            }
        )
    }
    if (export) ExportSheet({ export = false }) { format -> export = false; onExport(format) }
}

