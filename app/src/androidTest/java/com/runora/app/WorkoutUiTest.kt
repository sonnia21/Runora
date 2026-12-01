package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.runora.app.model.WorkoutCreateInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class WorkoutUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)
    private val repository get() = fixture.repository
    private val date = TestFixtures.PLAN_DATE

    @After
    fun close() = fixture.close()

    @Test
    fun saveHeaderBeforeAddingExercisesAndOffersExistingOnConflict() {
        fixture.launch()
        openNewWorkout()
        compose.onNodeWithText("Pridať cvik").assertDoesNotExist()
        compose.onNodeWithText("Dátum*").assertDoesNotExist()
        compose.field("Názov*").performTextReplacement("Prvý tréning")
        compose.field("Poznámka").performTextReplacement("Jemný štart")
        save()
        compose.awaitText("Zatiaľ žiadne cviky.")
        compose.awaitText("Nedokončený")
        val created = runBlocking { repository.observeDay(date).first().value().workout!!.workout }
        assertEquals(date, created.date)
        assertEquals("Jemný štart", created.note)
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Prvý tréning")
        compose.onNodeWithContentDescription("Pridať tréning").assertDoesNotExist()

        runBlocking { repository.deleteWorkout(created.id).value() }
        openNewWorkout()
        compose.field("Názov*").performTextReplacement("Duplicitný tréning")
        val existing = runBlocking {
            repository.createWorkout(WorkoutCreateInput("Tréning počas úpravy", date, null)).value()
        }
        save()
        compose.awaitText("Na tento deň už tréning existuje.")
        compose.field("Názov*").assertTextContains("Duplicitný tréning")
        captureUiEvidence("step5-workout-conflict")
        compose.onNodeWithText("Otvoriť tréning").revealAndClick()
        compose.awaitText("Zahodiť zmeny?")
        compose.onNodeWithText("Zahodiť").performClick()
        compose.awaitText("Zatiaľ žiadne cviky.")
        compose.field("Názov*").assertTextContains("Tréning počas úpravy")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Tréning počas úpravy")
        assertEquals(existing, runBlocking { repository.observeDay(date).first().value().workout!!.workout.id })
        compose.onNodeWithText("Nový tréning").assertDoesNotExist()
    }

    @Test
    fun statusAndMoveLeaveDraftAndExerciseOpeningRequiresDecision() {
        val seeded = runBlocking { fixture.seedPlannedDay() }
        fixture.launch()
        openSeededWorkout()
        val upA = compose.onNodeWithContentDescription("Posunúť vyššie: A")
        val downA = compose.onNodeWithContentDescription("Posunúť nižšie: A")
        upA.assertIsNotEnabled()
        compose.onNodeWithContentDescription("Posunúť nižšie: C").assertIsNotEnabled()
        compose.field("Názov*").performTextReplacement("Rozpísaný tréning")
        closeSoftKeyboard()
        compose.onNodeWithText("Dokončiť tréning").revealAndClick()
        compose.awaitText("Dokončený")
        assertTrue(runBlocking { repository.loadWorkout(seeded.workout).value()!!.workout.isCompleted })
        downA.revealAndClick()
        compose.waitUntil(10_000) {
            runBlocking { repository.loadWorkout(seeded.workout).value()!!.exercises.first().id == seeded.exercises[1] }
        }
        compose.onNodeWithText("Znovu otvoriť").revealAndClick()
        compose.awaitText("Nedokončený")
        val moved = runBlocking { repository.loadWorkout(seeded.workout).value()!! }
        assertEquals(listOf(seeded.exercises[1], seeded.exercises[0], seeded.exercises[2]), moved.exercises.map { it.id })
        assertEquals(listOf(0, 1, 2), moved.exercises.map { it.position })
        assertFalse(moved.workout.isCompleted)
        assertEquals("Horná časť tela", moved.workout.title)
        compose.field("Názov*").assertTextContains("Rozpísaný tréning")

        compose.onNodeWithText("Pridať cvik").revealAndClick()
        compose.awaitText("Neuložené zmeny tréningu")
        captureUiEvidence("step5-workout-draft-gate")
        compose.onNodeWithText("Pokračovať v úprave").performClick()
        compose.field("Názov*").assertTextContains("Rozpísaný tréning")
        compose.onNodeWithText("A").revealAndClick()
        compose.awaitText("Neuložené zmeny tréningu")
        compose.onNodeWithText("Zahodiť a pokračovať").performClick()
        compose.awaitText("Upraviť cvik")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Upraviť tréning")
        compose.field("Názov*").assertTextContains("Horná časť tela")
        compose.field("Názov*").performTextReplacement("Uložená hlavička")
        closeSoftKeyboard()
        repositorySetCompleted(seeded.workout)
        compose.awaitText("Dokončený")
        compose.onNodeWithText("Pridať cvik").revealAndClick()
        compose.awaitText("Neuložené zmeny tréningu")
        compose.onNodeWithText("Uložiť a pokračovať").performClick()
        compose.awaitText("Nový cvik")
        val committed = runBlocking { repository.loadWorkout(seeded.workout).value()!! }
        assertEquals("Uložená hlavička", committed.workout.title)
        assertTrue(committed.workout.isCompleted)
        assertEquals(moved.exercises, committed.exercises)
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Upraviť tréning")
        compose.onNodeWithText("Späť").revealAndClick()
        compose.awaitText("Uložená hlavička")
        compose.awaitText("Dokončený")
        compose.onNodeWithText("Uložená hlavička").revealAndClick()
        compose.awaitText("Cviky")
        compose.onNodeWithContentDescription("Posunúť vyššie: B").assertIsNotEnabled()
    }

    @Test
    fun deleteIncludesExercises() {
        val seeded = runBlocking { fixture.seedPlannedDay() }
        fixture.launch()
        openSeededWorkout()
        compose.awaitText("A")
        compose.awaitText("B")
        compose.awaitText("C")
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.awaitText("Vymazať tréning aj všetky jeho cviky?")
        captureUiEvidence("step5-workout-delete")
        compose.confirmDelete().performClick()
        compose.awaitText("Na tento deň nemáš tréning.")
        val day = runBlocking { repository.observeDay(date).first().value() }
        assertNull(day.workout)
        assertEquals(seeded.activities, day.activities.map { it.id })
        assertEquals(seeded.tasks.toSet(), day.tasks.map { it.id }.toSet())
        assertEquals(seeded.meals, day.meals.map { it.id })
        seeded.exercises.forEach { assertNull(runBlocking { repository.loadExercise(it).value() }) }
    }

    private fun openNewWorkout() {
        compose.awaitText("Na tento deň nemáš tréning.")
        compose.onNodeWithContentDescription("Pridať tréning").revealAndClick()
        compose.awaitText("Nový tréning")
    }

    private fun openSeededWorkout() {
        compose.awaitText("Horná časť tela").revealAndClick()
        compose.awaitText("Upraviť tréning")
    }

    private fun save() {
        closeSoftKeyboard()
        compose.onNodeWithText("Uložiť").revealAndClick()
    }

    private fun repositorySetCompleted(workout: String) = runBlocking {
        repository.setWorkoutCompleted(workout, true).value()
    }
}
