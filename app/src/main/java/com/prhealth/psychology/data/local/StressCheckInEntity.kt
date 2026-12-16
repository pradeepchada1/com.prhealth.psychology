package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stress_checkins")
data class StressCheckInEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val level: Int,
    val feeling: String,
    val note: String = "",
    val createdAtEpochMillis: Long
)
