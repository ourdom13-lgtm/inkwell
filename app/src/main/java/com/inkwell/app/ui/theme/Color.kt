package com.inkwell.app.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** Ink, sun, and a red for destructive things. Everything else is derived. */
val Ink = Color(0xFF1C1C1E)
val Sun = Color(0xFFFFDC49)
val Heart = Color(0xFFEB606B)

val LocalDark = staticCompositionLocalOf { false }
