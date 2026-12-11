package com.example.ui.floating

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CrosshairStyle
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.PerformanceMode
import com.example.ui.theme.CarbonArmor
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DiabloAmber
import com.example.ui.theme.GunmetalBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OverheatOrange
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.RedMagicCrimson
import com.example.ui.theme.RedMagicCrimsonDeep
import com.example.ui.theme.SlateBevel
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TitaniumPlate
import com.example.ui.theme.ToxicEmerald

fun crosshairColorAt(index: Int): Color = when (index) {
    1 -> CyberCyan
    2 -> ToxicEmerald
    3 -> DiabloAmber
    else -> RedMagicCrimson
}

@Composable
fun FloatingDockPill(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    onExpand: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "dockPulse")
    val spin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (config.turboFanActive) 1800 else 5000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "fanSpin"
    )

    Surface(
        modifier = modifier
            .alpha(config.hudOpacity)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .clip(CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp))
            .clickable(onClick = onExpand)
            .testTag("floating_dock_pill"),
        color = ObsidianVoid.copy(alpha = 0.94f),
        shape = CutCornerShape(topStart = 12.dp, bottomEnd = 12.dp, topEnd = 4.dp, bottomStart = 4.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(RedMagicCrimson, CyberCyan))
        ),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(RedMagicCrimson.copy(alpha = 0.18f), CircleShape)
                    .border(1.dp, RedMagicCrimson, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.WindPower,
                    contentDescription = "RedCore Dock",
                    tint = if (config.turboFanActive) CyberCyan else RedMagicCrimson,
                    modifier = Modifier
                        .size(14.dp)
                        .rotate(if (config.turboFanActive) spin else 0f)
                )
            }
            Column {
                Text(
                    text = "${telemetry.currentFps} FPS",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = ToxicEmerald
                )
                Text(
                    text = config.performanceMode.title,
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    color = RedMagicCrimson
                )
            }
        }
    }
}

