package com.runora.app.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.ErrorCode
import com.runora.app.model.Exercise
import com.runora.app.model.FieldError
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MealType
import com.runora.app.model.MoveDirection
import com.runora.app.model.RepoResult
import com.runora.app.model.WorkoutCreateInput
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal data class EditorRecord(
    val draft: EditorDraft,
    val completed: Boolean? = null,
    val exercises: List<Exercise> = emptyList(),
)

internal sealed interface EditorTarget {
    data class New(val date: LocalDate) : EditorTarget
    data class Existing(val id: String) : EditorTarget
    data class NewExercise(val workoutId: String) : EditorTarget
    data object Invalid : EditorTarget
}

internal sealed interface EditorNavigation {
    data class OpenWorkout(val id: String) : EditorNavigation
    data class AddExercise(val workoutId: String) : EditorNavigation
    data class EditExercise(val id: String) : EditorNavigation
    data object ReturnToDay : EditorNavigation
}

internal enum class EditorRead { LOADING, READY, ERROR, MISSING }
internal enum class EditorConfirmation { DISCARD, DELETE, OPEN_EXERCISE, OPEN_WORKOUT }

internal data class EditorUiState(
    val draft: EditorDraft? = null,
    val original: EditorDraft? = null,
    val read: EditorRead = EditorRead.LOADING,
    val completed: Boolean? = null,
    val exercises: List<Exercise> = emptyList(),
    val fieldErrors: Map<String, FieldError> = emptyMap(),
    val focusErrorRequest: Int = 0,
    val writeError: Boolean = false,
    val missingExercise: Boolean = false,
    val conflictingWorkoutId: String? = null,
    val isSaving: Boolean = false,
    val confirmation: EditorConfirmation? = null,
    val navigation: EditorNavigation? = null,
    val finished: Boolean = false,
) {
    val isDirty: Boolean get() = draft != original
}

