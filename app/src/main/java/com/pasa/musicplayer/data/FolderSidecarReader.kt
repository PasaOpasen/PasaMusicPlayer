package com.pasa.musicplayer.data

import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import android.provider.MediaStore
import com.pasa.musicplayer.domain.Folders
import com.pasa.musicplayer.domain.Song
import java.io.File

class FolderSidecarReader(private val context: Context) {
    fun readBesideSongs(songs: List<Song>): List<String> {
        val texts = linkedSetOf<String>()
        songs.map { Folders.normalize(it.folder) }
            .filter { it.isNotBlank() }
            .distinct()
            .forEach { folder ->
                readFile(File(folder, FolderSongTags.FILE_NAME))?.let(texts::add)
            }
        texts += readFromMediaStore()
        return texts.toList()
    }

    fun readFolder(folder: String): String? {
        val normalized = Folders.normalize(folder)
        if (normalized.isBlank()) return null
        return readFile(File(normalized, FolderSongTags.FILE_NAME))
    }

    fun readTree(treeUri: Uri): String? {
        val resolver = context.contentResolver
        val rootId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return null
        findInTree(treeUri, rootId, depth = 0)?.let { return it }
        return null
    }

    private fun findInTree(treeUri: Uri, documentId: String, depth: Int): String? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, documentId)
        val resolver = context.contentResolver
        val nested = mutableListOf<String>()
        runCatching {
            resolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                ),
                null,
                null,
                null,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (cursor.moveToNext()) {
                    val id = cursor.getString(idCol).orEmpty()
                    val name = cursor.getString(nameCol).orEmpty()
                    val mime = cursor.getString(mimeCol).orEmpty()
                    if (name.equals(FolderSongTags.FILE_NAME, ignoreCase = true)) {
                        val uri = DocumentsContract.buildDocumentUriUsingTree(treeUri, id)
                        readUri(uri)?.let { return it }
                    } else if (depth < 1 && mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        nested += id
                    }
                }
            }
        }
        nested.forEach { childId ->
            findInTree(treeUri, childId, depth + 1)?.let { return it }
        }
        return null
    }

    private fun readFromMediaStore(): List<String> {
        val texts = mutableListOf<String>()
        val collection = MediaStore.Files.getContentUri("external")
        val projection = mutableListOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.DATA,
        )
        if (Build.VERSION.SDK_INT >= 29) {
            projection += MediaStore.Files.FileColumns.RELATIVE_PATH
        }
        runCatching {
            context.contentResolver.query(
                collection,
                projection.toTypedArray(),
                "${MediaStore.Files.FileColumns.DISPLAY_NAME} = ?",
                arrayOf(FolderSongTags.FILE_NAME),
                null,
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
                val dataCol = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATA)
                while (cursor.moveToNext()) {
                    val data = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                    val fromFile = if (data.isNotBlank()) readFile(File(data)) else null
                    if (fromFile != null) {
                        texts += fromFile
                    } else {
                        val uri = Uri.withAppendedPath(collection, cursor.getLong(idCol).toString())
                        readUri(uri)?.let(texts::add)
                    }
                }
            }
        }
        return texts
    }

    private fun readFile(file: File): String? =
        runCatching {
            if (file.isFile && file.canRead() && file.length() in 1..2_000_000) {
                file.readText()
            } else {
                null
            }
        }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun readUri(uri: Uri): String? =
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { reader ->
                val text = reader.readText()
                text.takeIf { it.isNotBlank() && it.length <= 2_000_000 }
            }
        }.getOrNull()
}
