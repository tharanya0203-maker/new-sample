package com.foodprep.readiness.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class WaterContainerType(val label: String) {
    BOTTLED_CASE("Bottled Case"),
    JUG_5_GAL("5-Gal / 20L Jug"),
    DRUM_55_GAL("Storage Drum"),
    COLLAPSIBLE("Collapsible Tank"),
    RAIN_RESERVE("Filtered Reserve"),
    EMERGENCY_POUCH("Emergency Pouches")
}

enum class PotabilityStatus(val label: String) {
    POTABLE("Ready to Drink"),
    NEEDS_TREATMENT("Needs Treatment"),
    SANITATION_ONLY("Sanitation Only")
}

data class WaterReserve(
    val id: Long = 0L,
    val label: String,
    val containerType: WaterContainerType,
    val liters: Double,
    val potability: PotabilityStatus,
    val storageLocation: StorageLocation,
    val lastTreatedDate: LocalDate,
    val treatmentCycleDays: Int = 180,
    val notes: String = ""
) {
    fun daysSinceTreatment(today: LocalDate = LocalDate.now()): Long =
        ChronoUnit.DAYS.between(lastTreatedDate, today).coerceAtLeast(0L)

    fun daysUntilRetreatment(today: LocalDate = LocalDate.now()): Long =
        treatmentCycleDays.toLong() - daysSinceTreatment(today)

    fun needsRetreatment(today: LocalDate = LocalDate.now()): Boolean =
        daysUntilRetreatment(today) <= 0
}
