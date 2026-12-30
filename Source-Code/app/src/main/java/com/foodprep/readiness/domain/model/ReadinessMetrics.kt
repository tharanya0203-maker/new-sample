package com.foodprep.readiness.domain.model

data class ReadinessMetrics(
    val overallScore: Int,
    val foodScore: Int,
    val waterScore: Int,
    val checklistScore: Int,
    val freshnessScore: Int,
    val totalCalories: Long,
    val targetCalories: Long,
    val foodDaysCovered: Double,
    val noCookCalories: Long,
    val potableWaterLiters: Double,
    val sanitationWaterLiters: Double,
    val targetWaterLiters: Double,
    val waterDaysCovered: Double,
    val totalFoodItems: Int,
    val totalFoodUnits: Int,
    val expiredCount: Int,
    val criticalExpiryCount: Int,
    val rotateSoonCount: Int,
    val lowStockCount: Int,
    val checkedItems: Int,
    val totalChecklistItems: Int,
    val waterRetreatmentDueCount: Int,
    val categoryCalories: Map<FoodCategory, Long>
) {
    val readinessTier: String
        get() = when {
            overallScore >= 85 -> "Field Ready"
            overallScore >= 65 -> "Solid Foundation"
            overallScore >= 40 -> "In Progress"
            else -> "Needs Attention"
        }

    val urgentExpiryCount: Int
        get() = expiredCount + criticalExpiryCount + rotateSoonCount
}
