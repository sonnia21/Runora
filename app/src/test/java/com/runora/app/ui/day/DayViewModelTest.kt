package com.runora.app.ui.day

import androidx.lifecycle.SavedStateHandle
import com.runora.app.domain.AppClock
import com.runora.app.domain.DateRules
import com.runora.app.model.DaySnapshot
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskItem
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DayViewModelTest {
    private val date = LocalDate.of(2026, 11, 19)
    private val clock = TestClock(date)
    private val reader = FakeDayRepository()
    private val saved = SavedStateHandle()

    @Before
    fun setMainDispatcher() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun resetMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun readFailureIsNotEmpty() = runTest {
        val viewModel = viewModel()
        assertEquals(DayContent.Loading, viewModel.state.value.content)

        reader.respond(RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE)))
        runCurrent()
        assertEquals(DayContent.Error, viewModel.state.value.content)
        assertEquals(listOf(date), reader.subscriptions)

        viewModel.retry()
        assertEquals(DayContent.Loading, viewModel.state.value.content)
        reader.respond(RepoResult.Success(empty(date)))
        runCurrent()
        assertEquals(DayContent.Empty, viewModel.state.value.content)
        assertEquals(listOf(date, date), reader.subscriptions)
    }

    @Test
    fun dateChangesCancelPreviousReadAndRestoreSelection() = runTest {
        val viewModel = viewModel()
        runCurrent()
        assertEquals(listOf(date), reader.subscriptions)

        val future = date.plusDays(1)
        val snapshot = empty(future).copy(
            tasks = listOf(TaskItem("00000000-0000-4000-8000-000000000001", "Čítať", future, null, false, 1L)),
        )
        viewModel.selectDate(future)
        assertEquals(DayUiState(future, date), viewModel.state.value)
        reader.respond(RepoResult.Success(snapshot))
        runCurrent()
        assertEquals(DayUiState(future, date, DayContent.Content(snapshot)), viewModel.state.value)

        reader.respond(RepoResult.Success(snapshot))
        val restored = viewModel(SavedStateHandle(mapOf("selectedDateEpochDay" to saved.get<Long>("selectedDateEpochDay"))))
        runCurrent()
        assertEquals(viewModel.state.value, restored.state.value)
        assertEquals(listOf(date, future, future), reader.subscriptions)
    }

    @Test
    fun outOfRangeTodayClampsAndSelectionDoesNotFollowClockUnlessShowingToday() = runTest {
        clock.date = DateRules.firstDate.minusDays(1)
        val viewModel = viewModel(SavedStateHandle(mapOf("selectedDateEpochDay" to Long.MAX_VALUE)))
        assertEquals(DayUiState(DateRules.firstDate, clock.date), viewModel.state.value)
        viewModel.selectDate(clock.date)
        assertEquals(DateRules.firstDate, viewModel.state.value.selectedDate)

        clock.date = date
        viewModel.refreshToday()
        assertEquals(date, viewModel.state.value.selectedDate)

        val earlier = date.minusDays(2)
        viewModel.selectDate(earlier)
        clock.date = date.plusDays(1)
        viewModel.refreshToday()
        assertEquals(DayUiState(earlier, clock.date), viewModel.state.value)

        clock.date = DateRules.lastDate.plusDays(1)
        viewModel.goToToday()
        reader.respond(RepoResult.Success(empty(DateRules.lastDate)))
        runCurrent()
        assertEquals(DayUiState(DateRules.lastDate, clock.date, DayContent.Empty), viewModel.state.value)
        assertEquals(listOf(DateRules.lastDate), reader.subscriptions)
    }

    private fun viewModel(handle: SavedStateHandle = saved) =
        DayViewModel(handle, clock, reader::observeDay) { _, _ -> RepoResult.Success(Unit) }

    private fun empty(date: LocalDate) = DaySnapshot(date, emptyList(), emptyList(), null, emptyList())

    private class TestClock(var date: LocalDate) : AppClock {
        override fun today() = date
        override fun nowMillis() = 0L
    }

    private class FakeDayRepository {
        private val responses = Channel<RepoResult<DaySnapshot>>(Channel.UNLIMITED)
        val subscriptions = mutableListOf<LocalDate>()

        fun observeDay(date: LocalDate) = flow {
            subscriptions.add(date)
            emit(responses.receive())
        }

        fun respond(result: RepoResult<DaySnapshot>) {
            check(responses.trySend(result).isSuccess)
        }
    }
}
