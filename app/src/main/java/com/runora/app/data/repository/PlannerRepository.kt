package com.runora.app.data.repository

import com.runora.app.model.ActivityInput
import com.runora.app.model.ActivityItem
import com.runora.app.model.DaySnapshot
import com.runora.app.model.DaySummary
import com.runora.app.model.Exercise
import com.runora.app.model.ExerciseInput
import com.runora.app.model.Meal
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MoveDirection
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import com.runora.app.model.TaskItem
import com.runora.app.model.TodayTaskSnapshot
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import com.runora.app.model.WorkoutWithExercises
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    fun observeDay(date: LocalDate): Flow<RepoResult<DaySnapshot>>
    fun observeSummaries(start: LocalDate, endExclusive: LocalDate): Flow<RepoResult<List<DaySummary>>>
    suspend fun loadTodayTasks(date: LocalDate): RepoResult<TodayTaskSnapshot>
    suspend fun loadActivity(id: String): RepoResult<ActivityItem?>
    suspend fun loadTask(id: String): RepoResult<TaskItem?>
    suspend fun loadWorkout(id: String): RepoResult<WorkoutWithExercises?>
    suspend fun loadExercise(id: String): RepoResult<Exercise?>
    suspend fun loadMeal(id: String): RepoResult<Meal?>

    suspend fun createActivity(input: ActivityInput): RepoResult<String>
    suspend fun updateActivity(id: String, input: ActivityInput): RepoResult<Unit>
    suspend fun deleteActivity(id: String): RepoResult<Unit>

    suspend fun createTask(input: TaskInput): RepoResult<String>
    suspend fun updateTaskDetails(id: String, input: TaskInput): RepoResult<Unit>
    suspend fun setTaskCompleted(id: String, completed: Boolean): RepoResult<Unit>
    suspend fun completeTodayTask(id: String, expectedDate: LocalDate): RepoResult<Unit>
    suspend fun deleteTask(id: String): RepoResult<Unit>

    suspend fun createWorkout(input: WorkoutCreateInput): RepoResult<String>
    suspend fun updateWorkoutDetails(id: String, input: WorkoutDetailsInput): RepoResult<Unit>
    suspend fun setWorkoutCompleted(id: String, completed: Boolean): RepoResult<Unit>
    suspend fun deleteWorkout(id: String): RepoResult<Unit>

    suspend fun createExercise(workoutId: String, input: ExerciseInput): RepoResult<String>
    suspend fun updateExercise(id: String, input: ExerciseInput): RepoResult<Unit>
    suspend fun moveExercise(id: String, direction: MoveDirection): RepoResult<Unit>
    suspend fun deleteExercise(id: String): RepoResult<Unit>

    suspend fun createMeal(input: MealCreateInput): RepoResult<String>
    suspend fun updateMealDetails(id: String, input: MealDetailsInput): RepoResult<Unit>
    suspend fun deleteMeal(id: String): RepoResult<Unit>
}
