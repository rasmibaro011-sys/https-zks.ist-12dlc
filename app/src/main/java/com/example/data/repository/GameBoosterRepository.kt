package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import com.example.data.db.BoostSessionEntity
import com.example.data.db.GameBoosterDao
import com.example.data.db.GameProfileEntity
import com.example.data.model.BoostResult
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.InstalledAppInfo
import com.example.data.model.PerformanceMode
import com.example.data.prefs.FloatingPreferences
import com.example.engine.BoostEngine
import com.example.engine.TelemetryMonitor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class GameBoosterRepository(
    private val context: Context,
    private val dao: GameBoosterDao,
    private val prefs: FloatingPreferences,
    val telemetryMonitor: TelemetryMonitor,
    val boostEngine: BoostEngine
) {
    val floatingConfig: Flow<FloatingWindowConfig> = prefs.configFlow
    val recentSessions: Flow<List<BoostSessionEntity>> = dao.observeRecentSessions()
    val totalRamFreedMb: Flow<Int> = dao.observeTotalRamFreedMb()
    val totalBoostCount: Flow<Int> = dao.observeTotalBoostCount()

    private val discoveredAppsFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())

    val appsWithProfiles: Flow<List<InstalledAppInfo>> = combine(
        discoveredAppsFlow,
        dao.observeAllProfiles()
    ) { discovered, profiles ->
        val profileMap = profiles.associateBy { it.packageName }
        discovered.map { app ->
            val profile = profileMap[app.packageName]
            if (profile != null) {
                app.copy(
                    isPinnedInSpace = profile.isPinnedGame,
                    performanceMode = runCatching { PerformanceMode.valueOf(profile.performanceMode) }
                        .getOrDefault(PerformanceMode.RISE),
                    targetFps = profile.targetFps,
                    floatingHudEnabled = profile.floatingHudEnabled,
                    crosshairEnabled = profile.crosshairEnabled,
                    lastBoostedAt = profile.lastBoostedAt,
                    boostCount = profile.boostCount
                )
            } else {
                app
            }
        }.sortedWith(
            compareByDescending<InstalledAppInfo> { it.isPinnedInSpace }
                .thenByDescending { it.isSystemGameFlagged }
                .thenByDescending { it.lastBoostedAt }
                .thenBy { it.appName.lowercase() }
        )
    }

    suspend fun refreshInstalledApps() = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val selfPkg = context.packageName

        val apps = resolved
            .mapNotNull { it.activityInfo?.applicationInfo }
            .distinctBy { it.packageName }
            .filter { it.packageName != selfPkg }
            .map { appInfo ->
                val isGame = isGameApplication(appInfo)
                val label = pm.getApplicationLabel(appInfo).toString()
                InstalledAppInfo(
                    packageName = appInfo.packageName,
                    appName = label,
                    isSystemGameFlagged = isGame,
                    isPinnedInSpace = isGame
                )
            }
        discoveredAppsFlow.value = apps
    }

    fun loadAppIcon(packageName: String): Drawable? = runCatching {
        context.packageManager.getApplicationIcon(packageName)
    }.getOrNull()

    suspend fun updateFloatingConfig(transform: (FloatingWindowConfig) -> FloatingWindowConfig) {
        prefs.updateConfig(transform)
    }

    suspend fun togglePinApp(app: InstalledAppInfo) {
        val existing = dao.getProfile(app.packageName)
        val nextPinned = !(existing?.isPinnedGame ?: app.isPinnedInSpace)
        dao.upsertProfile(
            (existing ?: GameProfileEntity(
                packageName = app.packageName,
                appName = app.appName,
                isPinnedGame = nextPinned,
                performanceMode = app.performanceMode.name,
                targetFps = app.targetFps,
                floatingHudEnabled = app.floatingHudEnabled,
                crosshairEnabled = app.crosshairEnabled
            )).copy(isPinnedGame = nextPinned)
        )
    }

    suspend fun updateAppProfile(
        app: InstalledAppInfo,
        mode: PerformanceMode = app.performanceMode,
        targetFps: Int = app.targetFps,
        floatingHudEnabled: Boolean = app.floatingHudEnabled,
        crosshairEnabled: Boolean = app.crosshairEnabled
    ) {
        val existing = dao.getProfile(app.packageName)
        dao.upsertProfile(
            GameProfileEntity(
                packageName = app.packageName,
                appName = app.appName,
                isPinnedGame = existing?.isPinnedGame ?: true,
                performanceMode = mode.name,
                targetFps = targetFps,
                floatingHudEnabled = floatingHudEnabled,
                crosshairEnabled = crosshairEnabled,
                lastBoostedAt = existing?.lastBoostedAt ?: app.lastBoostedAt,
                boostCount = existing?.boostCount ?: app.boostCount
            )
        )
    }

    suspend fun executeTurboBoost(targetApp: InstalledAppInfo? = null): BoostResult {
        val cfg = floatingConfig.first()
        val mode = targetApp?.performanceMode ?: cfg.performanceMode
        val result = boostEngine.runTurboBoost(mode = mode, enableDnd = cfg.dndGameMode)
        val telemetry = telemetryMonitor.sampleNow()

        val pkg = targetApp?.packageName ?: context.packageName
        val name = targetApp?.appName ?: "System Core"

        dao.insertSession(
            BoostSessionEntity(
                packageName = pkg,
                appName = name,
                ramFreedMb = result.ramFreedMb,
                modeUsed = mode.name,
                tempCelsius = telemetry.batteryTempCelsius,
                timestamp = result.timestamp
            )
        )

        if (targetApp != null) {
            val existing = dao.getProfile(targetApp.packageName)
            dao.upsertProfile(
                GameProfileEntity(
                    packageName = targetApp.packageName,
                    appName = targetApp.appName,
                    isPinnedGame = true,
                    performanceMode = mode.name,
                    targetFps = targetApp.targetFps,
                    floatingHudEnabled = targetApp.floatingHudEnabled,
                    crosshairEnabled = targetApp.crosshairEnabled,
                    lastBoostedAt = result.timestamp,
                    boostCount = (existing?.boostCount ?: targetApp.boostCount) + 1
                )
            )
        }
        return result
    }

    private fun isGameApplication(appInfo: ApplicationInfo): Boolean {
        @Suppress("DEPRECATION")
        val hasGameFlag = (appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0
        val hasGameCategory = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            appInfo.category == ApplicationInfo.CATEGORY_GAME
        } else {
            false
        }
        return hasGameFlag || hasGameCategory
    }
}
