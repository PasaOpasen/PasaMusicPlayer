package com.pasa.musicplayer.domain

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

    fun songsIn(songs: List<Song>, folder: String, recursive: Boolean): List<Song> =
        songs.filter { isInside(it.folder, folder, recursive) }
}
