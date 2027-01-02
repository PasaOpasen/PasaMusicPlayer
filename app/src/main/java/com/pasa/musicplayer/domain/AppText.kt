package com.pasa.musicplayer.domain

object IntroRules {
    fun shouldShow(currentText: String, seenText: String, introSeen: Boolean): Boolean {
        if (seenText.isNotEmpty()) return seenText != currentText
        return !introSeen
    }

    fun shouldRememberWithoutShowing(
        currentText: String,
        seenText: String,
        introSeen: Boolean,
    ): Boolean = currentText.isNotEmpty() && seenText.isEmpty() && introSeen
}

object ChangelogRules {
    fun isFirstInstall(firstInstallTimeMs: Long, lastUpdateTimeMs: Long): Boolean {
        if (firstInstallTimeMs <= 0L || lastUpdateTimeMs <= 0L) return false
        return lastUpdateTimeMs - firstInstallTimeMs < FIRST_INSTALL_SLACK_MS
    }

    fun shouldShow(
        changelogText: String,
        currentVersion: String,
        lastSeenVersion: String,
        firstInstall: Boolean,
    ): Boolean {
        if (changelogText.isBlank() || currentVersion.isBlank()) return false
        if (lastSeenVersion == currentVersion) return false
        return lastSeenVersion.isNotBlank() || !firstInstall
    }

    fun shouldRememberWithoutShowing(
        currentVersion: String,
        lastSeenVersion: String,
        firstInstall: Boolean,
    ): Boolean = currentVersion.isNotBlank() && lastSeenVersion.isBlank() && firstInstall

    private const val FIRST_INSTALL_SLACK_MS = 2_000L
}

object ChangelogText {
    fun untilVersion(text: String, version: String): String {
        if (version.isBlank() || !mentionsVersion(text, version)) return text
        val lines = text.replace("\r\n", "\n").lines()
        val mention = lines.indexOfFirst { mentionsVersion(it, version) }
        if (mention < 0) return text
        var end = mention + 1
        while (end < lines.size && !lines[end].trim().startsWith("## ")) {
            end += 1
        }
        return lines.take(end).joinToString("\n").trimEnd()
    }

    private fun mentionsVersion(text: String, version: String): Boolean =
        Regex("(?<![\\d.])${Regex.escape(version)}(?![\\d.])").containsMatchIn(text)
}

object ScanRules {
    fun keepExistingLibrary(previousCount: Int, scannedCount: Int): Boolean {
        if (previousCount <= 0) return false
        return scannedCount * 2 < previousCount
    }

    fun includedSongCount(songs: List<Song>, excludedFolders: Set<String>): Int =
        songs.count { song -> !Folders.isExcluded(song.folder, excludedFolders) }

    fun keepExistingLibrary(
        previous: List<Song>,
        scanned: List<Song>,
        excludedFolders: Set<String>,
    ): Boolean = keepExistingLibrary(
        previousCount = includedSongCount(previous, excludedFolders),
        scannedCount = includedSongCount(scanned, excludedFolders),
    )

    fun reusableFingerprint(
        stored: String,
        storedSize: Long,
        storedModifiedMs: Long,
        size: Long,
        modifiedMs: Long,
    ): String? {
        if (stored.isBlank()) return null
        if (storedModifiedMs <= 0L) return null
        if (storedSize != size || storedModifiedMs != modifiedMs) return null
        return stored
    }
}

object PlaybackRecovery {
    fun shouldSkipToNext(errorCount: Int, itemCount: Int, hasNext: Boolean): Boolean {
        if (!hasNext || itemCount <= 1) return false
        return errorCount < itemCount
    }
}

object SkipAvailability {
    fun canSkipPrevious(hasPrevious: Boolean, positionMs: Long, restartAfterMs: Long): Boolean =
        hasPrevious || PreviousRestart.shouldRestart(positionMs, restartAfterMs)

    fun canSkipNext(hasNext: Boolean): Boolean = hasNext
}

fun stationUpdateMessage(added: Int, removed: Int): String? = when {
    added > 0 && removed > 0 -> "Список станции обновлён: добавлено $added, убрано $removed"
    added > 0 -> "Список станции обновлён: добавлено $added"
    removed > 0 -> "Список станции обновлён: убрано $removed"
    else -> null
}
