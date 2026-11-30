package com.dynamicbeta.app.features.update

interface UpdateNotifier {
    fun notifyUpdateAvailable(release: GitHubReleaseInfo)
}

class UpdateChecker(
    private val releaseService: GitHubReleaseService,
    private val prefsStore: UpdatePreferencesStore,
    private val notifier: UpdateNotifier?,
    private val installedVersionProvider: () -> String,
    private val nowProvider: () -> Long = { System.currentTimeMillis() }
) {
    suspend fun checkForUpdate(
        force: Boolean,
        notifyIfAvailable: Boolean = true
    ): UpdateCheckResult {
        val installedRaw = installedVersionProvider()
        val installedSemver = SemanticVersion.parse(installedRaw) ?: SemanticVersion(1, 0, 0)
        val now = nowProvider()

        if (!force) {
            val lastCheck = prefsStore.getLastCheckEpochMs()
            if (lastCheck > 0L && (now - lastCheck) < AUTO_CHECK_COOLDOWN_MS) {
                return UpdateCheckResult.UpToDate(installedSemver.toString(), null)
            }
        }

        return when (val fetched = releaseService.fetchLatestStableRelease()) {
            is GitHubReleaseFetchResult.Failure -> {
                UpdateCheckResult.Error(
                    type = fetched.type,
                    userMessage = fetched.userMessage,
                    fallbackReleaseUrl = fetched.fallbackReleaseUrl
                )
            }
            is GitHubReleaseFetchResult.Success -> {
                prefsStore.setLastCheckEpochMs(now)
                val release = fetched.release
                val latestSemver = SemanticVersion.parse(release.normalizedVersion)
                    ?: return UpdateCheckResult.Error(
                        type = UpdateErrorType.INVALID_JSON,
                        userMessage = "Format versi rilis terbaru tidak valid"
                    )

                if (latestSemver > installedSemver) {
                    if (notifyIfAvailable && notifier != null) {
                        val lastNotified = prefsStore.getLastNotifiedVersion()
                        if (lastNotified != release.normalizedVersion) {
                            notifier.notifyUpdateAvailable(release)
                            prefsStore.setLastNotifiedVersion(release.normalizedVersion)
                        }
                    }
                    UpdateCheckResult.UpdateAvailable(
                        installedVersion = installedSemver.toString(),
                        release = release
                    )
                } else {
                    UpdateCheckResult.UpToDate(
                        installedVersion = installedSemver.toString(),
                        latestRelease = release
                    )
                }
            }
        }
    }

    companion object {
        const val AUTO_CHECK_COOLDOWN_MS = 30L * 60L * 1000L
    }
}
