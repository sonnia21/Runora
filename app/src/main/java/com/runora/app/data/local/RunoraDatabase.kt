package com.runora.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.runora.app.data.local.dao.ActivityDao
import com.runora.app.data.local.dao.ExerciseDao
import com.runora.app.data.local.dao.MealDao
import com.runora.app.data.local.dao.TaskDao
import com.runora.app.data.local.dao.WorkoutDao
import com.runora.app.data.local.entity.ActivityEntity
import com.runora.app.data.local.entity.ExerciseEntity
import com.runora.app.data.local.entity.MealEntity
import com.runora.app.data.local.entity.TaskEntity
import com.runora.app.data.local.entity.WorkoutEntity

@Database(
    entities = [
        ActivityEntity::class, TaskEntity::class, WorkoutEntity::class,
        ExerciseEntity::class, MealEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class RunoraDatabase : RoomDatabase() {
    internal abstract fun activities(): ActivityDao
    internal abstract fun tasks(): TaskDao
    internal abstract fun workouts(): WorkoutDao
    internal abstract fun exercises(): ExerciseDao
    internal abstract fun meals(): MealDao

    companion object {
        const val NAME = "runora.db"
    }
}
