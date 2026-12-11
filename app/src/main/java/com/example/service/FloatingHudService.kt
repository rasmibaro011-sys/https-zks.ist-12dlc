package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.MainActivity
import com.example.R
import com.example.RedCoreApplication
import com.example.data.model.FloatingWindowConfig
import com.example.ui.floating.CrosshairReticleCanvas
import com.example.ui.floating.FloatingDockPill
import com.example.ui.floating.FloatingGameSpacePanel
import com.example.ui.floating.FloatingTelemetryMiniWindow
import com.example.ui.floating.FloatingTimerMiniWindow
import com.example.ui.theme.RedCoreTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class FloatingHudService : Service() {

    companion object {
        const val ACTION_START = "com.example.action.START_FLOATING_HUD"
        const val ACTION_STOP = "com.example.action.STOP_FLOATING_HUD"
        private const val CHANNEL_ID = "redcore_floating_hud_channel"
        private const val NOTIFICATION_ID = 7071

        fun start(context: Context) {
            val intent = Intent(context, FloatingHudService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FloatingHudService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var windowManager: WindowManager
    private lateinit var lifecycleOwner: OverlayLifecycleOwner

    private var dockView: ComposeView? = null
    private var dockParams: WindowManager.LayoutParams? = null

    private var telemetryView: ComposeView? = null
    private var telemetryParams: WindowManager.LayoutParams? = null

    private var crosshairView: ComposeView? = null
    private var crosshairParams: WindowManager.LayoutParams? = null

    private var timerView: ComposeView? = null
    private var timerParams: WindowManager.LayoutParams? = null

    private var dockExpanded by mutableStateOf(false)
    private var isBoosting by mutableStateOf(false)
    private var lastBoostSummary by mutableStateOf<String?>(null)
    private var timerSeconds by mutableIntStateOf(0)
    private var timerRunning by mutableStateOf(false)
    private var timerJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        lifecycleOwner = OverlayLifecycleOwner().also { it.onCreate() }
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            shutdownOverlay()
            return START_NOT_STICKY
        }

        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }

        startForegroundSafely()
        val app = application as RedCoreApplication
        val repo = app.container.repository

        serviceScope.launch {
            repo.updateFloatingConfig { it.copy(overlayServiceActive = true) }
        }

        attachDockWindow()

        serviceScope.launch {
            repo.floatingConfig
                .map { Triple(it.showTelemetryWindow, it.showCrosshairOverlay, it.showTimerWindow) }
                .distinctUntilChanged()
                .collect { (showTelemetry, showCrosshair, showTimer) ->
                    syncTelemetryWindow(showTelemetry)
                    syncCrosshairWindow(showCrosshair)
                    syncTimerWindow(showTimer)
                }
        }

        return START_STICKY
    }

    private fun startForegroundSafely() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun overlayWindowType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }

    private fun attachDockWindow() {
        if (dockView != null) return
        val app = application as RedCoreApplication
        val repo = app.container.repository

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayWindowType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 260
        }

        val view = createOverlayComposeView {
            val telemetry by repo.telemetryMonitor.telemetry.collectAsState()
            val config by repo.floatingConfig.collectAsState(initial = FloatingWindowConfig())

            RedCoreTheme {
                if (dockExpanded) {
                    FloatingGameSpacePanel(
                        telemetry = telemetry,
                        config = config,
                        isBoosting = isBoosting,
                        lastBoostSummary = lastBoostSummary,
                        onSelectMode = { mode ->
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(performanceMode = mode) }
                            }
                        },
                        onQuickBoost = {
                            if (!isBoosting) {
                                isBoosting = true
                                serviceScope.launch {
                                    val res = repo.executeTurboBoost(null)
                                    lastBoostSummary = "+${res.ramFreedMb}MB FREED • ${res.processesCleared} APPS"
                                    isBoosting = false
                                    delay(3000L)
                                    lastBoostSummary = null
                                }
                            }
                        },
                        onToggleTelemetryWindow = {
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(showTelemetryWindow = !it.showTelemetryWindow) }
                            }
                        },
                        onToggleCrosshair = {
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(showCrosshairOverlay = !it.showCrosshairOverlay) }
                            }
                        },
                        onToggleTimerWindow = {
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(showTimerWindow = !it.showTimerWindow) }
                            }
                        },
                        onToggleTurboFan = {
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(turboFanActive = !it.turboFanActive) }
                            }
                        },
                        onToggleTouchBoost = {
                            serviceScope.launch {
                                repo.updateFloatingConfig { it.copy(touchSamplingBoost = !it.touchSamplingBoost) }
                            }
                        },
                        onToggleDnd = {
                            serviceScope.launch {
                                val next = !config.dndGameMode
                                repo.boostEngine.setDndActive(next)
                                repo.updateFloatingConfig { it.copy(dndGameMode = next) }
                            }
                        },
                        onCollapse = { dockExpanded = false },
                        onCloseOverlay = { shutdownOverlay() },
                        onDrag = { dx, dy -> dragWindow(dockView, dockParams, -dx, dy) }
                    )
                } else {
                    FloatingDockPill(
                        telemetry = telemetry,
                        config = config,
                        onExpand = { dockExpanded = true },
                        onDrag = { dx, dy -> dragWindow(dockView, dockParams, -dx, dy) }
                    )
                }
            }
        }

        dockParams = params
        dockView = view
        runCatching { windowManager.addView(view, params) }
    }

    private fun syncTelemetryWindow(show: Boolean) {
        if (show && telemetryView == null) {
            val app = application as RedCoreApplication
            val repo = app.container.repository
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 24
                y = 140
            }
            val view = createOverlayComposeView {
                val telemetry by repo.telemetryMonitor.telemetry.collectAsState()
                val config by repo.floatingConfig.collectAsState(initial = FloatingWindowConfig())
                RedCoreTheme {
                    FloatingTelemetryMiniWindow(
                        telemetry = telemetry,
                        config = config,
                        onDrag = { dx, dy -> dragWindow(telemetryView, telemetryParams, dx, dy) }
                    )
                }
            }
            telemetryParams = params
            telemetryView = view
            runCatching { windowManager.addView(view, params) }
        } else if (!show && telemetryView != null) {
            removeOverlayView(telemetryView)
            telemetryView = null
            telemetryParams = null
        }
    }

    private fun syncCrosshairWindow(show: Boolean) {
        if (show && crosshairView == null) {
            val app = application as RedCoreApplication
            val repo = app.container.repository
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
            }
            val view = createOverlayComposeView {
                val config by repo.floatingConfig.collectAsState(initial = FloatingWindowConfig())
                RedCoreTheme {
                    CrosshairReticleCanvas(
                        style = config.crosshairStyle,
                        colorIndex = config.crosshairColorIndex,
                        sizeDp = config.crosshairSizeDp
                    )
                }
            }
            crosshairParams = params
            crosshairView = view
            runCatching { windowManager.addView(view, params) }
        } else if (!show && crosshairView != null) {
            removeOverlayView(crosshairView)
            crosshairView = null
            crosshairParams = null
        }
    }

    private fun syncTimerWindow(show: Boolean) {
        if (show && timerView == null) {
            val app = application as RedCoreApplication
            val repo = app.container.repository
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                overlayWindowType(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.START
                x = 24
                y = 260
            }
            val view = createOverlayComposeView {
                val config by repo.floatingConfig.collectAsState(initial = FloatingWindowConfig())
                RedCoreTheme {
                    FloatingTimerMiniWindow(
                        elapsedSeconds = timerSeconds,
                        isRunning = timerRunning,
                        hudOpacity = config.hudOpacity,
                        onToggleRun = { toggleTimer() },
                        onReset = {
                            timerRunning = false
                            timerJob?.cancel()
                            timerSeconds = 0
                        },
                        onDrag = { dx, dy -> dragWindow(timerView, timerParams, dx, dy) }
                    )
                }
            }
            timerParams = params
            timerView = view
            runCatching { windowManager.addView(view, params) }
        } else if (!show && timerView != null) {
            timerRunning = false
            timerJob?.cancel()
            removeOverlayView(timerView)
            timerView = null
            timerParams = null
        }
    }

    private fun toggleTimer() {
        if (timerRunning) {
            timerRunning = false
            timerJob?.cancel()
        } else {
            timerRunning = true
            timerJob?.cancel()
            timerJob = serviceScope.launch {
                while (isActive && timerRunning) {
                    delay(1000L)
                    timerSeconds++
                }
            }
        }
    }

    private fun dragWindow(
        view: View?,
        params: WindowManager.LayoutParams?,
        dx: Float,
        dy: Float
    ) {
        if (view == null || params == null) return
        params.x += dx.roundToInt()
        params.y += dy.roundToInt()
        runCatching { windowManager.updateViewLayout(view, params) }
    }

    private fun createOverlayComposeView(content: @androidx.compose.runtime.Composable () -> Unit): ComposeView {
        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setContent(content)
        }
    }

    private fun removeOverlayView(view: View?) {
        if (view != null) {
            runCatching { windowManager.removeViewImmediate(view) }
        }
    }

    private fun shutdownOverlay() {
        val app = application as? RedCoreApplication
        app?.let {
            CoroutineScope(Dispatchers.IO).launch {
                it.container.repository.updateFloatingConfig { cfg -> cfg.copy(overlayServiceActive = false) }
            }
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        timerJob?.cancel()
        removeOverlayView(dockView)
        removeOverlayView(telemetryView)
        removeOverlayView(crosshairView)
        removeOverlayView(timerView)
        dockView = null
        telemetryView = null
        crosshairView = null
        timerView = null
        lifecycleOwner.onDestroy()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.overlay_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.overlay_channel_desc)
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FloatingHudService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_redcore)
            .setContentTitle(getString(R.string.overlay_notification_title))
            .setContentText(getString(R.string.overlay_notification_text))
            .setContentIntent(openPending)
            .addAction(0, "Stop HUD", stopPending)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }
}
