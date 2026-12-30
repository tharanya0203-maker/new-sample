package com.foodprep.readiness.domain.usecase

import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.ReadinessMetrics
import com.foodprep.readiness.domain.model.WaterReserve
import java.time.LocalDate
import kotlin.math.roundToInt

class CalculateReadinessUseCase {

    operator fun invoke(
        foodItems: List<FoodItem>,
        waterReserves: List<WaterReserve>,
        checklistItems: List<ReadinessChecklistItem>,
        settings: HouseholdSettings,
        today: LocalDate = LocalDate.now()
    ): ReadinessMetrics {
        val activeFood = foodItems.filter { it.quantity > 0 }
        val nonExpiredFood = activeFood.filter { it.daysUntilExpiry(today) >= 0 }

        val totalCalories = nonExpiredFood.sumOf { it.totalCalories }
        val noCookCalories = nonExpiredFood.filter { it.noCookReady }.sumOf { it.totalCalories }
        val targetCalories = settings.dailyHouseholdCalories * settings.targetDays.coerceAtLeast(1)
        val foodDaysCovered = if (settings.dailyHouseholdCalories > 0L) {
            totalCalories.toDouble() / settings.dailyHouseholdCalories.toDouble()
        } else 0.0

        val potableWaterLiters = waterReserves
            .filter { it.potability == PotabilityStatus.POTABLE }
            .sumOf { it.liters }
        val sanitationWaterLiters = waterReserves
            .filter { it.potability != PotabilityStatus.POTABLE }
            .sumOf { it.liters }
        val effectiveWaterLiters = potableWaterLiters +
            waterReserves.filter { it.potability == PotabilityStatus.NEEDS_TREATMENT }.sumOf { it.liters } * 0.85

        val targetWaterLiters = settings.dailyHouseholdWaterLiters * settings.targetDays.coerceAtLeast(1)
        val waterDaysCovered = if (settings.dailyHouseholdWaterLiters > 0.0) {
            effectiveWaterLiters / settings.dailyHouseholdWaterLiters
        } else 0.0

        var expiredCount = 0
        var criticalCount = 0
        var rotateCount = 0
        var lowStockCount = 0
        activeFood.forEach { item ->
            when (item.expiryStatus(today, settings.expiryWarningDays)) {
                ExpiryStatus.EXPIRED -> expiredCount++
                ExpiryStatus.CRITICAL -> criticalCount++
                ExpiryStatus.ROTATE -> rotateCount++
                ExpiryStatus.FRESH -> Unit
            }
            if (item.isLowStock) lowStockCount++
        }

        val checkedItems = checklistItems.count { it.isChecked }
        val totalChecklistItems = checklistItems.size
        val waterRetreatmentDue = waterReserves.count { it.needsRetreatment(today) }

        val foodRatio = if (targetCalories > 0L) (totalCalories.toDouble() / targetCalories).coerceIn(0.0, 1.0) else 0.0
        val waterRatio = if (targetWaterLiters > 0.0) (effectiveWaterLiters / targetWaterLiters).coerceIn(0.0, 1.0) else 0.0
        val checklistRatio = if (totalChecklistItems > 0) checkedItems.toDouble() / totalChecklistItems else 0.0
        val freshnessRatio = if (activeFood.isEmpty()) {
            0.0
        } else {
            val penalty = (expiredCount * 1.0 + criticalCount * 0.6 + rotateCount * 0.25) / activeFood.size
            (1.0 - penalty).coerceIn(0.0, 1.0)
        }

        val foodScore = (foodRatio * 100.0).roundToInt()
        val waterScore = (waterRatio * 100.0).roundToInt()
        val checklistScore = (checklistRatio * 100.0).roundToInt()
        val freshnessScore = (freshnessRatio * 100.0).roundToInt()

        val overallScore = (
            foodRatio * 40.0 +
                waterRatio * 30.0 +
                checklistRatio * 20.0 +
                freshnessRatio * 10.0
            ).roundToInt().coerceIn(0, 100)

        val categoryCalories = nonExpiredFood
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.totalCalories } }

        return ReadinessMetrics(
            overallScore = overallScore,
            foodScore = foodScore,
            waterScore = waterScore,
            checklistScore = checklistScore,
            freshnessScore = freshnessScore,
            totalCalories = totalCalories,
            targetCalories = targetCalories,
            foodDaysCovered = foodDaysCovered,
            noCookCalories = noCookCalories,
            potableWaterLiters = potableWaterLiters,
            sanitationWaterLiters = sanitationWaterLiters,
            targetWaterLiters = targetWaterLiters,
            waterDaysCovered = waterDaysCovered,
            totalFoodItems = foodItems.size,
            totalFoodUnits = activeFood.sumOf { it.quantity },
            expiredCount = expiredCount,
            criticalExpiryCount = criticalCount,
            rotateSoonCount = rotateCount,
            lowStockCount = lowStockCount,
            checkedItems = checkedItems,
            totalChecklistItems = totalChecklistItems,
            waterRetreatmentDueCount = waterRetreatmentDue,
            categoryCalories = categoryCalories
        )
    }
}
