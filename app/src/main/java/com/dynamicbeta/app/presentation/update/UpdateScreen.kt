package com.dynamicbeta.app.presentation.update

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dynamicbeta.app.core.theme.AccentAmber
import com.dynamicbeta.app.core.theme.AccentBlue
import com.dynamicbeta.app.core.theme.AccentGreen
import com.dynamicbeta.app.core.theme.AccentRed
import com.dynamicbeta.app.core.theme.SectionHeader
import com.dynamicbeta.app.core.theme.StatusBadge
import com.dynamicbeta.app.core.theme.SurfaceCard
import com.dynamicbeta.app.features.update.DownloadState
import com.dynamicbeta.app.features.update.GitHubReleaseService
import com.dynamicbeta.app.features.update.UpdateCheckResult
import com.dynamicbeta.app.presentation.splash.DynamicBetaLogo
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun UpdateScreen(
    viewModel: UpdateViewModel,
    onBack: () -> Unit,
    onFeedback: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val downloadState by viewModel.downloadState.collectAsState()

    LaunchedEffect(Unit) {
        if (uiState.checkResult == null && !uiState.isChecking) {
            viewModel.checkForUpdatesManual()
        }
    }

    val release = uiState.displayRelease
    val updateAvailable = uiState.availableRelease

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Kembali",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pembaruan Aplikasi",
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "GitHub Releases · ${GitHubReleaseService.GITHUB_OWNER}/${GitHubReleaseService.GITHUB_REPO}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        SurfaceCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF000000))
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    DynamicBetaLogo(width = 144.dp, height = 42.dp)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Dynamic Beta",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                when {
                    uiState.isChecking -> StatusBadge("Memeriksa GitHub...", active = true, activeColor = AccentBlue)
                    updateAvailable != null -> StatusBadge("Pembaruan Tersedia", active = true, activeColor = AccentGreen)
                    uiState.checkResult is UpdateCheckResult.UpToDate -> StatusBadge("Versi Terbaru", active = true, activeColor = AccentBlue)
                    uiState.checkResult is UpdateCheckResult.Error -> StatusBadge("Perlu Perhatian", active = false, inactiveColor = AccentAmber)
                    else -> StatusBadge("Siap Memeriksa", active = true, activeColor = AccentBlue)
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VersionBox(
                        label = "Versi Saat Ini",
                        value = "v${uiState.installedVersion}",
                        modifier = Modifier.weight(1f)
                    )
                    VersionBox(
                        label = "Versi Terbaru",
                        value = release?.tagVersion ?: "—",
                        highlight = updateAvailable != null,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!release?.publishedAt.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Tanggal Rilis: ${formatReleaseDate(release!!.publishedAt)}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
        }

        when (val result = uiState.checkResult) {
            is UpdateCheckResult.Error -> {
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, null, tint = AccentAmber, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Informasi Pemeriksaan",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = result.userMessage,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                }
            }
            is UpdateCheckResult.UpToDate -> {
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CheckCircle, null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Dynamic Beta sudah menggunakan versi terbaru",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            else -> Unit
        }

        if (release != null) {
            SurfaceCard {
                SectionHeader(
                    title = "Changelog · ${release.releaseName}",
                    subtitle = if (release.apkSizeBytes > 0L) "Ukuran APK: ${formatBytes(release.apkSizeBytes)}" else "Rilis stabil resmi GitHub"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(12.dp)
                ) {
                    Text(
                        text = release.changelog,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }

        when (val dl = downloadState) {
            is DownloadState.Downloading -> {
                SurfaceCard {
                    SectionHeader(
                        title = "Mengunduh Pembaruan",
                        subtitle = if (dl.totalBytes > 0L) {
                            "${formatBytes(dl.downloadedBytes)} / ${formatBytes(dl.totalBytes)} (${(dl.progress * 100).toInt()}%)"
                        } else {
                            "${formatBytes(dl.downloadedBytes)} diunduh"
                        }
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    if (dl.totalBytes > 0L) {
                        LinearProgressIndicator(
                            progress = { dl.progress },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            color = AccentBlue,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            color = AccentBlue,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { viewModel.cancelDownload() },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Close, null, tint = AccentRed)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Batalkan Unduhan", color = AccentRed)
                    }
                }
            }
            is DownloadState.Validating -> {
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = AccentBlue)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Memverifikasi package name dan tanda tangan APK...",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            is DownloadState.ReadyToInstall -> {
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VerifiedUser, null, tint = AccentGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APK Terverifikasi & Siap Dipasang",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Package name dan sertifikat tanda tangan cocok dengan Dynamic Beta yang terpasang",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            val launched = viewModel.installDownloadedApk(dl.filePath)
                            if (!launched) {
                                onFeedback("Aktifkan izin Pasang Aplikasi Tidak Dikenal lalu tekan Pasang lagi")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color.Black)
                    ) {
                        Icon(Icons.Rounded.InstallMobile, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Pasang Pembaruan (${dl.release.tagVersion})", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            is DownloadState.Error -> {
                SurfaceCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, null, tint = AccentRed, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Unduhan / Validasi Gagal",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dl.userMessage,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { viewModel.retryDownload() },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Coba Lagi")
                        }
                        OutlinedButton(
                            onClick = { viewModel.openGitHubReleasePage(dl.fallbackReleaseUrl) },
                            modifier = Modifier.weight(1f).defaultMinSize(minHeight = 46.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("GitHub")
                        }
                    }
                }
            }
            DownloadState.Idle -> Unit
        }

        SurfaceCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (updateAvailable != null && downloadState !is DownloadState.Downloading && downloadState !is DownloadState.Validating) {
                    if (!updateAvailable.apkDownloadUrl.isNullOrBlank()) {
                        Button(
                            onClick = { viewModel.startDownload() },
                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AccentBlue, contentColor = Color.White)
                        ) {
                            Icon(Icons.Rounded.Download, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (updateAvailable.apkSizeBytes > 0L) {
                                    "Download Update (${formatBytes(updateAvailable.apkSizeBytes)})"
                                } else {
                                    "Download Update (${updateAvailable.tagVersion})"
                                },
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Text(
                            text = "File APK belum tersedia pada aset GitHub Release ini, buka halaman GitHub Release untuk mengunduh secara manual",
                            color = AccentAmber,
                            fontSize = 12.sp
                        )
                    }
                }

                Button(
                    onClick = { viewModel.checkForUpdatesManual() },
                    enabled = !uiState.isChecking,
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    if (uiState.isChecking) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = AccentBlue)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Memeriksa Pembaruan...")
                    } else {
                        Icon(Icons.Rounded.SystemUpdate, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Check for Updates", fontWeight = FontWeight.Medium)
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.openGitHubReleasePage(release?.releaseUrl) },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 46.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("View GitHub Release")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun VersionBox(
    label: String,
    value: String,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            color = if (highlight) AccentGreen else MaterialTheme.colorScheme.onSurface,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f KB", kb)
    val mb = kb / 1024.0
    return String.format(Locale.US, "%.2f MB", mb)
}

private fun formatReleaseDate(iso: String): String {
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val date = parser.parse(iso) ?: return iso.take(10)
        SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(date)
    }.getOrDefault(iso.take(10))
}