@Composable
fun FloatingGameSpacePanel(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    isBoosting: Boolean,
    lastBoostSummary: String?,
    onSelectMode: (PerformanceMode) -> Unit,
    onQuickBoost: () -> Unit,
    onToggleTelemetryWindow: () -> Unit,
    onToggleCrosshair: () -> Unit,
    onToggleTimerWindow: () -> Unit,
    onToggleTurboFan: () -> Unit,
    onToggleTouchBoost: () -> Unit,
    onToggleDnd: () -> Unit,
    onCollapse: () -> Unit,
    onCloseOverlay: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .width((296f * config.hudScale).dp)
            .alpha(config.hudOpacity),
        color = ObsidianVoid.copy(alpha = 0.96f),
        shape = CutCornerShape(topStart = 16.dp, bottomEnd = 16.dp, topEnd = 6.dp, bottomStart = 6.dp),
        border = BorderStroke(
            width = 1.5.dp,
            brush = Brush.linearGradient(listOf(RedMagicCrimson, GunmetalBorder, CyberCyan))
        ),
        shadowElevation = 16.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Draggable Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDrag(dragAmount.x, dragAmount.y)
                        }
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.DragIndicator,
                    contentDescription = "Drag floating panel",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "REDCORE GAME SPACE",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = TextPrimary,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "${telemetry.currentFps} FPS • ${String.format("%.1f", telemetry.batteryTempCelsius)}°C • ${telemetry.pingLatencyMs.takeIf { it > 0 }?.let { "${it}ms" } ?: telemetry.networkType}",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CyberCyan,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("floating_panel_collapse")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ExpandLess,
                        contentDescription = "Collapse HUD",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onCloseOverlay,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("floating_panel_close")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close Floating HUD",
                        tint = RedMagicCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Performance Mode Selector (ECO / BALANCE / RISE / DIABLO)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PerformanceMode.entries.forEach { mode ->
                    val selected = config.performanceMode == mode
                    val accent = when (mode) {
                        PerformanceMode.ECO -> ToxicEmerald
                        PerformanceMode.BALANCE -> CyberCyan
                        PerformanceMode.RISE -> RedMagicCrimson
                        PerformanceMode.DIABLO -> DiabloAmber
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(CutCornerShape(6.dp))
                            .clickable { onSelectMode(mode) }
                            .testTag("floating_mode_${mode.name.lowercase()}"),
                        color = if (selected) accent.copy(alpha = 0.22f) else TitaniumPlate,
                        shape = CutCornerShape(6.dp),
                        border = BorderStroke(1.dp, if (selected) accent else GunmetalBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mode.title,
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = if (selected) accent else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // One-Tap Turbo Boost Action
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CutCornerShape(8.dp))
                    .clickable(enabled = !isBoosting, onClick = onQuickBoost)
                    .testTag("floating_quick_boost"),
                color = if (isBoosting) SlateBevel else RedMagicCrimsonDeep,
                shape = CutCornerShape(8.dp),
                border = BorderStroke(1.dp, RedMagicCrimson)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = "Quick Turbo Boost",
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isBoosting -> "BOOSTING CORES…"
                            lastBoostSummary != null -> lastBoostSummary
                            else -> "TURBO RAM BOOST (${telemetry.ramUsagePercent}% USED)"
                        },
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Floating Sub-Windows & RedMagic Hardware Plugins Grid
            Text(
                text = "FLOATING WINDOWS & PLUGINS",
                fontFamily = RajdhaniFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = TextSecondary,
                letterSpacing = 0.8.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FloatingPluginTile(
                    icon = Icons.Rounded.Speed,
                    label = "FPS HUD",
                    active = config.showTelemetryWindow,
                    accent = CyberCyan,
                    onClick = onToggleTelemetryWindow,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_telemetry")
                )
                FloatingPluginTile(
                    icon = Icons.Rounded.GpsFixed,
                    label = "AIM",
                    active = config.showCrosshairOverlay,
                    accent = RedMagicCrimson,
                    onClick = onToggleCrosshair,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_crosshair")
                )
                FloatingPluginTile(
                    icon = Icons.Rounded.Timer,
                    label = "TIMER",
                    active = config.showTimerWindow,
                    accent = DiabloAmber,
                    onClick = onToggleTimerWindow,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_timer")
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FloatingPluginTile(
                    icon = Icons.Rounded.WindPower,
                    label = "FAN",
                    active = config.turboFanActive,
                    accent = CyberCyan,
                    onClick = onToggleTurboFan,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_fan")
                )
                FloatingPluginTile(
                    icon = Icons.Rounded.TouchApp,
                    label = "TOUCH+",
                    active = config.touchSamplingBoost,
                    accent = ToxicEmerald,
                    onClick = onToggleTouchBoost,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_touch")
                )
                FloatingPluginTile(
                    icon = Icons.Rounded.DoNotDisturbOn,
                    label = "DND",
                    active = config.dndGameMode,
                    accent = RedMagicCrimson,
                    onClick = onToggleDnd,
                    modifier = Modifier.weight(1f).testTag("floating_toggle_dnd")
                )
            }
        }
    }
}

@Composable
private fun FloatingPluginTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(CutCornerShape(6.dp))
            .clickable(onClick = onClick),
        color = if (active) accent.copy(alpha = 0.16f) else CarbonArmor,
        shape = CutCornerShape(6.dp),
        border = BorderStroke(1.dp, if (active) accent else GunmetalBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) accent else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontFamily = ChakraPetchFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                color = if (active) TextPrimary else TextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun FloatingTelemetryMiniWindow(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val tempColor = when {
        telemetry.batteryTempCelsius >= 43f -> OverheatOrange
        telemetry.batteryTempCelsius >= 38f -> DiabloAmber
        else -> CyberCyan
    }

    Surface(
        modifier = modifier
            .alpha(config.hudOpacity)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .testTag("floating_telemetry_window"),
        color = ObsidianVoid.copy(alpha = 0.9f),
        shape = CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp, topEnd = 3.dp, bottomStart = 3.dp),
        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TelemetryMiniStat("FPS", "${telemetry.currentFps}", ToxicEmerald)
            TelemetryMiniStat("CPU", "${telemetry.cpuLoadPercent}%", RedMagicCrimson)
            TelemetryMiniStat("RAM", "${telemetry.ramUsagePercent}%", TextPrimary)
            TelemetryMiniStat("TEMP", "${String.format("%.1f", telemetry.batteryTempCelsius)}°", tempColor)
        }
    }
}

