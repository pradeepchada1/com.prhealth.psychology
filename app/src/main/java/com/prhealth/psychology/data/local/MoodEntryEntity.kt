package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_entries")
data class MoodEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mood: String,
    val intensity: Int,
    val emotions: String = "",
    val triggers: String = "",
    val note: String = "",
    val createdAtEpochMillis: Long
)
