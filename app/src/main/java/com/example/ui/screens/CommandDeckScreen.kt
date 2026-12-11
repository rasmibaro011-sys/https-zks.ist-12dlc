package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.db.BoostSessionEntity
import com.example.data.model.BoostResult
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FloatingWindowConfig
import com.example.data.model.PerformanceMode
import com.example.ui.components.CyberArmorCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.FpsSparklineChart
import com.example.ui.components.StatusPillBadge
import com.example.ui.components.TelemetryStatCard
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
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TitaniumPlate
import com.example.ui.theme.ToxicEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CommandDeckScreen(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    isBoosting: Boolean,
    lastBoostResult: BoostResult?,
    recentSessions: List<BoostSessionEntity>,
    totalRamFreedMb: Int,
    totalBoostCount: Int,
    hasOverlayPermission: Boolean,
    onSelectMode: (PerformanceMode) -> Unit,
    onTurboBoost: () -> Unit,
    onToggleFloatingHud: (Boolean) -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onOpenFloatingStudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "coreFan")
    val fanRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when {
                    isBoosting -> 600
                    config.turboFanActive && config.performanceMode == PerformanceMode.DIABLO -> 1200
                    config.turboFanActive -> 2200
                    else -> 9000
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "fanSpin"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Hero Command Deck Banner
        item {
            Box(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp))
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(RedMagicCrimson, GunmetalBorder, CyberCyan)),
                        shape = CutCornerShape(topStart = 18.dp, bottomEnd = 18.dp, topEnd = 6.dp, bottomStart = 6.dp)
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_redcore_banner),
                    contentDescription = "RedCore Gaming Engine Backdrop",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianVoid.copy(alpha = 0.45f),
                                    ObsidianVoid.copy(alpha = 0.88f),
                                    ObsidianVoid.copy(alpha = 0.96f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPillBadge(
                            text = "REDCORE X1 • ${config.performanceMode.title}",
                            color = RedMagicCrimson
                        )
                        StatusPillBadge(
                            text = "${telemetry.displayMaxHz}Hz • ${telemetry.thermalStatusLabel}",
                            color = CyberCyan
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GAME SPACE CONSOLE",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = TextPrimary,
                                letterSpacing = 1.2.sp
                            )
                            Text(
                                text = "${totalBoostCount} Boosts • $totalRamFreedMb MB Total Reclaimed",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = TitaniumPlate.copy(alpha = 0.9f),
                            shape = CutCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (config.overlayServiceActive) CyberCyan else RedMagicCrimson
                            ),
                            modifier = Modifier
                                .clip(CutCornerShape(8.dp))
                                .clickable {
                                    if (!hasOverlayPermission) {
                                        onRequestOverlayPermission()
                                    } else {
                                        onToggleFloatingHud(!config.overlayServiceActive)
                                    }
                                }
                                .testTag("hero_floating_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = "Floating HUD Toggle",
                                    tint = if (config.overlayServiceActive) CyberCyan else RedMagicCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        !hasOverlayPermission -> "GRANT HUD"
                                        config.overlayServiceActive -> "HUD ON"
                                        else -> "HUD OFF"
                                    },
                                    fontFamily = ChakraPetchFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = TextPrimary
                                )
                                Switch(
                                    checked = config.overlayServiceActive && hasOverlayPermission,
                                    onCheckedChange = { checked ->
                                        if (!hasOverlayPermission) {
                                            onRequestOverlayPermission()
                                        } else {
                                            onToggleFloatingHud(checked)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = ObsidianVoid,
                                        checkedTrackColor = CyberCyan,
                                        uncheckedThumbColor = TextSecondary,
                                        uncheckedTrackColor = SlateBevel
                                    ),
                                    modifier = Modifier.height(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Turbo Reactor & Cooling Fan Core
        item {
            CyberArmorCard(
                modifier = Modifier.widthIn(max = 680.dp),
                borderBrush = Brush.linearGradient(
                    listOf(RedMagicCrimson.copy(alpha = 0.8f), CyberCyan.copy(alpha = 0.5f))
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clip(CircleShape)
                            .border(
                                width = 2.dp,
                                brush = Brush.sweepGradient(
                                    listOf(RedMagicCrimson, CyberCyan, RedMagicCrimson)
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_turbo_core),
                            contentDescription = "RedCore Cooling Turbofan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(fanRotation)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WindPower,
                                contentDescription = null,
                                tint = if (config.turboFanActive) CyberCyan else TextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (config.turboFanActive) "TURBOFAN ACTIVE" else "FAN STANDBY",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (config.turboFanActive) CyberCyan else TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${telemetry.ramUsedMb} / ${telemetry.ramTotalMb} MB RAM (${telemetry.ramUsagePercent}%)",
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 12.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = lastBoostResult?.let {
                                "Last Boost: +${it.ramFreedMb} MB freed • ${it.processesCleared} trimmed"
                            } ?: "Ready to purge background memory & prioritize game threads",
                            fontFamily = RajdhaniFamily,
                            fontSize = 13.sp,
                            color = if (lastBoostResult != null) ToxicEmerald else TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onTurboBoost,
                        enabled = !isBoosting,
                        shape = CutCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RedMagicCrimson,
                            contentColor = TextPrimary,
                            disabledContainerColor = SlateBevel
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("turbo_boost_button")
                    ) {
                        if (isBoosting) {
                            CircularProgressIndicator(
                                color = CyberCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "OPTIMIZING CORES…",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ENGAGE TURBO BOOST",
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Button(
                        onClick = onOpenFloatingStudio,
                        shape = CutCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TitaniumPlate,
                            contentColor = CyberCyan
                        ),
                        border = BorderStroke(1.dp, CyberCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("open_floating_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = "Open Floating Studio",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // 3. 4-Stage Performance Mode Selector
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "PERFORMANCE ENGINE",
                    tag = config.performanceMode.tag,
                    accent = RedMagicCrimson
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                .clip(CutCornerShape(8.dp))
                                .clickable { onSelectMode(mode) }
                                .testTag("mode_card_${mode.name.lowercase()}"),
                            color = if (selected) accent.copy(alpha = 0.2f) else TitaniumPlate,
                            shape = CutCornerShape(8.dp),
                            border = BorderStroke(1.5.dp, if (selected) accent else GunmetalBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = mode.title,
                                    fontFamily = ChakraPetchFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (selected) accent else TextPrimary,
                                    maxLines = 1
                                )
                                Text(
                                    text = mode.tag,
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = 9.sp,
                                    color = if (selected) TextPrimary else TextMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = config.performanceMode.description,
                    fontFamily = RajdhaniFamily,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }

        // 4. Live Hardware Telemetry Grid + FPS Sparkline
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "REAL-TIME TELEMETRY",
                    tag = "${telemetry.currentFps} FPS LIVE",
                    accent = ToxicEmerald
                )
                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    color = TitaniumPlate,
                    shape = CutCornerShape(10.dp),
                    border = BorderStroke(1.dp, GunmetalBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "FRAME PACING WAVEFORM",
                                fontFamily = RajdhaniFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                            Text(
                                text = "${telemetry.currentFps} / ${telemetry.displayMaxHz} Hz",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = ToxicEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        FpsSparklineChart(
                            history = telemetry.fpsHistory,
                            maxHz = telemetry.displayMaxHz,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryStatCard(
                        label = "CPU LOAD",
                        value = "${telemetry.cpuLoadPercent}%",
                        subValue = if (telemetry.cpuClockMhz > 0) "${telemetry.cpuCores} Cores • ${telemetry.cpuClockMhz} MHz" else "${telemetry.cpuCores} Active Cores",
                        icon = Icons.Rounded.Speed,
                        accent = RedMagicCrimson,
                        progress = telemetry.cpuLoadPercent / 100f,
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        label = "MEMORY",
                        value = "${telemetry.ramUsagePercent}%",
                        subValue = "${telemetry.ramUsedMb}/${telemetry.ramTotalMb} MB",
                        icon = Icons.Rounded.Memory,
                        accent = CyberCyan,
                        progress = telemetry.ramUsagePercent / 100f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val tempAccent = when {
                    telemetry.batteryTempCelsius >= 43f -> OverheatOrange
                    telemetry.batteryTempCelsius >= 38f -> DiabloAmber
                    else -> CyberCyan
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TelemetryStatCard(
                        label = "THERMAL",
                        value = "${String.format("%.1f", telemetry.batteryTempCelsius)}°C",
                        subValue = "Batt ${telemetry.batteryPercent}% • ${telemetry.thermalStatusLabel}",
                        icon = Icons.Rounded.Thermostat,
                        accent = tempAccent,
                        progress = ((telemetry.batteryTempCelsius - 20f) / 35f).coerceIn(0.1f, 1f),
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryStatCard(
                        label = "NETWORK",
                        value = if (telemetry.pingLatencyMs > 0) "${telemetry.pingLatencyMs} ms" else telemetry.networkType,
                        subValue = "${telemetry.networkType} • ${if (config.networkStabilityMode) "SHIELD ON" else "STANDARD"}",
                        icon = Icons.Rounded.NetworkCheck,
                        accent = ToxicEmerald,
                        progress = if (telemetry.pingLatencyMs > 0) (1f - (telemetry.pingLatencyMs / 200f)).coerceIn(0.15f, 1f) else 0.25f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Recent Boost Session Logs
        item {
            CyberSectionHeader(
                title = "BOOST HISTORY LOG",
                tag = "${recentSessions.size} RUNS",
                accent = CyberCyan,
                modifier = Modifier.widthIn(max = 680.dp)
            )
        }

        if (recentSessions.isEmpty()) {
            item {
                CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                    Text(
                        text = "No boost runs recorded yet. Tap ENGAGE TURBO BOOST above to optimize background processes and log memory gains.",
                        fontFamily = RajdhaniFamily,
                        fontSize = 14.sp,
                        color = TextSecondary
                    )
                }
            }
        } else {
            items(recentSessions.take(5), key = { it.id }) { session ->
                Surface(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxWidth(),
                    color = CarbonArmor,
                    shape = CutCornerShape(8.dp),
                    border = BorderStroke(1.dp, GunmetalBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.appName,
                                fontFamily = ChakraPetchFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${session.modeUsed} • ${String.format("%.1f", session.tempCelsius)}°C • ${formatTimestamp(session.timestamp)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                        Surface(
                            color = ToxicEmerald.copy(alpha = 0.14f),
                            shape = CutCornerShape(6.dp),
                            border = BorderStroke(1.dp, ToxicEmerald.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "+${session.ramFreedMb} MB",
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = ToxicEmerald,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTimestamp(millis: Long): String {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return formatter.format(Date(millis))
}
