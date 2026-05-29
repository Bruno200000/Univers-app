package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY lastUpdated DESC")
    fun getAllGoals(): Flow<List<Goal>>

    @Query("SELECT * FROM goals WHERE id = :id LIMIT 1")
    suspend fun getGoalById(id: Int): Goal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGoal(goal: Goal): Long

    @Update
    suspend fun updateGoal(goal: Goal)

    @Delete
    suspend fun deleteGoal(goal: Goal)

    @Query("SELECT * FROM progress_logs WHERE goalId = :goalId ORDER BY timestamp DESC")
    fun getLogsForGoal(goalId: Int): Flow<List<ProgressLog>>

    @Query("SELECT * FROM progress_logs ORDER BY timestamp DESC")
    fun getAllLogs(): Flow<List<ProgressLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ProgressLog): Long

    @Delete
    suspend fun deleteLog(log: ProgressLog)
}
