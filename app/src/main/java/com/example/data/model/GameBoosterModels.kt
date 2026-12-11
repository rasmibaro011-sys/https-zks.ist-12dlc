package com.example.data.model

enum class PerformanceMode(
    val title: String,
    val tag: String,
    val description: String,
    val targetBoostMultiplier: Float
) {
    ECO("ECO", "BATTERY", "Balanced thermal & extended battery life", 0.65f),
    BALANCE("BALANCE", "ADAPTIVE", "Dynamic CPU/GPU scaling for smooth play", 0.82f),
    RISE("RISE", "ESPORTS", "Elevated frame pacing & touch response", 0.94f),
    DIABLO("DIABLO", "OVERDRIVE", "Maximum RedCore clock & cooling priority", 1.0f)
}

enum class CrosshairStyle(val label: String) {
    DOT("Pinpoint"),
    TACTICAL("Cross"),
    CIRCLE_DOT("Holo"),
    SNIPER("Brackets")
}

data class FloatingWindowConfig(
    val overlayServiceActive: Boolean = false,
    val dockExpandedByDefault: Boolean = false,
    val showTelemetryWindow: Boolean = true,
    val showCrosshairOverlay: Boolean = false,
    val showTimerWindow: Boolean = false,
    val hudOpacity: Float = 0.92f,
    val hudScale: Float = 1.0f,
    val crosshairStyle: CrosshairStyle = CrosshairStyle.TACTICAL,
    val crosshairColorIndex: Int = 0,
    val crosshairSizeDp: Float = 36f,
    val performanceMode: PerformanceMode = PerformanceMode.RISE,
    val turboFanActive: Boolean = true,
    val touchSamplingBoost: Boolean = true,
    val networkStabilityMode: Boolean = true,
    val dndGameMode: Boolean = false,
    val keepScreenOn: Boolean = true,
    val dockSideRight: Boolean = true
)

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isSystemGameFlagged: Boolean,
    val isPinnedInSpace: Boolean = false,
    val performanceMode: PerformanceMode = PerformanceMode.RISE,
    val targetFps: Int = 120,
    val floatingHudEnabled: Boolean = true,
    val crosshairEnabled: Boolean = false,
    val lastBoostedAt: Long = 0L,
    val boostCount: Int = 0
)

data class DeviceTelemetry(
    val currentFps: Int = 60,
    val displayMaxHz: Int = 60,
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val ramUsagePercent: Int = 0,
    val cpuCores: Int = 4,
    val cpuLoadPercent: Int = 0,
    val cpuClockMhz: Int = 0,
    val batteryPercent: Int = 100,
    val batteryTempCelsius: Float = 32.0f,
    val isCharging: Boolean = false,
    val thermalStatusLabel: String = "NOMINAL",
    val networkType: String = "WI-FI",
    val pingLatencyMs: Int = 24,
    val fpsHistory: List<Int> = List(20) { 60 }
)

data class BoostResult(
    val ramFreedMb: Int,
    val processesCleared: Int,
    val modeApplied: PerformanceMode,
    val dndApplied: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
