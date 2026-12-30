package com.foodprep.readiness.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PreparationGuide
import com.foodprep.readiness.ui.FoodPrepUiState
import com.foodprep.readiness.ui.components.ExpiryBadge
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.FoodPrepBrandLogo
import com.foodprep.readiness.ui.components.MetricCard
import com.foodprep.readiness.ui.components.PantryBotanicalBackdrop
import com.foodprep.readiness.ui.components.ReadinessGauge
import com.foodprep.readiness.ui.components.StatusPill
import com.foodprep.readiness.ui.theme.CrispWhite
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.ForestGreenDeep
import com.foodprep.readiness.ui.theme.ForestGreenLight
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshGreenBright
import com.foodprep.readiness.ui.theme.FreshGreenSoft
import com.foodprep.readiness.ui.theme.HarvestAmber
import com.foodprep.readiness.ui.theme.StatusCritical
import com.foodprep.readiness.ui.theme.StatusFresh
import com.foodprep.readiness.ui.theme.StatusRotate
import com.foodprep.readiness.ui.theme.TerracottaAlert
import com.foodprep.readiness.ui.theme.WarmCream
import com.foodprep.readiness.ui.util.Formatters
import java.time.LocalTime

@Composable
fun DashboardScreen(
    uiState: FoodPrepUiState,
    onAddFood: () -> Unit,
    onAddWater: () -> Unit,
    onOpenPantry: () -> Unit,
    onOpenPantryCategory: (FoodCategory) -> Unit,
    onOpenPantryUrgent: () -> Unit,
    onOpenPantryFavorites: () -> Unit,
    onOpenWater: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenSettings: () -> Unit,
    onEditFood: (FoodItem) -> Unit,
    onToggleFavorite: (FoodItem) -> Unit,
    onRotateFood: (FoodItem) -> Unit,
    onOpenGuide: (PreparationGuide) -> Unit,
    onSendAlert: () -> Unit
) {
    val metrics = uiState.metrics
    val settings = uiState.settings
    val priorityQueue = uiState.expiryAlerts.priorityQueue.take(3)

    var searchQuery by remember { mutableStateOf("") }

    val greeting = remember {
        when (LocalTime.now().hour) {
            in 5..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    // Featured emergency staples: prioritize high-calorie non-expired & no-cook items
    val featuredFoods = remember(uiState.foodItems) {
        uiState.foodItems
            .filter { it.quantity > 0 && it.daysUntilExpiry() >= 0 }
            .sortedWith(compareByDescending<FoodItem> { it.noCookReady }.thenByDescending { it.totalCalories })
            .take(6)
    }

    val favoriteFoods = remember(uiState.foodItems) {
        uiState.foodItems.filter { it.isFavorite }
    }

    val categoryCounts = remember(uiState.foodItems) {
        uiState.foodItems.groupingBy { it.category }.eachCount()
    }

    // Live Home search results across foods, categories, and preparation guides
    val trimmedQuery = searchQuery.trim()
    val isSearching = trimmedQuery.isNotEmpty()
    val matchingFoods = remember(uiState.foodItems, trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else uiState.foodItems.filter {
            it.name.contains(trimmedQuery, ignoreCase = true) ||
                it.category.label.contains(trimmedQuery, ignoreCase = true) ||
                it.storageLocation.label.contains(trimmedQuery, ignoreCase = true)
        }.take(6)
    }
    val matchingCategories = remember(trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else FoodCategory.entries.filter {
            it.label.contains(trimmedQuery, ignoreCase = true)
        }
    }
    val matchingGuides = remember(uiState.preparationGuides, trimmedQuery) {
        if (trimmedQuery.isEmpty()) emptyList()
        else uiState.preparationGuides.filter {
            it.title.contains(trimmedQuery, ignoreCase = true) ||
                it.subtitle.contains(trimmedQuery, ignoreCase = true) ||
                it.categoryTag.contains(trimmedQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Logo + Welcome Message + Action Buttons
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    FoodPrepBrandLogo(size = 54.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "FoodPrep",
                            style = MaterialTheme.typography.labelMedium,
                            color = FreshGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$greeting!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Stay stocked for ${settings.totalPeople} • ${settings.targetDays}-day goal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        onClick = onSendAlert,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "Send rotation alert",
                                tint = if (metrics.urgentExpiryCount > 0) StatusRotate else ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onOpenSettings,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    ) {
                        Box(modifier = Modifier.padding(10.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Open settings",
                                tint = ForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Functional Search Bar (searches foods, categories & guides live!)
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search foods, categories, or guides…") },
                leadingIcon = {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    focusedBorderColor = ForestGreen
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
        }

        // Inline Live Search Results
        item {
            AnimatedVisibility(visible = isSearching) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (matchingFoods.isEmpty() && matchingCategories.isEmpty() && matchingGuides.isEmpty()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = "No matches found for \"$trimmedQuery\". Try searching for \"beans\", \"water\", or \"FIFO\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        if (matchingCategories.isNotEmpty()) {
                            Text("Categories", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(matchingCategories) { cat ->
                                    Surface(
                                        onClick = { onOpenPantryCategory(cat) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = FreshGreenSoft,
                                        border = BorderStroke(1.dp, FreshGreen.copy(alpha = 0.3f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            FoodCategoryIllustration(category = cat, size = 28.dp)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(cat.label, style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                                        }
                                    }
                                }
                            }
                        }

                        if (matchingFoods.isNotEmpty()) {
                            Text("Pantry Foods", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                            matchingFoods.forEach { item ->
                                Card(
                                    onClick = { onEditFood(item) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FoodCategoryIllustration(category = item.category, size = 40.dp)
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.name, style = MaterialTheme.typography.titleSmall)
                                            Text(
                                                "${item.quantity} ${item.unitLabel} • ${item.storageLocation.label}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavorite(item) }) {
                                            Icon(
                                                imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = "Toggle favorite",
                                                tint = if (item.isFavorite) TerracottaAlert else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (matchingGuides.isNotEmpty()) {
                            Text("Preparation Guides", style = MaterialTheme.typography.labelLarge, color = ForestGreen)
                            matchingGuides.forEach { guide ->
                                Card(
                                    onClick = { onOpenGuide(guide) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(FreshGreenSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = ForestGreen)
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(guide.title, style = MaterialTheme.typography.titleSmall)
                                            Text(guide.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (!isSearching) {
            // Readiness Information Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(ForestGreenDeep, ForestGreen, ForestGreenLight)
                            )
                        )
                ) {
                    PantryBotanicalBackdrop(modifier = Modifier.matchParentSize())
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ReadinessGauge(
                                score = metrics.overallScore,
                                tierLabel = metrics.readinessTier,
                                size = 132.dp,
                                strokeWidth = 12.dp,
                                onDarkSurface = true
                            )
                            Spacer(modifier = Modifier.width(18.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                HeroScoreBar("Food Supply", metrics.foodScore, FreshGreenBright)
                                HeroScoreBar("Water Reserve", metrics.waterScore, Color(0xFF7DD8DF))
                                HeroScoreBar("Kit Checklist", metrics.checklistScore, Color(0xFFF6C667))
                                HeroScoreBar("Freshness", metrics.freshnessScore, WarmCream)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onAddFood,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrispWhite,
                                    contentColor = ForestGreen
                                )
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Food", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onAddWater,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, CrispWhite.copy(alpha = 0.45f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CrispWhite)
                            ) {
                                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Log Water")
                            }
                        }
                    }
                }
            }

            // Readiness KPI Grid
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "FOOD RESERVE",
                        value = Formatters.formatDays(metrics.foodDaysCovered),
                        subtitle = "${Formatters.formatCalories(metrics.totalCalories)} stored",
                        icon = Icons.Rounded.LocalDining,
                        accent = FreshGreen,
                        progress = metrics.foodScore / 100f,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPantry
                    )
                    MetricCard(
                        title = "WATER RESERVE",
                        value = Formatters.formatDays(metrics.waterDaysCovered),
                        subtitle = Formatters.formatVolume(metrics.potableWaterLiters, settings.unitSystem) + " potable",
                        icon = Icons.Rounded.WaterDrop,
                        accent = MaterialTheme.colorScheme.tertiary,
                        progress = metrics.waterScore / 100f,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenWater
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "EXPIRY ALERTS",
                        value = "${metrics.urgentExpiryCount}",
                        subtitle = if (metrics.expiredCount > 0) {
                            "${metrics.expiredCount} overdue • tap to review"
                        } else {
                            "${metrics.lowStockCount} low-stock items"
                        },
                        icon = Icons.Rounded.WarningAmber,
                        accent = if (metrics.expiredCount > 0) StatusCritical else HarvestAmber,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenPantryUrgent
                    )
                    MetricCard(
                        title = "KIT CHECKLIST",
                        value = "${metrics.checkedItems}/${metrics.totalChecklistItems}",
                        subtitle = "${metrics.checklistScore}% • Meal Plans →",
                        icon = Icons.Rounded.Checklist,
                        accent = ForestGreen,
                        progress = metrics.checklistScore / 100f,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenChecklist
                    )
                }
            }

            // Food Categories Carousel
            item {
                SectionHeader(
                    title = "Food Categories",
                    actionLabel = "All Foods",
                    onAction = onOpenPantry
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(FoodCategory.entries) { category ->
                        val count = categoryCounts[category] ?: 0
                        Card(
                            onClick = { onOpenPantryCategory(category) },
                            modifier = Modifier.width(114.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FoodCategoryIllustration(category = category, size = 56.dp)
                                Text(
                                    text = category.label.substringBefore(" &"),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$count item${if (count == 1) "" else "s"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Featured Emergency Foods Carousel
            if (featuredFoods.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Featured Emergency Foods",
                        actionLabel = "See Pantry",
                        onAction = onOpenPantry
                    )
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(featuredFoods, key = { "feat_${it.id}" }) { item ->
                            FeaturedFoodCard(
                                item = item,
                                onClick = { onEditFood(item) },
                                onToggleFavorite = { onToggleFavorite(item) }
                            )
                        }
                    }
                }
            }

            // Favorites Preview Section
            item {
                SectionHeader(
                    title = "Favorites Preview",
                    actionLabel = if (favoriteFoods.isNotEmpty()) "View All (${favoriteFoods.size})" else "Browse",
                    onAction = if (favoriteFoods.isNotEmpty()) onOpenPantryFavorites else onOpenPantry
                )
            }
            if (favoriteFoods.isEmpty()) {
                item {
                    Card(
                        onClick = onOpenPantry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FavoriteBorder,
                                contentDescription = null,
                                tint = TerracottaAlert
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("No favorites saved yet", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Tap the heart icon on any emergency food to pin it here for quick checks.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(favoriteFoods, key = { "fav_${it.id}" }) { item ->
                            Card(
                                onClick = { onEditFood(item) },
                                modifier = Modifier.width(216.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FoodCategoryIllustration(category = item.category, size = 44.dp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            item.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${item.quantity} ${item.unitLabel}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            Formatters.formatCalories(item.totalCalories),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = FreshGreen
                                        )
                                    }
                                    IconButton(
                                        onClick = { onToggleFavorite(item) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Favorite,
                                            contentDescription = "Remove favorite",
                                            tint = TerracottaAlert,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Preparation Guides Section
            item {
                SectionHeader(
                    title = "Preparation Guides",
                    actionLabel = "Meal Plans",
                    onAction = onOpenPlans
                )
            }
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.preparationGuides, key = { it.id }) { guide ->
                        PreparationGuideCard(
                            guide = guide,
                            onClick = { onOpenGuide(guide) }
                        )
                    }
                }
            }

            // FIFO Rotation Priority
            item {
                SectionHeader(
                    title = "FIFO Rotation Priority",
                    actionLabel = "Review",
                    onAction = onOpenPantryUrgent
                )
            }
            if (priorityQueue.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = FreshGreenSoft),
                        border = BorderStroke(1.dp, FreshGreen.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(FreshGreen.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = ForestGreen)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("All rations look fresh", style = MaterialTheme.typography.titleMedium, color = ForestGreenDeep)
                                Text(
                                    "No food items expire within ${settings.expiryWarningDays} days.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ForestGreen
                                )
                            }
                        }
                    }
                }
            } else {
                items(priorityQueue, key = { "fifo_${it.id}" }) { item ->
                    val status = item.expiryStatus(warningWindowDays = settings.expiryWarningDays)
                    val days = item.daysUntilExpiry()
                    Card(
                        onClick = { onEditFood(item) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FoodCategoryIllustration(category = item.category, size = 46.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.quantity} ${item.unitLabel} • ${item.storageLocation.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                ExpiryBadge(
                                    status = status,
                                    text = Formatters.formatExpiryRelative(days)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            FilledTonalIconButton(
                                onClick = { onRotateFood(item) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = FreshGreenSoft,
                                    contentColor = ForestGreen
                                )
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "Rotate one unit")
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(100.dp)) }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onAction) {
            Text(actionLabel, color = FreshGreen, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun FeaturedFoodCard(
    item: FoodItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(178.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                FoodCategoryIllustration(category = item.category, size = 58.dp)
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Remove favorite" else "Add favorite",
                        tint = if (item.isFavorite) TerracottaAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Text(
                text = "${item.quantity} ${item.unitLabel} • ${Formatters.formatCalories(item.totalCalories)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                    text = if (item.noCookReady) "No-Cook" else "Cook",
                    accent = if (item.noCookReady) FreshGreen else ForestGreen
                )
                StatusPill(
                    text = Formatters.formatExpiryRelative(item.daysUntilExpiry()).removePrefix("In "),
                    accent = StatusFresh
                )
            }
        }
    }
}

@Composable
private fun PreparationGuideCard(
    guide: PreparationGuide,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(228.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = guide.categoryTag, accent = FreshGreen)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(13.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        "${guide.readTimeMinutes}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = guide.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = guide.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Read Guide",
                    style = MaterialTheme.typography.labelLarge,
                    color = ForestGreen
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = ForestGreen,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroScoreBar(
    label: String,
    score: Int,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = CrispWhite.copy(alpha = 0.85f)
            )
            Text(
                text = "$score%",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = CrispWhite
            )
        }
        LinearProgressIndicator(
            progress = { (score / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = CrispWhite.copy(alpha = 0.18f),
            strokeCap = StrokeCap.Round
        )
    }
}
