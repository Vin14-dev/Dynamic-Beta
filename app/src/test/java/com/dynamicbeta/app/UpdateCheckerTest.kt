package com.dynamicbeta.app

import com.dynamicbeta.app.features.update.ApkVerificationResult
import com.dynamicbeta.app.features.update.ApkVerifier
import com.dynamicbeta.app.features.update.GitHubReleaseInfo
import com.dynamicbeta.app.features.update.GitHubReleaseService
import com.dynamicbeta.app.features.update.HttpFetchResponse
import com.dynamicbeta.app.features.update.SemanticVersion
import com.dynamicbeta.app.features.update.UpdateCheckResult
import com.dynamicbeta.app.features.update.UpdateChecker
import com.dynamicbeta.app.features.update.UpdateErrorType
import com.dynamicbeta.app.features.update.UpdateHttpTransport
import com.dynamicbeta.app.features.update.UpdateNotifier
import com.dynamicbeta.app.features.update.UpdatePreferencesStore
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private class FakePreferencesStore : UpdatePreferencesStore {
    var notified: String? = null
    var lastCheck: Long = 0L

    override suspend fun getLastNotifiedVersion(): String? = notified
    override suspend fun setLastNotifiedVersion(version: String) {
        notified = version
    }
    override suspend fun getLastCheckEpochMs(): Long = lastCheck
    override suspend fun setLastCheckEpochMs(epochMs: Long) {
        lastCheck = epochMs
    }
}

private class FakeNotifier : UpdateNotifier {
    val notifiedVersions = mutableListOf<String>()
    override fun notifyUpdateAvailable(release: GitHubReleaseInfo) {
        notifiedVersions.add(release.normalizedVersion)
    }
}

class UpdateCheckerTest {

    @Test
    fun semanticVersionComparesNumericallyNotLexicographically() {
        val v121 = SemanticVersion.parse("1.2.1")!!
        val v129 = SemanticVersion.parse("v1.2.9")!!
        val v1100 = SemanticVersion.parse("v1.10.0")!!
        val v121Debug = SemanticVersion.parse("1.2.1-debug")!!

        assertTrue(v1100 > v129)
        assertTrue(v129 > v121)
        assertEquals(0, v121Debug.compareTo(v121))
        assertNull(SemanticVersion.parse("invalid-tag"))
    }

    @Test
    fun upToDateWhenInstalled121MatchesLatestRelease() = runTest {
        val json = """
            {
              "tag_name": "v1.2.1",
              "name": "Dynamic Beta 1.2.1",
              "body": "Three-Pill multitasking dan pembersihan izin",
              "draft": false,
              "prerelease": false,
              "published_at": "2026-11-29T10:00:00Z",
              "html_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/tag/v1.2.1",
              "assets": [
                {
                  "name": "Dynamic-Beta-v1.2.1.apk",
                  "size": 1750000,
                  "browser_download_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/download/v1.2.1/Dynamic-Beta-v1.2.1.apk"
                }
              ]
            }
        """.trimIndent()
        val service = GitHubReleaseService(object : UpdateHttpTransport {
            override suspend fun get(url: String) = HttpFetchResponse(200, json)
        })
        val store = FakePreferencesStore()
        val checker = UpdateChecker(service, store, null, { "1.2.1" })

        val result = checker.checkForUpdate(force = true, notifyIfAvailable = false)
        assertTrue(result is UpdateCheckResult.UpToDate)
    }

    @Test
    fun updateAvailableDetectedCleanlyAgainstVersion121() = runTest {
        var currentTag = "v1.3.0"
        val service = GitHubReleaseService(object : UpdateHttpTransport {
            override suspend fun get(url: String) = HttpFetchResponse(
                200,
                """
                {
                  "tag_name": "$currentTag",
                  "name": "Dynamic Beta $currentTag",
                  "body": "Peningkatan stabilitas",
                  "draft": false,
                  "prerelease": false,
                  "published_at": "2026-12-01T08:00:00Z",
                  "html_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/tag/$currentTag",
                  "assets": [
                    {
                      "name": "Dynamic-Beta-$currentTag.apk",
                      "size": 1800000,
                      "browser_download_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/download/$currentTag/Dynamic-Beta-$currentTag.apk"
                    }
                  ]
                }
                """.trimIndent()
            )
        })
        val store = FakePreferencesStore()
        val notifier = FakeNotifier()
        val checker = UpdateChecker(service, store, notifier, { "1.2.1" })

        val r1 = checker.checkForUpdate(force = true, notifyIfAvailable = true)
        assertTrue(r1 is UpdateCheckResult.UpdateAvailable)
        assertEquals(listOf("1.3.0"), notifier.notifiedVersions)

        val r2 = checker.checkForUpdate(force = true, notifyIfAvailable = true)
        assertTrue(r2 is UpdateCheckResult.UpdateAvailable)
        assertEquals(listOf("1.3.0"), notifier.notifiedVersions)

        currentTag = "v1.4.0"
        val r3 = checker.checkForUpdate(force = true, notifyIfAvailable = true)
        assertTrue(r3 is UpdateCheckResult.UpdateAvailable)
        assertEquals(listOf("1.3.0", "1.4.0"), notifier.notifiedVersions)
    }

