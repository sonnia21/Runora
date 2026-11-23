package com.runora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.runora.app.data.local.entity.WorkoutEntity

@Dao
internal interface WorkoutDao {
    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun find(id: String): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE dateEpochDay = :date")
    suspend fun onDate(date: Long): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE dateEpochDay >= :start AND dateEpochDay < :endExclusive")
    suspend fun inRange(start: Long, endExclusive: Long): List<WorkoutEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfUnique(workout: WorkoutEntity): Long

    @Query("UPDATE workouts SET title = :title, note = :note WHERE id = :id")
    suspend fun updateDetails(id: String, title: String, note: String?): Int

    @Query("UPDATE workouts SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean): Int

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun delete(id: String): Int
}
