package com.mushinlab.launcher.core.model

import java.time.LocalDateTime

/**
 * Brings the home screen back to [spaceId] after [idleMinutes] without touches in the launcher (ADR-0084).
 *
 * It acts at local times from [startMinute] to [endMinute] (minutes of the day; an end before the start crosses
 * midnight, equal values mean the whole day) on [days] (ISO numbers, 1 = Monday .. 7 = Sunday) and, when set,
 * only on dates from [fromDay] to [toDay] (epoch days, inclusive).
 */
data class SpaceSchedule(
    val enabled: Boolean = false,
    val spaceId: Long? = null,
    val startMinute: Int = DEFAULT_START,
    val endMinute: Int = DEFAULT_END,
    val days: Set<Int> = WORK_DAYS,
    val idleMinutes: Int = IDLE_DEFAULT,
    val fromDay: Long? = null,
    val toDay: Long? = null,
) {
    /** Whether [time] falls inside the schedule's dates, days and hours. */
    fun covers(time: LocalDateTime): Boolean {
        val day = time.toLocalDate().toEpochDay()
        val inDates = (fromDay == null || day >= fromDay) && (toDay == null || day <= toDay)
        return inDates && time.dayOfWeek.value in days && coversMinute(time.hour * MINUTES_PER_HOUR + time.minute)
    }

    private fun coversMinute(minute: Int): Boolean = when {
        startMinute == endMinute -> true
        startMinute < endMinute -> minute in startMinute until endMinute
        else -> minute >= startMinute || minute < endMinute
    }

    /** The space to return to at [now] after [idleMs] without touches while [currentId] is shown, or null. */
    fun returnTo(now: LocalDateTime, idleMs: Long, currentId: Long?): Long? {
        val target = spaceId ?: return null
        val due = enabled && target != currentId && idleMs >= idleMinutes * MINUTE_MS && covers(now)
        return target.takeIf { due }
    }

    companion object {
        const val IDLE_MIN = 1
        const val IDLE_MAX = 60
        const val IDLE_DEFAULT = 10
        const val MINUTES_PER_HOUR = 60
        const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR
        const val MINUTE_MS = 60_000L
        private const val DEFAULT_START = 9 * MINUTES_PER_HOUR
        private const val DEFAULT_END = 18 * MINUTES_PER_HOUR
        private const val FIELDS = 8
        val WORK_DAYS = setOf(1, 2, 3, 4, 5)
        val ALL_DAYS = (1..7).toSet()

        /** Stores [schedule] as one line of `;`-separated fields; see [decode]. */
        fun encode(schedule: SpaceSchedule): String = with(schedule) {
            listOf(
                enabled,
                spaceId ?: "",
                startMinute,
                endMinute,
                days.sorted().joinToString(","),
                idleMinutes,
                fromDay ?: "",
                toDay ?: "",
            ).joinToString(";")
        }

        /** Reads a line written by [encode]; anything unreadable gives the default, switched-off schedule. */
        fun decode(raw: String?): SpaceSchedule {
            val parts = raw?.split(';')?.takeIf { it.size == FIELDS } ?: return SpaceSchedule()
            val defaults = SpaceSchedule()
            return SpaceSchedule(
                enabled = parts[0].toBooleanStrictOrNull() ?: false,
                spaceId = parts[1].toLongOrNull(),
                startMinute = parts[2].toIntOrNull()?.takeIf { it in 0 until MINUTES_PER_DAY } ?: defaults.startMinute,
                endMinute = parts[3].toIntOrNull()?.takeIf { it in 0 until MINUTES_PER_DAY } ?: defaults.endMinute,
                days = parts[4].split(',').mapNotNull { it.toIntOrNull() }.filter { it in ALL_DAYS }.toSet()
                    .ifEmpty { defaults.days },
                idleMinutes = parts[5].toIntOrNull()?.coerceIn(IDLE_MIN, IDLE_MAX) ?: defaults.idleMinutes,
                fromDay = parts[6].toLongOrNull(),
                toDay = parts[7].toLongOrNull(),
            )
        }
    }
}
