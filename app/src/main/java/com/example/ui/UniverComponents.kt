package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Goal
import com.example.data.LifeDomain

// Map Domain string names to actual modern vector icons securely
@Composable
fun getDomainIcon(iconName: String): ImageVector {
    return when (iconName) {
        "Favorite" -> Icons.Default.Favorite
        "Work" -> Icons.Default.Work
        "Savings" -> Icons.Default.Savings
        "AutoStories" -> Icons.Default.AutoStories
        "Group" -> Icons.Default.Group
        "Palette" -> Icons.Default.Palette
        else -> Icons.Default.Star
    }
}

// Convert Hex String colors safely
fun Color.Companion.fromHex(colorString: String): Color {
    return try {
        Color(android.graphics.Color.parseColor(colorString))
    } catch (e: Exception) {
        Color(0xFF3D82F6) // Fallback blue
    }
}

// Cosmic Progress Ring with beautiful visual depth and glowing effects
@Composable
fun CosmicProgressRing(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    size: Dp = 140.dp,
    strokeWidth: Dp = 12.dp,
    glowingColor: Color = Color(0xFF8B5CF6)
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidthPx = strokeWidth.toPx()
            
            // Draw track (dim background cosmic ring)
            drawArc(
                color = glowingColor.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )

            // Draw filled gradient arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        glowingColor.copy(alpha = 0.5f),
                        glowingColor,
                        glowingColor.copy(alpha = 0.9f)
                    )
                ),
                startAngle = -90f,
                sweepAngle = progress * 360f,
                useCenter = false,
                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
            )
        }

        // Inner label
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = "${(progress * 100).toInt()}%",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                ),
                color = Color.White
            )
            Text(
                text = "Expansion",
                style = MaterialTheme.typography.labelSmall,
                color = Color.LightGray.copy(alpha = 0.8f)
            )
        }
    }
}

// Dialog: Add a new goal
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AddGoalDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, desc: String, domain: LifeDomain, target: Float, unit: String, days: Int) -> Unit
) {
    var title by remember { mutableStateFlowOf("") }
    var desc by remember { mutableStateFlowOf("") }
    var selectedDomain by remember { mutableStateOf(LifeDomain.SANTE) }
    var targetInput by remember { mutableStateFlowOf("") }
    var unit by remember { mutableStateFlowOf(LifeDomain.SANTE.defaultUnit) }
    var durationInput by remember { mutableStateFlowOf("30") }

    var titleError by remember { mutableStateOf(false) }
    var targetError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "🌌 Lancer un Objectif",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(androidx.compose.foundation.rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = it.isBlank()
                    },
                    label = { Text("Titre de l'objectif") },
                    placeholder = { Text("ex: Boire 2L d'eau") },
                    isError = titleError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_title_input")
                )
                
                // Description
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Description") },
                    placeholder = { Text("Pourquoi ce but est important ?") },
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_desc_input")
                )

                // Life Domain selector Header
                Text(
                    text = "Domaine de Vie (Étoile)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                // Horizontal Domain Selection Rows
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LifeDomain.values().forEach { domain ->
                        val isSelected = domain == selectedDomain
                        FilterChip(
                            selected = isSelected,
                            onClick = { 
                                selectedDomain = domain
                                unit = domain.defaultUnit
                            },
                            label = { Text(domain.title) },
                            leadingIcon = {
                                Icon(
                                    imageVector = getDomainIcon(domain.iconName),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("domain_chip_${domain.name.lowercase()}")
                        )
                    }
                }

                // Numeric Target
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = {
                        targetInput = it
                        val amount = it.toFloatOrNull()
                        targetError = amount == null || amount <= 0f
                    },
                    label = { Text("Valeur cible à atteindre") },
                    placeholder = { Text("ex: 30") },
                    isError = targetError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_target_input")
                )

                // Custom Unit
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unité de mesure (ex: séances, km, livres, FCFA)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_unit_input")
                )

                // Period (Days)
                OutlinedTextField(
                    value = durationInput,
                    onValueChange = { durationInput = it },
                    label = { Text("Période (Nombre de jours)") },
                    placeholder = { Text("ex: 30") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("add_goal_duration_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = targetInput.toFloatOrNull()
                    val days = durationInput.toIntOrNull() ?: 30
                    if (title.isBlank()) {
                        titleError = true
                    }
                    if (amount == null || amount <= 0f) {
                        targetError = true
                    }
                    if (title.isNotBlank() && amount != null && amount > 0f) {
                        onConfirm(title, desc, selectedDomain, amount, unit, days)
                    }
                },
                modifier = Modifier.testTag("submit_goal_button")
            ) {
                Text("Lancer l'étoile")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_goal_button")
            ) {
                Text("Annuler")
            }
        }
    )
}

