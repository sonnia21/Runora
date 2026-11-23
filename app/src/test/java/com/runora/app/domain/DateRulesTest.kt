package com.runora.app.domain

import com.runora.app.model.FieldError
import com.runora.app.model.RepoResult
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateRulesTest {
    @Test
    fun rangeLeapYearAndWeekBoundaries() {
        listOf("2026-01-01", "2028-02-29", "2100-12-31").forEach {
            assertEquals(RepoResult.Success(LocalDate.parse(it)), DateRules.parseDate(it))
        }
        listOf("2025-12-31", "2101-01-01").forEach {
            assertEquals(validationFailure("date", FieldError.OUT_OF_RANGE), DateRules.parseDate(it))
        }
        assertEquals(validationFailure("date", FieldError.INVALID_FORMAT), DateRules.parseDate("2100-02-29"))
        assertEquals(validationFailure("date", FieldError.REQUIRED), DateRules.parseDate(" "))
        assertEquals(DateRules.firstDate, DateRules.clamp(LocalDate.of(2025, 12, 31)))
        assertEquals(DateRules.lastDate, DateRules.clamp(LocalDate.of(2101, 1, 1)))

        val monday = LocalDate.of(2025, 12, 29)
        val sunday = LocalDate.of(2026, 1, 4)
        assertEquals(monday, DateRules.weekStart(monday))
        assertEquals(monday, DateRules.weekStart(sunday))
        assertEquals(LocalDate.of(2026, 1, 5), DateRules.weekStart(sunday.plusDays(1)))
        assertTrue(DateRules.validateSummaryRange(monday, sunday.plusDays(1)).isEmpty())
        assertTrue(DateRules.validateSummaryRange(DateRules.firstDate, DateRules.firstDate.plusDays(42)).isEmpty())
        assertTrue(DateRules.validateSummaryRange(DateRules.lastDate, DateRules.supportedEndExclusive).isEmpty())
        assertEquals(
            mapOf("endExclusive" to FieldError.OUT_OF_RANGE),
            DateRules.validateSummaryRange(DateRules.firstDate, DateRules.firstDate.plusDays(43)),
        )
        assertEquals(
            mapOf("endExclusive" to FieldError.OUT_OF_RANGE),
            DateRules.validateSummaryRange(monday, DateRules.firstDate),
        )
        assertEquals(
            mapOf("start" to FieldError.OUT_OF_RANGE),
            DateRules.validateSummaryRange(DateRules.supportedEndExclusive, DateRules.supportedEndExclusive.plusDays(7)),
        )
    }
}
