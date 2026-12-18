// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.model

/** Summarizes the listener's current musical identity for Personalized Explore. */
data class TasteProfileSummary(
    val headline: String,
    val subheadline: String,
    val dominantVibe: String,
    val topArtists: List<String>,
    val topGenres: List<String>,
    val selectedInterests: List<String>,
    val availableInterests: List<String>,
    val isNewListener: Boolean,
)

/** A track, album, or playlist recommendation paired with why it was chosen. */
data class ExploreRecommendation(
    val item: ShelfItem,
    val reason: String,
    val badge: String? = null,
)

/** An artist surfaced in the listener's discovery orbit. */
data class ExploreArtistCard(
    val browseId: String,
    val name: String,
    val subtitle: String,
    val thumbnailUrl: String? = null,
    val isFollowed: Boolean = false,
)

/** Complete state for the redesigned personalized Explore experience. */
data class PersonalizedExploreFeed(
    val tasteProfile: TasteProfileSummary,
    val spotlight: ExploreRecommendation? = null,
    val forYou: List<ExploreRecommendation> = emptyList(),
    val artistsInOrbit: List<ExploreArtistCard> = emptyList(),
    val freshReleases: List<ExploreRecommendation> = emptyList(),
    val hiddenGems: List<ExploreRecommendation> = emptyList(),
    val moodCollections: List<MoodGenre> = emptyList(),
    val genreExplorations: List<MoodGenre> = emptyList(),
    val allSections: List<MoodGenreSection> = emptyList(),
)
