package com.prhealth.psychology.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface GrowthGoalDao {
    @Insert

    @Query("SELECT * FROM growth_goals ORDER BY updatedAtEpochMillis ASC, id ASC")
    suspend fun getAll(): List<GrowthGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<GrowthGoalEntity>)
    suspend fun insert(goal: GrowthGoalEntity): Long

    @Update
    suspend fun update(goal: GrowthGoalEntity)

    @Delete
    suspend fun delete(goal: GrowthGoalEntity)

    @Query("SELECT * FROM growth_goals ORDER BY updatedAtEpochMillis DESC, id DESC")
    fun observeAll(): Flow<List<GrowthGoalEntity>>
    @Query("DELETE FROM growth_goals")
    suspend fun deleteAll()

}
