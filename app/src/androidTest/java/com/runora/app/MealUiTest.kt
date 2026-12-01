package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import com.runora.app.model.MealType
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class MealUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)
    private val date = TestFixtures.PLAN_DATE

    @After
    fun close() = fixture.close()

    @Test
    fun requiresExplicitTypeAndSupportsDuplicatesAndClearing() {
        fixture.launch()
        compose.awaitText("Zatiaľ žiadne jedlá.")
        openNewMeal("Jablko")
        compose.onNodeWithText("Dátum*").assertDoesNotExist()
        save()
        compose.awaitText("Vyber typ jedla.")
        compose.onNodeWithText("Typ jedla*").assertIsFocused()
        assertEquals(0, loadMeals().size)
        pickType("Vybrať typ jedla", "Snack")
        compose.onNodeWithText("Vybrať čas").revealAndClick()
        compose.awaitText("Vybrať čas (24 hodín)")
        compose.field("Hodina (0–23)").performTextReplacement("15")
        compose.field("Minúta (0–59)").performTextReplacement("10")
        closeSoftKeyboard()
        compose.onNodeWithText("Potvrdiť").performClick()
        compose.field("Poznámka").performTextReplacement("Nakrájať")
        save()
        compose.awaitText("Jablko")
        compose.awaitText("Snack · 15:10")
        val first = loadMeals().single()
        assertEquals(LocalTime.of(15, 10), first.time)
        assertEquals("Nakrájať", first.note)

        openNewMeal("Oriešky")
        pickType("Vybrať typ jedla", "Snack")
        save()
        compose.awaitText("Oriešky")
        val duplicates = loadMeals()
        assertEquals(listOf(MealType.SNACK, MealType.SNACK), duplicates.map { it.type })
        assertEquals(listOf("Jablko", "Oriešky"), duplicates.map { it.title })

        compose.onNodeWithText("Jablko").revealAndClick()
        compose.awaitText("Upraviť jedlo")
        compose.field("Názov*").performTextReplacement("Jablko a jogurt")
        pickType("Snack", "Raňajky")
        compose.onNodeWithText("Odstrániť čas").revealAndClick()
        compose.field("Poznámka").performTextReplacement("")
        save()
        compose.awaitText("Jablko a jogurt")
        assertEquals(
            listOf(first.copy(title = "Jablko a jogurt", type = MealType.BREAKFAST, time = null, note = null), duplicates[1]),
            loadMeals(),
        )
        assertNull(loadMeals()[1].time)
    }

    private fun openNewMeal(title: String) {
        compose.onNodeWithContentDescription("Pridať jedlo").revealAndClick()
        compose.awaitText("Nové jedlo")
        compose.field("Názov*").performTextReplacement(title)
        closeSoftKeyboard()
    }

    private fun pickType(from: String, to: String) {
        compose.onNodeWithText(from).revealAndClick()
        compose.awaitText(to).performClick()
    }

    private fun loadMeals() = runBlocking { fixture.repository.observeDay(date).first().value().meals }

    private fun save() {
        closeSoftKeyboard()
        compose.onNodeWithText("Uložiť").revealAndClick()
    }
}
