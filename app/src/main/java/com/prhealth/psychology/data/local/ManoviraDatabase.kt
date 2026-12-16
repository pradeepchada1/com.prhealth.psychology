package com.prhealth.psychology.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [MoodEntryEntity::class, JournalEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ManoviraDatabase : RoomDatabase() {
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun journalEntryDao(): JournalEntryDao
}
