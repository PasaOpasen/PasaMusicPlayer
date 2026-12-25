package com.pasa.musicplayer.domain

object SongTitles {
    const val FALLBACK = "Без названия"

    fun clean(rawTitle: String, artist: String = ""): String {
        val original = rawTitle.trim()
        if (original.isEmpty()) return FALLBACK
        var title = stripExtension(original)
        title = stripTrackNumber(title)
        title = stripArtistPrefix(title, artist)
        var guard = 0
        do {
            val before = title
            title = stripOneTrailingJunk(title)
            title = tidy(title)
            guard++
        } while (title != before && title.isNotEmpty() && guard < 8)
        return tidy(title).ifBlank { original }
    }

    private fun stripExtension(title: String): String =
        extension.replace(title, "").ifBlank { title }

    private fun stripTrackNumber(title: String): String {
        val stripped = trackPrefix.replace(title, "").trim()
        return stripped.ifBlank { title }
    }

    private fun stripArtistPrefix(title: String, artist: String): String {
        val name = artist.trim()
        if (name.length < 2 || isUnknownArtist(name)) return title
        val stripped = Regex("""^${Regex.escape(name)}\s*[-–—]\s+""", RegexOption.IGNORE_CASE)
            .replace(title, "")
            .trim()
        return stripped.ifBlank { title }
    }

    private fun stripOneTrailingJunk(title: String): String {
        bitrate.find(title)?.let { match ->
            if (match.range.last == title.lastIndex) {
                return title.removeRange(match.range).trim()
            }
        }
        val group = trailingGroup.find(title) ?: return title
        if (group.range.last != title.lastIndex) return title
        val inside = group.groupValues[1]
        if (!isJunk(inside)) return title
        return title.removeRange(group.range).trim()
    }

    private fun isJunk(content: String): Boolean {
        val text = content.trim()
        if (text.isEmpty()) return true
        if (isMusical(text)) return false
        val normalized = text.lowercase().replace(spaces, " ").trim()
        val compact = normalized.replace(separators, "")
        if (normalized in promo) return true
        if (compact in tokens) return true
        if (innerBitrate.matches(normalized)) return true
        if (idLike.matches(text) && text.any(Char::isDigit) && text.any(Char::isLetter)) return true
        if (domain.matches(normalized)) return true
        if (sites.any { it in normalized }) return true
        return false
    }

    private fun isMusical(content: String): Boolean = musical.matches(content.trim())

    private fun isUnknownArtist(artist: String): Boolean {
        val normalized = artist.trim().lowercase()
        return normalized == "unknown" ||
            normalized == "<unknown>" ||
            normalized == "неизвестно" ||
            normalized == "неизвестный" ||
            normalized == "неизвестный исполнитель"
    }

    private fun tidy(title: String): String {
        var text = title.replace(spaces, " ").trim()
        text = repeatedDash.replace(text, " - ")
        text = hangingDash.replace(text, "")
        text = leadingDash.replace(text, "")
        return text.trim()
    }

    private val spaces = Regex("""\s+""")
    private val separators = Regex("""[\s._\-–—]+""")
    private val extension = Regex("""\.(?:mp3|flac|m4a|ogg|wav|aac|opus)\s*$""", RegexOption.IGNORE_CASE)
    private val trackPrefix = Regex("""^\d{1,3}\s*(?:[.\-–—]\s*|\s+[-–—]\s+)(?=\S)""")
    private val bitrate = Regex("""[\s\-–—]*\d{2,3}\s*kbps\s*$""", RegexOption.IGNORE_CASE)
    private val innerBitrate = Regex("""\d{2,3}\s*kbps""", RegexOption.IGNORE_CASE)
    private val trailingGroup = Regex("""[\s\-–—]*[\[(]([^\[\]()]*)[\])]\s*$""")
    private val idLike = Regex("""[A-Za-z0-9_-]{6,16}""")
    private val domain = Regex("""[a-z0-9-]+(?:\.[a-z0-9-]+)+""")
    private val repeatedDash = Regex("""(?:\s*[-–—]\s*){2,}""")
    private val hangingDash = Regex("""\s*[-–—|]\s*$""")
    private val leadingDash = Regex("""^[-–—|]\s*""")
    private val musical = Regex(
        """(?i)(?:feat\.?|ft\.?|featuring)\b.*|""" +
            """live(?:\s+at\b.*)?|""" +
            """acoustic|""" +
            """.*\bremix|""" +
            """remastered(?:\s+(?:19|20)\d{2})?|""" +
            """radio edit|""" +
            """instrumental|""" +
            """demo|""" +
            """cover|""" +
            """explicit|""" +
            """(?:19|20)\d{2}""",
    )
    private val promo = setOf(
        "official video",
        "official music video",
        "official audio",
        "official lyric video",
        "official hd video",
        "official hd",
        "hd video",
        "lyric video",
        "lyrics",
        "audio",
        "music video",
        "visualizer",
        "mv",
        "hd",
        "hq",
        "4k",
        "official",
    )
    private val tokens = setOf(
        "vk",
        "spotify",
        "youtube",
        "youtu.be",
        "soundcloud",
        "muzmo",
        "mp3cc",
        "flac",
        "mp3",
        "m4a",
        "ogg",
        "wav",
        "aac",
        "opus",
        "lossless",
        "hq",
        "hd",
        "4k",
        "mv",
        "320",
        "128",
        "192",
        "256",
    )
    private val sites = listOf(
        "youtube",
        "youtu.be",
        "spotify",
        "soundcloud",
        "muzmo",
        "mp3cc",
        "vk.com",
    )
}
