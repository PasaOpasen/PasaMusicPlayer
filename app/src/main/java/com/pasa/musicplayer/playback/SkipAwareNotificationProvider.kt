package com.pasa.musicplayer.playback

import android.content.Context
import android.os.Bundle
import androidx.media3.common.Player
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList
import com.pasa.musicplayer.R

class SkipAwareNotificationProvider(
    context: Context,
    private val skipState: () -> Pair<Boolean, Boolean>,
) : DefaultMediaNotificationProvider(context) {
    override fun getMediaButtons(
        session: MediaSession,
        playerCommands: Player.Commands,
        mediaButtonPreferences: ImmutableList<CommandButton>,
        showPauseButton: Boolean,
    ): ImmutableList<CommandButton> {
        val (previousEnabled, nextEnabled) = skipState()
        return ImmutableList.of(
            skipButton(
                enabled = previousEnabled,
                icon = CommandButton.ICON_PREVIOUS,
                enabledIcon = androidx.media3.session.R.drawable.media3_icon_previous,
                disabledIcon = R.drawable.ic_skip_previous_dim,
                name = "Предыдущая",
                command = Player.COMMAND_SEEK_TO_PREVIOUS,
                compactIndex = 0,
            ),
            CommandButton.Builder(if (showPauseButton) CommandButton.ICON_PAUSE else CommandButton.ICON_PLAY)
                .setPlayerCommand(Player.COMMAND_PLAY_PAUSE)
                .setDisplayName(if (showPauseButton) "Пауза" else "Пуск")
                .setIconResId(
                    if (showPauseButton) {
                        androidx.media3.session.R.drawable.media3_icon_pause
                    } else {
                        androidx.media3.session.R.drawable.media3_icon_play
                    },
                )
                .setExtras(compactExtras(1))
                .build(),
            skipButton(
                enabled = nextEnabled,
                icon = CommandButton.ICON_NEXT,
                enabledIcon = androidx.media3.session.R.drawable.media3_icon_next,
                disabledIcon = R.drawable.ic_skip_next_dim,
                name = "Дальше",
                command = Player.COMMAND_SEEK_TO_NEXT,
                compactIndex = 2,
            ),
        )
    }

    private fun skipButton(
        enabled: Boolean,
        icon: Int,
        enabledIcon: Int,
        disabledIcon: Int,
        name: String,
        command: Int,
        compactIndex: Int,
    ): CommandButton = CommandButton.Builder(icon)
        .setPlayerCommand(command)
        .setDisplayName(name)
        .setEnabled(enabled)
        .setIconResId(if (enabled) enabledIcon else disabledIcon)
        .setExtras(compactExtras(compactIndex))
        .build()

    private fun compactExtras(index: Int): Bundle = Bundle().apply {
        putInt(COMPACT_VIEW_INDEX, index)
    }

    companion object {
        private const val COMPACT_VIEW_INDEX = "androidx.media3.session.command.COMPACT_VIEW_INDEX"
    }
}
