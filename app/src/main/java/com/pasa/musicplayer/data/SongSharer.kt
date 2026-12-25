package com.pasa.musicplayer.data

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.Song
import com.pasa.musicplayer.domain.SongShareText
import com.pasa.musicplayer.domain.Tag
import java.io.File

data class PreparedSongShare(
    val uri: Uri,
    val mimeType: String,
    val text: String,
    val title: String,
)

class SongSharer(private val context: Context) {
    fun prepare(song: Song, tags: List<Tag>): PreparedSongShare {
        if (!SongAvailability.isAvailable(context, song)) {
            throw LibraryException("Песня недоступна")
        }
        val file = copyToCache(song)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return PreparedSongShare(
            uri = uri,
            mimeType = mimeType(file.name, song),
            text = SongShareText.message(tags, AppDocs.LATEST_RELEASE_URL),
            title = song.title,
        )
    }

    fun shareBackup(json: String) {
        val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
        val target = File(dir, BACKUP_FILE)
        target.writeText(json)
        if (!target.isFile || target.length() <= 0L) {
            target.delete()
            throw LibraryException("Не удалось записать резервную копию")
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", target)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                "Резервная копия базы PasaMusicPlayer\n${AppDocs.LATEST_RELEASE_URL}",
            )
            putExtra(Intent.EXTRA_SUBJECT, BACKUP_FILE)
            clipData = ClipData.newUri(context.contentResolver, BACKUP_FILE, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Поделиться базой").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    fun launch(prepared: PreparedSongShare) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = prepared.mimeType
            putExtra(Intent.EXTRA_STREAM, prepared.uri)
            putExtra(Intent.EXTRA_TEXT, prepared.text)
            putExtra(Intent.EXTRA_SUBJECT, prepared.title)
            clipData = ClipData.newUri(context.contentResolver, prepared.title, prepared.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Поделиться песней").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(chooser)
    }

    private fun copyToCache(song: Song): File {
        val dir = File(context.cacheDir, SHARE_DIR).apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - KEEP_MS
        dir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < cutoff) {
                file.delete()
            }
        }
        val target = File(dir, "${System.currentTimeMillis()}-${shareFileName(song)}")
        context.contentResolver.openInputStream(Uri.parse(song.uri))?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: throw LibraryException("Не удалось прочитать песню")
        if (!target.isFile || target.length() <= 0L) {
            target.delete()
            throw LibraryException("Не удалось прочитать песню")
        }
        return target
    }

    private fun shareFileName(song: Song): String {
        val fromPath = song.path.substringAfterLast('/').ifBlank { "" }
        val raw = fromPath.ifBlank {
            val ext = extension(song)
            "${song.artist} - ${song.title}.$ext"
        }
        return sanitize(raw).ifBlank { "song.${extension(song)}" }
    }

    private fun mimeType(fileName: String, song: Song): String {
        val fromResolver = runCatching {
            context.contentResolver.getType(Uri.parse(song.uri))
        }.getOrNull()
        if (!fromResolver.isNullOrBlank()) return fromResolver
        return when (fileName.substringAfterLast('.').lowercase()) {
            "flac" -> "audio/flac"
            "ogg", "oga" -> "audio/ogg"
            "wav" -> "audio/wav"
            "m4a", "aac" -> "audio/mp4"
            "opus" -> "audio/opus"
            else -> "audio/mpeg"
        }
    }

    private fun extension(song: Song): String =
        song.path.substringAfterLast('.', missingDelimiterValue = "")
            .ifBlank { song.uri.substringAfterLast('.', missingDelimiterValue = "mp3") }
            .lowercase()
            .filter { it.isLetterOrDigit() }
            .ifBlank { "mp3" }

    private fun sanitize(value: String): String =
        value.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().take(80)

    companion object {
        private const val SHARE_DIR = "share"
        private const val BACKUP_FILE = "PasaMusic-backup.json"
        private const val KEEP_MS = 24 * 60 * 60 * 1000L
    }
}