// Dialog: Add progress log
@Composable
fun LogProgressDialog(
    goal: Goal,
    onDismiss: () -> Unit,
    onConfirm: (value: Float, note: String) -> Unit
) {
    var incrementValue by remember { mutableStateFlowOf("1") }
    var noteInput by remember { mutableStateFlowOf("") }
    var valueError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = "📈 Déclarer un progrès",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val displayUnit = if (goal.unit == "€") "FCFA" else goal.unit
                Text(
                    text = "Entrez la valeur à ajouter à votre objectif de progression actuel (Actuel : ${goal.currentValue.toInt()} / ${goal.targetValue.toInt()} $displayUnit)",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray
                )

                OutlinedTextField(
                    value = incrementValue,
                    onValueChange = {
                        incrementValue = it
                        val parsed = it.toFloatOrNull()
                        valueError = parsed == null || parsed <= 0f
                    },
                    label = { Text("Valeur à ajouter (+)") },
                    isError = valueError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("log_value_input")
                )

                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    label = { Text("Remarque / Note (Facultatif)") },
                    placeholder = { Text("ex: Exercice fait avec intensité") },
                    modifier = Modifier.fillMaxWidth().testTag("log_note_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = incrementValue.toFloatOrNull()
                    if (parsed == null || parsed <= 0f) {
                        valueError = true
                    } else {
                        onConfirm(parsed, noteInput)
                    }
                },
                modifier = Modifier.testTag("submit_log_button")
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dismiss_log_button")
            ) {
                Text("Annuler")
            }
        }
    )
}

// Simple helper extension to prevent duplicate mutableStateOf imports
fun <T> mutableStateFlowOf(value: T) = mutableStateOf(value)

@Composable
fun SponsoredAdBanner(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val currentAdIndex by viewModel.currentAdIndex.collectAsState()
    val impressions by viewModel.adImpressions.collectAsState()
    val clicks by viewModel.adClicks.collectAsState()
    val earnings by viewModel.adEarnings.collectAsState()

    val ad = viewModel.sponsorAds.getOrNull(currentAdIndex) ?: return

    var showAdDetails by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
        shape = RoundedCornerShape(16.dp),
        border = CardDefaults.outlinedCardBorder(),
        modifier = modifier
            .fillMaxWidth()
            .clickable {
                viewModel.recordAdClick()
                showAdDetails = true
            }
            .testTag("sponsored_ad_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = ad.logoText,
                        fontSize = 22.sp,
                        modifier = Modifier
                            .background(Color(0xFF1F2937), CircleShape)
                            .padding(6.dp)
                    )
                    Column {
                        Text(
                            text = ad.sponsorName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = ad.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                // Skip target icon to flip ads
                IconButton(
                    onClick = { viewModel.rotateAd() },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Publicité suivante",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = ad.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray.copy(alpha = 0.8f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = Color(0x2210B981),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        text = ad.rewardText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF10B981),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Text(
                    text = ad.ctaText + " ➔",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }

    if (showAdDetails) {
        AlertDialog(
            onDismissRequest = { showAdDetails = false },
            title = {
                Text(
                    text = "📢 Partenariat Sponsorisé",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "L'application UNIVERS est gratuite et maintenue grâce aux sponsors locaux en Afrique de l'Ouest et Centrale (FCFA).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.LightGray
                    )

                    HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))

                    Text(
                        text = "Statistiques de Rémunération Réelles :",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Impressions :", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Text("$impressions", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clics enregistrés :", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Text("$clicks", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Revenus générés :", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Text("${earnings.toInt()} FCFA", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }

                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sponsor actuel :", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                        Text(ad.sponsorName, color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showAdDetails = false }
                ) {
                    Text("Fermer")
                }
            }
        )
    }
}
