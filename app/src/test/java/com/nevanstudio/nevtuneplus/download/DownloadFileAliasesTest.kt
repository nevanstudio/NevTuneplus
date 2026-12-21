package com.nevanstudio.nevtuneplus.download

import org.junit.Assert.assertEquals
import org.junit.Test

class DownloadFileAliasesTest {
    @Test
    fun `file deletion identifies all aliases and preserves unrelated downloads`() {
        val saved = mapOf("video" to "file-a", "catalogue" to "file-a", "other" to "file-b")
        val metadata = mapOf(
            "video" to song("video", "file-a"),
            "catalogue" to song("catalogue", "file-a"),
            "metadata-only" to song("metadata-only", "file-a"),
            "other" to song("other", "file-b"),
        )

        assertEquals(setOf("video", "catalogue", "metadata-only"), downloadIdsForFile("file-a", saved, metadata))
    }

    @Test
    fun `an id remapped to another file is retained`() {
        val saved = mapOf("remapped" to "file-b")
        val metadata = mapOf("remapped" to song("remapped", "file-a"))

        assertEquals(emptySet<String>(), downloadIdsForFile("file-a", saved, metadata))
    }

    private fun song(id: String, uri: String) = SavedSongMetadata(id, id, "artist", uri = uri)
}
