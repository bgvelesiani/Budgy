package com.gvelesiani.budgy.domain.usecase

import com.gvelesiani.budgy.domain.util.ordinal
import com.gvelesiani.budgy.domain.util.relativeDate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class DateHelpersTest {

    // ── ordinal ──────────────────────────────────────────────────────────────

    @Test fun `ordinal 1 is 1st`()  = assertEquals("1st",  ordinal(1))
    @Test fun `ordinal 2 is 2nd`()  = assertEquals("2nd",  ordinal(2))
    @Test fun `ordinal 3 is 3rd`()  = assertEquals("3rd",  ordinal(3))
    @Test fun `ordinal 4 is 4th`()  = assertEquals("4th",  ordinal(4))
    @Test fun `ordinal 11 is 11th`() = assertEquals("11th", ordinal(11))
    @Test fun `ordinal 12 is 12th`() = assertEquals("12th", ordinal(12))
    @Test fun `ordinal 13 is 13th`() = assertEquals("13th", ordinal(13))
    @Test fun `ordinal 21 is 21st`() = assertEquals("21st", ordinal(21))
    @Test fun `ordinal 22 is 22nd`() = assertEquals("22nd", ordinal(22))
    @Test fun `ordinal 25 is 25th`() = assertEquals("25th", ordinal(25))
    @Test fun `ordinal 31 is 31st`() = assertEquals("31st", ordinal(31))

    // ── relativeDate ─────────────────────────────────────────────────────────

    @Test
    fun `relativeDate today returns Today`() {
        val now = Calendar.getInstance().timeInMillis
        assertEquals("Today", relativeDate(now))
    }

    @Test
    fun `relativeDate yesterday returns Yesterday`() {
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }.timeInMillis
        assertEquals("Yesterday", relativeDate(yesterday))
    }

    @Test
    fun `relativeDate earlier this month returns This month`() {
        val cal = Calendar.getInstance()
        // only run this test if we're not on the 1st or 2nd (would be prior month)
        if (cal.get(Calendar.DAY_OF_MONTH) > 3) {
            cal.set(Calendar.DAY_OF_MONTH, 1)
            assertEquals("This month", relativeDate(cal.timeInMillis))
        }
    }

    @Test
    fun `relativeDate last month returns Last month`() {
        val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -1) }
        // Avoid edge case where last month is also last year
        if (cal.get(Calendar.MONTH) != Calendar.DECEMBER) {
            assertEquals("Last month", relativeDate(cal.timeInMillis))
        }
    }

    @Test
    fun `relativeDate old date returns month and year`() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2020)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 15)
        }
        val result = relativeDate(cal.timeInMillis)
        // Should contain 2020 for sure
        assert(result.contains("2020")) { "Expected year 2020 in '$result'" }
    }
}
