package com.dynamicbeta.app.features.music

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.media.MediaMetadata
import android.media.browse.MediaBrowser
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.SessionToken
import com.dynamicbeta.app.core.system.SystemControlsHelper
import com.dynamicbeta.app.island.IslandActivity
import com.dynamicbeta.app.island.IslandActivityType
import com.dynamicbeta.app.island.IslandEngine
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.max

class MusicIslandController(
    private val context: Context,
    private val scope: CoroutineScope,
    private val controlsHelper: SystemControlsHelper,
    private val islandEngine: IslandEngine
) {
    private data class CandidateEntry(
        val decision: MusicSessionDecision.Active,
        val artworkSource: ArtworkSource,
        val updatedAtElapsedMs: Long,
        val platformController: MediaController? = null,
        val media3Controller: androidx.media3.session.MediaController? = null,
        val isBroadcastFallback: Boolean = false
    )

    private class BrowserClientHolder(
        val sessionId: String,
        val component: ComponentName,
        var browser: MediaBrowser? = null,
        var controller: MediaController? = null,
        var callback: MediaController.Callback? = null
    )

    private class Media3ClientHolder(
        val sessionId: String,
        val component: ComponentName,
        var future: ListenableFuture<androidx.media3.session.MediaController>? = null,
        var controller: androidx.media3.session.MediaController? = null,
        var listener: Player.Listener? = null
    )

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val mediaSessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private val evaluator = MusicSessionEvaluator(context.packageName)
    private val artworkLoader = MusicArtworkLoader(context, controlsHelper)

    private val browserHolders = LinkedHashMap<ComponentName, BrowserClientHolder>()
    private val media3Holders = LinkedHashMap<ComponentName, Media3ClientHolder>()
    private val directControllers = LinkedHashMap<String, Pair<MediaController, MediaController.Callback>>()
    private val activeCandidates = LinkedHashMap<String, CandidateEntry>()

    private var isStarted = false
    private var primarySessionId: String? = null
    private var currentRenderedTrackKey: String? = null
    private var currentLoadedArtwork: LoadedArtwork? = null
    private var artworkLoadJob: Job? = null
    private var progressJob: Job? = null
    private var discoveryJob: Job? = null

    private val _musicActivity = MutableStateFlow<IslandActivity.Music?>(null)
    val musicActivity: StateFlow<IslandActivity.Music?> = _musicActivity.asStateFlow()

    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
            val anyMediaUsage = configs.orEmpty().any { cfg ->
                val u = cfg.audioAttributes.usage
                u == AudioAttributes.USAGE_MEDIA || u == AudioAttributes.USAGE_UNKNOWN
            } || audioManager.isMusicActive

            scheduleDiscoveryAndSync(audioActiveHint = anyMediaUsage)
        }
    }

    private val broadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent == null) return
            handleMusicBroadcast(intent)
        }
    }

    fun start() {
        if (!isStarted) {
            isStarted = true
            runCatching {
                audioManager.registerAudioPlaybackCallback(playbackCallback, mainHandler)
            }
            val filter = IntentFilter().apply {
                BROADCAST_ACTIONS.forEach { addAction(it) }
            }
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.registerReceiver(broadcastReceiver, filter, Context.RECEIVER_EXPORTED)
                } else {
                    context.registerReceiver(broadcastReceiver, filter)
                }
            }
        }
        scheduleDiscoveryAndSync(audioActiveHint = audioManager.isMusicActive)
    }

    fun stop() {
        if (!isStarted) return
        isStarted = false
        discoveryJob?.cancel()
        discoveryJob = null
        runCatching { audioManager.unregisterAudioPlaybackCallback(playbackCallback) }
        runCatching { context.unregisterReceiver(broadcastReceiver) }
        releaseAllConnections()
        evaluator.clearAll()
        artworkLoader.clearAll()
        clearMusicDisplay()
    }

    fun togglePlayPause() {
        val primary = primarySessionId?.let { activeCandidates[it] }
        if (primary != null) {
            if (primary.decision.isPlaying) {
                evaluator.markManualPauseRequested(primary.decision.sessionId)
            }
            when {
                primary.platformController != null -> {
                    if (primary.decision.isPlaying) {
                        primary.platformController.transportControls.pause()
                    } else {
                        primary.platformController.transportControls.play()
                    }
                }
                primary.media3Controller != null -> {
                    if (primary.decision.isPlaying) {
                        primary.media3Controller.pause()
                    } else {
                        primary.media3Controller.play()
                    }
                }
                else -> {
                    sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
                    val toggledPlaying = !primary.decision.isPlaying
                    val updatedDecision = primary.decision.copy(isPlaying = toggledPlaying)
                    activeCandidates[primary.decision.sessionId] = primary.copy(
                        decision = updatedDecision,
                        updatedAtElapsedMs = SystemClock.elapsedRealtime()
                    )
                    reselectAndPublish()
                }
            }
        } else {
            sendMediaKey(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
        }
        islandEngine.keepExpandedAlive()
    }

    fun skipNext() {
        val primary = primarySessionId?.let { activeCandidates[it] }
        when {
            primary?.platformController != null -> primary.platformController.transportControls.skipToNext()
            primary?.media3Controller != null -> primary.media3Controller.seekToNext()
            else -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_NEXT)
        }
        islandEngine.keepExpandedAlive()
    }

    fun skipPrevious() {
        val primary = primarySessionId?.let { activeCandidates[it] }
        when {
            primary?.platformController != null -> primary.platformController.transportControls.skipToPrevious()
            primary?.media3Controller != null -> primary.media3Controller.seekToPrevious()
            else -> sendMediaKey(KeyEvent.KEYCODE_MEDIA_PREVIOUS)
        }
        islandEngine.keepExpandedAlive()
    }

    fun seekFraction(fraction: Float) {
        val primary = primarySessionId?.let { activeCandidates[it] } ?: return
        val duration = primary.decision.durationMs
        if (duration <= 0L) return
        val targetMs = (duration * fraction.coerceIn(0f, 1f)).toLong()
        when {
            primary.platformController != null -> primary.platformController.transportControls.seekTo(targetMs)
            primary.media3Controller != null -> primary.media3Controller.seekTo(targetMs)
        }
        islandEngine.keepExpandedAlive()
    }

    private fun scheduleDiscoveryAndSync(audioActiveHint: Boolean) {
        discoveryJob?.cancel()
        discoveryJob = scope.launch {
            if (!isStarted) return@launch
            probeDirectActiveSessions()
            if (audioActiveHint || audioManager.isMusicActive) {
                discoverAndConnectMusicServices()
            }
            refreshAllConnectedControllers()
            if (!audioActiveHint && !audioManager.isMusicActive) {
                delay(450L)
                if (!audioManager.isMusicActive) {
                    pruneStoppedBroadcastSessions()
                    refreshAllConnectedControllers()
                }
            }
        }
    }

    private fun probeDirectActiveSessions() {
        val controllers = runCatching {
            mediaSessionManager.getActiveSessions(null)
        }.getOrNull() ?: return

        val seenIds = HashSet<String>()
        for (controller in controllers) {
            val pkg = controller.packageName ?: continue
            if (!MusicAppFilter.isAllowedMusicPackage(pkg, context.packageName)) continue
            val sid = "direct:$pkg:${controller.sessionToken.hashCode()}"
            seenIds.add(sid)
            if (!directControllers.containsKey(sid)) {
                val cb = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) {
                        syncPlatformController(sid, controller)
                    }

                    override fun onMetadataChanged(metadata: MediaMetadata?) {
                        syncPlatformController(sid, controller)
                    }

                    override fun onSessionDestroyed() {
                        directControllers.remove(sid)?.let { (c, callback) ->
                            runCatching { c.unregisterCallback(callback) }
                        }
                        handleSessionRemoved(sid)
                    }
                }
                runCatching { controller.registerCallback(cb, mainHandler) }
                directControllers[sid] = controller to cb
            }
            syncPlatformController(sid, controller)
        }

        val staleIds = directControllers.keys.filter { it !in seenIds }
        for (sid in staleIds) {
            directControllers.remove(sid)?.let { (c, cb) ->
                runCatching { c.unregisterCallback(cb) }
            }
            handleSessionRemoved(sid)
        }
    }

    private fun discoverAndConnectMusicServices() {
        val pm = context.packageManager
        val media3Components = LinkedHashSet<ComponentName>()

        for (action in MEDIA3_SERVICE_ACTIONS) {
            val services = queryExportedServices(pm, action)
            for (comp in services) {
                if (MusicAppFilter.isAllowedMusicService(comp.packageName, comp.className, context.packageName)) {
                    media3Components.add(comp)
                }
            }
        }

        for (comp in media3Components.take(MAX_SERVICE_CONNECTIONS)) {
            connectMedia3ServiceIfNeeded(comp)
        }

        val browserComponents = queryExportedServices(pm, ACTION_MEDIA_BROWSER_SERVICE)
            .filter { comp ->
                comp !in media3Components &&
                    MusicAppFilter.isAllowedMusicService(comp.packageName, comp.className, context.packageName)
            }

        for (comp in browserComponents.take(MAX_SERVICE_CONNECTIONS)) {
            connectBrowserServiceIfNeeded(comp)
        }
    }

    @Suppress("DEPRECATION")
    private fun queryExportedServices(pm: PackageManager, action: String): List<ComponentName> {
        val intent = Intent(action)
        val resolved = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(intent, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                pm.queryIntentServices(intent, 0)
            }
        }.getOrDefault(emptyList())

        return resolved.mapNotNull { info ->
            val si = info.serviceInfo ?: return@mapNotNull null
            if (!si.exported || !si.enabled) return@mapNotNull null
            val pkg = si.packageName?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val cls = si.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            ComponentName(pkg, cls)
        }.distinct()
    }

    private fun connectBrowserServiceIfNeeded(component: ComponentName) {
        val existing = browserHolders[component]
        if (existing != null && existing.browser?.isConnected == true) {
            existing.controller?.let { syncPlatformController(existing.sessionId, it) }
            return
        }
        if (existing != null) {
            disconnectBrowserHolder(existing)
            browserHolders.remove(component)
        }

        val sessionId = "browser:${component.flattenToShortString()}"
        val holder = BrowserClientHolder(sessionId = sessionId, component = component)
        browserHolders[component] = holder

        val connectionCallback = object : MediaBrowser.ConnectionCallback() {
            override fun onConnected() {
                if (!isStarted) {
                    disconnectBrowserHolder(holder)
                    return
                }
                val b = holder.browser ?: return
                val token = runCatching { b.sessionToken }.getOrNull() ?: return
                val controller = runCatching { MediaController(context, token) }.getOrNull() ?: return
                val cb = object : MediaController.Callback() {
                    override fun onPlaybackStateChanged(state: PlaybackState?) {
                        syncPlatformController(holder.sessionId, controller)
                    }

                    override fun onMetadataChanged(metadata: MediaMetadata?) {
                        syncPlatformController(holder.sessionId, controller)
                    }

                    override fun onSessionDestroyed() {
                        disconnectBrowserHolder(holder)
                        browserHolders.remove(component)
                        handleSessionRemoved(holder.sessionId)
                    }
                }
                holder.controller = controller
                holder.callback = cb
                runCatching { controller.registerCallback(cb, mainHandler) }
                syncPlatformController(holder.sessionId, controller)
            }

            override fun onConnectionSuspended() {
                holder.controller?.let { c ->
                    holder.callback?.let { cb -> runCatching { c.unregisterCallback(cb) } }
                }
                holder.controller = null
                holder.callback = null
                handleSessionRemoved(holder.sessionId)
            }

            override fun onConnectionFailed() {
                disconnectBrowserHolder(holder)
                browserHolders.remove(component)
                handleSessionRemoved(holder.sessionId)
            }
        }

        runCatching {
            val browser = MediaBrowser(context, component, connectionCallback, Bundle())
            holder.browser = browser
            browser.connect()
        }.onFailure {
            browserHolders.remove(component)
        }
    }

    private fun connectMedia3ServiceIfNeeded(component: ComponentName) {
        val existing = media3Holders[component]
        if (existing != null && existing.controller?.isConnected == true) {
            existing.controller?.let { syncMedia3Controller(existing.sessionId, component.packageName, it) }
            return
        }
        if (existing != null && existing.future?.isDone == false) {
            return
        }
        if (existing != null) {
            disconnectMedia3Holder(existing)
            media3Holders.remove(component)
        }

        val sessionId = "media3:${component.flattenToShortString()}"
        val holder = Media3ClientHolder(sessionId = sessionId, component = component)
        media3Holders[component] = holder

        runCatching {
            val token = SessionToken(context, component)
            val future = androidx.media3.session.MediaController.Builder(context, token).buildAsync()
            holder.future = future
            future.addListener({
                val controller = runCatching { future.get() }.getOrNull()
                if (controller == null || !isStarted) {
                    if (controller != null) runCatching { controller.release() }
                    media3Holders.remove(component)
                    handleSessionRemoved(sessionId)
                    return@addListener
                }
                val listener = object : Player.Listener {
                    override fun onEvents(player: Player, events: Player.Events) {
                        syncMedia3Controller(sessionId, component.packageName, controller)
                    }
                }
                holder.controller = controller
                holder.listener = listener
                controller.addListener(listener)
                syncMedia3Controller(sessionId, component.packageName, controller)
            }, ContextCompat.getMainExecutor(context))
        }.onFailure {
            media3Holders.remove(component)
        }
    }

    private fun refreshAllConnectedControllers() {
        directControllers.forEach { (sid, pair) ->
            syncPlatformController(sid, pair.first)
        }
        browserHolders.values.toList().forEach { holder ->
            val ctrl = holder.controller
            if (ctrl != null) {
                syncPlatformController(holder.sessionId, ctrl)
            }
        }
        media3Holders.values.toList().forEach { holder ->
            val ctrl = holder.controller
            if (ctrl != null) {
                if (!ctrl.isConnected) {
                    disconnectMedia3Holder(holder)
                    media3Holders.remove(holder.component)
                    handleSessionRemoved(holder.sessionId)
                } else {
                    syncMedia3Controller(holder.sessionId, holder.component.packageName, ctrl)
                }
            }
        }
    }

    private fun syncPlatformController(sessionId: String, controller: MediaController) {
        val pkg = controller.packageName.orEmpty()
        val playback = controller.playbackState
        val metadata = controller.metadata
        val stateCode = playback?.state ?: PlaybackState.STATE_NONE

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE)
        val album = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM)
        val lyrics = metadata?.getString(MediaMetadata.METADATA_KEY_DISPLAY_DESCRIPTION)
        val durationMs = max(0L, metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION) ?: 0L)

        val snapshot = RawMusicSessionSnapshot(
            sessionId = sessionId,
            packageName = pkg,
            playbackStateCode = stateCode,
            positionMs = max(0L, playback?.position ?: 0L),
            lastPositionUpdateElapsedMs = playback?.lastPositionUpdateTime ?: 0L,
            playbackSpeed = playback?.playbackSpeed ?: 1f,
            title = title,
            artist = artist,
            album = album,
            lyrics = lyrics,
            durationMs = durationMs
        )

        val nowElapsed = SystemClock.elapsedRealtime()
        when (val decision = evaluator.evaluate(snapshot, nowElapsed)) {
            is MusicSessionDecision.Ignored -> {
                if (activeCandidates.remove(sessionId) != null) {
                    reselectAndPublish()
                }
            }
            is MusicSessionDecision.Ended -> {
                activeCandidates.remove(sessionId)
                reselectAndPublish()
            }
            is MusicSessionDecision.Active -> {
                activeCandidates.keys
                    .filter { it.startsWith("broadcast:$pkg") }
                    .toList()
                    .forEach { activeCandidates.remove(it) }

                val artSource = MusicArtworkLoader.extractFromPlatformMetadata(metadata)
                activeCandidates[sessionId] = CandidateEntry(
                    decision = decision,
                    artworkSource = artSource,
                    updatedAtElapsedMs = nowElapsed,
                    platformController = controller
                )
                reselectAndPublish()
            }
        }
    }

    private fun syncMedia3Controller(
        sessionId: String,
        packageName: String,
        controller: androidx.media3.session.MediaController
    ) {
        if (!controller.isConnected) {
            handleSessionRemoved(sessionId)
            return
        }

        val mappedState = when {
            controller.playerError != null -> PlaybackState.STATE_ERROR
            controller.playbackState == Player.STATE_IDLE -> PlaybackState.STATE_NONE
            controller.playbackState == Player.STATE_ENDED -> PlaybackState.STATE_STOPPED
            controller.isPlaying -> PlaybackState.STATE_PLAYING
            controller.playbackState == Player.STATE_BUFFERING && controller.playWhenReady -> PlaybackState.STATE_BUFFERING
            controller.playbackState == Player.STATE_READY && !controller.playWhenReady -> PlaybackState.STATE_PAUSED
            else -> PlaybackState.STATE_PAUSED
        }

        val meta = controller.mediaMetadata
        val duration = controller.duration.takeIf { it > 0L } ?: 0L
        val nowElapsed = SystemClock.elapsedRealtime()
        val snapshot = RawMusicSessionSnapshot(
            sessionId = sessionId,
            packageName = packageName,
            playbackStateCode = mappedState,
            positionMs = max(0L, controller.currentPosition),
            lastPositionUpdateElapsedMs = nowElapsed,
            playbackSpeed = controller.playbackParameters.speed,
            title = meta.title?.toString() ?: meta.displayTitle?.toString(),
            artist = meta.artist?.toString() ?: meta.albumArtist?.toString(),
            album = meta.albumTitle?.toString(),
            lyrics = meta.description?.toString(),
            durationMs = duration
        )

        when (val decision = evaluator.evaluate(snapshot, nowElapsed)) {
            is MusicSessionDecision.Ignored -> {
                if (activeCandidates.remove(sessionId) != null) {
                    reselectAndPublish()
                }
            }
            is MusicSessionDecision.Ended -> {
                activeCandidates.remove(sessionId)
                reselectAndPublish()
            }
            is MusicSessionDecision.Active -> {
                activeCandidates.keys
                    .filter { it.startsWith("broadcast:$packageName") }
                    .toList()
                    .forEach { activeCandidates.remove(it) }

                val artSource = MusicArtworkLoader.extractFromMedia3Metadata(meta)
                activeCandidates[sessionId] = CandidateEntry(
                    decision = decision,
                    artworkSource = artSource,
                    updatedAtElapsedMs = nowElapsed,
                    media3Controller = controller
                )
                reselectAndPublish()
            }
        }
    }

    private fun handleMusicBroadcast(intent: Intent) {
        val action = intent.action.orEmpty()
        val resolvedPkg = resolveBroadcastPackage(intent, action) ?: return
        if (!MusicAppFilter.isAllowedMusicPackage(resolvedPkg, context.packageName)) return

        val hasLiveControllerForPkg = activeCandidates.values.any {
            !it.isBroadcastFallback && it.decision.packageName.equals(resolvedPkg, ignoreCase = true)
        }
        if (hasLiveControllerForPkg) return

        val sessionId = "broadcast:$resolvedPkg"
        if (action.endsWith("playbackcomplete") || action.endsWith("queuechanged") && intent.getBooleanExtra("empty", false)) {
            evaluator.onSessionDestroyed(sessionId)
            if (activeCandidates.remove(sessionId) != null) {
                reselectAndPublish()
            }
            return
        }

        val existing = activeCandidates[sessionId]
        val track = intent.getStringExtra("track")?.trim()
            ?: intent.getStringExtra("title")?.trim()
            ?: existing?.decision?.title
        val artist = intent.getStringExtra("artist")?.trim()
            ?: existing?.decision?.artist
        val album = intent.getStringExtra("album")?.trim()
            ?: existing?.decision?.album

        val duration = readLongExtra(intent, "duration", "length")
            .takeIf { it > 0L } ?: (existing?.decision?.durationMs ?: 0L)
        val pos = readLongExtra(intent, "position", "playbackPosition")
            .takeIf { it >= 0L } ?: (existing?.decision?.positionMs ?: 0L)

        val isPlaying = when {
            intent.hasExtra("playing") -> intent.getBooleanExtra("playing", false)
            intent.hasExtra("isplaying") -> intent.getBooleanExtra("isplaying", false)
            intent.hasExtra("playstate") -> intent.getBooleanExtra("playstate", false)
            else -> audioManager.isMusicActive
        }

        val stateCode = when {
            isPlaying -> PlaybackState.STATE_PLAYING
            intent.getBooleanExtra("stopped", false) -> PlaybackState.STATE_STOPPED
            else -> PlaybackState.STATE_PAUSED
        }

        val nowElapsed = SystemClock.elapsedRealtime()
        val snapshot = RawMusicSessionSnapshot(
            sessionId = sessionId,
            packageName = resolvedPkg,
            playbackStateCode = stateCode,
            positionMs = pos,
            lastPositionUpdateElapsedMs = nowElapsed,
            playbackSpeed = 1f,
            title = track,
            artist = artist,
            album = album,
            durationMs = duration
        )

        when (val decision = evaluator.evaluate(snapshot, nowElapsed)) {
            is MusicSessionDecision.Ignored -> {
                if (activeCandidates.remove(sessionId) != null) {
                    reselectAndPublish()
                }
            }
            is MusicSessionDecision.Ended -> {
                activeCandidates.remove(sessionId)
                reselectAndPublish()
            }
            is MusicSessionDecision.Active -> {
                val artSource = extractBroadcastArtwork(intent) ?: existing?.artworkSource ?: ArtworkSource.None
                activeCandidates[sessionId] = CandidateEntry(
                    decision = decision,
                    artworkSource = artSource,
                    updatedAtElapsedMs = nowElapsed,
                    isBroadcastFallback = true
                )
                reselectAndPublish()
            }
        }
    }

    private fun resolveBroadcastPackage(intent: Intent, action: String): String? {
        intent.`package`?.takeIf { it.isNotBlank() }?.let { return it }
        intent.getStringExtra("package")?.takeIf { it.isNotBlank() }?.let { return it }
        intent.getStringExtra("app_package")?.takeIf { it.isNotBlank() }?.let { return it }
        return when {
            action.startsWith("com.spotify.music.") -> "com.spotify.music"
            action.startsWith("com.miui.player.") -> "com.miui.player"
            action.startsWith("com.samsung.sec.android.MusicPlayer.") -> "com.sec.android.app.music"
            action.startsWith("com.apple.android.music.") -> "com.apple.android.music"
            action.startsWith("com.amazon.mp3.") -> "com.amazon.mp3"
            action.startsWith("com.maxmpz.audioplayer.") -> "com.maxmpz.audioplayer"
            action.startsWith("com.htc.music.") -> "com.htc.music"
            else -> null
        }
    }

    @Suppress("DEPRECATION")
    private fun extractBroadcastArtwork(intent: Intent): ArtworkSource? {
        val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra("album_art", Bitmap::class.java)
                ?: intent.getParcelableExtra("art", Bitmap::class.java)
        } else {
            (intent.getParcelableExtra("album_art") as? Bitmap)
                ?: (intent.getParcelableExtra("art") as? Bitmap)
        }
        if (bmp != null && !bmp.isRecycled && bmp.width > 0 && bmp.height > 0) {
            return ArtworkSource.EmbeddedBitmap(bmp, "bcast_bmp_${bmp.generationId}")
        }
        val uriExtra = MusicArtworkLoader.firstNonBlankUri(
            intent.getStringExtra("albumArtUri"),
            intent.getStringExtra("artUri"),
            intent.getStringExtra("artwork_url")
        )
        if (uriExtra != null) {
            return ArtworkSource.UriSource(uriExtra)
        }
        val albumId = readLongExtra(intent, "albumId", "album_id")
        if (albumId > 0L) {
            val uri = ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                albumId
            )
            return ArtworkSource.UriSource(uri.toString())
        }
        return null
    }

    private fun pruneStoppedBroadcastSessions() {
        if (audioManager.isMusicActive) return
        val nowElapsed = SystemClock.elapsedRealtime()
        val toRemove = mutableListOf<String>()
        for ((sid, entry) in activeCandidates) {
            if (!entry.isBroadcastFallback) continue
            if (entry.decision.isPlaying) {
                val elapsedSinceUpdate = max(0L, nowElapsed - entry.updatedAtElapsedMs)
                val projectedPos = entry.decision.positionMs + elapsedSinceUpdate
                val reachedEnd = entry.decision.durationMs > 0L &&
                    projectedPos >= (entry.decision.durationMs - 1_500L)
                if (reachedEnd || elapsedSinceUpdate > 3_000L) {
                    toRemove.add(sid)
                }
            }
        }
        if (toRemove.isNotEmpty()) {
            toRemove.forEach { sid ->
                evaluator.onSessionDestroyed(sid)
                activeCandidates.remove(sid)
            }
            reselectAndPublish()
        }
    }

    private fun handleSessionRemoved(sessionId: String) {
        evaluator.onSessionDestroyed(sessionId)
        if (activeCandidates.remove(sessionId) != null || primarySessionId == sessionId) {
            reselectAndPublish()
        }
    }

    private fun reselectAndPublish() {
        val chosen = activeCandidates.values
            .sortedWith(
                compareByDescending<CandidateEntry> { it.decision.isPlaying }
                    .thenByDescending { !it.isBroadcastFallback }
                    .thenByDescending { it.updatedAtElapsedMs }
            )
            .firstOrNull()

        if (chosen == null) {
            clearMusicDisplay()
            return
        }

        primarySessionId = chosen.decision.sessionId
        val decision = chosen.decision
        val trackChanged = decision.trackKey != currentRenderedTrackKey

        if (trackChanged) {
            artworkLoadJob?.cancel()
            artworkLoadJob = null
            currentRenderedTrackKey = decision.trackKey
            currentLoadedArtwork = artworkLoader.getCached(decision.trackKey, chosen.artworkSource)
        } else if (currentLoadedArtwork == null && chosen.artworkSource !is ArtworkSource.None) {
            currentLoadedArtwork = artworkLoader.getCached(decision.trackKey, chosen.artworkSource)
        }

        val artForDisplay = currentLoadedArtwork?.bitmap?.takeIf { !it.isRecycled }
        val dominantForDisplay = currentLoadedArtwork?.dominantColorArgb ?: defaultAccentForPackage(decision.packageName)

        val musicState = IslandActivity.Music(
            albumArt = artForDisplay,
            dominantColorArgb = dominantForDisplay,
            title = decision.title,
            artist = decision.artist,
            album = decision.album,
            lyricsText = decision.lyrics,
            isPlaying = decision.isPlaying,
            currentPositionMs = decision.positionMs,
            durationMs = decision.durationMs,
            packageName = decision.packageName,
            mediaKey = decision.trackKey
        )

        if (_musicActivity.value != musicState) {
            _musicActivity.value = musicState
            islandEngine.updateActivity(IslandActivityType.MUSIC, musicState)
        }

        val expectedCacheKey = "${decision.trackKey}||${chosen.artworkSource.sourceId}"
        if (chosen.artworkSource !is ArtworkSource.None &&
            currentLoadedArtwork?.cacheKey != expectedCacheKey &&
            artworkLoadJob?.isActive != true
        ) {
            val targetSessionId = decision.sessionId
            val targetTrackKey = decision.trackKey
            val targetSource = chosen.artworkSource
            artworkLoadJob = scope.launch {
                val loaded = artworkLoader.loadArtworkAsync(targetTrackKey, targetSource)
                if (!isActive || loaded == null) return@launch
                if (primarySessionId != targetSessionId || currentRenderedTrackKey != targetTrackKey) return@launch
                currentLoadedArtwork = loaded
                val latest = _musicActivity.value ?: return@launch
                if (latest.mediaKey != targetTrackKey) return@launch
                val updatedWithArt = latest.copy(
                    albumArt = loaded.bitmap,
                    dominantColorArgb = loaded.dominantColorArgb
                )
                _musicActivity.value = updatedWithArt
                islandEngine.updateActivity(IslandActivityType.MUSIC, updatedWithArt)
            }
        }

        if (decision.isPlaying) {
            startProgressTicker()
        } else {
            progressJob?.cancel()
            progressJob = null
        }
    }

    private fun startProgressTicker() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                delay(500L)
                val sid = primarySessionId ?: break
                val entry = activeCandidates[sid] ?: break
                if (!entry.decision.isPlaying) break

                when {
                    entry.platformController != null -> {
                        syncPlatformController(sid, entry.platformController)
                    }
                    entry.media3Controller != null -> {
                        syncMedia3Controller(sid, entry.decision.packageName, entry.media3Controller)
                    }
                    entry.isBroadcastFallback -> {
                        if (!audioManager.isMusicActive) {
                            pruneStoppedBroadcastSessions()
                            break
                        }
                        val current = _musicActivity.value ?: break
                        val elapsed = max(0L, SystemClock.elapsedRealtime() - entry.updatedAtElapsedMs)
                        val nextPos = entry.decision.positionMs + elapsed
                        val clamped = if (current.durationMs > 0L) minOf(nextPos, current.durationMs) else nextPos
                        if (clamped != current.currentPositionMs) {
                            val updated = current.copy(currentPositionMs = clamped)
                            _musicActivity.value = updated
                            islandEngine.updateActivity(IslandActivityType.MUSIC, updated)
                        }
                    }
                }
            }
        }
    }

    private fun clearMusicDisplay() {
        progressJob?.cancel()
        progressJob = null
        artworkLoadJob?.cancel()
        artworkLoadJob = null
        primarySessionId = null
        currentRenderedTrackKey = null
        currentLoadedArtwork = null
        if (_musicActivity.value != null) {
            _musicActivity.value = null
        }
        islandEngine.clearActivity(IslandActivityType.MUSIC)
    }

    private fun releaseAllConnections() {
        directControllers.values.forEach { (c, cb) ->
            runCatching { c.unregisterCallback(cb) }
        }
        directControllers.clear()

        browserHolders.values.forEach { disconnectBrowserHolder(it) }
        browserHolders.clear()

        media3Holders.values.forEach { disconnectMedia3Holder(it) }
        media3Holders.clear()

        activeCandidates.clear()
    }

    private fun disconnectBrowserHolder(holder: BrowserClientHolder) {
        holder.controller?.let { c ->
            holder.callback?.let { cb -> runCatching { c.unregisterCallback(cb) } }
        }
        holder.controller = null
        holder.callback = null
        holder.browser?.let { b ->
            runCatching { if (b.isConnected) b.disconnect() else b.disconnect() }
        }
        holder.browser = null
    }

    private fun disconnectMedia3Holder(holder: Media3ClientHolder) {
        holder.controller?.let { c ->
            holder.listener?.let { l -> runCatching { c.removeListener(l) } }
            runCatching { c.release() }
        }
        holder.controller = null
        holder.listener = null
        holder.future?.let { f ->
            runCatching { androidx.media3.session.MediaController.releaseFuture(f) }
        }
        holder.future = null
    }

    private fun sendMediaKey(keyCode: Int) {
        val eventTime = SystemClock.uptimeMillis()
        runCatching {
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, keyCode, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, keyCode, 0))
        }
    }

    private fun readLongExtra(intent: Intent, vararg keys: String): Long {
        for (key in keys) {
            if (!intent.hasExtra(key)) continue
            val longVal = intent.getLongExtra(key, -1L)
            if (longVal >= 0L) return longVal
            val intVal = intent.getIntExtra(key, -1)
            if (intVal >= 0) return intVal.toLong()
        }
        return -1L
    }

    private fun defaultAccentForPackage(packageName: String): Int {
        val lower = packageName.lowercase()
        return when {
            lower.contains("spotify") -> 0xFF24C866.toInt()
            lower.contains("youtube.music") -> 0xFFFF4545.toInt()
            lower.contains("apple.android.music") -> 0xFFFF375F.toInt()
            else -> 0xFF168BFF.toInt()
        }
    }

    companion object {
        private const val MAX_SERVICE_CONNECTIONS = 14
        private const val ACTION_MEDIA_BROWSER_SERVICE = "android.media.browse.MediaBrowserService"
        private val MEDIA3_SERVICE_ACTIONS = listOf(
            "androidx.media3.session.MediaSessionService",
            "androidx.media3.session.MediaLibraryService"
        )
        private val BROADCAST_ACTIONS = listOf(
            "com.spotify.music.metadatachanged",
            "com.spotify.music.playbackstatechanged",
            "com.spotify.music.queuechanged",
            "com.android.music.metachanged",
            "com.android.music.playstatechanged",
            "com.android.music.playbackcomplete",
            "com.miui.player.metachanged",
            "com.miui.player.playstatechanged",
            "com.miui.player.playbackcomplete",
            "com.samsung.sec.android.MusicPlayer.metachanged",
            "com.apple.android.music.metachanged",
            "com.amazon.mp3.metachanged",
            "com.maxmpz.audioplayer.TRACK_CHANGED",
            "com.maxmpz.audioplayer.STATUS_CHANGED",
            "com.htc.music.metachanged",
            "com.htc.music.playbackcomplete"
        )
    }
}