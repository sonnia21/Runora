package com.runora.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "meals", indices = [Index("dateEpochDay")])
internal data class MealEntity(
    @PrimaryKey val id: String,
    val dateEpochDay: Long,
    val title: String,
    val type: String,
    val minute: Int?,
    val note: String?,
    val createdAt: Long,
)
