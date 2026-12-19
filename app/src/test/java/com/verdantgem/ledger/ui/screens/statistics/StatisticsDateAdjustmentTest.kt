package com.verdantgem.ledger.ui.screens.statistics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test
import java.util.Calendar

class StatisticsDateAdjustmentTest {

    private fun calendarOf(year: Int, monthZeroBased: Int, day: Int): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(year, monthZeroBased, day, 12, 30, 0)
        }
    }

    @Test
    fun shiftMonth_fromJan31_normalizesToFirstDayWithoutSkippingFebruary() {
        val original = calendarOf(2026, Calendar.JANUARY, 31)
        val shifted = shiftStatsDate(original, StatsMode.MONTH, 1)

        assertEquals(2026, shifted.get(Calendar.YEAR))
        assertEquals(Calendar.FEBRUARY, shifted.get(Calendar.MONTH))
        assertEquals(1, shifted.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun shiftMonth_crossesYearForwardAndBackward() {
        val dec2026 = calendarOf(2026, Calendar.DECEMBER, 15)
        val nextYearJan = shiftStatsDate(dec2026, StatsMode.MONTH, 1)
        assertEquals(2027, nextYearJan.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, nextYearJan.get(Calendar.MONTH))
        assertEquals(1, nextYearJan.get(Calendar.DAY_OF_MONTH))

        val jan2026 = calendarOf(2026, Calendar.JANUARY, 20)
        val prevYearDec = shiftStatsDate(jan2026, StatsMode.MONTH, -1)
        assertEquals(2025, prevYearDec.get(Calendar.YEAR))
        assertEquals(Calendar.DECEMBER, prevYearDec.get(Calendar.MONTH))
        assertEquals(1, prevYearDec.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun shiftYear_normalizesMonthAndDayAndAdjustsYear() {
        val original = calendarOf(2026, Calendar.AUGUST, 19)
        val prev = shiftStatsDate(original, StatsMode.YEAR, -1)
        val next = shiftStatsDate(original, StatsMode.YEAR, 2)

        assertEquals(2025, prev.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, prev.get(Calendar.MONTH))
        assertEquals(1, prev.get(Calendar.DAY_OF_MONTH))

        assertEquals(2028, next.get(Calendar.YEAR))
        assertEquals(Calendar.JANUARY, next.get(Calendar.MONTH))
        assertEquals(1, next.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun shiftRecent_keepsDateUnchangedAndDoesNotMutateOriginal() {
        val original = calendarOf(2026, Calendar.MAY, 12)
        val originalMillis = original.timeInMillis

        val shifted = shiftStatsDate(original, StatsMode.RECENT, -3)

        assertNotSame(original, shifted)
        assertEquals(originalMillis, shifted.timeInMillis)
        assertEquals(originalMillis, original.timeInMillis)
    }

    @Test
    fun shiftMonth_doesNotMutateOriginalCalendarInstance() {
        val original = calendarOf(2026, Calendar.MARCH, 28)
        val originalYear = original.get(Calendar.YEAR)
        val originalMonth = original.get(Calendar.MONTH)
        val originalDay = original.get(Calendar.DAY_OF_MONTH)

        shiftStatsDate(original, StatsMode.MONTH, 1)

        assertEquals(originalYear, original.get(Calendar.YEAR))
        assertEquals(originalMonth, original.get(Calendar.MONTH))
        assertEquals(originalDay, original.get(Calendar.DAY_OF_MONTH))
    }
}
