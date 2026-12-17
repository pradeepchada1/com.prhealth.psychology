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
    val completedAtEpochMillis: Long,
    /** Content revision; legacy records are deliberately not assigned a fabricated version. */
    val contentVersion: String = "legacy",
    /** Epoch time when the user acknowledged the activity notice; 0 means not recorded. */
    val acknowledgementAtEpochMillis: Long = 0
)
