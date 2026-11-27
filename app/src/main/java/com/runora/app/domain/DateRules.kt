package com.runora.app.domain

import com.runora.app.model.FieldError
import com.runora.app.model.RepoResult
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeParseException
import java.time.temporal.TemporalAdjusters

object DateRules {
    val firstDate: LocalDate = LocalDate.of(2026, 1, 1)
    val lastDate: LocalDate = LocalDate.of(2100, 12, 31)
    val supportedEndExclusive: LocalDate = lastDate.plusDays(1)

    private const val MAX_SUMMARY_DAYS = 42

    fun isSupported(date: LocalDate): Boolean = date in firstDate..lastDate

    fun supportedDate(epochDay: Long): LocalDate? =
        epochDay.takeIf { it in firstDate.toEpochDay()..lastDate.toEpochDay() }
            ?.let(LocalDate::ofEpochDay)

    fun clamp(date: LocalDate): LocalDate = date.coerceIn(firstDate, lastDate)

    fun weekStart(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun parseDate(text: String): RepoResult<LocalDate> {
        val value = text.trim()
        if (value.isEmpty()) return validationFailure("date", FieldError.REQUIRED)

        val date = try {
            LocalDate.parse(value)
        } catch (_: DateTimeParseException) {
            return validationFailure("date", FieldError.INVALID_FORMAT)
        }

        return if (isSupported(date)) {
            RepoResult.Success(date)
        } else {
            validationFailure("date", FieldError.OUT_OF_RANGE)
        }
    }

    fun validateSummaryRange(start: LocalDate, endExclusive: LocalDate): Map<String, FieldError> =
        buildMap {
            if (start >= supportedEndExclusive) put("start", FieldError.OUT_OF_RANGE)
            val length = endExclusive.toEpochDay() - start.toEpochDay()
            if (length !in 1..MAX_SUMMARY_DAYS || endExclusive <= firstDate) {
                put("endExclusive", FieldError.OUT_OF_RANGE)
            }
        }
}
