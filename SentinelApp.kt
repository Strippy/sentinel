package com.sentinel

import android.app.Application
import android.util.Log
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class SentinelApp : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()
        initRive()
    }

    /**
     * Initialise the Rive runtime. Wrapped in try/catch so the app still
     * launches if the Rive dependency is unavailable in a given build.
     */
    private fun initRive() {
        try {
            app.rive.runtime.kotlin.core.Rive.init(applicationContext)
            Log.i("SentinelApp", "Rive runtime initialised")
        } catch (e: Throwable) {
            Log.w("SentinelApp", "Rive init skipped: ${e.message}")
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setMinimumLoggingLevel(Log.INFO)
            .build()
}
