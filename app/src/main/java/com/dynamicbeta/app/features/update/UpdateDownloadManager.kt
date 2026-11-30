package com.dynamicbeta.app.features.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class UpdateDownloadManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    private val _downloadState = MutableStateFlow<DownloadState>(DownloadState.Idle)
    val downloadState: StateFlow<DownloadState> = _downloadState.asStateFlow()

    private var activeJob: Job? = null
    private var lastRequestedRelease: GitHubReleaseInfo? = null

    fun startDownload(release: GitHubReleaseInfo) {
        val url = release.apkDownloadUrl
        if (url.isNullOrBlank()) {
            _downloadState.value = DownloadState.Error(
                type = UpdateErrorType.NO_APK_ASSET,
                userMessage = "File APK belum dilampirkan pada rilis ini, buka halaman GitHub Release untuk detail lebih lanjut",
                fallbackReleaseUrl = release.releaseUrl
            )
            return
        }
        if (!GitHubReleaseService.isTrustedDownloadUrl(url)) {
            _downloadState.value = DownloadState.Error(
                type = UpdateErrorType.DOWNLOAD_FAILED,
                userMessage = "Sumber unduhan APK tidak berasal dari repository resmi Dynamic Beta",
                fallbackReleaseUrl = release.releaseUrl
            )
            return
        }

        activeJob?.cancel()
        lastRequestedRelease = release
        _downloadState.value = DownloadState.Downloading(0L, release.apkSizeBytes, 0f)

        activeJob = scope.launch {
            val result = performDownloadAndVerify(release, url)
            _downloadState.value = result
        }
    }

    fun cancelDownload() {
        activeJob?.cancel()
        activeJob = null
        cleanupPartialFiles()
        _downloadState.value = DownloadState.Idle
    }

    fun retryDownload() {
        val release = lastRequestedRelease ?: return
        startDownload(release)
    }

    fun resetState() {
        activeJob?.cancel()
        activeJob = null
        _downloadState.value = DownloadState.Idle
    }

    fun canInstallPackages(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun openInstallUnknownAppsSettings() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }
    }

    fun launchPackageInstaller(filePath: String): Boolean {
        val file = File(filePath)
        if (!file.exists()) return false
        if (!canInstallPackages()) {
            openInstallUnknownAppsSettings()
            return false
        }
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private suspend fun performDownloadAndVerify(
        release: GitHubReleaseInfo,
        downloadUrl: String
    ): DownloadState = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeName = "DynamicBeta-${release.normalizedVersion}.apk"
        val tempFile = File(updatesDir, "$safeName.part")
        val targetFile = File(updatesDir, safeName)

        var connection: HttpURLConnection? = null
        try {
            if (tempFile.exists()) tempFile.delete()
            connection = openFollowingGitHubRedirects(downloadUrl)
            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext DownloadState.Error(
                    type = UpdateErrorType.DOWNLOAD_FAILED,
                    userMessage = "Gagal mengunduh file APK dari GitHub Releases, silakan coba lagi",
                    fallbackReleaseUrl = release.releaseUrl
                )
            }

            val totalBytes = connection.contentLengthLong.takeIf { it > 0L } ?: release.apkSizeBytes
            var downloaded = 0L
            var lastEmitTime = 0L

            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    while (isActive) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastEmitTime >= 90L || (totalBytes > 0L && downloaded >= totalBytes)) {
                            lastEmitTime = now
                            val progress = if (totalBytes > 0L) {
                                (downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            _downloadState.value = DownloadState.Downloading(downloaded, totalBytes, progress)
                        }
                    }
                }
            }

            if (!isActive) {
                tempFile.delete()
                return@withContext DownloadState.Idle
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }

            _downloadState.value = DownloadState.Validating
            when (val verify = ApkVerifier.verifyDownloadedApk(context, targetFile)) {
                is ApkVerificationResult.Valid -> {
                    DownloadState.ReadyToInstall(targetFile.absolutePath, release)
                }
                is ApkVerificationResult.Invalid -> {
                    targetFile.delete()
                    DownloadState.Error(
                        type = verify.type,
                        userMessage = verify.userMessage,
                        fallbackReleaseUrl = release.releaseUrl
                    )
                }
            }
        } catch (e: CancellationException) {
            tempFile.delete()
            throw e
        } catch (e: IOException) {
            tempFile.delete()
            DownloadState.Error(
                type = UpdateErrorType.DOWNLOAD_FAILED,
                userMessage = "Koneksi terputus saat mengunduh pembaruan, tekan Coba Lagi untuk melanjutkan",
                fallbackReleaseUrl = release.releaseUrl
            )
        } catch (e: Exception) {
            tempFile.delete()
            DownloadState.Error(
                type = UpdateErrorType.DOWNLOAD_FAILED,
                userMessage = "Unduhan pembaruan gagal diproses, silakan coba lagi",
                fallbackReleaseUrl = release.releaseUrl
            )
        } finally {
            connection?.disconnect()
        }
    }

    private fun openFollowingGitHubRedirects(startUrl: String): HttpURLConnection {
        var currentUrl = startUrl
        repeat(5) {
            if (!GitHubReleaseService.isTrustedDownloadUrl(currentUrl)) {
                throw IOException("Untrusted redirect")
            }
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 12_000
                readTimeout = 25_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "DynamicBeta-Android-Updater")
                setRequestProperty("Accept", "application/octet-stream")
            }
            val code = conn.responseCode
            if (code in listOf(301, 302, 303, 307, 308)) {
                val next = conn.getHeaderField("Location")
                conn.disconnect()
                if (next.isNullOrBlank()) throw IOException("Empty redirect")
                currentUrl = next
            } else {
                return conn
            }
        }
        throw IOException("Too many redirects")
    }

    private fun cleanupPartialFiles() {
        val updatesDir = File(context.cacheDir, "updates")
        updatesDir.listFiles()?.forEach { f ->
            if (f.name.endsWith(".part")) f.delete()
        }
    }
}
