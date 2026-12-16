package com.prhealth.psychology.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [MoodEntryEntity::class, JournalEntryEntity::class, ReflectionSessionEntity::class],
    version = 2,
    exportSchema = true
)
abstract class ManoviraDatabase : RoomDatabase() {
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun reflectionSessionDao(): ReflectionSessionDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reflection_sessions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        activityId TEXT NOT NULL,
                        responses TEXT NOT NULL,
                        reflectionSummary TEXT NOT NULL,
                        ageGroupAtCompletion TEXT NOT NULL,
                        completedAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: ManoviraDatabase? = null

        fun getInstance(context: Context): ManoviraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ManoviraDatabase::class.java,
                    "manovira_private.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
