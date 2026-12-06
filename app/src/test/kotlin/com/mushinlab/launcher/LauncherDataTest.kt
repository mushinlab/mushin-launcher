package com.mushinlab.launcher

import com.google.common.truth.Truth.assertThat
import com.mushinlab.launcher.core.apps.NotificationSource
import com.mushinlab.launcher.core.data.repo.SpaceError
import com.mushinlab.launcher.core.model.AppUsage
import com.mushinlab.launcher.core.model.Folder
import com.mushinlab.launcher.core.model.FolderKeys
import com.mushinlab.launcher.core.model.GestureAction
import com.mushinlab.launcher.core.model.HomeTextAlign
import com.mushinlab.launcher.core.model.LaunchHours
import com.mushinlab.launcher.core.model.LauncherSettings
import com.mushinlab.launcher.core.model.LearnedGesture
import com.mushinlab.launcher.core.model.SearchRecent
import com.mushinlab.launcher.core.model.SpaceType
import com.mushinlab.launcher.core.model.SpaceUsage
import com.mushinlab.launcher.core.model.SwipeDirection
import com.mushinlab.launcher.feature.settings.ERR_TAKEN
import com.mushinlab.launcher.feature.settings.ERR_WORK
import org.junit.Test

class LauncherDataTest {
    private val slack = key("slack")
    private val maps = key("maps")
    private val camera = key("camera")
    private val gone = key("gone")
    private val normal = space(1)
    private val work = space(2, SpaceType.WORK)

    private fun data(settings: LauncherSettings = LauncherSettings()) = LauncherData(
        spaces = listOf(normal, work),
        current = normal,
        items = mapOf(normal.id to listOf(slack, gone, maps), work.id to listOf(camera)),
        apps = listOf(slack, maps, camera).associateWith(::entry),
        overrides = mapOf(maps to override(maps, label = "Navigator"), camera to override(camera, hidden = true)),
        settings = settings,
    )

    @Test
    fun homeRowsFollowTheCurrentSpaceAndSkipUninstalledApps() {
        val state = homeState(data(), roleHeld = true, counts = emptyMap(), swipes = emptyMap())

        assertThat(state.rows.map { it.label }).containsExactly("Slack", "Navigator").inOrder()
        assertThat(state.roleMissing).isFalse()
    }

    @Test
    fun folderRowShowsItsNameOrTheDefaultAndSumsItsNotifications() {
        val folder = Folder(5, normal.id, "  ", listOf(slack, maps, gone))
        val withFolder = data(LauncherSettings(notificationCounts = true)).copy(
            items = mapOf(normal.id to listOf(slack, FolderKeys.of(5), FolderKeys.of(6))),
            folders = mapOf(5L to folder),
            untitledFolder = "Folder",
        )
        val counts = mapOf(
            NotificationSource(slack.packageName, slack.userSerial) to 3,
            NotificationSource(maps.packageName, maps.userSerial) to 2,
        )

        val rows = homeState(withFolder, true, counts, emptyMap()).rows

        assertThat(rows.map { it.label }).containsExactly("Slack", "Folder").inOrder()
        assertThat(rows[1].folderId).isEqualTo(5L)
        assertThat(rows[1].notifications).isEqualTo(5)
        assertThat(folderRows(withFolder.copy(folders = mapOf(5L to folder.copy(name = "Banks"))))[5]?.map { it.label })
            .containsExactly("Slack", "Navigator").inOrder()
    }

    @Test
    fun notificationCountsAreShownOnlyWhenTheSettingIsOn() {
        val counts = mapOf(NotificationSource(slack.packageName, slack.userSerial) to 3)

        val off = homeState(data(), true, counts, emptyMap())
        val on = homeState(data(LauncherSettings(notificationCounts = true)), true, counts, emptyMap())

        assertThat(off.rows.first().notifications).isEqualTo(0)
        assertThat(on.rows.first().notifications).isEqualTo(3)
    }

    @Test
    fun swipesAreAttachedToTheirRows() {
        val state = homeState(data(), false, emptyMap(), mapOf(slack to listOf(SwipeDirection.LEFT)))

        assertThat(state.rows.first().swipes).containsExactly(SwipeDirection.LEFT)
        assertThat(state.roleMissing).isTrue()
    }

