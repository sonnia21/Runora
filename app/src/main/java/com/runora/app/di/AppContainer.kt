package com.runora.app.di

import android.content.Context
import androidx.room.Room
import com.runora.app.data.local.RunoraDatabase
import com.runora.app.data.repository.PlannerRepository
import com.runora.app.data.repository.RoomPlannerRepository
import com.runora.app.domain.AppClock
import com.runora.app.domain.SystemAppClock

class AppContainer(context: Context) {
    val applicationContext: Context = context.applicationContext
    val clock: AppClock = SystemAppClock()

    private val database by lazy {
        Room.databaseBuilder(applicationContext, RunoraDatabase::class.java, RunoraDatabase.NAME)
            .build()
    }
    val repository: PlannerRepository by lazy { RoomPlannerRepository(database, clock) }
}
