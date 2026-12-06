package com.mushinlab.launcher.core.model

/** Whether app icons are shown; a shown icon always sits at the end of its row (ADR-0028). */
enum class IconMode { NONE, RIGHT }

/** Clock format; [SYSTEM] follows the device 12/24-hour setting. */
enum class ClockFormat { SYSTEM, H24, H12 }

/** Colour of the clock text: [AUTO] picks white or black from the backdrop, [LIGHT] is white and [DARK] is black. */
enum class ClockInk { AUTO, LIGHT, DARK }

/**
 * How the home screen changes to another space when the change is not a swipe on the bottom bar (ADR-0054):
 * [SLIDE] moves the pages sideways, [FADE] dissolves through the incoming space, [NONE] switches at once.
 */
enum class SpaceTransition { SLIDE, FADE, NONE }

/** Size of home-screen app labels; [sp] is the font size in sp. */
enum class HomeTextSize(val sp: Int) { S(sp = 22), M(sp = 26), L(sp = 30) }

/** Size of the home-screen clock digits; [sp] is the font size in sp (ADR-0036). */
enum class ClockSize(val sp: Int) { S(sp = 56), M(sp = 72), L(sp = 96) }

/** Horizontal alignment of home-screen app labels within their rows. */
enum class HomeTextAlign { START, CENTER, END }

/**
 * Legacy persisted press styles retained for preference compatibility. Visual feedback uses one gradient wave
 * regardless of this value (ADR-0037).
 */
enum class PressFeedback { FLASH, HOLD, ACCENT, DIM, SCALE }

/**
 * Allowed on-screen keyboard width (fraction of the screen width), horizontal position
 * (-1 at the start edge, 1 at the end edge) and lift above the bottom edge, in dp.
 */
object KeyboardFit {
    const val WIDTH_MIN = 0.6f
    const val WIDTH_MAX = 1f
    const val SHIFT_MIN = -1f
    const val SHIFT_MAX = 1f
    const val STEP = 0.05f
    const val LIFT_MAX_DP = 480
}

/** Upper bound of the vertical offset of the home app list, in dp. */
object HomeListOffset {
    const val MAX_DP = 480
}

enum class ClockPosition { START, CENTER, END }

/** Interface font: system default, a bundled variable font, or the device sans-serif-condensed. */
enum class AppFont { SYSTEM, INTER, OPEN_SANS, MONTSERRAT, CONDENSED }

/** Font weight; [value] is the numeric weight (100..900 scale). */
enum class AppFontWeight(val value: Int) { LIGHT(value = 300), REGULAR(value = 400), MEDIUM(value = 500) }

/** Color of the gesture trail; [argb] is null for [ACCENT] and [TEXT], which take the palette color. */
enum class StrokeColor(val argb: Long?) {
    ACCENT(null),
    TEXT(null),
    CORAL(argb = 0xFFFF6B6B),
    ORANGE(argb = 0xFFFF9F43),
    AMBER(argb = 0xFFFFC93C),
    LIME(argb = 0xFFA3E635),
    GREEN(argb = 0xFF34D399),
    TEAL(argb = 0xFF2DD4BF),
    SKY(argb = 0xFF38BDF8),
    BLUE(argb = 0xFF6C8CFF),
    VIOLET(argb = 0xFFA78BFA),
    PINK(argb = 0xFFF472B6),
}

/** Allowed gesture trail width, in dp. */
object StrokeWidth {
    const val MIN_DP = 2
    const val MAX_DP = 12
    const val DEFAULT_DP = 5
}

/**
 * Global preferences, persisted by `SettingsRepository`.
 *
 * [currentSpaceId] null means the normal space. Per-space options (palette, colored icons, list offset,
 * background) live in [Space]; with [sharedTheme] on, a palette or colored icons change applies to every space
 * except the private one. [homeListOffset] null means the home list position is computed automatically.
 */
data class LauncherSettings(
    val currentSpaceId: Long? = null,
    val iconMode: IconMode = IconMode.NONE,
    val clockFormat: ClockFormat = ClockFormat.SYSTEM,
    val showDate: Boolean = true,
    val showClock: Boolean = true,
    val clockSize: ClockSize = ClockSize.M,
    val clockPosition: ClockPosition = ClockPosition.START,
    val clockInk: ClockInk = ClockInk.AUTO,
    val homeListOffset: Int? = null,
    val font: AppFont = AppFont.INTER,
    val fontWeight: AppFontWeight = AppFontWeight.LIGHT,
    val homeTextSize: HomeTextSize = HomeTextSize.M,
    val homeTextAlign: HomeTextAlign = HomeTextAlign.START,
    val strokeWidth: Int = StrokeWidth.DEFAULT_DP,
    val strokeColor: StrokeColor = StrokeColor.ACCENT,
    val notificationCounts: Boolean = false,
    val pressFeedback: PressFeedback = PressFeedback.FLASH,
    val keyboardLayouts: List<String> = listOf("en", "ru"),
    val activeKeyboardLayout: String = "en",
    val keyboardHaptics: Boolean = true,
    val keepGlideDrawing: Boolean = false,
    val keyboardWidth: Float = KeyboardFit.WIDTH_MAX,
    val keyboardShift: Float = 0f,
    val keyboardLift: Int = 0,
    val gestureShiftPenalty: Float = GestureTuning.SHIFT_PENALTY,
    val gestureSuggestMargin: Float = GestureTuning.SUGGEST_MARGIN,
    val gestureInput: Boolean = false,
    val learnHints: Boolean = true,
    val onboardingDone: Boolean = false,
    val privatePinSalt: String? = null,
    val privatePinHash: String? = null,
    val privateHintSeen: Boolean = false,
    val sharedTheme: Boolean = false,
    val spaceTransition: SpaceTransition = SpaceTransition.SLIDE,
    val spaceSchedule: SpaceSchedule = SpaceSchedule(),
)
