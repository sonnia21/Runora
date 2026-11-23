package com.runora.app

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.runora.app.TestFixtures.PLAN_DATE
import com.runora.app.TestFixtures.seedPlannedDay
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.RoomPlannerRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val schema = MigrationTestHelper(instrumentation, RunoraDatabase::class.java)

    @Test
    fun fileDatabaseSurvivesReopen() = runBlocking {
        val context = instrumentation.targetContext
        val name = "step2-persistence-test.db"
        val clock = TestFixtures.TestClock()
        context.deleteDatabase(name)

        fun open() = Room.databaseBuilder(context, RunoraDatabase::class.java, name).build()

        try {
            schema.createDatabase(name, 1).use { assertEquals(1, it.version) }

            val before = open().useDatabase { database ->
                val repository = RoomPlannerRepository(database, clock)
                val empty = repository.observeDay(PLAN_DATE).first().value()
                assertTrue(empty.activities.isEmpty() && empty.tasks.isEmpty() && empty.meals.isEmpty())
                assertEquals(null, empty.workout)

                val fixture = seedPlannedDay(database, clock)
                repository.setWorkoutCompleted(fixture.workout, true).value()
                repository.observeDay(PLAN_DATE).first().value()
            }

            open().useDatabase { database ->
                val repository = RoomPlannerRepository(database, clock)
                val reopened = repository.observeDay(PLAN_DATE).first().value()
                assertEquals(before, reopened)
                assertEquals(2, reopened.activities.size)
                assertEquals(3, reopened.tasks.size)
                assertEquals(1, reopened.tasks.count { it.isCompleted })
                assertEquals(3, reopened.workout?.exercises?.size)
                assertEquals(true, reopened.workout?.workout?.isCompleted)
                assertEquals(4, reopened.meals.size)
            }
        } finally {
            context.deleteDatabase(name)
        }
        Unit
    }
}
