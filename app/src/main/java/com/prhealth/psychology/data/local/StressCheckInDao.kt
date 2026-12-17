package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StressCheckInDao {
    @Query("SELECT * FROM stress_checkins ORDER BY createdAtEpochMillis ASC, id ASC")
    suspend fun getAll(): List<StressCheckInEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<StressCheckInEntity>)
    @Insert
    suspend fun insert(entry: StressCheckInEntity): Long

    @Query("SELECT * FROM stress_checkins ORDER BY createdAtEpochMillis DESC")
    fun observeAll(): Flow<List<StressCheckInEntity>>

    @Query("DELETE FROM stress_checkins WHERE id = :entryId")
    suspend fun deleteById(entryId: Long)
    @Query("DELETE FROM stress_checkins")
    suspend fun deleteAll()

}
