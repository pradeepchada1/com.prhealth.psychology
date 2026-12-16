package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepLogDao {
    @Insert

    @Query("SELECT * FROM sleep_logs ORDER BY sleepDateEpochMillis ASC, id ASC")
    suspend fun getAll(): List<SleepLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<SleepLogEntity>)
    suspend fun insert(log: SleepLogEntity): Long

    @Query("SELECT * FROM sleep_logs ORDER BY sleepDateEpochMillis DESC, id DESC")
    fun observeAll(): Flow<List<SleepLogEntity>>

    @Query("DELETE FROM sleep_logs WHERE id = :logId")
    suspend fun deleteById(logId: Long)
    @Query("DELETE FROM sleep_logs")
    suspend fun deleteAll()

}
