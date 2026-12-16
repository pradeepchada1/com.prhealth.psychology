package com.prhealth.psychology.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [MoodEntryEntity::class, JournalEntryEntity::class],
    version = 1,
    exportSchema = true
)
abstract class ManoviraDatabase : RoomDatabase() {
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun journalEntryDao(): JournalEntryDao

    companion object {
        @Volatile
        private var INSTANCE: ManoviraDatabase? = null

        fun getInstance(context: Context): ManoviraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ManoviraDatabase::class.java,
                    "manovira_private.db"
                ).build().also { INSTANCE = it }
            }
    }
}
