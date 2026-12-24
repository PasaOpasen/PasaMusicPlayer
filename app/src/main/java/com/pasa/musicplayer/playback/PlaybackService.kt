package com.pasa.musicplayer.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.pasa.musicplayer.MainActivity
import com.pasa.musicplayer.PasaMusicApp
import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.domain.SkipAvailability
import com.pasa.musicplayer.domain.SongEndFade
import java.util.concurrent.CopyOnWriteArrayList

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null
    private var exoPlayer: ExoPlayer? = null
    private var timerPausesAtEnd = false
    private var timerVolume = 1f
    private var gapResume: Runnable? = null
    private val handler = Handler(Looper.getMainLooper())
    private val songFadeTick = object : Runnable {
        override fun run() {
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

    override fun onCreate() {
        super.onCreate()
        val player = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        exoPlayer = player
        val sessionPlayer = SessionPlayer(player)
        val sessionIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        mediaSession = MediaSession.Builder(this, sessionPlayer)
            .setSessionActivity(sessionIntent)
            .setMediaButtonPreferences(emptyList())
            .build()
        val app = application as PasaMusicApp
        app.settings.addObserver(settingsObserver)
        applyPauseAtEnd()
        applySkipSilence()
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
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM) {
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
                applyOutputVolume()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                handler.removeCallbacks(songFadeTick)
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
        handler.post(refreshCommands)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val app = application as PasaMusicApp
        if (app.settings.settings.value.stopPlaybackOnClose) {
            mediaSession?.player?.pause()
            mediaSession?.player?.stop()
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        val app = application as PasaMusicApp
        app.settings.removeObserver(settingsObserver)
        app.sleepTimer.detach()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        exoPlayer = null
        super.onDestroy()
    }

    private fun applyPauseAtEnd() {
        val gap = (application as PasaMusicApp).settings.settings.value.songGapMs
        exoPlayer?.pauseAtEndOfMediaItems = timerPausesAtEnd || gap > 0L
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

    private fun applySkipSilence() {
        exoPlayer?.skipSilenceEnabled =
            (application as PasaMusicApp).settings.settings.value.skipSilence
    }

    private fun applyOutputVolume() {
        val player = exoPlayer ?: return
        val duration = player.duration.takeIf { it > 0L } ?: 0L
        val songVolume = SongEndFade.volume(
            durationMs = duration,
            positionMs = player.currentPosition.coerceAtLeast(0L),
            fadeMs = (application as PasaMusicApp).settings.settings.value.songFadeMs,
        )
        player.volume = SongEndFade.combined(timerVolume, songVolume)
    }

    private fun cancelGapResume() {
        gapResume?.let { handler.removeCallbacks(it) }
        gapResume = null
    }

    private class SessionPlayer(player: Player) : ForwardingPlayer(player) {
        private val listeners = CopyOnWriteArrayList<Player.Listener>()
        private var lastPrevious = true
        private var lastNext = true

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
            if (!canSkipPrevious()) {
                builder
                    .remove(Player.COMMAND_SEEK_TO_PREVIOUS)
                    .remove(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
            }
            if (!canSkipNext()) {
                builder
                    .remove(Player.COMMAND_SEEK_TO_NEXT)
                    .remove(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
            }
            return builder.build()
        }

        override fun isCommandAvailable(command: Int): Boolean = when (command) {
            Player.COMMAND_SEEK_BACK, Player.COMMAND_SEEK_FORWARD -> false
            Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> canSkipPrevious()
            Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> canSkipNext()
            else -> super.isCommandAvailable(command)
        }

        fun publishCommandsIfChanged() {
            val previous = canSkipPrevious()
            val next = canSkipNext()
            if (previous == lastPrevious && next == lastNext) return
            lastPrevious = previous
            lastNext = next
            val commands = availableCommands
            listeners.forEach { it.onAvailableCommandsChanged(commands) }
        }

        private fun canSkipPrevious(): Boolean = SkipAvailability.canSkipPrevious(
            hasPrevious = hasPreviousMediaItem(),
            positionMs = currentPosition.coerceAtLeast(0L),
            restartAfterMs = OPEN_SONG_RESTART_MS,
        )

        override fun seekToPrevious() {
            if (currentPosition > OPEN_SONG_RESTART_MS) {
                seekTo(0)
            } else if (hasPreviousMediaItem()) {
                seekToPreviousMediaItem()
            }
        }

        private fun canSkipNext(): Boolean = SkipAvailability.canSkipNext(hasNextMediaItem())

        companion object {
            private const val OPEN_SONG_RESTART_MS = 3_000L
        }
    }

    companion object {
        private const val COMMAND_REFRESH_MS = 400L
        private const val SONG_FADE_STEP_MS = 100L
    }
}
