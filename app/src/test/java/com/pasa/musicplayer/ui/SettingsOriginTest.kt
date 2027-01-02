package com.pasa.musicplayer.ui

import com.pasa.musicplayer.data.AppSettings
import com.pasa.musicplayer.data.SettingsProfiles
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsOriginTest {
    @Test
    fun basicProfileKeepsGlobalDefaultsUnmarked() {
        val settings = SettingsProfiles.resolve(
            stored = AppSettings(),
            profileId = SettingsProfiles.BASIC,
            overrides = emptySet(),
        )
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.COMPACT))
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.THEME))
        assertEquals("", SettingsOrigin.message(settings, SettingsProfiles.COMPACT))
    }

    @Test
    fun minimalCompactIsProfileDefaultWhenItDiffersFromGlobal() {
        val settings = SettingsProfiles.resolve(
            stored = AppSettings(),
            profileId = SettingsProfiles.MINIMAL,
            overrides = emptySet(),
        )
        assertEquals(SettingsLayer.PROFILE, SettingsOrigin.layer(settings, SettingsProfiles.COMPACT))
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.THEME))
        assertEquals(
            "Это значение по умолчанию из профиля «Минимальный».",
            SettingsOrigin.message(settings, SettingsProfiles.COMPACT),
        )
    }

    @Test
    fun userOverrideStaysUserEvenWhenValueMatchesProfile() {
        val settings = SettingsProfiles.resolve(
            stored = AppSettings(
                compactSongRows = true,
                userSettingKeys = setOf(SettingsProfiles.COMPACT),
            ),
            profileId = SettingsProfiles.MINIMAL,
            overrides = setOf(SettingsProfiles.COMPACT),
        )
        assertEquals(SettingsLayer.USER, SettingsOrigin.layer(settings, SettingsProfiles.COMPACT))
        assertEquals(
            "Это значение исправлено вами. По умолчанию из профиля «Минимальный»: включено.",
            SettingsOrigin.message(settings, SettingsProfiles.COMPACT),
        )
    }

    @Test
    fun changedSplitLinesNamesTheRealDefault() {
        val basic = SettingsProfiles.resolve(
            stored = AppSettings(
                splitMiniPlayerDetails = true,
                userSettingKeys = setOf(SettingsProfiles.MINI_SPLIT),
            ),
            profileId = SettingsProfiles.BASIC,
            overrides = setOf(SettingsProfiles.MINI_SPLIT),
        )
        assertEquals(
            "Это значение исправлено вами. Глобальное значение по умолчанию: выключено.",
            SettingsOrigin.message(basic, SettingsProfiles.MINI_SPLIT),
        )

        val detailed = SettingsProfiles.resolve(
            stored = AppSettings(
                splitMiniPlayerDetails = false,
                userSettingKeys = setOf(SettingsProfiles.MINI_SPLIT),
            ),
            profileId = SettingsProfiles.DETAILED,
            overrides = setOf(SettingsProfiles.MINI_SPLIT),
        )
        assertEquals(
            "Это значение исправлено вами. По умолчанию из профиля «Подробный»: включено.",
            SettingsOrigin.message(detailed, SettingsProfiles.MINI_SPLIT),
        )
        assertTrue(SettingsProfiles.defaultsFor(SettingsProfiles.DETAILED).splitMiniPlayerDetails)
        assertFalse(SettingsProfiles.defaultsFor(SettingsProfiles.BASIC).splitMiniPlayerDetails)
    }

    @Test
    fun userThemeOnBasicNamesTheGlobalDefault() {
        val settings = SettingsProfiles.resolve(
            stored = AppSettings(
                themeId = "coffee",
                userSettingKeys = setOf(SettingsProfiles.THEME),
            ),
            profileId = SettingsProfiles.BASIC,
            overrides = setOf(SettingsProfiles.THEME),
        )
        assertEquals(SettingsLayer.USER, SettingsOrigin.layer(settings, SettingsProfiles.THEME))
        assertEquals(
            "Это значение исправлено вами. Глобальное значение по умолчанию: Как в системе.",
            SettingsOrigin.message(settings, SettingsProfiles.THEME),
        )
    }

    @Test
    fun unresolvedProfileValueDoesNotClaimProfileOrigin() {
        val settings = AppSettings(settingsProfileId = SettingsProfiles.MINIMAL)
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.COMPACT))
    }

    @Test
    fun foldersAreUserOnlyWhenSomeFolderIsOff() {
        val open = AppSettings()
        val closed = AppSettings(excludedLibraryFolders = setOf("/Music/Skip"))
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(open, SettingsOrigin.FOLDERS))
        assertEquals(SettingsLayer.USER, SettingsOrigin.layer(closed, SettingsOrigin.FOLDERS))
        assertEquals(
            "Это значение исправлено вами. Глобальное значение по умолчанию: все папки включены.",
            SettingsOrigin.message(closed, SettingsOrigin.FOLDERS),
        )
    }

    @Test
    fun remainingTimeIsNotAProfileSetting() {
        assertEquals(null, SettingsOrigin.keyForTitle("Оставшееся время в открытой песне"))
        assertTrue(SettingsOrigin.keyForTitle("Компактный список") == SettingsProfiles.COMPACT)
        assertTrue(SettingsOrigin.keyForTitle("Папки библиотеки") == SettingsOrigin.FOLDERS)
        assertTrue(SettingsOrigin.keyForTitle("Продолжать последнюю песню при запуске") == SettingsProfiles.RESUME_ON_START)
        assertTrue(SettingsOrigin.keyForTitle("Считать прослушанной после") == SettingsProfiles.RECENT_MIN)
        assertTrue(SettingsOrigin.keyForTitle("Запускать после подключения Bluetooth") == SettingsProfiles.PLAY_BLUETOOTH)
    }

    @Test
    fun newPlaybackSettingsStayGlobalOnBasicProfile() {
        val settings = SettingsProfiles.resolve(
            stored = AppSettings(),
            profileId = SettingsProfiles.BASIC,
            overrides = emptySet(),
        )
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.RESUME_ON_START))
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.RECENT_MIN))
        assertEquals(SettingsLayer.GLOBAL, SettingsOrigin.layer(settings, SettingsProfiles.PLAY_BLUETOOTH))
        assertFalse(settings.resumePlaybackOnStart)
        assertEquals(5, settings.recentMinListenSec)
        assertFalse(settings.playOnBluetoothConnect)
    }
}
