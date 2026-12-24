package com.epee0202.lexi

import com.epee0202.lexi.data.repository.StreakCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StreakCalculatorTest {

    @Test
    fun emptyDatesReturnsZeroStreak() {
        val today = LocalDate.of(2026, 12, 24)
        assertEquals(0, StreakCalculator.calculateStreak(emptyList(), today))
    }

    @Test
    fun consecutiveDaysEndingTodayReturnsExactCount() {
        val today = LocalDate.of(2026, 12, 24)
        val dates = listOf("2026-12-24", "2026-12-23", "2026-12-22", "2026-12-20")
        assertEquals(3, StreakCalculator.calculateStreak(dates, today))
    }

    @Test
    fun consecutiveDaysEndingYesterdayKeepsActiveStreak() {
        val today = LocalDate.of(2026, 12, 24)
        val dates = listOf("2026-12-23", "2026-12-22")
        assertEquals(2, StreakCalculator.calculateStreak(dates, today))
    }

    @Test
    fun gapBeforeYesterdayResetsStreakToZero() {
        val today = LocalDate.of(2026, 12, 24)
        val dates = listOf("2026-12-22", "2026-12-21")
        assertEquals(0, StreakCalculator.calculateStreak(dates, today))
    }

    @Test
    fun duplicateAndInvalidDatesAreHandledSafely() {
        val today = LocalDate.of(2026, 12, 24)
        val dates = listOf("2026-12-24", "2026-12-24", "invalid", "2026-12-23")
        assertEquals(2, StreakCalculator.calculateStreak(dates, today))
    }

    @Test
    fun accuracyCalculationHandlesZeroAndRounding() {
        assertNull(StreakCalculator.calculateAccuracyPercent(0, 0))
        assertEquals(100, StreakCalculator.calculateAccuracyPercent(5, 5))
        assertEquals(67, StreakCalculator.calculateAccuracyPercent(2, 3))
        assertEquals(0, StreakCalculator.calculateAccuracyPercent(0, 4))
    }
}
