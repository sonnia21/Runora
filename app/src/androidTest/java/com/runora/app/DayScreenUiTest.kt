package com.runora.app

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.coordination.NoInstalledTaskWidgets
import com.runora.app.coordination.TaskMutationCoordinator
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.di.editorFactory
import com.runora.app.model.DaySnapshot
import com.runora.app.model.ErrorCode
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.ui.day.DayViewModel
import com.runora.app.ui.navigation.RunoraNavHost
import com.runora.app.ui.theme.RunoraTheme
import java.time.LocalDate
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DayScreenUiTest {
    @get:Rule
    val compose = createComposeRule()
    private val store = ViewModelStore()
    private val clock = TestFixtures.TestClock()
    private val database = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext,
        RunoraDatabase::class.java,
    ).build()
    private val repository = RoomPlannerRepository(database, clock)
    private val taskMutations = TaskMutationCoordinator(repository, NoInstalledTaskWidgets)

    @After
    fun close() {
        compose.runOnUiThread { store.clear() }
        database.close()
    }

    @Test
    fun observedRoomDayRendersAllCategoriesAndNextDayRemainsEmpty() {
        launch(repository::observeDay)
        awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithText("Zatiaľ žiadne aktivity.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pridať tréning").assertHasClickAction()
        compose.onNodeWithContentDescription("Pridať jedlo").assertHasClickAction()

        runBlocking { TestFixtures.seedPlannedDay(database, clock) }
        awaitText("Škola")
        compose.onNodeWithText("Tento deň ešte nemá plán.").assertDoesNotExist()
        compose.onNodeWithText("Škola").assertTextContains("09:00").assertHasClickAction()
        compose.onNodeWithText("Prechádzka").assertTextContains("18:00").assertHasClickAction()
        compose.onNodeWithText("1 z 3").assertIsDisplayed()
        compose.onNodeWithText("Prezentácia").assertTextContains("Nesplnená").assertHasClickAction()
        compose.onNodeWithText("Nakúpiť").assertTextContains("Splnená").assertHasClickAction()
        captureUiEvidence("fixture-day-content")
        compose.onNodeWithText("Horná časť tela").performScrollTo().assertIsDisplayed()
            .assertTextContains("Nedokončený").assertHasClickAction()
        compose.onNodeWithContentDescription("Pridať tréning").assertDoesNotExist()
        compose.onNodeWithText("Olovrant").performScrollTo().assertIsDisplayed()
            .assertTextContains("Snack · 15:00").assertHasClickAction()
        compose.onNodeWithText("Desiata").performScrollTo().assertIsDisplayed().assertTextContains("Snack")
            .assertHasClickAction()

        compose.onNodeWithContentDescription("Nasledujúci deň").performScrollTo().assertIsDisplayed().performClick()
        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").assertExists()
        awaitText("Tento deň ešte nemá plán.")
        compose.onNodeWithText("Škola").assertDoesNotExist()
    }

    @Test
    fun failedReadShowsErrorAndRetryResubscribes() {
        val first = CompletableDeferred<RepoResult<DaySnapshot>>()
        val second = CompletableDeferred<RepoResult<DaySnapshot>>()
        var reads = 0
        launch { date ->
            assertEquals(TestFixtures.PLAN_DATE, date)
            flow {
                val answer = if (++reads == 1) first else second
                emit(answer.await())
            }
        }
        compose.onNodeWithText("Načítavanie plánu…").assertIsDisplayed()
        compose.onNodeWithText("Tento deň ešte nemá plán.").assertDoesNotExist()
        captureUiEvidence("fixture-day-loading")
        first.complete(RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE)))
        val message = "Údaje sa nepodarilo načítať."
        compose.onNodeWithText(message).assertIsDisplayed()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, message))
        compose.onNodeWithText("Tento deň ešte nemá plán.").assertDoesNotExist()
        captureUiEvidence("fixture-day-error")

        compose.onNodeWithText("Skúsiť znova").performClick()
        compose.onNodeWithText("Načítavanie plánu…").assertIsDisplayed()
        second.complete(RepoResult.Success(DaySnapshot(clock.date, emptyList(), emptyList(), null, emptyList())))
        compose.onNodeWithText("Tento deň ešte nemá plán.").assertIsDisplayed()
        compose.onNodeWithText(message).assertDoesNotExist()
        compose.runOnIdle { assertEquals(2, reads) }
    }

    private fun launch(observeDay: (LocalDate) -> Flow<RepoResult<DaySnapshot>>) {
        val viewModel = compose.runOnUiThread {
            DayViewModel(SavedStateHandle(), clock, observeDay, taskMutations::setTaskCompleted)
                .also { store.put("day", it) }
        }
        compose.setContent {
            RunoraTheme {
                RunoraNavHost(viewModel) { kind, target ->
                    editorFactory(kind, target, repository, taskMutations)
                }
            }
        }
    }

    private fun awaitText(text: String) {
        compose.waitUntil(5_000) { compose.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty() }
    }
}
