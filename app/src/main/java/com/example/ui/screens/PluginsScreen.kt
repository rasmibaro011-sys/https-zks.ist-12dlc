package com.example.ui.screens

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WindPower
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceTelemetry
import com.example.data.model.FloatingWindowConfig
import com.example.ui.components.CyberArmorCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.StatusPillBadge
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

@Composable
fun PluginsScreen(
    telemetry: DeviceTelemetry,
    config: FloatingWindowConfig,
    hasDndAccess: Boolean,
    onUpdateConfig: ((FloatingWindowConfig) -> FloatingWindowConfig) -> Unit,
    onToggleDnd: (Boolean) -> Unit,
    onRequestDndAccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "REDCORE HARDWARE PLUGINS",
                    tag = "ESPORTS SUITE",
                    accent = RedMagicCrimson
                )
                Spacer(modifier = Modifier.height(10.dp))

                PluginSwitchCard(
                    icon = Icons.Rounded.WindPower,
                    title = "Ice-Core Cooling Fan Mode",
                    subtitle = "Maximizes thermal headroom indicator & active cooling HUD state",
                    checked = config.turboFanActive,
                    accent = CyberCyan,
                    testTag = "plugin_turbo_fan",
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(turboFanActive = checked) } }
                )
                Spacer(modifier = Modifier.height(8.dp))

                PluginSwitchCard(
                    icon = Icons.Rounded.TouchApp,
                    title = "Hyper-Touch Response Boost",
                    subtitle = "High-frequency touch & frame pacing priority during gameplay",
                    checked = config.touchSamplingBoost,
                    accent = ToxicEmerald,
                    testTag = "plugin_touch_boost",
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(touchSamplingBoost = checked) } }
                )
                Spacer(modifier = Modifier.height(8.dp))

                PluginSwitchCard(
                    icon = Icons.Rounded.NetworkCheck,
                    title = "Low-Latency Network Shield",
                    subtitle = "Live ICMP/TCP ping diagnostics (${if (telemetry.pingLatencyMs > 0) "${telemetry.pingLatencyMs} ms" else telemetry.networkType})",
                    checked = config.networkStabilityMode,
                    accent = CyberCyan,
                    testTag = "plugin_network_shield",
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(networkStabilityMode = checked) } }
                )
                Spacer(modifier = Modifier.height(8.dp))

                PluginSwitchCard(
                    icon = Icons.Rounded.BrightnessHigh,
                    title = "Keep Display Awake",
                    subtitle = "Prevents screen dimming or sleep while monitoring in Game Space",
                    checked = config.keepScreenOn,
                    accent = DiabloAmber,
                    testTag = "plugin_keep_awake",
                    onCheckedChange = { checked -> onUpdateConfig { it.copy(keepScreenOn = checked) } }
                )
            }
        }

        // Do Not Disturb System Integration Card
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberSectionHeader(
                        title = "DO NOT DISTURB LOCK",
                        accent = RedMagicCrimson,
                        modifier = Modifier.weight(1f)
                    )
                    StatusPillBadge(
                        text = if (hasDndAccess) "SYSTEM LINKED" else "ACCESS NEEDED",
                        color = if (hasDndAccess) ToxicEmerald else DiabloAmber
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Silences incoming pop-up notifications while Turbo Boost or Floating Game Space is active.",
                    fontFamily = RajdhaniFamily,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (!hasDndAccess) {
                    Button(
                        onClick = onRequestDndAccess,
                        shape = CutCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TitaniumPlate,
                            contentColor = DiabloAmber
                        ),
                        border = BorderStroke(1.dp, DiabloAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("grant_dnd_access_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ENABLE DND POLICY ACCESS",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    PluginSwitchCard(
                        icon = Icons.Rounded.DoNotDisturbOn,
                        title = "Game Immersion DND",
                        subtitle = "Priority-only interruptions active during gaming sessions",
                        checked = config.dndGameMode,
                        accent = RedMagicCrimson,
                        testTag = "plugin_dnd_switch",
                        onCheckedChange = onToggleDnd
                    )
                }
            }
        }

        // Hardware Diagnostics Spec Sheet
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                CyberSectionHeader(
                    title = "DEVICE HARDWARE TELEMETRY",
                    tag = "LIVE SPECS",
                    accent = CyberCyan
                )
                Spacer(modifier = Modifier.height(10.dp))

                HardwareSpecRow("Device Model", "${Build.MANUFACTURER.uppercase()} ${Build.MODEL}")
                HardwareSpecRow("Android OS", "Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
                HardwareSpecRow("Processor Cores", "${telemetry.cpuCores} Logical Cores (${Build.SUPPORTED_ABIS.firstOrNull() ?: "ARM64"})")
                HardwareSpecRow("Display Max Refresh", "${telemetry.displayMaxHz} Hz")
                HardwareSpecRow("System Memory", "${telemetry.ramTotalMb} MB Total (${telemetry.ramUsedMb} MB Used)")
                HardwareSpecRow("Battery & Thermal", "${telemetry.batteryPercent}% • ${String.format("%.1f", telemetry.batteryTempCelsius)}°C (${telemetry.thermalStatusLabel})")
                HardwareSpecRow("Active Network", "${telemetry.networkType} (${if (telemetry.pingLatencyMs > 0) "${telemetry.pingLatencyMs} ms" else "Checking"})")
            }
        }
    }
}

@Composable
private fun PluginSwitchCard(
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

@Composable
private fun HardwareSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = RajdhaniFamily,
            fontSize = 13.sp,
            color = TextSecondary
        )
        Text(
            text = value,
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = TextPrimary
        )
    }
}
