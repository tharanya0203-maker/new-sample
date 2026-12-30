package com.foodprep.readiness.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class FoodCategory(val label: String) {
    GRAINS("Grains & Pasta"),
    PROTEIN("Protein & Meat"),
    CANNED("Canned Goods"),
    FREEZE_DRIED("Freeze-Dried"),
    FATS_OILS("Fats & Oils"),
    PRODUCE("Fruits & Veg"),
    DAIRY("Dairy & Powder"),
    SNACKS("Energy & Snacks"),
    ESSENTIALS("Salt & Spices")
}

enum class StorageLocation(val label: String) {
    MAIN_PANTRY("Main Pantry"),
    BASEMENT("Basement / Cellar"),
    GO_BAG("72-Hour Go-Bag"),
    CAR_KIT("Vehicle Kit"),
    COOL_SHELF("Cool Dark Shelf")
}

enum class ExpiryStatus(val label: String) {
    EXPIRED("Expired"),
    CRITICAL("Expires Soon"),
    ROTATE("Rotate Soon"),
    FRESH("Fresh")
}

data class FoodItem(
    val id: Long = 0L,
    val name: String,
    val category: FoodCategory,
    val quantity: Int,
    val unitLabel: String,
    val minStock: Int = 2,
    val caloriesPerUnit: Int,
    val servingsPerUnit: Int = 1,
    val proteinGramsPerUnit: Int = 0,
    val carbsGramsPerUnit: Int = 0,
    val fatGramsPerUnit: Int = 0,
    val expirationDate: LocalDate,
    val storageLocation: StorageLocation,
    val noCookReady: Boolean = false,
    val isFavorite: Boolean = false,
    val notes: String = ""
) {
    val totalCalories: Long
        get() = quantity.toLong() * caloriesPerUnit.toLong()

    val totalServings: Int
        get() = quantity * servingsPerUnit

    val isLowStock: Boolean
        get() = quantity <= minStock

    fun daysUntilExpiry(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(today, expirationDate)

    fun expiryStatus(
        today: LocalDate = LocalDate.now(),
        warningWindowDays: Int = 30
    ): ExpiryStatus {
        val days = daysUntilExpiry(today)
        return when {
            days < 0 -> ExpiryStatus.EXPIRED
            days <= 7 -> ExpiryStatus.CRITICAL
            days <= warningWindowDays -> ExpiryStatus.ROTATE
            else -> ExpiryStatus.FRESH
        }
    }
}
