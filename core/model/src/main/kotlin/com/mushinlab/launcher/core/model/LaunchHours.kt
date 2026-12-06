package com.mushinlab.launcher.core.model

/** Launch counts of an app per local hour of the day, stored as [HOURS] comma-separated numbers (ADR-0084). */
object LaunchHours {
    const val HOURS = 24

    /** Counts from [raw]; an empty or damaged value gives all zeros. */
    fun decode(raw: String): List<Int> =
        raw.split(',').map { it.toIntOrNull() ?: -1 }.takeIf { list -> list.size == HOURS && list.all { it >= 0 } }
            ?: List(HOURS) { 0 }

    /** [raw] with one more launch at [hour] (0..23). */
    fun add(raw: String, hour: Int): String =
        decode(raw).mapIndexed { i, count -> if (i == hour) count + 1 else count }.joinToString(",")

    /** The hour with the most launches, the earliest one on ties; null when no launch was recorded. */
    fun busiest(counts: List<Int>): Int? = counts.indices.maxByOrNull { counts[it] }?.takeIf { counts[it] > 0 }
}
