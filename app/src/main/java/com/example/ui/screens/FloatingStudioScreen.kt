package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrosshairStyle
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.PerformanceMode
import com.example.ui.components.CyberArmorCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.floating.CrosshairReticleCanvas
import com.example.ui.floating.FloatingDockPill
import com.example.ui.floating.FloatingGameSpacePanel
import com.example.ui.floating.FloatingTelemetryMiniWindow
import com.example.ui.floating.FloatingTimerMiniWindow
import com.example.ui.floating.crosshairColorAt
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DiabloAmber
import com.example.ui.theme.GunmetalBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.RedMagicCrimson
import com.example.ui.theme.SlateBevel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TitaniumPlate
import com.example.ui.theme.ToxicEmerald
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun FloatingStudioScreen(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    hasOverlayPermission: Boolean,
    isBoosting: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onToggleOverlayService: (Boolean) -> Unit,
    onUpdateConfig: ((FloatingWindowConfig) -> FloatingWindowConfig) -> Unit,
    onSelectMode: (PerformanceMode) -> Unit,
    onQuickBoost: () -> Unit,
    onToggleDnd: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // Interactive In-App Sandbox states
    var previewExpanded by remember { mutableStateOf(false) }
    var dockOffsetX by remember { mutableFloatStateOf(0f) }
    var dockOffsetY by remember { mutableFloatStateOf(0f) }
    var telemetryOffsetX by remember { mutableFloatStateOf(0f) }
    var telemetryOffsetY by remember { mutableFloatStateOf(0f) }
    var timerOffsetX by remember { mutableFloatStateOf(0f) }
    var timerOffsetY by remember { mutableFloatStateOf(0f) }
    var previewTimerSec by remember { mutableIntStateOf(42) }
    var previewTimerRunning by remember { mutableStateOf(false) }

    LaunchedEffect(previewTimerRunning) {
        while (previewTimerRunning) {
            delay(1000L)
            previewTimerSec++
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. System Floating Overlay Service Controller
        item {
            CyberArmorCard(
                modifier = Modifier.widthIn(max = 680.dp),
                borderBrush = Brush.linearGradient(
                    listOf(
                        if (config.overlayServiceActive) CyberCyan else RedMagicCrimson,
                        GunmetalBorder
                    )
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "FLOATING WINDOWS ENGINE",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = if (hasOverlayPermission) {
                                "System overlay permission granted. Float over any game."
                            } else {
                                "Allow 'Display over other apps' to float windows above games."
                            },
                            fontFamily = RajdhaniFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                    StatusPillBadge(
                        text = when {
                            !hasOverlayPermission -> "PERMISSION NEEDED"
                            config.overlayServiceActive -> "ACTIVE"
                            else -> "STANDBY"
                        },
                        color = when {
                            !hasOverlayPermission -> DiabloAmber
                            config.overlayServiceActive -> ToxicEmerald
                            else -> TextSecondary
                        }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (!hasOverlayPermission) {
                    Button(
                        onClick = onRequestOverlayPermission,
                        shape = CutCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RedMagicCrimson,
                            contentColor = TextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("grant_overlay_permission_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "GRANT OVERLAY ACCESS",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    Button(
                        onClick = { onToggleOverlayService(!config.overlayServiceActive) },
                        shape = CutCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (config.overlayServiceActive) SlateBevel else CyberCyan,
                            contentColor = if (config.overlayServiceActive) RedMagicCrimson else ObsidianVoid
                        ),
                        border = if (config.overlayServiceActive) BorderStroke(1.dp, RedMagicCrimson) else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("toggle_floating_service_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (config.overlayServiceActive) "STOP FLOATING WINDOWS" else "LAUNCH FLOATING WINDOWS",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // 2. Interactive Floating Window Sandbox (drag & expand live!)
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "INTERACTIVE HUD SANDBOX",
                    tag = "DRAG WINDOWS",
                    accent = CyberCyan
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Drag the floating windows below or tap the RedCore pill to expand the Game Space drawer.",
                    fontFamily = RajdhaniFamily,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .clip(CutCornerShape(12.dp))
                        .background(Color(0xFF050609))
                        .border(1.dp, GunmetalBorder, CutCornerShape(12.dp))
                ) {
                    // Tactical grid background
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 36.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            drawLine(
                                color = GunmetalBorder.copy(alpha = 0.25f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f
                            )
                            x += step
                        }
                        var y = step
                        while (y < size.height) {
                            drawLine(
                                color = GunmetalBorder.copy(alpha = 0.25f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                            y += step
                        }
                    }

                    // Crosshair preview at center
                    if (config.showCrosshairOverlay) {
                        CrosshairReticleCanvas(
                            style = config.crosshairStyle,
                            colorIndex = config.crosshairColorIndex,
                            sizeDp = config.crosshairSizeDp,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    // Floating Telemetry Mini-Window
                    if (config.showTelemetryWindow) {
                        FloatingTelemetryMiniWindow(
                            telemetry = telemetry,
                            config = config,
                            onDrag = { dx, dy ->
                                telemetryOffsetX = (telemetryOffsetX + dx).coerceIn(-20f, 220f)
                                telemetryOffsetY = (telemetryOffsetY + dy).coerceIn(-10f, 220f)
                            },
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                                .offset { IntOffset(telemetryOffsetX.roundToInt(), telemetryOffsetY.roundToInt()) }
                        )
                    }

                    // Floating Match Timer Mini-Window
                    if (config.showTimerWindow) {
                        FloatingTimerMiniWindow(
                            elapsedSeconds = previewTimerSec,
                            isRunning = previewTimerRunning,
                            hudOpacity = config.hudOpacity,
                            onToggleRun = { previewTimerRunning = !previewTimerRunning },
                            onReset = {
                                previewTimerRunning = false
                                previewTimerSec = 0
                            },
                            onDrag = { dx, dy ->
                                timerOffsetX = (timerOffsetX + dx).coerceIn(-20f, 240f)
                                timerOffsetY = (timerOffsetY + dy).coerceIn(-40f, 180f)
                            },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(10.dp)
                                .offset { IntOffset(timerOffsetX.roundToInt(), timerOffsetY.roundToInt()) }
                        )
                    }

                    // Floating Dock Pill or Expanded Game Space Drawer
                    if (previewExpanded) {
                        FloatingGameSpacePanel(
                            telemetry = telemetry,
                            config = config,
                            isBoosting = isBoosting,
                            lastBoostSummary = null,
                            onSelectMode = onSelectMode,
                            onQuickBoost = onQuickBoost,
                            onToggleTelemetryWindow = {
                                onUpdateConfig { it.copy(showTelemetryWindow = !it.showTelemetryWindow) }
                            },
                            onToggleCrosshair = {
                                onUpdateConfig { it.copy(showCrosshairOverlay = !it.showCrosshairOverlay) }
                            },
                            onToggleTimerWindow = {
                                onUpdateConfig { it.copy(showTimerWindow = !it.showTimerWindow) }
                            },
                            onToggleTurboFan = {
                                onUpdateConfig { it.copy(turboFanActive = !it.turboFanActive) }
                            },
                            onToggleTouchBoost = {
                                onUpdateConfig { it.copy(touchSamplingBoost = !it.touchSamplingBoost) }
                            },
                            onToggleDnd = { onToggleDnd(!config.dndGameMode) },
                            onCollapse = { previewExpanded = false },
                            onCloseOverlay = { previewExpanded = false },
                            onDrag = { dx, dy ->
                                dockOffsetX = (dockOffsetX + dx).coerceIn(-120f, 120f)
                                dockOffsetY = (dockOffsetY + dy).coerceIn(-40f, 40f)
                            },
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset { IntOffset(dockOffsetX.roundToInt(), dockOffsetY.roundToInt()) }
                        )
                    } else {
                        FloatingDockPill(
                            telemetry = telemetry,
                            config = config,
                            onExpand = { previewExpanded = true },
                            onDrag = { dx, dy ->
                                dockOffsetX = (dockOffsetX + dx).coerceIn(-240f, 20f)
                                dockOffsetY = (dockOffsetY + dy).coerceIn(-120f, 140f)
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .offset { IntOffset(dockOffsetX.roundToInt(), dockOffsetY.roundToInt()) }
                        )
                    }
                }
            }
        }

        // 3. Active Floating Windows Toggles & Sliders
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "FLOATING MODULES",
                    tag = "3 WINDOWS",
                    accent = RedMagicCrimson
                )
                Spacer(modifier = Modifier.height(10.dp))

                WindowModuleToggleRow(
                    icon = Icons.Rounded.Speed,
                    title = "Telemetry Monitor Window",
                    subtitle = "Floating live FPS, CPU %, RAM %, and thermal °C bar",
                    checked = config.showTelemetryWindow,
                    accent = CyberCyan,
                    testTag = "switch_telemetry_window",
                    onCheckedChange = { checked ->
                        onUpdateConfig { it.copy(showTelemetryWindow = checked) }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                WindowModuleToggleRow(
                    icon = Icons.Rounded.GpsFixed,
                    title = "Tactical Crosshair Overlay",
                    subtitle = "Pass-through center reticle for FPS & shooter titles",
                    checked = config.showCrosshairOverlay,
                    accent = RedMagicCrimson,
                    testTag = "switch_crosshair_window",
                    onCheckedChange = { checked ->
                        onUpdateConfig { it.copy(showCrosshairOverlay = checked) }
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
                WindowModuleToggleRow(
                    icon = Icons.Rounded.Timer,
                    title = "Match & Cooldown Timer",
                    subtitle = "Draggable mini stopwatch for spawn & round timing",
                    checked = config.showTimerWindow,
                    accent = DiabloAmber,
                    testTag = "switch_timer_window",
                    onCheckedChange = { checked ->
                        onUpdateConfig { it.copy(showTimerWindow = checked) }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "HUD OPACITY (${(config.hudOpacity * 100).roundToInt()}%)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Slider(
                    value = config.hudOpacity,
                    onValueChange = { value -> onUpdateConfig { it.copy(hudOpacity = value) } },
                    valueRange = 0.45f..1.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = CyberCyan,
                        activeTrackColor = CyberCyan,
                        inactiveTrackColor = SlateBevel
                    ),
                    modifier = Modifier.testTag("slider_hud_opacity")
                )

                Text(
                    text = "PANEL SCALE (${String.format("%.2f", config.hudScale)}x)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Slider(
                    value = config.hudScale,
                    onValueChange = { value -> onUpdateConfig { it.copy(hudScale = value) } },
                    valueRange = 0.85f..1.20f,
                    colors = SliderDefaults.colors(
                        thumbColor = RedMagicCrimson,
                        activeTrackColor = RedMagicCrimson,
                        inactiveTrackColor = SlateBevel
                    ),
                    modifier = Modifier.testTag("slider_hud_scale")
                )
            }
        }

        // 4. Crosshair Customization Studio
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "CROSSHAIR STUDIO",
                    tag = config.crosshairStyle.label.uppercase(),
                    accent = RedMagicCrimson
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CrosshairStyle.entries.forEach { style ->
                        val selected = config.crosshairStyle == style
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CutCornerShape(8.dp))
                                .clickable { onUpdateConfig { it.copy(crosshairStyle = style) } }
                                .testTag("crosshair_style_${style.name.lowercase()}"),
                            color = if (selected) RedMagicCrimson.copy(alpha = 0.2f) else TitaniumPlate,
                            shape = CutCornerShape(8.dp),
                            border = BorderStroke(1.dp, if (selected) RedMagicCrimson else GunmetalBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                CrosshairReticleCanvas(
                                    style = style,
                                    colorIndex = config.crosshairColorIndex,
                                    sizeDp = 24f
                                )
                                Text(
                                    text = style.label,
                                    fontFamily = RajdhaniFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selected) TextPrimary else TextSecondary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "RETICLE COLOR",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        (0..3).forEach { idx ->
                            val swatch = crosshairColorAt(idx)
                            val selected = config.crosshairColorIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) TextPrimary else GunmetalBorder,
                                        shape = CircleShape
                                    )
                                    .clickable { onUpdateConfig { it.copy(crosshairColorIndex = idx) } }
                                    .testTag("crosshair_color_$idx")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "RETICLE SIZE (${config.crosshairSizeDp.roundToInt()} dp)",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Slider(
                    value = config.crosshairSizeDp,
                    onValueChange = { value -> onUpdateConfig { it.copy(crosshairSizeDp = value) } },
                    valueRange = 22f..56f,
                    colors = SliderDefaults.colors(
                        thumbColor = crosshairColorAt(config.crosshairColorIndex),
                        activeTrackColor = crosshairColorAt(config.crosshairColorIndex),
                        inactiveTrackColor = SlateBevel
                    ),
                    modifier = Modifier.testTag("slider_crosshair_size")
                )
            }
        }
    }
}

@Composable
private fun WindowModuleToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    accent: Color,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        color = TitaniumPlate,
        shape = CutCornerShape(8.dp),
        border = BorderStroke(1.dp, if (checked) accent.copy(alpha = 0.6f) else GunmetalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(CutCornerShape(8.dp))
            .clickable { onCheckedChange(!checked) }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (checked) accent else TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = TextPrimary
                )
                Text(
                    text = subtitle,
                    fontFamily = RajdhaniFamily,
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = ObsidianVoid,
                    checkedTrackColor = accent,
                    uncheckedThumbColor = TextSecondary,
                    uncheckedTrackColor = SlateBevel
                ),
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}
