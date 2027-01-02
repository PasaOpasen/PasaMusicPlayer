package com.pasa.musicplayer.data

import com.pasa.musicplayer.domain.AudioFocusMode
import com.pasa.musicplayer.domain.FilterPanelGroups
import com.pasa.musicplayer.domain.HiddenTabs
import com.pasa.musicplayer.domain.HomeIdle
import com.pasa.musicplayer.domain.HomeSections
import com.pasa.musicplayer.domain.KeepScreenMode
import com.pasa.musicplayer.domain.LibraryMinDuration
import com.pasa.musicplayer.domain.ListCoverSize
import com.pasa.musicplayer.domain.ListFontSize
import com.pasa.musicplayer.domain.MarqueeSpeed
import com.pasa.musicplayer.domain.PreviousRestart
import com.pasa.musicplayer.domain.RecentListen
import com.pasa.musicplayer.domain.SleepTimer
import com.pasa.musicplayer.domain.SongCrossfade
import com.pasa.musicplayer.domain.SongEndFade
import com.pasa.musicplayer.domain.SongStartFade
import com.pasa.musicplayer.domain.StartTabMode

object SettingsBackup {
    fun encode(settings: AppSettings): String = buildString {
        append("{")
        append("\"theme\": ").append(quote(settings.themeId)).append(", ")
        append("\"tags\": ").append(settings.showTagsInLists).append(", ")
        append("\"durationTags\": ").append(settings.showDurationTagsInLists).append(", ")
        append("\"rating\": ").append(settings.showRatingInLists).append(", ")
        append("\"album\": ").append(settings.showAlbumInLists).append(", ")
        append("\"compact\": ").append(settings.compactSongRows).append(", ")
        append("\"covers\": ").append(quote(settings.listCoverSize)).append(", ")
        append("\"screen\": ").append(quote(settings.keepScreenMode)).append(", ")
        append("\"scan\": ").append(settings.scanLibraryOnStart).append(", ")
        append("\"stopOnClose\": ").append(settings.stopPlaybackOnClose).append(", ")
        append("\"assignTag\": ").append(settings.assignCreatedTagToOpenSong).append(", ")
        append("\"timerFade\": ").append(settings.timerFadeMs).append(", ")
        append("\"songFade\": ").append(settings.songFadeMs).append(", ")
        append("\"songFadeIn\": ").append(settings.songFadeInMs).append(", ")
        append("\"gap\": ").append(settings.songGapMs).append(", ")
        append("\"unavailable\": ").append(settings.showUnavailableSongs).append(", ")
        append("\"silence\": ").append(settings.skipSilence).append(", ")
        append("\"folders\": [")
        append(settings.excludedLibraryFolders.joinToString(", ") { quote(it) })
        append("], ")
        append("\"normalize\": ").append(settings.normalizeVolume).append(", ")
        append("\"soundCover\": ").append(settings.generateSoundCover).append(", ")
        append("\"recent\": ").append(settings.recentQueueLimit).append(", ")
        append("\"crossfade\": ").append(settings.crossfadeEnabled).append(", ")
        append("\"crossfadeMs\": ").append(settings.crossfadeMs).append(", ")
        append("\"backup\": ").append(settings.backupReminderEnabled).append(", ")
        append("\"backupCreated\": ").append(settings.backupReminderTagsCreated).append(", ")
        append("\"backupAssigned\": ").append(settings.backupReminderTagsAssigned).append(", ")
        append("\"backupRemoved\": ").append(settings.backupReminderTagsRemoved).append(", ")
        append("\"backupQueues\": ").append(settings.backupReminderQueuesCreated).append(", ")
        append("\"backupDeleted\": ").append(settings.backupReminderQueuesDeleted).append(", ")
        append("\"startTab\": ").append(quote(settings.startTabMode)).append(", ")
        append("\"home\": ").append(quote(HomeSections.encode(settings.hiddenHomeSections))).append(", ")
        append("\"marquee\": ").append(settings.marqueeEnabled).append(", ")
        append("\"marqueeSpeed\": ").append(quote(settings.marqueeSpeed)).append(", ")
        append("\"font\": ").append(quote(settings.listFontSize)).append(", ")
        append("\"path\": ").append(settings.showSongPathInLists).append(", ")
        append("\"albumOther\": ").append(settings.showAlbumInOtherLists).append(", ")
        append("\"guess\": ").append(settings.guessArtistFromTitle).append(", ")
        append("\"miniCover\": ").append(settings.showMiniPlayerCover).append(", ")
        append("\"pauseWired\": ").append(settings.pauseOnWiredDisconnect).append(", ")
        append("\"pauseBluetooth\": ").append(settings.pauseOnBluetoothDisconnect).append(", ")
        append("\"resume\": ").append(settings.resumeOnOutputReconnect).append(", ")
        append("\"resumeOnStart\": ").append(settings.resumePlaybackOnStart).append(", ")
        append("\"recentMin\": ").append(settings.recentMinListenSec).append(", ")
        append("\"playBluetooth\": ").append(settings.playOnBluetoothConnect).append(", ")
        append("\"confirmShuffle\": ").append(settings.confirmQueueShuffle).append(", ")
        append("\"highlight\": ").append(settings.highlightMiniPlayerOnSongChange).append(", ")
        append("\"miniPrevious\": ").append(settings.miniPreviousRestartMs).append(", ")
        append("\"playerPrevious\": ").append(settings.playerPreviousRestartMs).append(", ")
        append("\"minDuration\": ").append(settings.minLibraryDurationSec).append(", ")
        append("\"originalTitles\": ").append(settings.showOriginalTitles).append(", ")
        append("\"focus\": ").append(quote(settings.audioFocusMode)).append(", ")
        append("\"miniRemaining\": ").append(settings.showMiniRemainingTime).append(", ")
        append("\"miniNext\": ").append(settings.showMiniNextSong).append(", ")
        append("\"miniSplit\": ").append(settings.splitMiniPlayerDetails).append(", ")
        append("\"volumeSkip\": ").append(settings.volumeKeysSkipWhenScreenOff).append(", ")
        append("\"homeIdle\": ").append(settings.homeIdleMinutes).append(", ")
        append("\"hiddenTabs\": ").append(quote(HiddenTabs.encode(settings.hiddenTabs))).append(", ")
        append("\"listRemaining\": ").append(settings.showListRemainingTime).append(", ")
        append("\"details\": ").append(settings.showSongDetails).append(", ")
        append("\"haptic\": ").append(settings.hapticFeedback).append(", ")
        append("\"miniSoundCover\": ").append(settings.showSoundCoverInMiniPlayer).append(", ")
        append("\"pauseBackground\": ").append(settings.pauseOnBackground).append(", ")
        append("\"cyclicTabs\": ").append(settings.cyclicBottomTabs).append(", ")
        append("\"profile\": ").append(quote(SettingsProfiles.normalize(settings.settingsProfileId))).append(", ")
        append("\"overrides\": ").append(quote(SettingsProfiles.encodeOverrides(settings.userSettingKeys)))
        append("}")
    }

