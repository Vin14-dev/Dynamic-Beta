package com.dynamicbeta.app.features.music

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.net.Uri
import android.os.Build
import android.util.Size
import com.dynamicbeta.app.core.system.SystemControlsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.max
import kotlin.math.min

sealed interface ArtworkSource {
    val sourceId: String

    data object None : ArtworkSource {
        override val sourceId: String = "none"
    }

    class EmbeddedBitmap(
        val bitmap: Bitmap,
        override val sourceId: String
    ) : ArtworkSource

    class EmbeddedBytes(
        val bytes: ByteArray,
        override val sourceId: String
    ) : ArtworkSource

    data class UriSource(
        val uriString: String,
        override val sourceId: String = "uri:$uriString"
    ) : ArtworkSource
}

data class LoadedArtwork(
    val bitmap: Bitmap,
    val dominantColorArgb: Int,
    val cacheKey: String
)

enum class ArtworkMetadataPriority {
    ART,
    ALBUM_ART,
    DISPLAY_ICON,
    URI,
    NONE
}

class MusicArtworkLoader(
    private val context: Context,
    private val controlsHelper: SystemControlsHelper,
    private val maxCacheEntries: Int = 12,
    private val targetMaxDimensionPx: Int = 256
) {
    private val cacheLock = Any()
    private val lruMap = object : LinkedHashMap<String, LoadedArtwork>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, LoadedArtwork>?): Boolean {
            return size > maxCacheEntries
        }
    }

    fun getCached(trackKey: String, source: ArtworkSource): LoadedArtwork? {
        if (source is ArtworkSource.None) return null
        val fullKey = buildCacheKey(trackKey, source)
        synchronized(cacheLock) {
            val hit = lruMap[fullKey]
            if (hit != null && !hit.bitmap.isRecycled) {
                return hit
            }
            if (hit != null) {
                lruMap.remove(fullKey)
            }
            return null
        }
    }

    suspend fun loadArtworkAsync(trackKey: String, source: ArtworkSource): LoadedArtwork? {
        if (source is ArtworkSource.None) return null
        getCached(trackKey, source)?.let { return it }

        val fullKey = buildCacheKey(trackKey, source)
        return withContext(Dispatchers.IO) {
            val rawBitmap = when (source) {
                is ArtworkSource.None -> null
                is ArtworkSource.EmbeddedBitmap -> {
                    source.bitmap.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
                }
                is ArtworkSource.EmbeddedBytes -> {
                    decodeSampledBytes(source.bytes, targetMaxDimensionPx)
                }
                is ArtworkSource.UriSource -> {
                    decodeUriBitmap(source.uriString, targetMaxDimensionPx)
                }
            } ?: return@withContext null

            val normalized = downscalePreservingAspect(rawBitmap, targetMaxDimensionPx)
                ?: return@withContext null
            val dominant = controlsHelper.extractDominantColor(normalized)
            val loaded = LoadedArtwork(
                bitmap = normalized,
                dominantColorArgb = dominant,
                cacheKey = fullKey
            )
            synchronized(cacheLock) {
                lruMap[fullKey] = loaded
            }
            loaded
        }
    }

    fun clearAll() {
        synchronized(cacheLock) {
            lruMap.clear()
        }
    }

    private fun buildCacheKey(trackKey: String, source: ArtworkSource): String {
        return "$trackKey||${source.sourceId}"
    }

    private fun decodeUriBitmap(uriString: String, maxDim: Int): Bitmap? {
        val clean = uriString.trim()
        if (clean.isBlank()) return null
        val uri = runCatching { Uri.parse(clean) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase().orEmpty()

        return when (scheme) {
            "content", "android.resource" -> decodeContentUri(uri, maxDim)
            "file" -> uri.path?.let { decodeFilePath(it, maxDim) }
            "http", "https" -> decodeHttpUrl(clean, maxDim)
            else -> if (clean.startsWith("/")) decodeFilePath(clean, maxDim) else null
        }
    }

    private fun decodeContentUri(uri: Uri, maxDim: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val thumb = runCatching {
                context.contentResolver.loadThumbnail(uri, Size(maxDim, maxDim), null)
            }.getOrNull()
            if (thumb != null && !thumb.isRecycled && thumb.width > 0 && thumb.height > 0) {
                return thumb
            }
        }
        val bytes = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                readBoundedBytes(input, MAX_IMAGE_BYTES)
            }
        }.getOrNull() ?: return null
        return decodeSampledBytes(bytes, maxDim)
    }

    private fun decodeFilePath(path: String, maxDim: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    private fun decodeHttpUrl(urlString: String, maxDim: Int): Bitmap? {
        var connection: HttpURLConnection? = null
        return runCatching {
            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5_000
                readTimeout = 5_000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("User-Agent", "DynamicBeta/1.2.1")
            }
            val code = connection!!.responseCode
            if (code !in 200..299) return null
            val bytes = connection!!.inputStream.use { input ->
                readBoundedBytes(input, MAX_IMAGE_BYTES)
            } ?: return null
            decodeSampledBytes(bytes, maxDim)
        }.getOrNull().also {
            runCatching { connection?.disconnect() }
        }
    }

    private fun readBoundedBytes(input: java.io.InputStream, maxBytes: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buf)
            if (read <= 0) break
            total += read
            if (total > maxBytes) return null
            out.write(buf, 0, read)
        }
        return out.toByteArray().takeIf { it.isNotEmpty() }
    }

    private fun decodeSampledBytes(bytes: ByteArray, maxDim: Int): Bitmap? {
        if (bytes.isEmpty()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDim)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }.getOrNull()
    }

    private fun downscalePreservingAspect(source: Bitmap, maxDim: Int): Bitmap? {
        if (source.isRecycled || source.width <= 0 || source.height <= 0) return null
        if (source.width <= maxDim && source.height <= maxDim) {
            return source.copy(Bitmap.Config.ARGB_8888, false) ?: source
        }
        val ratio = min(maxDim.toFloat() / source.width.toFloat(), maxDim.toFloat() / source.height.toFloat())
        val targetW = max(1, (source.width * ratio).toInt())
        val targetH = max(1, (source.height * ratio).toInt())
        return runCatching { Bitmap.createScaledBitmap(source, targetW, targetH, true) }.getOrDefault(source)
    }

    companion object {
        private const val MAX_IMAGE_BYTES = 4 * 1024 * 1024

        fun resolvePriorityChoice(
            hasArtBitmap: Boolean,
            hasAlbumArtBitmap: Boolean,
            hasDisplayIconBitmap: Boolean,
            artUri: String?,
            albumArtUri: String?,
            displayIconUri: String?
        ): Pair<ArtworkMetadataPriority, String?> {
            if (hasArtBitmap) return ArtworkMetadataPriority.ART to null
            if (hasAlbumArtBitmap) return ArtworkMetadataPriority.ALBUM_ART to null
            if (hasDisplayIconBitmap) return ArtworkMetadataPriority.DISPLAY_ICON to null
            val chosenUri = firstNonBlankUri(artUri, albumArtUri, displayIconUri)
            if (chosenUri != null) return ArtworkMetadataPriority.URI to chosenUri
            return ArtworkMetadataPriority.NONE to null
        }

        fun extractFromPlatformMetadata(metadata: MediaMetadata?): ArtworkSource {
            if (metadata == null) return ArtworkSource.None

            val artBmp = metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
                ?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
            if (artBmp != null) {
                return ArtworkSource.EmbeddedBitmap(
                    bitmap = artBmp,
                    sourceId = "meta_art_${artBmp.generationId}_${artBmp.width}x${artBmp.height}"
                )
            }

            val albumArtBmp = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
            if (albumArtBmp != null) {
                return ArtworkSource.EmbeddedBitmap(
                    bitmap = albumArtBmp,
                    sourceId = "meta_album_art_${albumArtBmp.generationId}_${albumArtBmp.width}x${albumArtBmp.height}"
                )
            }

            val displayIconBmp = metadata.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
                ?.takeIf { !it.isRecycled && it.width > 0 && it.height > 0 }
            if (displayIconBmp != null) {
                return ArtworkSource.EmbeddedBitmap(
                    bitmap = displayIconBmp,
                    sourceId = "meta_display_icon_${displayIconBmp.generationId}_${displayIconBmp.width}x${displayIconBmp.height}"
                )
            }

            val uriStr = firstNonBlankUri(
                metadata.getString(MediaMetadata.METADATA_KEY_ART_URI),
                metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI),
                metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_ICON_URI)
            )
            if (uriStr != null) {
                return ArtworkSource.UriSource(uriStr)
            }

            return ArtworkSource.None
        }

        fun extractFromMedia3Metadata(metadata: androidx.media3.common.MediaMetadata?): ArtworkSource {
            if (metadata == null) return ArtworkSource.None
            val data = metadata.artworkData
            if (data != null && data.isNotEmpty()) {
                return ArtworkSource.EmbeddedBytes(
                    bytes = data,
                    sourceId = "m3_bytes_${data.size}_${data.contentHashCode()}"
                )
            }
            val uriStr = metadata.artworkUri?.toString()?.trim()?.takeIf { it.isNotBlank() }
            if (uriStr != null) {
                return ArtworkSource.UriSource(uriStr)
            }
            return ArtworkSource.None
        }

        fun firstNonBlankUri(vararg candidates: String?): String? {
            for (raw in candidates) {
                val trimmed = raw?.trim()
                if (!trimmed.isNullOrBlank()) return trimmed
            }
            return null
        }

        fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
            var sample = 1
            if (width > maxDim || height > maxDim) {
                val halfW = width / 2
                val halfH = height / 2
                while ((halfW / sample) >= maxDim && (halfH / sample) >= maxDim) {
                    sample *= 2
                }
            }
            return sample.coerceAtLeast(1)
        }
    }
}