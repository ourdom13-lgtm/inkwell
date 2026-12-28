package com.inkwell.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.inkwell.app.data.grouped
import com.inkwell.app.ui.theme.Calm
import com.inkwell.app.ui.theme.KhmerSans
import com.inkwell.app.ui.theme.Sun
import com.inkwell.app.ui.theme.calmSpring
import com.inkwell.app.ui.theme.pressScale

/** One margin for every screen, so the app feels like one sheet of paper. */
@Composable
fun pageMargin(): Dp {
    val width = LocalConfiguration.current.screenWidthDp
    return if (width >= 600) 44.dp else 20.dp
}

@Composable
fun HeaderRow(content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = pageMargin(), vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun RowScope.PageTitle(title: String) {
    Text(
        title, style = MaterialTheme.typography.headlineSmall,
        maxLines = 1, modifier = Modifier.weight(1f)
    )
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.primary
) {
    val source = remember { MutableInteractionSource() }
    Row(
        Modifier
            .clip(CircleShape)
            .background(if (enabled) tint else tint.copy(alpha = .3f))
            .pressScale(source, enabled)
            .clickable(source, indication = null, enabled = enabled) { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onPrimary)
        Text(
            text, style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun CircleAction(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier.size(44.dp).clip(CircleShape)
            .pressScale(source, enabled, pressed = .9f)
            .clickable(source, indication = null, enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, description, Modifier.size(23.dp), tint = if (enabled) tint else tint.copy(alpha = .3f))
    }
}

/** The book's switch. Scrolls once there are more sections than fit. */
@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrolls = options.size > 4
    val state = rememberScrollState()
    Row(
        modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .then(if (scrolls) Modifier.horizontalScroll(state) else Modifier)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        options.forEachIndexed { index, label ->
            val on = index == selected
            Box(
                Modifier.then(if (scrolls) Modifier else Modifier.weight(1f))
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (on) Sun else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = if (scrolls) 16.dp else 0.dp, vertical = 9.dp)
                    .then(if (scrolls) Modifier else Modifier.fillMaxWidth()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (on) Color(0xFF3B3524) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

/** A hairline of progress toward the book's word goal. No goal, no bar. */
@Composable
fun WordBar(progress: Float, modifier: Modifier = Modifier, height: Dp = 5.dp) {
    if (progress <= 0f) return
    Box(
        modifier.fillMaxWidth().height(height).clip(CircleShape)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .10f))
    ) {
        Box(
            Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(height).clip(CircleShape)
                .background(Sun)
        )
    }
}

@Composable
fun WordLine(words: Int, chapters: Int? = null, modifier: Modifier = Modifier) {
    val parts = buildList {
        add("${words.grouped()} ${com.inkwell.app.data.Lang.t("words")}")
        if (chapters != null) add("$chapters ${com.inkwell.app.data.Lang.t(if (chapters == 1) "chapter" else "chapters")}")
    }
    Text(
        parts.joinToString("  ·  "), modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    buttonText: String? = null,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // A drawn nib rather than an illustration: it is the app's whole subject.
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(width = 12.dp, height = 38.dp).clip(RoundedCornerShape(6.dp)).background(Sun))
                Spacer(Modifier.height(6.dp))
                Box(Modifier.size(width = 26.dp, height = 6.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = .25f)))
            }
        }
        Spacer(Modifier.height(22.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center
        )
        if (buttonText != null && onClick != null) {
            Spacer(Modifier.height(22.dp))
            PillButton(buttonText, onClick)
        }
        Spacer(Modifier.height(40.dp))
    }
}

/** A labelled field that matches the rest of the app instead of Material's box. */
@Composable
fun InkField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    singleLine: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxWidth()) {
        Text(
            label.uppercase(), style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(7.dp))
        Box(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    placeholder, style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .6f)
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = LocalTextStyle.current.merge(
                    MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface)
                ),
                cursorBrush = SolidColor(Sun),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = if (singleLine) ImeAction.Done else ImeAction.Default
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * The manuscript style: a serif for prose in both languages. Koh Santepheap is
 * bundled anyway for Khmer, and its Latin is a serif, so the writing surface reads
 * like a book instead of like a form.
 */
@Composable
fun manuscriptStyle(size: Int = 19, lineHeight: Int = 32, weight: FontWeight = FontWeight.Normal) =
    TextStyle(
        fontFamily = KhmerSans as FontFamily,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
        fontWeight = weight,
        color = MaterialTheme.colorScheme.onSurface
    )
