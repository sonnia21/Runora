package com.runora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.runora.app.data.local.entity.MealEntity

@Dao
internal interface MealDao {
    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun find(id: String): MealEntity?

    @Query("""
        SELECT * FROM meals WHERE dateEpochDay = :date
        ORDER BY CASE type
            WHEN 'BREAKFAST' THEN 0 WHEN 'LUNCH' THEN 1 WHEN 'DINNER' THEN 2 ELSE 3
        END, minute IS NULL, minute, createdAt, id
    """)
    suspend fun onDate(date: Long): List<MealEntity>

    @Query("""
        SELECT dateEpochDay, COUNT(*) AS count FROM meals
        WHERE dateEpochDay >= :start AND dateEpochDay < :endExclusive
        GROUP BY dateEpochDay
    """)
    suspend fun counts(start: Long, endExclusive: Long): List<DayCount>

    @Insert
    suspend fun insert(meal: MealEntity)

    @Query("UPDATE meals SET title = :title, type = :type, minute = :minute, note = :note WHERE id = :id")
    suspend fun updateDetails(id: String, title: String, type: String, minute: Int?, note: String?): Int

    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun delete(id: String): Int
}
