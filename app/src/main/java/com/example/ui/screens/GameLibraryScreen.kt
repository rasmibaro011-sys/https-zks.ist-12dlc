package com.example.ui.screens

import android.graphics.drawable.Drawable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.data.model.InstalledAppInfo
import com.example.data.model.PerformanceMode
import com.example.ui.components.CyberArmorCard
import com.example.ui.components.CyberSectionHeader
import com.example.ui.components.StatusPillBadge
import com.example.ui.theme.CarbonArmor
import com.example.ui.theme.ChakraPetchFamily
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.DiabloAmber
import com.example.ui.theme.GunmetalBorder
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RajdhaniFamily
import com.example.ui.theme.RedMagicCrimson
import com.example.ui.theme.SlateBevel
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TitaniumPlate
import com.example.ui.theme.ToxicEmerald

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameLibraryScreen(
    apps: List<InstalledAppInfo>,
    loadAppIcon: (String) -> Drawable?,
    onRefreshApps: () -> Unit,
    onTogglePin: (InstalledAppInfo) -> Unit,
    onSaveProfile: (InstalledAppInfo, PerformanceMode, Int, Boolean, Boolean) -> Unit,
    onBoostAndLaunch: (InstalledAppInfo) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var pinnedOnly by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<InstalledAppInfo?>(null) }

    val filteredApps = remember(apps, searchQuery, pinnedOnly) {
        apps.filter { app ->
            val matchesFilter = !pinnedOnly || app.isPinnedInSpace || app.isSystemGameFlagged
            val matchesQuery = searchQuery.isBlank() ||
                app.appName.contains(searchQuery, ignoreCase = true) ||
                app.packageName.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CyberSectionHeader(
                        title = "GAME SPACE LIBRARY",
                        tag = "${apps.count { it.isPinnedInSpace }} PINNED",
                        accent = RedMagicCrimson,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRefreshApps,
                        modifier = Modifier.testTag("refresh_apps_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Rescan installed apps",
                            tint = CyberCyan
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Search installed games or apps…",
                            fontFamily = RajdhaniFamily,
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = RedMagicCrimson
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RedMagicCrimson,
                        unfocusedBorderColor = GunmetalBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = TitaniumPlate,
                        unfocusedContainerColor = TitaniumPlate
                    ),
                    shape = CutCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("game_search_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !pinnedOnly,
                        onClick = { pinnedOnly = false },
                        label = {
                            Text(
                                text = "All Apps (${apps.size})",
                                fontFamily = ChakraPetchFamily,
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RedMagicCrimson.copy(alpha = 0.22f),
                            selectedLabelColor = TextPrimary,
                            containerColor = TitaniumPlate,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("filter_all_apps")
                    )
                    FilterChip(
                        selected = pinnedOnly,
                        onClick = { pinnedOnly = true },
                        label = {
                            Text(
                                text = "Game Space (${apps.count { it.isPinnedInSpace || it.isSystemGameFlagged }})",
                                fontFamily = ChakraPetchFamily,
                                fontSize = 11.sp
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyberCyan.copy(alpha = 0.22f),
                            selectedLabelColor = CyberCyan,
                            containerColor = TitaniumPlate,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.testTag("filter_pinned_games")
                    )
                }
            }
        }

        if (filteredApps.isEmpty()) {
            item {
                CyberArmorCard(modifier = Modifier.widthIn(max = 680.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = RedMagicCrimson,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "No matching apps found in this filter.",
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )
                        Text(
                            text = "Switch to All Apps to pin any installed app into your RedCore Game Space.",
                            fontFamily = RajdhaniFamily,
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredApps, key = { it.packageName }) { app ->
                GameProfileCard(
                    app = app,
                    iconDrawable = remember(app.packageName) { loadAppIcon(app.packageName) },
                    onTogglePin = { onTogglePin(app) },
                    onEditProfile = { editingApp = app },
                    onBoostAndLaunch = { onBoostAndLaunch(app) },
                    modifier = Modifier.widthIn(max = 680.dp)
                )
            }
        }
    }

    editingApp?.let { target ->
        var selectedMode by remember(target) { mutableStateOf(target.performanceMode) }
        var targetFps by remember(target) { mutableIntStateOf(target.targetFps) }
        var hudEnabled by remember(target) { mutableStateOf(target.floatingHudEnabled) }
        var crosshairEnabled by remember(target) { mutableStateOf(target.crosshairEnabled) }

        ModalBottomSheet(
            onDismissRequest = { editingApp = null },
            containerColor = CarbonArmor,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${target.appName.uppercase()} PROFILE",
                    fontFamily = ChakraPetchFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Text(
                    text = "PERFORMANCE MODE",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PerformanceMode.entries.forEach { mode ->
                        val selected = selectedMode == mode
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CutCornerShape(6.dp))
                                .clickable { selectedMode = mode },
                            color = if (selected) RedMagicCrimson.copy(alpha = 0.22f) else TitaniumPlate,
                            shape = CutCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (selected) RedMagicCrimson else GunmetalBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode.title,
                                    fontFamily = ChakraPetchFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selected) RedMagicCrimson else TextSecondary
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "TARGET FRAME CAP",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(60, 90, 120, 144).forEach { fps ->
                        val selected = targetFps == fps
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CutCornerShape(6.dp))
                                .clickable { targetFps = fps },
                            color = if (selected) CyberCyan.copy(alpha = 0.2f) else TitaniumPlate,
                            shape = CutCornerShape(6.dp),
                            border = BorderStroke(1.dp, if (selected) CyberCyan else GunmetalBorder)
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${fps}Hz",
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selected) CyberCyan else TextSecondary
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-show Floating Telemetry HUD",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Switch(
                        checked = hudEnabled,
                        onCheckedChange = { hudEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = CyberCyan
                        )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-enable Tactical Crosshair",
                        fontFamily = RajdhaniFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Switch(
                        checked = crosshairEnabled,
                        onCheckedChange = { crosshairEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ObsidianVoid,
                            checkedTrackColor = RedMagicCrimson
                        )
                    )
                }

                Button(
                    onClick = {
                        onSaveProfile(target, selectedMode, targetFps, hudEnabled, crosshairEnabled)
                        editingApp = null
                    },
                    shape = CutCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedMagicCrimson,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = "SAVE GAME PROFILE",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GameProfileCard(
    app: InstalledAppInfo,
    iconDrawable: Drawable?,
    onTogglePin: () -> Unit,
    onEditProfile: () -> Unit,
    onBoostAndLaunch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val iconBitmap = remember(iconDrawable) {
        iconDrawable?.toBitmap(width = 96, height = 96)?.asImageBitmap()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = CarbonArmor,
        shape = CutCornerShape(topStart = 14.dp, bottomEnd = 14.dp, topEnd = 4.dp, bottomStart = 4.dp),
        border = BorderStroke(
            1.dp,
            if (app.isPinnedInSpace) RedMagicCrimson.copy(alpha = 0.65f) else GunmetalBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = app.appName,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(TitaniumPlate),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = app.appName,
                            tint = RedMagicCrimson
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = app.appName,
                            fontFamily = ChakraPetchFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (app.isSystemGameFlagged) {
                            StatusPillBadge(text = "GAME", color = ToxicEmerald)
                        }
                    }
                    Text(
                        text = "${app.performanceMode.title} • ${app.targetFps}Hz • ${app.boostCount} Boosts",
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 10.sp,
                        color = CyberCyan
                    )
                }

                IconButton(
                    onClick = onTogglePin,
                    modifier = Modifier.testTag("pin_app_${app.packageName}")
                ) {
                    Icon(
                        imageVector = if (app.isPinnedInSpace) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (app.isPinnedInSpace) "Unpin from Game Space" else "Pin to Game Space",
                        tint = if (app.isPinnedInSpace) DiabloAmber else TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEditProfile,
                    shape = CutCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = TitaniumPlate,
                        contentColor = TextPrimary
                    ),
                    border = BorderStroke(1.dp, GunmetalBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("tune_app_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = CyberCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "PROFILE",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = onBoostAndLaunch,
                    shape = CutCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RedMagicCrimson,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(44.dp)
                        .testTag("launch_app_${app.packageName}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "BOOST & PLAY",
                        fontFamily = ChakraPetchFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
