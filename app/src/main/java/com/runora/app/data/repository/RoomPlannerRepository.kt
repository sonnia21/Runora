package com.runora.app.data.repository

import androidx.room.withTransaction
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.local.entity.ActivityEntity
import com.runora.app.data.local.entity.ExerciseEntity
import com.runora.app.data.local.entity.MealEntity
import com.runora.app.data.local.entity.TaskEntity
import com.runora.app.data.local.entity.WorkoutEntity
import com.runora.app.data.local.mappers.toMinuteOfDay
import com.runora.app.data.local.mappers.toModel
import com.runora.app.data.local.mappers.toSummary
import com.runora.app.domain.AppClock
import com.runora.app.domain.DateRules
import com.runora.app.domain.InputValidator
import com.runora.app.domain.InputValidator.normalizeNote
import com.runora.app.domain.InputValidator.normalizeTitle
import com.runora.app.domain.validationFailure
import com.runora.app.model.ActivityInput
import com.runora.app.model.ActivityItem
import com.runora.app.model.DaySnapshot
import com.runora.app.model.DaySummary
import com.runora.app.model.ErrorCode
import com.runora.app.model.Exercise
import com.runora.app.model.ExerciseInput
import com.runora.app.model.FieldError
import com.runora.app.model.Meal
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MoveDirection
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import com.runora.app.model.TaskItem
import com.runora.app.model.TodayTaskSnapshot
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.model.WorkoutDetailsInput
import com.runora.app.model.WorkoutWithExercises
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class RoomPlannerRepository internal constructor(
    private val database: RunoraDatabase,
    private val clock: AppClock,
    private val transactionFault: ((MutationCheckpoint) -> Unit)?,
) : PlannerRepository {
    constructor(database: RunoraDatabase, clock: AppClock) : this(database, clock, null)

    private val activities = database.activities()
    private val tasks = database.tasks()
    private val workouts = database.workouts()
    private val exercises = database.exercises()
    private val meals = database.meals()

    override fun observeDay(date: LocalDate): Flow<RepoResult<DaySnapshot>> {
        val fields = InputValidator.validateDate(date)
        if (fields.isNotEmpty()) return flowOf(validationFailure(fields))
        val epochDay = date.toEpochDay()

        return observe("activities", "tasks", "workouts", "exercises", "meals") {
            DaySnapshot(
                date = date,
                activities = activities.onDate(epochDay).map { it.toModel() },
                tasks = tasks.onDate(epochDay).map { it.toModel() },
                workout = workouts.onDate(epochDay)?.let { loadExercises(it) },
                meals = meals.onDate(epochDay).map { it.toModel() },
            )
        }
    }

    override fun observeSummaries(
        start: LocalDate,
        endExclusive: LocalDate,
    ): Flow<RepoResult<List<DaySummary>>> {
        val fields = DateRules.validateSummaryRange(start, endExclusive)
        if (fields.isNotEmpty()) return flowOf(validationFailure(fields))
        val firstDay = maxOf(start, DateRules.firstDate).toEpochDay()
        val endDay = minOf(endExclusive, DateRules.supportedEndExclusive).toEpochDay()

        return observe("activities", "tasks", "workouts", "meals") {
            val activityCounts = activities.counts(firstDay, endDay).associateBy { it.dateEpochDay }
            val taskCounts = tasks.counts(firstDay, endDay).associateBy { it.dateEpochDay }
            val dayWorkouts = workouts.inRange(firstDay, endDay).associateBy { it.dateEpochDay }
            val mealCounts = meals.counts(firstDay, endDay).associateBy { it.dateEpochDay }

            (firstDay until endDay).map { day ->
                val counts = taskCounts[day]
                DaySummary(
                    date = LocalDate.ofEpochDay(day),
                    activityCount = activityCounts[day]?.count ?: 0,
                    taskCount = counts?.count ?: 0,
                    completedTaskCount = counts?.completedCount ?: 0,
                    workout = dayWorkouts[day]?.toSummary(),
                    mealCount = mealCounts[day]?.count ?: 0,
                )
            }
        }
    }

    override suspend fun loadTodayTasks(date: LocalDate): RepoResult<TodayTaskSnapshot> =
        withValidFields(InputValidator.validateDate(date)) {
            database.withTransaction {
                val dayTasks = tasks.onDate(date.toEpochDay())
                val incomplete = dayTasks.filterNot { it.isCompleted }.map { it.toModel() }
                RepoResult.Success(TodayTaskSnapshot(date, dayTasks.size, dayTasks.size - incomplete.size, incomplete))
            }
        }

    override suspend fun loadActivity(id: String): RepoResult<ActivityItem?> = withValidId(id) {
        RepoResult.Success(activities.find(it)?.toModel())
    }

    internal fun observeActivity(id: String): Flow<RepoResult<ActivityItem?>> =
        observeById(id, "activities") { activities.find(it)?.toModel() }

    override suspend fun loadTask(id: String): RepoResult<TaskItem?> = withValidId(id) {
        RepoResult.Success(tasks.find(it)?.toModel())
    }

    internal fun observeTask(id: String): Flow<RepoResult<TaskItem?>> =
        observeById(id, "tasks") { tasks.find(it)?.toModel() }

    override suspend fun loadWorkout(id: String): RepoResult<WorkoutWithExercises?> = withValidId(id) { key ->
        database.withTransaction {
            RepoResult.Success(workouts.find(key)?.let { loadExercises(it) })
        }
    }

    internal fun observeWorkout(id: String): Flow<RepoResult<WorkoutWithExercises?>> =
        observeById(id, "workouts", "exercises") { workouts.find(it)?.let { loadExercises(it) } }

    override suspend fun loadExercise(id: String): RepoResult<Exercise?> = withValidId(id) {
        RepoResult.Success(exercises.find(it)?.toModel())
    }

    internal fun observeDatedExercise(id: String): Flow<RepoResult<Pair<Exercise, LocalDate>?>> =
        observeById(id, "exercises", "workouts") { key ->
            val exercise = exercises.find(key) ?: return@observeById null
            val workout = checkNotNull(workouts.find(exercise.workoutId))
            exercise.toModel() to LocalDate.ofEpochDay(workout.dateEpochDay)
        }

    override suspend fun loadMeal(id: String): RepoResult<Meal?> = withValidId(id) {
        RepoResult.Success(meals.find(it)?.toModel())
    }

    internal fun observeMeal(id: String): Flow<RepoResult<Meal?>> =
        observeById(id, "meals") { meals.find(it)?.toModel() }

    override suspend fun createActivity(input: ActivityInput): RepoResult<String> =
        withValidFields(InputValidator.validate(input)) {
            val id = newId()
            activities.insert(
                ActivityEntity(
                    id = id,
                    dateEpochDay = input.date.toEpochDay(),
                    startMinute = input.startTime.toMinuteOfDay(),
                    title = normalizeTitle(input.title),
                    note = normalizeNote(input.note),
                    createdAt = clock.nowMillis(),
                ),
            )
            RepoResult.Success(id)
        }

    override suspend fun updateActivity(id: String, input: ActivityInput): RepoResult<Unit> =
        withValidId(id, InputValidator.validate(input)) {
            changed(
                activities.update(
                    it, input.date.toEpochDay(), input.startTime.toMinuteOfDay(),
                    normalizeTitle(input.title), normalizeNote(input.note),
                ),
            )
        }

    override suspend fun deleteActivity(id: String): RepoResult<Unit> = withValidId(id) {
        changed(activities.delete(it))
    }

    override suspend fun createTask(input: TaskInput): RepoResult<String> =
        withValidFields(InputValidator.validate(input)) {
            val id = newId()
            tasks.insert(
                TaskEntity(
                    id = id,
                    dateEpochDay = input.date.toEpochDay(),
                    title = normalizeTitle(input.title),
                    note = normalizeNote(input.note),
                    isCompleted = false,
                    createdAt = clock.nowMillis(),
                ),
            )
            RepoResult.Success(id)
        }

    override suspend fun updateTaskDetails(id: String, input: TaskInput): RepoResult<Unit> =
        withValidId(id, InputValidator.validate(input)) {
            changed(tasks.updateDetails(it, input.date.toEpochDay(), normalizeTitle(input.title), normalizeNote(input.note)))
        }

    override suspend fun setTaskCompleted(id: String, completed: Boolean): RepoResult<Unit> =
        withValidId(id) { key ->
            database.withTransaction {
                val task = tasks.find(key) ?: return@withTransaction failure(ErrorCode.NOT_FOUND)
                if (task.isCompleted == completed) RepoResult.Success(Unit)
                else changed(tasks.setCompleted(key, completed))
            }
        }

    override suspend fun completeTodayTask(id: String, expectedDate: LocalDate): RepoResult<Unit> =
        withValidId(id, InputValidator.validateDate(expectedDate, "expectedDate")) { key ->
            database.withTransaction {
                val task = tasks.find(key) ?: return@withTransaction failure(ErrorCode.NOT_FOUND)
                val expectedDay = expectedDate.toEpochDay()
                if (clock.today() != expectedDate || task.dateEpochDay != expectedDay) {
                    return@withTransaction failure(ErrorCode.STALE_WIDGET_ACTION)
                }
                if (task.isCompleted) return@withTransaction RepoResult.Success(Unit)

                // The system day may have changed since the first check.
                if (clock.today() != expectedDate) {
                    return@withTransaction failure(ErrorCode.STALE_WIDGET_ACTION)
                }
                changed(tasks.completeOnDate(key, expectedDay))
            }
        }

    override suspend fun deleteTask(id: String): RepoResult<Unit> = withValidId(id) {
        changed(tasks.delete(it))
    }

    override suspend fun createWorkout(input: WorkoutCreateInput): RepoResult<String> =
        withValidFields(InputValidator.validate(input)) {
            database.withTransaction {
                val id = newId()
                val day = input.date.toEpochDay()
                val rowId = workouts.insertIfUnique(
                    WorkoutEntity(
                        id = id,
                        dateEpochDay = day,
                        title = normalizeTitle(input.title),
                        note = normalizeNote(input.note),
                        isCompleted = false,
                        createdAt = clock.nowMillis(),
                    ),
                )
                if (rowId != -1L) return@withTransaction RepoResult.Success(id)

                // SQLite rejects duplicates even when multiple callers try to create the workout.
                val existing = checkNotNull(workouts.onDate(day))
                failure(ErrorCode.WORKOUT_EXISTS, existing.id)
            }
        }

    override suspend fun updateWorkoutDetails(id: String, input: WorkoutDetailsInput): RepoResult<Unit> =
        withValidId(id, InputValidator.validate(input)) {
            changed(workouts.updateDetails(it, normalizeTitle(input.title), normalizeNote(input.note)))
        }

    override suspend fun setWorkoutCompleted(id: String, completed: Boolean): RepoResult<Unit> =
        withValidId(id) { key ->
            database.withTransaction {
                val workout = workouts.find(key) ?: return@withTransaction failure(ErrorCode.NOT_FOUND)
                if (workout.isCompleted == completed) RepoResult.Success(Unit)
                else changed(workouts.setCompleted(key, completed))
            }
        }

    override suspend fun deleteWorkout(id: String): RepoResult<Unit> = withValidId(id) { key ->
        database.withTransaction {
            val rows = workouts.delete(key)
            if (rows == 0) return@withTransaction failure(ErrorCode.NOT_FOUND)

            transactionFault?.invoke(MutationCheckpoint.AFTER_WORKOUT_DELETE)
            RepoResult.Success(Unit)
        }
    }

    override suspend fun createExercise(workoutId: String, input: ExerciseInput): RepoResult<String> =
        withValidId(workoutId, InputValidator.validate(input), "workoutId") { parentId ->
            database.withTransaction {
                if (workouts.find(parentId) == null) return@withTransaction failure(ErrorCode.NOT_FOUND)
                val id = newId()
                exercises.insert(
                    ExerciseEntity(
                        id = id,
                        workoutId = parentId,
                        title = normalizeTitle(input.title),
                        sets = input.sets,
                        reps = input.reps,
                        weightHundredthsKg = input.weightHundredthsKg,
                        position = exercises.countForWorkout(parentId),
                        createdAt = clock.nowMillis(),
                    ),
                )
                RepoResult.Success(id)
            }
        }

    override suspend fun updateExercise(id: String, input: ExerciseInput): RepoResult<Unit> =
        withValidId(id, InputValidator.validate(input)) {
            changed(exercises.update(it, normalizeTitle(input.title), input.sets, input.reps, input.weightHundredthsKg))
        }

    override suspend fun moveExercise(id: String, direction: MoveDirection): RepoResult<Unit> =
        withValidId(id) { key ->
            database.withTransaction {
                val exercise = exercises.find(key) ?: return@withTransaction failure(ErrorCode.NOT_FOUND)
                val siblings = exercises.forWorkout(exercise.workoutId)
                val from = siblings.indexOfFirst { it.id == key }
                check(from >= 0)
                val destination = when (direction) {
                    MoveDirection.UP -> from - 1
                    MoveDirection.DOWN -> from + 1
                }
                val neighbor = siblings.getOrNull(destination) ?: return@withTransaction RepoResult.Success(Unit)

                check(exercises.updatePosition(key, destination) == 1)
                transactionFault?.invoke(MutationCheckpoint.AFTER_FIRST_POSITION_UPDATE)
                check(exercises.updatePosition(neighbor.id, from) == 1)
                RepoResult.Success(Unit)
            }
        }

    override suspend fun deleteExercise(id: String): RepoResult<Unit> = withValidId(id) { key ->
        database.withTransaction {
            val exercise = exercises.find(key) ?: return@withTransaction failure(ErrorCode.NOT_FOUND)
            check(exercises.delete(key) == 1)
            exercises.forWorkout(exercise.workoutId).forEachIndexed { index, remaining ->
                if (remaining.position != index) check(exercises.updatePosition(remaining.id, index) == 1)
            }
            RepoResult.Success(Unit)
        }
    }

    override suspend fun createMeal(input: MealCreateInput): RepoResult<String> =
        withValidFields(InputValidator.validate(input)) {
            val id = newId()
            meals.insert(
                MealEntity(
                    id = id,
                    dateEpochDay = input.date.toEpochDay(),
                    title = normalizeTitle(input.title),
                    type = input.type.name,
                    minute = input.time?.toMinuteOfDay(),
                    note = normalizeNote(input.note),
                    createdAt = clock.nowMillis(),
                ),
            )
            RepoResult.Success(id)
        }

    override suspend fun updateMealDetails(id: String, input: MealDetailsInput): RepoResult<Unit> =
        withValidId(id, InputValidator.validate(input)) {
            changed(
                meals.updateDetails(
                    it, normalizeTitle(input.title), input.type.name,
                    input.time?.toMinuteOfDay(), normalizeNote(input.note),
                ),
            )
        }

    override suspend fun deleteMeal(id: String): RepoResult<Unit> = withValidId(id) {
        changed(meals.delete(it))
    }

    private suspend fun loadExercises(workout: WorkoutEntity) =
        WorkoutWithExercises(workout.toModel(), exercises.forWorkout(workout.id).map { it.toModel() })

    private fun <T> observe(vararg tables: String, read: suspend () -> T): Flow<RepoResult<T>> =
        database.invalidationTracker.createFlow(*tables)
            .map { storage { RepoResult.Success(database.withTransaction(read)) } }
            .catch { cause ->
                if (cause is CancellationException || cause !is Exception) throw cause
                emit(failure(ErrorCode.STORAGE_FAILURE))
            }

    private fun <T> observeById(
        id: String,
        vararg tables: String,
        read: suspend (String) -> T,
    ): Flow<RepoResult<T>> {
        val fields = InputValidator.validateId(id)
        if (fields.isNotEmpty()) return flowOf(validationFailure(fields))
        return observe(*tables) { read(id.lowercase()) }
    }

    private suspend fun <T> withValidId(
        id: String,
        fields: Map<String, FieldError> = emptyMap(),
        field: String = "id",
        operation: suspend (String) -> RepoResult<T>,
    ): RepoResult<T> =
        withValidFields(InputValidator.validateId(id, field) + fields) { operation(id.lowercase()) }

    private suspend fun <T> withValidFields(
        fields: Map<String, FieldError>,
        operation: suspend () -> RepoResult<T>,
    ): RepoResult<T> =
        if (fields.isEmpty()) storage(operation) else validationFailure(fields)

    private suspend fun <T> storage(operation: suspend () -> RepoResult<T>): RepoResult<T> =
        try {
            operation()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            failure(ErrorCode.STORAGE_FAILURE)
        }

    private fun newId(): String = UUID.randomUUID().toString()

    private fun changed(rows: Int): RepoResult<Unit> =
        if (rows == 0) failure(ErrorCode.NOT_FOUND) else RepoResult.Success(Unit)

    private fun failure(code: ErrorCode, entityId: String? = null): RepoResult.Failure =
        RepoResult.Failure(RepoError(code, entityId = entityId))

    internal enum class MutationCheckpoint {
        AFTER_WORKOUT_DELETE, AFTER_FIRST_POSITION_UPDATE,
    }
}
