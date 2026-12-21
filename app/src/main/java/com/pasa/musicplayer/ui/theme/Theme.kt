package com.pasa.musicplayer.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

data class AppThemeOption(
    val id: String,
    val title: String,
    val dark: Boolean,
    val preview: List<Color>,
)

object AppThemes {
    const val SYSTEM = "system"

    val options: List<AppThemeOption> = listOf(
        AppThemeOption(SYSTEM, "Как в системе", dark = false, preview = listOf(Color.White, Color.Black, Color(0xFF757575))),
        AppThemeOption("mono_light", "Чёрно-белая светлая", dark = false, preview = listOf(Color.White, Color.Black, Color(0xFFE0E0E0))),
        AppThemeOption("mono_dark", "Чёрно-белая тёмная", dark = true, preview = listOf(Color.Black, Color.White, Color(0xFF2A2A2A))),
        AppThemeOption("graphite", "Графит", dark = true, preview = listOf(Color(0xFF1C1F24), Color(0xFFE8EAED), Color(0xFF8AB4F8))),
        AppThemeOption("midnight", "Полночь", dark = true, preview = listOf(Color(0xFF0E1624), Color(0xFFE7EEF8), Color(0xFF7EB6FF))),
        AppThemeOption("forest", "Лес", dark = true, preview = listOf(Color(0xFF102018), Color(0xFFE7F2EA), Color(0xFF8FCB9B))),
        AppThemeOption("ocean", "Океан", dark = false, preview = listOf(Color(0xFFF3F8FB), Color(0xFF123044), Color(0xFF1F6F8B))),
        AppThemeOption("amber", "Янтарь", dark = false, preview = listOf(Color(0xFFFFF8EE), Color(0xFF3B2A16), Color(0xFFC47B17))),
        AppThemeOption("wine", "Бордо", dark = true, preview = listOf(Color(0xFF1C1014), Color(0xFFF6E8EC), Color(0xFFE08AA0))),
        AppThemeOption("lavender", "Лаванда", dark = false, preview = listOf(Color(0xFFF7F4FB), Color(0xFF2C2438), Color(0xFF6E5A8A))),
        AppThemeOption("sand", "Песок", dark = false, preview = listOf(Color(0xFFF8F1E7), Color(0xFF3A2F24), Color(0xFFA56B3C))),
        AppThemeOption("mint", "Мята", dark = false, preview = listOf(Color(0xFFF2FAF6), Color(0xFF163028), Color(0xFF2F8F72))),
        AppThemeOption("sunset", "Закат", dark = true, preview = listOf(Color(0xFF1A1216), Color(0xFFFFF1EA), Color(0xFFFF8A65))),
        AppThemeOption("nord", "Север", dark = false, preview = listOf(Color(0xFFECEFF4), Color(0xFF2E3440), Color(0xFF5E81AC))),
        AppThemeOption("coffee", "Кофе", dark = true, preview = listOf(Color(0xFF1A1410), Color(0xFFF3E6D8), Color(0xFFD7A86E))),
    )

    fun option(id: String): AppThemeOption = options.firstOrNull { it.id == id } ?: options.first()
}

private val MonoDark = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    onPrimary = Color(0xFF000000),
    secondary = Color(0xFFE0E0E0),
    onSecondary = Color(0xFF000000),
    background = Color(0xFF000000),
    onBackground = Color(0xFFFFFFFF),
    surface = Color(0xFF121212),
    onSurface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFE0E0E0),
    outline = Color(0xFFBDBDBD),
    inverseSurface = Color(0xFFFFFFFF),
    inverseOnSurface = Color(0xFF000000),
)

private val MonoLight = lightColorScheme(
    primary = Color(0xFF000000),
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF212121),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF000000),
    surface = Color(0xFFF5F5F5),
    onSurface = Color(0xFF000000),
    surfaceVariant = Color(0xFFE0E0E0),
    onSurfaceVariant = Color(0xFF212121),
    outline = Color(0xFF424242),
    inverseSurface = Color(0xFF000000),
    inverseOnSurface = Color(0xFFFFFFFF),
)

private fun darkPalette(
    background: Color,
    surface: Color,
    variant: Color,
    on: Color,
    muted: Color,
    accent: Color,
    onAccent: Color,
): ColorScheme = darkColorScheme(
    primary = accent,
    onPrimary = onAccent,
    secondary = muted,
    onSecondary = background,
    background = background,
    onBackground = on,
    surface = surface,
    onSurface = on,
    surfaceVariant = variant,
    onSurfaceVariant = muted,
    outline = muted,
    inverseSurface = on,
    inverseOnSurface = background,
)

private fun lightPalette(
    background: Color,
    surface: Color,
    variant: Color,
    on: Color,
    muted: Color,
    accent: Color,
    onAccent: Color,
): ColorScheme = lightColorScheme(
    primary = accent,
    onPrimary = onAccent,
    secondary = muted,
    onSecondary = Color.White,
    background = background,
    onBackground = on,
    surface = surface,
    onSurface = on,
    surfaceVariant = variant,
    onSurfaceVariant = muted,
    outline = muted,
    inverseSurface = on,
    inverseOnSurface = background,
)

