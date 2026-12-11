package com.example.ui

import android.app.Application
import android.graphics.drawable.Drawable
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.RedCoreApplication
import com.example.data.db.BoostSessionEntity
import com.example.data.model.BoostResult
import com.example.data.model.CrosshairStyle
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.InstalledAppInfo
import com.example.data.model.PerformanceMode
import com.example.service.FloatingHudService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RedCoreApplication
    private val repository = app.container.repository

    val telemetry: StateFlow<DeviceTelemetry> = repository.telemetryMonitor.telemetry
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DeviceTelemetry())

    val floatingConfig: StateFlow<FloatingWindowConfig> = repository.floatingConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FloatingWindowConfig())

    val apps: StateFlow<List<InstalledAppInfo>> = repository.appsWithProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentSessions: StateFlow<List<BoostSessionEntity>> = repository.recentSessions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalRamFreedMb: StateFlow<Int> = repository.totalRamFreedMb
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalBoostCount: StateFlow<Int> = repository.totalBoostCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _isBoosting = MutableStateFlow(false)
    val isBoosting: StateFlow<Boolean> = _isBoosting.asStateFlow()

    private val _lastBoostResult = MutableStateFlow<BoostResult?>(null)
    val lastBoostResult: StateFlow<BoostResult?> = _lastBoostResult.asStateFlow()

    private val _hasOverlayPermission = MutableStateFlow(Settings.canDrawOverlays(application))
    val hasOverlayPermission: StateFlow<Boolean> = _hasOverlayPermission.asStateFlow()

    private val _hasDndAccess = MutableStateFlow(repository.boostEngine.isDndPolicyGranted())
    val hasDndAccess: StateFlow<Boolean> = _hasDndAccess.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.refreshInstalledApps()
        }
    }

    fun refreshPermissions() {
        _hasOverlayPermission.value = Settings.canDrawOverlays(app)
        _hasDndAccess.value = repository.boostEngine.isDndPolicyGranted()
    }

    fun refreshApps() {
        viewModelScope.launch {
            repository.refreshInstalledApps()
        }
    }

    fun loadAppIcon(packageName: String): Drawable? = repository.loadAppIcon(packageName)

    fun setPerformanceMode(mode: PerformanceMode) {
        viewModelScope.launch {
            repository.updateFloatingConfig { it.copy(performanceMode = mode) }
        }
    }

    fun toggleFloatingHudService(start: Boolean) {
        if (start) {
            if (!Settings.canDrawOverlays(app)) {
                _statusBannerMessage.value = "Grant 'Display over other apps' permission to launch system floating windows."
                return
            }
            FloatingHudService.start(app)
            viewModelScope.launch {
                repository.updateFloatingConfig { it.copy(overlayServiceActive = true) }
            }
            _statusBannerMessage.value = "Floating Game Space HUD active over all apps."
        } else {
            FloatingHudService.stop(app)
            viewModelScope.launch {
                repository.updateFloatingConfig { it.copy(overlayServiceActive = false) }
            }
            _statusBannerMessage.value = "Floating Game Space HUD stopped."
        }
    }

    fun updateFloatingConfig(transform: (FloatingWindowConfig) -> FloatingWindowConfig) {
        viewModelScope.launch {
            repository.updateFloatingConfig(transform)
        }
    }

    fun setCrosshairStyle(style: CrosshairStyle) {
        updateFloatingConfig { it.copy(crosshairStyle = style) }
    }

    fun setCrosshairColor(index: Int) {
        updateFloatingConfig { it.copy(crosshairColorIndex = index) }
    }

    fun toggleDndMode(enabled: Boolean) {
        val applied = repository.boostEngine.setDndActive(enabled)
        _hasDndAccess.value = repository.boostEngine.isDndPolicyGranted()
        viewModelScope.launch {
            repository.updateFloatingConfig { it.copy(dndGameMode = enabled) }
        }
        if (enabled && !applied) {
            _statusBannerMessage.value = "DND preference saved. Grant Do Not Disturb access in Plugins for system silencing."
        }
    }

    fun triggerTurboBoost(targetApp: InstalledAppInfo? = null, launchAfterBoost: Boolean = false) {
        if (_isBoosting.value) return
        viewModelScope.launch {
            _isBoosting.value = true
            val result = repository.executeTurboBoost(targetApp)
            _lastBoostResult.value = result
            _isBoosting.value = false

            if (launchAfterBoost && targetApp != null) {
                if (Settings.canDrawOverlays(app)) {
                    FloatingHudService.start(app)
                    repository.updateFloatingConfig {
                        it.copy(
                            overlayServiceActive = true,
                            performanceMode = targetApp.performanceMode,
                            showTelemetryWindow = targetApp.floatingHudEnabled,
                            showCrosshairOverlay = targetApp.crosshairEnabled
                        )
                    }
                }
                val launched = repository.boostEngine.launchGame(targetApp.packageName)
                if (!launched) {
                    _statusBannerMessage.value = "Boosted ${targetApp.appName}, unable to open launcher intent."
                }
            } else {
                _statusBannerMessage.value =
                    "Boost complete: +${result.ramFreedMb} MB freed • ${result.processesCleared} background apps trimmed."
            }
        }
    }

    fun togglePinApp(appInfo: InstalledAppInfo) {
        viewModelScope.launch {
            repository.togglePinApp(appInfo)
        }
    }

    fun saveGameProfile(
        appInfo: InstalledAppInfo,
        mode: PerformanceMode,
        targetFps: Int,
        floatingHudEnabled: Boolean,
        crosshairEnabled: Boolean
    ) {
        viewModelScope.launch {
            repository.updateAppProfile(
                app = appInfo,
                mode = mode,
                targetFps = targetFps,
                floatingHudEnabled = floatingHudEnabled,
                crosshairEnabled = crosshairEnabled
            )
            _statusBannerMessage.value = "Saved ${appInfo.appName} profile (${mode.title} • ${targetFps}Hz)."
        }
    }

    fun dismissBanner() {
        _statusBannerMessage.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(
                modelClass: Class<T>,
                extras: androidx.lifecycle.viewmodel.CreationExtras
            ): T {
                val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY])
                return MainViewModel(application) as T
            }
        }
    }
}
