package com.inkwell.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.CompositionLocalProvider
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.inkwell.app.data.Book
import com.inkwell.app.data.Lang
import com.inkwell.app.data.tr
import com.inkwell.app.perf.TrackSmoothness
import com.inkwell.app.ui.components.EdgeBack
import com.inkwell.app.ui.screens.BookScreen
import com.inkwell.app.ui.screens.LibraryScreen
import com.inkwell.app.ui.screens.SettingsScreen
import com.inkwell.app.ui.screens.WriteScreen
import com.inkwell.app.ui.theme.AgonAppTheme
import com.inkwell.app.ui.theme.LocalNoteMotion
import com.inkwell.app.ui.theme.NoteMotion
import com.inkwell.app.ui.theme.calmFade
import com.inkwell.app.ui.theme.calmTravel
import com.inkwell.app.viewmodel.InkModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable private object LibraryRoute
@Serializable private data class BookRoute(val id: String)
@Serializable private data class WriteRoute(val bookId: String, val chapterId: String)
@Serializable private object SettingsRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val model: InkModel = viewModel()
            val ink by model.ink.collectAsState()
            val loaded by model.loaded.collectAsState()
            val dirty by model.dirty.collectAsState()
            val options = ink.options
            val dark = when (options.appearance) {
                com.inkwell.app.data.Appearance.Light -> false
                com.inkwell.app.data.Appearance.Dark -> true
                com.inkwell.app.data.Appearance.System -> androidx.compose.foundation.isSystemInDarkTheme()
            }
            // The language is read by every tr() call, so it has to be set before
            // anything composes a string.
            Lang.mode = options.language
            AgonAppTheme(darkTheme = dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    Box(Modifier.fillMaxSize().safeDrawingPadding()) {
                        if (loaded) Inkwell(model, dirty)
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        // Whatever is in memory is on disk before the process can be killed.
        (androidx.lifecycle.ViewModelProvider(this)[InkModel::class.java]).flush()
    }
}

@Composable
private fun Inkwell(model: InkModel, dirty: Boolean) {
    val nav = rememberNavController()
    val ink by model.ink.collectAsState()
    val context = LocalContext.current

    // Export goes through the system file picker: no storage permission, and the
    // writer chooses where the manuscript lands.
    // Binary formats mean the payload is bytes, not text; the picker takes any type
    // and the file name carries the real extension.
    var pendingExport by remember { mutableStateOf<ByteArray?>(null) }
    val createFile = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(mimeType = "application/octet-stream")
    ) { uri ->
        val bytes = pendingExport
        pendingExport = null
        if (uri != null && bytes != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out -> out.write(bytes) }
            }
        }
    }
    // Backups: one JSON file the writer keeps, and can read back on a new phone.
    var pendingBackup by remember { mutableStateOf<String?>(null) }
    val saveBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(mimeType = "application/json")
    ) { uri ->
        val text = pendingBackup
        pendingBackup = null
        if (uri != null && text != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(text.toByteArray()) }
            }.onFailure {
                android.widget.Toast.makeText(context, "Could not write the backup", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
    val openBackup = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            val ok = text != null && model.restoreBackup(text)
            model.flush()
            android.widget.Toast.makeText(
                context,
                if (ok) "Backup restored" else "That file is not an Inkwell backup",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    val version = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0.0"
    }

    fun export(book: Book, format: String) {
        val bytes = when (format) {
            "md" -> model.exportText(book, markdown = true).toByteArray()
            "docx" -> model.docx(book)
            "epub" -> model.epub(book)
            else -> model.exportText(book, markdown = false).toByteArray()
        }
        pendingExport = bytes
        createFile.launch(model.fileName(book, format))
    }

    val motionOverride = when (ink.options.motion) {
        com.inkwell.app.data.MotionPref.Reduced -> true
        com.inkwell.app.data.MotionPref.Full -> false
        com.inkwell.app.data.MotionPref.System -> null
    }

    CompositionLocalProvider(com.inkwell.app.ui.theme.LocalMotionOverride provides motionOverride) {

    // Screens move, they do not cross-fade. Navigation's default is a 700ms fade,
    // which has no direction and no weight — it is why the app felt static.
    SharedTransitionLayout {
        val shared = this
        NavHost(
            navController = nav,
            startDestination = LibraryRoute,
            enterTransition = {
                slideInHorizontally(calmTravel()) { it / 8 } + fadeIn(calmFade()) +
                    scaleIn(calmTravel(), initialScale = 0.985f)
            },
            exitTransition = {
                fadeOut(calmFade()) + scaleOut(calmTravel(), targetScale = 0.985f)
            },
            popEnterTransition = {
                fadeIn(calmFade()) + scaleIn(calmTravel(), initialScale = 0.985f)
            },
            popExitTransition = {
                slideOutHorizontally(calmTravel()) { it / 8 } + fadeOut(calmFade())
            }
        ) {
        composable<LibraryRoute> {
            TrackSmoothness("library")
            CompositionLocalProvider(LocalNoteMotion provides NoteMotion(shared, this)) {
            LibraryScreen(
                model = model,
                books = ink.books.sortedByDescending { it.updated },
                onOpen = { book -> nav.navigate(BookRoute(book.id)) },
                onSettings = { nav.navigate(SettingsRoute) }
            )
            }
        }
        composable<BookRoute> { entry ->
            val id = entry.toRoute<BookRoute>().id
            val book = ink.book(id) ?: return@composable
            TrackSmoothness("book")
            CompositionLocalProvider(LocalNoteMotion provides NoteMotion(shared, this)) {
            EdgeBack(onBack = { nav.popBackStack() }) {
                BookScreen(
                    model = model,
                    book = book,
                    onBack = { nav.popBackStack() },
                    onOpenChapter = { chapter -> nav.navigate(WriteRoute(book.id, chapter.id)) },
                    onExport = { format -> export(book, format) }
                )
            }
            }
        }
        // Opening a chapter is a shared element: the row grows into the page and the
        // page shrinks back into the row, so the two screens are one object.
        composable<WriteRoute>(
            enterTransition = { fadeIn(tween(140)) },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(140)) },
            popExitTransition = { fadeOut(tween(140)) }
        ) { entry ->
            val route = entry.toRoute<WriteRoute>()
            val book = ink.book(route.bookId) ?: return@composable
            val chapter = book.chapter(route.chapterId) ?: return@composable
            TrackSmoothness("write")
            CompositionLocalProvider(LocalNoteMotion provides NoteMotion(shared, this)) {
            WriteScreen(
                model = model,
                book = book,
                chapter = chapter,
                dirty = dirty,
                onBack = { nav.popBackStack() },
                onExport = { format ->
                    export(book.copy(chapters = listOf(chapter)), format)
                }
            )
            }
        }
        composable<SettingsRoute> {
            TrackSmoothness("settings")
            CompositionLocalProvider(LocalNoteMotion provides NoteMotion(shared, this)) {
            SettingsScreen(
                options = ink.options,
                version = version,
                librarySummary = model.librarySummary(),
                onBack = { nav.popBackStack() },
                onChange = { block -> model.setOptions(block) },
                onBackup = {
                    pendingBackup = model.backupText()
                    saveBackup.launch("inkwell-backup.json")
                },
                onRestore = { openBackup.launch(arrayOf("application/json", "text/plain", "*/*")) },
                onClearSnapshots = { model.clearSnapshots() },
                onDeleteAll = { model.deleteAllBooks(); nav.popBackStack() }
            )
            }
        }
        }
    }
    }
}
