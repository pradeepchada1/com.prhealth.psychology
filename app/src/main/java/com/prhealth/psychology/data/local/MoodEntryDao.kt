package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodEntryDao {
    @Insert

    @Query("SELECT * FROM mood_entries ORDER BY createdAtEpochMillis ASC, id ASC")
    suspend fun getAll(): List<MoodEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<MoodEntryEntity>)
    suspend fun insert(entry: MoodEntryEntity): Long

    @Query("SELECT * FROM mood_entries ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<MoodEntryEntity>>

    @Query("DELETE FROM mood_entries WHERE id = :entryId")
    suspend fun deleteById(entryId: Long)
    @Query("DELETE FROM mood_entries")
    suspend fun deleteAll()

}
