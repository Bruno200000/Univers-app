package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlin.math.max

class GoalRepository(private val goalDao: GoalDao) {
    val allGoals: Flow<List<Goal>> = goalDao.getAllGoals()
    val allLogs: Flow<List<ProgressLog>> = goalDao.getAllLogs()

    suspend fun insertGoal(goal: Goal): Long {
        return goalDao.insertGoal(goal)
    }

    suspend fun updateGoal(goal: Goal) {
        goalDao.updateGoal(goal)
    }

    suspend fun deleteGoal(goal: Goal) {
        goalDao.deleteGoal(goal)
    }

    fun getLogsForGoal(goalId: Int): Flow<List<ProgressLog>> {
        return goalDao.getLogsForGoal(goalId)
    }

    suspend fun addProgressLog(goalId: Int, value: Float, note: String): Boolean {
        val goal = goalDao.getGoalById(goalId) ?: return false
        
        // Insert the check-in log
        val log = ProgressLog(goalId = goalId, valueAdded = value, note = note)
        goalDao.insertLog(log)
        
        // Update the goal state
        val updatedCurrentValue = goal.currentValue + value
        val completed = updatedCurrentValue >= goal.targetValue
        
        val updatedGoal = goal.copy(
            currentValue = updatedCurrentValue,
            isCompleted = completed,
            lastUpdated = System.currentTimeMillis()
        )
        goalDao.updateGoal(updatedGoal)
        return true
    }

    suspend fun deleteProgressLog(log: ProgressLog): Boolean {
        val goal = goalDao.getGoalById(log.goalId) ?: return false
        
        // Delete the log entry
        goalDao.deleteLog(log)
        
        // Adjust the goal value downwards
        val updatedCurrentValue = max(0f, goal.currentValue - log.valueAdded)
        val completed = updatedCurrentValue >= goal.targetValue
        
        val updatedGoal = goal.copy(
            currentValue = updatedCurrentValue,
            isCompleted = completed,
            lastUpdated = System.currentTimeMillis()
        )
        goalDao.updateGoal(updatedGoal)
        return true
    }
}
