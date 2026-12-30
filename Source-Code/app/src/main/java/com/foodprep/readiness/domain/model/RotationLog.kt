package com.foodprep.readiness.domain.model

import java.time.Instant

enum class RotationAction(val label: String) {
    ADDED("Added"),
    RESTOCKED("Restocked"),
    CONSUMED("Rotated Out"),
    UPDATED("Updated"),
    REMOVED("Removed"),
    WATER_TREATED("Water Treated"),
    WATER_ADDED("Water Added")
}

data class RotationLogEntry(
    val id: Long = 0L,
    val itemName: String,
    val action: RotationAction,
    val deltaDescription: String,
    val timestamp: Instant = Instant.now()
)
