package com.foodprep.readiness.domain.model

enum class FuelRequirement(val label: String) {
    NO_COOK("No-Cook"),
    COLD_SOAK("Cold Soak"),
    SINGLE_BURNER("Camp Stove / Burner"),
    BOIL_ONLY("Boil Water Only")
}

data class EmergencyRecipe(
    val id: String,
    val name: String,
    val summary: String,
    val fuel: FuelRequirement,
    val prepMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val waterLitersNeeded: Double,
    val requiredKeywords: List<String>,
    val ingredients: List<String>,
    val steps: List<String>
)

enum class ActivityLevel(val label: String, val kcalMultiplier: Double, val waterBonusLiters: Double) {
    RESTING("Shelter-in-Place (Low)", 0.9, 0.0),
    MODERATE("Active Household (Normal)", 1.0, 0.5),
    HIGH("Evacuation / Hard Work", 1.25, 1.5)
}

data class RationPlanSummary(
    val days: Int,
    val activityLevel: ActivityLevel,
    val dailyCaloriesNeeded: Long,
    val totalCaloriesNeeded: Long,
    val currentCaloriesAvailable: Long,
    val calorieDelta: Long,
    val dailyWaterLitersNeeded: Double,
    val totalWaterLitersNeeded: Double,
    val currentPotableLiters: Double,
    val waterDeltaLiters: Double,
    val targetProteinGramsPerDay: Int,
    val targetCarbsGramsPerDay: Int,
    val targetFatGramsPerDay: Int
)
