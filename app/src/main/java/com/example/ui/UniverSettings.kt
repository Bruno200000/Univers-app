package com.example.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.notification.ReminderManager

@Composable
fun UniverSettings(
    viewModel: GoalViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Load states reactively from preferences
    var isEnabled by remember { mutableStateOf(ReminderManager.isNotificationEnabled(context)) }
    val (savedHour, savedMinute) = remember { ReminderManager.getNotificationTime(context) }
    
    var hourSelect by remember { mutableStateOf(savedHour) }
    var minuteSelect by remember { mutableStateOf(savedMinute) }
    var hasChanges by remember { mutableStateOf(false) }

    // State checking for POST_NOTIFICATIONS permission (needed for API 33+)
    var notificationPermissionGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    // Permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationPermissionGranted = isGranted
        if (isGranted && isEnabled) {
            // Re-schedule reminder to trigger reliably
            ReminderManager.scheduleDailyReminder(context)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .verticalScroll(scrollState)
            .padding(top = 16.dp, bottom = 80.dp)
            .testTag("settings_tab_root"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Header
        Column {
            Text(
                text = "Focus Rappels",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = "Configurez la notification quotidienne pour garder l'alignement sur vos sphères de vie.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.LightGray.copy(alpha = 0.8f)
            )
        }

        // Section: Permission Warning Banner (Android 13+ only, clickable if not granted)
        if (!notificationPermissionGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("permission_alert_card")
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚠️", fontSize = 20.sp)
                        Text(
                            text = "Rappels bloqués !",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }

                    Text(
                        text = "Le système Android exige une autorisation de notification explicite pour vous envoyer vos alertes quotidiennes de concentration.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                    )

                    Button(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onError,
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("request_permission_btn")
                    ) {
                        Text("Accorder l'autorisation")
                    }
                }
            }
        }

        // Section: Main Notification Configuration Switch
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("reminder_active_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = if (isEnabled) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Gray.copy(alpha = 0.15f),
                            shape = CircleShape,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = if (isEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Notification quotidienne",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = if (isEnabled) "Planificateur actif" else "Rappels désactivés",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    Switch(
                        checked = isEnabled,
                        onCheckedChange = { checked ->
                            isEnabled = checked
                            ReminderManager.setNotificationEnabled(context, checked)
                        },
                        modifier = Modifier.testTag("notification_state_switch")
                    )
                }

                // If toggled on, show time editor controls
                if (isEnabled) {
                    HorizontalDivider(color = Color(0xFF1E2937), thickness = 1.dp)

                    Text(
                        text = "Heure de rappel préférée (Format 24h)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.LightGray
                    )

                    // Compact Hour Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Hour Control
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Heure", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        hourSelect = if (hourSelect == 0) 23 else hourSelect - 1
                                        hasChanges = true
                                    },
                                    modifier = Modifier.testTag("hour_decrement")
                                ) {
                                    Text("-", fontSize = 18.sp)
                                }
                                Text(
                                    text = String.format("%02d", hourSelect),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                TextButton(
                                    onClick = {
                                        hourSelect = (hourSelect + 1) % 24
                                        hasChanges = true
                                    },
                                    modifier = Modifier.testTag("hour_increment")
                                ) {
                                    Text("+", fontSize = 18.sp)
                                }
                            }
                        }

                        Text(":", style = MaterialTheme.typography.headlineMedium, color = Color.Gray)

                        // Minute Control
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Minute", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = {
                                        minuteSelect = if (minuteSelect == 0) 45 else (minuteSelect - 15 + 60) % 60
                                        hasChanges = true
                                    },
                                    modifier = Modifier.testTag("minute_decrement")
                                ) {
                                    Text("-", fontSize = 18.sp)
                                }
                                Text(
                                    text = String.format("%02d", minuteSelect),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                TextButton(
                                    onClick = {
                                        minuteSelect = (minuteSelect + 15) % 60
                                        hasChanges = true
                                    },
                                    modifier = Modifier.testTag("minute_increment")
                                ) {
                                    Text("+", fontSize = 18.sp)
                                }
                            }
                        }
                    }

                    // Save Button
                    Button(
                        onClick = {
                            ReminderManager.setNotificationTime(context, hourSelect, minuteSelect)
                            hasChanges = false
                        },
                        enabled = hasChanges,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .testTag("save_time_settings_btn")
                    ) {
                        Text("Enregistrer l'heure")
                    }
                }
            }
        }

        // Section: Advertising Campaign Monitor (Real stats generated by user's clicks/views)
        val impressions by viewModel.adImpressions.collectAsState()
        val clicks by viewModel.adClicks.collectAsState()
        val earnings by viewModel.adEarnings.collectAsState()

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131B2A)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("advertising_campaign_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "💸 Monétisation d'UNIVERS",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Statistiques réelles de rémunération grâce aux sponsors locaux en Afrique de l'Ouest (FCFA) :",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray.copy(alpha = 0.8f)
                )

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.15f))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Impressions de Pubs :", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    Text("$impressions", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Clics enregistrés :", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    Text("$clicks", color = Color.White, fontWeight = FontWeight.Bold)
                }

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Rémunération par Clic :", color = Color.Gray, style = MaterialTheme.typography.bodyMedium)
                    Text("75 FCFA", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.15f))

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("REVENEZ TOTAL (FCFA) :", color = Color.Gray, style = MaterialTheme.typography.labelMedium)
                    Text("${earnings.toInt()} FCFA", color = Color(0xFF10B981), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Section: Instant Demonstration Button (Highly requested for rapid preview feedback)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F2937).copy(alpha = 0.5f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().testTag("notification_tester_card")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Bac à sable de test",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Afin de valider le visuel et le fonctionnement des notifications sans attendre le prochain horaire programmé, déclenchez une notification instantanément !",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.LightGray.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                FilledTonalButton(
                    onClick = {
                        // Triggers instant push
                        ReminderManager.triggerInstantReminder(context)
                    },
                    modifier = Modifier.fillMaxWidth().testTag("instant_test_reminder_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Déclencher une notification test")
                }
            }
        }
    }
}
