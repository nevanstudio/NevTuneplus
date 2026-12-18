// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui

import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.data.model.MoodGenre
import com.nevanstudio.nevtuneplus.data.model.MoodGenreSection
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.stats.ListeningTrackSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalizedExploreEngineTest {

    private fun emptyInput(
        snapshots: List<ListeningTrackSnapshot> = emptyList(),
        favorites: List<Song> = emptyList(),
        selectedInterests: List<String> = emptyList(),
        hideExplicit: Boolean = false,
    ) = ExploreEngineInput(
        listeningSnapshots = snapshots,
        hourOfDayPlays = MutableList(24) { 0 },
        favorites = favorites,
        library = null,
        userPlaylists = emptyList(),
        localPlaylistSongs = emptyList(),
        downloadedSongs = emptyList(),
        homeShelves = emptyList(),
        spotifyHome = null,
        selectedInterests = selectedInterests,
        hideExplicitContent = hideExplicit,
        dataSaverActive = false,
    )

    @Test
    fun ranksLovedArtistDiscoveriesAndUnreleasedHiddenGemsAboveGenericCatalogue() {
        val playedSong = Song(videoId = "played_1", title = "Essence", artist = "Wizkid", thumbnailUrl = "https://img/w")
        val input = emptyInput(
            snapshots = listOf(ListeningTrackSnapshot("played_1", playedSong, plays = 8, listenedMs = 900_000L, lastPlayedAtEpochMs = null)),
        )
        val shelves = listOf(
            HomeShelf(
                title = "Discovery Mix",
                items = listOf(
                    ShelfItem("Generic Track", "Unknown Artist", "https://img/1", videoId = "gen_1", browseId = null),
                    ShelfItem("Soundboy Unreleased", "Wizkid · Studio Demo", "https://img/2", videoId = "wiz_new", browseId = null, isVideo = true),
                    ShelfItem("Explicit Cut", "Wizkid", "https://img/3", videoId = "exp_1", browseId = null, isExplicit = true),
                    ShelfItem("Essence", "Wizkid", "https://img/w", videoId = "played_1", browseId = null),
                ),
            ),
        )
        val feed = PersonalizedExploreEngine.synthesizeFromSources(
            input = input.copy(hideExplicitContent = true),
            moodSections = listOf(
                MoodGenreSection("Moods & moments", listOf(MoodGenre("Chill", "m1", null))),
                MoodGenreSection("Genres", listOf(MoodGenre("Afrobeats", "g1", null), MoodGenre("Classical", "g2", null))),
            ),
            newReleaseShelves = emptyList(),
            exploreShelves = shelves,
            nowHour = 23,
        )

        assertFalse(feed.tasteProfile.isNewListener)
        assertEquals("wiz_new", feed.spotlight?.item?.videoId)
        assertTrue(feed.artistsInOrbit.any { it.name == "Wizkid" })
        assertTrue(feed.hiddenGems.none { it.item.videoId == "played_1" })
        assertTrue((feed.forYou + feed.hiddenGems).none { it.item.videoId == "exp_1" })
        assertEquals("Afrobeats", feed.genreExplorations.firstOrNull()?.title)
    }

    @Test
    fun newListenerSeedingAdaptsCategoriesAndForYouByInterests() {
        val feed = PersonalizedExploreEngine.synthesizeFromSources(
            input = emptyInput(selectedInterests = listOf("Jazz", "Lo-Fi & Chill")),
            moodSections = listOf(
                MoodGenreSection("Moods & moments", listOf(MoodGenre("Workout", "m1", null), MoodGenre("Chill", "m2", null))),
                MoodGenreSection("Genres", listOf(MoodGenre("Pop", "g1", null), MoodGenre("Jazz", "g2", null))),
            ),
            newReleaseShelves = emptyList(),
            exploreShelves = listOf(
                HomeShelf(
                    title = "Spotlight",
                    items = listOf(
                        ShelfItem("Loud Gym Anthem", "Fitness Pop", "https://img/1", videoId = "pop_1", browseId = null),
                        ShelfItem("Midnight Sax Sessions", "Blue Note Jazz", "https://img/2", videoId = "jazz_1", browseId = null),
                    ),
                ),
            ),
            nowHour = 8,
        )

        assertTrue(feed.tasteProfile.isNewListener)
        assertEquals("Morning Momentum", feed.tasteProfile.dominantVibe)
        assertEquals("jazz_1", feed.spotlight?.item?.videoId)
        assertEquals("Jazz", feed.genreExplorations.firstOrNull()?.title)
        assertEquals("Chill", feed.moodCollections.firstOrNull()?.title)
    }
}
