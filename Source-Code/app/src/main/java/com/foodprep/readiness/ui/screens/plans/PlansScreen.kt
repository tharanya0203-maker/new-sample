package com.foodprep.readiness.ui.screens.plans

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.ActivityLevel
import com.foodprep.readiness.domain.model.RationPlanSummary
import com.foodprep.readiness.domain.usecase.RecipeMatch
import com.foodprep.readiness.ui.FoodPrepUiState
import com.foodprep.readiness.ui.components.RecipeFuelIllustration
import com.foodprep.readiness.ui.components.StatusPill
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.StatusCritical
import com.foodprep.readiness.ui.theme.StatusFresh
import com.foodprep.readiness.ui.theme.StatusRotate
import com.foodprep.readiness.ui.util.Formatters

@Composable
fun PlansScreen(
    uiState: FoodPrepUiState,
    calculatePlan: (Int, ActivityLevel) -> RationPlanSummary
) {
    var selectedDays by remember { mutableIntStateOf(uiState.settings.targetDays) }
    var selectedActivity by remember { mutableStateOf(ActivityLevel.MODERATE) }
    var expandedRecipeId by remember { mutableStateOf<String?>(null) }
    var onlyReadyNow by remember { mutableStateOf(false) }

    val plan = remember(
        selectedDays,
        selectedActivity,
        uiState.settings,
        uiState.foodItems,
        uiState.waterReserves
    ) {
        calculatePlan(selectedDays, selectedActivity)
    }

    val displayedRecipes = remember(uiState.recipeMatches, onlyReadyNow) {
        if (onlyReadyNow) uiState.recipeMatches.filter { it.canMakeNow }
        else uiState.recipeMatches
    }

    val units = uiState.settings.unitSystem
    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = ForestGreen,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Meal Plans & Rations",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Offline recipes matched against your live pantry",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Interactive Ration Calculator Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ration Calculator",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(3, 7, 14, 30, 60, 90).forEach { days ->
                            FilterChip(
                                selected = selectedDays == days,
                                onClick = { selectedDays = days },
                                label = { Text("${days}d") },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityLevel.entries.forEach { level ->
                            FilterChip(
                                selected = selectedActivity == level,
                                onClick = { selectedActivity = level },
                                label = { Text(level.label) },
                                shape = RoundedCornerShape(12.dp),
                                colors = chipColors
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "ENERGY NEEDED ($selectedDays DAYS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                Formatters.formatCalories(plan.totalCaloriesNeeded),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                "${Formatters.formatCalories(plan.dailyCaloriesNeeded)} / day",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val surplus = plan.calorieDelta >= 0
                            StatusPill(
                                text = if (surplus) "+${Formatters.formatCalories(plan.calorieDelta)}"
                                else Formatters.formatCalories(plan.calorieDelta),
                                accent = if (surplus) StatusFresh else StatusCritical
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (surplus) "Surplus covered" else "Calorie deficit",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "WATER NEEDED ($selectedDays DAYS)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                Formatters.formatVolume(plan.totalWaterLitersNeeded, units),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            val waterSurplus = plan.waterDeltaLiters >= 0
                            val sign = if (waterSurplus) "+" else ""
                            StatusPill(
                                text = "$sign${Formatters.formatVolume(plan.waterDeltaLiters, units)}",
                                accent = if (waterSurplus) StatusFresh else StatusRotate
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MacroPill("Carbs/day", "${plan.targetCarbsGramsPerDay}g")
                        MacroPill("Protein/day", "${plan.targetProteinGramsPerDay}g")
                        MacroPill("Fat/day", "${plan.targetFatGramsPerDay}g")
                    }
                }
            }
        }

        // Recipes Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Emergency Recipes",
                    style = MaterialTheme.typography.titleLarge
                )
                FilterChip(
                    selected = onlyReadyNow,
                    onClick = { onlyReadyNow = !onlyReadyNow },
                    label = { Text("Ready Now") },
                    shape = RoundedCornerShape(12.dp),
                    colors = chipColors
                )
            }
        }

        items(displayedRecipes, key = { it.recipe.id }) { match ->
            RecipeCard(
                match = match,
                expanded = expandedRecipeId == match.recipe.id,
                onToggle = {
                    expandedRecipeId = if (expandedRecipeId == match.recipe.id) null
                    else match.recipe.id
                }
            )
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun MacroPill(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = ForestGreen
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun RecipeCard(
    match: RecipeMatch,
    expanded: Boolean,
    onToggle: () -> Unit
) {
    val recipe = match.recipe
    Card(
        onClick = onToggle,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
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
                verticalAlignment = Alignment.Top
            ) {
                RecipeFuelIllustration(fuel = recipe.fuel, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = recipe.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = ForestGreen
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(
                    text = if (match.canMakeNow) "100% in Pantry"
                    else "${match.readinessPercent}% stocked",
                    accent = if (match.canMakeNow) FreshGreen else StatusRotate
                )
                StatusPill(
                    text = recipe.fuel.label,
                    accent = ForestGreen
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = ForestGreen)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${recipe.prepMinutes} min", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, modifier = Modifier.size(14.dp), tint = ForestGreen)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${recipe.caloriesPerServing} kcal/srv", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("${recipe.waterLitersNeeded} L", style = MaterialTheme.typography.labelSmall)
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (match.missingKeywords.isNotEmpty()) {
                        Text(
                            text = "Missing from pantry: ${match.missingKeywords.joinToString(", ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = StatusRotate
                        )
                    }
                    HorizontalDivider()
                    Text("Ingredients", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                    recipe.ingredients.forEach { ing ->
                        Text("• $ing", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Preparation Steps", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                    recipe.steps.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
