package com.dynamicbeta.app.presentation.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BatteryAlert
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynamicbeta.app.core.theme.AccentAmber
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.AccentCyan
import com.dynamicbeta.app.core.theme.AccentGreen
import com.dynamicbeta.app.core.theme.AccentRed
import com.dynamicbeta.app.core.theme.ChoiceChipRow
import com.dynamicbeta.app.core.theme.CollapsibleSectionCard
import com.dynamicbeta.app.core.theme.PageHeader
import com.dynamicbeta.app.core.theme.SectionHeader
import com.dynamicbeta.app.core.theme.SurfaceCard
import com.dynamicbeta.app.core.theme.ToggleItem
import com.dynamicbeta.app.core.utils.TimeFormatter
import com.dynamicbeta.app.domain.entity.EqualizerRate
import com.dynamicbeta.app.domain.entity.HorizontalSwipeMode
import com.dynamicbeta.app.presentation.MainViewModel

@Composable
fun FeaturesScreen(viewModel: MainViewModel) {
    val settings by viewModel.settings.collectAsState()
    val music by viewModel.musicActivity.collectAsState()
    val clockTimer by viewModel.clockTimerActivity.collectAsState()
    val stopwatch by viewModel.stopwatchActivity.collectAsState()
    val nextAlarm by viewModel.nextSystemAlarmText.collectAsState()
    val battery by viewModel.batteryActivity.collectAsState()
    val bluetooth by viewModel.bluetoothActivity.collectAsState()
    val wifiConnected by viewModel.isWifiConnected.collectAsState()
    val vpnConnected by viewModel.isVpnConnected.collectAsState()
    val hotspotOn by viewModel.isHotspotEnabled.collectAsState()
    val flash by viewModel.flashlightActivity.collectAsState()
    val hasSteps by viewModel.hasStepSensor.collectAsState()
    val steps by viewModel.stepsToday.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PageHeader(
            title = "Fitur",
            subtitle = "Media, jam bawaan, dan aktivitas sistem Android resmi"
        )

        SurfaceCard {
            SectionHeader(title = "Media", subtitle = "Pemutar musik, equalizer, glow & vinyl")
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.MusicNote,
                title = "Music Island",
                subtitle = "Deteksi audio aktif, kontrol putar/jeda, lagu berikutnya & sebelumnya",
                checked = settings.musicEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(musicEnabled = v) } }
            )
            if (music != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = music!!.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(text = "${music!!.artist} · ${TimeFormatter.formatMediaTime(music!!.currentPositionMs)}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, maxLines = 1)
                    }
                    Row {
                        IconButton(onClick = { viewModel.skipMusicPrevious() }) { Icon(Icons.Rounded.SkipPrevious, "Sebelumnya") }
                        IconButton(onClick = { viewModel.toggleMusicPlayPause() }) {
                            Icon(if (music!!.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Putar atau jeda", tint = AccentGreen)
                        }
                        IconButton(onClick = { viewModel.skipMusicNext() }) { Icon(Icons.Rounded.SkipNext, "Berikutnya") }
                    }
                }
            }
            ToggleItem(
                icon = Icons.Rounded.GraphicEq,
                title = "Live Equalizer",
                subtitle = "Batang equalizer animasi saat audio sedang diputar",
                checked = settings.musicShowLiveEqualizer,
                iconTint = AccentCyan,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(musicShowLiveEqualizer = v) } }
            )
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf(EqualizerRate.FPS_30 to "30 FPS", EqualizerRate.FPS_60 to "60 FPS", EqualizerRate.SCREEN_RATE to "Layar"),
                selected = settings.equalizerRate,
                onSelected = { r -> viewModel.updateSettings { it.copy(equalizerRate = r) } }
            )
            Spacer(modifier = Modifier.height(6.dp))
            ToggleItem(
                icon = Icons.Rounded.AutoAwesome,
                title = "Artwork Glow",
                subtitle = "Cahaya dan garis tepi adaptif saat Music Island aktif",
                checked = settings.musicArtworkGlow,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(musicArtworkGlow = v, musicOutlineFromArtwork = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Album,
                title = "Vinyl Artwork",
                subtitle = "Putar ikon sampul perlahan seperti piringan hitam saat musik aktif",
                checked = settings.musicVinylArtwork,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(musicVinylArtwork = v) } }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Swipe, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                Text("Geser Horizontal", color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(modifier = Modifier.height(6.dp))
            ChoiceChipRow(
                options = listOf(HorizontalSwipeMode.CHANGE_TRACK to "Ganti Lagu", HorizontalSwipeMode.SWITCH_CARDS to "Ganti Kartu"),
                selected = settings.horizontalSwipeMode,
                onSelected = { m -> viewModel.updateSettings { it.copy(horizontalSwipeMode = m) } }
            )
        }

        SurfaceCard {
            SectionHeader(title = "Aktivitas", subtitle = "Timer, Stopwatch & Alarm Jam Bawaan Android")
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.Alarm,
                title = "Timer, Stopwatch & Alarm Bawaan",
                subtitle = "Integrasi AlarmManager sistem dan aplikasi Jam bawaan perangkat",
                checked = settings.clockTimerAlarmEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(clockTimerAlarmEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Alarm,
                title = "Hitung Mundur Alarm Berikutnya",
                subtitle = nextAlarm?.let { "Alarm sistem berikutnya: $it" } ?: "Belum ada alarm terjadwal di Jam bawaan",
                checked = settings.alarmSleepCountdownEnabled,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(alarmSleepCountdownEnabled = v) } }
            )
            if (clockTimer != null) {
                Text(
                    text = "Timer Aktif: ${clockTimer!!.appName} · ${clockTimer!!.label}",
                    color = AccentAmber,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            if (stopwatch != null) {
                Text(
                    text = "Stopwatch Aktif: ${stopwatch!!.appName} · ${stopwatch!!.displayText ?: stopwatch!!.label}",
                    color = AccentCyan,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { viewModel.startNativeClockTimer(300, "Timer 5m") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Timer 5m", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { viewModel.startStopwatch() },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Stopwatch", maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { viewModel.openNativeClockApp() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text("Buka Aplikasi Jam Bawaan")
            }
        }

        SurfaceCard {
            SectionHeader(title = "Sistem", subtitle = "Baterai, konektivitas, senter, kecerahan & gaming")
            Spacer(modifier = Modifier.height(8.dp))
            ToggleItem(
                icon = Icons.Rounded.BatteryChargingFull,
                title = "Battery Island (${battery.percentage}%)",
                subtitle = "Status pengisian AC/USB/Wireless, mA, daya W & baterai penuh",
                checked = settings.batteryEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(batteryEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.BatteryAlert,
                title = "Peringatan Baterai Lemah",
                subtitle = "Tampilkan indikator baterai lemah di Island saat <= 15%",
                checked = settings.lowBatteryAlertEnabled,
                iconTint = AccentRed,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(lowBatteryAlertEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Bluetooth,
                title = "Bluetooth Island",
                subtitle = when {
                    bluetooth.isConnected -> "Terhubung: ${bluetooth.deviceName ?: "Perangkat"}"
                    bluetooth.isEnabled -> "Bluetooth aktif · siaga"
                    else -> "Status koneksi & baterai audio Bluetooth"
                },
                checked = settings.bluetoothEnabled,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(bluetoothEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.Wifi,
                title = "Wi-Fi Island",
                subtitle = if (wifiConnected) "Wi-Fi tersambung" else "Indikator perubahan koneksi Wi-Fi",
                checked = settings.wifiEnabled,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(wifiEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.WifiTethering,
                title = "Hotspot Island",
                subtitle = if (hotspotOn) "Hotspot aktif" else "Status hotspot perangkat",
                checked = settings.hotspotEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(hotspotEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.VpnKey,
                title = "VPN Island",
                subtitle = if (vpnConnected) "VPN terhubung" else "Status sambungan VPN aktif atau terputus",
                checked = settings.vpnEnabled,
                iconTint = AccentCyan,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(vpnEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.FlashlightOn,
                title = "Flashlight Island",
                subtitle = if (flash.maxStrengthLevel > 1) "Mendukung ${flash.maxStrengthLevel} level kecerahan senter" else "Status senter ON/OFF native",
                checked = settings.flashlightEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(flashlightEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.BrightnessAuto,
                title = "Brightness Adaptif",
                subtitle = "Indikator perubahan kecerahan adaptif",
                checked = settings.adaptiveBrightnessEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(adaptiveBrightnessEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.SportsEsports,
                title = "Gaming Mode",
                subtitle = "Mode ringkas tanpa auto-expand agar tidak mengganggu kontrol game",
                checked = settings.gamingModeEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(gamingModeEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.DoNotDisturbOn,
                title = "Do Not Disturb (DND)",
                subtitle = "Indikator perubahan status Jangan Ganggu",
                checked = settings.dndEnabled,
                iconTint = AccentBlue,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(dndEnabled = v) } }
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedButton(onClick = { viewModel.toggleFlashlight() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                Text(if (flash.isOn) "Matikan Senter" else "Nyalakan Senter")
            }
        }

        CollapsibleSectionCard(
            title = "Fitur Sistem Lanjutan",
            subtitle = "NFC, Mode Dering, Mode Pesawat, USB & Penghitung Langkah"
        ) {
            ToggleItem(
                icon = Icons.Rounded.Nfc,
                title = "Status NFC",
                subtitle = "Indikator saat layanan NFC diaktifkan atau dimatikan",
                checked = settings.nfcEnabled,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(nfcEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                title = "Mode Dering (Getar Kapsul)",
                subtitle = "Dering, Getar, dan Senyap dengan efek getar kapsul",
                checked = settings.ringerModeEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(ringerModeEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.AirplanemodeActive,
                title = "Mode Pesawat",
                subtitle = "Banner status saat Mode Pesawat aktif atau mati",
                checked = settings.airplaneModeEnabled,
                iconTint = AccentAmber,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(airplaneModeEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.Rounded.BugReport,
                title = "Perangkat USB & Debugging",
                subtitle = "Status perangkat USB serta perubahan Debug USB",
                checked = settings.usbDebugEventsEnabled,
                iconTint = AccentCyan,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(usbDebugEventsEnabled = v) } }
            )
            ToggleItem(
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                title = "Penghitung Langkah Harian",
                subtitle = if (hasSteps) "Terdeteksi: $steps langkah sesi ini" else "Sensor langkah tidak tersedia",
                checked = settings.briefShowSteps,
                iconTint = AccentGreen,
                onCheckedChange = { v -> viewModel.updateSettings { it.copy(briefShowSteps = v) } }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}