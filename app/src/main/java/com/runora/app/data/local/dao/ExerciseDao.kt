package com.runora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.runora.app.data.local.entity.ExerciseEntity

@Dao
internal interface ExerciseDao {
    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun find(id: String): ExerciseEntity?

    @Query("SELECT * FROM exercises WHERE workoutId = :workoutId ORDER BY position, id")
    suspend fun forWorkout(workoutId: String): List<ExerciseEntity>

    @Query("SELECT COUNT(*) FROM exercises WHERE workoutId = :workoutId")
    suspend fun countForWorkout(workoutId: String): Int

    @Insert
    suspend fun insert(exercise: ExerciseEntity)

    @Query("""
        UPDATE exercises SET title = :title, sets = :sets, reps = :reps,
        weightHundredthsKg = :weight WHERE id = :id
    """)
    suspend fun update(id: String, title: String, sets: Int, reps: Int, weight: Int?): Int

    @Query("UPDATE exercises SET position = :position WHERE id = :id")
    suspend fun updatePosition(id: String, position: Int): Int

    @Query("DELETE FROM exercises WHERE id = :id")
    suspend fun delete(id: String): Int
}
