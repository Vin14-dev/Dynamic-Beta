package com.dynamicbeta.app.features.update

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.UnknownHostException

data class HttpFetchResponse(
    val statusCode: Int,
    val body: String
)

interface UpdateHttpTransport {
    suspend fun get(url: String): HttpFetchResponse
}

class DefaultUpdateHttpTransport : UpdateHttpTransport {
    override suspend fun get(url: String): HttpFetchResponse = withContext(Dispatchers.IO) {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
            setRequestProperty("User-Agent", "DynamicBeta-Android-Updater")
        }
        try {
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            HttpFetchResponse(code, body)
        } finally {
            connection.disconnect()
        }
    }
}

sealed class GitHubReleaseFetchResult {
    data class Success(val release: GitHubReleaseInfo) : GitHubReleaseFetchResult()
    data class Failure(
        val type: UpdateErrorType,
        val userMessage: String,
        val fallbackReleaseUrl: String = GitHubReleaseService.RELEASES_PAGE_URL
    ) : GitHubReleaseFetchResult()
}

class GitHubReleaseService(
    private val transport: UpdateHttpTransport = DefaultUpdateHttpTransport()
) {
    suspend fun fetchLatestStableRelease(): GitHubReleaseFetchResult {
        val response = try {
            transport.get(LATEST_RELEASE_API)
        } catch (e: SocketTimeoutException) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.TIMEOUT,
                userMessage = "Koneksi ke GitHub terlalu lama, silakan coba lagi beberapa saat"
            )
        } catch (e: UnknownHostException) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.NO_INTERNET,
                userMessage = "Tidak ada koneksi internet, periksa jaringan Anda lalu coba lagi"
            )
        } catch (e: ConnectException) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.NO_INTERNET,
                userMessage = "Tidak dapat terhubung ke server GitHub, periksa koneksi internet Anda"
            )
        } catch (e: IOException) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.NO_INTERNET,
                userMessage = "Gagal memeriksa pembaruan karena gangguan jaringan"
            )
        } catch (e: Exception) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.UNKNOWN,
                userMessage = "Terjadi kendala saat memeriksa pembaruan"
            )
        }

        return when (response.statusCode) {
            in 200..299 -> parseReleaseJson(response.body)
            403, 429 -> GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.RATE_LIMITED,
                userMessage = "Batas permintaan GitHub tercapai sementara, coba lagi nanti atau buka halaman Release"
            )
            404 -> GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.NOT_FOUND,
                userMessage = "Belum ada rilis stabil yang dipublikasikan pada repository Dynamic Beta"
            )
            else -> GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.UNKNOWN,
                userMessage = "Server GitHub sedang tidak tersedia sementara, silakan coba kembali nanti"
            )
        }
    }

    fun parseReleaseJson(rawJson: String): GitHubReleaseFetchResult {
        if (rawJson.isBlank()) {
            return GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.INVALID_JSON,
                userMessage = "Data rilis dari GitHub kosong atau tidak valid"
            )
        }
        return try {
            val obj = JSONObject(rawJson)
            val isDraft = obj.optBoolean("draft", false)
            val isPrerelease = obj.optBoolean("prerelease", false)
            if (isDraft || isPrerelease) {
                return GitHubReleaseFetchResult.Failure(
                    type = UpdateErrorType.NO_STABLE_RELEASE,
                    userMessage = "Rilis terbaru masih berstatus draft atau prerelease dan belum stabil"
                )
            }

            val tag = obj.optString("tag_name", "").trim()
            val parsedSemver = SemanticVersion.parse(tag)
                ?: return GitHubReleaseFetchResult.Failure(
                    type = UpdateErrorType.INVALID_JSON,
                    userMessage = "Format versi rilis di GitHub tidak valid"
                )

            val releaseName = obj.optString("name", "").trim().ifBlank { "Dynamic Beta $tag" }
            val changelog = obj.optString("body", "").trim().ifBlank { "Pembaruan stabilitas dan peningkatan performa Dynamic Beta" }
            val publishedAt = obj.optString("published_at", "").trim()
            val htmlUrl = obj.optString("html_url", "").trim().takeIf { isTrustedGitHubUrl(it) } ?: RELEASES_PAGE_URL

            var apkUrl: String? = null
            var apkName: String? = null
            var apkSize = 0L

            val assets = obj.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "").trim()
                    val downloadUrl = asset.optString("browser_download_url", "").trim()
                    val isApk = name.lowercase().endsWith(".apk")
                    if (isApk && isTrustedDownloadUrl(downloadUrl)) {
                        val isPreferredRelease = name.lowercase().contains("release") || !name.lowercase().contains("debug")
                        if (apkUrl == null || isPreferredRelease) {
                            apkUrl = downloadUrl
                            apkName = name
                            apkSize = asset.optLong("size", 0L).coerceAtLeast(0L)
                            if (isPreferredRelease) break
                        }
                    }
                }
            }

            GitHubReleaseFetchResult.Success(
                GitHubReleaseInfo(
                    tagVersion = tag,
                    normalizedVersion = parsedSemver.toString(),
                    releaseName = releaseName,
                    changelog = changelog,
                    publishedAt = publishedAt,
                    releaseUrl = htmlUrl,
                    apkDownloadUrl = apkUrl,
                    apkFileName = apkName,
                    apkSizeBytes = apkSize,
                    isDraft = false,
                    isPrerelease = false
                )
            )
        } catch (e: JSONException) {
            GitHubReleaseFetchResult.Failure(
                type = UpdateErrorType.INVALID_JSON,
                userMessage = "Format data dari GitHub Releases tidak dapat dibaca"
            )
        }
    }

    companion object {
        const val GITHUB_OWNER = "Vin14-dev"
        const val GITHUB_REPO = "Dynamic-Beta"
        const val REPOSITORY_URL = "https://github.com/Vin14-dev/Dynamic-Beta"
        const val RELEASES_PAGE_URL = "https://github.com/Vin14-dev/Dynamic-Beta/releases"
        const val LATEST_RELEASE_API = "https://api.github.com/repos/Vin14-dev/Dynamic-Beta/releases/latest"

        private val TRUSTED_DOWNLOAD_HOSTS = setOf(
            "github.com",
            "objects.githubusercontent.com",
            "release-assets.githubusercontent.com",
            "github-releases.githubusercontent.com"
        )

        fun isTrustedGitHubUrl(url: String): Boolean {
            if (!url.startsWith("https://")) return false
            val host = runCatching { URI(url).host?.lowercase() }.getOrNull() ?: return false
            val path = runCatching { URI(url).path }.getOrNull().orEmpty()
            return host == "github.com" && path.startsWith("/$GITHUB_OWNER/$GITHUB_REPO", ignoreCase = true)
        }

        fun isTrustedDownloadUrl(url: String): Boolean {
            if (!url.startsWith("https://")) return false
            val uri = runCatching { URI(url) }.getOrNull() ?: return false
            val host = uri.host?.lowercase() ?: return false
            if (host == "github.com") {
                return uri.path.orEmpty().startsWith("/$GITHUB_OWNER/$GITHUB_REPO/releases/download/", ignoreCase = true)
            }
            return host in TRUSTED_DOWNLOAD_HOSTS
        }
    }
}
