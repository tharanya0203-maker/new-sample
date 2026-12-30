package com.foodprep.readiness.di

import android.content.Context
import com.foodprep.readiness.data.local.FoodPrepDbHelper
import com.foodprep.readiness.data.local.foodPrepDataStore
import com.foodprep.readiness.data.repository.DataStoreSettingsRepository
import com.foodprep.readiness.data.repository.SqliteFoodPrepRepository
import com.foodprep.readiness.domain.repository.FoodPrepRepository
import com.foodprep.readiness.domain.repository.SettingsRepository
import com.foodprep.readiness.domain.usecase.CalculateReadinessUseCase
import com.foodprep.readiness.domain.usecase.ExpiryAlertUseCase
import com.foodprep.readiness.domain.usecase.RationPlannerUseCase
import com.foodprep.readiness.notifications.ExpiryNotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val dbHelper = FoodPrepDbHelper(context.applicationContext)
    private val sqliteRepo = SqliteFoodPrepRepository(dbHelper)

    val foodPrepRepository: FoodPrepRepository = sqliteRepo
    val settingsRepository: SettingsRepository =
        DataStoreSettingsRepository(context.applicationContext.foodPrepDataStore)

    val calculateReadinessUseCase = CalculateReadinessUseCase()
    val expiryAlertUseCase = ExpiryAlertUseCase()
    val rationPlannerUseCase = RationPlannerUseCase()
    val notificationHelper = ExpiryNotificationHelper(context.applicationContext)

    init {
        notificationHelper.ensureChannel()
        appScope.launch {
            sqliteRepo.loadInitialData()
        }
    }
}