    internal fun decode(item: JsonObject?): AppSettings? {
        if (item == null || item.keys().isEmpty()) return null
        val base = AppSettings()
        return base.copy(
            themeId = item.string("theme").ifBlank { base.themeId },
            showTagsInLists = flag(item, "tags", base.showTagsInLists),
            showDurationTagsInLists = flag(item, "durationTags", base.showDurationTagsInLists),
            showRatingInLists = flag(item, "rating", base.showRatingInLists),
            showAlbumInLists = flag(item, "album", base.showAlbumInLists),
            compactSongRows = flag(item, "compact", base.compactSongRows),
            listCoverSize = ListCoverSize.normalize(item.string("covers").ifBlank { base.listCoverSize }),
            keepScreenMode = KeepScreenMode.normalize(item.string("screen").ifBlank { base.keepScreenMode }),
            scanLibraryOnStart = flag(item, "scan", base.scanLibraryOnStart),
            stopPlaybackOnClose = flag(item, "stopOnClose", base.stopPlaybackOnClose),
            assignCreatedTagToOpenSong = flag(item, "assignTag", base.assignCreatedTagToOpenSong),
            timerFadeMs = SleepTimer.normalizeFadeMs(item.longOrNull("timerFade") ?: base.timerFadeMs),
            songFadeMs = SleepTimer.normalizeFadeMs(item.longOrNull("songFade") ?: base.songFadeMs),
            songFadeInMs = SleepTimer.normalizeFadeMs(item.longOrNull("songFadeIn") ?: SongStartFade.DEFAULT_MS),
            songGapMs = com.pasa.musicplayer.domain.SongGap.normalize(item.longOrNull("gap") ?: base.songGapMs),
            showUnavailableSongs = flag(item, "unavailable", base.showUnavailableSongs),
            skipSilence = flag(item, "silence", base.skipSilence),
            excludedLibraryFolders = item.stringList("folders").map {
                com.pasa.musicplayer.domain.Folders.normalize(it)
            }.filter { it.isNotEmpty() }.toSet(),
            normalizeVolume = flag(item, "normalize", base.normalizeVolume),
            generateSoundCover = flag(item, "soundCover", base.generateSoundCover),
            recentQueueLimit = com.pasa.musicplayer.domain.RecentQueueLimit.normalize(
                item.intOrNull("recent") ?: base.recentQueueLimit,
            ),
            crossfadeEnabled = flag(item, "crossfade", base.crossfadeEnabled),
            crossfadeMs = SleepTimer.normalizeFadeMs(item.longOrNull("crossfadeMs") ?: SongCrossfade.DEFAULT_MS),
            backupReminderEnabled = flag(item, "backup", base.backupReminderEnabled),
            backupReminderTagsCreated = flag(item, "backupCreated", base.backupReminderTagsCreated),
            backupReminderTagsAssigned = flag(item, "backupAssigned", base.backupReminderTagsAssigned),
            backupReminderTagsRemoved = flag(item, "backupRemoved", base.backupReminderTagsRemoved),
            backupReminderQueuesCreated = flag(item, "backupQueues", base.backupReminderQueuesCreated),
            backupReminderQueuesDeleted = flag(item, "backupDeleted", base.backupReminderQueuesDeleted),
            startTabMode = StartTabMode.normalize(item.string("startTab").ifBlank { base.startTabMode }),
            hiddenHomeSections = HomeSections.decode(item.string("home")),
            marqueeEnabled = flag(item, "marquee", base.marqueeEnabled),
            marqueeSpeed = MarqueeSpeed.normalize(item.string("marqueeSpeed").ifBlank { base.marqueeSpeed }),
            listFontSize = ListFontSize.normalize(item.string("font").ifBlank { base.listFontSize }),
            showSongPathInLists = flag(item, "path", base.showSongPathInLists),
            showAlbumInOtherLists = flag(item, "albumOther", base.showAlbumInOtherLists),
            guessArtistFromTitle = flag(item, "guess", base.guessArtistFromTitle),
            showMiniPlayerCover = flag(item, "miniCover", base.showMiniPlayerCover),
            pauseOnWiredDisconnect = flag(item, "pauseWired", base.pauseOnWiredDisconnect),
            pauseOnBluetoothDisconnect = flag(item, "pauseBluetooth", base.pauseOnBluetoothDisconnect),
            resumeOnOutputReconnect = flag(item, "resume", base.resumeOnOutputReconnect),
            resumePlaybackOnStart = flag(item, "resumeOnStart", base.resumePlaybackOnStart),
            recentMinListenSec = RecentListen.normalize(item.intOrNull("recentMin") ?: base.recentMinListenSec),
            playOnBluetoothConnect = flag(item, "playBluetooth", base.playOnBluetoothConnect),
            confirmQueueShuffle = flag(item, "confirmShuffle", base.confirmQueueShuffle),
            highlightMiniPlayerOnSongChange = flag(item, "highlight", base.highlightMiniPlayerOnSongChange),
            miniPreviousRestartMs = PreviousRestart.normalize(
                item.longOrNull("miniPrevious") ?: PreviousRestart.MINI_DEFAULT_MS,
                PreviousRestart.MINI_DEFAULT_MS,
            ),
            playerPreviousRestartMs = PreviousRestart.normalize(
                item.longOrNull("playerPrevious") ?: PreviousRestart.PLAYER_DEFAULT_MS,
                PreviousRestart.PLAYER_DEFAULT_MS,
            ),
            minLibraryDurationSec = LibraryMinDuration.normalize(
                item.intOrNull("minDuration") ?: LibraryMinDuration.DEFAULT_SECONDS,
            ),
            showOriginalTitles = flag(item, "originalTitles", base.showOriginalTitles),
            audioFocusMode = AudioFocusMode.normalize(item.string("focus").ifBlank { base.audioFocusMode }),
            showMiniRemainingTime = flag(item, "miniRemaining", base.showMiniRemainingTime),
            showMiniNextSong = flag(item, "miniNext", base.showMiniNextSong),
            splitMiniPlayerDetails = flag(item, "miniSplit", base.splitMiniPlayerDetails),
            volumeKeysSkipWhenScreenOff = flag(item, "volumeSkip", base.volumeKeysSkipWhenScreenOff),
            homeIdleMinutes = HomeIdle.normalize(item.intOrNull("homeIdle") ?: HomeIdle.DEFAULT_MINUTES),
            hiddenTabs = HiddenTabs.decode(item.string("hiddenTabs")),
            showListRemainingTime = flag(item, "listRemaining", base.showListRemainingTime),
            showSongDetails = flag(item, "details", base.showSongDetails),
            hapticFeedback = flag(item, "haptic", base.hapticFeedback),
            showSoundCoverInMiniPlayer = flag(item, "miniSoundCover", base.showSoundCoverInMiniPlayer),
            pauseOnBackground = flag(item, "pauseBackground", base.pauseOnBackground),
            cyclicBottomTabs = flag(item, "cyclicTabs", base.cyclicBottomTabs),
            filterOpenGroups = FilterPanelGroups.DEFAULT,
            settingsProfileId = SettingsProfiles.normalize(item.string("profile").ifBlank { SettingsProfiles.DEFAULT }),
            userSettingKeys = if (item.has("overrides") || item.has("profile")) {
                SettingsProfiles.decodeOverrides(item.string("overrides"))
            } else {
                SettingsProfiles.PROFILE_KEYS
            },
        )
    }

    private fun flag(item: JsonObject, key: String, fallback: Boolean): Boolean =
        if (item.has(key)) item.bool(key) else fallback

    private fun quote(value: String): String = buildString {
        append('"')
        value.forEach { ch ->
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                else -> append(ch)
            }
        }
        append('"')
    }
}
