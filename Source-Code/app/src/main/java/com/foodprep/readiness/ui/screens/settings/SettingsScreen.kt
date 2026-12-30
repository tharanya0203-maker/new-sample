package com.foodprep.readiness.ui.screens.settings

import android.content.Intent
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.data.export.InventoryBackupManager
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.ui.FoodPrepUiState
import com.foodprep.readiness.ui.components.FoodPrepBrandLogo
import com.foodprep.readiness.ui.util.Formatters

@Composable
fun SettingsScreen(
    uiState: FoodPrepUiState,
    onBack: () -> Unit,
    onUpdateSettings: ((HouseholdSettings) -> HouseholdSettings) -> Unit,
    onSendTestAlert: () -> Unit,
    onClearLogs: () -> Unit,
    onResetStarterData: () -> Unit
) {
    val context = LocalContext.current
    val settings = uiState.settings
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back"
                    )
                }
                FoodPrepBrandLogo(size = 44.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Settings & Household", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "Configure targets, alerts, backups & logs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Household Profile
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Household Profile", style = MaterialTheme.typography.titleLarge)
                    StepperRow(
                        label = "Adults (${settings.adultDailyCalories} kcal/day)",
                        value = settings.adults,
                        min = 1,
                        onDecrement = { onUpdateSettings { it.copy(adults = it.adults - 1) } },
                        onIncrement = { onUpdateSettings { it.copy(adults = it.adults + 1) } }
                    )
                    StepperRow(
                        label = "Children (${settings.childDailyCalories} kcal/day)",
                        value = settings.children,
                        min = 0,
                        onDecrement = { onUpdateSettings { it.copy(children = it.children - 1) } },
                        onIncrement = { onUpdateSettings { it.copy(children = it.children + 1) } }
                    )
                    StepperRow(
                        label = "Pets (${settings.litersPerPetPerDay} L water/day)",
                        value = settings.pets,
                        min = 0,
                        onDecrement = { onUpdateSettings { it.copy(pets = it.pets - 1) } },
                        onIncrement = { onUpdateSettings { it.copy(pets = it.pets + 1) } }
                    )
                    HorizontalDivider()
                    Text("Preparedness Target Duration", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 7, 14, 30, 90, 180).forEach { days ->
                            FilterChip(
                                selected = settings.targetDays == days,
                                onClick = { onUpdateSettings { it.copy(targetDays = days) } },
                                label = { Text("$days days") }
                            )
                        }
                    }
                    Text(
                        text = "Daily baseline: ${Formatters.formatCalories(settings.dailyHouseholdCalories)} • " +
                            Formatters.formatVolume(settings.dailyHouseholdWaterLiters, settings.unitSystem),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Preferences
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Preferences & Alerts", style = MaterialTheme.typography.titleLarge)

                    Text("Measurement Units", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UnitSystem.entries.forEach { unit ->
                            FilterChip(
                                selected = settings.unitSystem == unit,
                                onClick = { onUpdateSettings { it.copy(unitSystem = unit) } },
                                label = { Text(unit.label) }
                            )
                        }
                    }

                    Text("Expiry Warning Window", style = MaterialTheme.typography.labelLarge)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(14, 30, 60, 90).forEach { days ->
                            FilterChip(
                                selected = settings.expiryWarningDays == days,
                                onClick = { onUpdateSettings { it.copy(expiryWarningDays = days) } },
                                label = { Text("$days days") }
                            )
                        }
                    }

                    Text("Appearance", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onUpdateSettings { it.copy(themeMode = mode) } },
                                label = { Text(mode.label) }
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = onSendTestAlert,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Send Rotation Summary Notification")
                    }
                }
            }
        }

        // Export & Backup
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Backup & Data", style = MaterialTheme.typography.titleLarge)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val json = InventoryBackupManager.exportToJson(
                                    settings = uiState.settings,
                                    foodItems = uiState.foodItems,
                                    waterReserves = uiState.waterReserves,
                                    checklistItems = uiState.checklistItems
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "FoodPrep Backup JSON")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Export FoodPrep Backup"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Export JSON")
                        }
                        OutlinedButton(
                            onClick = {
                                val summary = InventoryBackupManager.buildPlainTextSummary(
                                    settings = uiState.settings,
                                    foodItems = uiState.foodItems,
                                    waterReserves = uiState.waterReserves,
                                    readinessScore = uiState.metrics.overallScore
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "FoodPrep Readiness Report")
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Report"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Share Report")
                        }
                    }

                    TextButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(
                            Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore Starter Catalog", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // Rotation History Log
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rotation History", style = MaterialTheme.typography.titleLarge)
                }
                if (uiState.rotationLogs.isNotEmpty()) {
                    TextButton(onClick = onClearLogs) {
                        Text("Clear")
                    }
                }
            }
        }

        if (uiState.rotationLogs.isEmpty()) {
            item {
                Text(
                    "No rotation activity recorded yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        } else {
            items(uiState.rotationLogs.take(20), key = { it.id }) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.itemName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${log.action.label} • ${log.deltaDescription}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            Formatters.formatTimestamp(log.timestamp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(36.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Restore Starter Catalog?") },
            text = {
                Text("This replaces current pantry, water, checklist, and log entries with the default FoodPrep emergency sample data.")
            },
            confirmButton = {
                Button(onClick = {
                    onResetStarterData()
                    showResetConfirm = false
                }) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    min: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onDecrement,
                enabled = value > min,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease")
            }
            Text(
                text = "$value",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase")
            }
        }
    }
}