fun colorSchemeFor(themeId: String, systemDark: Boolean): ColorScheme = when (themeId) {
    "mono_light" -> MonoLight
    "mono_dark" -> MonoDark
    "graphite" -> darkPalette(
        background = Color(0xFF1C1F24),
        surface = Color(0xFF252A31),
        variant = Color(0xFF343B46),
        on = Color(0xFFE8EAED),
        muted = Color(0xFFC5CDD8),
        accent = Color(0xFF8AB4F8),
        onAccent = Color(0xFF102033),
    )
    "midnight" -> darkPalette(
        background = Color(0xFF0E1624),
        surface = Color(0xFF162033),
        variant = Color(0xFF24344C),
        on = Color(0xFFE7EEF8),
        muted = Color(0xFFC3D0E4),
        accent = Color(0xFF7EB6FF),
        onAccent = Color(0xFF0B1A2E),
    )
    "forest" -> darkPalette(
        background = Color(0xFF102018),
        surface = Color(0xFF173024),
        variant = Color(0xFF244636),
        on = Color(0xFFE7F2EA),
        muted = Color(0xFFC5DCCB),
        accent = Color(0xFF8FCB9B),
        onAccent = Color(0xFF0C2416),
    )
    "ocean" -> lightPalette(
        background = Color(0xFFF3F8FB),
        surface = Color(0xFFE7F1F6),
        variant = Color(0xFFD3E4EE),
        on = Color(0xFF123044),
        muted = Color(0xFF2C5166),
        accent = Color(0xFF1F6F8B),
        onAccent = Color.White,
    )
    "amber" -> lightPalette(
        background = Color(0xFFFFF8EE),
        surface = Color(0xFFF8EEDD),
        variant = Color(0xFFEEDFC4),
        on = Color(0xFF3B2A16),
        muted = Color(0xFF5C4630),
        accent = Color(0xFF8A5410),
        onAccent = Color.White,
    )
    "wine" -> darkPalette(
        background = Color(0xFF1C1014),
        surface = Color(0xFF2A181E),
        variant = Color(0xFF3E242C),
        on = Color(0xFFF6E8EC),
        muted = Color(0xFFE4C8D0),
        accent = Color(0xFFE08AA0),
        onAccent = Color(0xFF2A1018),
    )
    "lavender" -> lightPalette(
        background = Color(0xFFF7F4FB),
        surface = Color(0xFFEFEAF6),
        variant = Color(0xFFE0D7EC),
        on = Color(0xFF2C2438),
        muted = Color(0xFF4E4460),
        accent = Color(0xFF6E5A8A),
        onAccent = Color.White,
    )
    "sand" -> lightPalette(
        background = Color(0xFFF8F1E7),
        surface = Color(0xFFF1E6D6),
        variant = Color(0xFFE4D3BC),
        on = Color(0xFF3A2F24),
        muted = Color(0xFF5C4C3C),
        accent = Color(0xFF8C5428),
        onAccent = Color.White,
    )
    "mint" -> lightPalette(
        background = Color(0xFFF2FAF6),
        surface = Color(0xFFE5F4EC),
        variant = Color(0xFFD0E8DB),
        on = Color(0xFF163028),
        muted = Color(0xFF2C5346),
        accent = Color(0xFF1F6F58),
        onAccent = Color.White,
    )
    "sunset" -> darkPalette(
        background = Color(0xFF1A1216),
        surface = Color(0xFF261A20),
        variant = Color(0xFF3A2830),
        on = Color(0xFFFFF1EA),
        muted = Color(0xFFF0D2C6),
        accent = Color(0xFFFF8A65),
        onAccent = Color(0xFF2A120C),
    )
    "nord" -> lightPalette(
        background = Color(0xFFECEFF4),
        surface = Color(0xFFE5E9F0),
        variant = Color(0xFFD8DEE9),
        on = Color(0xFF2E3440),
        muted = Color(0xFF3B4252),
        accent = Color(0xFF3B5F8A),
        onAccent = Color.White,
    )
    "coffee" -> darkPalette(
        background = Color(0xFF1A1410),
        surface = Color(0xFF261C16),
        variant = Color(0xFF3A2C22),
        on = Color(0xFFF3E6D8),
        muted = Color(0xFFE2D0BC),
        accent = Color(0xFFD7A86E),
        onAccent = Color(0xFF24180E),
    )
    else -> if (systemDark) MonoDark else MonoLight
}

fun themeIsDark(themeId: String, systemDark: Boolean): Boolean = when (themeId) {
    AppThemes.SYSTEM -> systemDark
    else -> AppThemes.option(themeId).dark
}

@Composable
fun PasaMusicTheme(
    themeId: String = AppThemes.SYSTEM,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = colorSchemeFor(themeId, systemDark),
        content = content,
    )
}
