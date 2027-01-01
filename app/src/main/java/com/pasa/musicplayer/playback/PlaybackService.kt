package com.pasa.musicplayer.playback

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.audiofx.LoudnessEnhancer
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommands
import kotlin.math.ln
import com.pasa.musicplayer.MainActivity
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.domain.SessionSkipCommands
import com.pasa.musicplayer.domain.SongCrossfade
import com.pasa.musicplayer.domain.SongEndFade
import java.util.concurrent.CopyOnWriteArrayList

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var overlapPlayer: ExoPlayer? = null
    private var overlapIndex = -1
    private var overlapStartedAt = 0L
    private var overlapFadeMs = 0L
    private var finishingCrossfade = false
    private var timerPausesAtEnd = false
    private var timerVolume = 1f
    private var gapResume: Runnable? = null
    private var loudness: LoudnessEnhancer? = null
    private var loudnessSession = 0
    private var outputMonitor: OutputDisconnectMonitor? = null
    private var audioFocus: AudioFocusMonitor? = null
    private var screenReceiver: ScreenOffVolumeSkip? = null
    private var focusDucked = false
    private var volumeKeysSkip = false
    private val handler = Handler(Looper.getMainLooper())
    private val songFadeTick = object : Runnable {
        override fun run() {
            updateCrossfade()
            applyOutputVolume()
            if (exoPlayer?.isPlaying == true) {
                handler.postDelayed(this, SONG_FADE_STEP_MS)
            }
        }
    }
    private val settingsObserver: (AppSettings) -> Unit = { next ->
        handler.post {
            applyPauseAtEnd()
            applySkipSilence()
            audioFocus?.applyMode()
            applyVolumeKeySkip()
            if (!next.crossfadeEnabled) stopOverlap()
            applyOutputVolume()
            if (next.songGapMs <= 0L && gapResume != null && !timerPausesAtEnd) {
                cancelGapResume()
                continueAfterGap()
            }
        }
    }
    private val refreshCommands = object : Runnable {
        override fun run() {
            (mediaSession?.player as? SessionPlayer)?.publishCommandsIfChanged()
            handler.postDelayed(this, COMMAND_REFRESH_MS)
        }
    }
    private var shuttingDown = false
    private var sessionCommands: SessionCommands = SessionCommands.EMPTY

    override fun onCreate() {
        super.onCreate()
        running = this
        setMediaNotificationProvider(
            SkipAwareNotificationProvider(this) {
                val player = mediaSession?.player as? SessionPlayer
                (player?.canSkipPrevious() == true) to (player?.canSkipNext() == true)
            },
        )
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                false,
            )
            .setHandleAudioBecomingNoisy(false)
            .build()
        exoPlayer = player
        publishPlaybackSession(player)
        val sessionPlayer = SessionPlayer(player)
        val sessionIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        mediaSession = MediaSession.Builder(this, sessionPlayer)
            .setSessionActivity(sessionIntent)
            .setCallback(MediaButtons())
            .setMediaButtonPreferences(headsetButtons())
            .build()
        val app = application as PasaMusicApp
        app.settings.addObserver(settingsObserver)
        applyPauseAtEnd()
        applySkipSilence()
        audioFocus = AudioFocusMonitor(
            context = this,
            settings = { app.settings.settings.value },
            isPlaying = { exoPlayer?.isPlaying == true || overlapPlayer?.isPlaying == true },
            pause = {
                exoPlayer?.pause()
                overlapPlayer?.pause()
            },
            play = { exoPlayer?.play() },
            setDucked = { ducked ->
                focusDucked = ducked
                applyOutputVolume()
            },
        ).also { it.start() }
        screenReceiver = ScreenOffVolumeSkip(
            context = this,
            settings = { app.settings.settings.value },
            onChanged = { applyVolumeKeySkip() },
            onSkip = { direction ->
                handler.post {
                    val player = mediaSession?.player ?: return@post
                    if (direction > 0) player.seekToNext() else player.seekToPrevious()
                }
            },
        ).also { it.start() }
        applyVolumeKeySkip()
        outputMonitor = OutputDisconnectMonitor(
            context = this,
            handler = handler,
            settings = { app.settings.settings.value },
            isPlaying = { exoPlayer?.isPlaying == true || overlapPlayer?.isPlaying == true },
            pause = {
                exoPlayer?.pause()
                overlapPlayer?.pause()
            },
            play = { exoPlayer?.play() },
        ).also { it.start() }
        app.sleepTimer.attach(
            pause = { mediaSession?.player?.pause() },
            volume = { level ->
                timerVolume = level
                applyOutputVolume()
            },
            pauseAtEnd = { enabled ->
                timerPausesAtEnd = enabled
                applyPauseAtEnd()
            },
        )
        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                publishPlaybackSession(player)
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) {
                    outputMonitor?.onUserPlaybackChanged()
                    audioFocus?.onUserPlaybackChanged()
                    if (playWhenReady) audioFocus?.onPlaybackStarted()
                }
                if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) {
                    if (overlapIndex >= 0) {
                        finishCrossfade()
                        return
                    }
                    onItemEnded()
                    return
                }
                if (gapResume == null) return
                if (!playWhenReady && reason == Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) {
                    cancelGapResume()
                } else if (playWhenReady && reason == Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) {
                    cancelGapResume()
                    continueAfterGap()
                }
            }

            override fun onPositionDiscontinuity(
                oldPosition: Player.PositionInfo,
                newPosition: Player.PositionInfo,
                reason: Int,
            ) {
                if (finishingCrossfade) {
                    finishingCrossfade = false
                } else if (overlapIndex >= 0 && reason != Player.DISCONTINUITY_REASON_AUTO_TRANSITION) {
                    stopOverlap()
                    applyPauseAtEnd()
                }
                if (
                    gapResume != null &&
                    reason != Player.DISCONTINUITY_REASON_AUTO_TRANSITION &&
                    reason != Player.DISCONTINUITY_REASON_REMOVE
                ) {
                    cancelGapResume()
                }
                applyOutputVolume()
            }

            override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                if (!finishingCrossfade && overlapIndex >= 0) {
                    stopOverlap()
                    applyPauseAtEnd()
                }
                applyOutputVolume()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                handler.removeCallbacks(songFadeTick)
                if (!isPlaying && overlapIndex >= 0 && !finishingCrossfade) {
                    val current = exoPlayer
                    val endedItem = current != null &&
                        current.duration > 0L &&
                        current.currentPosition >= current.duration - 250L
                    if (endedItem) {
                        finishCrossfade()
                    } else {
                        stopOverlap()
                        applyPauseAtEnd()
                    }
                }
                applyOutputVolume()
                if (isPlaying) handler.post(songFadeTick)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    app.sleepTimer.onCurrentSongEnded()
                }
                applyOutputVolume()
            }
        })
        applyOutputVolume()
        handler.post(refreshCommands)
    }

    internal fun skipSilenceEnabledForTest(): Boolean = exoPlayer?.skipSilenceEnabled == true

    internal fun playerVolumeForTest(): Float = exoPlayer?.volume ?: -1f

    internal fun volumeSkipActiveForTest(): Boolean = volumeKeysSkip

    internal fun devicePlaybackLocalForTest(): Boolean =
        mediaSession?.player?.deviceInfo?.playbackType == androidx.media3.common.DeviceInfo.PLAYBACK_TYPE_LOCAL

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_SHUTDOWN) {
            shutdownNow()
            return START_NOT_STICKY
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
        if (shuttingDown) null else mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val app = application as PasaMusicApp
        if (app.settings.settings.value.stopPlaybackOnClose) {
            shutdownNow()
            return
        }
        super.onTaskRemoved(rootIntent)
    }

    internal fun shutdownNow() {
        if (shuttingDown) return
        shuttingDown = true
        handler.removeCallbacksAndMessages(null)
        gapResume = null
        runCatching {
            exoPlayer?.pause()
            exoPlayer?.stop()
            exoPlayer?.clearMediaItems()
            overlapPlayer?.pause()
        }
        stopOverlap()
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        mediaSession?.run {
            runCatching { player.release() }
            runCatching { release() }
        }
        mediaSession = null
        exoPlayer = null
        stopSelf()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        val app = application as PasaMusicApp
        outputMonitor?.stop()
        outputMonitor = null
        audioFocus?.stop()
        screenReceiver?.stop()
        app.settings.removeObserver(settingsObserver)
        app.sleepTimer.detach()
        loudness?.release()
        loudness = null
        stopOverlap()
        overlapPlayer?.release()
        overlapPlayer = null
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        exoPlayer = null
        if (running === this) running = null
        super.onDestroy()
    }

    private fun applyPauseAtEnd() {
        val gap = (application as PasaMusicApp).settings.settings.value.songGapMs
        exoPlayer?.pauseAtEndOfMediaItems = timerPausesAtEnd || gap > 0L || overlapIndex >= 0
    }

    private fun onItemEnded() {
        val app = application as PasaMusicApp
        if (timerPausesAtEnd) {
            cancelGapResume()
            app.sleepTimer.onCurrentSongEnded()
            return
        }
        val gap = app.settings.settings.value.songGapMs
        if (gap <= 0L) return
        cancelGapResume()
        val resume = Runnable {
            gapResume = null
            continueAfterGap()
        }
        gapResume = resume
        handler.postDelayed(resume, gap)
    }

    private fun continueAfterGap() {
        val player = exoPlayer ?: return
        when {
            player.hasNextMediaItem() -> player.seekToNextMediaItem()
            player.repeatMode == Player.REPEAT_MODE_ONE -> player.seekTo(0)
            else -> return
        }
        player.play()
        applyOutputVolume()
    }

    private fun applyVolumeKeySkip() {
        val settings = (application as PasaMusicApp).settings.settings.value
        val next = settings.volumeKeysSkipWhenScreenOff && screenReceiver?.screenOff == true
        if (next == volumeKeysSkip) return
        volumeKeysSkip = next
        screenReceiver?.setWatchingVolume(next)
    }

    private fun applySkipSilence() {
        val enabled = (application as PasaMusicApp).settings.settings.value.skipSilence
        exoPlayer?.skipSilenceEnabled = enabled
        overlapPlayer?.skipSilenceEnabled = enabled
    }

    private fun applyOutputVolume() {
        val player = exoPlayer ?: return
        val duration = player.duration.takeIf { it > 0L } ?: 0L
        val settings = (application as PasaMusicApp).settings.settings.value
        val position = player.currentPosition.coerceAtLeast(0L)
        val gain = if (settings.normalizeVolume && PlaybackGain.enabled) {
            PlaybackGain.multiplier
        } else {
            1f
        }
        val mix = currentCrossfadeMix()
        val duck = if (focusDucked) com.pasa.musicplayer.domain.AudioFocusMode.DUCK_VOLUME else 1f
        if (mix != null) {
            val base = timerVolume.coerceIn(0f, 1f) * gain.coerceIn(0.4f, 1f) * duck
            player.volume = (base * mix.first).coerceIn(0f, 1f)
            overlapPlayer?.volume = (base * mix.second).coerceIn(0f, 1f)
        } else if (settings.crossfadeEnabled) {
            player.volume = timerVolume.coerceIn(0f, 1f) * gain.coerceIn(0.4f, 1f) * duck
            overlapPlayer?.volume = 0f
        } else {
            val songVolume = SongEndFade.volume(
                durationMs = duration,
                positionMs = position,
                fadeMs = settings.songFadeMs,
            )
            val startVolume = com.pasa.musicplayer.domain.SongStartFade.volume(
                positionMs = position,
                fadeMs = settings.songFadeInMs,
            )
            player.volume = SongEndFade.combined(timerVolume, startVolume, songVolume) * gain.coerceIn(0.4f, 1f) * duck
        }
        applyLoudness(if (settings.normalizeVolume && gain > 1f) gain else 1f)
    }

    private fun currentCrossfadeMix(): Pair<Float, Float>? {
        if (overlapIndex < 0 || overlapStartedAt == 0L || overlapFadeMs <= 0L) return null
        val elapsed = SystemClock.elapsedRealtime() - overlapStartedAt
        return SongCrossfade.mix(elapsed, overlapFadeMs)
    }

    private fun updateCrossfade() {
        val player = exoPlayer ?: return
        val settings = (application as PasaMusicApp).settings.settings.value
        val nextIndex = nextCrossfadeIndex(player)
        val canOverlap = SongCrossfade.canOverlap(
            enabled = settings.crossfadeEnabled,
            fadeMs = settings.crossfadeMs,
            gapMs = settings.songGapMs,
            timerPausesAtEnd = timerPausesAtEnd,
            repeatOne = player.repeatMode == Player.REPEAT_MODE_ONE,
            hasNext = nextIndex >= 0,
            isPlaying = player.isPlaying,
        )
        if (!canOverlap) {
            if (overlapIndex >= 0) {
                stopOverlap()
                applyPauseAtEnd()
            }
            return
        }
        val duration = player.duration
        if (duration <= 0L) return
        val remaining = (duration - player.currentPosition).coerceAtLeast(0L)
        if (overlapIndex >= 0) {
            if (overlapIndex != nextIndex) {
                stopOverlap()
                applyPauseAtEnd()
            } else {
                val elapsed = SystemClock.elapsedRealtime() - overlapStartedAt
                if (elapsed >= overlapFadeMs || overlapPlayer?.playbackState == Player.STATE_ENDED) {
                    finishCrossfade()
                }
                return
            }
        }
        if (!SongCrossfade.inWindow(remaining, settings.crossfadeMs)) return
        val item = player.getMediaItemAt(nextIndex)
        val overlap = overlapPlayer()
        overlap.setMediaItem(item)
        overlap.prepare()
        overlap.volume = 0f
        overlap.play()
        overlapIndex = nextIndex
        overlapStartedAt = SystemClock.elapsedRealtime()
        overlapFadeMs = settings.crossfadeMs
        applyPauseAtEnd()
    }

    private fun nextCrossfadeIndex(player: Player): Int = when {
        player.hasNextMediaItem() -> player.nextMediaItemIndex
        player.repeatMode == Player.REPEAT_MODE_ALL && player.mediaItemCount > 1 -> 0
        else -> -1
    }

    private fun overlapPlayer(): ExoPlayer {
        overlapPlayer?.let { return it }
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                false,
            )
            .setHandleAudioBecomingNoisy(false)
            .build()
        player.skipSilenceEnabled =
            (application as PasaMusicApp).settings.settings.value.skipSilence
        overlapPlayer = player
        return player
    }

    private fun finishCrossfade() {
        val player = exoPlayer ?: return
        val index = overlapIndex
        if (index < 0) return
        val position = overlapPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
        finishingCrossfade = true
        stopOverlap()
        applyPauseAtEnd()
        player.seekTo(index, position)
        player.play()
        applyOutputVolume()
    }

    private fun stopOverlap() {
        overlapPlayer?.stop()
        overlapPlayer?.clearMediaItems()
        overlapIndex = -1
        overlapStartedAt = 0L
        overlapFadeMs = 0L
    }

    private fun publishPlaybackSession(player: ExoPlayer) {
        val session = player.audioSessionId
        if (session > 0) {
            (application as PasaMusicApp).playbackSessionId = session
        }
    }

    private fun applyLoudness(gain: Float) {
        val session = exoPlayer?.audioSessionId ?: 0
        if (session <= 0 || gain <= 1f) {
            loudness?.enabled = false
            return
        }
        if (loudness == null || loudnessSession != session) {
            loudness?.release()
            loudness = runCatching { LoudnessEnhancer(session) }.getOrNull()
            loudnessSession = session
        }
        val boostMb = (20.0 * ln(gain.toDouble()) / ln(10.0) * 100.0).toInt().coerceIn(0, 800)
        loudness?.setTargetGain(boostMb)
        loudness?.enabled = boostMb > 0
    }

    private inner class MediaButtons : MediaSession.Callback {
        private var lastHookAt = 0L
        private var pendingHook: Runnable? = null

        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            val base = super.onConnect(session, controller)
            sessionCommands = base.availableSessionCommands
            return MediaSession.ConnectionResult.accept(
                base.availableSessionCommands,
                controllerCommands(controller, base.availablePlayerCommands, packageName),
            )
        }

        override fun onMediaButtonEvent(
            session: MediaSession,
            controllerInfo: MediaSession.ControllerInfo,
            intent: Intent,
        ): Boolean {
            val player = session.player
            @Suppress("DEPRECATION")
            val event = intent.getParcelableExtra<KeyEvent>(Intent.EXTRA_KEY_EVENT)
                ?: return super.onMediaButtonEvent(session, controllerInfo, intent)
            if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return true
            when (event.keyCode) {
                KeyEvent.KEYCODE_HEADSETHOOK -> onHeadsetHook(player)
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE -> toggle(player)
                KeyEvent.KEYCODE_MEDIA_PLAY -> {
                    outputMonitor?.onUserPlaybackChanged()
                    player.play()
                }
                KeyEvent.KEYCODE_MEDIA_PAUSE, KeyEvent.KEYCODE_MEDIA_STOP -> {
                    outputMonitor?.onUserPlaybackChanged()
                    player.pause()
                }
                KeyEvent.KEYCODE_MEDIA_NEXT, KeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> player.seekToNext()
                KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_REWIND -> player.seekToPrevious()
                KeyEvent.KEYCODE_VOLUME_UP -> if (volumeKeysSkip) player.seekToNext() else {
                    return super.onMediaButtonEvent(session, controllerInfo, intent)
                }
                KeyEvent.KEYCODE_VOLUME_DOWN -> if (volumeKeysSkip) player.seekToPrevious() else {
                    return super.onMediaButtonEvent(session, controllerInfo, intent)
                }
                else -> return super.onMediaButtonEvent(session, controllerInfo, intent)
            }
            return true
        }

        private fun onHeadsetHook(player: Player) {
            val now = SystemClock.uptimeMillis()
            if (now - lastHookAt <= 400L) {
                pendingHook?.let { handler.removeCallbacks(it) }
                pendingHook = null
                lastHookAt = 0L
                player.seekToNext()
                return
            }
            lastHookAt = now
            val task = Runnable {
                pendingHook = null
                toggle(player)
            }
            pendingHook = task
            handler.postDelayed(task, 400L)
        }

        private fun toggle(player: Player) {
            outputMonitor?.onUserPlaybackChanged()
            if (player.isPlaying) player.pause() else player.play()
        }
    }

    private fun cancelGapResume() {
        gapResume?.let { handler.removeCallbacks(it) }
        gapResume = null
    }

    private inner class SessionPlayer(player: Player) : ForwardingPlayer(player) {
        private val listeners = CopyOnWriteArrayList<Player.Listener>()
        private var lastPrevious = true
        private var lastNext = true
        private var lastSeekable = false

        override fun addListener(listener: Player.Listener) {
            listeners += listener
            super.addListener(listener)
        }

        override fun removeListener(listener: Player.Listener) {
            listeners -= listener
            super.removeListener(listener)
        }

        override fun getAvailableCommands(): Player.Commands {
            val builder = super.getAvailableCommands().buildUpon()
                .remove(Player.COMMAND_SEEK_BACK)
                .remove(Player.COMMAND_SEEK_FORWARD)
            if (canSkipPrevious()) {
                builder.add(Player.COMMAND_SEEK_TO_PREVIOUS)
                builder.add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            } else {
                builder.remove(Player.COMMAND_SEEK_TO_PREVIOUS)
                builder.remove(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            }
            if (canSkipNext()) {
                builder.add(Player.COMMAND_SEEK_TO_NEXT)
                builder.add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            } else {
                builder.remove(Player.COMMAND_SEEK_TO_NEXT)
                builder.remove(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            }
            return builder.build()
        }

        override fun isCommandAvailable(command: Int): Boolean = when (command) {
            Player.COMMAND_SEEK_BACK, Player.COMMAND_SEEK_FORWARD -> false
            Player.COMMAND_SEEK_TO_PREVIOUS,
            Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
            -> canSkipPrevious()
            Player.COMMAND_SEEK_TO_NEXT,
            Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
            -> canSkipNext()
            else -> super.isCommandAvailable(command)
        }

        fun publishCommandsIfChanged() {
            val previous = canSkipPrevious()
            val next = canSkipNext()
            val seekable = isCurrentMediaItemSeekable
            if (previous == lastPrevious && next == lastNext && seekable == lastSeekable) return
            lastPrevious = previous
            lastNext = next
            lastSeekable = seekable
            val session = mediaSession ?: return
            session.setMediaButtonPreferences(headsetButtons(previous, next))
            val controllers = buildList {
                addAll(session.connectedControllers)
                session.mediaNotificationControllerInfo?.let(::add)
            }
            if (sessionCommands != SessionCommands.EMPTY) {
                controllers.forEach { controller ->
                    session.setAvailableCommands(
                        controller,
                        sessionCommands,
                        controllerCommands(controller, availableCommands, packageName),
                    )
                }
            }
            onUpdateNotification(session, false)
            val commands = availableCommands
            listeners.forEach { it.onAvailableCommandsChanged(commands) }
        }

        private fun restartAfterMs(): Long =
            (application as PasaMusicApp).settings.settings.value.playerPreviousRestartMs

        fun canSkipPrevious(): Boolean = SessionSkipCommands.previousAllowed(
            hasPrevious = hasPreviousMediaItem(),
            positionMs = currentPosition.coerceAtLeast(0L),
            restartAfterMs = restartAfterMs(),
        )

        override fun seekToNext() {
            if (canSkipNext()) super.seekToNextMediaItem()
        }

        override fun seekToNextMediaItem() {
            seekToNext()
        }

        override fun seekToPrevious() {
            if (com.pasa.musicplayer.domain.PreviousRestart.shouldRestart(currentPosition, restartAfterMs())) {
                seekTo(0)
            } else if (hasPreviousMediaItem()) {
                super.seekToPreviousMediaItem()
            }
        }

        override fun seekToPreviousMediaItem() {
            seekToPrevious()
        }

        fun canSkipNext(): Boolean = SessionSkipCommands.nextAllowed(hasNextMediaItem())
    }

    companion object {
        const val ACTION_SHUTDOWN = "com.pasa.musicplayer.SHUTDOWN"
        private const val COMMAND_REFRESH_MS = 400L
        private const val SONG_FADE_STEP_MS = 100L

        @Volatile
        private var running: PlaybackService? = null

        private fun controllerCommands(
            controller: MediaSession.ControllerInfo,
            commands: Player.Commands,
            appPackage: String,
        ): Player.Commands {
            val builder = commands.buildUpon()
                .add(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)
                .add(Player.COMMAND_SEEK_TO_MEDIA_ITEM)
            if (controller.packageName == appPackage) {
                builder
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                    .add(Player.COMMAND_SEEK_TO_NEXT)
                    .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            }
            return builder.build()
        }

        fun volumeSkipActive(): Boolean = running?.volumeKeysSkip == true

        fun skipFromVolumeKey(up: Boolean) {
            val service = running ?: return
            service.handler.post {
                val player = service.mediaSession?.player ?: return@post
                if (up) player.seekToNext() else player.seekToPrevious()
            }
        }

        fun requestShutdown(context: Context) {
            val service = running
            if (service != null) {
                service.shutdownNow()
                return
            }
            runCatching {
                context.startService(
                    Intent(context, PlaybackService::class.java).setAction(ACTION_SHUTDOWN),
                )
            }
        }

        private fun headsetButtons(
            previousEnabled: Boolean = true,
            nextEnabled: Boolean = true,
        ): List<CommandButton> = listOf(
            CommandButton.Builder(CommandButton.ICON_PREVIOUS)
                .setPlayerCommand(Player.COMMAND_SEEK_TO_PREVIOUS)
                .setDisplayName("Предыдущая")
                .setSlots(CommandButton.SLOT_BACK)
                .setCustomIconResId(
                    if (previousEnabled) {
                        androidx.media3.session.R.drawable.media3_icon_previous
                    } else {
                        com.pasa.musicplayer.R.drawable.ic_skip_previous_dim
                    },
                )
                .setEnabled(true)
                .build(),
            CommandButton.Builder(CommandButton.ICON_PAUSE)
                .setPlayerCommand(Player.COMMAND_PLAY_PAUSE)
                .setDisplayName("Пуск")
                .setSlots(CommandButton.SLOT_CENTRAL)
                .build(),
            CommandButton.Builder(CommandButton.ICON_NEXT)
                .setPlayerCommand(Player.COMMAND_SEEK_TO_NEXT)
                .setDisplayName("Дальше")
                .setSlots(CommandButton.SLOT_FORWARD)
                .setCustomIconResId(
                    if (nextEnabled) {
                        androidx.media3.session.R.drawable.media3_icon_next
                    } else {
                        com.pasa.musicplayer.R.drawable.ic_skip_next_dim
                    },
                )
                .setEnabled(true)
                .build(),
        )
    }
}
