package com.mushinlab.launcher.core.data.settings

import android.content.Context
import android.content.res.Resources
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.mushinlab.launcher.core.model.GestureTuning
import com.mushinlab.launcher.core.model.HomeListOffset
import com.mushinlab.launcher.core.model.IconMode
import com.mushinlab.launcher.core.model.KeyboardFit
import com.mushinlab.launcher.core.model.KeyboardLanguages
import com.mushinlab.launcher.core.model.LauncherSettings
import com.mushinlab.launcher.core.model.SpaceSchedule
import com.mushinlab.launcher.core.model.StrokeWidth
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Global [LauncherSettings] in a Preferences DataStore. Keys keep their historical names (`current_env_id`).
 *
 * Unknown enum values and out-of-range numbers fall back to defaults or are clamped on read; a corrupt file
 * is replaced with defaults. [loaded] is null until the first read; [settings] substitutes defaults meanwhile.
 * [defaultLayouts] are the keyboard layouts while none are stored; the active layout then defaults to the first.
 */
class SettingsRepository(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope,
    private val defaultLayouts: List<String> = LauncherSettings().keyboardLayouts,
) {
    val loaded: StateFlow<LauncherSettings?> = dataStore.data
        .map { decode(it, defaultLayouts) }
        .stateIn(scope, SharingStarted.Eagerly, null)

    val settings: StateFlow<LauncherSettings> = loaded
        .map { it ?: LauncherSettings() }
        .stateIn(scope, SharingStarted.Eagerly, LauncherSettings())

    /** Atomically applies [transform] to the current settings and stores the result. */
    suspend fun update(transform: (LauncherSettings) -> LauncherSettings) {
        dataStore.edit { prefs ->
            val next = transform(decode(prefs, defaultLayouts))
            encode(next, prefs)
        }
    }

    /** The global background visibility of versions before ADR-0020, or null when it is not stored. */
    suspend fun legacyBackgroundOpacity(): Float? = dataStore.data.first()[LEGACY_BACKGROUND_OPACITY]

    /** Removes the global background visibility of versions before ADR-0020. */
    suspend fun dropLegacyBackgroundOpacity() {
        dataStore.edit { it.remove(LEGACY_BACKGROUND_OPACITY) }
    }

    companion object {
        const val FILE_NAME = "settings"

        /**
         * Creates the repository backed by the app's `settings` DataStore file. Keyboard layouts default to the
         * layout of the device language plus English ([KeyboardLanguages.defaultsFor]).
         */
        fun create(context: Context, scope: CoroutineScope): SettingsRepository = SettingsRepository(
            dataStore(scope) { context.preferencesDataStoreFile(FILE_NAME) },
            scope,
            KeyboardLanguages.defaultsFor(Resources.getSystem().configuration.locales[0].language),
        )

        internal fun dataStore(scope: CoroutineScope, file: () -> File): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                migrations = listOf(ListOffsetAutoMigration),
                scope = scope,
                produceFile = file,
            )

        private const val LEGACY_ICONS_LEFT = "LEFT"

        internal val CURRENT_SPACE_ID = longPreferencesKey("current_env_id")
        internal val ICON_MODE = stringPreferencesKey("icon_mode")
        internal val CLOCK_FORMAT = stringPreferencesKey("clock_format")
        internal val SHOW_DATE = booleanPreferencesKey("show_date")
        internal val SHOW_CLOCK = booleanPreferencesKey("show_clock")
        internal val CLOCK_SIZE = stringPreferencesKey("clock_size")
        internal val CLOCK_POSITION = stringPreferencesKey("clock_position")
        internal val CLOCK_INK = stringPreferencesKey("clock_ink")
        internal val PRIVATE_PIN_SALT = stringPreferencesKey("private_pin_salt")
        internal val PRIVATE_PIN_HASH = stringPreferencesKey("private_pin_hash")
        internal val PRIVATE_HINT_SEEN = booleanPreferencesKey("private_hint_seen")
        internal val SHARED_THEME = booleanPreferencesKey("shared_theme")
        internal val SPACE_TRANSITION = stringPreferencesKey("space_transition")
        internal val FONT = stringPreferencesKey("font")
        internal val FONT_WEIGHT = stringPreferencesKey("font_weight")
        internal val HOME_TEXT_SIZE = stringPreferencesKey("home_text_size")
        internal val HOME_TEXT_ALIGN = stringPreferencesKey("home_text_align")
        internal val STROKE_WIDTH = intPreferencesKey("stroke_width")
        internal val STROKE_COLOR = stringPreferencesKey("stroke_color")
        internal val LEGACY_BACKGROUND_OPACITY = floatPreferencesKey("background_opacity")
        internal val NOTIFICATION_COUNTS = booleanPreferencesKey("notification_counts")
        internal val PRESS_FEEDBACK = stringPreferencesKey("press_feedback")
        internal val KB_LAYOUTS = stringPreferencesKey("kb_layouts")
        internal val KB_ACTIVE_LAYOUT = stringPreferencesKey("kb_active_layout")
        internal val KB_HAPTICS = booleanPreferencesKey("kb_haptics")
        internal val KB_WIDTH = floatPreferencesKey("kb_width")
        internal val KB_SHIFT = floatPreferencesKey("kb_shift")
        internal val KB_LIFT = intPreferencesKey("kb_lift")
        internal val HOME_LIST_OFFSET = intPreferencesKey("home_list_offset")
        internal val GESTURE_SHIFT_PENALTY = floatPreferencesKey("gesture_shift_penalty")
        internal val GESTURE_SUGGEST_MARGIN = floatPreferencesKey("gesture_suggest_margin")
        internal val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        internal val GESTURE_INPUT = booleanPreferencesKey("gesture_input")
        internal val LEARN_HINTS = booleanPreferencesKey("learn_hints")
        internal val KEEP_GLIDE_DRAWING = booleanPreferencesKey("keep_glide_drawing")
        internal val SPACE_SCHEDULE = stringPreferencesKey("space_schedule")

        internal fun decode(prefs: Preferences, defaultLayouts: List<String>): LauncherSettings {
            val defaults = LauncherSettings()
            val layouts = decodeLayouts(prefs[KB_LAYOUTS]) ?: defaultLayouts
            return LauncherSettings(
                currentSpaceId = prefs[CURRENT_SPACE_ID],
                iconMode = iconMode(prefs[ICON_MODE], defaults.iconMode),
                clockFormat = enumOr(prefs[CLOCK_FORMAT], defaults.clockFormat),
                showDate = prefs.valueOr(SHOW_DATE, defaults.showDate),
                showClock = prefs.valueOr(SHOW_CLOCK, defaults.showClock),
                clockSize = enumOr(prefs[CLOCK_SIZE], defaults.clockSize),
                clockPosition = enumOr(prefs[CLOCK_POSITION], defaults.clockPosition),
                clockInk = enumOr(prefs[CLOCK_INK], defaults.clockInk),
                font = enumOr(prefs[FONT], defaults.font),
                fontWeight = enumOr(prefs[FONT_WEIGHT], defaults.fontWeight),
                homeTextSize = enumOr(prefs[HOME_TEXT_SIZE], defaults.homeTextSize),
                homeTextAlign = enumOr(prefs[HOME_TEXT_ALIGN], defaults.homeTextAlign),
                strokeWidth = prefs.valueOr(STROKE_WIDTH, defaults.strokeWidth)
                    .coerceIn(StrokeWidth.MIN_DP, StrokeWidth.MAX_DP),
                strokeColor = enumOr(prefs[STROKE_COLOR], defaults.strokeColor),
                notificationCounts = prefs.valueOr(NOTIFICATION_COUNTS, defaults.notificationCounts),
                pressFeedback = enumOr(prefs[PRESS_FEEDBACK], defaults.pressFeedback),
                keyboardLayouts = layouts,
                activeKeyboardLayout = prefs.valueOr(KB_ACTIVE_LAYOUT, layouts.first()),
                keyboardHaptics = prefs.valueOr(KB_HAPTICS, defaults.keyboardHaptics),
                keepGlideDrawing = prefs.valueOr(KEEP_GLIDE_DRAWING, defaults.keepGlideDrawing),
                keyboardWidth = prefs.finiteOr(KB_WIDTH, defaults.keyboardWidth)
                    .coerceIn(KeyboardFit.WIDTH_MIN, KeyboardFit.WIDTH_MAX),
                keyboardShift = prefs.finiteOr(KB_SHIFT, defaults.keyboardShift)
                    .coerceIn(KeyboardFit.SHIFT_MIN, KeyboardFit.SHIFT_MAX),
                keyboardLift = prefs.valueOr(KB_LIFT, defaults.keyboardLift).coerceIn(0, KeyboardFit.LIFT_MAX_DP),
                homeListOffset = prefs[HOME_LIST_OFFSET]?.coerceIn(0, HomeListOffset.MAX_DP),
                gestureShiftPenalty = prefs.finiteOr(GESTURE_SHIFT_PENALTY, defaults.gestureShiftPenalty)
                    .coerceIn(GestureTuning.SHIFT_PENALTY_MIN, GestureTuning.SHIFT_PENALTY_MAX),
                gestureSuggestMargin = prefs.finiteOr(GESTURE_SUGGEST_MARGIN, defaults.gestureSuggestMargin)
                    .coerceIn(GestureTuning.SUGGEST_MARGIN_MIN, GestureTuning.SUGGEST_MARGIN_MAX),
                onboardingDone = prefs.valueOr(ONBOARDING_DONE, defaults.onboardingDone),
                privatePinSalt = prefs[PRIVATE_PIN_SALT],
                privatePinHash = prefs[PRIVATE_PIN_HASH],
                privateHintSeen = prefs.valueOr(PRIVATE_HINT_SEEN, defaults.privateHintSeen),
                sharedTheme = prefs.valueOr(SHARED_THEME, defaults.sharedTheme),
                spaceTransition = enumOr(prefs[SPACE_TRANSITION], defaults.spaceTransition),
                gestureInput = prefs.valueOr(GESTURE_INPUT, defaults.gestureInput),
                learnHints = prefs.valueOr(LEARN_HINTS, defaults.learnHints),
                spaceSchedule = SpaceSchedule.decode(prefs[SPACE_SCHEDULE]),
            )
        }

        private fun encode(settings: LauncherSettings, prefs: MutablePreferences) {
            val spaceId = settings.currentSpaceId
            if (spaceId == null) prefs.remove(CURRENT_SPACE_ID) else prefs[CURRENT_SPACE_ID] = spaceId
            prefs[ICON_MODE] = settings.iconMode.name
            prefs[CLOCK_FORMAT] = settings.clockFormat.name
            prefs[SHOW_DATE] = settings.showDate
            prefs[SHOW_CLOCK] = settings.showClock
            prefs[CLOCK_SIZE] = settings.clockSize.name
            prefs[CLOCK_POSITION] = settings.clockPosition.name
            prefs[CLOCK_INK] = settings.clockInk.name
            prefs[FONT] = settings.font.name
            prefs[FONT_WEIGHT] = settings.fontWeight.name
            prefs[HOME_TEXT_SIZE] = settings.homeTextSize.name
            prefs[HOME_TEXT_ALIGN] = settings.homeTextAlign.name
            prefs[STROKE_WIDTH] = settings.strokeWidth
            prefs[STROKE_COLOR] = settings.strokeColor.name
            prefs[NOTIFICATION_COUNTS] = settings.notificationCounts
            prefs[PRESS_FEEDBACK] = settings.pressFeedback.name
            prefs[KB_LAYOUTS] = settings.keyboardLayouts.joinToString(",")
            prefs[KB_ACTIVE_LAYOUT] = settings.activeKeyboardLayout
            prefs[KB_HAPTICS] = settings.keyboardHaptics
            prefs[KEEP_GLIDE_DRAWING] = settings.keepGlideDrawing
            prefs[KB_WIDTH] = settings.keyboardWidth
            prefs[KB_SHIFT] = settings.keyboardShift
            prefs[KB_LIFT] = settings.keyboardLift
            val listOffset = settings.homeListOffset
            if (listOffset == null) prefs.remove(HOME_LIST_OFFSET) else prefs[HOME_LIST_OFFSET] = listOffset
            prefs[GESTURE_SHIFT_PENALTY] = settings.gestureShiftPenalty
            prefs[GESTURE_SUGGEST_MARGIN] = settings.gestureSuggestMargin
            prefs[ONBOARDING_DONE] = settings.onboardingDone
            settings.privatePinSalt?.let { prefs[PRIVATE_PIN_SALT] = it } ?: prefs.remove(PRIVATE_PIN_SALT)
            settings.privatePinHash?.let { prefs[PRIVATE_PIN_HASH] = it } ?: prefs.remove(PRIVATE_PIN_HASH)
            prefs[PRIVATE_HINT_SEEN] = settings.privateHintSeen
            prefs[SHARED_THEME] = settings.sharedTheme
            prefs[SPACE_TRANSITION] = settings.spaceTransition.name
            prefs[GESTURE_INPUT] = settings.gestureInput
            prefs[LEARN_HINTS] = settings.learnHints
            prefs[SPACE_SCHEDULE] = SpaceSchedule.encode(settings.spaceSchedule)
        }

        private fun <T> Preferences.valueOr(key: Preferences.Key<T>, default: T): T = this[key] ?: default

        private fun Preferences.finiteOr(key: Preferences.Key<Float>, default: Float): Float =
            this[key]?.takeIf { it.isFinite() } ?: default

        private fun decodeLayouts(raw: String?): List<String>? = raw
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.takeIf { it.isNotEmpty() }

        private fun iconMode(raw: String?, default: IconMode): IconMode =
            if (raw == LEGACY_ICONS_LEFT) IconMode.RIGHT else enumOr(raw, default)

        private inline fun <reified E : Enum<E>> enumOr(raw: String?, default: E): E =
            raw?.let { value -> enumValues<E>().firstOrNull { it.name == value } } ?: default
    }
}
