package com.prhealth.psychology.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val body: String,
    val entryType: String = "REFLECTION",
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long
)
