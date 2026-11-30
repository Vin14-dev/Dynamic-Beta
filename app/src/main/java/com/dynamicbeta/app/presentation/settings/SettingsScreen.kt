package com.dynamicbeta.app.presentation.settings

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lens
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.dynamicbeta.app.BuildConfig
import com.dynamicbeta.app.core.theme.AccentAmber
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.AccentGreen
import com.dynamicbeta.app.core.theme.AccentRed
import com.dynamicbeta.app.core.theme.ChoiceChipRow
import com.dynamicbeta.app.core.theme.CollapsibleSectionCard
import com.dynamicbeta.app.core.theme.PageHeader
import com.dynamicbeta.app.core.theme.SectionHeader
import com.dynamicbeta.app.core.theme.SliderItem
import com.dynamicbeta.app.core.theme.StatusBadge
import com.dynamicbeta.app.core.theme.SurfaceCard
import com.dynamicbeta.app.core.theme.ToggleItem
import com.dynamicbeta.app.domain.entity.BriefClockStyle
import com.dynamicbeta.app.domain.entity.TapIdleAction
import com.dynamicbeta.app.presentation.MainViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    availableUpdateVersion: String? = null,
    onOpenUpdate: () -> Unit = {},
    onOpenAbout: () -> Unit = {},
    onFeedback: (String) -> Unit = {},
    onRequestBluetooth: () -> Unit = {},
    onRequestActivityRecognition: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsState()
    val permissions by viewModel.permissions.collectAsState()
    val installedApps by viewModel.installedApps.collectAsState()
    var showResetConfirm by remember { mutableStateOf(false) }
    var showShortcutsDialog by remember { mutableStateOf(false) }

    val coreReady = permissions.hasOverlay

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(
            title = "Pengaturan",
            subtitle = "Izin sistem, Always-On, pembaruan & tentang aplikasi"
        )

        CollapsibleSectionCard(
            title = "Permissions (${permissions.grantedCoreCount}/${permissions.totalCoreCount} Inti)",
            subtitle = "Izin minimal tanpa Notification Access, Call Permission, maupun Accessibility Service",
            initiallyExpanded = !coreReady,
            badge = {
                StatusBadge(
                    label = if (coreReady) "Granted" else "Action Required",
                    active = coreReady,
                    activeColor = AccentGreen,
                    inactiveColor = AccentRed
                )
            }
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PermissionRowItem(
                    icon = Icons.Rounded.Layers,
                    title = "Display Over Other Apps",
                    description = "Wajib untuk menampilkan Floating Dynamic Island di atas seluruh aplikasi",
                    granted = permissions.hasOverlay,
                    required = true,
                    actionLabel = if (permissions.hasOverlay) "Kelola" else "Aktifkan",
                    onAction = { viewModel.openOverlaySettings() }
                )
                PermissionRowItem(
                    icon = Icons.Rounded.Bluetooth,
                    title = "Bluetooth Permission (Android 12+)",
                    description = "Membaca nama dan baterai perangkat audio Bluetooth",
                    granted = permissions.hasBluetoothConnect,
                    required = false,
                    actionLabel = if (permissions.hasBluetoothConnect) "Info App" else "Izinkan",
                    onAction = {
                        if (permissions.hasBluetoothConnect || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                            viewModel.openAppDetailsSettings()
                        } else {
                            onRequestBluetooth()
                        }
                    }
                )
                PermissionRowItem(
                    icon = Icons.Rounded.DoNotDisturbOn,
                    title = "DND Access (Opsional)",
                    description = "Kontrol Mode Senyap dan Jangan Ganggu dari Expanded Idle",
                    granted = permissions.hasDndPolicy,
                    required = false,
                    actionLabel = if (permissions.hasDndPolicy) "Kelola" else "Aktifkan",
                    onAction = { viewModel.openDndAccessSettings() }
                )
                PermissionRowItem(
                    icon = Icons.Rounded.BrightnessHigh,
                    title = "Modify System Settings (Opsional)",
                    description = "Atur kecerahan layar dari slider Expanded Idle Controls",
                    granted = permissions.hasWriteSettings,
                    required = false,
                    actionLabel = if (permissions.hasWriteSettings) "Kelola" else "Izinkan",
                    onAction = { viewModel.openWriteSettings() }
                )
                PermissionRowItem(
                    icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                    title = "Activity Recognition (Opsional)",
                    description = "Membaca penghitung langkah harian dari sensor perangkat",
                    granted = permissions.hasActivityRecognition,
                    required = false,
                    actionLabel = if (permissions.hasActivityRecognition) "Info App" else "Izinkan",
                    onAction = {
                        if (permissions.hasActivityRecognition || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
                            viewModel.openAppDetailsSettings()
                        } else {
                            onRequestActivityRecognition()
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.VerifiedUser, null, tint = AccentGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tanpa Notification Access, tanpa izin telepon, tanpa Accessibility Service",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    )
                }
            }
        }

        SurfaceCard {
            SectionHeader(
                title = "Always-On & System",
                subtitle = "Perilaku kapsul Idle, lockscreen, auto-start & jadwal aktif"
            )
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.Lens,
                title = "Always-On Enable",
                subtitle = "Pertahankan kapsul hitam polos (#000000) saat tidak ada aktivitas",
                checked = settings.alwaysOnIdleMode,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(alwaysOnIdleMode = v) } }
            )
            SliderItem(
                title = "Hide Idle Automatically",
                valueLabel = if (settings.autoHideIdleSeconds == 0) "Mati (Selalu Tampil)" else "${settings.autoHideIdleSeconds} dtk",
                value = settings.autoHideIdleSeconds.toFloat(),
                valueRange = 0f..60f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(autoHideIdleSeconds = (v / 5f).roundToInt() * 5) } }
            )
            SliderItem(
                title = "Durasi Banner Sistem",
                valueLabel = "${settings.transientBannerSeconds} dtk",
                value = settings.transientBannerSeconds.toFloat(),
                valueRange = 3f..15f,
                onValueChange = { v -> viewModel.updateSettings { it.copy(transientBannerSeconds = v.roundToInt()) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Lock,
                title = "Lock Screen Gembok & Unlock",
                subtitle = "Ikon gembok di luar punch-hole kamera dan animasi terbuka saat dibuka",
                checked = settings.lockscreenDisplayEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(lockscreenDisplayEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.PowerSettingsNew,
                title = "Auto Start on Boot",
                subtitle = "Pulihkan Dynamic Island otomatis setelah ponsel dinyalakan ulang",
                checked = settings.autoStartOnBoot,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(autoStartOnBoot = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.SportsEsports,
                title = "Gaming Mode",
                subtitle = "Mode minimalis tanpa ekspansi otomatis saat bermain game",
                checked = settings.gamingModeEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(gamingModeEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Schedule,
                title = "Active Schedule",
                subtitle = if (settings.scheduleEnabled) "Aktif pukul ${settings.scheduleStartHour}:00 - ${settings.scheduleEndHour}:00" else "Aktif 24 jam penuh",
                checked = settings.scheduleEnabled,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(scheduleEnabled = v) } }
            )
            if (settings.scheduleEnabled) {
                SliderItem("Jam Mulai", "${settings.scheduleStartHour}:00", settings.scheduleStartHour.toFloat(), 0f..23f) { v ->
                    viewModel.updateSettings { it.copy(scheduleStartHour = v.roundToInt()) }
                }
                SliderItem("Jam Selesai", "${settings.scheduleEndHour}:00", settings.scheduleEndHour.toFloat(), 0f..23f) { v ->
                    viewModel.updateSettings { it.copy(scheduleEndHour = v.roundToInt()) }
                }
            }
        }

        SurfaceCard {
            SectionHeader(title = "General", subtitle = "Prioritas musik, tema, haptik & optimasi baterai")
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.MusicNote,
                title = "Music Priority",
                subtitle = "Musik tetap menjadi Main Island di atas timer latar belakang",
                checked = settings.preferMusicPriority,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(preferMusicPriority = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.DarkMode,
                title = "Dark Theme",
                subtitle = "Tema gelap AMOLED premium (#000000)",
                checked = settings.darkTheme,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(darkTheme = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Vibration,
                title = "Haptic Feedback",
                subtitle = "Getaran halus saat mengetuk kapsul atau pil",
                checked = settings.hapticsEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(hapticsEnabled = v) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Battery Optimization", color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                StatusBadge(label = if (permissions.isIgnoringBatteryOptimizations) "Bebas" else "Dibatasi", active = permissions.isIgnoringBatteryOptimizations)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = { viewModel.openBatteryOptimizationSettings() },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.BatteryAlert, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Buka Pengaturan Baterai")
            }
        }

        CollapsibleSectionCard(
            title = "Pengaturan Lanjutan (Brief & Quick Settings Tile)",
            subtitle = "Aksi ketuk kapsul idle, pintasan aplikasi & sembunyikan ikon peluncur"
        ) {
            SectionHeader(title = "Aksi Ketuk Kapsul Kosong")
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf(
                    TapIdleAction.NOTHING to "Mati",
                    TapIdleAction.EXPAND_BRIEF to "Brief & Kontrol",
                    TapIdleAction.OPEN_SETTINGS to "Buka App"
                ),
                selected = settings.tapIdleAction,
                onSelected = { a -> viewModel.updateSettings { it.copy(tapIdleAction = a) } }
            )
            Spacer(modifier = Modifier.height(8.dp))
            SectionHeader(title = "Gaya Jam Brief")
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf(
                    BriefClockStyle.DIGITAL to "Digital",
                    BriefClockStyle.SPLIT_DIGITS to "Split",
                    BriefClockStyle.ANALOG to "Analog"
                ),
                selected = settings.briefClockStyle,
                onSelected = { s -> viewModel.updateSettings { it.copy(briefClockStyle = s) } }
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    viewModel.loadInstalledApps()
                    showShortcutsDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.Apps, null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pintasan Aplikasi Brief (${settings.briefShortcutPackages.size}/6)")
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    viewModel.markTileRecoveryTested()
                    onFeedback("Ubin Setelan Cepat terkonfirmasi")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (settings.tileRecoveryVerified) "Ubin Setelan Cepat Terkonfirmasi" else "Konfirmasi Ubin Setelan Cepat Ditambahkan")
            }
            Spacer(modifier = Modifier.height(6.dp))
            ToggleItem(
                icon = Icons.Rounded.VisibilityOff,
                title = "Sembunyikan Ikon Peluncur",
                subtitle = if (settings.tileRecoveryVerified) "Tekan lama Ubin Setelan Cepat untuk membuka kembali aplikasi" else "Konfirmasi Ubin Setelan Cepat terlebih dahulu",
                checked = settings.launcherIconHidden,
                iconTint = AccentAmber,
                onCheckedChange = { hide -> viewModel.setLauncherIconHidden(hide) }
            )
        }

        SurfaceCard {
            SectionHeader(title = "Pembaruan & Tentang")
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onOpenUpdate,
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White)
            ) {
                Icon(Icons.Rounded.SystemUpdate, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (!availableUpdateVersion.isNullOrBlank()) {
                        "Pembaruan Tersedia ($availableUpdateVersion)"
                    } else {
                        "Periksa Pembaruan GitHub"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable(onClick = onOpenAbout)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, null, tint = AccentBlue, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "About",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Dynamic Beta v${BuildConfig.VERSION_NAME}",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Buka About",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        SurfaceCard {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Rounded.DeleteForever, null, tint = AccentRed)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Semua Pengaturan", color = AccentRed)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Semua Pengaturan") },
            text = { Text("Seluruh konfigurasi Always-On, Bubble, Text Visibility, 3 Pil, dan pintasan akan kembali ke bawaan") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllSettings()
                        showResetConfirm = false
                        onFeedback("Seluruh pengaturan dikembalikan ke default")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AccentRed, contentColor = Color.White)
                ) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Batal") } }
        )
    }

    if (showShortcutsDialog) {
        LaunchedEffect(Unit) { viewModel.loadInstalledApps() }
        AlertDialog(
            onDismissRequest = { showShortcutsDialog = false },
            title = { Text("Pilih Pintasan Aplikasi (Maks 6)") },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        val checked = app.packageName in settings.briefShortcutPackages
                        Row(
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).clickable { viewModel.toggleBriefShortcut(app.packageName) }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = { viewModel.toggleBriefShortcut(app.packageName) })
                            Column {
                                Text(text = app.label, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text(text = app.packageName, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showShortcutsDialog = false }) { Text("Selesai") } }
        )
    }
}

@Composable
private fun PermissionRowItem(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    required: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    val badgeText = when {
        granted -> "Granted"
        required -> "Action Required"
        else -> "Not Granted"
    }
    val inactiveColor = if (required) AccentRed else AccentAmber

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(icon, null, tint = if (granted) AccentGreen else inactiveColor, modifier = Modifier.size(19.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(6.dp))
            StatusBadge(label = badgeText, active = granted, activeColor = AccentGreen, inactiveColor = inactiveColor)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(text = description, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = onAction,
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (granted) MaterialTheme.colorScheme.surface else AccentBlue,
                contentColor = if (granted) MaterialTheme.colorScheme.onSurface else Color.White
            )
        ) {
            Text(text = actionLabel, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}