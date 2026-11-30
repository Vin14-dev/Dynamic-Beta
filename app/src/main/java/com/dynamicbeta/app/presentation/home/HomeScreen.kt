package com.dynamicbeta.app.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lens
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynamicbeta.app.core.theme.AccentAmber
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.AccentGreen
import com.dynamicbeta.app.core.theme.AccentRed
import com.dynamicbeta.app.core.theme.BorderDark
import com.dynamicbeta.app.core.theme.ChoiceChipRow
import com.dynamicbeta.app.core.theme.PageHeader
import com.dynamicbeta.app.core.theme.SectionHeader
import com.dynamicbeta.app.core.theme.StatusBadge
import com.dynamicbeta.app.core.theme.SurfaceCard
import com.dynamicbeta.app.core.theme.ToggleItem
import com.dynamicbeta.app.domain.entity.IslandOrientation
import com.dynamicbeta.app.domain.entity.LandscapeBehavior
import com.dynamicbeta.app.domain.entity.LandscapeSide
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandCallbacks
import com.dynamicbeta.app.island.LandscapeLayout
import com.dynamicbeta.app.island.PortraitLayout
import com.dynamicbeta.app.presentation.MainViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    availableUpdateVersion: String? = null,
    onOpenUpdate: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onNavigateTab: (Int) -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val islandState by viewModel.islandState.collectAsState()
    val isServiceRunning by viewModel.isServiceRunning.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val steps by viewModel.stepsToday.collectAsState()
    val battery by viewModel.batteryActivity.collectAsState()
    val nextAlarm by viewModel.nextSystemAlarmText.collectAsState()
    val flash by viewModel.flashlightActivity.collectAsState()

    var previewOrientation by remember { mutableStateOf(IslandOrientation.PORTRAIT) }

    val activeTitle = when {
        islandState.isBriefIdleExpanded -> "Brief Expanded Idle"
        islandState.primaryActivity is IslandActivity.Idle -> "Idle Mode · Kapsul Hitam Polos"
        islandState.primaryActivity is IslandActivity.Alarm -> "Alarm Jam Bawaan"
        islandState.primaryActivity is IslandActivity.Timer -> "Timer / Stopwatch"
        islandState.primaryActivity is IslandActivity.Music -> "Music Island Aktif"
        islandState.primaryActivity is IslandActivity.Hotspot -> "Hotspot Island Aktif"
        islandState.primaryActivity is IslandActivity.Flashlight -> "Flashlight Island"
        islandState.primaryActivity is IslandActivity.Battery -> "Battery Island"
        islandState.primaryActivity is IslandActivity.Bluetooth -> "Bluetooth Island"
        islandState.primaryActivity is IslandActivity.SystemEvent -> "Peristiwa Sistem"
        islandState.primaryActivity is IslandActivity.Lockscreen -> "Indikator Lockscreen"
        else -> "Dynamic Beta"
    }

    val callbacks = IslandCallbacks(
        onToggleExpand = { viewModel.toggleDisplayMode() },
        onCollapse = { viewModel.collapseIsland() },
        onTapSecondaryBubble = { viewModel.openRightPill() },
        onTapLeftPill = { viewModel.openLeftPill() },
        onMusicPlayPause = { viewModel.toggleMusicPlayPause() },
        onMusicNext = { viewModel.skipMusicNext() },
        onMusicPrevious = { viewModel.skipMusicPrevious() },
        onMusicSeekFraction = { viewModel.seekMusicFraction(it) },
        onTimerPauseResume = { viewModel.toggleTimerPauseResume() },
        onTimerDismiss = { viewModel.dismissTimer() },
        onStopwatchPauseResume = { viewModel.toggleStopwatchPauseResume() },
        onStopwatchDismiss = { viewModel.dismissStopwatch() },
        onOpenClockApp = { viewModel.openNativeClockApp() },
        onFlashlightToggle = { viewModel.toggleFlashlight() },
        onFlashlightStrength = { viewModel.setFlashlightStrength(it) },
        onBriefVolumeChange = { viewModel.controlsHelper.setMediaVolumeFraction(it) },
        onBriefBrightnessChange = { viewModel.controlsHelper.setScreenBrightnessFraction(it) },
        onBriefToggleRinger = { viewModel.controlsHelper.cycleRingerMode() },
        onBriefToggleDnd = { viewModel.controlsHelper.toggleDnd() },
        onLaunchShortcutApp = { viewModel.controlsHelper.launchApp(it) },
        onTriggerPendingIntent = { viewModel.openPendingIntent(it) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(
            title = "Dynamic Beta",
            subtitle = activeTitle,
            trailing = {
                StatusBadge(
                    label = if (isServiceRunning) "Aktif" else "Nonaktif",
                    active = isServiceRunning
                )
            }
        )

        if (!availableUpdateVersion.isNullOrBlank()) {
            SurfaceCard(modifier = Modifier.clickable(onClick = onOpenUpdate)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.SystemUpdate, null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Pembaruan Tersedia ($availableUpdateVersion)",
                                color = MaterialTheme.colorScheme.onSurface,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Ketuk untuk melihat changelog dan mengunduh dari GitHub Releases",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 11.sp
                            )
                        }
                    }
                    StatusBadge(label = "Update", active = true, activeColor = AccentGreen)
                }
            }
        }

        if (!permissions.hasOverlay) {
            SurfaceCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Izin Overlay Diperlukan",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Izinkan Display Over Other Apps agar Dynamic Island tampil di atas seluruh aplikasi",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { viewModel.openOverlaySettings() },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White)
                ) {
                    Text("Aktifkan Overlay")
                }
            }
        }

        SurfaceCard {
            SectionHeader(title = "Pratinjau Langsung", subtitle = "Ketuk kapsul atau pil kiri dan kanan untuk mencoba multitasking 3 Pil")
            Spacer(modifier = Modifier.height(10.dp))
            ChoiceChipRow(
                options = listOf(IslandOrientation.PORTRAIT to "Portrait", IslandOrientation.LANDSCAPE to "Landscape"),
                selected = previewOrientation,
                onSelected = { previewOrientation = it }
            )
            Spacer(modifier = Modifier.height(12.dp))
            val align = when {
                previewOrientation == IslandOrientation.PORTRAIT -> Alignment.TopCenter
                settings.landscapeSide == LandscapeSide.LEFT -> Alignment.TopStart
                else -> Alignment.TopEnd
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0C0D10))
                    .border(1.dp, BorderDark, RoundedCornerShape(18.dp))
                    .padding(12.dp),
                contentAlignment = align
            ) {
                if (previewOrientation == IslandOrientation.LANDSCAPE && settings.landscapeBehavior == LandscapeBehavior.SIDE) {
                    LandscapeLayout(
                        state = islandState.copy(orientation = IslandOrientation.LANDSCAPE),
                        settings = settings,
                        stepsToday = steps,
                        batteryPercent = battery.percentage,
                        nextAlarmText = nextAlarm,
                        isFlashlightOn = flash.isOn,
                        controlsHelper = viewModel.controlsHelper,
                        callbacks = callbacks
                    )
                } else {
                    PortraitLayout(
                        state = islandState.copy(orientation = IslandOrientation.PORTRAIT),
                        settings = settings,
                        stepsToday = steps,
                        batteryPercent = battery.percentage,
                        nextAlarmText = nextAlarm,
                        isFlashlightOn = flash.isOn,
                        controlsHelper = viewModel.controlsHelper,
                        callbacks = callbacks
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssistChip(onClick = { viewModel.previewDemoThreePills() }, label = { Text("3 Pil") })
                AssistChip(onClick = { viewModel.clearDemoThreePills() }, label = { Text("Reset Demo") })
                AssistChip(onClick = { viewModel.startNativeClockTimer(180, "Timer", launchClockApp = false) }, label = { Text("Timer") })
                AssistChip(onClick = { viewModel.startStopwatch() }, label = { Text("Stopwatch") })
                AssistChip(onClick = { viewModel.showBatteryInIsland() }, label = { Text("Baterai") })
                AssistChip(onClick = { viewModel.previewDemoUnlock() }, label = { Text("Gembok") })
                AssistChip(onClick = { viewModel.previewDemoRingerShake() }, label = { Text("Dering") })
            }
        }

        SurfaceCard {
            SectionHeader(title = "Kontrol Cepat & Status Sistem")
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.PowerSettingsNew,
                title = "Aktifkan Dynamic Island",
                subtitle = if (permissions.hasOverlay) "Layanan overlay utama berjalan stabil" else "Memerlukan izin Display Over Other Apps",
                checked = settings.isIslandEnabled && isServiceRunning,
                iconTint = if (isServiceRunning) AccentGreen else MaterialTheme.colorScheme.onSurface,
                onCheckedChange = { enabled ->
                    if (!viewModel.setIslandEnabled(enabled)) viewModel.openOverlaySettings()
                }
            )
            ToggleItem(
                icon = Icons.Rounded.Lens,
                title = "Always-On Idle Mode",
                subtitle = "Pertahankan kapsul hitam polos (#000000) saat idle",
                checked = settings.alwaysOnIdleMode,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(alwaysOnIdleMode = v) } }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusTile("Overlay", permissions.hasOverlay, Modifier.weight(1f))
                StatusTile("Always-On", settings.alwaysOnIdleMode, Modifier.weight(1f))
                StatusTile("3 Pil", settings.multiActivityPillsEnabled, Modifier.weight(1f))
                StatusTile("Bluetooth", permissions.hasBluetoothConnect, Modifier.weight(1f))
            }
        }

        SurfaceCard {
            SectionHeader(
                title = "Ringkasan & Pintasan",
                subtitle = "Aktivitas aktif: ${islandState.activeCardCount} · Antrean aktivitas: ${islandState.queuedActivityCount}"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickNavTile(Icons.Rounded.Widgets, "Fitur", "Media, Aktivitas, Sistem", AccentGreen, Modifier.weight(1f)) { onNavigateTab(1) }
                QuickNavTile(Icons.Rounded.Palette, "Tampilan", "Bubble, 3 Pil & Animasi", AccentBlue, Modifier.weight(1f)) { onNavigateTab(2) }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickNavTile(Icons.Rounded.Settings, "Pengaturan", "${permissions.grantedCoreCount}/${permissions.totalCoreCount} Izin · Update", AccentAmber, Modifier.weight(1f)) { onNavigateTab(3) }
                QuickNavTile(Icons.Rounded.Info, "About", "Dynamic Beta v1.2.1", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f)) { onOpenAbout() }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun QuickNavTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .defaultMinSize(minHeight = 76.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(text = subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StatusTile(label: String, active: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (active) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
            contentDescription = null,
            tint = if (active) AccentGreen else AccentRed,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}