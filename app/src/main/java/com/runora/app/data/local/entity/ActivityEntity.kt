package com.runora.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "activities", indices = [Index("dateEpochDay")])
internal data class ActivityEntity(
    @PrimaryKey val id: String,
    val dateEpochDay: Long,
    val startMinute: Int,
    val title: String,
    val note: String?,
    val createdAt: Long,
)
