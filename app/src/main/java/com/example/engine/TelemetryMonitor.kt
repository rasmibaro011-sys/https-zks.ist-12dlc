package com.example.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import android.view.Choreographer
import android.view.Display
import com.example.data.model.DeviceTelemetry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

class TelemetryMonitor(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
    private val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val displayManager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private val _telemetry = MutableStateFlow(DeviceTelemetry())
    val telemetry: StateFlow<DeviceTelemetry> = _telemetry.asStateFlow()

    @Volatile
    private var frameCount = 0

    @Volatile
    private var lastFpsSampleNanos = System.nanoTime()

    @Volatile
    private var measuredFps = 60

    @Volatile
    private var lastPingMs = 24

    private var prevProcessCpuMs = Process.getElapsedCpuTime()
    private var prevWallMs = System.currentTimeMillis()
    private var started = false

    private val frameCallback = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            frameCount++
            val elapsedNanos = frameTimeNanos - lastFpsSampleNanos
            if (elapsedNanos >= 1_000_000_000L) {
                val fps = ((frameCount * 1_000_000_000.0) / elapsedNanos).toInt().coerceAtLeast(1)
                measuredFps = fps
                frameCount = 0
                lastFpsSampleNanos = frameTimeNanos
            }
            if (started) {
                Choreographer.getInstance().postFrameCallback(this)
            }
        }
    }

    fun start() {
        if (started) return
        started = true
        scope.launch(Dispatchers.Main) {
            Choreographer.getInstance().postFrameCallback(frameCallback)
        }
        scope.launch(Dispatchers.IO) {
            var tick = 0
            while (isActive && started) {
                if (tick % 4 == 0) {
                    lastPingMs = measureNetworkLatencyMs()
                }
                _telemetry.value = sampleNow()
                tick++
                delay(1000L)
            }
        }
    }

    fun stop() {
        started = false
    }

    fun sampleNow(): DeviceTelemetry {
        val memInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memInfo)
        val totalMb = (memInfo.totalMem / (1024L * 1024L)).coerceAtLeast(1L)
        val availMb = (memInfo.availMem / (1024L * 1024L)).coerceAtLeast(0L)
        val usedMb = (totalMb - availMb).coerceAtLeast(0L)
        val ramPercent = ((usedMb.toFloat() / totalMb.toFloat()) * 100f).toInt().coerceIn(0, 100)

        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 320) ?: 320
        val tempCelsius = tempTenths / 10f
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val thermalLabel = readThermalStatusLabel(tempCelsius)
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val (cpuClockMhz, cpuLoadPct) = readCpuMetrics(cores)
        val maxHz = readDisplayMaxHz()
        val currentFps = measuredFps.coerceIn(1, maxHz.coerceAtLeast(60))
        val netType = readNetworkType()

        val prevHistory = _telemetry.value.fpsHistory
        val updatedHistory = (prevHistory.drop(1) + currentFps)

        return DeviceTelemetry(
            currentFps = currentFps,
            displayMaxHz = maxHz,
            ramUsedMb = usedMb,
            ramTotalMb = totalMb,
            ramUsagePercent = ramPercent,
            cpuCores = cores,
            cpuLoadPercent = cpuLoadPct,
            cpuClockMhz = cpuClockMhz,
            batteryPercent = batteryPct,
            batteryTempCelsius = tempCelsius,
            isCharging = isCharging,
            thermalStatusLabel = thermalLabel,
            networkType = netType,
            pingLatencyMs = lastPingMs,
            fpsHistory = updatedHistory
        )
    }

    private fun readDisplayMaxHz(): Int {
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY) ?: return 60
        val modeMax = display.supportedModes.maxOfOrNull { it.refreshRate.toInt() } ?: display.refreshRate.toInt()
        return modeMax.coerceAtLeast(60)
    }

    private fun readThermalStatusLabel(tempCelsius: Float): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return when (powerManager.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE -> if (tempCelsius < 37f) "ICE COOL" else "NOMINAL"
                PowerManager.THERMAL_STATUS_LIGHT -> "WARM"
                PowerManager.THERMAL_STATUS_MODERATE -> "ELEVATED"
                PowerManager.THERMAL_STATUS_SEVERE,
                PowerManager.THERMAL_STATUS_CRITICAL,
                PowerManager.THERMAL_STATUS_EMERGENCY,
                PowerManager.THERMAL_STATUS_SHUTDOWN -> "THROTTLE"
                else -> "NOMINAL"
            }
        }
        return when {
            tempCelsius < 36f -> "ICE COOL"
            tempCelsius < 41f -> "NOMINAL"
            tempCelsius < 45f -> "WARM"
            else -> "THROTTLE"
        }
    }

    private fun readCpuMetrics(cores: Int): Pair<Int, Int> {
        var maxCurFreqKhz = 0
        var avgUtilization = 0
        var readableCores = 0

        for (i in 0 until cores) {
            val curFile = File("/sys/devices/system/cpu/cpu$i/cpufreq/scaling_cur_freq")
            val maxFile = File("/sys/devices/system/cpu/cpu$i/cpufreq/cpuinfo_max_freq")
            val curFreq = runCatching {
                if (curFile.canRead()) curFile.readText().trim().toIntOrNull() else null
            }.getOrNull()
            val maxFreq = runCatching {
                if (maxFile.canRead()) maxFile.readText().trim().toIntOrNull() else null
            }.getOrNull()
            if (curFreq != null && curFreq > 0) {
                if (curFreq > maxCurFreqKhz) maxCurFreqKhz = curFreq
                if (maxFreq != null && maxFreq > 0) {
                    avgUtilization += ((curFreq.toFloat() / maxFreq.toFloat()) * 100f).toInt()
                }
                readableCores++
            }
        }

        val clockMhz = if (maxCurFreqKhz > 0) maxCurFreqKhz / 1000 else 0
        if (readableCores > 0 && avgUtilization > 0) {
            return clockMhz to (avgUtilization / readableCores).coerceIn(5, 100)
        }

        // Fallback to process CPU delta + memory pressure when SELinux restricts /sys/devices/system/cpu
        val nowWall = System.currentTimeMillis()
        val nowCpu = Process.getElapsedCpuTime()
        val wallDelta = (nowWall - prevWallMs).coerceAtLeast(100L)
        val cpuDelta = (nowCpu - prevProcessCpuMs).coerceAtLeast(0L)
        prevWallMs = nowWall
        prevProcessCpuMs = nowCpu

        val appCpuPct = ((cpuDelta.toFloat() / (wallDelta * cores).toFloat()) * 100f).toInt()
        val memInfo = ActivityManager.MemoryInfo().also { activityManager.getMemoryInfo(it) }
        val memPressure = (((memInfo.totalMem - memInfo.availMem).toFloat() / memInfo.totalMem.coerceAtLeast(1L)) * 45f).toInt()
        val estimatedLoad = (appCpuPct + memPressure).coerceIn(12, 96)
        return clockMhz to estimatedLoad
    }

    private fun readNetworkType(): String {
        val network = connectivityManager.activeNetwork ?: return "OFFLINE"
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return "OFFLINE"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WI-FI"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "5G/CELL"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
            else -> "ONLINE"
        }
    }

    private fun measureNetworkLatencyMs(): Int {
        val network = connectivityManager.activeNetwork ?: return -1
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return -1
        if (!caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) return -1
        return runCatching {
            val start = System.nanoTime()
            Socket().use { socket ->
                socket.connect(InetSocketAddress("8.8.8.8", 53), 1200)
            }
            ((System.nanoTime() - start) / 1_000_000L).toInt().coerceIn(1, 999)
        }.getOrDefault(-1)
    }
}
