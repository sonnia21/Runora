package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.runora.app.model.WorkoutCreateInput
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ExerciseUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)
    private val repository get() = fixture.repository

    @After
    fun close() = fixture.close()

    @Test
    fun invalidInputFocusesFirstFieldAndExactWeightSupportsZeroAndNull() {
        val workout = runBlocking {
            repository.createWorkout(WorkoutCreateInput("Tréning na cviky", TestFixtures.PLAN_DATE, null)).value()
        }
        fixture.launch()
        compose.awaitText("Tréning na cviky").revealAndClick()
        compose.awaitText("Pridať cvik").revealAndClick()
        compose.awaitText("Nový cvik")
        compose.field("Názov*").performTextReplacement("Drep")
        compose.field("Série*").performTextReplacement("0")
        compose.field("Opakovania*").performTextReplacement("2.5")
        compose.field("Hmotnosť (kg)").performTextReplacement("1000")
        save()
        compose.awaitText("Hmotnosť musí byť od 0 do 999,99 kg.")
        compose.field("Série*").assertIsFocused()
        assertTrue(runBlocking { repository.loadWorkout(workout).value()!!.exercises.isEmpty() })
        captureUiEvidence("step5-exercise-validation")
        compose.field("Série*").performTextReplacement("999")
        compose.field("Opakovania*").performTextReplacement("1")
        listOf("-0,01", "999,999").forEach { bad ->
            compose.field("Hmotnosť (kg)").performTextReplacement(bad)
            save()
            compose.awaitText(
                if (bad.startsWith("-")) "Hmotnosť musí byť od 0 do 999,99 kg."
                else "Zadaj číslo s najviac dvoma desatinnými miestami.",
            )
            compose.field("Hmotnosť (kg)").assertIsFocused()
            assertTrue(runBlocking { repository.loadWorkout(workout).value()!!.exercises.isEmpty() })
        }
        compose.field("Hmotnosť (kg)").performTextReplacement("999.99")
        save()
        compose.awaitText("Drep")
        compose.awaitText("999 sérií × 1 opakovanie · 999,99 kg")
        val created = runBlocking { repository.loadWorkout(workout).value()!!.exercises.single() }
        assertEquals(99_999, created.weightHundredthsKg)
        assertEquals(999, created.sets)
        assertEquals(1, created.reps)

        editWeight("25,50")
        assertEquals(2_550, runBlocking { repository.loadExercise(created.id).value()!!.weightHundredthsKg })
        editWeight("0")
        compose.awaitText("999 sérií × 1 opakovanie · 0 kg")
        assertEquals(0, runBlocking { repository.loadExercise(created.id).value()!!.weightHundredthsKg })
        editWeight("")
        compose.awaitText("999 sérií × 1 opakovanie")
        val cleared = runBlocking { repository.loadWorkout(workout).value()!!.exercises.single() }
        assertEquals(created.id, cleared.id)
        assertNull(cleared.weightHundredthsKg)
    }

    private fun editWeight(value: String) {
        compose.onNodeWithText("Drep").revealAndClick()
        compose.awaitText("Upraviť cvik")
        compose.field("Názov*").assertTextContains("Drep")
        compose.field("Hmotnosť (kg)").performTextReplacement(value)
        save()
        compose.awaitText("Drep")
        compose.awaitNoText("Upraviť cvik")
    }

    private fun save() {
        closeSoftKeyboard()
        compose.onNodeWithText("Uložiť").revealAndClick()
    }
}
