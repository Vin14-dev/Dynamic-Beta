package com.dynamicbeta.app.features.update

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.content.pm.Signature
import android.os.Build
import java.io.File
import java.security.MessageDigest

object ApkVerifier {

    const val OFFICIAL_RELEASE_PACKAGE = "com.dynamicbeta.app"

    fun verifyDownloadedApk(context: Context, apkFile: File): ApkVerificationResult {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() < 10_000L) {
            return ApkVerificationResult.Invalid(
                type = UpdateErrorType.CORRUPTED_APK,
                userMessage = "File APK yang diunduh rusak atau tidak lengkap"
            )
        }

        val pm = context.packageManager
        val archiveInfo = getArchivePackageInfo(pm, apkFile.absolutePath)
            ?: return ApkVerificationResult.Invalid(
                type = UpdateErrorType.CORRUPTED_APK,
                userMessage = "File APK tidak valid atau rusak dan tidak dapat dipasang"
            )

        val installedInfo = getInstalledPackageInfo(pm, context.packageName)
            ?: return ApkVerificationResult.Invalid(
                type = UpdateErrorType.UNKNOWN,
                userMessage = "Gagal membaca tanda tangan aplikasi yang sedang terpasang"
            )

        val installedDigests = extractSignatureDigests(installedInfo)
        val archiveDigests = extractSignatureDigests(archiveInfo)

        return verifyMetadata(
            expectedPackage = context.packageName,
            archivePackage = archiveInfo.packageName,
            installedCertDigests = installedDigests,
            archiveCertDigests = archiveDigests
        )
    }

    fun verifyMetadata(
        expectedPackage: String,
        archivePackage: String?,
        installedCertDigests: Set<String>,
        archiveCertDigests: Set<String>
    ): ApkVerificationResult {
        if (archivePackage.isNullOrBlank()) {
            return ApkVerificationResult.Invalid(
                type = UpdateErrorType.CORRUPTED_APK,
                userMessage = "Informasi paket pada file APK tidak ditemukan"
            )
        }
        val expectedValid = archivePackage == expectedPackage || archivePackage == OFFICIAL_RELEASE_PACKAGE
        if (!expectedValid || archivePackage != expectedPackage) {
            return ApkVerificationResult.Invalid(
                type = UpdateErrorType.PACKAGE_MISMATCH,
                userMessage = "Package APK ($archivePackage) tidak cocok dengan aplikasi Dynamic Beta yang terpasang"
            )
        }
        if (installedCertDigests.isEmpty() || archiveCertDigests.isEmpty()) {
            return ApkVerificationResult.Invalid(
                type = UpdateErrorType.SIGNATURE_MISMATCH,
                userMessage = "Sertifikat tanda tangan APK tidak ditemukan sehingga instalasi dibatalkan"
            )
        }
        val hasMatchingSignature = installedCertDigests.any { it in archiveCertDigests }
        if (!hasMatchingSignature) {
            return ApkVerificationResult.Invalid(
                type = UpdateErrorType.SIGNATURE_MISMATCH,
                userMessage = "Tanda tangan APK tidak cocok dengan aplikasi terpasang sehingga tidak aman dipasang"
            )
        }
        return ApkVerificationResult.Valid
    }

    @Suppress("DEPRECATION")
    private fun getArchivePackageInfo(pm: PackageManager, path: String): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageArchiveInfo(
                    path,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageArchiveInfo(path, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun getInstalledPackageInfo(pm: PackageManager, packageName: String): PackageInfo? {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(PackageManager.GET_SIGNING_CERTIFICATES.toLong())
                )
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES)
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun extractSignatureDigests(info: PackageInfo): Set<String> {
        val signatures: Array<Signature> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val signingInfo = info.signingInfo ?: return emptySet()
            if (signingInfo.hasMultipleSigners()) {
                signingInfo.apkContentsSigners
            } else {
                signingInfo.signingCertificateHistory
            } ?: emptyArray()
        } else {
            info.signatures ?: emptyArray()
        }
        return signatures.mapNotNull { sig -> sha256Hex(sig.toByteArray()) }.toSet()
    }

    private fun sha256Hex(bytes: ByteArray): String? {
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
            digest.joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }
}
