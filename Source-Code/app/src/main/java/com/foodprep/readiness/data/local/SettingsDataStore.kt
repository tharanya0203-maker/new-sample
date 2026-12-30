package com.foodprep.readiness.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

val Context.foodPrepDataStore: DataStore<Preferences> by preferencesDataStore(name = "foodprep_settings")

object SettingsKeys {
    val ADULTS = intPreferencesKey("adults")
    val CHILDREN = intPreferencesKey("children")
    val PETS = intPreferencesKey("pets")
    val TARGET_DAYS = intPreferencesKey("target_days")
    val ADULT_KCAL = intPreferencesKey("adult_kcal")
    val CHILD_KCAL = intPreferencesKey("child_kcal")
    val LITERS_PER_PERSON = doublePreferencesKey("liters_per_person")
    val LITERS_PER_PET = doublePreferencesKey("liters_per_pet")
    val EXPIRY_WARNING_DAYS = intPreferencesKey("expiry_warning_days")
    val UNIT_SYSTEM = stringPreferencesKey("unit_system")
    val THEME_MODE = stringPreferencesKey("theme_mode")
}
