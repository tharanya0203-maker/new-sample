package com.foodprep.readiness.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foodprep.readiness.di.AppContainer
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PreparationGuide
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.ui.components.FoodItemSheet
import com.foodprep.readiness.ui.components.PreparationGuideSheet
import com.foodprep.readiness.ui.components.WaterReserveSheet
import com.foodprep.readiness.ui.navigation.FoodPrepDestination
import com.foodprep.readiness.ui.screens.checklist.ChecklistScreen
import com.foodprep.readiness.ui.screens.dashboard.DashboardScreen
import com.foodprep.readiness.ui.screens.pantry.PantryScreen
import com.foodprep.readiness.ui.screens.plans.PlansScreen
import com.foodprep.readiness.ui.screens.settings.SettingsScreen
import com.foodprep.readiness.ui.screens.water.WaterScreen
import com.foodprep.readiness.ui.theme.CrispWhite
import com.foodprep.readiness.ui.theme.ForestGreen
import com.foodprep.readiness.ui.theme.FreshGreenSoft

@Composable
fun FoodPrepApp(container: AppContainer) {
    val vm: FoodPrepViewModel = viewModel(factory = FoodPrepViewModel.Factory(container))
    val uiState by vm.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()
    val pantryFilterRequest by vm.pantryFilterRequest.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: FoodPrepDestination.DASHBOARD.route

    val snackbarHostState = remember { SnackbarHostState() }

    var showFoodSheet by remember { mutableStateOf(false) }
    var editingFood by remember { mutableStateOf<FoodItem?>(null) }

    var showWaterSheet by remember { mutableStateOf(false) }
    var editingWater by remember { mutableStateOf<WaterReserve?>(null) }

    var activeGuide by remember { mutableStateOf<PreparationGuide?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) vm.sendExpiryNotification()
    }

    val triggerAlert: () -> Unit = {
        if (container.notificationHelper.hasNotificationPermission()) {
            vm.sendExpiryNotification()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            vm.sendExpiryNotification()
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.consumeSnackbar()
    }

    val navigateToTopLevel: (FoodPrepDestination) -> Unit = { dest ->
        navController.navigate(dest.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute != FoodPrepDestination.SETTINGS.route
    val showFab = currentRoute == FoodPrepDestination.PANTRY.route ||
        currentRoute == FoodPrepDestination.WATER.route

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                FloatingPillNavigationBar(
                    currentRoute = currentRoute,
                    onSelect = navigateToTopLevel
                )
            }
        },
        floatingActionButton = {
            AnimatedVisibility(
                visible = showFab,
                enter = scaleIn(tween(220)) + fadeIn(tween(220)),
                exit = scaleOut(tween(180)) + fadeOut(tween(180))
            ) {
                FloatingActionButton(
                    onClick = {
                        if (currentRoute == FoodPrepDestination.WATER.route) {
                            editingWater = null
                            showWaterSheet = true
                        } else {
                            editingFood = null
                            showFoodSheet = true
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = if (currentRoute == FoodPrepDestination.WATER.route) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        ForestGreen
                    },
                    contentColor = CrispWhite
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = if (currentRoute == FoodPrepDestination.WATER.route) {
                            "Add water reserve"
                        } else {
                            "Add food item"
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        if (!uiState.isLoaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ForestGreen)
            }
        } else {
            NavHost(
                navController = navController,
                startDestination = FoodPrepDestination.DASHBOARD.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 14 }
                },
                exitTransition = {
                    fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 18 }
                },
                popEnterTransition = {
                    fadeIn(tween(260)) + slideInHorizontally(tween(260)) { -it / 14 }
                },
                popExitTransition = {
                    fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 18 }
                }
            ) {
                composable(FoodPrepDestination.DASHBOARD.route) {
                    DashboardScreen(
                        uiState = uiState,
                        onAddFood = {
                            editingFood = null
                            showFoodSheet = true
                        },
                        onAddWater = {
                            editingWater = null
                            showWaterSheet = true
                        },
                        onOpenPantry = {
                            vm.requestPantryFilter(PantryFilterPreset.ALL, null)
                            navigateToTopLevel(FoodPrepDestination.PANTRY)
                        },
                        onOpenPantryCategory = { category ->
                            vm.requestPantryFilter(PantryFilterPreset.ALL, category)
                            navigateToTopLevel(FoodPrepDestination.PANTRY)
                        },
                        onOpenPantryUrgent = {
                            vm.requestPantryFilter(PantryFilterPreset.URGENT, null)
                            navigateToTopLevel(FoodPrepDestination.PANTRY)
                        },
                        onOpenPantryFavorites = {
                            vm.requestPantryFilter(PantryFilterPreset.FAVORITES, null)
                            navigateToTopLevel(FoodPrepDestination.PANTRY)
                        },
                        onOpenWater = { navigateToTopLevel(FoodPrepDestination.WATER) },
                        onOpenPlans = { navigateToTopLevel(FoodPrepDestination.PLANS) },
                        onOpenChecklist = { navigateToTopLevel(FoodPrepDestination.CHECKLIST) },
                        onOpenSettings = { navController.navigate(FoodPrepDestination.SETTINGS.route) },
                        onEditFood = { item ->
                            editingFood = item
                            showFoodSheet = true
                        },
                        onToggleFavorite = { item -> vm.toggleFoodFavorite(item) },
                        onRotateFood = { item -> vm.adjustFoodQuantity(item, -1) },
                        onOpenGuide = { guide -> activeGuide = guide },
                        onSendAlert = triggerAlert
                    )
                }
                composable(FoodPrepDestination.PANTRY.route) {
                    PantryScreen(
                        uiState = uiState,
                        filterRequest = pantryFilterRequest,
                        onConsumeFilterRequest = { vm.consumePantryFilterRequest() },
                        onAddFood = {
                            editingFood = null
                            showFoodSheet = true
                        },
                        onEditFood = { item ->
                            editingFood = item
                            showFoodSheet = true
                        },
                        onToggleFavorite = { item -> vm.toggleFoodFavorite(item) },
                        onAdjustQuantity = { item, delta -> vm.adjustFoodQuantity(item, delta) }
                    )
                }
                composable(FoodPrepDestination.WATER.route) {
                    WaterScreen(
                        uiState = uiState,
                        onAddWater = {
                            editingWater = null
                            showWaterSheet = true
                        },
                        onEditWater = { reserve ->
                            editingWater = reserve
                            showWaterSheet = true
                        },
                        onMarkTreated = { reserve -> vm.markWaterTreated(reserve) }
                    )
                }
                composable(FoodPrepDestination.PLANS.route) {
                    PlansScreen(
                        uiState = uiState,
                        calculatePlan = { days, activity -> vm.calculateRationPlan(days, activity) }
                    )
                }
                composable(FoodPrepDestination.CHECKLIST.route) {
                    ChecklistScreen(
                        uiState = uiState,
                        onToggleItem = { vm.toggleChecklist(it) },
                        onAddItem = { cat, title, detail -> vm.addChecklistItem(cat, title, detail) },
                        onDeleteItem = { vm.deleteChecklistItem(it) }
                    )
                }
                composable(FoodPrepDestination.SETTINGS.route) {
                    SettingsScreen(
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onUpdateSettings = { vm.updateSettings(it) },
                        onSendTestAlert = triggerAlert,
                        onClearLogs = { vm.clearLogs() },
                        onResetStarterData = { vm.resetStarterData() }
                    )
                }
            }
        }
    }

    if (showFoodSheet) {
        FoodItemSheet(
            existing = editingFood,
            onDismiss = { showFoodSheet = false },
            onSave = { item ->
                vm.saveFoodItem(item)
                showFoodSheet = false
            },
            onDelete = editingFood?.let { target ->
                { id ->
                    vm.deleteFoodItem(id, target.name)
                    showFoodSheet = false
                }
            }
        )
    }

    if (showWaterSheet) {
        WaterReserveSheet(
            existing = editingWater,
            onDismiss = { showWaterSheet = false },
            onSave = { reserve ->
                vm.saveWaterReserve(reserve)
                showWaterSheet = false
            },
            onDelete = editingWater?.let { target ->
                { id ->
                    vm.deleteWaterReserve(id, target.label)
                    showWaterSheet = false
                }
            }
        )
    }

    activeGuide?.let { guide ->
        PreparationGuideSheet(
            guide = guide,
            onDismiss = { activeGuide = null },
            onNavigateTarget = { route ->
                activeGuide = null
                val dest = FoodPrepDestination.entries.firstOrNull { it.route == route }
                if (dest != null) {
                    navigateToTopLevel(dest)
                }
            }
        )
    }
}

@Composable
private fun FloatingPillNavigationBar(
    currentRoute: String,
    onSelect: (FoodPrepDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = ForestGreen.copy(alpha = 0.16f),
                    spotColor = ForestGreen.copy(alpha = 0.18f)
                ),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                FoodPrepDestination.topLevelDestinations.forEach { dest ->
                    val selected = currentRoute == dest.route
                    val interactionSource = remember { MutableInteractionSource() }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) FreshGreenSoft else Color.Transparent)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(dest) }
                            )
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = dest.icon,
                            contentDescription = dest.label,
                            tint = if (selected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = dest.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) ForestGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
