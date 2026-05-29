package com.example.ui

import android.text.format.DateUtils
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Goal
import com.example.data.LifeDomain
import com.example.data.ProgressLog
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

@Composable
fun UniverStats(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val allGoals by viewModel.allGoals.collectAsState()
    val allLogs by viewModel.allLogs.collectAsState()

    // Group logs by Goal Name
    val goalMap = remember(allGoals) {
        allGoals.associateBy { it.id }
    }

    // Group goals by life domain to compute detailed stats
    val domainStatsList = remember(allGoals) {
        LifeDomain.values().map { domain ->
            val domainGoals = allGoals.filter { it.domain == domain }
            val count = domainGoals.size
            val completed = domainGoals.count { it.isCompleted || it.currentValue >= it.targetValue }
            
            val totalProgress = if (domainGoals.isEmpty()) 0f
            else {
                val totalRates = domainGoals.map {
                    val rate = if (it.targetValue > 0f) it.currentValue / it.targetValue else 0f
                    val safeRate = if (rate.isNaN() || rate.isInfinite()) 0f else rate
                    min(1f, max(0f, safeRate))
                }
                val sum = totalRates.sum()
                if (sum.isNaN() || sum.isInfinite()) 0f else sum / domainGoals.size
            }

            DomainStats(
                domain = domain,
                totalGoalsCount = count,
                completedGoalsCount = completed,
                averageProgression = totalProgress
            )
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("stats_tab_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 80.dp)
    ) {
        // Section header
        item {
            Text(
                text = "Statistiques Détaillées",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Suivi complet de vos réalisations par domaine de vie.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray.copy(alpha = 0.8f)
            )
        }

        // Section: Lifedome performance metrics
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth().testTag("domains_performance_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Équilibre Musical de Vie",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    domainStatsList.forEach { stat ->
                        val color = Color.fromHex(stat.domain.colorHex)
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = getDomainIcon(stat.domain.iconName),
                                        contentDescription = null,
                                        tint = color,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stat.domain.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White
                                    )
                                }

                                Text(
                                    text = "${(stat.averageProgression * 100).toInt()}% (${stat.completedGoalsCount}/${stat.totalGoalsCount})",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (stat.averageProgression > 0f) color else Color.Gray
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(6.dp))
                            
                            // Visual linear bar chart
                            LinearProgressIndicator(
                                progress = { stat.averageProgression },
                                color = color,
                                trackColor = Color(0xFF26334D),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                        }
                    }
                }
            }
        }

        // Sponsored Ad Banner
        item {
            SponsoredAdBanner(
                viewModel = viewModel,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Timeline check-ins feed header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Journal d'Activité Récent",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        // Timeline logs list
        if (allLogs.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2937).copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Aucune action récente. Vos progrès s'afficheront ici au fur et à mesure !",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(allLogs, key = { it.id }) { log ->
                val goal = goalMap[log.goalId]
                val domainColor = goal?.let { Color.fromHex(it.domain.colorHex) } ?: MaterialTheme.colorScheme.primary
                val icon = goal?.let { getDomainIcon(it.domain.iconName) } ?: Icons.Default.Stars
                val formattedTime = remember(log.timestamp) {
                    val date = Date(log.timestamp)
                    val format = SimpleDateFormat("dd MMMM, HH:mm", Locale.FRENCH)
                    format.format(date)
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2937).copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("log_card_${log.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            // Circular icon badge
                            Surface(
                                color = domainColor.copy(alpha = 0.15f),
                                shape = CircleShape,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = domainColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Log updates body
                            Column {
                                Text(
                                    text = goal?.title ?: "But supprimé",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                val originalUnit = goal?.unit ?: ""
                                val displayUnit = if (originalUnit == "€") "FCFA" else originalUnit
                                Text(
                                    text = "Ajout de +${log.valueAdded.toInt()} $displayUnit • $formattedTime",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.Gray
                                )
                                if (log.note.isNotEmpty()) {
                                    Text(
                                        text = "“${log.note}”",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.LightGray.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                            }
                        }

                        // Trash button selector to cancel the log
                        IconButton(
                            onClick = { viewModel.deleteProgressLog(log) },
                            modifier = Modifier.testTag("delete_log_btn_${log.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Retirer du journal d'activité",
                                tint = Color.Gray.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class DomainStats(
    val domain: LifeDomain,
    val totalGoalsCount: Int,
    val completedGoalsCount: Int,
    val averageProgression: Float
)
