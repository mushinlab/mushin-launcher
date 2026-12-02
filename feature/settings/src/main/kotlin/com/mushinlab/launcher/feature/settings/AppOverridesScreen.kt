package com.mushinlab.launcher.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mushinlab.launcher.core.model.AppKey
import com.mushinlab.launcher.core.model.OverrideLimits
import com.mushinlab.launcher.core.ui.Glyph
import com.mushinlab.launcher.core.ui.GlyphButton
import com.mushinlab.launcher.core.ui.LocalMushinColors
import com.mushinlab.launcher.core.ui.MushinType
import com.mushinlab.launcher.core.ui.pressable

@Composable
internal fun AppsSettingsScreen(
    state: SettingsUiState,
    actions: SettingsActions,
    push: (SettingsRoute) -> Unit,
    back: () -> Unit,
) {
    var editing by remember { mutableStateOf<RenamedApp?>(null) }
    SettingsPage(stringResource(R.string.settings_apps), back) {
        SectionHeader(stringResource(R.string.apps_hidden), first = true)
        state.apps.filter { it.hidden }.forEach { app ->
            OverrideRow(app.label, null, "hidden_${app.label}", null) {
                GlyphButton(
                    Glyph.CLOSE,
                    stringResource(R.string.apps_show),
                    LocalMushinColors.current.textSecondary,
                    tag = "unhide_${app.label}",
                ) { actions.apps.setHidden(app.key, false) }
            }
        }
        NavRow(stringResource(R.string.apps_hide_add), tag = "apps_hide_add") { push(SettingsRoute.PickHiddenApp) }
        SectionHeader(stringResource(R.string.apps_renamed))
        state.renamed.forEach { app ->
            OverrideRow(app.custom, app.original, "renamed_${app.custom}", { editing = app }) {
                GlyphButton(
                    Glyph.CLOSE,
                    stringResource(R.string.apps_reset_name),
                    LocalMushinColors.current.textSecondary,
                    tag = "unrename_${app.custom}",
                ) { actions.apps.rename(app.key, null) }
            }
        }
        NavRow(stringResource(R.string.apps_rename_add), tag = "apps_rename_add") {
            push(SettingsRoute.PickRenamedApp)
        }
    }
    editing?.let { app -> AppNameDialog(app.key, app.custom, actions, onDone = { editing = null }) }
}

@Composable
private fun OverrideRow(
    title: String,
    summary: String?,
    tag: String,
    onClick: (() -> Unit)?,
    trailing: @Composable () -> Unit,
) {
    val colors = LocalMushinColors.current
    Row(
        Modifier
            .settingsCard()
            .heightIn(min = 56.dp)
            .let { if (onClick != null) it.pressable(onClick = onClick) else it }
            .testTag(tag)
            .padding(start = CARD_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            BasicText(title, style = MushinType.style(17.sp, colors.textPrimary))
            if (summary != null) {
                Spacer(Modifier.height(2.dp))
                BasicText(summary, style = MushinType.style(14.sp, colors.textSecondary))
            }
        }
        trailing()
    }
}

@Composable
internal fun HideAppPicker(state: SettingsUiState, actions: SettingsActions, back: () -> Unit) {
    var query by remember { mutableStateOf("") }
    SettingsPage(stringResource(R.string.apps_hide_title), back, scrollable = false) {
        FilterField(query) { query = it }
        LazyColumn(Modifier.weight(1f)) {
            items(filterApps(state.apps.filterNot { it.hidden }, query), key = { it.key.id }) { app ->
                NavRow(app.label, tag = "pick_${app.label}") {
                    actions.apps.setHidden(app.key, true)
                    back()
                }
            }
        }
    }
}

@Composable
internal fun RenameAppPicker(state: SettingsUiState, actions: SettingsActions, back: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var naming by remember { mutableStateOf<PickerApp?>(null) }
    val renamed = state.renamed.map { it.key }.toSet()
    SettingsPage(stringResource(R.string.apps_rename_title), back, scrollable = false) {
        FilterField(query) { query = it }
        LazyColumn(Modifier.weight(1f)) {
            items(filterApps(state.apps.filterNot { it.key in renamed }, query), key = { it.key.id }) { app ->
                NavRow(app.label, tag = "pick_${app.label}") { naming = app }
            }
        }
    }
    naming?.let { app ->
        AppNameDialog(app.key, app.label, actions) { saved ->
            naming = null
            if (saved) back()
        }
    }
}

@Composable
private fun AppNameDialog(key: AppKey, current: String, actions: SettingsActions, onDone: (saved: Boolean) -> Unit) {
    TextInputDialog(
        title = stringResource(R.string.apps_name_title),
        initial = current,
        maxLength = OverrideLimits.LABEL_MAX_LENGTH,
        error = null,
        confirm = stringResource(R.string.settings_save),
        onConfirm = { text ->
            actions.apps.rename(key, text.trim().ifEmpty { null })
            onDone(true)
        },
        onDismiss = { onDone(false) },
    )
}
