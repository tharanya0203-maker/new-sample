package com.foodprep.readiness.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.foodprep.readiness.data.local.SeedData
import com.foodprep.readiness.di.AppContainer
import com.foodprep.readiness.domain.model.ActivityLevel
import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.PreparationGuide
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.ReadinessMetrics
import com.foodprep.readiness.domain.model.RotationLogEntry
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.domain.usecase.ExpiryAlertGroup
import com.foodprep.readiness.domain.usecase.RecipeMatch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FoodPrepUiState(
    val settings: HouseholdSettings = HouseholdSettings(),
    val foodItems: List<FoodItem> = emptyList(),
    val waterReserves: List<WaterReserve> = emptyList(),
    val checklistItems: List<ReadinessChecklistItem> = emptyList(),
    val rotationLogs: List<RotationLogEntry> = emptyList(),
    val metrics: ReadinessMetrics = ReadinessMetrics(
        overallScore = 0,
        foodScore = 0,
        waterScore = 0,
        checklistScore = 0,
        freshnessScore = 0,
        totalCalories = 0L,
        targetCalories = 0L,
        foodDaysCovered = 0.0,
        noCookCalories = 0L,
        potableWaterLiters = 0.0,
        sanitationWaterLiters = 0.0,
        targetWaterLiters = 0.0,
        waterDaysCovered = 0.0,
        totalFoodItems = 0,
        totalFoodUnits = 0,
        expiredCount = 0,
        criticalExpiryCount = 0,
        rotateSoonCount = 0,
        lowStockCount = 0,
        checkedItems = 0,
        totalChecklistItems = 0,
        waterRetreatmentDueCount = 0,
        categoryCalories = emptyMap()
    ),
    val expiryAlerts: ExpiryAlertGroup = ExpiryAlertGroup(
        expired = emptyList(),
        critical = emptyList(),
        rotateSoon = emptyList(),
        fresh = emptyList()
    ),
    val recipeMatches: List<RecipeMatch> = emptyList(),
    val preparationGuides: List<PreparationGuide> = SeedData.preparationGuides,
    val isLoaded: Boolean = false
)

enum class PantryFilterPreset {
    ALL, URGENT, EXPIRED, NO_COOK, LOW_STOCK, FAVORITES
}

data class PantryFilterRequest(
    val preset: PantryFilterPreset = PantryFilterPreset.ALL,
    val category: FoodCategory? = null,
    val nonce: Long = System.currentTimeMillis()
)

