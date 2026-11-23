package com.runora.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.model.MealCreateInput
import com.runora.app.model.MealDetailsInput
import com.runora.app.model.MealType
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealRepositoryTest : RepositoryTest() {
    @Test
    fun duplicateTypesAndNullableUpdate() = runBlocking {
        val snack = MealCreateInput("Olovrant", PLAN_DATE, MealType.SNACK, LocalTime.of(10, 0), "Jogurt")
        val untimed = repository.createMeal(snack.copy(title = "Desiata", time = null)).value()
        val timed = repository.createMeal(snack).value()
        val breakfast = repository.createMeal(snack.copy(type = MealType.BREAKFAST, time = LocalTime.of(12, 0))).value()
        val dinner = repository.createMeal(snack.copy(type = MealType.DINNER, time = LocalTime.of(18, 0))).value()
        val lunch = repository.createMeal(snack.copy(type = MealType.LUNCH)).value()
        val original = requireNotNull(repository.loadMeal(timed).value())
        assertEquals(
            listOf(breakfast, lunch, dinner, timed, untimed),
            repository.observeDay(PLAN_DATE).first().value().meals.map { it.id },
        )
        repository.updateMealDetails(timed, MealDetailsInput("  Nové jedlo  ", MealType.SNACK, null, null)).value()
        assertEquals(original.copy(title = "Nové jedlo", time = null, note = null), repository.loadMeal(timed).value())
        assertEquals(
            listOf(breakfast, lunch, dinner, untimed, timed),
            repository.observeDay(PLAN_DATE).first().value().meals.map { it.id },
        )

        repository.deleteMeal(timed).value()
        assertNull(repository.loadMeal(timed).value())
        assertEquals(untimed, repository.loadMeal(untimed).value()?.id)
    }
}
