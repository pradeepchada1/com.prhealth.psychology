package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sleep_logs")
data class SleepLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sleepDateEpochMillis: Long,
    val durationMinutes: Int,
    val quality: Int,
    val morningFeeling: String,
    val note: String = "",
    val createdAtEpochMillis: Long
)
