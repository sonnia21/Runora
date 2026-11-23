package com.runora.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workoutId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workoutId")],
)
internal data class ExerciseEntity(
    @PrimaryKey val id: String,
    val workoutId: String,
    val title: String,
    val sets: Int,
    val reps: Int,
    val weightHundredthsKg: Int?,
    val position: Int,
    val createdAt: Long,
)
