package com.foodprep.readiness.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class FoodPrepDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val isTopLevel: Boolean = true
) {
    DASHBOARD("dashboard", "Readiness", Icons.Rounded.Dashboard),
    PANTRY("pantry", "Pantry", Icons.Rounded.Inventory2),
    WATER("water", "Water", Icons.Rounded.WaterDrop),
    PLANS("plans", "Meals", Icons.Rounded.RestaurantMenu),
    CHECKLIST("checklist", "Kit", Icons.Rounded.Checklist),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, isTopLevel = false);

    companion object {
        val topLevelDestinations: List<FoodPrepDestination> =
            entries.filter { it.isTopLevel }
    }
}
