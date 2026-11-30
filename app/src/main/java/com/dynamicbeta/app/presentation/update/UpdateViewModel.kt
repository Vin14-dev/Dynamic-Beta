package com.dynamicbeta.app.presentation.update

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dynamicbeta.app.BuildConfig
import com.dynamicbeta.app.DynamicBetaApplication
import com.dynamicbeta.app.features.update.DownloadState
import com.dynamicbeta.app.features.update.GitHubReleaseInfo
import com.dynamicbeta.app.features.update.GitHubReleaseService
import com.dynamicbeta.app.features.update.UpdateCheckResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UpdateUiState(
    val installedVersion: String = BuildConfig.VERSION_NAME,
    val isChecking: Boolean = false,
    val checkResult: UpdateCheckResult? = null,
    val hasStartedInitialCheck: Boolean = false
) {
    val availableRelease: GitHubReleaseInfo?
        get() = (checkResult as? UpdateCheckResult.UpdateAvailable)?.release

    val displayRelease: GitHubReleaseInfo?
        get() = when (val r = checkResult) {
            is UpdateCheckResult.UpdateAvailable -> r.release
            is UpdateCheckResult.UpToDate -> r.latestRelease
            else -> null
        }

    val isUpdateAvailable: Boolean
        get() = checkResult is UpdateCheckResult.UpdateAvailable
}

class UpdateViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as DynamicBetaApplication
    private val updateChecker = app.updateChecker
    private val downloadManager = app.updateDownloadManager

    private val _uiState = MutableStateFlow(UpdateUiState())
    val uiState: StateFlow<UpdateUiState> = _uiState.asStateFlow()

    val downloadState: StateFlow<DownloadState> = downloadManager.downloadState

    fun checkOnAppStart() {
        if (_uiState.value.hasStartedInitialCheck) return
        _uiState.value = _uiState.value.copy(hasStartedInitialCheck = true)
        viewModelScope.launch {
            val result = updateChecker.checkForUpdate(force = false, notifyIfAvailable = false)
            if (result is UpdateCheckResult.UpdateAvailable) {
                _uiState.value = _uiState.value.copy(checkResult = result)
            }
        }
    }

    fun checkForUpdatesManual() {
        if (_uiState.value.isChecking) return
        _uiState.value = _uiState.value.copy(isChecking = true)
        viewModelScope.launch {
            val result = updateChecker.checkForUpdate(force = true, notifyIfAvailable = false)
            _uiState.value = _uiState.value.copy(
                isChecking = false,
                checkResult = result
            )
        }
    }

    fun startDownload() {
        val release = _uiState.value.availableRelease ?: return
        downloadManager.startDownload(release)
    }

    fun cancelDownload() {
        downloadManager.cancelDownload()
    }

    fun retryDownload() {
        downloadManager.retryDownload()
    }

    fun installDownloadedApk(filePath: String): Boolean {
        return downloadManager.launchPackageInstaller(filePath)
    }

    fun canInstallPackages(): Boolean {
        return downloadManager.canInstallPackages()
    }

    fun openInstallPermissionSettings() {
        downloadManager.openInstallUnknownAppsSettings()
    }

    fun openGitHubReleasePage(url: String? = null) {
        val target = url?.takeIf { GitHubReleaseService.isTrustedGitHubUrl(it) }
            ?: _uiState.value.displayRelease?.releaseUrl
            ?: GitHubReleaseService.RELEASES_PAGE_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(target)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { app.startActivity(intent) }
    }
}
