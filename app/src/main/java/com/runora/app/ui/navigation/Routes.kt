package com.runora.app.ui.navigation

import com.runora.app.domain.DateRules
import com.runora.app.ui.editor.EditorKind
import java.time.LocalDate
import java.time.YearMonth

internal object Routes {
    const val EPOCH_DAY = "epochDay"
    const val WEEK_START = "weekStartEpochDay"
    const val YEAR = "year"
    const val MONTH_NUMBER = "month"
    const val ID = "id"
    const val DAY = "day/{$EPOCH_DAY}"
    const val WEEK = "week/{$WEEK_START}"
    const val MONTH = "month/{$YEAR}/{$MONTH_NUMBER}"
    const val NEW_ACTIVITY = "activity/new/{$EPOCH_DAY}"
    const val EDIT_ACTIVITY = "activity/edit/{$ID}"
    const val NEW_TASK = "task/new/{$EPOCH_DAY}"
    const val EDIT_TASK = "task/edit/{$ID}"

    fun day(date: LocalDate): String = "day/${date.toEpochDay()}"
    fun week(start: LocalDate): String = "week/${start.toEpochDay()}"
    fun month(month: YearMonth): String = "month/${month.year}/${month.monthValue}"
    fun newEditor(kind: EditorKind, date: LocalDate): String =
        "${kind.routePrefix}/new/${date.toEpochDay()}"

    fun editEditor(kind: EditorKind, id: String): String = "${kind.routePrefix}/edit/$id"

    fun isEditor(route: String?): Boolean =
        route == NEW_ACTIVITY || route == EDIT_ACTIVITY || route == NEW_TASK || route == EDIT_TASK

    private val EditorKind.routePrefix: String
        get() = when (this) {
            EditorKind.ACTIVITY -> "activity"
            EditorKind.TASK -> "task"
        }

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