    @Test
    fun snapshotRestoresTheSameRows() {
        val state = homeState(data(), true, emptyMap(), emptyMap())

        val restored = snapshotState(homeSnapshot(data(), state), roleHeld = true)

        assertThat(restored.rows.map { it.key to it.label }).isEqualTo(state.rows.map { it.key to it.label })
    }

    @Test
    fun textAlignmentReachesHomeAndSurvivesTheSnapshot() {
        val centered = data(LauncherSettings(homeTextAlign = HomeTextAlign.CENTER))
        val state = homeState(centered, true, emptyMap(), emptyMap())

        assertThat(state.textAlign).isEqualTo(HomeTextAlign.CENTER)
        assertThat(snapshotState(homeSnapshot(centered, state), roleHeld = true).textAlign)
            .isEqualTo(HomeTextAlign.CENTER)
    }

    @Test
    fun listOffsetIsAutomaticUntilTheSpaceOrSettingsSaveOne() {
        val auto = homeState(data(), true, emptyMap(), emptyMap())
        val global = homeState(data(LauncherSettings(homeListOffset = 0)), true, emptyMap(), emptyMap())
        val own = homeState(
            data(LauncherSettings(homeListOffset = 0)).copy(current = normal.copy(listOffset = 90)),
            true,
            emptyMap(),
            emptyMap(),
        )

        assertThat(auto.homeListOffset).isNull()
        assertThat(snapshotState(homeSnapshot(data(), auto), roleHeld = true).homeListOffset).isNull()
        assertThat(global.homeListOffset).isEqualTo(0)
        assertThat(own.homeListOffset).isEqualTo(90)
    }

    @Test
    fun homeTakesTheBackgroundLookOfTheCurrentSpace() {
        val styled = normal.copy(backgroundBrightness = -0.3f, backgroundBlur = 0.5f, backgroundRowAlpha = 0.4f)
        val looks = data().copy(spaces = listOf(styled, work), current = styled)

        val state = homeState(looks, true, emptyMap(), emptyMap())
        val other = homeState(looks.copy(current = work), true, emptyMap(), emptyMap())
        val none = homeState(looks.copy(current = null), true, emptyMap(), emptyMap())

        assertThat(state.backgroundBrightness).isEqualTo(-0.3f)
        assertThat(state.backgroundBlur).isEqualTo(0.5f)
        assertThat(state.backgroundRowAlpha).isEqualTo(0.4f)
        assertThat(other.backgroundBrightness).isEqualTo(0f)
        assertThat(other.backgroundBlur).isEqualTo(0f)
        assertThat(other.backgroundRowAlpha).isEqualTo(0.9f)
        assertThat(none.backgroundRowAlpha).isEqualTo(0.9f)
    }

    @Test
    fun settingsShowWhichSpacesHaveABackgroundAndTheirLook() {
        val styled = work.copy(backgroundBrightness = 0.4f, backgroundBlur = 0.2f, backgroundRowAlpha = 0.65f)
        val looks = data().copy(spaces = listOf(normal, styled))

        val state = settingsState(looks, emptyMap(), true, 8, "1.0").withBackgrounds(mapOf(work.id to 3))

        assertThat(state.spaces.single { it.id == normal.id }.hasBackground).isFalse()
        val summary = state.spaces.single { it.id == work.id }
        assertThat(summary.hasBackground).isTrue()
        assertThat(summary.backgroundVersion).isEqualTo(3)
        assertThat(summary.backgroundBrightness).isEqualTo(0.4f)
        assertThat(summary.backgroundBlur).isEqualTo(0.2f)
        assertThat(summary.backgroundRowAlpha).isEqualTo(0.65f)
        assertThat(state.spaces.single { it.id == normal.id }.backgroundRowAlpha).isEqualTo(0.9f)
        assertThat(summary.palette).isEqualTo(work.palette)
    }

    @Test
    fun noSnapshotWithoutACurrentSpace() {
        val state = homeState(data(), true, emptyMap(), emptyMap())

        assertThat(homeSnapshot(data().copy(current = null), state)).isNull()
    }

