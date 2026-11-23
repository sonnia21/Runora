package com.runora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.runora.app.data.local.entity.TaskEntity

@Dao
internal interface TaskDao {
    @Query("SELECT * FROM tasks WHERE id = :id")
    suspend fun find(id: String): TaskEntity?

    @Query("""
        SELECT * FROM tasks WHERE dateEpochDay = :date
        ORDER BY isCompleted, createdAt, id
    """)
    suspend fun onDate(date: Long): List<TaskEntity>

    @Query("""
        SELECT dateEpochDay, COUNT(*) AS count, SUM(isCompleted) AS completedCount FROM tasks
        WHERE dateEpochDay >= :start AND dateEpochDay < :endExclusive
        GROUP BY dateEpochDay
    """)
    suspend fun counts(start: Long, endExclusive: Long): List<TaskCounts>

    @Insert
    suspend fun insert(task: TaskEntity)

    @Query("UPDATE tasks SET dateEpochDay = :date, title = :title, note = :note WHERE id = :id")
    suspend fun updateDetails(id: String, date: Long, title: String, note: String?): Int

    @Query("UPDATE tasks SET isCompleted = :completed WHERE id = :id")
    suspend fun setCompleted(id: String, completed: Boolean): Int

    @Query("UPDATE tasks SET isCompleted = 1 WHERE id = :id AND dateEpochDay = :expectedDate")
    suspend fun completeOnDate(id: String, expectedDate: Long): Int

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: String): Int
}
