package com.foodprep.readiness.domain.model

enum class UnitSystem(val label: String) {
    METRIC("Metric (L / kg)"),
    IMPERIAL("Imperial (Gal / lb)")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class HouseholdSettings(
    val adults: Int = 2,
    val children: Int = 1,
    val pets: Int = 0,
    val targetDays: Int = 14,
    val adultDailyCalories: Int = 2100,
    val childDailyCalories: Int = 1500,
    val litersPerPersonPerDay: Double = 3.8,
    val litersPerPetPerDay: Double = 1.0,
    val expiryWarningDays: Int = 30,
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val themeMode: ThemeMode = ThemeMode.SYSTEM
) {
    val totalPeople: Int
        get() = (adults + children).coerceAtLeast(1)

    val dailyHouseholdCalories: Long
        get() = (adults.coerceAtLeast(0).toLong() * adultDailyCalories.toLong() +
            children.coerceAtLeast(0).toLong() * childDailyCalories.toLong())
            .coerceAtLeast(1200L)

    val dailyHouseholdWaterLiters: Double
        get() = (totalPeople * litersPerPersonPerDay + pets.coerceAtLeast(0) * litersPerPetPerDay)
            .coerceAtLeast(1.0)
}
