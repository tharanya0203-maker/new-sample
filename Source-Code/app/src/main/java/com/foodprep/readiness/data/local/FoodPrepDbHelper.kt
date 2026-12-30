package com.foodprep.readiness.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.RotationAction
import com.foodprep.readiness.domain.model.WaterReserve
import java.time.Instant

class FoodPrepDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_FOOD (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_QUANTITY INTEGER NOT NULL,
                $COL_UNIT_LABEL TEXT NOT NULL,
                $COL_MIN_STOCK INTEGER NOT NULL DEFAULT 2,
                $COL_CALORIES_PER_UNIT INTEGER NOT NULL,
                $COL_SERVINGS_PER_UNIT INTEGER NOT NULL DEFAULT 1,
                $COL_PROTEIN_PER_UNIT INTEGER NOT NULL DEFAULT 0,
                $COL_CARBS_PER_UNIT INTEGER NOT NULL DEFAULT 0,
                $COL_FAT_PER_UNIT INTEGER NOT NULL DEFAULT 0,
                $COL_EXPIRATION_DATE TEXT NOT NULL,
                $COL_STORAGE_LOCATION TEXT NOT NULL,
                $COL_NO_COOK_READY INTEGER NOT NULL DEFAULT 0,
                $COL_IS_FAVORITE INTEGER NOT NULL DEFAULT 0,
                $COL_NOTES TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_food_expiry ON $TABLE_FOOD($COL_EXPIRATION_DATE)")

        db.execSQL(
            """
            CREATE TABLE $TABLE_WATER (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_LABEL TEXT NOT NULL,
                $COL_CONTAINER_TYPE TEXT NOT NULL,
                $COL_LITERS REAL NOT NULL,
                $COL_POTABILITY TEXT NOT NULL,
                $COL_STORAGE_LOCATION TEXT NOT NULL,
                $COL_LAST_TREATED_DATE TEXT NOT NULL,
                $COL_TREATMENT_CYCLE_DAYS INTEGER NOT NULL DEFAULT 180,
                $COL_NOTES TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_CHECKLIST (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_TITLE TEXT NOT NULL,
                $COL_DETAIL TEXT NOT NULL DEFAULT '',
                $COL_IS_CHECKED INTEGER NOT NULL DEFAULT 0,
                $COL_IS_ESSENTIAL INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_ROTATION_LOG (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_ITEM_NAME TEXT NOT NULL,
                $COL_ACTION TEXT NOT NULL,
                $COL_DELTA_DESC TEXT NOT NULL,
                $COL_TIMESTAMP INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX idx_log_timestamp ON $TABLE_ROTATION_LOG($COL_TIMESTAMP DESC)")

        seedDatabase(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            runCatching {
                db.execSQL("ALTER TABLE $TABLE_FOOD ADD COLUMN $COL_IS_FAVORITE INTEGER NOT NULL DEFAULT 0")
            }
        }
    }

    fun seedDatabase(db: SQLiteDatabase) {
        db.beginTransaction()
        try {
            SeedData.starterFoodItems().forEach { item ->
                db.insert(TABLE_FOOD, null, item.toContentValues())
            }
            SeedData.starterWaterReserves().forEach { reserve ->
                db.insert(TABLE_WATER, null, reserve.toContentValues())
            }
            SeedData.starterChecklistItems().forEach { check ->
                db.insert(TABLE_CHECKLIST, null, check.toContentValues())
            }
            val initialLog = ContentValues().apply {
                put(COL_ITEM_NAME, "Starter Pantry Kit")
                put(COL_ACTION, RotationAction.ADDED.name)
                put(COL_DELTA_DESC, "Initialized emergency catalog & checklists")
                put(COL_TIMESTAMP, Instant.now().toEpochMilli())
            }
            db.insert(TABLE_ROTATION_LOG, null, initialLog)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun FoodItem.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_NAME, name)
        put(COL_CATEGORY, category.name)
        put(COL_QUANTITY, quantity)
        put(COL_UNIT_LABEL, unitLabel)
        put(COL_MIN_STOCK, minStock)
        put(COL_CALORIES_PER_UNIT, caloriesPerUnit)
        put(COL_SERVINGS_PER_UNIT, servingsPerUnit)
        put(COL_PROTEIN_PER_UNIT, proteinGramsPerUnit)
        put(COL_CARBS_PER_UNIT, carbsGramsPerUnit)
        put(COL_FAT_PER_UNIT, fatGramsPerUnit)
        put(COL_EXPIRATION_DATE, expirationDate.toString())
        put(COL_STORAGE_LOCATION, storageLocation.name)
        put(COL_NO_COOK_READY, if (noCookReady) 1 else 0)
        put(COL_IS_FAVORITE, if (isFavorite) 1 else 0)
        put(COL_NOTES, notes)
    }

    fun WaterReserve.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_LABEL, label)
        put(COL_CONTAINER_TYPE, containerType.name)
        put(COL_LITERS, liters)
        put(COL_POTABILITY, potability.name)
        put(COL_STORAGE_LOCATION, storageLocation.name)
        put(COL_LAST_TREATED_DATE, lastTreatedDate.toString())
        put(COL_TREATMENT_CYCLE_DAYS, treatmentCycleDays)
        put(COL_NOTES, notes)
    }

    fun ReadinessChecklistItem.toContentValues(): ContentValues = ContentValues().apply {
        put(COL_CATEGORY, category.name)
        put(COL_TITLE, title)
        put(COL_DETAIL, detail)
        put(COL_IS_CHECKED, if (isChecked) 1 else 0)
        put(COL_IS_ESSENTIAL, if (isEssential) 1 else 0)
    }

    companion object {
        const val DATABASE_NAME = "foodprep.db"
        const val DATABASE_VERSION = 2

        const val TABLE_FOOD = "food_items"
        const val TABLE_WATER = "water_reserves"
        const val TABLE_CHECKLIST = "checklist_items"
        const val TABLE_ROTATION_LOG = "rotation_logs"

        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_CATEGORY = "category"
        const val COL_QUANTITY = "quantity"
        const val COL_UNIT_LABEL = "unit_label"
        const val COL_MIN_STOCK = "min_stock"
        const val COL_CALORIES_PER_UNIT = "calories_per_unit"
        const val COL_SERVINGS_PER_UNIT = "servings_per_unit"
        const val COL_PROTEIN_PER_UNIT = "protein_per_unit"
        const val COL_CARBS_PER_UNIT = "carbs_per_unit"
        const val COL_FAT_PER_UNIT = "fat_per_unit"
        const val COL_EXPIRATION_DATE = "expiration_date"
        const val COL_STORAGE_LOCATION = "storage_location"
        const val COL_NO_COOK_READY = "no_cook_ready"
        const val COL_IS_FAVORITE = "is_favorite"
        const val COL_NOTES = "notes"

        const val COL_LABEL = "label"
        const val COL_CONTAINER_TYPE = "container_type"
        const val COL_LITERS = "liters"
        const val COL_POTABILITY = "potability"
        const val COL_LAST_TREATED_DATE = "last_treated_date"
        const val COL_TREATMENT_CYCLE_DAYS = "treatment_cycle_days"

        const val COL_TITLE = "title"
        const val COL_DETAIL = "detail"
        const val COL_IS_CHECKED = "is_checked"
        const val COL_IS_ESSENTIAL = "is_essential"

        const val COL_ITEM_NAME = "item_name"
        const val COL_ACTION = "action"
        const val COL_DELTA_DESC = "delta_desc"
        const val COL_TIMESTAMP = "timestamp"
    }
}
