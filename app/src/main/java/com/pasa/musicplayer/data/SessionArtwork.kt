package com.pasa.musicplayer.data

object SessionArtwork {
    fun bytes(
        embedded: ByteArray?,
        generateSoundCover: Boolean,
        generated: ByteArray?,
    ): ByteArray {
        if (embedded != null && embedded.isNotEmpty()) return embedded
        if (generateSoundCover && generated != null && generated.isNotEmpty()) return generated
        return SongArtwork.placeholderBytes()
    }
}
