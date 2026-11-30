package com.dynamicbeta.app.features.update

data class SemanticVersion(
    val major: Int,
    val minor: Int,
    val patch: Int,
    val extra: Int = 0
) : Comparable<SemanticVersion> {

    override fun compareTo(other: SemanticVersion): Int {
        if (major != other.major) return major.compareTo(other.major)
        if (minor != other.minor) return minor.compareTo(other.minor)
        if (patch != other.patch) return patch.compareTo(other.patch)
        return extra.compareTo(other.extra)
    }

    override fun toString(): String {
        return if (extra > 0) "$major.$minor.$patch.$extra" else "$major.$minor.$patch"
    }

    companion object {
        fun parse(raw: String): SemanticVersion? {
            val cleaned = raw.trim()
                .removePrefix("v")
                .removePrefix("V")
                .substringBefore("-")
                .substringBefore("+")
                .trim()
            if (cleaned.isEmpty()) return null
            val parts = cleaned.split(".")
            if (parts.isEmpty() || parts.size > 4) return null
            val nums = parts.map { part -> part.toIntOrNull() ?: return null }
            if (nums.any { it < 0 }) return null
            return SemanticVersion(
                major = nums.getOrElse(0) { 0 },
                minor = nums.getOrElse(1) { 0 },
                patch = nums.getOrElse(2) { 0 },
                extra = nums.getOrElse(3) { 0 }
            )
        }
    }
}

data class GitHubReleaseInfo(
    val tagVersion: String,
    val normalizedVersion: String,
    val releaseName: String,
    val changelog: String,
    val publishedAt: String,
    val releaseUrl: String,
    val apkDownloadUrl: String?,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val isDraft: Boolean,
    val isPrerelease: Boolean
)

enum class UpdateErrorType {
    NO_INTERNET,
    TIMEOUT,
    RATE_LIMITED,
    NOT_FOUND,
    NO_STABLE_RELEASE,
    NO_APK_ASSET,
    INVALID_JSON,
    DOWNLOAD_FAILED,
    CORRUPTED_APK,
    PACKAGE_MISMATCH,
    SIGNATURE_MISMATCH,
    UNKNOWN
}

sealed class UpdateCheckResult {
    data class UpToDate(
        val installedVersion: String,
        val latestRelease: GitHubReleaseInfo?
    ) : UpdateCheckResult()

    data class UpdateAvailable(
        val installedVersion: String,
        val release: GitHubReleaseInfo
    ) : UpdateCheckResult()

    data class Error(
        val type: UpdateErrorType,
        val userMessage: String,
        val fallbackReleaseUrl: String = GitHubReleaseService.RELEASES_PAGE_URL
    ) : UpdateCheckResult()
}

sealed class DownloadState {
    data object Idle : DownloadState()
    data class Downloading(
        val downloadedBytes: Long,
        val totalBytes: Long,
        val progress: Float
    ) : DownloadState()
    data object Validating : DownloadState()
    data class ReadyToInstall(
        val filePath: String,
        val release: GitHubReleaseInfo
    ) : DownloadState()
    data class Error(
        val type: UpdateErrorType,
        val userMessage: String,
        val fallbackReleaseUrl: String = GitHubReleaseService.RELEASES_PAGE_URL
    ) : DownloadState()
}

sealed class ApkVerificationResult {
    data object Valid : ApkVerificationResult()
    data class Invalid(val type: UpdateErrorType, val userMessage: String) : ApkVerificationResult()
}
