// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.stats

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.nio.file.Files

class ListeningPersistenceTest {
    @Test
    fun snapshotsDoNotShareMutableCounters() {
        val track = TrackEntry("song", ms = 10, days = mutableMapOf("day" to DayStats(10, 1)))
        val artist = NameEntry("artist", days = mutableMapOf("day" to DayStats(10, 1)))
        val savedTrack = track.detachedCopy()
        val savedArtist = artist.detachedCopy("artist")
        track.ms = 20
        track.days.getValue("day").ms = 20
        artist.days.getValue("day").plays = 2
        assertEquals(10L, savedTrack.ms)
        assertEquals(10L, savedTrack.days.getValue("day").ms)
        assertEquals(1, savedArtist.days.getValue("day").plays)
    }

    @Test
    fun restoreReplacesOldDirectory() {
        val root = Files.createTempDirectory("listening-test").toFile()
        try {
            val current = root.resolve("stats").apply { mkdir() }
            current.resolve("old.json").writeText("old")
            val staged = root.resolve("staged").apply { mkdir() }
            staged.resolve("new.json").writeText("new")
            replaceListeningDirectory(current, staged)
            assertEquals("new", current.resolve("new.json").readText())
            assertFalse(current.resolve("old.json").exists())
            assertFalse(root.resolve("stats.previous").exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun failedInstallationRestoresOriginalDirectory() {
        val root = Files.createTempDirectory("listening-test").toFile()
        try {
            val current = root.resolve("stats").apply { mkdir() }
            current.resolve("old.json").writeText("old")
            val staged = root.resolve("staged").apply { mkdir() }
            assertThrows(IOException::class.java) {
                replaceListeningDirectory(current, staged) { from, to ->
                    if (from == staged) throw IOException("Simulated installation failure")
                    Files.move(from.toPath(), to.toPath())
                }
            }
            assertEquals("old", current.resolve("old.json").readText())
            assertTrue(staged.exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun interruptedReplacementRecoversPreviousDirectory() {
        val root = Files.createTempDirectory("listening-test").toFile()
        try {
            root.resolve("stats.previous").apply { mkdir() }.resolve("old.json").writeText("old")
            val current = root.resolve("stats")
            recoverListeningDirectory(current)
            assertEquals("old", current.resolve("old.json").readText())
        } finally {
            root.deleteRecursively()
        }
    }
}
