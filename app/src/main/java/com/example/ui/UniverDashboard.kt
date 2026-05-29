package com.example.ui

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Goal
import com.example.data.LifeDomain
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun UniverDashboard(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val goals by viewModel.filteredGoals.collectAsState()
    val allGoalsList by viewModel.allGoals.collectAsState()
    val selectedDomain by viewModel.selectedDomain.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var activeGoalForLogging by remember { mutableStateOf<Goal?>(null) }
    var longClickedGoalForDeletion by remember { mutableStateOf<Goal?>(null) }

    // Calculate metrics for summary card
    val averageProgress = remember(allGoalsList) {
        if (allGoalsList.isEmpty()) 0f
        else {
            val totalRates = allGoalsList.map { goal ->
                val rate = if (goal.targetValue > 0f) goal.currentValue / goal.targetValue else 0f
                val safeRate = if (rate.isNaN() || rate.isInfinite()) 0f else rate
                min(1.0f, max(0.0f, safeRate))
            }
            val sum = totalRates.sum()
            if (sum.isNaN() || sum.isInfinite()) 0f else sum / allGoalsList.size
        }
    }

    val completedCount = remember(allGoalsList) {
        allGoalsList.count { it.isCompleted || it.currentValue >= it.targetValue }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Default.Add, "Ajouter un objectif") },
                text = { Text("Nouvel Objectif") },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.testTag("add_goal_fab")
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Search Bar & Greeting
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bonjour 👋",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.LightGray
                    )
                    Text(
                        text = "Votre Univers",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                
                // Focus Streak Badge
                Surface(
                    color = Color(0x33FFB300),
                    shape = RoundedCornerShape(16.dp),
                    border = CardDefaults.outlinedCardBorder()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("🔥", fontSize = 16.sp)
                        Text(
                            text = "Série: 5j",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFFFC107)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Expansion (Average Progress) Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("summary_progress_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1.2f)) {
                        Text(
                            text = "Expansion d'Univers",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Le taux de réussite combiné de toutes vos sphères de vie actives.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray.copy(alpha = 0.8f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column {
                                Text(
                                    text = "${allGoalsList.size}",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("Buts Actifs", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                            Column {
                                Text(
                                    text = "$completedCount",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                                Text("Atteints", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.weight(0.8f),
                        contentAlignment = Alignment.Center
                    ) {
                        CosmicProgressRing(
                            progress = averageProgress,
                            size = 110.dp,
                            strokeWidth = 10.dp,
                            glowingColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sponsored Advertisement Banner
            SponsoredAdBanner(
                viewModel = viewModel,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Search text field
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                placeholder = { Text("Rechercher un objectif...", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color(0xFF2E3856),
                    focusedContainerColor = Color(0xFF111827),
                    unfocusedContainerColor = Color(0xFF111827)
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Fermer")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("dashboard_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Domain Categories chips (Horizontal scrolling list)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    val isAllSelected = selectedDomain == null
                    FilterChip(
                        selected = isAllSelected,
                        onClick = { viewModel.selectDomain(null) },
                        label = { Text("Tous les buts") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.AllInclusive,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("domain_chip_all")
                    )
                }
                items(LifeDomain.values()) { domain ->
                    val isSelected = selectedDomain == domain
                    val color = Color.fromHex(domain.colorHex)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.selectDomain(domain) },
                        label = { Text(domain.title) },
                        leadingIcon = {
                            Icon(
                                imageVector = getDomainIcon(domain.iconName),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else color
                            )
                        },
                        colors = if (isSelected) FilterChipDefaults.filterChipColors() else FilterChipDefaults.filterChipColors(
                            labelColor = Color.LightGray
                        ),
                        modifier = Modifier.testTag("domain_chip_${domain.name.lowercase()}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main Active Goals list
            if (goals.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Stars,
                            contentDescription = "Aucun objectif",
                            tint = Color.Gray.copy(alpha = 0.5f),
                            modifier = Modifier.size(80.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (searchQuery.isEmpty()) "Aucun objectif trouvé" else "Aucun résultat pour cette recherche",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.LightGray
                        )
                        Text(
                            text = if (searchQuery.isEmpty()) "Lancez votre premier but avec le bouton + ci-dessous !" else "Essayez d'autres mots-clés.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.LightGray.copy(alpha = 0.6f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).testTag("goals_list"),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(goals, key = { it.id }) { goal ->
                        val domainColor = Color.fromHex(goal.domain.colorHex)
                        val progressRate = if (goal.targetValue > 0f) goal.currentValue / goal.targetValue else 0f
                        val progressPercent = min(100, (progressRate * 100).toInt())
                        
                        // Remaining days calculation
                        val remainingDays = remember(goal.targetDate) {
                            val diff = goal.targetDate - System.currentTimeMillis()
                            max(0L, diff / (24 * 60 * 60 * 1000L))
                        }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2937).copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { activeGoalForLogging = goal },
                                    onLongClick = { longClickedGoalForDeletion = goal }
                                )
                                .testTag("goal_card_${goal.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    // Left Domain Badge and Title
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            color = domainColor.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.padding(bottom = 6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = getDomainIcon(goal.domain.iconName),
                                                    contentDescription = null,
                                                    tint = domainColor,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = goal.domain.title,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = domainColor
                                                )
                                            }
                                        }

                                        Text(
                                            text = goal.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (goal.description.isNotEmpty()) {
                                            Text(
                                                text = goal.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.LightGray.copy(alpha = 0.8f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(top = 2.dp)
                                            )
                                        }
                                    }

                                    // Quick Log Action & Delete Action row
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { activeGoalForLogging = goal },
                                            modifier = Modifier.testTag("quick_log_btn_${goal.id}")
                                        ) {
                                            Surface(
                                                color = domainColor.copy(alpha = 0.2f),
                                                shape = CircleShape,
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.Add,
                                                        contentDescription = "Ajouter progression",
                                                        tint = domainColor,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        IconButton(
                                            onClick = { longClickedGoalForDeletion = goal },
                                            modifier = Modifier.testTag("delete_goal_btn_${goal.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Supprimer l'objectif",
                                                tint = Color.Gray.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Progress details row
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val displayUnit = if (goal.unit == "€") "FCFA" else goal.unit
                                    Text(
                                        text = "${goal.currentValue.toInt()} / ${goal.targetValue.toInt()} $displayUnit",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "$progressPercent%",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = domainColor
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                // Linear glowing progress bar
                                LinearProgressIndicator(
                                    progress = { min(1.0f, progressRate) },
                                    color = domainColor,
                                    trackColor = Color(0xFF374151),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // Bottom metadata: period end
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarToday,
                                            contentDescription = null,
                                            tint = Color.Gray,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Reste: $remainingDays jours",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.Gray
                                        )
                                    }

                                    if (goal.isCompleted || progressPercent >= 100) {
                                        Surface(
                                            color = Color(0x2210B981),
                                            shape = RoundedCornerShape(4.dp)
                                        ) {
                                            Text(
                                                text = "COMPLÉTÉ 🌟",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF10B981),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Modal forms displaying when active
    if (showAddDialog) {
        AddGoalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, desc, domain, target, unit, days ->
                viewModel.addGoal(title, desc, domain, target, unit, days)
                showAddDialog = false
            }
        )
    }

    if (activeGoalForLogging != null) {
        LogProgressDialog(
            goal = activeGoalForLogging!!,
            onDismiss = { activeGoalForLogging = null },
            onConfirm = { value, note ->
                viewModel.addProgressLog(activeGoalForLogging!!.id, value, note)
                activeGoalForLogging = null
            }
        )
    }

    if (longClickedGoalForDeletion != null) {
        AlertDialog(
            onDismissRequest = { longClickedGoalForDeletion = null },
            title = { Text("Supprimer l'Objectif ?") },
            text = { Text("Cette action retirera définitivement l'objectif '${longClickedGoalForDeletion!!.title}' de votre univers ainsi que tout son historique.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteGoal(longClickedGoalForDeletion!!)
                        longClickedGoalForDeletion = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("confirm_delete_btn")
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { longClickedGoalForDeletion = null }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}