@Composable
private fun TelemetryMiniStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontFamily = RajdhaniFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.sp,
            color = TextSecondary
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = color
        )
    }
}

@Composable
fun FloatingTimerMiniWindow(
    elapsedSeconds: Int,
    isRunning: Boolean,
    hudOpacity: Float,
    onToggleRun: () -> Unit,
    onReset: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val mins = elapsedSeconds / 60
    val secs = elapsedSeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)

    Surface(
        modifier = modifier
            .alpha(hudOpacity)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            }
            .testTag("floating_timer_window"),
        color = ObsidianVoid.copy(alpha = 0.92f),
        shape = CutCornerShape(10.dp),
        border = BorderStroke(1.dp, DiabloAmber.copy(alpha = 0.8f)),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = "Match Timer",
                tint = DiabloAmber,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = timeText,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SlateBevel)
                    .clickable(onClick = onToggleRun),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isRunning) "Pause timer" else "Start timer",
                    tint = ToxicEmerald,
                    modifier = Modifier.size(15.dp)
                )
            }
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(SlateBevel)
                    .clickable(onClick = onReset),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Reset timer",
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun CrosshairReticleCanvas(
    style: CrosshairStyle,
    colorIndex: Int,
    sizeDp: Float,
    modifier: Modifier = Modifier
) {
    val color = crosshairColorAt(colorIndex)
    Canvas(
        modifier = modifier
            .size(sizeDp.dp)
            .testTag("floating_crosshair_reticle")
    ) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension / 2f
        val stroke = (size.minDimension * 0.08f).coerceIn(2f, 5f)

        when (style) {
            CrosshairStyle.DOT -> {
                drawCircle(color = color.copy(alpha = 0.25f), radius = r * 0.45f)
                drawCircle(color = color, radius = r * 0.18f)
            }
            CrosshairStyle.TACTICAL -> {
                val gap = r * 0.28f
                val len = r * 0.88f
                drawLine(color, Offset(cx - len, cy), Offset(cx - gap, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + gap, cy), Offset(cx + len, cy), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy - len), Offset(cx, cy - gap), strokeWidth = stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + len), strokeWidth = stroke, cap = StrokeCap.Round)
                drawCircle(color = color, radius = stroke * 0.7f)
            }
            CrosshairStyle.CIRCLE_DOT -> {
                drawCircle(
                    color = color,
                    radius = r * 0.72f,
                    style = Stroke(width = stroke)
                )
                drawCircle(color = color, radius = r * 0.15f)
            }
            CrosshairStyle.SNIPER -> {
                val b = r * 0.78f
                val corner = r * 0.35f
                // Top-left bracket
                drawLine(color, Offset(cx - b, cy - b), Offset(cx - b + corner, cy - b), strokeWidth = stroke)
                drawLine(color, Offset(cx - b, cy - b), Offset(cx - b, cy - b + corner), strokeWidth = stroke)
                // Top-right bracket
                drawLine(color, Offset(cx + b, cy - b), Offset(cx + b - corner, cy - b), strokeWidth = stroke)
                drawLine(color, Offset(cx + b, cy - b), Offset(cx + b, cy - b + corner), strokeWidth = stroke)
                // Bottom-left bracket
                drawLine(color, Offset(cx - b, cy + b), Offset(cx - b + corner, cy + b), strokeWidth = stroke)
                drawLine(color, Offset(cx - b, cy + b), Offset(cx - b, cy + b - corner), strokeWidth = stroke)
                // Bottom-right bracket
                drawLine(color, Offset(cx + b, cy + b), Offset(cx + b - corner, cy + b), strokeWidth = stroke)
                drawLine(color, Offset(cx + b, cy + b), Offset(cx + b, cy + b - corner), strokeWidth = stroke)
                drawCircle(color = color, radius = r * 0.12f)
            }
        }
    }
}
