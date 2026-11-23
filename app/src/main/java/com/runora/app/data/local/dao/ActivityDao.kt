package com.runora.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.runora.app.data.local.entity.ActivityEntity

@Dao
internal interface ActivityDao {
    @Query("SELECT * FROM activities WHERE id = :id")
    suspend fun find(id: String): ActivityEntity?

    @Query("""
        SELECT * FROM activities WHERE dateEpochDay = :date
        ORDER BY startMinute, createdAt, id
    """)
    suspend fun onDate(date: Long): List<ActivityEntity>

    @Query("""
        SELECT dateEpochDay, COUNT(*) AS count FROM activities
        WHERE dateEpochDay >= :start AND dateEpochDay < :endExclusive
        GROUP BY dateEpochDay
    """)
    suspend fun counts(start: Long, endExclusive: Long): List<DayCount>

    @Insert
    suspend fun insert(activity: ActivityEntity)

    @Query("""
        UPDATE activities SET dateEpochDay = :date, startMinute = :minute,
        title = :title, note = :note WHERE id = :id
    """)
    suspend fun update(id: String, date: Long, minute: Int, title: String, note: String?): Int

    @Query("DELETE FROM activities WHERE id = :id")
    suspend fun delete(id: String): Int
}