class FoodPrepViewModel(
    private val container: AppContainer
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage

    private val _pantryFilterRequest = MutableStateFlow<PantryFilterRequest?>(null)
    val pantryFilterRequest: StateFlow<PantryFilterRequest?> = _pantryFilterRequest

    val uiState: StateFlow<FoodPrepUiState> = combine(
        container.settingsRepository.settings,
        container.foodPrepRepository.foodItems,
        container.foodPrepRepository.waterReserves,
        container.foodPrepRepository.checklistItems,
        container.foodPrepRepository.rotationLogs
    ) { settings, food, water, checklist, logs ->
        val metrics = container.calculateReadinessUseCase(food, water, checklist, settings)
        val expiryAlerts = container.expiryAlertUseCase(food, settings.expiryWarningDays)
        val recipeMatches = container.rationPlannerUseCase.matchRecipes(
            SeedData.emergencyRecipes,
            food
        )
        FoodPrepUiState(
            settings = settings,
            foodItems = food,
            waterReserves = water,
            checklistItems = checklist,
            rotationLogs = logs,
            metrics = metrics,
            expiryAlerts = expiryAlerts,
            recipeMatches = recipeMatches,
            preparationGuides = SeedData.preparationGuides,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FoodPrepUiState()
    )

    fun saveFoodItem(item: FoodItem) {
        viewModelScope.launch {
            val isNew = item.id <= 0L
            container.foodPrepRepository.upsertFoodItem(item)
            _snackbarMessage.value = if (isNew) "Added ${item.name}" else "Updated ${item.name}"
        }
    }

    fun adjustFoodQuantity(item: FoodItem, delta: Int) {
        viewModelScope.launch {
            container.foodPrepRepository.adjustFoodQuantity(item.id, delta)
            if (delta < 0) {
                _snackbarMessage.value = "Rotated 1 ${item.unitLabel} of ${item.name}"
            }
        }
    }

    fun toggleFoodFavorite(item: FoodItem) {
        viewModelScope.launch {
            val next = !item.isFavorite
            container.foodPrepRepository.toggleFoodFavorite(item.id, next)
            _snackbarMessage.value = if (next) {
                "Saved ${item.name} to Favorites"
            } else {
                "Removed ${item.name} from Favorites"
            }
        }
    }

    fun requestPantryFilter(
        preset: PantryFilterPreset = PantryFilterPreset.ALL,
        category: FoodCategory? = null
    ) {
        _pantryFilterRequest.value = PantryFilterRequest(
            preset = preset,
            category = category,
            nonce = System.nanoTime()
        )
    }

    fun consumePantryFilterRequest() {
        _pantryFilterRequest.value = null
    }

    fun deleteFoodItem(id: Long, label: String) {
        viewModelScope.launch {
            container.foodPrepRepository.deleteFoodItem(id)
            _snackbarMessage.value = "Removed $label"
        }
    }

    fun saveWaterReserve(reserve: WaterReserve) {
        viewModelScope.launch {
            val isNew = reserve.id <= 0L
            container.foodPrepRepository.upsertWaterReserve(reserve)
            _snackbarMessage.value = if (isNew) "Added ${reserve.label}" else "Updated ${reserve.label}"
        }
    }

    fun markWaterTreated(reserve: WaterReserve) {
        viewModelScope.launch {
            container.foodPrepRepository.markWaterTreatedToday(reserve.id)
            _snackbarMessage.value = "${reserve.label} marked treated today"
        }
    }

    fun deleteWaterReserve(id: Long, label: String) {
        viewModelScope.launch {
            container.foodPrepRepository.deleteWaterReserve(id)
            _snackbarMessage.value = "Removed $label"
        }
    }

    fun toggleChecklist(item: ReadinessChecklistItem) {
        viewModelScope.launch {
            container.foodPrepRepository.toggleChecklistItem(item.id, !item.isChecked)
        }
    }

    fun addChecklistItem(category: ChecklistCategory, title: String, detail: String) {
        viewModelScope.launch {
            container.foodPrepRepository.addChecklistItem(category, title, detail)
            _snackbarMessage.value = "Added checklist item"
        }
    }

    fun deleteChecklistItem(item: ReadinessChecklistItem) {
        viewModelScope.launch {
            container.foodPrepRepository.deleteChecklistItem(item.id)
            _snackbarMessage.value = "Removed \"${item.title}\""
        }
    }

    fun updateSettings(transform: (HouseholdSettings) -> HouseholdSettings) {
        viewModelScope.launch {
            container.settingsRepository.updateSettings(transform)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            container.foodPrepRepository.clearRotationLogs()
            _snackbarMessage.value = "Rotation log cleared"
        }
    }

    fun resetStarterData() {
        viewModelScope.launch {
            container.foodPrepRepository.resetStarterData()
            _snackbarMessage.value = "Starter emergency catalog restored"
        }
    }

    fun calculateRationPlan(days: Int, activityLevel: ActivityLevel) =
        container.rationPlannerUseCase.buildSummary(
            days = days,
            activityLevel = activityLevel,
            settings = uiState.value.settings,
            foodItems = uiState.value.foodItems,
            waterReserves = uiState.value.waterReserves
        )

    fun sendExpiryNotification(): Boolean {
        val state = uiState.value
        val sent = container.notificationHelper.sendRotationSummary(
            items = state.foodItems,
            warningDays = state.settings.expiryWarningDays
        )
        _snackbarMessage.value = if (sent) {
            "Rotation summary notification sent"
        } else {
            "Enable notifications to receive expiry alerts"
        }
        return sent
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FoodPrepViewModel(container) as T
        }
    }
}
