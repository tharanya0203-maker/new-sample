package com.foodprep.readiness.ui.screens.pantry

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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.ui.FoodPrepUiState
import com.foodprep.readiness.ui.PantryFilterPreset
import com.foodprep.readiness.ui.PantryFilterRequest
import com.foodprep.readiness.ui.components.EmptyStateView
import com.foodprep.readiness.ui.components.ExpiryBadge
import com.foodprep.readiness.ui.components.FoodCategoryIllustration
import com.foodprep.readiness.ui.components.StatusPill
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.FreshGreen
import com.foodprep.readiness.ui.theme.FreshGreenSoft
import com.foodprep.readiness.ui.theme.StatusRotate
import com.foodprep.readiness.ui.theme.TerracottaAlert
import com.foodprep.readiness.ui.util.Formatters

private enum class PantryFilter(val label: String) {
    ALL("All"),
    FAVORITES("Favorites"),
    URGENT("Expiring"),
    EXPIRED("Expired"),
    NO_COOK("No-Cook"),
    LOW_STOCK("Low Stock")
}

private enum class PantrySort(val label: String) {
    FIFO("FIFO Expiry"),
    CALORIES("Calories"),
    NAME("Name A–Z"),
    QUANTITY("Quantity")
}

@Composable
fun PantryScreen(
    uiState: FoodPrepUiState,
    filterRequest: PantryFilterRequest? = null,
    onConsumeFilterRequest: () -> Unit = {},
    onAddFood: () -> Unit,
    onEditFood: (FoodItem) -> Unit,
    onToggleFavorite: (FoodItem) -> Unit,
    onAdjustQuantity: (FoodItem, Int) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf(PantryFilter.ALL) }
    var selectedCategory by remember { mutableStateOf<FoodCategory?>(null) }
    var sortMode by remember { mutableStateOf(PantrySort.FIFO) }

    LaunchedEffect(filterRequest?.nonce) {
        val req = filterRequest ?: return@LaunchedEffect
        selectedFilter = when (req.preset) {
            PantryFilterPreset.ALL -> PantryFilter.ALL
            PantryFilterPreset.FAVORITES -> PantryFilter.FAVORITES
            PantryFilterPreset.URGENT -> PantryFilter.URGENT
            PantryFilterPreset.EXPIRED -> PantryFilter.EXPIRED
            PantryFilterPreset.NO_COOK -> PantryFilter.NO_COOK
            PantryFilterPreset.LOW_STOCK -> PantryFilter.LOW_STOCK
        }
        selectedCategory = req.category
        searchQuery = ""
        onConsumeFilterRequest()
    }

    val warningDays = uiState.settings.expiryWarningDays

    val filteredItems = remember(
        uiState.foodItems,
        searchQuery,
        selectedFilter,
        selectedCategory,
        sortMode,
        warningDays
    ) {
        uiState.foodItems
            .filter { item ->
                val matchesQuery = searchQuery.isBlank() ||
                    item.name.contains(searchQuery, ignoreCase = true) ||
                    item.storageLocation.label.contains(searchQuery, ignoreCase = true) ||
                    item.category.label.contains(searchQuery, ignoreCase = true)
                val matchesCategory = selectedCategory == null || item.category == selectedCategory
                val status = item.expiryStatus(warningWindowDays = warningDays)
                val matchesFilter = when (selectedFilter) {
                    PantryFilter.ALL -> true
                    PantryFilter.FAVORITES -> item.isFavorite
                    PantryFilter.URGENT -> status != ExpiryStatus.FRESH
                    PantryFilter.EXPIRED -> status == ExpiryStatus.EXPIRED
                    PantryFilter.NO_COOK -> item.noCookReady
                    PantryFilter.LOW_STOCK -> item.isLowStock
                }
                matchesQuery && matchesCategory && matchesFilter
            }
            .let { list ->
                when (sortMode) {
                    PantrySort.FIFO -> list.sortedBy { it.expirationDate }
                    PantrySort.CALORIES -> list.sortedByDescending { it.totalCalories }
                    PantrySort.NAME -> list.sortedBy { it.name.lowercase() }
                    PantrySort.QUANTITY -> list.sortedBy { it.quantity }
                }
            }
    }

    val chipColors = FilterChipDefaults.filterChipColors(
        selectedContainerColor = ForestGreen,
        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Emergency Pantry",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "${uiState.metrics.totalFoodUnits} units • ${Formatters.formatCalories(uiState.metrics.totalCalories)} usable",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = "${filteredItems.size} items",
                    accent = FreshGreen
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search food, category, or shelf") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ForestGreen) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                    focusedBorderColor = ForestGreen
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PantryFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter.label) },
                        shape = RoundedCornerShape(12.dp),
                        colors = chipColors
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PantrySort.entries.forEach { sort ->
                    FilterChip(
                        selected = sortMode == sort,
                        onClick = { sortMode = sort },
                        label = { Text("Sort: ${sort.label}") },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = FreshGreenSoft,
                            selectedLabelColor = ForestGreen
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("All Groups") },
                    shape = RoundedCornerShape(12.dp),
                    colors = chipColors
                )
                FoodCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            selectedCategory = if (selectedCategory == cat) null else cat
                        },
                        label = { Text(cat.label) },
                        shape = RoundedCornerShape(12.dp),
                        colors = chipColors
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.Inventory2,
                title = "No matching food items",
                message = "Try adjusting your filters or add a new emergency food ration to start tracking.",
                actionLabel = "Add Food Item",
                onAction = onAddFood,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    FoodInventoryCard(
                        item = item,
                        warningWindowDays = warningDays,
                        onClick = { onEditFood(item) },
                        onToggleFavorite = { onToggleFavorite(item) },
                        onDecrement = { onAdjustQuantity(item, -1) },
                        onIncrement = { onAdjustQuantity(item, +1) }
                    )
                }
                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
private fun FoodInventoryCard(
    item: FoodItem,
    warningWindowDays: Int,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit
) {
    val status = item.expiryStatus(warningWindowDays = warningWindowDays)
    val days = item.daysUntilExpiry()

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
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                FoodCategoryIllustration(category = item.category, size = 56.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${item.category.label} • ${item.storageLocation.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            ExpiryBadge(
                                status = status,
                                text = Formatters.formatExpiryRelative(days)
                            )
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = if (item.isFavorite) "Remove favorite" else "Save favorite",
                                    tint = if (item.isFavorite) TerracottaAlert else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = Formatters.formatCalories(item.totalCalories),
                        accent = ForestGreen
                    )
                    if (item.noCookReady) {
                        StatusPill(
                            text = "No-Cook",
                            accent = FreshGreen
                        )
                    }
                    if (item.isLowStock) {
                        StatusPill(
                            text = "Low",
                            accent = StatusRotate
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = FreshGreenSoft
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onDecrement,
                            enabled = item.quantity > 0,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Remove,
                                contentDescription = "Consume one",
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = "${item.quantity}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        IconButton(
                            onClick = onIncrement,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Restock one",
                                tint = ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${item.unitLabel} • ${item.totalServings} servings",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Exp ${Formatters.formatDate(item.expirationDate)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
