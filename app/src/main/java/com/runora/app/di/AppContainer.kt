package com.runora.app.di

import android.content.Context
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.room.Room
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.coordination.NoInstalledTaskWidgets
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.coordination.TaskWidgetRefresh
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.domain.AppClock
import com.runora.app.domain.SystemAppClock
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.editor.EditorKind
import com.runora.app.ui.editor.EditorRecord
import com.runora.app.ui.editor.EditorTarget
import com.runora.app.ui.editor.PlanEditorViewModel
import com.runora.app.ui.editor.EditorDraft
import com.runora.app.ui.editor.displayWeight
import com.runora.app.model.Exercise
import com.runora.app.model.RepoResult
import java.time.LocalDate
import kotlinx.coroutines.flow.map

class AppContainer internal constructor(
    context: Context,
    widgets: TaskWidgetRefresh,
) {
    constructor(context: Context) : this(context, NoInstalledTaskWidgets)

    val applicationContext: Context = context.applicationContext
    val clock: AppClock = SystemAppClock()

    private val database by lazy {
        Room.databaseBuilder(applicationContext, RunoraDatabase::class.java, RunoraDatabase.NAME)
            .build()
    }
    private val roomRepository by lazy { RoomPlannerRepository(database, clock) }
    val repository: PlannerRepository get() = roomRepository
    private val taskMutations by lazy { TaskMutationCoordinator(repository, widgets) }

    internal val dayViewModelFactory = viewModelFactory {
        initializer {
            DayViewModel(createSavedStateHandle(), clock, repository::observeDay, taskMutations::setTaskCompleted)
        }
    }

    internal fun editorViewModelFactory(kind: EditorKind, target: EditorTarget): ViewModelProvider.Factory =
        editorFactory(kind, target, roomRepository, taskMutations)
}

internal fun editorFactory(
    kind: EditorKind,
    target: EditorTarget,
    repository: RoomPlannerRepository,
    taskMutations: TaskMutationCoordinator,
    writes: PlannerRepository = repository,
) = viewModelFactory {
    initializer {
        PlanEditorViewModel(createSavedStateHandle(), kind, target, writes, taskMutations) { id ->
            when (kind) {
                EditorKind.ACTIVITY -> repository.observeActivity(id).map { result ->
                    result.mapRecord { EditorRecord(EditorDraft(it.date, it.title, it.note.orEmpty(), it.startTime)) }
                }
                EditorKind.TASK -> repository.observeTask(id).map { result ->
                    result.mapRecord { EditorRecord(EditorDraft(it.date, it.title, it.note.orEmpty()), it.isCompleted) }
                }
                EditorKind.WORKOUT -> repository.observeWorkout(id).map { result ->
                    result.mapRecord {
                        val workout = it.workout
                        EditorRecord(
                            EditorDraft(workout.date, workout.title, workout.note.orEmpty()),
                            workout.isCompleted,
                            it.exercises,
                        )
                    }
                }
                EditorKind.EXERCISE -> if (target is EditorTarget.NewExercise) {
                    repository.observeWorkout(id).map { result ->
                        result.mapRecord { EditorRecord(EditorDraft(it.workout.date)) }
                    }
                } else {
                    repository.observeDatedExercise(id).map { result ->
                        result.mapRecord { (exercise, date) -> EditorRecord(exercise.toDraft(date)) }
                    }
                }
                EditorKind.MEAL -> repository.observeMeal(id).map { result ->
                    result.mapRecord {
                        EditorRecord(EditorDraft(it.date, it.title, it.note.orEmpty(), it.time, it.type))
                    }
                }
            }
        }
    }
}

private fun Exercise.toDraft(date: LocalDate) = EditorDraft(
    date = date,
    title = title,
    sets = sets.toString(),
    reps = reps.toString(),
    weight = weightHundredthsKg?.displayWeight().orEmpty(),
)

private fun <T> RepoResult<T?>.mapRecord(transform: (T) -> EditorRecord): RepoResult<EditorRecord?> =
    when (this) {
        is RepoResult.Success -> RepoResult.Success(value?.let(transform))
        is RepoResult.Failure -> this
    }
