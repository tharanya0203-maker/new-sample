package com.foodprep.readiness.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.foodprep.readiness.data.local.SettingsKeys
import com.foodprep.readiness.domain.model.HouseholdSettings
import com.foodprep.readiness.domain.model.ThemeMode
import com.foodprep.readiness.domain.model.UnitSystem
import com.foodprep.readiness.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class DataStoreSettingsRepository(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    override val settings: Flow<HouseholdSettings> = dataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs ->
            prefs.toHouseholdSettings()
        }

    override suspend fun updateSettings(transform: (HouseholdSettings) -> HouseholdSettings) {
        dataStore.edit { prefs ->
            val updated = transform(prefs.toHouseholdSettings())
            prefs[SettingsKeys.ADULTS] = updated.adults.coerceIn(1, 20)
            prefs[SettingsKeys.CHILDREN] = updated.children.coerceIn(0, 20)
            prefs[SettingsKeys.PETS] = updated.pets.coerceIn(0, 20)
            prefs[SettingsKeys.TARGET_DAYS] = updated.targetDays.coerceIn(1, 365)
            prefs[SettingsKeys.ADULT_KCAL] = updated.adultDailyCalories.coerceIn(1200, 4500)
            prefs[SettingsKeys.CHILD_KCAL] = updated.childDailyCalories.coerceIn(800, 3200)
            prefs[SettingsKeys.LITERS_PER_PERSON] = updated.litersPerPersonPerDay.coerceIn(1.5, 12.0)
            prefs[SettingsKeys.LITERS_PER_PET] = updated.litersPerPetPerDay.coerceIn(0.2, 5.0)
            prefs[SettingsKeys.EXPIRY_WARNING_DAYS] = updated.expiryWarningDays.coerceIn(7, 180)
            prefs[SettingsKeys.UNIT_SYSTEM] = updated.unitSystem.name
            prefs[SettingsKeys.THEME_MODE] = updated.themeMode.name
        }
    }

    private fun Preferences.toHouseholdSettings(): HouseholdSettings {
        val unitName = this[SettingsKeys.UNIT_SYSTEM] ?: UnitSystem.METRIC.name
        val themeName = this[SettingsKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        return HouseholdSettings(
            adults = this[SettingsKeys.ADULTS] ?: 2,
            children = this[SettingsKeys.CHILDREN] ?: 1,
            pets = this[SettingsKeys.PETS] ?: 0,
            targetDays = this[SettingsKeys.TARGET_DAYS] ?: 14,
            adultDailyCalories = this[SettingsKeys.ADULT_KCAL] ?: 2100,
            childDailyCalories = this[SettingsKeys.CHILD_KCAL] ?: 1500,
            litersPerPersonPerDay = this[SettingsKeys.LITERS_PER_PERSON] ?: 3.8,
            litersPerPetPerDay = this[SettingsKeys.LITERS_PER_PET] ?: 1.0,
            expiryWarningDays = this[SettingsKeys.EXPIRY_WARNING_DAYS] ?: 30,
            unitSystem = runCatching { UnitSystem.valueOf(unitName) }.getOrDefault(UnitSystem.METRIC),
            themeMode = runCatching { ThemeMode.valueOf(themeName) }.getOrDefault(ThemeMode.SYSTEM)
        )
    }
}
