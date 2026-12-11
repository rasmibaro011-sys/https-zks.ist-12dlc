package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CrosshairStyle
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.PerformanceMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.floatingDataStore: DataStore<Preferences> by preferencesDataStore(name = "redcore_floating_prefs")

class FloatingPreferences(private val context: Context) {

    private object Keys {
        val OVERLAY_ACTIVE = booleanPreferencesKey("overlay_active")
        val DOCK_EXPANDED_DEFAULT = booleanPreferencesKey("dock_expanded_default")
        val SHOW_TELEMETRY_WINDOW = booleanPreferencesKey("show_telemetry_window")
        val SHOW_CROSSHAIR_OVERLAY = booleanPreferencesKey("show_crosshair_overlay")
        val SHOW_TIMER_WINDOW = booleanPreferencesKey("show_timer_window")
        val HUD_OPACITY = floatPreferencesKey("hud_opacity")
        val HUD_SCALE = floatPreferencesKey("hud_scale")
        val CROSSHAIR_STYLE = stringPreferencesKey("crosshair_style")
        val CROSSHAIR_COLOR_INDEX = intPreferencesKey("crosshair_color_index")
        val CROSSHAIR_SIZE_DP = floatPreferencesKey("crosshair_size_dp")
        val PERFORMANCE_MODE = stringPreferencesKey("performance_mode")
        val TURBO_FAN_ACTIVE = booleanPreferencesKey("turbo_fan_active")
        val TOUCH_SAMPLING_BOOST = booleanPreferencesKey("touch_sampling_boost")
        val NETWORK_STABILITY_MODE = booleanPreferencesKey("network_stability_mode")
        val DND_GAME_MODE = booleanPreferencesKey("dnd_game_mode")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val DOCK_SIDE_RIGHT = booleanPreferencesKey("dock_side_right")
    }

    val configFlow: Flow<FloatingWindowConfig> = context.floatingDataStore.data.map { prefs ->
        FloatingWindowConfig(
            overlayServiceActive = prefs[Keys.OVERLAY_ACTIVE] ?: false,
            dockExpandedByDefault = prefs[Keys.DOCK_EXPANDED_DEFAULT] ?: false,
            showTelemetryWindow = prefs[Keys.SHOW_TELEMETRY_WINDOW] ?: true,
            showCrosshairOverlay = prefs[Keys.SHOW_CROSSHAIR_OVERLAY] ?: false,
            showTimerWindow = prefs[Keys.SHOW_TIMER_WINDOW] ?: false,
            hudOpacity = prefs[Keys.HUD_OPACITY] ?: 0.92f,
            hudScale = prefs[Keys.HUD_SCALE] ?: 1.0f,
            crosshairStyle = prefs[Keys.CROSSHAIR_STYLE]?.let {
                runCatching { CrosshairStyle.valueOf(it) }.getOrNull()
            } ?: CrosshairStyle.TACTICAL,
            crosshairColorIndex = prefs[Keys.CROSSHAIR_COLOR_INDEX] ?: 0,
            crosshairSizeDp = prefs[Keys.CROSSHAIR_SIZE_DP] ?: 36f,
            performanceMode = prefs[Keys.PERFORMANCE_MODE]?.let {
                runCatching { PerformanceMode.valueOf(it) }.getOrNull()
            } ?: PerformanceMode.RISE,
            turboFanActive = prefs[Keys.TURBO_FAN_ACTIVE] ?: true,
            touchSamplingBoost = prefs[Keys.TOUCH_SAMPLING_BOOST] ?: true,
            networkStabilityMode = prefs[Keys.NETWORK_STABILITY_MODE] ?: true,
            dndGameMode = prefs[Keys.DND_GAME_MODE] ?: false,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
            dockSideRight = prefs[Keys.DOCK_SIDE_RIGHT] ?: true
        )
    }

    suspend fun updateConfig(transform: (FloatingWindowConfig) -> FloatingWindowConfig) {
        context.floatingDataStore.edit { prefs ->
            val current = FloatingWindowConfig(
                overlayServiceActive = prefs[Keys.OVERLAY_ACTIVE] ?: false,
                dockExpandedByDefault = prefs[Keys.DOCK_EXPANDED_DEFAULT] ?: false,
                showTelemetryWindow = prefs[Keys.SHOW_TELEMETRY_WINDOW] ?: true,
                showCrosshairOverlay = prefs[Keys.SHOW_CROSSHAIR_OVERLAY] ?: false,
                showTimerWindow = prefs[Keys.SHOW_TIMER_WINDOW] ?: false,
                hudOpacity = prefs[Keys.HUD_OPACITY] ?: 0.92f,
                hudScale = prefs[Keys.HUD_SCALE] ?: 1.0f,
                crosshairStyle = prefs[Keys.CROSSHAIR_STYLE]?.let {
                    runCatching { CrosshairStyle.valueOf(it) }.getOrNull()
                } ?: CrosshairStyle.TACTICAL,
                crosshairColorIndex = prefs[Keys.CROSSHAIR_COLOR_INDEX] ?: 0,
                crosshairSizeDp = prefs[Keys.CROSSHAIR_SIZE_DP] ?: 36f,
                performanceMode = prefs[Keys.PERFORMANCE_MODE]?.let {
                    runCatching { PerformanceMode.valueOf(it) }.getOrNull()
                } ?: PerformanceMode.RISE,
                turboFanActive = prefs[Keys.TURBO_FAN_ACTIVE] ?: true,
                touchSamplingBoost = prefs[Keys.TOUCH_SAMPLING_BOOST] ?: true,
                networkStabilityMode = prefs[Keys.NETWORK_STABILITY_MODE] ?: true,
                dndGameMode = prefs[Keys.DND_GAME_MODE] ?: false,
                keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: true,
                dockSideRight = prefs[Keys.DOCK_SIDE_RIGHT] ?: true
            )
            val updated = transform(current)
            prefs[Keys.OVERLAY_ACTIVE] = updated.overlayServiceActive
            prefs[Keys.DOCK_EXPANDED_DEFAULT] = updated.dockExpandedByDefault
            prefs[Keys.SHOW_TELEMETRY_WINDOW] = updated.showTelemetryWindow
            prefs[Keys.SHOW_CROSSHAIR_OVERLAY] = updated.showCrosshairOverlay
            prefs[Keys.SHOW_TIMER_WINDOW] = updated.showTimerWindow
            prefs[Keys.HUD_OPACITY] = updated.hudOpacity.coerceIn(0.4f, 1.0f)
            prefs[Keys.HUD_SCALE] = updated.hudScale.coerceIn(0.8f, 1.3f)
            prefs[Keys.CROSSHAIR_STYLE] = updated.crosshairStyle.name
            prefs[Keys.CROSSHAIR_COLOR_INDEX] = updated.crosshairColorIndex.coerceIn(0, 3)
            prefs[Keys.CROSSHAIR_SIZE_DP] = updated.crosshairSizeDp.coerceIn(20f, 64f)
            prefs[Keys.PERFORMANCE_MODE] = updated.performanceMode.name
            prefs[Keys.TURBO_FAN_ACTIVE] = updated.turboFanActive
            prefs[Keys.TOUCH_SAMPLING_BOOST] = updated.touchSamplingBoost
            prefs[Keys.NETWORK_STABILITY_MODE] = updated.networkStabilityMode
            prefs[Keys.DND_GAME_MODE] = updated.dndGameMode
            prefs[Keys.KEEP_SCREEN_ON] = updated.keepScreenOn
            prefs[Keys.DOCK_SIDE_RIGHT] = updated.dockSideRight
        }
    }
}
