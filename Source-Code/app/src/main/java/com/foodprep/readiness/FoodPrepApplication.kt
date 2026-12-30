package com.foodprep.readiness

import android.app.Application
import com.foodprep.readiness.di.AppContainer

class FoodPrepApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
