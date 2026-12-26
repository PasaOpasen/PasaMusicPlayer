package com.pasa.musicplayer.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.pasa.musicplayer.domain.LibraryException
import com.pasa.musicplayer.domain.Song

class QueueDiskExporter(private val context: Context) {
    fun export(
        treeUri: Uri,
        folderName: String,
        songs: List<Song>,
        tagsForSong: (Song) -> List<String> = { emptyList() },
    ): Int {
        if (songs.isEmpty()) throw LibraryException("Нечего экспортировать")
        val resolver = context.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(
            treeUri,
            DocumentsContract.getTreeDocumentId(treeUri),
        )
        val dirName = sanitize(folderName).ifBlank { "export" }
        val dirUri = DocumentsContract.createDocument(
            resolver,
            parent,
            DocumentsContract.Document.MIME_TYPE_DIR,
            dirName,
        ) ?: throw LibraryException("Не удалось создать папку экспорта")

        var copied = 0
        val fileNames = mutableMapOf<Long, String>()
        try {
            songs.forEachIndexed { index, song ->
                val fileName = exportFileName(index + 1, song)
                val mime = mimeType(fileName)
                val target = DocumentsContract.createDocument(resolver, dirUri, mime, fileName)
                    ?: throw LibraryException("Не удалось создать файл «$fileName»")
                resolver.openInputStream(Uri.parse(song.uri))?.use { input ->
                    resolver.openOutputStream(target)?.use { output ->
                        input.copyTo(output)
                    } ?: throw LibraryException("Не удалось записать файл «$fileName»")
                } ?: throw LibraryException("Не удалось прочитать «${song.title}»")
                fileNames[song.id] = fileName
                copied += 1
            }
            writeSongTags(dirUri, songs, fileNames, tagsForSong)
        } catch (error: Exception) {
            if (copied > 0) {
                throw LibraryException("Скопирована только часть файлов: $copied из ${songs.size}")
            }
            throw error
        }
        return copied
    }

    private fun writeSongTags(
        dirUri: Uri,
        songs: List<Song>,
        fileNames: Map<Long, String>,
        tagsForSong: (Song) -> List<String>,
    ) {
        val resolver = context.contentResolver
        val target = DocumentsContract.createDocument(
            resolver,
            dirUri,
            "application/json",
            FolderSongTags.FILE_NAME,
        ) ?: throw LibraryException("Не удалось записать файл с тегами")
        val text = FolderSongTags.encode(songs, fileNames, tagsForSong)
        resolver.openOutputStream(target)?.bufferedWriter()?.use { writer ->
            writer.write(text)
        } ?: throw LibraryException("Не удалось записать файл с тегами")
    }

    private fun exportFileName(index: Int, song: Song): String {
        val ext = song.path.substringAfterLast('.', missingDelimiterValue = "")
            .ifBlank { song.uri.substringAfterLast('.', missingDelimiterValue = "mp3") }
            .lowercase()
            .filter { it.isLetterOrDigit() }
            .ifBlank { "mp3" }
        val base = sanitize("${song.artist} - ${song.title}").ifBlank { "track" }
        return "%03d - %s.%s".format(index, base, ext)
    }

    private fun sanitize(value: String): String =
        value.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().take(80)

    private fun mimeType(fileName: String): String = when (fileName.substringAfterLast('.').lowercase()) {
        "flac" -> "audio/flac"
        "ogg", "oga" -> "audio/ogg"
        "wav" -> "audio/wav"
        "m4a", "aac" -> "audio/mp4"
        "opus" -> "audio/opus"
        else -> "audio/mpeg"
    }
}
