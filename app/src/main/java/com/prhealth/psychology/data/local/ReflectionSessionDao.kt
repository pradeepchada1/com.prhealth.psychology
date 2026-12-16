package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionSessionDao {
    @Insert

    @Query("SELECT * FROM reflection_sessions ORDER BY completedAtEpochMillis ASC, id ASC")
    suspend fun getAll(): List<ReflectionSessionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<ReflectionSessionEntity>)
    suspend fun insert(session: ReflectionSessionEntity): Long

    @Query("SELECT * FROM reflection_sessions ORDER BY completedAtEpochMillis DESC")
    fun observeAll(): Flow<List<ReflectionSessionEntity>>

    @Query("DELETE FROM reflection_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)

    @Query("DELETE FROM reflection_sessions")
    suspend fun deleteAll()
}
