package com.epee0202.lexi.data.repository

import java.time.LocalDate
import kotlin.math.roundToInt

object StreakCalculator {
    /**
     * Calculates consecutive study days ending on [today], or ending on yesterday
     * if the user hasn't recorded an activity yet today.
     */
    fun calculateStreak(studyDateStrings: Collection<String>, today: LocalDate = LocalDate.now()): Int {
        val parsedDates = studyDateStrings
            .mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }
            .toSet()

        if (parsedDates.isEmpty()) return 0

        var cursor = when {
            today in parsedDates -> today
            today.minusDays(1) in parsedDates -> today.minusDays(1)
            else -> return 0
        }

        var streak = 0
        while (cursor in parsedDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    fun calculateAccuracyPercent(correctCount: Int, totalCount: Int): Int? {
        if (totalCount <= 0) return null
        return ((correctCount.toDouble() / totalCount.toDouble()) * 100.0).roundToInt()
    }
}
