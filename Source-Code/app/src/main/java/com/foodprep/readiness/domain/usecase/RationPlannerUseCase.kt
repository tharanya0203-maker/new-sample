package com.foodprep.readiness.domain.usecase

import com.foodprep.readiness.domain.model.ActivityLevel
import com.foodprep.readiness.domain.model.EmergencyRecipe
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.RationPlanSummary
import com.foodprep.readiness.domain.model.WaterReserve
import java.time.LocalDate
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class RecipeMatch(
    val recipe: EmergencyRecipe,
    val matchedKeywords: List<String>,
    val missingKeywords: List<String>
) {
    val readinessPercent: Int
        get() = if (recipe.requiredKeywords.isEmpty()) 100
        else ((matchedKeywords.size.toDouble() / recipe.requiredKeywords.size) * 100.0).roundToInt()

    val canMakeNow: Boolean
        get() = missingKeywords.isEmpty()
}

class RationPlannerUseCase {

    fun buildSummary(
        days: Int,
        activityLevel: ActivityLevel,
        settings: HouseholdSettings,
        foodItems: List<FoodItem>,
        waterReserves: List<WaterReserve>,
        today: LocalDate = LocalDate.now()
    ): RationPlanSummary {
        val safeDays = days.coerceAtLeast(1)
        val dailyCaloriesNeeded = (settings.dailyHouseholdCalories * activityLevel.kcalMultiplier)
            .roundToLong()
        val totalCaloriesNeeded = dailyCaloriesNeeded * safeDays

        val currentCaloriesAvailable = foodItems
            .filter { it.quantity > 0 && it.daysUntilExpiry(today) >= 0 }
            .sumOf { it.totalCalories }

        val dailyWaterLitersNeeded =
            settings.dailyHouseholdWaterLiters + (settings.totalPeople * activityLevel.waterBonusLiters)
        val totalWaterLitersNeeded = dailyWaterLitersNeeded * safeDays

        val currentPotableLiters = waterReserves
            .filter { it.potability == PotabilityStatus.POTABLE }
            .sumOf { it.liters }

        // Balanced emergency macronutrient split: 50% carbs, 20% protein, 30% fat
        val targetCarbs = ((dailyCaloriesNeeded * 0.50) / 4.0).roundToInt()
        val targetProtein = ((dailyCaloriesNeeded * 0.20) / 4.0).roundToInt()
        val targetFat = ((dailyCaloriesNeeded * 0.30) / 9.0).roundToInt()

        return RationPlanSummary(
            days = safeDays,
            activityLevel = activityLevel,
            dailyCaloriesNeeded = dailyCaloriesNeeded,
            totalCaloriesNeeded = totalCaloriesNeeded,
            currentCaloriesAvailable = currentCaloriesAvailable,
            calorieDelta = currentCaloriesAvailable - totalCaloriesNeeded,
            dailyWaterLitersNeeded = dailyWaterLitersNeeded,
            totalWaterLitersNeeded = totalWaterLitersNeeded,
            currentPotableLiters = currentPotableLiters,
            waterDeltaLiters = currentPotableLiters - totalWaterLitersNeeded,
            targetProteinGramsPerDay = targetProtein,
            targetCarbsGramsPerDay = targetCarbs,
            targetFatGramsPerDay = targetFat
        )
    }

    fun matchRecipes(
        recipes: List<EmergencyRecipe>,
        foodItems: List<FoodItem>,
        today: LocalDate = LocalDate.now()
    ): List<RecipeMatch> {
        val availableNames = foodItems
            .filter { it.quantity > 0 && it.daysUntilExpiry(today) >= 0 }
            .map { it.name.lowercase() + " " + it.category.label.lowercase() }

        return recipes.map { recipe ->
            val matched = mutableListOf<String>()
            val missing = mutableListOf<String>()
            recipe.requiredKeywords.forEach { keyword ->
                val target = keyword.lowercase()
                if (availableNames.any { it.contains(target) }) {
                    matched.add(keyword)
                } else {
                    missing.add(keyword)
                }
            }
            RecipeMatch(
                recipe = recipe,
                matchedKeywords = matched,
                missingKeywords = missing
            )
        }.sortedByDescending { it.readinessPercent }
    }
}
