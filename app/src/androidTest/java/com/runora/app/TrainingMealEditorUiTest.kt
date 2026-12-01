package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.pressBack
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.model.ErrorCode
import com.runora.app.model.ExerciseInput
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealType
import com.runora.app.model.MoveDirection
import com.runora.app.model.RepoError
import com.runora.app.model.RepoResult
import com.runora.app.model.WorkoutCreateInput
import com.runora.app.ui.editor.EditorDraft
import com.runora.app.ui.editor.EditorKind
import com.runora.app.ui.editor.EditorRecord
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TrainingMealEditorUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)
    private val repository get() = fixture.repository
    private val date = TestFixtures.PLAN_DATE

    @After
    fun close() = fixture.close()

    @Test
    fun workoutDraftAndPendingSaveSurviveRecreation() {
        val write = PendingWrite()
        fixture.launch(editorWrites = object : PlannerRepository by repository {
            override suspend fun createWorkout(input: WorkoutCreateInput): RepoResult<String> {
                write.awaitRelease()
                return repository.createWorkout(input)
            }
        })
        compose.awaitText("Na tento deň nemáš tréning.")
        compose.onNodeWithContentDescription("Pridať tréning").revealAndClick()
        compose.awaitText("Nový tréning")
        compose.field("Názov*").performTextReplacement("Zapísaný tréning")
        compose.field("Poznámka").performTextReplacement("Po otočení")
        recreateAndKeepDraft("Zapísaný tréning")
        compose.field("Poznámka").assertTextContains("Po otočení")
        saveAndReleaseAfterRecreation(write)
        compose.awaitText("Upraviť tréning")
        compose.activityRule.scenario.recreate()
        compose.awaitText("Zatiaľ žiadne cviky.")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Zapísaný tréning")
        assertEquals(1, write.attempts.get())
        assertEquals("Po otočení", runBlocking { repository.observeDay(date).first().value().workout!!.workout.note })
    }

    @Test
    fun exerciseDraftAndPendingSaveSurviveRecreation() {
        val workout = seedWorkout()
        val write = PendingWrite()
        fixture.launch(editorWrites = object : PlannerRepository by repository {
            override suspend fun createExercise(workoutId: String, input: ExerciseInput): RepoResult<String> {
                write.awaitRelease()
                return repository.createExercise(workoutId, input)
            }
        })
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Pridať cvik").revealAndClick()
        compose.awaitText("Nový cvik")
        compose.field("Názov*").performTextReplacement("Rozpísaný cvik")
        compose.field("Série*").performTextReplacement("3")
        compose.field("Opakovania*").performTextReplacement("8")
        compose.field("Hmotnosť (kg)").performTextReplacement("25,50")
        recreateAndKeepDraft("Rozpísaný cvik")
        compose.field("Série*").assertTextContains("3")
        compose.field("Opakovania*").assertTextContains("8")
        compose.field("Hmotnosť (kg)").assertTextContains("25,50")
        saveAndReleaseAfterRecreation(write)
        compose.awaitText("Rozpísaný cvik")
        compose.activityRule.scenario.recreate()
        compose.awaitText("Rozpísaný cvik")
        assertEquals(1, write.attempts.get())
        assertEquals(2_550, runBlocking { repository.loadWorkout(workout).value()!!.exercises.single().weightHundredthsKg })
    }

    @Test
    fun mealDraftAndPendingSaveSurviveRecreation() {
        val write = PendingWrite()
        fixture.launch(editorWrites = object : PlannerRepository by repository {
            override suspend fun createMeal(input: MealCreateInput): RepoResult<String> {
                write.awaitRelease()
                return repository.createMeal(input)
            }
        })
        openNewMeal()
        compose.field("Názov*").performTextReplacement("Rozpísané jedlo")
        compose.field("Poznámka").performTextReplacement("Aj poznámka")
        closeSoftKeyboard()
        selectDinner()
        recreateAndKeepDraft("Rozpísané jedlo")
        compose.awaitText("Večera")
        compose.field("Poznámka").assertTextContains("Aj poznámka")
        saveAndReleaseAfterRecreation(write)
        compose.awaitText("Rozpísané jedlo")
        compose.activityRule.scenario.recreate()
        compose.awaitText("Rozpísané jedlo")
        assertEquals(1, write.attempts.get())
        assertEquals(MealType.DINNER, runBlocking { repository.observeDay(date).first().value().meals.single().type })
    }

    @Test
    fun failedMealSaveKeepsDraftAndCanRetry() {
        val attempts = AtomicInteger()
        fixture.launch(editorWrites = object : PlannerRepository by repository {
            override suspend fun createMeal(input: MealCreateInput): RepoResult<String> =
                if (attempts.incrementAndGet() == 1) RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE))
                else repository.createMeal(input)
        })
        openNewMeal()
        compose.field("Názov*").performTextReplacement("Zachované jedlo")
        compose.field("Poznámka").performTextReplacement("Nachystať vopred")
        closeSoftKeyboard()
        selectDinner()
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Zmenu sa nepodarilo uložiť.")
        compose.field("Názov*").assertTextContains("Zachované jedlo")
        compose.field("Poznámka").assertTextContains("Nachystať vopred")
        compose.awaitText("Večera")
        assertEquals(0, runBlocking { repository.observeDay(date).first().value().meals.size })
        captureUiEvidence("step5-editor-write-error")
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Zachované jedlo")
        assertEquals(2, attempts.get())
        assertEquals(1, runBlocking { repository.observeDay(date).first().value().meals.size })
    }

    @Test
    fun workoutReadFailureIsDistinctFromEmptyAndRetryReloads() {
        val workout = seedWorkout()
        val failedRead = CompletableDeferred<Unit>()
        val reads = AtomicInteger()
        fixture.launch(recordObserver = { kind, _ ->
            if (kind != EditorKind.WORKOUT) null else { id ->
                flow {
                    if (reads.incrementAndGet() == 1) {
                        failedRead.await()
                        emit(RepoResult.Failure(RepoError(ErrorCode.STORAGE_FAILURE)))
                    } else {
                        emit(RepoResult.Success(repository.loadWorkout(id).value()?.let {
                            EditorRecord(EditorDraft(it.workout.date, it.workout.title), it.workout.isCompleted, it.exercises)
                        }))
                    }
                }
            }
        })
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Načítavanie položky…")
        compose.onNodeWithText("Zatiaľ žiadne cviky.").assertDoesNotExist()
        failedRead.complete(Unit)
        compose.awaitText("Údaje sa nepodarilo načítať.")
        compose.onNodeWithText("Zatiaľ žiadne cviky.").assertDoesNotExist()
        captureUiEvidence("step5-editor-read-error")
        compose.onNodeWithText("Skúsiť znova").revealAndClick()
        compose.awaitText("Zatiaľ žiadne cviky.")
        assertEquals(2, reads.get())
        assertEquals(workout, runBlocking { repository.observeDay(date).first().value().workout!!.workout.id })
    }

    @Test
    fun externallyDeletedParentAndMealCannotBeResurrected() {
        val selectedDate = date.plusDays(1)
        val workout = runBlocking {
            repository.createWorkout(WorkoutCreateInput("Plán cvikov", selectedDate, null)).value()
        }
        val meal = runBlocking {
            repository.createMeal(MealCreateInput("Obed na odstránenie", selectedDate, MealType.LUNCH, null, null)).value()
        }
        fixture.launch()
        compose.onNodeWithContentDescription("Nasledujúci deň").performClick()
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Pridať cvik").revealAndClick()
        compose.awaitText("Nový cvik")
        compose.field("Názov*").performTextReplacement("Rozpísaný cvik")
        closeSoftKeyboard()
        runBlocking { repository.deleteWorkout(workout).value() }
        compose.awaitText("Táto položka už nie je dostupná.")
        compose.onNodeWithText("Uložiť").assertDoesNotExist()
        pressBack()
        compose.awaitText("Zahodiť zmeny?")
        compose.onNodeWithText("Pokračovať v úprave").performClick()
        compose.activityRule.scenario.recreate()
        compose.awaitText("Nový cvik")
        compose.awaitText("Táto položka už nie je dostupná.")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Zahodiť zmeny?")
        compose.onNodeWithText("Zahodiť").performClick()
        compose.awaitText("Na tento deň nemáš tréning.")
        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").assertIsDisplayed()
        compose.onNodeWithText("Upraviť tréning").assertDoesNotExist()
        compose.onNodeWithText("Táto položka už nie je dostupná.").assertDoesNotExist()
        compose.activityRule.scenario.recreate()
        compose.awaitText("Na tento deň nemáš tréning.")
        compose.onNodeWithContentDescription("Piatok 20. 11. 2026, vybrať dátum").assertIsDisplayed()
        compose.awaitText("Obed na odstránenie").revealAndClick()
        compose.awaitText("Upraviť jedlo")
        compose.field("Názov*").performTextReplacement("Stará úprava")
        closeSoftKeyboard()
        runBlocking { repository.deleteMeal(meal).value() }
        compose.awaitText("Táto položka už nie je dostupná.")
        compose.onNodeWithText("Uložiť").assertDoesNotExist()
        assertNull(runBlocking { repository.loadWorkout(workout).value() })
        assertNull(runBlocking { repository.loadMeal(meal).value() })
    }

    @Test
    fun cleanNewExerciseReturnsToDayWhenWorkoutIsDeleted() {
        val workout = seedWorkout()
        fixture.launch()
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Pridať cvik").revealAndClick()
        compose.awaitText("Nový cvik")
        runBlocking { repository.deleteWorkout(workout).value() }
        compose.awaitText("Táto položka už nie je dostupná.")
        pressBack()
        compose.awaitText("Na tento deň nemáš tréning.")
        compose.onNodeWithText("Zahodiť zmeny?").assertDoesNotExist()
        compose.onNodeWithText("Upraviť tréning").assertDoesNotExist()
    }

    @Test
    fun backFromExerciseReturnsToWorkoutWhileAvailableAndToDayAfterExternalDelete() {
        val workout = seedWorkout()
        val exercise = runBlocking {
            repository.createExercise(workout, ExerciseInput("Cvik na odstránenie", 3, 8, null)).value()
        }
        fixture.launch()
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Pridať cvik").revealAndClick()
        compose.awaitText("Nový cvik")
        pressBack()
        compose.awaitText("Upraviť tréning")
        compose.awaitText("Cvik na odstránenie").revealAndClick()
        compose.awaitText("Upraviť cvik")
        pressBack()
        compose.awaitText("Upraviť tréning")
        compose.awaitText("Cvik na odstránenie").revealAndClick()
        compose.awaitText("Upraviť cvik")
        runBlocking { repository.deleteExercise(exercise).value() }
        compose.awaitText("Táto položka už nie je dostupná.")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Runora")
        compose.onNodeWithText("Zahodiť zmeny?").assertDoesNotExist()
        compose.onNodeWithText("Upraviť tréning").assertDoesNotExist()
        compose.awaitText("Plán cvikov").revealAndClick()
        compose.awaitText("Zatiaľ žiadne cviky.")
    }

    @Test
    fun exerciseRemovedDuringMoveLeavesWorkoutAvailable() {
        val day = runBlocking { fixture.seedPlannedDay() }
        fixture.launch(editorWrites = object : PlannerRepository by repository {
            override suspend fun moveExercise(id: String, direction: MoveDirection): RepoResult<Unit> {
                repository.deleteExercise(id).value()
                return repository.moveExercise(id, direction)
            }
        })
        compose.awaitText("Horná časť tela").revealAndClick()
        compose.awaitText("Cviky")
        compose.onNodeWithContentDescription("Posunúť nižšie: A").revealAndClick()
        compose.awaitText("Táto položka už nie je dostupná.")
        compose.field("Názov*").assertTextContains("Horná časť tela")
        compose.awaitNoText("A")
        val remaining = runBlocking { repository.loadWorkout(day.workout).value()!!.exercises }
        assertEquals(day.exercises.drop(1), remaining.map { it.id })
        assertEquals(listOf(0, 1), remaining.map { it.position })
    }

    private fun recreateAndKeepDraft(title: String) {
        closeSoftKeyboard()
        compose.activityRule.scenario.recreate()
        compose.field("Názov*").assertTextContains(title)
        pressBack()
        compose.awaitText("Zahodiť zmeny?")
        compose.onNodeWithText("Pokračovať v úprave").performClick()
        compose.field("Názov*").assertTextContains(title)
    }

    private fun saveAndReleaseAfterRecreation(write: PendingWrite) {
        compose.onNodeWithText("Uložiť").revealAndClick()
        compose.awaitText("Ukladá sa zmena…")
        compose.onNodeWithText("Uložiť").assertIsNotEnabled()
        compose.activityRule.scenario.recreate()
        compose.awaitText("Ukladá sa zmena…")
        compose.onNodeWithText("Uložiť").assertIsNotEnabled()
        assertEquals(1, write.attempts.get())
        write.release.complete(Unit)
    }

    private fun openNewMeal() {
        compose.awaitText("Zatiaľ žiadne jedlá.")
        compose.onNodeWithContentDescription("Pridať jedlo").revealAndClick()
        compose.awaitText("Nové jedlo")
    }

    private fun selectDinner() {
        compose.onNodeWithText("Vybrať typ jedla").revealAndClick()
        compose.awaitText("Večera").performClick()
    }

    private fun seedWorkout() = runBlocking {
        repository.createWorkout(WorkoutCreateInput("Plán cvikov", date, null)).value()
    }

    private class PendingWrite {
        val attempts = AtomicInteger()
        val release = CompletableDeferred<Unit>()

        suspend fun awaitRelease() {
            attempts.incrementAndGet()
            release.await()
        }
    }
}
