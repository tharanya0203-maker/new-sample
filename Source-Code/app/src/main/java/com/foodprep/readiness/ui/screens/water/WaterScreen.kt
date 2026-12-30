package com.foodprep.readiness.ui.screens.water

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.ui.FoodPrepUiState
import com.foodprep.readiness.ui.components.EmptyStateView
import com.foodprep.readiness.ui.components.StatusPill
import com.foodprep.readiness.ui.components.WaterDropHeroIllustration
import com.foodprep.readiness.ui.theme.AlpineTeal
import com.foodprep.readiness.ui.theme.AlpineTealSoft
import com.foodprep.readiness.ui.theme.ForestGreenDeep
import com.foodprep.readiness.ui.theme.StatusCritical
import com.foodprep.readiness.ui.theme.StatusFresh
import com.foodprep.readiness.ui.theme.StatusRotate
import com.foodprep.readiness.ui.util.Formatters

@Composable
fun WaterScreen(
    uiState: FoodPrepUiState,
    onAddWater: () -> Unit,
    onEditWater: (WaterReserve) -> Unit,
    onMarkTreated: (WaterReserve) -> Unit
) {
    val settings = uiState.settings
    val metrics = uiState.metrics
    val units = settings.unitSystem

    val potableRatio = if (metrics.targetWaterLiters > 0.0) {
        (metrics.potableWaterLiters / metrics.targetWaterLiters).toFloat().coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Water Reserves",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Daily need: ${Formatters.formatVolume(settings.dailyHouseholdWaterLiters, units)} " +
                        "(${settings.totalPeople} people" +
                        if (settings.pets > 0) ", ${settings.pets} pets)" else ")",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Illustrated Hydration Summary Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = AlpineTealSoft),
                border = BorderStroke(1.dp, AlpineTeal.copy(alpha = 0.22f))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "POTABLE COVERAGE",
                                style = MaterialTheme.typography.labelSmall,
                                color = AlpineTeal
                            )
                            Text(
                                text = Formatters.formatDays(metrics.waterDaysCovered),
                                style = MaterialTheme.typography.headlineLarge,
                                color = ForestGreenDeep
                            )
                        }
                        WaterDropHeroIllustration(size = 64.dp)
                    }

                    LinearProgressIndicator(
                        progress = { potableRatio },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(9.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = AlpineTeal,
                        trackColor = AlpineTeal.copy(alpha = 0.18f),
                        strokeCap = StrokeCap.Round
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${Formatters.formatVolume(metrics.potableWaterLiters, units)} ready to drink",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ForestGreenDeep
                        )
                        Text(
                            text = "Goal: ${Formatters.formatVolume(metrics.targetWaterLiters, units)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AlpineTeal
                        )
                    }

                    if (metrics.sanitationWaterLiters > 0) {
                        Text(
                            text = "+ ${Formatters.formatVolume(metrics.sanitationWaterLiters, units)} needing treatment / sanitation",
                            style = MaterialTheme.typography.labelMedium,
                            color = ForestGreenDeep.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        if (metrics.waterRetreatmentDueCount > 0) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = StatusRotate.copy(alpha = 0.14f)
                    ),
                    border = BorderStroke(1.dp, StatusRotate.copy(alpha = 0.30f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = StatusRotate
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "${metrics.waterRetreatmentDueCount} container(s) are due for water rotation or chemical retreatment.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Stored Containers (${uiState.waterReserves.size})",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (uiState.waterReserves.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Rounded.WaterDrop,
                    title = "No water reserves logged",
                    message = "Track jugs, bottled cases, and storage drums to measure your household hydration days.",
                    actionLabel = "Add Water Reserve",
                    onAction = onAddWater
                )
            }
        } else {
            items(uiState.waterReserves, key = { it.id }) { reserve ->
                WaterContainerCard(
                    reserve = reserve,
                    unitSystem = units,
                    onClick = { onEditWater(reserve) },
                    onMarkTreated = { onMarkTreated(reserve) }
                )
            }
        }

        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Science,
                            contentDescription = null,
                            tint = AlpineTeal,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            "Emergency Purification Guide",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        "• Boiling: Rolling boil for 1 full minute (3 min above 2,000 m).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "• Filtration: Use a 0.1–0.2 micron filter before chemical treatment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "• Storage Rotation: Refresh tap-water jugs every 6 months; store cool and dark.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun WaterContainerCard(
    reserve: WaterReserve,
    unitSystem: com.foodprep.readiness.domain.model.UnitSystem,
    onClick: () -> Unit,
    onMarkTreated: () -> Unit
) {
    val daysLeft = reserve.daysUntilRetreatment()
    val overdue = daysLeft <= 0
    val potColor = when (reserve.potability) {
        PotabilityStatus.POTABLE -> StatusFresh
        PotabilityStatus.NEEDS_TREATMENT -> StatusRotate
        PotabilityStatus.SANITATION_ONLY -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reserve.label,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${reserve.containerType.label} • ${reserve.storageLocation.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = Formatters.formatVolume(reserve.liters, unitSystem),
                    style = MaterialTheme.typography.titleLarge,
                    color = AlpineTeal
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = reserve.potability.label, accent = potColor)
                StatusPill(
                    text = if (overdue) "Retreat overdue (${-daysLeft}d)"
                    else "Retreat in ${daysLeft}d",
                    accent = if (overdue) StatusCritical else MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Treated ${Formatters.formatDate(reserve.lastTreatedDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (overdue || reserve.potability == PotabilityStatus.NEEDS_TREATMENT) {
                    FilledTonalButton(
                        onClick = onMarkTreated,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mark Treated", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
}
