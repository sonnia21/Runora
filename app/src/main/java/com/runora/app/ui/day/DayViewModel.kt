package com.runora.app.ui.day

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runora.app.domain.AppClock
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoResult
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

internal sealed interface DayContent {
    data object Loading : DayContent
    data object Empty : DayContent
    data object Error : DayContent
    data class Content(val snapshot: DaySnapshot) : DayContent
}

internal data class DayUiState(
    val selectedDate: LocalDate,
    val today: LocalDate,
    val content: DayContent = DayContent.Loading,
    val writingTaskIds: Set<String> = emptySet(),
    val taskWriteError: TaskWriteError? = null,
)

internal data class TaskWriteError(val id: String, val completed: Boolean, val code: ErrorCode)

internal class DayViewModel(
    private val savedState: SavedStateHandle,
    private val clock: AppClock,
    private val observeDay: (LocalDate) -> Flow<RepoResult<DaySnapshot>>,
    private val setTaskCompleted: suspend (String, Boolean) -> RepoResult<Unit>,
) : ViewModel() {
    private val mutableState = MutableStateFlow(initialState())
    val state = mutableState.asStateFlow()
    private var dayRead: Job? = null

    init {
        readSelectedDate()
    }

    fun selectDate(date: LocalDate) {
        if (!DateRules.isSupported(date) || date == state.value.selectedDate) return
        savedState[SELECTED_DAY] = date.toEpochDay()
        mutableState.value = state.value.copy(
            selectedDate = date,
            content = DayContent.Loading,
            taskWriteError = null,
        )
        readSelectedDate()
    }

    fun refreshToday() {
        val previous = state.value
        val today = clock.today()
        if (today == previous.today) return
        mutableState.value = previous.copy(today = today)
        if (previous.selectedDate == DateRules.clamp(previous.today)) {
            selectDate(DateRules.clamp(today))
        }
    }

    fun goToToday() {
        val today = clock.today()
        mutableState.value = state.value.copy(today = today)
        selectDate(DateRules.clamp(today))
    }

    fun retry() {
        readSelectedDate()
    }

    fun changeTaskCompleted(id: String, completed: Boolean) {
        val current = state.value
        val tasks = (current.content as? DayContent.Content)?.snapshot?.tasks ?: return
        val task = tasks.firstOrNull { it.id == id } ?: return
        if (id in current.writingTaskIds || task.isCompleted == completed) return
        mutableState.value = current.copy(
            writingTaskIds = current.writingTaskIds + id,
            taskWriteError = current.taskWriteError.takeUnless { it?.id == id },
        )
        viewModelScope.launch {
            try {
                val result = setTaskCompleted(id, completed)
                if (result is RepoResult.Failure && state.value.selectedDate == current.selectedDate) {
                    mutableState.value = state.value.copy(
                        taskWriteError = TaskWriteError(id, completed, result.error.code),
                    )
                }
            } finally {
                mutableState.value = state.value.copy(writingTaskIds = state.value.writingTaskIds - id)
            }
        }
    }

    fun retryTaskWrite() {
        val error = state.value.taskWriteError ?: return
        mutableState.value = state.value.copy(taskWriteError = null)
        changeTaskCompleted(error.id, error.completed)
    }

    private fun initialState(): DayUiState {
        val today = clock.today()
        val restoredEpoch = savedState.get<Long>(SELECTED_DAY)
        val selectedDate = restoredEpoch?.let(DateRules::supportedDate) ?: DateRules.clamp(today)
        savedState[SELECTED_DAY] = selectedDate.toEpochDay()
        return DayUiState(selectedDate, today)
    }

    private fun readSelectedDate() {
        dayRead?.cancel()
        val date = state.value.selectedDate
        mutableState.value = state.value.copy(content = DayContent.Loading)
        dayRead = viewModelScope.launch {
            observeDay(date).collect { result ->
                val content = when (result) {
                    is RepoResult.Success -> result.value.toDayContent()
                    is RepoResult.Failure -> DayContent.Error
                }
                mutableState.value = state.value.copy(content = content)
            }
        }
    }

    private fun DaySnapshot.toDayContent(): DayContent =
        if (activities.isEmpty() && tasks.isEmpty() && workout == null && meals.isEmpty()) {
            DayContent.Empty
        } else {
            DayContent.Content(this)
        }

    private companion object {
        const val SELECTED_DAY = "selectedDateEpochDay"
    }
}
