package com.runora.app.model

import java.time.LocalDate
import java.time.LocalTime

data class ActivityItem(
    val id: String,
    val title: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val note: String?,
    val createdAt: Long,
)

data class TaskItem(
    val id: String,
    val title: String,
    val date: LocalDate,
    val note: String?,
    val isCompleted: Boolean,
    val createdAt: Long,
)

data class Workout(
    val id: String,
    val title: String,
    val date: LocalDate,
    val note: String?,
    val isCompleted: Boolean,
    val createdAt: Long,
)

data class Exercise(
    val id: String,
    val workoutId: String,
    val title: String,
    val sets: Int,
    val reps: Int,
    val weightHundredthsKg: Int?,
    val position: Int,
    val createdAt: Long,
)

data class Meal(
    val id: String,
    val title: String,
    val date: LocalDate,
    val type: MealType,
    val time: LocalTime?,
    val note: String?,
    val createdAt: Long,
)

data class WorkoutWithExercises(val workout: Workout, val exercises: List<Exercise>)

data class DaySnapshot(
    val date: LocalDate,
    val activities: List<ActivityItem>,
    val tasks: List<TaskItem>,
    val workout: WorkoutWithExercises?,
    val meals: List<Meal>,
)

data class WorkoutSummary(val id: String, val title: String, val isCompleted: Boolean)

data class DaySummary(
    val date: LocalDate,
    val activityCount: Int,
    val taskCount: Int,
    val completedTaskCount: Int,
    val workout: WorkoutSummary?,
    val mealCount: Int,
)

data class TodayTaskSnapshot(
    val date: LocalDate,
    val taskCount: Int,
    val completedTaskCount: Int,
    val incompleteTasks: List<TaskItem>,
)
