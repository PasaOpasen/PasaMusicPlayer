package com.pasa.musicplayer.domain

enum class FolderSortKey { NAME, SONG_COUNT, DURATION }

object Folders {
    fun normalize(path: String): String =
        path.replace('\\', '/').trim().trim('/')

    fun parent(path: String): String {
        val normalized = normalize(path)
        val index = normalized.lastIndexOf('/')
        return if (index <= 0) "" else normalized.substring(0, index)
    }

    fun name(path: String): String {
        val normalized = normalize(path)
        if (normalized.isEmpty()) return "Папки"
        return normalized.substringAfterLast('/')
    }

    fun crumbs(path: String): List<Pair<String, String>> {
        val normalized = normalize(path)
        val crumbs = mutableListOf("Папки" to "")
        if (normalized.isEmpty()) return crumbs
        var accumulated = ""
        normalized.split('/').forEach { part ->
            accumulated = if (accumulated.isEmpty()) part else "$accumulated/$part"
            crumbs += part to accumulated
        }
        return crumbs
    }

    fun isInside(songFolder: String, folder: String, recursive: Boolean): Boolean {
        val song = normalize(songFolder)
        val root = normalize(folder)
        if (root.isEmpty()) return recursive || song.isEmpty()
        if (song == root) return true
        return recursive && song.startsWith("$root/")
    }

    fun childFolders(songs: List<Song>, current: String): List<String> {
        val root = normalize(current)
        val children = linkedSetOf<String>()
        songs.forEach { song ->
            val folder = normalize(song.folder)
            if (folder.isEmpty()) return@forEach
            if (root.isEmpty()) {
                children += folder.substringBefore('/')
            } else if (folder.startsWith("$root/")) {
                val rest = folder.removePrefix("$root/")
                children += "$root/${rest.substringBefore('/')}"
            }
        }
        return children.sortedBy { it.lowercase() }
    }

    fun sortFolders(
        folders: List<String>,
        songs: List<Song>,
        key: FolderSortKey,
        ascending: Boolean,
    ): List<String> {
        val sorted = when (key) {
            FolderSortKey.NAME -> folders.sortedBy { name(it).lowercase() }
            FolderSortKey.SONG_COUNT -> folders.sortedBy { songsIn(songs, it, recursive = true).size }
            FolderSortKey.DURATION -> folders.sortedBy { songsIn(songs, it, recursive = true).sumOf { song -> song.durationMs } }
        }
        return if (ascending) sorted else sorted.asReversed()
    }

    fun sortSongs(
        songs: List<Song>,
        key: FolderSortKey,
        ascending: Boolean,
    ): List<Song> {
        val sorted = when (key) {
            FolderSortKey.DURATION -> songs.sortedWith(
                compareBy<Song> { it.durationMs }.thenBy { it.title.lowercase() }.thenBy { it.id },
            )
            FolderSortKey.NAME, FolderSortKey.SONG_COUNT -> songs.sortedWith(
                compareBy<Song> { it.title.lowercase() }.thenBy { it.id },
            )
        }
        return if (ascending) sorted else sorted.asReversed()
    }

    fun countsLabel(directCount: Int, nestedCount: Int, nestedDurationMs: Long): String {
        val minutes = nestedDurationMs.coerceAtLeast(0L) / 60_000L
        val seconds = (nestedDurationMs.coerceAtLeast(0L) / 1000L) % 60
        val hours = minutes / 60
        val time = if (hours > 0) {
            "%d:%02d:%02d".format(hours, minutes % 60, seconds)
        } else {
            "%d:%02d".format(minutes, seconds)
        }
        return if (directCount == nestedCount) {
            "$nestedCount песен · $time"
        } else {
            "$directCount здесь · $nestedCount с вложенными · $time"
        }
    }

    fun songsIn(songs: List<Song>, folder: String, recursive: Boolean): List<Song> =
        songs.filter { isInside(it.folder, folder, recursive) }

    fun isExcluded(songFolder: String, excluded: Set<String>): Boolean {
        val folder = normalize(songFolder)
        return excluded.any { excludedFolder ->
            val root = normalize(excludedFolder)
            root.isNotEmpty() && (folder == root || folder.startsWith("$root/"))
        }
    }

    fun libraryFolders(songs: List<Song>, excluded: Set<String> = emptySet()): List<String> {
        val folders = HashSet<String>()
        songs.forEach { song ->
            var path = normalize(song.folder)
            while (path.isNotEmpty() && folders.add(path)) {
                path = parent(path)
            }
        }
        excluded.map(::normalize).filter { it.isNotEmpty() }.forEach(folders::add)
        return folders
            .filter { folder -> songsIn(songs, folder, recursive = true).isNotEmpty() }
            .sortedBy { it.lowercase() }
    }

    fun songCounts(songs: List<Song>, folder: String): Pair<Int, Int> {
        val nested = songsIn(songs, folder, recursive = true).size
        val direct = songsIn(songs, folder, recursive = false).size
        return direct to nested
    }

    fun folderSongCounts(songs: List<Song>): Map<String, Pair<Int, Int>> {
        val direct = HashMap<String, Int>()
        val nested = HashMap<String, Int>()
        songs.forEach { song ->
            val folder = normalize(song.folder)
            if (folder.isEmpty()) return@forEach
            direct[folder] = (direct[folder] ?: 0) + 1
            var path = folder
            while (path.isNotEmpty()) {
                nested[path] = (nested[path] ?: 0) + 1
                path = parent(path)
            }
        }
        return nested.keys.associateWith { path -> (direct[path] ?: 0) to nested.getValue(path) }
    }

    fun settingsCountLabel(directCount: Int, nestedCount: Int): String =
        if (directCount == nestedCount) {
            "$nestedCount песен"
        } else {
            "$directCount здесь · $nestedCount с вложенными"
        }

    fun searchFolders(songs: List<Song>, query: String, excluded: Set<String> = emptySet()): List<String> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        return libraryFolders(songs, excluded).filter { folder ->
            name(folder).contains(needle, ignoreCase = true)
        }
    }

    fun librarySongs(
        songs: List<Song>,
        excluded: Set<String>,
        minDurationMs: Long = 0L,
    ): List<Song> =
        songs.filter { song ->
            !isExcluded(song.folder, excluded) && song.durationMs >= minDurationMs
        }

    fun folderIncluded(folder: String, excluded: Set<String>): Boolean {
        val path = normalize(folder)
        if (path.isEmpty()) return true
        return excluded.none { excludedFolder ->
            val root = normalize(excludedFolder)
            path == root || path.startsWith("$root/")
        }
    }
}
