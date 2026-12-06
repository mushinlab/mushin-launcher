package com.mushinlab.launcher

import com.mushinlab.launcher.core.model.AppKey
import com.mushinlab.launcher.core.model.AppUsage
import com.mushinlab.launcher.core.model.FolderKeys
import com.mushinlab.launcher.core.model.GestureAction
import com.mushinlab.launcher.core.model.LaunchHours
import com.mushinlab.launcher.core.model.LearnedGesture
import com.mushinlab.launcher.core.model.SpaceType
import com.mushinlab.launcher.core.model.SpaceUsage
import com.mushinlab.launcher.core.model.SwipeDirection
import com.mushinlab.launcher.core.search.Alphabet
import com.mushinlab.launcher.feature.settings.EditorItem
import com.mushinlab.launcher.feature.settings.FolderSummary
import com.mushinlab.launcher.feature.settings.GestureSummary
import com.mushinlab.launcher.feature.settings.LearnedApp
import com.mushinlab.launcher.feature.settings.LearnedDrawing
import com.mushinlab.launcher.feature.settings.PickerApp
import com.mushinlab.launcher.feature.settings.RenamedApp
import com.mushinlab.launcher.feature.settings.SettingsUiState
import com.mushinlab.launcher.feature.settings.SpaceLaunches
import com.mushinlab.launcher.feature.settings.SpaceSummary
import com.mushinlab.launcher.feature.settings.UsageRow
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap

internal fun settingsState(
    d: LauncherData,
    gestures: Map<SwipeDirection, GestureAction>,
    roleHeld: Boolean,
    capacity: Int,
    versionName: String,
): SettingsUiState = SettingsUiState(
    settings = d.settings,
    spaces = d.spaces.filterNot { it.type == SpaceType.PRIVATE }.map {
        SpaceSummary(
            id = it.id,
            name = it.name,
            type = it.type,
            preset = it.preset,
            current = it.id == d.current?.id,
            coloredIcons = it.coloredIcons,
            palette = it.palette,
            backgroundBrightness = it.backgroundBrightness,
            backgroundBlur = it.backgroundBlur,
            backgroundRowAlpha = it.backgroundRowAlpha,
        )
    }.toImmutableList(),
    spaceItems = d.spaces.filterNot { it.type == SpaceType.PRIVATE }.associate { space ->
        space.id to d.items[space.id].orEmpty().map { key -> editorItem(d, key) }.toImmutableList()
    }.toImmutableMap(),
    folders = d.folders.mapValues { (id, folder) ->
        FolderSummary(id, folder.name, folder.apps.map { editorItem(d, it) }.toImmutableList())
    }.toImmutableMap(),
    apps = d.apps.values
        .filterNot { it.key in d.hiddenKeys() }
        .map { PickerApp(it.key, d.label(it.key) ?: it.label, d.overrides[it.key]?.hidden == true) }
        .sortedWith(Alphabet.comparator { it.label })
        .toImmutableList(),
    renamed = d.overrides.values
        .filter { it.customLabel != null && it.key in d.apps }
        .map { RenamedApp(it.key, d.apps[it.key]?.label.orEmpty(), it.customLabel.orEmpty()) }
        .toImmutableList(),
    gestures = gestures.mapValues { (_, action) ->
        val key = (action as? GestureAction.LaunchApp)?.key
        GestureSummary(action, key?.let(d::label), key != null && key !in d.apps)
    }.toImmutableMap(),
    capacity = capacity,
    isDefaultLauncher = roleHeld,
    versionName = versionName,
)

private fun editorItem(d: LauncherData, key: AppKey) = EditorItem(
    key = key,
    label = d.label(key) ?: key.packageName,
    hidden = d.overrides[key]?.hidden == true,
    missing = key !in d.apps && FolderKeys.idOf(key)?.let(d.folders::containsKey) != true,
)

internal fun SettingsUiState.withMemory(
    samples: List<LearnedGesture>,
    usage: Map<AppKey, AppUsage>,
    spaceUsage: Map<Long, List<SpaceUsage>>,
): SettingsUiState {
    val labels = apps.associate { it.key to it.label }
    val bySpace = spaceUsage.values.flatten().groupBy { it.key }
    return copy(
        learned = samples.groupBy { it.key }
            .mapNotNull { (key, list) ->
                val label = labels[key] ?: return@mapNotNull null
                val drawings = list.sortedByDescending {
                    it.weight
                }.map { LearnedDrawing(it.path, it.weight, it.shape.toImmutableList()) }
                LearnedApp(key, label, drawings.toImmutableList())
            }
            .sortedWith(Alphabet.comparator { it.label })
            .toImmutableList(),
        usage = usage.values
            .mapNotNull { u -> labels[u.key]?.let { usageRow(u, it, bySpace[u.key].orEmpty()) } }
            .sortedByDescending { it.launches }
            .toImmutableList(),
    )
}

private fun SettingsUiState.usageRow(usage: AppUsage, label: String, perSpace: List<SpaceUsage>): UsageRow {
    val names = spaces.associate { it.id to it.name }
    val launches = perSpace.sortedByDescending { it.launchCount }
        .mapNotNull { u -> names[u.spaceId]?.let { SpaceLaunches(it, u.launchCount) } }
    return UsageRow(usage.key, label, usage.launchCount, launches.toImmutableList(), LaunchHours.busiest(usage.hours))
}

internal fun SettingsUiState.withBackgrounds(versions: Map<Long, Int>): SettingsUiState =
    copy(spaces = spaces.map { it.copy(backgroundVersion = versions[it.id]) }.toImmutableList())
