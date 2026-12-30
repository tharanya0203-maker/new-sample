package com.foodprep.readiness

import com.foodprep.readiness.domain.model.ActivityLevel
import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.EmergencyRecipe
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.FuelRequirement
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterContainerType
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.domain.usecase.CalculateReadinessUseCase
import com.foodprep.readiness.domain.usecase.ExpiryAlertUseCase
import com.foodprep.readiness.domain.usecase.RationPlannerUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReadinessUseCasesTest {

    private val today = LocalDate.of(2026, 6, 1)

    @Test
    fun calculateReadiness_handlesEmptyInventoryGracefully() {
        val metrics = CalculateReadinessUseCase()(
            foodItems = emptyList(),
            waterReserves = emptyList(),
            checklistItems = emptyList(),
            settings = HouseholdSettings(adults = 2, children = 0, targetDays = 7),
            today = today
        )

        assertEquals(0, metrics.overallScore)
        assertEquals(0L, metrics.totalCalories)
        assertEquals(0.0, metrics.waterDaysCovered, 0.001)
        assertEquals("Needs Attention", metrics.readinessTier)
    }

    @Test
    fun calculateReadiness_excludesExpiredFoodFromUsableCalories() {
        val settings = HouseholdSettings(adults = 1, children = 0, adultDailyCalories = 2000, targetDays = 2)
        val food = listOf(
            FoodItem(
                id = 1,
                name = "Fresh Beans",
                category = FoodCategory.CANNED,
                quantity = 2,
                unitLabel = "can",
                caloriesPerUnit = 1000,
                expirationDate = today.plusDays(60),
                storageLocation = StorageLocation.MAIN_PANTRY,
                noCookReady = true
            ),
            FoodItem(
                id = 2,
                name = "Expired Oil",
                category = FoodCategory.FATS_OILS,
                quantity = 1,
                unitLabel = "bottle",
                caloriesPerUnit = 5000,
                expirationDate = today.minusDays(3),
                storageLocation = StorageLocation.MAIN_PANTRY,
                noCookReady = true
            )
        )
        val water = listOf(
            WaterReserve(
                id = 1,
                label = "Jug",
                containerType = WaterContainerType.JUG_5_GAL,
                liters = 10.0,
                potability = PotabilityStatus.POTABLE,
                storageLocation = StorageLocation.BASEMENT,
                lastTreatedDate = today
            )
        )
        val checklist = listOf(
            ReadinessChecklistItem(
                id = 1,
                category = ChecklistCategory.GO_BAG,
                title = "Can opener",
                isChecked = true
            )
        )

        val metrics = CalculateReadinessUseCase()(food, water, checklist, settings, today)

        assertEquals(2000L, metrics.totalCalories)
        assertEquals(1.0, metrics.foodDaysCovered, 0.001)
        assertEquals(1, metrics.expiredCount)
        assertEquals(50, metrics.foodScore)
        assertEquals(100, metrics.waterScore)
        assertEquals(100, metrics.checklistScore)
    }

    @Test
    fun expiryAlerts_groupsAndSortsPriorityQueueFifo() {
        val items = listOf(
            FoodItem(1, "Fresh Rice", FoodCategory.GRAINS, 1, "bag", 1, 1000, expirationDate = today.plusDays(120), storageLocation = StorageLocation.BASEMENT),
            FoodItem(2, "Rotate Oats", FoodCategory.GRAINS, 1, "bag", 1, 1000, expirationDate = today.plusDays(20), storageLocation = StorageLocation.MAIN_PANTRY),
            FoodItem(3, "Critical Tuna", FoodCategory.PROTEIN, 1, "can", 1, 300, expirationDate = today.plusDays(4), storageLocation = StorageLocation.MAIN_PANTRY),
            FoodItem(4, "Expired Sauce", FoodCategory.CANNED, 1, "jar", 1, 200, expirationDate = today.minusDays(2), storageLocation = StorageLocation.MAIN_PANTRY)
        )

        val group = ExpiryAlertUseCase()(items, warningWindowDays = 30, today = today)

        assertEquals(listOf("Expired Sauce"), group.expired.map { it.name })
        assertEquals(listOf("Critical Tuna"), group.critical.map { it.name })
        assertEquals(listOf("Rotate Oats"), group.rotateSoon.map { it.name })
        assertEquals(listOf("Fresh Rice"), group.fresh.map { it.name })
        assertEquals(3, group.totalUrgentCount)
    }

    @Test
    fun rationPlanner_computesMacroTargetsAndRecipeMatching() {
        val settings = HouseholdSettings(adults = 2, children = 0, adultDailyCalories = 2000, targetDays = 7)
        val food = listOf(
            FoodItem(1, "Canned Black Beans", FoodCategory.CANNED, 4, "can", 1, 400, expirationDate = today.plusMonths(6), storageLocation = StorageLocation.MAIN_PANTRY),
            FoodItem(2, "White Rice", FoodCategory.GRAINS, 2, "bag", 1, 4000, expirationDate = today.plusMonths(12), storageLocation = StorageLocation.BASEMENT)
        )
        val water = listOf(
            WaterReserve(1, "Main Jug", WaterContainerType.JUG_5_GAL, 20.0, PotabilityStatus.POTABLE, StorageLocation.BASEMENT, today)
        )
        val planner = RationPlannerUseCase()
        val summary = planner.buildSummary(
            days = 3,
            activityLevel = ActivityLevel.HIGH,
            settings = settings,
            foodItems = food,
            waterReserves = water,
            today = today
        )

        assertEquals(5000L, summary.dailyCaloriesNeeded)
        assertEquals(15000L, summary.totalCaloriesNeeded)
        assertEquals(9600L, summary.currentCaloriesAvailable)
        assertEquals(-5400L, summary.calorieDelta)

        val recipes = listOf(
            EmergencyRecipe(
                id = "r1",
                name = "Rice & Beans",
                summary = "Complete meal",
                fuel = FuelRequirement.SINGLE_BURNER,
                prepMinutes = 20,
                servings = 2,
                caloriesPerServing = 500,
                waterLitersNeeded = 0.5,
                requiredKeywords = listOf("rice", "black beans"),
                ingredients = emptyList(),
                steps = emptyList()
            ),
            EmergencyRecipe(
                id = "r2",
                name = "Tuna Stack",
                summary = "No cook",
                fuel = FuelRequirement.NO_COOK,
                prepMinutes = 5,
                servings = 1,
                caloriesPerServing = 300,
                waterLitersNeeded = 0.0,
                requiredKeywords = listOf("tuna", "crackers"),
                ingredients = emptyList(),
                steps = emptyList()
            )
        )

        val matches = planner.matchRecipes(recipes, food, today)
        assertEquals("r1", matches.first().recipe.id)
        assertTrue(matches.first().canMakeNow)
        assertFalse(matches.last().canMakeNow)
    }
}
