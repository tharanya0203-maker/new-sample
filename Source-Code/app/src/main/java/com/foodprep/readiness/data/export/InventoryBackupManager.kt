package com.foodprep.readiness.data.export

import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.WaterReserve
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

object InventoryBackupManager {

    fun exportToJson(
        settings: HouseholdSettings,
        foodItems: List<FoodItem>,
        waterReserves: List<WaterReserve>,
        checklistItems: List<ReadinessChecklistItem>
    ): String {
        val root = JSONObject()
        root.put("app", "FoodPrep")
        root.put("schemaVersion", 1)
        root.put("exportedAt", Instant.now().toString())

        val settingsJson = JSONObject().apply {
            put("adults", settings.adults)
            put("children", settings.children)
            put("pets", settings.pets)
            put("targetDays", settings.targetDays)
            put("adultDailyCalories", settings.adultDailyCalories)
            put("childDailyCalories", settings.childDailyCalories)
            put("litersPerPersonPerDay", settings.litersPerPersonPerDay)
            put("expiryWarningDays", settings.expiryWarningDays)
            put("unitSystem", settings.unitSystem.name)
        }
        root.put("household", settingsJson)

        val foodArr = JSONArray()
        foodItems.forEach { item ->
            foodArr.put(
                JSONObject().apply {
                    put("name", item.name)
                    put("category", item.category.name)
                    put("quantity", item.quantity)
                    put("unitLabel", item.unitLabel)
                    put("caloriesPerUnit", item.caloriesPerUnit)
                    put("servingsPerUnit", item.servingsPerUnit)
                    put("expirationDate", item.expirationDate.toString())
                    put("storageLocation", item.storageLocation.name)
                    put("noCookReady", item.noCookReady)
                    put("notes", item.notes)
                }
            )
        }
        root.put("foodItems", foodArr)

        val waterArr = JSONArray()
        waterReserves.forEach { water ->
            waterArr.put(
                JSONObject().apply {
                    put("label", water.label)
                    put("containerType", water.containerType.name)
                    put("liters", water.liters)
                    put("potability", water.potability.name)
                    put("storageLocation", water.storageLocation.name)
                    put("lastTreatedDate", water.lastTreatedDate.toString())
                    put("treatmentCycleDays", water.treatmentCycleDays)
                }
            )
        }
        root.put("waterReserves", waterArr)

        val checkArr = JSONArray()
        checklistItems.forEach { item ->
            checkArr.put(
                JSONObject().apply {
                    put("category", item.category.name)
                    put("title", item.title)
                    put("isChecked", item.isChecked)
                }
            )
        }
        root.put("checklist", checkArr)

        return root.toString(2)
    }

    fun buildPlainTextSummary(
        settings: HouseholdSettings,
        foodItems: List<FoodItem>,
        waterReserves: List<WaterReserve>,
        readinessScore: Int
    ): String {
        val totalKcal = foodItems.filter { it.quantity > 0 }.sumOf { it.totalCalories }
        val totalLiters = waterReserves.sumOf { it.liters }
        return buildString {
            appendLine("FoodPrep Readiness Report")
            appendLine("Score: $readinessScore / 100")
            appendLine("Household: ${settings.adults} adults, ${settings.children} children, ${settings.pets} pets")
            appendLine("Target Reserve: ${settings.targetDays} days")
            appendLine("Food Stock: ${foodItems.size} items • ${String.format("%,d", totalKcal)} kcal")
            appendLine("Water Stock: ${String.format("%.1f", totalLiters)} L across ${waterReserves.size} containers")
        }.trim()
    }
}
