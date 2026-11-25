package com.runora.app.ui.navigation

import com.runora.app.domain.DateRules
import java.time.LocalDate
import java.time.YearMonth

internal object Routes {
    const val EPOCH_DAY = "epochDay"
    const val WEEK_START = "weekStartEpochDay"
    const val YEAR = "year"
    const val MONTH_NUMBER = "month"
    const val DAY = "day/{$EPOCH_DAY}"
    const val WEEK = "week/{$WEEK_START}"
    const val MONTH = "month/{$YEAR}/{$MONTH_NUMBER}"

    fun day(date: LocalDate): String = "day/${date.toEpochDay()}"
    fun week(start: LocalDate): String = "week/${start.toEpochDay()}"
    fun month(month: YearMonth): String = "month/${month.year}/${month.monthValue}"

    fun weekStart(epochDay: Long): LocalDate? {
        val firstWeek = DateRules.weekStart(DateRules.firstDate).toEpochDay()
        val lastWeek = DateRules.weekStart(DateRules.lastDate).toEpochDay()
        if (epochDay !in firstWeek..lastWeek) return null
        return LocalDate.ofEpochDay(epochDay).takeIf { it == DateRules.weekStart(it) }
    }

    fun yearMonth(year: Int, month: Int): YearMonth? {
        if (year !in DateRules.firstDate.year..DateRules.lastDate.year || month !in 1..12) return null
        return YearMonth.of(year, month)
    }
}
