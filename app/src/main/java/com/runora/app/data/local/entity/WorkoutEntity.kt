package com.runora.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "workouts", indices = [Index(value = ["dateEpochDay"], unique = true)])
internal data class WorkoutEntity(
    @PrimaryKey val id: String,
    val dateEpochDay: Long,
    val title: String,
    val note: String?,
    val isCompleted: Boolean,
    val createdAt: Long,
)
