package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReflectionSessionDao {
    @Insert
    suspend fun insert(session: ReflectionSessionEntity): Long

    @Query("SELECT * FROM reflection_sessions ORDER BY completedAtEpochMillis DESC")
    fun observeAll(): Flow<List<ReflectionSessionEntity>>

    @Query("DELETE FROM reflection_sessions WHERE id = :sessionId")
    suspend fun deleteById(sessionId: Long)

    @Query("DELETE FROM reflection_sessions")
    suspend fun deleteAll()
}
