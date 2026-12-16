package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores responses to MANOVIRA-created reflection activities.
 * These are not clinical or psychometrically validated assessment scores.
 */
@Entity(tableName = "reflection_sessions")
data class ReflectionSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val activityId: String,
    val responses: String,
    val reflectionSummary: String,
    val ageGroupAtCompletion: String,
    val completedAtEpochMillis: Long
)
