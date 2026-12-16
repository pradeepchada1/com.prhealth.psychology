package com.prhealth.psychology.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [MoodEntryEntity::class, JournalEntryEntity::class, ReflectionSessionEntity::class, SleepLogEntity::class, GrowthGoalEntity::class, StressCheckInEntity::class],
    version = 6,
    exportSchema = true
)
abstract class ManoviraDatabase : RoomDatabase() {
    abstract fun moodEntryDao(): MoodEntryDao
    abstract fun journalEntryDao(): JournalEntryDao
    abstract fun reflectionSessionDao(): ReflectionSessionDao
    abstract fun sleepLogDao(): SleepLogDao
    abstract fun growthGoalDao(): GrowthGoalDao
    abstract fun stressCheckInDao(): StressCheckInDao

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

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS sleep_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sleepDateEpochMillis INTEGER NOT NULL,
                        durationMinutes INTEGER NOT NULL,
                        quality INTEGER NOT NULL,
                        morningFeeling TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS growth_goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        description TEXT NOT NULL,
                        targetDate TEXT NOT NULL,
                        progressPercent INTEGER NOT NULL,
                        createdAtEpochMillis INTEGER NOT NULL,
                        updatedAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS stress_checkins (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        level INTEGER NOT NULL,
                        feeling TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAtEpochMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE reflection_sessions ADD COLUMN contentVersion TEXT NOT NULL DEFAULT 'legacy'")
                database.execSQL("ALTER TABLE reflection_sessions ADD COLUMN acknowledgementAtEpochMillis INTEGER NOT NULL DEFAULT 0")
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
