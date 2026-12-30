package com.foodprep.readiness.domain.repository

import com.foodprep.readiness.domain.model.HouseholdSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<HouseholdSettings>
    suspend fun updateSettings(transform: (HouseholdSettings) -> HouseholdSettings)
}
