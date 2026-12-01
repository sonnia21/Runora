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
    const val WORKOUT_ID = "workoutId"
    const val DAY = "day/{$EPOCH_DAY}"
    const val WEEK = "week/{$WEEK_START}"
    const val MONTH = "month/{$YEAR}/{$MONTH_NUMBER}"
    const val NEW_ACTIVITY = "activity/new/{$EPOCH_DAY}"
    const val EDIT_ACTIVITY = "activity/edit/{$ID}"
    const val NEW_TASK = "task/new/{$EPOCH_DAY}"
    const val EDIT_TASK = "task/edit/{$ID}"
    const val NEW_WORKOUT = "workout/new/{$EPOCH_DAY}"
    const val EDIT_WORKOUT = "workout/edit/{$ID}"
    const val NEW_EXERCISE = "exercise/new/{$WORKOUT_ID}"
    const val EDIT_EXERCISE = "exercise/edit/{$ID}"
    const val NEW_MEAL = "meal/new/{$EPOCH_DAY}"
    const val EDIT_MEAL = "meal/edit/{$ID}"

    fun day(date: LocalDate): String = "day/${date.toEpochDay()}"
    fun week(start: LocalDate): String = "week/${start.toEpochDay()}"
    fun month(month: YearMonth): String = "month/${month.year}/${month.monthValue}"
    fun newEditor(kind: EditorKind, date: LocalDate): String =
        "${kind.routePrefix}/new/${date.toEpochDay()}"

    fun editEditor(kind: EditorKind, id: String): String = "${kind.routePrefix}/edit/$id"

    fun newExercise(workoutId: String): String = "exercise/new/$workoutId"

    fun isEditor(route: String?): Boolean =
        when (route) {
            NEW_ACTIVITY, EDIT_ACTIVITY, NEW_TASK, EDIT_TASK, NEW_WORKOUT, EDIT_WORKOUT,
            NEW_EXERCISE, EDIT_EXERCISE, NEW_MEAL, EDIT_MEAL -> true
            else -> false
        }

    private val EditorKind.routePrefix: String
        get() = when (this) {
            EditorKind.ACTIVITY -> "activity"
            EditorKind.TASK -> "task"
            EditorKind.WORKOUT -> "workout"
            EditorKind.EXERCISE -> "exercise"
            EditorKind.MEAL -> "meal"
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
