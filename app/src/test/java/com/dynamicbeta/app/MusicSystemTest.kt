package com.dynamicbeta.app

import android.media.session.PlaybackState
import com.dynamicbeta.app.domain.entity.ChargingSource
import com.dynamicbeta.app.domain.entity.IslandSettings
import com.dynamicbeta.app.features.music.ArtworkMetadataPriority
import com.dynamicbeta.app.features.music.MusicAppFilter
import com.dynamicbeta.app.features.music.MusicArtworkLoader
import com.dynamicbeta.app.features.music.MusicSessionDecision
import com.dynamicbeta.app.features.music.MusicSessionEvaluator
import com.dynamicbeta.app.features.music.RawMusicSessionSnapshot
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MusicSystemTest {

    @Test
    fun artworkPriorityFollowsArtThenAlbumArtThenDisplayIconThenUriThenPlaceholder() {
        val p1 = MusicArtworkLoader.resolvePriorityChoice(
            hasArtBitmap = true,
            hasAlbumArtBitmap = true,
            hasDisplayIconBitmap = true,
            artUri = "https://cdn.example.com/art.jpg",
            albumArtUri = "content://media/external/audio/albumart/1",
            displayIconUri = "content://media/external/audio/albumart/2"
        )
        assertEquals(ArtworkMetadataPriority.ART, p1.first)

        val p2 = MusicArtworkLoader.resolvePriorityChoice(
            hasArtBitmap = false,
            hasAlbumArtBitmap = true,
            hasDisplayIconBitmap = true,
            artUri = "https://cdn.example.com/art.jpg",
            albumArtUri = "content://media/external/audio/albumart/1",
            displayIconUri = null
        )
        assertEquals(ArtworkMetadataPriority.ALBUM_ART, p2.first)

        val p3 = MusicArtworkLoader.resolvePriorityChoice(
            hasArtBitmap = false,
            hasAlbumArtBitmap = false,
            hasDisplayIconBitmap = true,
            artUri = "https://cdn.example.com/art.jpg",
            albumArtUri = null,
            displayIconUri = null
        )
        assertEquals(ArtworkMetadataPriority.DISPLAY_ICON, p3.first)

        val p4 = MusicArtworkLoader.resolvePriorityChoice(
            hasArtBitmap = false,
            hasAlbumArtBitmap = false,
            hasDisplayIconBitmap = false,
            artUri = "  ",
            albumArtUri = "content://media/external/audio/albumart/42",
            displayIconUri = "content://media/external/audio/albumart/99"
        )
        assertEquals(ArtworkMetadataPriority.URI, p4.first)
        assertEquals("content://media/external/audio/albumart/42", p4.second)

        val p5 = MusicArtworkLoader.resolvePriorityChoice(
            hasArtBitmap = false,
            hasAlbumArtBitmap = false,
            hasDisplayIconBitmap = false,
            artUri = null,
            albumArtUri = "",
            displayIconUri = null
        )
        assertEquals(ArtworkMetadataPriority.NONE, p5.first)
        assertNull(p5.second)
    }

    @Test
    fun tikTokYouTubeAndYouTubeShortsAreBlockedWhileMusicPlayersAreAllowed() {
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.zhiliaoapp.musically"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.ss.android.ugc.trill"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.ss.android.ugc.aweme"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.zhiliaoapp.musically.go"))

        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.google.android.youtube"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.google.android.youtube.tv"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("app.revanced.android.youtube"))
        assertFalse(MusicAppFilter.isAllowedMusicPackage("com.vanced.android.youtube"))

        assertFalse(MusicAppFilter.isValidMusicMetadata("in.krosbits.musicolet", "Funny Clip #shorts", "Creator"))

        assertTrue(MusicAppFilter.isAllowedMusicPackage("com.spotify.music"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("com.google.android.apps.youtube.music"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("app.revanced.android.apps.youtube.music"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("in.krosbits.musicolet"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("com.afmobi.boomplayer"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("com.apple.android.music"))
        assertTrue(MusicAppFilter.isAllowedMusicPackage("org.akanework.gramophone"))

        val evaluator = MusicSessionEvaluator("com.dynamicbeta.app")
        val tikTokPlaying = RawMusicSessionSnapshot(
            sessionId = "s_tt",
            packageName = "com.zhiliaoapp.musically",
            playbackStateCode = PlaybackState.STATE_PLAYING,
            positionMs = 1_000L,
            title = "FYP Sound",
            artist = "Creator",
            durationMs = 30_000L
        )
        val youtubePlaying = RawMusicSessionSnapshot(
            sessionId = "s_yt",
            packageName = "com.google.android.youtube",
            playbackStateCode = PlaybackState.STATE_PLAYING,
            positionMs = 5_000L,
            title = "Vlog Episode 1",
            artist = "Channel",
            durationMs = 600_000L
        )
        assertEquals(MusicSessionDecision.Ignored, evaluator.evaluate(tikTokPlaying, 1_000L))
        assertEquals(MusicSessionDecision.Ignored, evaluator.evaluate(youtubePlaying, 1_000L))
    }

    @Test
    fun openingMusicAppWithoutActivePlaybackDoesNotTriggerDynamicMusic() {
        val evaluator = MusicSessionEvaluator("com.dynamicbeta.app")

        val idleSession = RawMusicSessionSnapshot(
            sessionId = "s_spotify",
            packageName = "com.spotify.music",
            playbackStateCode = PlaybackState.STATE_NONE,
            positionMs = 0L,
            title = null,
            artist = null
        )
        assertEquals(MusicSessionDecision.Ignored, evaluator.evaluate(idleSession, 100L))

        val coldPausedCachedTrack = RawMusicSessionSnapshot(
            sessionId = "s_spotify",
            packageName = "com.spotify.music",
            playbackStateCode = PlaybackState.STATE_PAUSED,
            positionMs = 45_000L,
            title = "Yesterday Track",
            artist = "Artist",
            durationMs = 200_000L
        )
        assertEquals(MusicSessionDecision.Ignored, evaluator.evaluate(coldPausedCachedTrack, 200L))
    }

    @Test
    fun playingPauseResumeTrackChangeStopErrorEndAndDestroyFollowExactLifecycle() {
        val evaluator = MusicSessionEvaluator("com.dynamicbeta.app")

        val playSongA = RawMusicSessionSnapshot(
            sessionId = "s1",
            packageName = "com.spotify.music",
            playbackStateCode = PlaybackState.STATE_PLAYING,
            positionMs = 10_000L,
            lastPositionUpdateElapsedMs = 1_000L,
            title = "Song A",
            artist = "Artist A",
            durationMs = 180_000L
        )
        val dPlay = evaluator.evaluate(playSongA, 2_000L) as MusicSessionDecision.Active
        assertTrue(dPlay.isPlaying)
        assertEquals("Song A", dPlay.title)
        assertEquals(11_000L, dPlay.positionMs)

        val pauseSongA = playSongA.copy(
            playbackStateCode = PlaybackState.STATE_PAUSED,
            positionMs = 42_000L
        )
        val dPause = evaluator.evaluate(pauseSongA, 3_000L) as MusicSessionDecision.Active
        assertFalse(dPause.isPlaying)
        assertEquals("Song A", dPause.title)
        assertEquals(42_000L, dPause.positionMs)

        val resumeSongA = pauseSongA.copy(
            playbackStateCode = PlaybackState.STATE_PLAYING,
            positionMs = 42_000L,
            lastPositionUpdateElapsedMs = 4_000L
        )
        val dResume = evaluator.evaluate(resumeSongA, 5_000L) as MusicSessionDecision.Active
        assertTrue(dResume.isPlaying)
        assertEquals(43_000L, dResume.positionMs)

        val playSongB = resumeSongA.copy(
            positionMs = 0L,
            lastPositionUpdateElapsedMs = 6_000L,
            title = "Song B",
            artist = "Artist B",
            durationMs = 210_000L
        )
        val dSongB = evaluator.evaluate(playSongB, 6_500L) as MusicSessionDecision.Active
        assertEquals("Song B", dSongB.title)
        assertNotEquals(dPlay.trackKey, dSongB.trackKey)

        val nearEndSongB = playSongB.copy(
            playbackStateCode = PlaybackState.STATE_PLAYING,
            positionMs = 209_200L,
            lastPositionUpdateElapsedMs = 215_000L
        )
        assertTrue(evaluator.evaluate(nearEndSongB, 215_200L) is MusicSessionDecision.Active)

        val autoEndedRewind = nearEndSongB.copy(
            playbackStateCode = PlaybackState.STATE_PAUSED,
            positionMs = 0L
        )
        assertEquals(MusicSessionDecision.Ended, evaluator.evaluate(autoEndedRewind, 216_000L))

        assertTrue(evaluator.evaluate(playSongA, 300_000L) is MusicSessionDecision.Active)
        val stopped = playSongA.copy(playbackStateCode = PlaybackState.STATE_STOPPED)
        assertEquals(MusicSessionDecision.Ended, evaluator.evaluate(stopped, 301_000L))

        assertTrue(evaluator.evaluate(playSongA, 302_000L) is MusicSessionDecision.Active)
        val errored = playSongA.copy(playbackStateCode = PlaybackState.STATE_ERROR)
        assertEquals(MusicSessionDecision.Ended, evaluator.evaluate(errored, 303_000L))

        assertTrue(evaluator.evaluate(playSongA, 304_000L) is MusicSessionDecision.Active)
        evaluator.onSessionDestroyed("s1")
        assertEquals(MusicSessionDecision.Ignored, evaluator.evaluate(pauseSongA, 305_000L))
    }

    @Test
    fun musicEndingOnlyClearsMusicWithoutDisruptingThreePillMultitasking() = runTest {
        val settings = MutableStateFlow(
            IslandSettings(
                multiActivityPillsEnabled = true,
                maxVisibleActivities = 3,
                preferMusicPriority = false
            )
        )
        val engine = IslandEngine(backgroundScope, settings)

        val timer = IslandActivity.Timer("t1", "android.clock", "Jam", "Timer", false, 120_000L, 300_000L, "02:00", false)
        val music = IslandActivity.Music(null, 0xFF24C866.toInt(), "Song A", "Artist A", null, null, true, 12_000L, 180_000L, "com.spotify.music", "k_a")
        val battery = IslandActivity.Battery(85, true, ChargingSource.AC, false, false, 1900, 18f)
        val bt = IslandActivity.Bluetooth(true, true, "TWS Pro", true, 92)

        engine.updateActivity(IslandActivityType.TIMER, timer)
        engine.updateActivity(IslandActivityType.MUSIC, music)
        engine.updateActivity(IslandActivityType.BATTERY, battery)
        engine.updateActivity(IslandActivityType.BLUETOOTH, bt)

        assertEquals(timer, engine.state.value.primaryActivity)
        assertEquals(music, engine.state.value.rightPillActivity)
        assertEquals(battery, engine.state.value.leftPillActivity)
        assertEquals(1, engine.state.value.queuedActivityCount)

        engine.clearActivity(IslandActivityType.MUSIC)

        assertEquals(timer, engine.state.value.primaryActivity)
        assertEquals(battery, engine.state.value.rightPillActivity)
        assertEquals(bt, engine.state.value.leftPillActivity)
        assertEquals(0, engine.state.value.queuedActivityCount)
    }
}