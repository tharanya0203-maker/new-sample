package com.foodprep.readiness.domain.usecase

import com.foodprep.readiness.domain.model.ExpiryStatus
import com.foodprep.readiness.domain.model.FoodItem
import java.time.LocalDate

data class ExpiryAlertGroup(
    val expired: List<FoodItem>,
    val critical: List<FoodItem>,
    val rotateSoon: List<FoodItem>,
    val fresh: List<FoodItem>
) {
    val priorityQueue: List<FoodItem>
        get() = expired + critical + rotateSoon

    val totalUrgentCount: Int
        get() = expired.size + critical.size + rotateSoon.size
}

class ExpiryAlertUseCase {

    operator fun invoke(
        items: List<FoodItem>,
        warningWindowDays: Int = 30,
        today: LocalDate = LocalDate.now()
    ): ExpiryAlertGroup {
        val sorted = items
            .filter { it.quantity > 0 }
            .sortedBy { it.expirationDate }

        val grouped = sorted.groupBy { it.expiryStatus(today, warningWindowDays) }
        return ExpiryAlertGroup(
            expired = grouped[ExpiryStatus.EXPIRED].orEmpty(),
            critical = grouped[ExpiryStatus.CRITICAL].orEmpty(),
            rotateSoon = grouped[ExpiryStatus.ROTATE].orEmpty(),
            fresh = grouped[ExpiryStatus.FRESH].orEmpty()
        )
    }
}
