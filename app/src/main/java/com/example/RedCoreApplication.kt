package com.example

import android.app.Application
import com.example.data.db.AppDatabase
import com.example.data.prefs.FloatingPreferences
import com.example.data.repository.GameBoosterRepository
import com.example.engine.BoostEngine
import com.example.engine.TelemetryMonitor

class RedCoreApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.telemetryMonitor.start()
    }
}

class AppContainer(application: Application) {
    private val database = AppDatabase.getInstance(application)
    private val floatingPreferences = FloatingPreferences(application)
    val telemetryMonitor = TelemetryMonitor(application)
    val boostEngine = BoostEngine(application)
    val repository = GameBoosterRepository(
        context = application,
        dao = database.gameBoosterDao(),
        prefs = floatingPreferences,
        telemetryMonitor = telemetryMonitor,
        boostEngine = boostEngine
    )
}