internal class PlanEditorViewModel(
    private val savedState: SavedStateHandle,
    val kind: EditorKind,
    private val target: EditorTarget,
    private val repository: PlannerRepository,
    private val taskMutations: TaskMutationCoordinator,
    private val observeRecord: (String) -> Flow<RepoResult<EditorRecord?>>,
) : ViewModel() {
    val isExisting: Boolean get() = target is EditorTarget.Existing
    private val mutableState = MutableStateFlow(EditorUiState(
        draft = savedState.readDraft(DRAFT),
        original = savedState.readDraft(ORIGINAL),
    ))
    val state = mutableState.asStateFlow()
    private var recordRead: Job? = null
    private var navigationConsumed = false
    private var pendingExercise: EditorNavigation? = null
    private var latestRecord: EditorRecord? = null

    init {
        when (target) {
            is EditorTarget.New -> showRecord(EditorRecord(EditorDraft(target.date)))
            is EditorTarget.Existing, is EditorTarget.NewExercise -> retryRead()
            EditorTarget.Invalid -> showMissing()
        }
    }

    fun retryRead() {
        val id = when (target) {
            is EditorTarget.Existing -> target.id
            is EditorTarget.NewExercise -> target.workoutId
            else -> return
        }
        recordRead?.cancel()
        mutableState.value = state.value.copy(read = EditorRead.LOADING)
        recordRead = viewModelScope.launch {
            observeRecord(id).collect { result ->
                if (!state.value.finished && state.value.read != EditorRead.MISSING) {
                    when (result) {
                        is RepoResult.Success -> result.value?.let(::showRecord) ?: showMissing()
                        is RepoResult.Failure -> if (result.error.code == ErrorCode.STORAGE_FAILURE) {
                            mutableState.value = state.value.copy(read = EditorRead.ERROR)
                        } else {
                            showMissing()
                        }
                    }
                }
            }
        }
    }

    fun changeTitle(title: String) = changeDraft("title") { copy(title = title) }
    fun changeDate(date: LocalDate) {
        if (kind == EditorKind.ACTIVITY || kind == EditorKind.TASK) {
            changeDraft("date") { copy(date = date) }
        }
    }
    fun changeTime(time: LocalTime?) = changeDraft(if (kind == EditorKind.MEAL) "time" else "startTime") {
        copy(startTime = time)
    }
    fun changeNote(note: String) = changeDraft("note") { copy(note = note) }
    fun changeMealType(type: MealType) = changeDraft("type") { copy(mealType = type) }
    fun changeSets(sets: String) = changeDraft("sets") { copy(sets = sets) }
    fun changeReps(reps: String) = changeDraft("reps") { copy(reps = reps) }
    fun changeWeight(weight: String) = changeDraft("weight") { copy(weight = weight) }

    fun save() = saveDraft()

    private fun saveDraft(thenOpen: EditorNavigation? = null) {
        val draft = state.value.draft ?: return
        if (!canWrite()) return
        val id = (target as? EditorTarget.Existing)?.id
        if (kind == EditorKind.EXERCISE) {
            when (val input = draft.exerciseInput()) {
                is RepoResult.Failure -> showFieldErrors(input.error.fields)
                is RepoResult.Success -> write(onSuccess = { finish() }) {
                    if (id != null) repository.updateExercise(id, input.value)
                    else repository.createExercise((target as EditorTarget.NewExercise).workoutId, input.value)
                }
            }
            return
        }
        val errors = draft.validate(kind, isExisting)
        if (errors.isNotEmpty()) {
            showFieldErrors(errors)
            return
        }
        when (kind) {
            EditorKind.WORKOUT -> {
                if (id == null) {
                    write(onSuccess = { finish(EditorNavigation.OpenWorkout(it)) }) {
                        repository.createWorkout(WorkoutCreateInput(draft.title, draft.date, draft.note))
                    }
                } else {
                    write(onSuccess = {
                        if (thenOpen == null) finish()
                        else {
                            val committed = draft.copy(
                                title = draft.title.trim(),
                                note = draft.note.trim(),
                            )
                            replaceDraft(committed)
                            mutableState.value = state.value.copy(navigation = thenOpen)
                        }
                    }) {
                        repository.updateWorkoutDetails(id, draft.workoutDetails())
                    }
                }
            }
            EditorKind.ACTIVITY, EditorKind.TASK, EditorKind.MEAL -> write(onSuccess = { finish() }) {
                when (kind) {
                    EditorKind.ACTIVITY -> {
                        val input = draft.activityInput(checkNotNull(draft.startTime))
                        if (id != null) repository.updateActivity(id, input) else repository.createActivity(input)
                    }
                    EditorKind.TASK -> {
                        val input = draft.taskInput()
                        if (id != null) taskMutations.updateTaskDetails(id, input) else taskMutations.createTask(input)
                    }
                    EditorKind.MEAL -> {
                        val type = checkNotNull(draft.mealType)
                        if (id != null) {
                            repository.updateMealDetails(id, MealDetailsInput(draft.title, type, draft.startTime, draft.note))
                        } else {
                            repository.createMeal(MealCreateInput(draft.title, draft.date, type, draft.startTime, draft.note))
                        }
                    }
                    else -> error("Unsupported editor kind")
                }
            }
            EditorKind.EXERCISE -> error("Exercise already handled")
        }
    }

    fun setCompleted(completed: Boolean) {
        val existing = target as? EditorTarget.Existing ?: return
        val current = state.value.completed ?: return
        if (current == completed) return
        when (kind) {
            EditorKind.TASK -> write { taskMutations.setTaskCompleted(existing.id, completed) }
            EditorKind.WORKOUT -> write { repository.setWorkoutCompleted(existing.id, completed) }
            else -> Unit
        }
    }

    fun moveExercise(id: String, direction: MoveDirection) {
        val exercises = state.value.exercises
        val index = exercises.indexOfFirst { it.id == id }
        val neighbor = if (direction == MoveDirection.UP) index - 1 else index + 1
        if (index !in exercises.indices || neighbor !in exercises.indices) return
        write(onMissing = { mutableState.value = state.value.copy(missingExercise = true) }) {
            repository.moveExercise(id, direction)
        }
    }

    fun requestAddExercise() {
        val workout = target as? EditorTarget.Existing ?: return
        if (kind == EditorKind.WORKOUT) requestExercise(EditorNavigation.AddExercise(workout.id))
    }

    fun requestEditExercise(id: String) {
        if (state.value.exercises.any { it.id == id }) requestExercise(EditorNavigation.EditExercise(id))
    }

    private fun requestExercise(destination: EditorNavigation) {
        if (!canWrite()) return
        if (state.value.isDirty) {
            pendingExercise = destination
            mutableState.value = state.value.copy(confirmation = EditorConfirmation.OPEN_EXERCISE)
        } else {
            mutableState.value = state.value.copy(navigation = destination)
        }
    }

    fun saveAndOpenExercise() {
        if (state.value.confirmation != EditorConfirmation.OPEN_EXERCISE) return
        val destination = pendingExercise ?: return
        dismissConfirmation()
        saveDraft(thenOpen = destination)
    }

    fun requestOpenExistingWorkout() {
        if (!canWrite()) return
        val id = state.value.conflictingWorkoutId ?: return
        if (state.value.isDirty) {
            mutableState.value = state.value.copy(confirmation = EditorConfirmation.OPEN_WORKOUT)
        } else {
            finish(EditorNavigation.OpenWorkout(id))
        }
    }

    fun requestDelete() {
        if (isExisting && canWrite()) {
            mutableState.value = state.value.copy(confirmation = EditorConfirmation.DELETE)
        }
    }

    fun requestBack() {
        val current = state.value
        if (current.isSaving || current.finished || current.navigation != null || current.confirmation != null) return
        if (current.isDirty) {
            mutableState.value = current.copy(confirmation = EditorConfirmation.DISCARD)
        } else {
            finishBack()
        }
    }

    fun dismissConfirmation() {
        pendingExercise = null
        mutableState.value = state.value.copy(confirmation = null)
    }

    fun confirm() {
        val confirmation = state.value.confirmation ?: return
        val destination = pendingExercise
        dismissConfirmation()
        when (confirmation) {
            EditorConfirmation.DISCARD -> finishBack()
            EditorConfirmation.DELETE -> {
                val existing = target as? EditorTarget.Existing ?: return
                write(onSuccess = { finish() }) {
                    when (kind) {
                        EditorKind.ACTIVITY -> repository.deleteActivity(existing.id)
                        EditorKind.TASK -> taskMutations.deleteTask(existing.id)
                        EditorKind.WORKOUT -> repository.deleteWorkout(existing.id)
                        EditorKind.EXERCISE -> repository.deleteExercise(existing.id)
                        EditorKind.MEAL -> repository.deleteMeal(existing.id)
                    }
                }
            }
            EditorConfirmation.OPEN_EXERCISE -> {
                if (!canWrite() || destination == null) return
                replaceDraft(checkNotNull(latestRecord).draft)
                mutableState.value = state.value.copy(navigation = destination)
            }
            EditorConfirmation.OPEN_WORKOUT -> state.value.conflictingWorkoutId?.let {
                finish(EditorNavigation.OpenWorkout(it))
            }
        }
    }

    fun consumeNavigation(): EditorNavigation? {
        val current = state.value
        val navigation = current.navigation ?: return null
        mutableState.value = current.copy(navigation = null)
        if (current.finished) navigationConsumed = true
        return navigation
    }

    fun consumeFinish(): Boolean {
        if (!state.value.finished || state.value.navigation != null || navigationConsumed) return false
        navigationConsumed = true
        return true
    }

    private fun finish(navigation: EditorNavigation? = null) {
        mutableState.value = state.value.copy(finished = true, navigation = navigation)
    }

    private fun finishBack() {
        finish(if (state.value.read == EditorRead.MISSING) EditorNavigation.ReturnToDay else null)
    }

    private fun canWrite(): Boolean = state.value.let {
        it.read == EditorRead.READY && !it.isSaving && !it.finished && it.confirmation == null && it.navigation == null
    }

    private fun changeDraft(field: String, change: EditorDraft.() -> EditorDraft) {
        if (!canWrite()) return
        val draft = state.value.draft?.change() ?: return
        savedState.writeDraft(DRAFT, draft)
        mutableState.value = state.value.copy(draft = draft, fieldErrors = state.value.fieldErrors - field)
    }

    private fun showRecord(record: EditorRecord) {
        latestRecord = record
        if (state.value.draft == null || (kind == EditorKind.WORKOUT && !state.value.isDirty && !state.value.isSaving)) {
            replaceDraft(record.draft)
        }
        mutableState.value = state.value.copy(
            completed = record.completed,
            exercises = record.exercises,
            read = EditorRead.READY,
        )
    }

    private fun replaceDraft(draft: EditorDraft) {
        savedState.writeDraft(ORIGINAL, draft)
        savedState.writeDraft(DRAFT, draft)
        mutableState.value = state.value.copy(draft = draft, original = draft, fieldErrors = emptyMap())
    }

    private fun showMissing() {
        pendingExercise = null
        mutableState.value = state.value.copy(
            read = EditorRead.MISSING,
            completed = null,
            exercises = emptyList(),
            confirmation = state.value.confirmation.takeIf { it == EditorConfirmation.DISCARD },
        )
    }

    private fun showFieldErrors(errors: Map<String, FieldError>) {
        mutableState.value = state.value.copy(
            fieldErrors = errors,
            focusErrorRequest = state.value.focusErrorRequest + 1,
            writeError = false,
        )
    }

    private fun <T> write(
        onSuccess: (T) -> Unit = {},
        onMissing: () -> Unit = ::showMissing,
        action: suspend () -> RepoResult<T>,
    ) {
        if (!canWrite()) return
        mutableState.value = state.value.copy(
            isSaving = true, writeError = false, missingExercise = false, conflictingWorkoutId = null,
        )
        viewModelScope.launch {
            try {
                when (val result = action()) {
                    is RepoResult.Success -> onSuccess(result.value)
                    is RepoResult.Failure -> when (result.error.code) {
                        ErrorCode.NOT_FOUND -> onMissing()
                        ErrorCode.WORKOUT_EXISTS -> mutableState.value = state.value.copy(
                            conflictingWorkoutId = result.error.entityId,
                            writeError = result.error.entityId == null,
                        )
                        ErrorCode.VALIDATION_FAILED -> showFieldErrors(result.error.fields)
                        else -> mutableState.value = state.value.copy(writeError = true)
                    }
                }
            } finally {
                mutableState.value = state.value.copy(isSaving = false)
            }
        }
    }

    private companion object {
        const val DRAFT = "editorDraft"
        const val ORIGINAL = "editorOriginal"
    }
}
