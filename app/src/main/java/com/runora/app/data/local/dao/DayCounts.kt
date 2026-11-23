package com.runora.app.data.local.dao

internal data class DayCount(val dateEpochDay: Long, val count: Int)

internal data class TaskCounts(
    val dateEpochDay: Long,
    val count: Int,
    val completedCount: Int,
)
