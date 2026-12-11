package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.CommandDeckScreen
import com.example.ui.screens.FloatingStudioScreen
import com.example.ui.screens.GameLibraryScreen
import com.example.ui.screens.PluginsScreen
import com.example.ui.theme.CarbonArmor
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RedCoreTheme
import com.example.ui.theme.RedMagicCrimson
import com.example.ui.theme.SlateBevel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private const val ROUTE_CONSOLE = "console"
private const val ROUTE_FLOATING_HUD = "floating_hud"
private const val ROUTE_GAMES = "games"
private const val ROUTE_PLUGINS = "plugins"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navTabs = listOf(
    NavTab(ROUTE_CONSOLE, "Console", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_console"),
    NavTab(ROUTE_FLOATING_HUD, "Float HUD", Icons.Rounded.Layers, Icons.Outlined.Layers, "nav_floating_hud"),
    NavTab(ROUTE_GAMES, "Games", Icons.Rounded.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    NavTab(ROUTE_PLUGINS, "Plugins", Icons.Rounded.Extension, Icons.Outlined.Extension, "nav_plugins")
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels { MainViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RedCoreTheme {
                RedCoreAppShell(
                    viewModel = viewModel,
                    onKeepScreenOnChanged = { keepOn ->
                        if (keepOn) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun RedCoreAppShell(
    viewModel: MainViewModel,
    onKeepScreenOnChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val config by viewModel.floatingConfig.collectAsStateWithLifecycle()
    val apps by viewModel.apps.collectAsStateWithLifecycle()
    val recentSessions by viewModel.recentSessions.collectAsStateWithLifecycle()
    val totalRamFreedMb by viewModel.totalRamFreedMb.collectAsStateWithLifecycle()
    val totalBoostCount by viewModel.totalBoostCount.collectAsStateWithLifecycle()
    val isBoosting by viewModel.isBoosting.collectAsStateWithLifecycle()
    val lastBoostResult by viewModel.lastBoostResult.collectAsStateWithLifecycle()
    val hasOverlayPermission by viewModel.hasOverlayPermission.collectAsStateWithLifecycle()
    val hasDndAccess by viewModel.hasDndAccess.collectAsStateWithLifecycle()
    val statusBannerMessage by viewModel.statusBannerMessage.collectAsStateWithLifecycle()

    LaunchedEffect(config.keepScreenOn) {
        onKeepScreenOnChanged(config.keepScreenOn)
    }

    LaunchedEffect(statusBannerMessage) {
        statusBannerMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    // Refresh permissions whenever returning from Android System Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
                viewModel.refreshApps()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Even if notification permission is denied, user can still toggle overlay service
        viewModel.toggleFloatingHudService(true)
    }

    val requestOverlayPermission = {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    val requestDndAccess = {
        val intent = Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        context.startActivity(intent)
    }

    val startOrStopOverlay: (Boolean) -> Unit = { start ->
        if (start && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.toggleFloatingHudService(true)
            }
        } else {
            viewModel.toggleFloatingHudService(start)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianVoid,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = CarbonArmor,
                        tonalElevation = 0.dp
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label.uppercase(),
                                        fontFamily = ChakraPetchFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RedMagicCrimson,
                                    selectedTextColor = TextPrimary,
                                    indicatorColor = SlateBevel,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = CarbonArmor
                    ) {
                        navTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        fontFamily = ChakraPetchFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RedMagicCrimson,
                                    selectedTextColor = CyberCyan,
                                    indicatorColor = SlateBevel,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_CONSOLE
                    ) {
                        composable(ROUTE_CONSOLE) {
                            CommandDeckScreen(
                                telemetry = telemetry,
                                config = config,
                                isBoosting = isBoosting,
                                lastBoostResult = lastBoostResult,
                                recentSessions = recentSessions,
                                totalRamFreedMb = totalRamFreedMb,
                                totalBoostCount = totalBoostCount,
                                hasOverlayPermission = hasOverlayPermission,
                                onSelectMode = viewModel::setPerformanceMode,
                                onTurboBoost = { viewModel.triggerTurboBoost() },
                                onToggleFloatingHud = startOrStopOverlay,
                                onRequestOverlayPermission = requestOverlayPermission,
                                onOpenFloatingStudio = { navigateToTab(ROUTE_FLOATING_HUD) }
                            )
                        }
                        composable(ROUTE_FLOATING_HUD) {
                            FloatingStudioScreen(
                                telemetry = telemetry,
                                config = config,
                                hasOverlayPermission = hasOverlayPermission,
                                isBoosting = isBoosting,
                                onRequestOverlayPermission = requestOverlayPermission,
                                onToggleOverlayService = startOrStopOverlay,
                                onUpdateConfig = viewModel::updateFloatingConfig,
                                onSelectMode = viewModel::setPerformanceMode,
                                onQuickBoost = { viewModel.triggerTurboBoost() },
                                onToggleDnd = viewModel::toggleDndMode
                            )
                        }
                        composable(ROUTE_GAMES) {
                            GameLibraryScreen(
                                apps = apps,
                                loadAppIcon = viewModel::loadAppIcon,
                                onRefreshApps = viewModel::refreshApps,
                                onTogglePin = viewModel::togglePinApp,
                                onSaveProfile = viewModel::saveGameProfile,
                                onBoostAndLaunch = { app ->
                                    viewModel.triggerTurboBoost(targetApp = app, launchAfterBoost = true)
                                }
                            )
                        }
                        composable(ROUTE_PLUGINS) {
                            PluginsScreen(
                                telemetry = telemetry,
                                config = config,
                                hasDndAccess = hasDndAccess,
                                onUpdateConfig = viewModel::updateFloatingConfig,
                                onToggleDnd = viewModel::toggleDndMode,
                                onRequestDndAccess = requestDndAccess
                            )
                        }
                    }
                }
            }
        }
    }
}
