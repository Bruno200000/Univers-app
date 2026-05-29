package com.example.data

import android.content.Context
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class JsonFallbackGoalDao(private val context: Context) : GoalDao {

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val goalsFile = File(context.filesDir, "fallback_goals.json")
    private val logsFile = File(context.filesDir, "fallback_logs.json")

    private val _goalsFlow = MutableStateFlow<List<Goal>>(emptyList())
    private val _logsFlow = MutableStateFlow<List<ProgressLog>>(emptyList())

    init {
        loadData()
    }

    private fun loadData() {
        try {
            if (goalsFile.exists()) {
                val goalsJson = goalsFile.readText()
                val listType = Types.newParameterizedType(List::class.java, Goal::class.java)
                val adapter = moshi.adapter<List<Goal>>(listType)
                _goalsFlow.value = adapter.fromJson(goalsJson) ?: emptyList()
            } else {
                _goalsFlow.value = emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("JsonFallbackGoalDao", "Error loading goals, resetting", e)
            _goalsFlow.value = emptyList()
        }

        try {
            if (logsFile.exists()) {
                val logsJson = logsFile.readText()
                val listType = Types.newParameterizedType(List::class.java, ProgressLog::class.java)
                val adapter = moshi.adapter<List<ProgressLog>>(listType)
                _logsFlow.value = adapter.fromJson(logsJson) ?: emptyList()
            } else {
                _logsFlow.value = emptyList()
            }
        } catch (e: Exception) {
            android.util.Log.e("JsonFallbackGoalDao", "Error loading logs, resetting", e)
            _logsFlow.value = emptyList()
        }
    }

    private fun saveGoals(goals: List<Goal>) {
        synchronized(this) {
            try {
                val listType = Types.newParameterizedType(List::class.java, Goal::class.java)
                val adapter = moshi.adapter<List<Goal>>(listType)
                val json = adapter.toJson(goals)
                goalsFile.writeText(json)
                _goalsFlow.value = goals
            } catch (e: Exception) {
                android.util.Log.e("JsonFallbackGoalDao", "Error saving goals", e)
            }
        }
    }

    private fun saveLogs(logs: List<ProgressLog>) {
        synchronized(this) {
            try {
                val listType = Types.newParameterizedType(List::class.java, ProgressLog::class.java)
                val adapter = moshi.adapter<List<ProgressLog>>(listType)
                val json = adapter.toJson(logs)
                logsFile.writeText(json)
                _logsFlow.value = logs
            } catch (e: Exception) {
                android.util.Log.e("JsonFallbackGoalDao", "Error saving logs", e)
            }
        }
    }

    override fun getAllGoals(): Flow<List<Goal>> {
        return _goalsFlow.asStateFlow()
    }

    override suspend fun getGoalById(id: Int): Goal? {
        return _goalsFlow.value.find { it.id == id }
    }

    override suspend fun insertGoal(goal: Goal): Long {
        val currentList = _goalsFlow.value.toMutableList()
        val newId = if (goal.id == 0) {
            val maxId = currentList.map { it.id }.maxOrNull() ?: 0
            maxId + 1
        } else {
            goal.id
        }
        val inserted = goal.copy(id = newId)
        currentList.removeIf { it.id == newId }
        currentList.add(inserted)
        currentList.sortByDescending { it.lastUpdated }
        saveGoals(currentList)
        return newId.toLong()
    }

    override suspend fun updateGoal(goal: Goal) {
        val currentList = _goalsFlow.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == goal.id }
        if (index != -1) {
            currentList[index] = goal
            currentList.sortByDescending { it.lastUpdated }
            saveGoals(currentList)
        }
    }

    override suspend fun deleteGoal(goal: Goal) {
        val currentList = _goalsFlow.value.toMutableList()
        currentList.removeIf { it.id == goal.id }
        saveGoals(currentList)

        // Cascade delete progress logs
        val logsList = _logsFlow.value.toMutableList()
        logsList.removeIf { it.goalId == goal.id }
        saveLogs(logsList)
    }

    override fun getLogsForGoal(goalId: Int): Flow<List<ProgressLog>> {
        return kotlinx.coroutines.flow.flow {
            _logsFlow.collect { list ->
                emit(list.filter { it.goalId == goalId })
            }
        }
    }

    override fun getAllLogs(): Flow<List<ProgressLog>> {
        return _logsFlow.asStateFlow()
    }

    override suspend fun insertLog(log: ProgressLog): Long {
        val currentList = _logsFlow.value.toMutableList()
        val newId = if (log.id == 0) {
            val maxId = currentList.map { it.id }.maxOrNull() ?: 0
            maxId + 1
        } else {
            log.id
        }
        val inserted = log.copy(id = newId)
        currentList.removeIf { it.id == newId }
        currentList.add(inserted)
        currentList.sortByDescending { it.timestamp }
        saveLogs(currentList)
        return newId.toLong()
    }

    override suspend fun deleteLog(log: ProgressLog) {
        val currentList = _logsFlow.value.toMutableList()
        currentList.removeIf { it.id == log.id }
        saveLogs(currentList)
    }
}
