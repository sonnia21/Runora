package com.runora.app.data.local.mappers

import com.runora.app.data.local.entity.ActivityEntity
import com.runora.app.data.local.entity.ExerciseEntity
import com.runora.app.data.local.entity.MealEntity
import com.runora.app.data.local.entity.TaskEntity
import com.runora.app.data.local.entity.WorkoutEntity
import com.runora.app.model.ActivityItem
import com.runora.app.model.Exercise
import com.runora.app.model.Meal
import com.runora.app.model.MealType
import com.runora.app.model.TaskItem
import com.runora.app.model.Workout
import com.runora.app.model.WorkoutSummary
import java.time.LocalDate
import java.time.LocalTime

internal fun ActivityEntity.toModel() =
    ActivityItem(id, title, LocalDate.ofEpochDay(dateEpochDay), startMinute.toLocalTime(), note, createdAt)

internal fun TaskEntity.toModel() =
    TaskItem(id, title, LocalDate.ofEpochDay(dateEpochDay), note, isCompleted, createdAt)

internal fun WorkoutEntity.toModel() =
    Workout(id, title, LocalDate.ofEpochDay(dateEpochDay), note, isCompleted, createdAt)

internal fun WorkoutEntity.toSummary() = WorkoutSummary(id, title, isCompleted)

internal fun ExerciseEntity.toModel() =
    Exercise(id, workoutId, title, sets, reps, weightHundredthsKg, position, createdAt)

internal fun MealEntity.toModel() =
    Meal(id, title, LocalDate.ofEpochDay(dateEpochDay), MealType.valueOf(type), minute?.toLocalTime(), note, createdAt)

internal fun LocalTime.toMinuteOfDay(): Int = hour * 60 + minute

private fun Int.toLocalTime(): LocalTime = LocalTime.of(this / 60, this % 60)
