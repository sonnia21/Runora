package com.runora.app.model

import java.time.LocalDate
import java.time.LocalTime

data class ActivityInput(
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val note: String?,
)

data class TaskInput(val title: String, val date: LocalDate, val note: String?)
data class WorkoutCreateInput(val title: String, val date: LocalDate, val note: String?)
data class WorkoutDetailsInput(val title: String, val note: String?)

data class ExerciseInput(
    val title: String,
    val sets: Int,
    val reps: Int,
    val weightHundredthsKg: Int?,
)

data class MealCreateInput(
    val title: String,
    val date: LocalDate,
    val type: MealType,
    val time: LocalTime?,
    val note: String?,
)

data class MealDetailsInput(
    val title: String,
    val type: MealType,
    val time: LocalTime?,
    val note: String?,
)

enum class MealType { BREAKFAST, LUNCH, DINNER, SNACK }
enum class MoveDirection { UP, DOWN }
