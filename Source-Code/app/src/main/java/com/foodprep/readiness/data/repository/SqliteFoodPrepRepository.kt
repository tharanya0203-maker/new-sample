package com.foodprep.readiness.data.repository

import android.content.ContentValues
import android.database.Cursor
import com.foodprep.readiness.data.local.FoodPrepDbHelper
import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.RotationAction
import com.foodprep.readiness.domain.model.RotationLogEntry
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterContainerType
import com.foodprep.readiness.domain.model.WaterReserve
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate

class SqliteFoodPrepRepository(
    private val dbHelper: FoodPrepDbHelper,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : FoodPrepRepository {

    private val _foodItems = MutableStateFlow<List<FoodItem>>(emptyList())
    private val _waterReserves = MutableStateFlow<List<WaterReserve>>(emptyList())
    private val _checklistItems = MutableStateFlow<List<ReadinessChecklistItem>>(emptyList())
    private val _rotationLogs = MutableStateFlow<List<RotationLogEntry>>(emptyList())

    override val foodItems: Flow<List<FoodItem>> = _foodItems.asStateFlow()
    override val waterReserves: Flow<List<WaterReserve>> = _waterReserves.asStateFlow()
    override val checklistItems: Flow<List<ReadinessChecklistItem>> = _checklistItems.asStateFlow()
    override val rotationLogs: Flow<List<RotationLogEntry>> = _rotationLogs.asStateFlow()

    suspend fun loadInitialData() = withContext(ioDispatcher) {
        refreshAllLocked()
    }

    override suspend fun upsertFoodItem(item: FoodItem): Long = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        var resultId = item.id
        db.beginTransaction()
        try {
            val values = with(dbHelper) { item.toContentValues() }
            if (item.id <= 0L) {
                resultId = db.insert(FoodPrepDbHelper.TABLE_FOOD, null, values)
                insertLog(
                    db,
                    item.name,
                    RotationAction.ADDED,
                    "+${item.quantity} ${item.unitLabel}"
                )
            } else {
                db.update(
                    FoodPrepDbHelper.TABLE_FOOD,
                    values,
                    "${FoodPrepDbHelper.COL_ID} = ?",
                    arrayOf(item.id.toString())
                )
                insertLog(
                    db,
                    item.name,
                    RotationAction.UPDATED,
                    "Qty ${item.quantity} • Exp ${item.expirationDate}"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshFoodAndLogs()
        resultId
    }

    override suspend fun adjustFoodQuantity(id: Long, delta: Int) = withContext(ioDispatcher) {
        if (delta == 0) return@withContext
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val current = queryFoodById(db, id) ?: return@withContext
            val nextQty = (current.quantity + delta).coerceAtLeast(0)
            val actualDelta = nextQty - current.quantity
            if (actualDelta != 0) {
                val values = ContentValues().apply {
                    put(FoodPrepDbHelper.COL_QUANTITY, nextQty)
                }
                db.update(
                    FoodPrepDbHelper.TABLE_FOOD,
                    values,
                    "${FoodPrepDbHelper.COL_ID} = ?",
                    arrayOf(id.toString())
                )
                val action = if (actualDelta > 0) RotationAction.RESTOCKED else RotationAction.CONSUMED
                val sign = if (actualDelta > 0) "+" else ""
                insertLog(
                    db,
                    current.name,
                    action,
                    "$sign$actualDelta ${current.unitLabel} (now $nextQty)"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshFoodAndLogs()
    }

    override suspend fun toggleFoodFavorite(id: Long, isFavorite: Boolean) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(FoodPrepDbHelper.COL_IS_FAVORITE, if (isFavorite) 1 else 0)
        }
        db.update(
            FoodPrepDbHelper.TABLE_FOOD,
            values,
            "${FoodPrepDbHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
        _foodItems.value = queryAllFood(dbHelper.readableDatabase)
    }

    override suspend fun deleteFoodItem(id: Long) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val current = queryFoodById(db, id)
            db.delete(
                FoodPrepDbHelper.TABLE_FOOD,
                "${FoodPrepDbHelper.COL_ID} = ?",
                arrayOf(id.toString())
            )
            if (current != null) {
                insertLog(
                    db,
                    current.name,
                    RotationAction.REMOVED,
                    "Removed ${current.quantity} ${current.unitLabel}"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshFoodAndLogs()
    }

    override suspend fun upsertWaterReserve(reserve: WaterReserve): Long = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        var resultId = reserve.id
        db.beginTransaction()
        try {
            val values = with(dbHelper) { reserve.toContentValues() }
            if (reserve.id <= 0L) {
                resultId = db.insert(FoodPrepDbHelper.TABLE_WATER, null, values)
                insertLog(
                    db,
                    reserve.label,
                    RotationAction.WATER_ADDED,
                    "${String.format("%.1f", reserve.liters)} L (${reserve.potability.label})"
                )
            } else {
                db.update(
                    FoodPrepDbHelper.TABLE_WATER,
                    values,
                    "${FoodPrepDbHelper.COL_ID} = ?",
                    arrayOf(reserve.id.toString())
                )
                insertLog(
                    db,
                    reserve.label,
                    RotationAction.UPDATED,
                    "${String.format("%.1f", reserve.liters)} L"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshWaterAndLogs()
        resultId
    }

    override suspend fun markWaterTreatedToday(id: Long) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        val today = LocalDate.now()
        db.beginTransaction()
        try {
            val current = queryWaterById(db, id) ?: return@withContext
            val values = ContentValues().apply {
                put(FoodPrepDbHelper.COL_LAST_TREATED_DATE, today.toString())
                put(FoodPrepDbHelper.COL_POTABILITY, PotabilityStatus.POTABLE.name)
            }
            db.update(
                FoodPrepDbHelper.TABLE_WATER,
                values,
                "${FoodPrepDbHelper.COL_ID} = ?",
                arrayOf(id.toString())
            )
            insertLog(
                db,
                current.label,
                RotationAction.WATER_TREATED,
                "Treated ${String.format("%.1f", current.liters)} L on $today"
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshWaterAndLogs()
    }

    override suspend fun deleteWaterReserve(id: Long) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            val current = queryWaterById(db, id)
            db.delete(
                FoodPrepDbHelper.TABLE_WATER,
                "${FoodPrepDbHelper.COL_ID} = ?",
                arrayOf(id.toString())
            )
            if (current != null) {
                insertLog(
                    db,
                    current.label,
                    RotationAction.REMOVED,
                    "Removed ${String.format("%.1f", current.liters)} L reserve"
                )
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshWaterAndLogs()
    }

    override suspend fun toggleChecklistItem(id: Long, isChecked: Boolean) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(FoodPrepDbHelper.COL_IS_CHECKED, if (isChecked) 1 else 0)
        }
        db.update(
            FoodPrepDbHelper.TABLE_CHECKLIST,
            values,
            "${FoodPrepDbHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
        _checklistItems.value = queryAllChecklist(dbHelper.readableDatabase)
    }

    override suspend fun addChecklistItem(
        category: ChecklistCategory,
        title: String,
        detail: String
    ) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(FoodPrepDbHelper.COL_CATEGORY, category.name)
            put(FoodPrepDbHelper.COL_TITLE, title.trim())
            put(FoodPrepDbHelper.COL_DETAIL, detail.trim())
            put(FoodPrepDbHelper.COL_IS_CHECKED, 0)
            put(FoodPrepDbHelper.COL_IS_ESSENTIAL, 1)
        }
        db.insert(FoodPrepDbHelper.TABLE_CHECKLIST, null, values)
        _checklistItems.value = queryAllChecklist(dbHelper.readableDatabase)
    }

    override suspend fun deleteChecklistItem(id: Long) = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        db.delete(
            FoodPrepDbHelper.TABLE_CHECKLIST,
            "${FoodPrepDbHelper.COL_ID} = ?",
            arrayOf(id.toString())
        )
        _checklistItems.value = queryAllChecklist(dbHelper.readableDatabase)
    }

    override suspend fun clearRotationLogs() = withContext(ioDispatcher) {
        dbHelper.writableDatabase.delete(FoodPrepDbHelper.TABLE_ROTATION_LOG, null, null)
        _rotationLogs.value = emptyList()
    }

    override suspend fun resetStarterData() = withContext(ioDispatcher) {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(FoodPrepDbHelper.TABLE_FOOD, null, null)
            db.delete(FoodPrepDbHelper.TABLE_WATER, null, null)
            db.delete(FoodPrepDbHelper.TABLE_CHECKLIST, null, null)
            db.delete(FoodPrepDbHelper.TABLE_ROTATION_LOG, null, null)
            dbHelper.seedDatabase(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        refreshAllLocked()
    }

    private fun refreshAllLocked() {
        val db = dbHelper.readableDatabase
        _foodItems.value = queryAllFood(db)
        _waterReserves.value = queryAllWater(db)
        _checklistItems.value = queryAllChecklist(db)
        _rotationLogs.value = queryAllLogs(db)
    }

    private fun refreshFoodAndLogs() {
        val db = dbHelper.readableDatabase
        _foodItems.value = queryAllFood(db)
        _rotationLogs.value = queryAllLogs(db)
    }

    private fun refreshWaterAndLogs() {
        val db = dbHelper.readableDatabase
        _waterReserves.value = queryAllWater(db)
        _rotationLogs.value = queryAllLogs(db)
    }

    private fun insertLog(
        db: android.database.sqlite.SQLiteDatabase,
        itemName: String,
        action: RotationAction,
        deltaDescription: String
    ) {
        val values = ContentValues().apply {
            put(FoodPrepDbHelper.COL_ITEM_NAME, itemName)
            put(FoodPrepDbHelper.COL_ACTION, action.name)
            put(FoodPrepDbHelper.COL_DELTA_DESC, deltaDescription)
            put(FoodPrepDbHelper.COL_TIMESTAMP, Instant.now().toEpochMilli())
        }
        db.insert(FoodPrepDbHelper.TABLE_ROTATION_LOG, null, values)
    }

    private fun queryAllFood(db: android.database.sqlite.SQLiteDatabase): List<FoodItem> {
        val list = mutableListOf<FoodItem>()
        db.query(
            FoodPrepDbHelper.TABLE_FOOD,
            null,
            null,
            null,
            null,
            null,
            "${FoodPrepDbHelper.COL_EXPIRATION_DATE} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.toFoodItem())
        }
        return list
    }

    private fun queryFoodById(db: android.database.sqlite.SQLiteDatabase, id: Long): FoodItem? {
        db.query(
            FoodPrepDbHelper.TABLE_FOOD,
            null,
            "${FoodPrepDbHelper.COL_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toFoodItem() else null
        }
    }

    private fun queryAllWater(db: android.database.sqlite.SQLiteDatabase): List<WaterReserve> {
        val list = mutableListOf<WaterReserve>()
        db.query(
            FoodPrepDbHelper.TABLE_WATER,
            null,
            null,
            null,
            null,
            null,
            "${FoodPrepDbHelper.COL_LAST_TREATED_DATE} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) list.add(cursor.toWaterReserve())
        }
        return list
    }

    private fun queryWaterById(db: android.database.sqlite.SQLiteDatabase, id: Long): WaterReserve? {
        db.query(
            FoodPrepDbHelper.TABLE_WATER,
            null,
            "${FoodPrepDbHelper.COL_ID} = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toWaterReserve() else null
        }
    }

    private fun queryAllChecklist(db: android.database.sqlite.SQLiteDatabase): List<ReadinessChecklistItem> {
        val list = mutableListOf<ReadinessChecklistItem>()
        db.query(
            FoodPrepDbHelper.TABLE_CHECKLIST,
            null,
            null,
            null,
            null,
            null,
            "${FoodPrepDbHelper.COL_CATEGORY} ASC, ${FoodPrepDbHelper.COL_ID} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val catName = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_CATEGORY))
                list.add(
                    ReadinessChecklistItem(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_ID)),
                        category = runCatching { ChecklistCategory.valueOf(catName) }
                            .getOrDefault(ChecklistCategory.POWER_COOKING),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_TITLE)),
                        detail = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_DETAIL)),
                        isChecked = cursor.getInt(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_IS_CHECKED)) == 1,
                        isEssential = cursor.getInt(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_IS_ESSENTIAL)) == 1
                    )
                )
            }
        }
        return list
    }

    private fun queryAllLogs(db: android.database.sqlite.SQLiteDatabase): List<RotationLogEntry> {
        val list = mutableListOf<RotationLogEntry>()
        db.query(
            FoodPrepDbHelper.TABLE_ROTATION_LOG,
            null,
            null,
            null,
            null,
            null,
            "${FoodPrepDbHelper.COL_TIMESTAMP} DESC",
            "80"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val actionName = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_ACTION))
                list.add(
                    RotationLogEntry(
                        id = cursor.getLong(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_ID)),
                        itemName = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_ITEM_NAME)),
                        action = runCatching { RotationAction.valueOf(actionName) }
                            .getOrDefault(RotationAction.UPDATED),
                        deltaDescription = cursor.getString(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_DELTA_DESC)),
                        timestamp = Instant.ofEpochMilli(
                            cursor.getLong(cursor.getColumnIndexOrThrow(FoodPrepDbHelper.COL_TIMESTAMP))
                        )
                    )
                )
            }
        }
        return list
    }

    private fun Cursor.toFoodItem(): FoodItem {
        val catName = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_CATEGORY))
        val locName = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_STORAGE_LOCATION))
        val expStr = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_EXPIRATION_DATE))
        return FoodItem(
            id = getLong(getColumnIndexOrThrow(FoodPrepDbHelper.COL_ID)),
            name = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_NAME)),
            category = runCatching { FoodCategory.valueOf(catName) }.getOrDefault(FoodCategory.CANNED),
            quantity = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_QUANTITY)),
            unitLabel = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_UNIT_LABEL)),
            minStock = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_MIN_STOCK)),
            caloriesPerUnit = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_CALORIES_PER_UNIT)),
            servingsPerUnit = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_SERVINGS_PER_UNIT)),
            proteinGramsPerUnit = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_PROTEIN_PER_UNIT)),
            carbsGramsPerUnit = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_CARBS_PER_UNIT)),
            fatGramsPerUnit = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_FAT_PER_UNIT)),
            expirationDate = runCatching { LocalDate.parse(expStr) }.getOrDefault(LocalDate.now().plusMonths(6)),
            storageLocation = runCatching { StorageLocation.valueOf(locName) }
                .getOrDefault(StorageLocation.MAIN_PANTRY),
            noCookReady = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_NO_COOK_READY)) == 1,
            isFavorite = runCatching {
                val idx = getColumnIndex(FoodPrepDbHelper.COL_IS_FAVORITE)
                idx >= 0 && getInt(idx) == 1
            }.getOrDefault(false),
            notes = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_NOTES))
        )
    }

    private fun Cursor.toWaterReserve(): WaterReserve {
        val typeName = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_CONTAINER_TYPE))
        val potName = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_POTABILITY))
        val locName = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_STORAGE_LOCATION))
        val treatedStr = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_LAST_TREATED_DATE))
        return WaterReserve(
            id = getLong(getColumnIndexOrThrow(FoodPrepDbHelper.COL_ID)),
            label = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_LABEL)),
            containerType = runCatching { WaterContainerType.valueOf(typeName) }
                .getOrDefault(WaterContainerType.JUG_5_GAL),
            liters = getDouble(getColumnIndexOrThrow(FoodPrepDbHelper.COL_LITERS)),
            potability = runCatching { PotabilityStatus.valueOf(potName) }
                .getOrDefault(PotabilityStatus.POTABLE),
            storageLocation = runCatching { StorageLocation.valueOf(locName) }
                .getOrDefault(StorageLocation.BASEMENT),
            lastTreatedDate = runCatching { LocalDate.parse(treatedStr) }.getOrDefault(LocalDate.now()),
            treatmentCycleDays = getInt(getColumnIndexOrThrow(FoodPrepDbHelper.COL_TREATMENT_CYCLE_DAYS)),
            notes = getString(getColumnIndexOrThrow(FoodPrepDbHelper.COL_NOTES))
        )
    }
}
