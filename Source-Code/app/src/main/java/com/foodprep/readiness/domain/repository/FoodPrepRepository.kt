package com.foodprep.readiness.domain.repository

import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.RotationLogEntry
import com.foodprep.readiness.domain.model.WaterReserve
import kotlinx.coroutines.flow.Flow

interface FoodPrepRepository {
    val foodItems: Flow<List<FoodItem>>
    val waterReserves: Flow<List<WaterReserve>>
    val checklistItems: Flow<List<ReadinessChecklistItem>>
    val rotationLogs: Flow<List<RotationLogEntry>>

    suspend fun upsertFoodItem(item: FoodItem): Long
    suspend fun adjustFoodQuantity(id: Long, delta: Int)
    suspend fun toggleFoodFavorite(id: Long, isFavorite: Boolean)
    suspend fun deleteFoodItem(id: Long)

    suspend fun upsertWaterReserve(reserve: WaterReserve): Long
    suspend fun markWaterTreatedToday(id: Long)
    suspend fun deleteWaterReserve(id: Long)

    suspend fun toggleChecklistItem(id: Long, isChecked: Boolean)
    suspend fun addChecklistItem(category: ChecklistCategory, title: String, detail: String)
    suspend fun deleteChecklistItem(id: Long)

    suspend fun clearRotationLogs()
    suspend fun resetStarterData()
}
