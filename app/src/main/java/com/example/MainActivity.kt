package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppDatabase
import com.example.data.GoalRepository
import com.example.notification.ReminderManager
import com.example.ui.GoalViewModel
import com.example.ui.UniverDashboard
import com.example.ui.UniverStats
import com.example.ui.UniverSettings
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Ensure edge-to-edge full bleed drawing
        enableEdgeToEdge()

        // Sync and guarantee notification alarm scheduling is active
        try {
            ReminderManager.scheduleDailyReminder(this)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to schedule daily reminder: ${e.message}")
        }

        // Initialize local database & Repository using room guidelines securely
        val database = try {
            AppDatabase.getDatabase(this)
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "Failed to initialize AppDatabase: ${e.message}")
            null
        }
        
        val repository = try {
            database?.let { GoalRepository(it.goalDao()) } ?: GoalRepository(
                try {
                    com.example.data.JsonFallbackGoalDao(this)
                } catch (t: Throwable) {
                    android.util.Log.e("MainActivity", "JSON Fallback Dao failed: ${t.message}", t)
                    createInMemoryMockDao()
                }
            )
        } catch (t: Throwable) {
            android.util.Log.e("MainActivity", "Failed to initialize repository: ${t.message}", t)
            GoalRepository(createInMemoryMockDao())
        }

        setContent {
            // Instantiate ViewModel with Simple Factory Constructor Injection
            val viewModel: GoalViewModel by viewModels {
                GoalViewModel.Factory(application, repository)
            }

            MyApplicationTheme {
                val currentTab by viewModel.selectedTab.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    bottomBar = {
                        NavigationBar(
                            containerColor = Color(0xFF0F172A),
                            contentColor = Color.White,
                            modifier = Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .testTag("bottom_nav_bar")
                        ) {
                            NavigationBarItem(
                                selected = currentTab == 0,
                                onClick = { viewModel.selectTab(0) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 0) Icons.Default.Dashboard else Icons.Default.Dashboard,
                                        contentDescription = "Mon Univers"
                                    )
                                },
                                label = { Text("Univers", fontWeight = if (currentTab == 0) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Gray
                                ),
                                modifier = Modifier.testTag("nav_tab_dashboard")
                            )

                            NavigationBarItem(
                                selected = currentTab == 1,
                                onClick = { viewModel.selectTab(1) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 1) Icons.Default.BarChart else Icons.Default.BarChart,
                                        contentDescription = "Statistiques"
                                    )
                                },
                                label = { Text("Statistiques", fontWeight = if (currentTab == 1) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Gray
                                ),
                                modifier = Modifier.testTag("nav_tab_stats")
                            )

                            NavigationBarItem(
                                selected = currentTab == 2,
                                onClick = { viewModel.selectTab(2) },
                                icon = {
                                    Icon(
                                        imageVector = if (currentTab == 2) Icons.Default.NotificationsActive else Icons.Default.NotificationsActive,
                                        contentDescription = "Focus Rappels"
                                    )
                                },
                                label = { Text("Rappels", fontWeight = if (currentTab == 2) FontWeight.Bold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    unselectedIconColor = Color.Gray,
                                    unselectedTextColor = Color.Gray
                                ),
                                modifier = Modifier.testTag("nav_tab_settings")
                            )
                        }
                    }
                ) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = paddingValues.calculateBottomPadding())
                    ) {
                        when (currentTab) {
                            0 -> UniverDashboard(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            1 -> UniverStats(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            2 -> UniverSettings(
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }

    private fun createInMemoryMockDao(): com.example.data.GoalDao {
        return object : com.example.data.GoalDao {
            private val goalsFlow = kotlinx.coroutines.flow.MutableStateFlow<List<com.example.data.Goal>>(emptyList())
            private val logsFlow = kotlinx.coroutines.flow.MutableStateFlow<List<com.example.data.ProgressLog>>(emptyList())

            override fun getAllGoals(): kotlinx.coroutines.flow.Flow<List<com.example.data.Goal>> = goalsFlow
            override suspend fun getGoalById(id: Int): com.example.data.Goal? = goalsFlow.value.find { it.id == id }
            override suspend fun insertGoal(goal: com.example.data.Goal): Long {
                val list = goalsFlow.value.toMutableList()
                val newId = if (goal.id == 0) (list.map { it.id }.maxOrNull() ?: 0) + 1 else goal.id
                val inserted = goal.copy(id = newId)
                list.removeIf { it.id == newId }
                list.add(inserted)
                goalsFlow.value = list
                return newId.toLong()
            }
            override suspend fun updateGoal(goal: com.example.data.Goal) {
                val list = goalsFlow.value.toMutableList()
                val idx = list.indexOfFirst { it.id == goal.id }
                if (idx != -1) {
                    list[idx] = goal
                    goalsFlow.value = list
                }
            }
            override suspend fun deleteGoal(goal: com.example.data.Goal) {
                val list = goalsFlow.value.toMutableList()
                list.removeIf { it.id == goal.id }
                goalsFlow.value = list
            }
            override fun getLogsForGoal(goalId: Int): kotlinx.coroutines.flow.Flow<List<com.example.data.ProgressLog>> {
                return kotlinx.coroutines.flow.flow {
                    logsFlow.collect { emit(it.filter { log -> log.goalId == goalId }) }
                }
            }
            override fun getAllLogs(): kotlinx.coroutines.flow.Flow<List<com.example.data.ProgressLog>> = logsFlow
            override suspend fun insertLog(log: com.example.data.ProgressLog): Long {
                val list = logsFlow.value.toMutableList()
                val newId = if (log.id == 0) (list.map { it.id }.maxOrNull() ?: 0) + 1 else log.id
                val inserted = log.copy(id = newId)
                list.removeIf { it.id == newId }
                list.add(inserted)
                logsFlow.value = list
                return newId.toLong()
            }
            override suspend fun deleteLog(log: com.example.data.ProgressLog) {
                val list = logsFlow.value.toMutableList()
                list.removeIf { it.id == log.id }
                logsFlow.value = list
            }
        }
    }
}
