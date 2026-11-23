package com.runora.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.data.repository.RoomPlannerRepository
import org.junit.After
import org.junit.Before

abstract class RepositoryTest {
    protected lateinit var database: RunoraDatabase
    protected lateinit var repository: PlannerRepository
    internal lateinit var clock: TestFixtures.TestClock

    @Before
    fun openDatabase() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            RunoraDatabase::class.java,
        ).build()
        clock = TestFixtures.TestClock()
        repository = RoomPlannerRepository(database, clock)
    }

    @After
    fun closeDatabase() {
        database.close()
    }
}