    @Test
    fun popupMarksTheCurrentSpace() {
        val spaces = popupSpaces(data())

        assertThat(spaces.map { it.id to it.current }).containsExactly(1L to true, 2L to false).inOrder()
        assertThat(popupSpaces(null)).isEmpty()
    }

    @Test
    fun recentKeysAreThoseOfTheCurrentSpaceInLaunchOrder() {
        val recents = mapOf(
            normal.id to listOf(slack, camera, maps).map { SearchRecent(it, 0, 1) },
            work.id to listOf(SearchRecent(gone, 0, 1)),
        )

        assertThat(recentKeys(data(), recents)).containsExactly(slack, camera, maps).inOrder()
        assertThat(recentKeys(data().copy(current = work), recents)).containsExactly(gone)
        assertThat(recentKeys(null, recents)).isEmpty()
    }

    @Test
    fun searchIndexHasEveryAppButListsOnlyVisibleOnes() {
        val index = searchIndex(data())

        assertThat(index.size).isEqualTo(3)
        assertThat(index.alphabetical.map { it.key }).containsExactly(maps, slack).inOrder()
        assertThat(index.alphabetical.single { it.key == maps }.customLabel).isEqualTo("Navigator")
    }

    @Test
    fun settingsStateMarksMissingAppsAndUnknownGestureTargets() {
        val gestures = mapOf(
            SwipeDirection.LEFT to GestureAction.LaunchApp(gone),
            SwipeDirection.RIGHT to GestureAction.LaunchApp(maps),
        )

        val state = settingsState(data(), gestures, roleHeld = true, capacity = 8, versionName = "1.0")

        assertThat(state.spaceItems.getValue(normal.id).single { it.key == gone }.missing).isTrue()
        assertThat(state.gestures.getValue(SwipeDirection.LEFT).appMissing).isTrue()
        assertThat(state.gestures.getValue(SwipeDirection.RIGHT).appLabel).isEqualTo("Navigator")
        assertThat(state.renamed.map { it.custom }).containsExactly("Navigator")
        assertThat(state.spaces.single { it.current }.id).isEqualTo(normal.id)
    }

    @Test
    fun memoryGroupsDrawingsByAppStrongestFirst() {
        val base = settingsState(data(), emptyMap(), true, 8, "1.0")
        val samples = listOf(LearnedGesture("sl", slack, 1.0), LearnedGesture("slk", slack, 3.0))
        val usage = mapOf(slack to AppUsage(slack, 4, 0, 0.0), maps to AppUsage(maps, 9, 0, 0.0))

        val state = base.withMemory(samples, usage, emptyMap())

        assertThat(state.learned.single().drawings.map { it.path }).containsExactly("slk", "sl").inOrder()
        assertThat(state.usage.map { it.label }).containsExactly("Navigator", "Slack").inOrder()
    }

    @Test
    fun AC_84_6_launchMemoryShowsLaunchesPerSpaceAndTheBusiestHour() {
        val base = settingsState(data(), emptyMap(), true, 8, "1.0")
        val hours = List(LaunchHours.HOURS) {
            if (it == 18) {
                3
            } else if (it == 9) {
                1
            } else {
                0
            }
        }
        val usage = mapOf(slack to AppUsage(slack, 4, 0, 0.0, hours))
        val perSpace = mapOf(
            normal.id to listOf(SpaceUsage(normal.id, slack, 1, 0, 0.0)),
            work.id to listOf(SpaceUsage(work.id, slack, 3, 0, 0.0)),
        )

        val row = base.withMemory(emptyList(), usage, perSpace).usage.single()

        assertThat(row.launches).isEqualTo(4)
        assertThat(row.busiestHour).isEqualTo(18)
        assertThat(row.spaces.map { it.name to it.launches })
            .containsExactly(work.name to 3, normal.name to 1).inOrder()
    }

    @Test
    fun spaceErrorsMapToSettingsCodes() {
        assertThat(SpaceError.NameTaken.code()).isEqualTo(ERR_TAKEN)
        assertThat(SpaceError.WorkLimitReached.code()).isEqualTo(ERR_WORK)
    }
}
