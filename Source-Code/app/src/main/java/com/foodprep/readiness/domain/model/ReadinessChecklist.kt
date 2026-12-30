package com.foodprep.readiness.domain.model

enum class ChecklistCategory(val label: String) {
    POWER_COOKING("Power & Cooking"),
    WATER_PURIFICATION("Water Purification"),
    FOOD_SAFETY("Food Safety & Storage"),
    FIRST_AID("First Aid & Hygiene"),
    GO_BAG("72-Hour Go-Bag")
}

data class ReadinessChecklistItem(
    val id: Long = 0L,
    val category: ChecklistCategory,
    val title: String,
    val detail: String = "",
    val isChecked: Boolean = false,
    val isEssential: Boolean = true
)
