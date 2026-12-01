package com.runora.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.runora.app.model.ActivityInput
import com.runora.app.model.ExerciseInput
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealType
import com.runora.app.model.RepoResult
import com.runora.app.model.TaskInput
import com.runora.app.model.WorkoutCreateInput
import java.time.LocalTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class DeleteUiTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val fixture = PlanUiFixture(compose)

    @After
    fun close() = fixture.close()

    @Test
    fun cancelAndConfirmEachEntity() {
        val day = TestFixtures.PLAN_DATE
        val activityId = runBlocking {
            (fixture.repository.createActivity(ActivityInput("Aktivita na zmazanie", day, LocalTime.NOON, null))
                as RepoResult.Success).value
        }
        val taskId = runBlocking {
            (fixture.repository.createTask(TaskInput("Úloha na zmazanie", day, null)) as RepoResult.Success).value
        }
        fixture.launch()
        compose.awaitText("Aktivita na zmazanie").revealAndClick()
        compose.awaitText("Upraviť aktivitu")
        cancelDelete("Vymazať túto aktivitu?")
        assertNotNull(runBlocking { (fixture.repository.loadActivity(activityId) as RepoResult.Success).value })
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitNoText("Aktivita na zmazanie")
        assertNull(runBlocking { (fixture.repository.loadActivity(activityId) as RepoResult.Success).value })

        compose.awaitText("Úloha na zmazanie").revealAndClick()
        compose.awaitText("Upraviť úlohu")
        cancelDelete("Vymazať túto úlohu?")
        assertNotNull(runBlocking { (fixture.repository.loadTask(taskId) as RepoResult.Success).value })
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        assertNull(runBlocking { (fixture.repository.loadTask(taskId) as RepoResult.Success).value })

        val repository = fixture.repository
        val (workout, exercise, meal) = runBlocking {
            val workout = repository.createWorkout(WorkoutCreateInput("Plán tréningu", day, null)).value()
            val exercise = repository.createExercise(workout, ExerciseInput("Cvik na zmazanie", 3, 10, null)).value()
            val meal = repository.createMeal(MealCreateInput("Jedlo na zmazanie", day, MealType.LUNCH, null, null)).value()
            Triple(workout, exercise, meal)
        }
        compose.awaitText("Plán tréningu").revealAndClick()
        compose.awaitText("Cvik na zmazanie").revealAndClick()
        compose.awaitText("Upraviť cvik")
        cancelDelete("Vymazať tento cvik?")
        assertNotNull(runBlocking { repository.loadExercise(exercise).value() })
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitText("Zatiaľ žiadne cviky.")
        assertNull(runBlocking { repository.loadExercise(exercise).value() })
        assertNotNull(runBlocking { repository.loadWorkout(workout).value() })

        cancelDelete("Vymazať tréning aj všetky jeho cviky?")
        assertNotNull(runBlocking { repository.loadWorkout(workout).value() })
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitText("Na tento deň nemáš tréning.")
        assertNull(runBlocking { repository.loadWorkout(workout).value() })

        compose.awaitText("Jedlo na zmazanie").revealAndClick()
        compose.awaitText("Upraviť jedlo")
        cancelDelete("Vymazať toto jedlo?")
        assertNotNull(runBlocking { repository.loadMeal(meal).value() })
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.confirmDelete().performClick()
        compose.awaitText("Tento deň ešte nemá plán.")
        assertNull(runBlocking { repository.loadMeal(meal).value() })
    }

    private fun cancelDelete(message: String) {
        compose.onNodeWithText("Vymazať").revealAndClick()
        compose.awaitText(message)
        compose.onNodeWithText("Zrušiť").performClick()
        compose.awaitNoText(message)
    }
}

internal fun PlanComposeRule.confirmDelete() =
    onNode(hasClickAction() and hasText("Vymazať") and hasAnyAncestor(isDialog()))
