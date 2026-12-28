package com.inkwell.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.inkwell.app.data.Appearance
import com.inkwell.app.data.Language
import com.inkwell.app.data.Options
import com.inkwell.app.data.tr
import com.inkwell.app.ui.components.CircleAction
import com.inkwell.app.ui.components.InkField
import com.inkwell.app.ui.components.pageMargin
import com.inkwell.app.ui.theme.Sun
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@Composable
fun SettingsScreen(options: Options, onBack: () -> Unit, onChange: ((Options) -> Options) -> Unit) {
    val margin = pageMargin()
    var goal by remember(options.dailyGoal) { mutableStateOf(options.dailyGoal.toString()) }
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
            Section(tr("Language"))
            ChoiceRow(
                options.language, Language.entries, { it.label().let { label -> tr(label) } },
                { onChange { o -> o.copy(language = it) } }
            )

            Spacer(Modifier.height(24.dp))
            Section(tr("Appearance"))
            ChoiceRow(
                options.appearance, Appearance.entries, { tr(it.label) },
                { onChange { o -> o.copy(appearance = it) } }
            )

            Spacer(Modifier.height(24.dp))
            Section(tr("Daily goal"))
            InkField(
                tr("Daily goal"), goal, { g ->
                    goal = g.filter { it.isDigit() }.take(5)
                    onChange { o -> o.copy(dailyGoal = goal.toIntOrNull() ?: 0) }
                },
                placeholder = "500"
            )

            Spacer(Modifier.height(32.dp))
            Section(tr("About"))
            Text(
                tr("Offline. No account. Your words stay on this device."),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Text("Inkwell 0.1", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .7f))
            Spacer(Modifier.height(60.dp))
        }
    }
}

@Composable
private fun Section(title: String) {
    Text(
        title.uppercase(), style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Spacer(Modifier.height(8.dp))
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
            Row(
                Modifier.weight(1f)
                    .clip(CircleShape)
                    .background(if (on) Sun else androidx.compose.ui.graphics.Color.Transparent)
                    .clickable { onPick(value) }
                    .padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    label(value),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun Language.label(): String = when (this) {
    Language.System -> "System"
    Language.English -> "English"
    Language.Khmer -> "Khmer"
}
