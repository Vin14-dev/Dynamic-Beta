package com.dynamicbeta.app.features.music

import android.media.session.PlaybackState
import kotlin.math.max
import kotlin.math.min

data class RawMusicSessionSnapshot(
    val sessionId: String,
    val packageName: String,
    val playbackStateCode: Int,
    val positionMs: Long,
    val lastPositionUpdateElapsedMs: Long = 0L,
    val playbackSpeed: Float = 1f,
    val title: String?,
    val artist: String?,
    val album: String? = null,
    val lyrics: String? = null,
    val durationMs: Long = 0L
) {
    fun buildTrackKey(): String {
        val cleanTitle = title?.trim().orEmpty()
        val cleanArtist = artist?.trim().orEmpty()
        val cleanAlbum = album?.trim().orEmpty()
        return "$packageName|$cleanTitle|$cleanArtist|$cleanAlbum|$durationMs"
    }
}

sealed interface MusicSessionDecision {
    data object Ignored : MusicSessionDecision
    data object Ended : MusicSessionDecision
    data class Active(
        val sessionId: String,
        val packageName: String,
        val trackKey: String,
        val title: String,
        val artist: String,
        val album: String?,
        val lyrics: String?,
        val isPlaying: Boolean,
        val positionMs: Long,
        val durationMs: Long
    ) : MusicSessionDecision
}

class MusicSessionEvaluator(
    private val ownPackageName: String = "com.dynamicbeta.app"
) {
    private data class SessionHistory(
        val hasPlayed: Boolean,
        val lastTrackKey: String,
        val lastPlaying: Boolean,
        val lastPositionMs: Long,
        val durationMs: Long,
        val manualPausePending: Boolean
    )

    private val historyBySession = HashMap<String, SessionHistory>()

    @Synchronized
    fun markManualPauseRequested(sessionId: String) {
        val prev = historyBySession[sessionId] ?: return
        historyBySession[sessionId] = prev.copy(manualPausePending = true)
    }

    @Synchronized
    fun onSessionDestroyed(sessionId: String) {
        historyBySession.remove(sessionId)
    }

    @Synchronized
    fun clearAll() {
        historyBySession.clear()
    }

    @Synchronized
    fun evaluate(
        snapshot: RawMusicSessionSnapshot,
        nowElapsedRealtimeMs: Long = 0L
    ): MusicSessionDecision {
        if (!MusicAppFilter.isAllowedMusicPackage(snapshot.packageName, ownPackageName)) {
            historyBySession.remove(snapshot.sessionId)
            return MusicSessionDecision.Ignored
        }

        val state = snapshot.playbackStateCode
        if (isTerminalPlaybackState(state)) {
            val existed = historyBySession.remove(snapshot.sessionId) != null
            return if (existed) MusicSessionDecision.Ended else MusicSessionDecision.Ignored
        }

        val cleanTitle = snapshot.title?.trim().orEmpty()
        val cleanArtist = snapshot.artist?.trim().orEmpty().ifBlank {
            friendlyAppFallback(snapshot.packageName)
        }

        if (!MusicAppFilter.isValidMusicMetadata(snapshot.packageName, cleanTitle, cleanArtist)) {
            val prev = historyBySession[snapshot.sessionId]
            if (prev?.hasPlayed == true && state != PlaybackState.STATE_BUFFERING) {
                historyBySession.remove(snapshot.sessionId)
                return MusicSessionDecision.Ended
            }
            return MusicSessionDecision.Ignored
        }

        val duration = max(0L, snapshot.durationMs)
        val computedPos = computePosition(snapshot, duration, nowElapsedRealtimeMs)
        val trackKey = snapshot.copy(title = cleanTitle, artist = cleanArtist, durationMs = duration).buildTrackKey()
        val prev = historyBySession[snapshot.sessionId]

        val isPlayingNow = state == PlaybackState.STATE_PLAYING ||
            (state == PlaybackState.STATE_BUFFERING && prev?.hasPlayed == true)
        val isPausedNow = state == PlaybackState.STATE_PAUSED

        if (!isPlayingNow && !isPausedNow) {
            return MusicSessionDecision.Ignored
        }

        if (isPausedNow) {
            if (prev == null || !prev.hasPlayed) {
                return MusicSessionDecision.Ignored
            }

            val wasNearTrackEnd = prev.lastPlaying &&
                prev.durationMs >= 5_000L &&
                prev.lastPositionMs >= (prev.durationMs - 1_800L)
            val rewoundToStartOnSameTrack = prev.lastTrackKey == trackKey && computedPos <= 600L

            if (wasNearTrackEnd && rewoundToStartOnSameTrack && !prev.manualPausePending) {
                historyBySession.remove(snapshot.sessionId)
                return MusicSessionDecision.Ended
            }

            historyBySession[snapshot.sessionId] = SessionHistory(
                hasPlayed = true,
                lastTrackKey = trackKey,
                lastPlaying = false,
                lastPositionMs = computedPos,
                durationMs = duration,
                manualPausePending = false
            )
            return MusicSessionDecision.Active(
                sessionId = snapshot.sessionId,
                packageName = snapshot.packageName,
                trackKey = trackKey,
                title = cleanTitle,
                artist = cleanArtist,
                album = snapshot.album?.trim()?.takeIf { it.isNotBlank() },
                lyrics = snapshot.lyrics?.trim()?.takeIf { it.length > 16 },
                isPlaying = false,
                positionMs = computedPos,
                durationMs = duration
            )
        }

        historyBySession[snapshot.sessionId] = SessionHistory(
            hasPlayed = true,
            lastTrackKey = trackKey,
            lastPlaying = true,
            lastPositionMs = computedPos,
            durationMs = duration,
            manualPausePending = false
        )

        return MusicSessionDecision.Active(
            sessionId = snapshot.sessionId,
            packageName = snapshot.packageName,
            trackKey = trackKey,
            title = cleanTitle,
            artist = cleanArtist,
            album = snapshot.album?.trim()?.takeIf { it.isNotBlank() },
            lyrics = snapshot.lyrics?.trim()?.takeIf { it.length > 16 },
            isPlaying = true,
            positionMs = computedPos,
            durationMs = duration
        )
    }

    companion object {
        fun isTerminalPlaybackState(state: Int): Boolean {
            return state == PlaybackState.STATE_STOPPED ||
                state == PlaybackState.STATE_NONE ||
                state == PlaybackState.STATE_ERROR
        }

        fun computePosition(
            snapshot: RawMusicSessionSnapshot,
            durationMs: Long,
            nowElapsedRealtimeMs: Long
        ): Long {
            val base = max(0L, snapshot.positionMs)
            val computed = if (
                snapshot.playbackStateCode == PlaybackState.STATE_PLAYING &&
                snapshot.lastPositionUpdateElapsedMs > 0L &&
                nowElapsedRealtimeMs > snapshot.lastPositionUpdateElapsedMs
            ) {
                val delta = nowElapsedRealtimeMs - snapshot.lastPositionUpdateElapsedMs
                val speed = if (snapshot.playbackSpeed > 0f) snapshot.playbackSpeed else 1f
                base + (delta * speed).toLong()
            } else {
                base
            }
            return if (durationMs > 0L) min(computed, durationMs) else computed
        }

        private fun friendlyAppFallback(packageName: String): String {
            val tail = packageName.substringAfterLast('.').replaceFirstChar { it.uppercase() }
            return tail.ifBlank { "Music" }
        }
    }
}