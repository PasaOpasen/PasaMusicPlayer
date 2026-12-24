package com.pasa.musicplayer.playback

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.pasa.musicplayer.MainActivity

class PlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val exoPlayer = ExoPlayer.Builder(this)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .setSeekBackIncrementMs(SEEK_STEP_10_MS)
            .setSeekForwardIncrementMs(SEEK_STEP_10_MS)
            .build()
            .also { player ->
                player.pauseAtEndOfMediaItems = false
            }
        val player = object : ForwardingPlayer(exoPlayer) {
            override fun getAvailableCommands(): Player.Commands =
                super.getAvailableCommands().buildUpon()
                    .add(Player.COMMAND_SEEK_BACK)
                    .add(Player.COMMAND_SEEK_FORWARD)
                    .build()

            override fun isCommandAvailable(command: Int): Boolean =
                command == Player.COMMAND_SEEK_BACK ||
                    command == Player.COMMAND_SEEK_FORWARD ||
                    super.isCommandAvailable(command)
        }
        val sessionIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionIntent)
            .setCallback(SessionCallback())
            .setMediaButtonPreferences(seekButtons())
            .build()
        val app = application as com.pasa.musicplayer.PasaMusicApp
        app.sleepTimer.attach(
            pause = { mediaSession?.player?.pause() },
            volume = { level -> mediaSession?.player?.volume = level },
            pauseAtEnd = { enabled -> exoPlayer.pauseAtEndOfMediaItems = enabled },
        )
        exoPlayer.addListener(object : androidx.media3.common.Player.Listener {
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (
                    !playWhenReady &&
                    reason == androidx.media3.common.Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM
                ) {
                    app.sleepTimer.onCurrentSongEnded()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == androidx.media3.common.Player.STATE_ENDED) {
                    app.sleepTimer.onCurrentSongEnded()
                }
            }
        })
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        val app = application as com.pasa.musicplayer.PasaMusicApp
        if (app.settings.settings.value.stopPlaybackOnClose) {
            mediaSession?.player?.pause()
            mediaSession?.player?.stop()
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        (application as com.pasa.musicplayer.PasaMusicApp).sleepTimer.detach()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private inner class SessionCallback : MediaSession.Callback {
        override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
        ): MediaSession.ConnectionResult {
            return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                .setAvailableSessionCommands(
                    MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                        .add(SEEK_BACK_5_COMMAND)
                        .add(SEEK_FORWARD_5_COMMAND)
                        .add(SEEK_BACK_10_COMMAND)
                        .add(SEEK_FORWARD_10_COMMAND)
                        .build(),
                )
                .setMediaButtonPreferences(seekButtons())
                .build()
        }

        override fun onCustomCommand(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
            customCommand: SessionCommand,
            args: Bundle,
        ): ListenableFuture<SessionResult> {
            when (customCommand.customAction) {
                ACTION_SEEK_BACK_5 -> seekBy(session.player, -SEEK_STEP_5_MS)
                ACTION_SEEK_FORWARD_5 -> seekBy(session.player, SEEK_STEP_5_MS)
                ACTION_SEEK_BACK_10 -> seekBy(session.player, -SEEK_STEP_10_MS)
                ACTION_SEEK_FORWARD_10 -> seekBy(session.player, SEEK_STEP_10_MS)
                else -> return super.onCustomCommand(session, controller, customCommand, args)
            }
            return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
        }
    }

    companion object {
        const val SEEK_STEP_5_MS = 5_000L
        const val SEEK_STEP_10_MS = 10_000L
        private const val ACTION_SEEK_BACK_5 = "com.pasa.musicplayer.SEEK_BACK_5"
        private const val ACTION_SEEK_FORWARD_5 = "com.pasa.musicplayer.SEEK_FORWARD_5"
        private const val ACTION_SEEK_BACK_10 = "com.pasa.musicplayer.SEEK_BACK_10"
        private const val ACTION_SEEK_FORWARD_10 = "com.pasa.musicplayer.SEEK_FORWARD_10"
        private val SEEK_BACK_5_COMMAND = SessionCommand(ACTION_SEEK_BACK_5, Bundle.EMPTY)
        private val SEEK_FORWARD_5_COMMAND = SessionCommand(ACTION_SEEK_FORWARD_5, Bundle.EMPTY)
        private val SEEK_BACK_10_COMMAND = SessionCommand(ACTION_SEEK_BACK_10, Bundle.EMPTY)
        private val SEEK_FORWARD_10_COMMAND = SessionCommand(ACTION_SEEK_FORWARD_10, Bundle.EMPTY)

        private fun seekBy(player: Player, deltaMs: Long) {
            val duration = player.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: Long.MAX_VALUE
            val target = (player.currentPosition + deltaMs).coerceIn(0L, duration)
            player.seekTo(target)
        }

        private fun seekButtons(): List<CommandButton> = listOf(
            CommandButton.Builder(CommandButton.ICON_SKIP_BACK_5)
                .setSessionCommand(SEEK_BACK_5_COMMAND)
                .setDisplayName("Назад на 5 секунд")
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build(),
            CommandButton.Builder(CommandButton.ICON_SKIP_FORWARD_5)
                .setSessionCommand(SEEK_FORWARD_5_COMMAND)
                .setDisplayName("Вперёд на 5 секунд")
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build(),
            CommandButton.Builder(CommandButton.ICON_SKIP_BACK_10)
                .setSessionCommand(SEEK_BACK_10_COMMAND)
                .setDisplayName("Назад на 10 секунд")
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build(),
            CommandButton.Builder(CommandButton.ICON_SKIP_FORWARD_10)
                .setSessionCommand(SEEK_FORWARD_10_COMMAND)
                .setDisplayName("Вперёд на 10 секунд")
                .setSlots(CommandButton.SLOT_OVERFLOW)
                .build(),
        )
    }
}
