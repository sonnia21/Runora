package com.runora.app.ui.day

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.runora.app.domain.AppClock
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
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
)

internal class DayViewModel(
    private val savedState: SavedStateHandle,
    private val clock: AppClock,
    private val observeDay: (LocalDate) -> Flow<RepoResult<DaySnapshot>>,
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
        mutableState.value = state.value.copy(selectedDate = date, content = DayContent.Loading)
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

    private fun initialState(): DayUiState {
        val today = clock.today()
        val restoredEpoch = savedState.get<Long>(SELECTED_DAY)
        val selectedDate = restoredEpoch
            ?.takeIf { it in DateRules.firstDate.toEpochDay()..DateRules.lastDate.toEpochDay() }
            ?.let(LocalDate::ofEpochDay)
            ?: DateRules.clamp(today)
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
