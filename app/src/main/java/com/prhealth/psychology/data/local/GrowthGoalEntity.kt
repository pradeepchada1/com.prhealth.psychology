package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "growth_goals")
data class GrowthGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val description: String,
    val targetDate: String,
    val progressPercent: Int = 0,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