    @Test
    fun draftPrereleaseAndMissingApkAndUntrustedHostHandledProperly() = runTest {
        val draftJson = """{"tag_name":"v1.3.0","draft":true,"prerelease":false}"""
        val prereleaseJson = """{"tag_name":"v1.3.0","draft":false,"prerelease":true}"""
        val noApkJson = """
            {
              "tag_name": "v1.3.0",
              "name": "Release tanpa APK",
              "body": "Hanya source",
              "draft": false,
              "prerelease": false,
              "html_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/tag/v1.3.0",
              "assets": [
                {
                  "name": "notes.txt",
                  "size": 120,
                  "browser_download_url": "https://github.com/Vin14-dev/Dynamic-Beta/releases/download/v1.3.0/notes.txt"
                }
              ]
            }
        """.trimIndent()

        val store = FakePreferencesStore()
        val draftChecker = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(200, draftJson)
            }),
            store,
            null,
            { "1.2.1" }
        )
        assertEquals(UpdateErrorType.NO_STABLE_RELEASE, (draftChecker.checkForUpdate(true) as UpdateCheckResult.Error).type)

        val preChecker = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(200, prereleaseJson)
            }),
            store,
            null,
            { "1.2.1" }
        )
        assertEquals(UpdateErrorType.NO_STABLE_RELEASE, (preChecker.checkForUpdate(true) as UpdateCheckResult.Error).type)

        val noApkChecker = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(200, noApkJson)
            }),
            store,
            null,
            { "1.2.1" }
        )
        val noApkResult = noApkChecker.checkForUpdate(true) as UpdateCheckResult.UpdateAvailable
        assertNull(noApkResult.release.apkDownloadUrl)

        assertFalse(GitHubReleaseService.isTrustedDownloadUrl("https://evil.example.com/fake.apk"))
        assertFalse(GitHubReleaseService.isTrustedDownloadUrl("https://github.com/OtherUser/OtherRepo/releases/download/v1/app.apk"))
        assertTrue(GitHubReleaseService.isTrustedDownloadUrl("https://github.com/Vin14-dev/Dynamic-Beta/releases/download/v1.2.1/Dynamic-Beta-v1.2.1.apk"))
    }

    @Test
    fun networkRateLimitNotFoundTimeoutAndInvalidJsonReturnFriendlyErrors() = runTest {
        val store = FakePreferencesStore()

        val noInternet = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String): HttpFetchResponse = throw UnknownHostException("offline")
            }),
            store,
            null,
            { "1.2.1" }
        ).checkForUpdate(true) as UpdateCheckResult.Error
        assertEquals(UpdateErrorType.NO_INTERNET, noInternet.type)

        val timeout = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String): HttpFetchResponse = throw SocketTimeoutException("timeout")
            }),
            store,
            null,
            { "1.2.1" }
        ).checkForUpdate(true) as UpdateCheckResult.Error
        assertEquals(UpdateErrorType.TIMEOUT, timeout.type)

        val rateLimited = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(403, """{"message":"API rate limit exceeded"}""")
            }),
            store,
            null,
            { "1.2.1" }
        ).checkForUpdate(true) as UpdateCheckResult.Error
        assertEquals(UpdateErrorType.RATE_LIMITED, rateLimited.type)

        val notFound = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(404, """{"message":"Not Found"}""")
            }),
            store,
            null,
            { "1.2.1" }
        ).checkForUpdate(true) as UpdateCheckResult.Error
        assertEquals(UpdateErrorType.NOT_FOUND, notFound.type)

        val invalidJson = UpdateChecker(
            GitHubReleaseService(object : UpdateHttpTransport {
                override suspend fun get(url: String) = HttpFetchResponse(200, "not-json")
            }),
            store,
            null,
            { "1.2.1" }
        ).checkForUpdate(true) as UpdateCheckResult.Error
        assertEquals(UpdateErrorType.INVALID_JSON, invalidJson.type)
    }

    @Test
    fun apkVerifierValidatesPackageNameAndSigningCertificate() {
        val valid = ApkVerifier.verifyMetadata(
            expectedPackage = "com.dynamicbeta.app",
            archivePackage = "com.dynamicbeta.app",
            installedCertDigests = setOf("abc123"),
            archiveCertDigests = setOf("abc123")
        )
        assertTrue(valid is ApkVerificationResult.Valid)

        val wrongSig = ApkVerifier.verifyMetadata(
            expectedPackage = "com.dynamicbeta.app",
            archivePackage = "com.dynamicbeta.app",
            installedCertDigests = setOf("abc123"),
            archiveCertDigests = setOf("zzz999")
        ) as ApkVerificationResult.Invalid
        assertEquals(UpdateErrorType.SIGNATURE_MISMATCH, wrongSig.type)

        val wrongPkg = ApkVerifier.verifyMetadata(
            expectedPackage = "com.dynamicbeta.app",
            archivePackage = "com.fake.app",
            installedCertDigests = setOf("abc123"),
            archiveCertDigests = setOf("abc123")
        ) as ApkVerificationResult.Invalid
        assertEquals(UpdateErrorType.PACKAGE_MISMATCH, wrongPkg.type)
    }
}