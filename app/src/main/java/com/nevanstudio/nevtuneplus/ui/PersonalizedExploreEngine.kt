// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui

import com.nevanstudio.nevtuneplus.data.YtMusicRepository
import com.nevanstudio.nevtuneplus.data.model.BrowseType
import com.nevanstudio.nevtuneplus.data.model.ExploreArtistCard
import com.nevanstudio.nevtuneplus.data.model.ExploreRecommendation
import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.data.model.LibraryPage
import com.nevanstudio.nevtuneplus.data.model.MoodGenre
import com.nevanstudio.nevtuneplus.data.model.MoodGenreSection
import com.nevanstudio.nevtuneplus.data.model.PersonalizedExploreFeed
import com.nevanstudio.nevtuneplus.data.model.SearchFilter
import com.nevanstudio.nevtuneplus.data.model.SearchResult
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.model.TasteProfileSummary
import com.nevanstudio.nevtuneplus.data.model.UserPlaylist
import com.nevanstudio.nevtuneplus.data.model.isVisibleWithExplicitFilter
import com.nevanstudio.nevtuneplus.data.spotify.SpotifyHomeFeed
import com.nevanstudio.nevtuneplus.data.stats.ListeningTrackSnapshot
import java.time.LocalTime
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlin.math.ln

/** Snapshot of listener state used to build a personalized Explore feed without UI coupling. */
data class ExploreEngineInput(
    val listeningSnapshots: List<ListeningTrackSnapshot>,
    val hourOfDayPlays: List<Int>,
    val favorites: List<Song>,
    val library: LibraryPage?,
    val userPlaylists: List<UserPlaylist>,
    val localPlaylistSongs: List<Song>,
    val downloadedSongs: List<Song>,
    val homeShelves: List<HomeShelf>,
    val spotifyHome: SpotifyHomeFeed?,
    val selectedInterests: List<String>,
    val hideExplicitContent: Boolean,
    val dataSaverActive: Boolean,
)

/** Builds dynamic, taste-anchored discovery feeds while keeping network traffic minimal. */
object PersonalizedExploreEngine {

    const val ARTIST_SEARCH_PREFIX = "explore_artist_search:"

    val CURATED_INTERESTS: List<String> = listOf(
        "Afrobeats",
        "Amapiano",
        "R&B & Soul",
        "Hip-Hop",
        "Indie",
        "Pop",
        "Electronic",
        "Lo-Fi & Chill",
        "Rock",
        "Jazz",
        "Latin",
        "Acoustic",
        "Workout",
        "Late Night",
    )

    private data class GenreCluster(
        val label: String,
        val keywords: List<String>,
    )

    private val GENRE_CLUSTERS = listOf(
        GenreCluster("Afrobeats", listOf("afrobeat", "afropop", "afro", "naija", "burna", "wizkid", "tems", "rema", "asake", "davido")),
        GenreCluster("Amapiano", listOf("amapiano", "piano", "mzansi", "kabza", "tyla")),
        GenreCluster("R&B & Soul", listOf("r&b", "rnb", "soul", "neo-soul", "slow jams", "bedroom")),
        GenreCluster("Hip-Hop", listOf("hip-hop", "hip hop", "rap", "trap", "drill", "boom bap", "bars")),
        GenreCluster("Indie", listOf("indie", "alt", "alternative", "dream pop", "shoegaze", "bedroom pop")),
        GenreCluster("Electronic", listOf("electronic", "edm", "house", "techno", "synth", "dance", "club", "uk garage")),
        GenreCluster("Pop", listOf("pop", "synthpop", "hits", "k-pop", "kpop")),
        GenreCluster("Lo-Fi & Chill", listOf("lo-fi", "lofi", "chill", "study", "downtempo", "ambient", "relax")),
        GenreCluster("Rock", listOf("rock", "punk", "metal", "grunge", "guitar")),
        GenreCluster("Jazz", listOf("jazz", "blues", "bebop", "sax", "instrumental")),
        GenreCluster("Latin", listOf("latin", "reggaeton", "salsa", "bachata", "corridos", "urbano")),
        GenreCluster("Acoustic", listOf("acoustic", "folk", "singer-songwriter", "unplugged", "country")),
        GenreCluster("Workout", listOf("workout", "gym", "run", "running", "cardio", "energy", "hype")),
        GenreCluster("Late Night", listOf("night", "midnight", "after hours", "moody", "vibe", "drive")),
    )

    private data class ArtistAffinity(
        val displayName: String,
        var score: Double = 0.0,
        var browseId: String? = null,
        var thumbnailUrl: String? = null,
        var isFollowed: Boolean = false,
        var topTrackCount: Int = 0,
    )

    private data class TasteAnalysis(
        val nowHour: Int,
        val timeVibe: String,
        val artistScores: Map<String, ArtistAffinity>,
        val genreScores: Map<String, Double>,
        val playedIds: Set<String>,
        val overplayedIds: Set<String>,
        val topArtistsRanked: List<ArtistAffinity>,
        val topGenreNames: List<String>,
    )

    suspend fun build(
        input: ExploreEngineInput,
        preloadedMoodSections: List<MoodGenreSection>? = null,
    ): PersonalizedExploreFeed = coroutineScope {
        val moodDeferred = async {
            preloadedMoodSections?.takeIf { it.isNotEmpty() }
                ?: YtMusicRepository.moodAndGenres().getOrDefault(emptyList())
        }
        val releasesDeferred = async {
            YtMusicRepository.homeSupplement("FEmusic_new_releases").getOrDefault(emptyList())
        }
        val exploreDeferred = async {
            YtMusicRepository.homeSupplement("FEmusic_explore").getOrDefault(emptyList())
        }

        val nowHour = LocalTime.now().hour
        val taste = analyzeTaste(input, nowHour)

        val moodSections = moodDeferred.await()
        val newReleaseShelves = releasesDeferred.await()
        val exploreShelves = exploreDeferred.await()

        // Optional lightweight discovery query when listener has strong interests or artist seed
        // and we are NOT under Data Saver. At most 1 anonymous search call.
        val targetedSearchItems = if (!input.dataSaverActive) {
            fetchTargetedDiscoveryItems(
                topArtist = taste.topArtistsRanked.firstOrNull()?.displayName,
                topInterest = input.selectedInterests.firstOrNull() ?: taste.topGenreNames.firstOrNull(),
                nowHour = nowHour,
                hideExplicit = input.hideExplicitContent,
            )
        } else {
            emptyList()
        }

        synthesizeFromSources(
            input = input,
            moodSections = moodSections,
            newReleaseShelves = newReleaseShelves,
            exploreShelves = exploreShelves,
            targetedSearchItems = targetedSearchItems,
            nowHour = nowHour,
            precomputedTaste = taste,
        )
    }

    internal fun synthesizeFromSources(
        input: ExploreEngineInput,
        moodSections: List<MoodGenreSection>,
        newReleaseShelves: List<HomeShelf>,
        exploreShelves: List<HomeShelf>,
        targetedSearchItems: List<ShelfItem> = emptyList(),
        nowHour: Int = LocalTime.now().hour,
    ): PersonalizedExploreFeed = synthesizeFromSources(
        input = input,
        moodSections = moodSections,
        newReleaseShelves = newReleaseShelves,
        exploreShelves = exploreShelves,
        targetedSearchItems = targetedSearchItems,
        nowHour = nowHour,
        precomputedTaste = analyzeTaste(input, nowHour),
    )

    private fun analyzeTaste(input: ExploreEngineInput, nowHour: Int): TasteAnalysis {
        val artistScores = linkedMapOf<String, ArtistAffinity>()
        val genreScores = linkedMapOf<String, Double>()
        val playedIds = HashSet<String>(input.listeningSnapshots.size + input.favorites.size + 64)
        val overplayedIds = HashSet<String>(16)

        fun recordArtist(name: String?, browseId: String?, art: String?, weight: Double, followed: Boolean = false) {
            val clean = name?.trim()?.takeIf { it.isNotBlank() && !isNoiseArtist(it) } ?: return
            val key = normalizeName(clean)
            val entry = artistScores.getOrPut(key) { ArtistAffinity(clean) }
            entry.score += weight
            entry.topTrackCount += 1
            if (browseId != null && (entry.browseId == null || browseId.startsWith("UC"))) {
                entry.browseId = browseId
            }
            if (art != null && entry.thumbnailUrl == null) {
                entry.thumbnailUrl = art
            }
            if (followed) entry.isFollowed = true
        }

        fun recordSongArtists(song: Song, weight: Double) {
            if (song.artists.isNotEmpty()) {
                song.artists.forEachIndexed { idx, ref ->
                    recordArtist(ref.name, ref.browseId, song.thumbnailUrl, if (idx == 0) weight else weight * 0.65)
                }
            } else {
                splitArtists(song.artist).forEachIndexed { idx, part ->
                    recordArtist(
                        name = part,
                        browseId = if (idx == 0) song.artistId else null,
                        art = song.thumbnailUrl,
                        weight = if (idx == 0) weight else weight * 0.6,
                    )
                }
            }
        }

        fun recordKeywords(text: String?, weight: Double) {
            val hay = text?.lowercase(Locale.US)?.takeIf { it.isNotBlank() } ?: return
            GENRE_CLUSTERS.forEach { cluster ->
                if (cluster.keywords.any { kw -> hay.contains(kw) }) {
                    genreScores[cluster.label] = (genreScores[cluster.label] ?: 0.0) + weight
                }
            }
        }

        // 1. Analyze listening history (heaviest behavioral signal)
        val sortedHistory = input.listeningSnapshots.sortedByDescending { it.plays * 3L + (it.listenedMs / 60_000L) }
        sortedHistory.forEachIndexed { index, snap ->
            playedIds += snap.videoId
            if (index < 10 && snap.plays >= 3) overplayedIds += snap.videoId
            val playWeight = 2.0 + ln(1.0 + snap.plays.toDouble()) * 2.5 + (snap.listenedMs / 180_000.0).coerceAtMost(6.0)
            recordSongArtists(snap.song, playWeight)
            recordKeywords("${snap.song.title} ${snap.song.artist} ${snap.song.albumName.orEmpty()}", playWeight * 0.45)
        }

        // 2. Analyze liked songs
        input.favorites.forEach { song ->
            playedIds += song.videoId
            recordSongArtists(song, 4.5)
            recordKeywords("${song.title} ${song.artist} ${song.albumName.orEmpty()}", 1.8)
        }

        // 3. Analyze library + followed artists + saved albums/playlists
        input.library?.likedSongs?.forEach { song ->
            playedIds += song.videoId
            recordSongArtists(song, 4.0)
            recordKeywords("${song.title} ${song.artist} ${song.albumName.orEmpty()}", 1.5)
        }
        input.library?.librarySongs?.forEach { song ->
            playedIds += song.videoId
            recordSongArtists(song, 3.0)
            recordKeywords("${song.title} ${song.artist}", 1.2)
        }
        input.library?.shelves?.forEach { shelf ->
            val shelfIsArtists = shelf.title.contains("artist", ignoreCase = true) ||
                shelf.title.contains("subscri", ignoreCase = true)
            recordKeywords(shelf.title, 0.8)
            shelf.items.forEach { item ->
                if (shelfIsArtists || item.browseId?.startsWith("UC") == true) {
                    recordArtist(item.title, item.browseId, item.thumbnailUrl, 6.0, followed = true)
                } else {
                    splitArtists(primaryArtistFromSubtitle(item.subtitle)).forEach { artistName ->
                        recordArtist(artistName, null, item.thumbnailUrl, 2.2)
                    }
                    recordKeywords("${item.title} ${item.subtitle}", 1.1)
                }
            }
        }

        // 4. Local playlists & downloads & YouTube playlists
        input.downloadedSongs.forEach { song ->
            playedIds += song.videoId
            recordSongArtists(song, 2.5)
            recordKeywords("${song.title} ${song.artist} ${song.albumName.orEmpty()}", 1.0)
        }
        input.localPlaylistSongs.forEach { song ->
            recordSongArtists(song, 2.2)
            recordKeywords("${song.title} ${song.artist}", 0.9)
        }
        input.userPlaylists.forEach { playlist ->
            recordKeywords(playlist.title, 2.4)
        }

        // 5. Imported Spotify profile signals
        input.spotifyHome?.let { sp ->
            sp.topTracks.forEach { tr ->
                splitArtists(tr.artist).forEach { recordArtist(it, null, tr.imageUrl, 3.8) }
                recordKeywords("${tr.title} ${tr.artist} ${tr.album.orEmpty()}", 1.4)
            }
            sp.likedSongs.forEach { tr ->
                splitArtists(tr.artist).forEach { recordArtist(it, null, tr.imageUrl, 3.2) }
                recordKeywords("${tr.title} ${tr.artist}", 1.2)
            }
            sp.recentlyPlayed.forEach { tr ->
                splitArtists(tr.artist).forEach { recordArtist(it, null, tr.imageUrl, 2.6) }
            }
            sp.savedAlbums.forEach { al ->
                splitArtists(al.artist).forEach { recordArtist(it, null, al.imageUrl, 2.8) }
                recordKeywords(al.name, 1.0)
            }
            sp.playlists.forEach { pl -> recordKeywords(pl.name, 1.6) }
            sp.personalizedMixes.forEach { mx -> recordKeywords(mx.name, 2.0) }
        }

        // 6. Explicitly selected onboarding/tuner interests
        input.selectedInterests.forEach { interest ->
            genreScores[interest] = (genreScores[interest] ?: 0.0) + 12.0
        }

        val timeVibe = computeTimeVibe(nowHour, input.hourOfDayPlays)
        val topArtistsRanked = artistScores.values.sortedByDescending { it.score }.take(12)
        val topGenreNames = genreScores.entries.sortedByDescending { it.value }.map { it.key }.take(5)
        return TasteAnalysis(
            nowHour = nowHour,
            timeVibe = timeVibe,
            artistScores = artistScores,
            genreScores = genreScores,
            playedIds = playedIds,
            overplayedIds = overplayedIds,
            topArtistsRanked = topArtistsRanked,
            topGenreNames = topGenreNames,
        )
    }

    private fun synthesizeFromSources(
        input: ExploreEngineInput,
        moodSections: List<MoodGenreSection>,
        newReleaseShelves: List<HomeShelf>,
        exploreShelves: List<HomeShelf>,
        targetedSearchItems: List<ShelfItem>,
        nowHour: Int,
        precomputedTaste: TasteAnalysis,
    ): PersonalizedExploreFeed {
        val artistScores = precomputedTaste.artistScores
        val genreScores = precomputedTaste.genreScores
        val playedIds = precomputedTaste.playedIds
        val overplayedIds = precomputedTaste.overplayedIds
        val timeVibe = precomputedTaste.timeVibe
        val topArtistsRanked = precomputedTaste.topArtistsRanked
        val topGenreNames = precomputedTaste.topGenreNames
        val topArtistKeys = topArtistsRanked.associateBy { normalizeName(it.displayName) }

        fun affinityFor(item: ShelfItem, shelfTitle: String = ""): Pair<Double, String?> {
            var score = 0.0
            var matchedReason: String? = null
            val text = "${item.title} ${item.subtitle} $shelfTitle".lowercase(Locale.US)
            val candidateArtists = splitArtists("${item.title} ${primaryArtistFromSubtitle(item.subtitle)}")

            for (candidate in candidateArtists) {
                val match = topArtistKeys[normalizeName(candidate)]
                if (match != null) {
                    val artistBoost = match.score.coerceAtMost(25.0) * 2.2
                    if (artistBoost > score) {
                        matchedReason = if (match.isFollowed) {
                            "New orbit from ${match.displayName}"
                        } else {
                            "Because you listen to ${match.displayName}"
                        }
                    }
                    score += artistBoost
                }
            }

            for (genre in topGenreNames) {
                val cluster = GENRE_CLUSTERS.firstOrNull { it.label == genre }
                if (cluster != null && cluster.keywords.any { text.contains(it) }) {
                    val gScore = (genreScores[genre] ?: 1.0).coerceAtMost(15.0) * 1.4
                    if (matchedReason == null) {
                        matchedReason = if (genre in input.selectedInterests) {
                            "Picked from your $genre taste"
                        } else {
                            "Matches your $genre vibe"
                        }
                    }
                    score += gScore
                }
            }

            if (item.videoId != null && item.videoId !in playedIds) score += 4.5
            if (item.videoId != null && item.videoId in overplayedIds) score -= 18.0
            if (item.isVideo) score += 3.0 // boosts live/unreleased/session gems subtly
            return score to matchedReason
        }

        val candidatePool = buildList {
            targetedSearchItems.forEach { add(it to "Discovery Radar") }
            exploreShelves.forEach { shelf ->
                shelf.items.forEach { add(it to shelf.title) }
            }
            newReleaseShelves.forEach { shelf ->
                shelf.items.forEach { add(it to shelf.title) }
            }
            input.homeShelves.forEach { shelf ->
                if (!shelf.title.contains("Listen again", ignoreCase = true) &&
                    !shelf.title.contains("Recent", ignoreCase = true)
                ) {
                    shelf.items.forEach { add(it to shelf.title) }
                }
            }
            input.spotifyHome?.personalizedMixes?.forEach { mix ->
                add(
                    ShelfItem(
                        title = mix.name,
                        subtitle = mix.owner?.let { "Spotify Mix · $it" } ?: "Imported Spotify Mix",
                        thumbnailUrl = mix.imageUrl,
                        videoId = null,
                        browseId = com.nevanstudio.nevtuneplus.data.spotify.SPOTIFY_PAGE_PREFIX + mix.id,
                    ) to "Imported Taste",
                )
            }
        }.filter { (item, _) ->
            (item.videoId != null || item.browseId != null) &&
                isVisibleWithExplicitFilter(item.isExplicit, input.hideExplicitContent)
        }

        val seenKeys = HashSet<String>()
        fun itemKey(item: ShelfItem): String =
            item.videoId?.takeIf { it.isNotBlank() }?.let { "v:$it" }
                ?: item.browseId?.takeIf { it.isNotBlank() }?.let { "b:$it" }
                ?: "t:${normalizeName(item.title)}"

        // Build Spotlight (best unheard or taste-matched feature)
        val scoredCandidates = candidatePool.distinctBy { (item, _) -> itemKey(item) }
            .map { (item, sourceTitle) ->
                val (affinity, reason) = affinityFor(item, sourceTitle)
                Triple(item, affinity, reason ?: fallbackReason(sourceTitle, timeVibe))
            }
            .sortedByDescending { it.second }

        val spotlightTriple = scoredCandidates.firstOrNull { (item, _, _) ->
            item.thumbnailUrl != null && item.videoId !in overplayedIds
        } ?: scoredCandidates.firstOrNull()

        val spotlight = spotlightTriple?.let { (item, _, reason) ->
            seenKeys += itemKey(item)
            ExploreRecommendation(
                item = item,
                reason = reason,
                badge = timeVibe,
            )
        }

        // Tailored Discoveries ("For You")
        val forYou = scoredCandidates
            .asSequence()
            .filter { (item, _, _) -> seenKeys.add(itemKey(item)) }
            .take(10)
            .map { (item, score, reason) ->
                ExploreRecommendation(
                    item = item,
                    reason = reason,
                    badge = when {
                        item.isVideo -> "Unreleased / Session"
                        score >= 18.0 -> "Deep Match"
                        item.browseId?.startsWith("MPRE") == true -> "Album Pick"
                        else -> "Recommended"
                    },
                )
            }
            .toList()

        // Fresh Releases (prioritizing followed/listened artists + matched genres)
        val freshReleases = newReleaseShelves
            .flatMap { shelf -> shelf.items.map { it to shelf.title } }
            .filter { (item, _) ->
                (item.browseId != null || item.videoId != null) &&
                    isVisibleWithExplicitFilter(item.isExplicit, input.hideExplicitContent)
            }
            .distinctBy { (item, _) -> itemKey(item) }
            .map { (item, shelfTitle) ->
                val (affinity, reason) = affinityFor(item, shelfTitle)
                val badge = if (affinity >= 16.0) "Artist Match" else "Fresh Release"
                Triple(
                    ExploreRecommendation(
                        item = item,
                        reason = reason ?: item.subtitle.ifBlank { "Just dropped" },
                        badge = badge,
                    ),
                    affinity,
                    itemKey(item),
                )
            }
            .sortedByDescending { it.second }
            .filter { (_, _, key) -> key !in seenKeys || seenKeys.size < 4 }
            .take(12)
            .map { (rec, _, key) ->
                seenKeys += key
                rec
            }

        // Hidden Gems & Deep Cuts (strictly unplayed / low-exposure tracks & video uploads)
        val hiddenGems = scoredCandidates
            .asSequence()
            .filter { (item, _, _) ->
                val key = itemKey(item)
                key !in seenKeys && item.videoId != null && item.videoId !in playedIds
            }
            .sortedByDescending { (item, affinity, _) ->
                affinity + (if (item.isVideo) 10.0 else 0.0)
            }
            .take(8)
            .map { (item, _, reason) ->
                seenKeys += itemKey(item)
                ExploreRecommendation(
                    item = item,
                    reason = if (item.isVideo) "Session / Unreleased gem · ${item.subtitle}".trimEnd(' ', '·') else reason,
                    badge = if (item.isVideo) "Unlisted Cut" else "Hidden Gem",
                )
            }
            .toList()

        // Artists in Your Orbit (followed + top listened + surfaced from shelves)
        val artistsInOrbit = buildArtistOrbit(
            artistScores = artistScores,
            exploreShelves = exploreShelves,
            homeShelves = input.homeShelves,
        )

        // Prioritize mood & genre collections by listener taste
        val prioritizedGenres = prioritizeMoodGenres(
            sections = moodSections,
            topGenres = topGenreNames,
            selectedInterests = input.selectedInterests,
            dominantVibe = timeVibe,
        )

        val hasHistory = input.listeningSnapshots.size >= 3 ||
            input.listeningSnapshots.sumOf { it.plays } >= 3 ||
            input.favorites.isNotEmpty() ||
            input.downloadedSongs.isNotEmpty()
        val hasImported = input.spotifyHome?.isEmpty == false || input.library?.isEmpty == false
        val isNewListener = !hasHistory && !hasImported

        val tasteSummary = buildTasteSummary(
            isNewListener = isNewListener,
            topArtists = topArtistsRanked.map { it.displayName }.take(4),
            topGenres = topGenreNames.take(4),
            selectedInterests = input.selectedInterests,
            dominantVibe = timeVibe,
            hasImported = hasImported,
        )

        return PersonalizedExploreFeed(
            tasteProfile = tasteSummary,
            spotlight = spotlight,
            forYou = forYou,
            artistsInOrbit = artistsInOrbit,
            freshReleases = freshReleases,
            hiddenGems = hiddenGems,
            moodCollections = prioritizedGenres.first,
            genreExplorations = prioritizedGenres.second,
            allSections = moodSections,
        )
    }

    private suspend fun fetchTargetedDiscoveryItems(
        topArtist: String?,
        topInterest: String?,
        nowHour: Int,
        hideExplicit: Boolean,
    ): List<ShelfItem> {
        val query = when {
            !topInterest.isNullOrBlank() && !topArtist.isNullOrBlank() ->
                "$topArtist $topInterest unreleased OR sessions"
            !topArtist.isNullOrBlank() -> "$topArtist similar vibe mix"
            !topInterest.isNullOrBlank() -> "$topInterest new discovery mix"
            nowHour in 22..23 || nowHour in 0..4 -> "late night chill unreleased sessions"
            nowHour in 5..11 -> "morning acoustic upbeat indie"
            else -> "fresh underground electronic soul"
        }
        val page = YtMusicRepository.searchPage(query, SearchFilter.ALL, anonymous = true).getOrNull()
            ?: return emptyList()
        return page.rows.mapNotNull { result ->
            when (result) {
                is SearchResult.TopTrack -> result.song.toShelfItem()
                is SearchResult.Track -> result.song.toShelfItem()
                is SearchResult.Browse -> if (result.item.type != BrowseType.ARTIST) {
                    ShelfItem(
                        title = result.item.title,
                        subtitle = result.item.subtitle,
                        thumbnailUrl = result.item.thumbnailUrl,
                        videoId = null,
                        browseId = result.item.browseId,
                        isExplicit = result.item.isExplicit,
                    )
                } else {
                    null
                }
            }
        }.filter { isVisibleWithExplicitFilter(it.isExplicit, hideExplicit) }
            .take(12)
    }

    private fun Song.toShelfItem(): ShelfItem = ShelfItem(
        title = title,
        subtitle = listOfNotNull(artist.takeIf { it.isNotBlank() }, albumName?.takeIf { it.isNotBlank() }).joinToString(" · "),
        thumbnailUrl = thumbnailUrl,
        videoId = videoId,
        browseId = albumId,
        isVideo = isVideo,
        isExplicit = isExplicit,
    )

    private fun buildArtistOrbit(
        artistScores: Map<String, ArtistAffinity>,
        exploreShelves: List<HomeShelf>,
        homeShelves: List<HomeShelf>,
    ): List<ExploreArtistCard> {
        val out = LinkedHashMap<String, ExploreArtistCard>()
        artistScores.values
            .sortedByDescending { it.score }
            .forEach { entry ->
                val key = normalizeName(entry.displayName)
                if (key !in out) {
                    out[key] = ExploreArtistCard(
                        browseId = entry.browseId ?: "$ARTIST_SEARCH_PREFIX${entry.displayName}",
                        name = entry.displayName,
                        subtitle = when {
                            entry.isFollowed -> "In your library"
                            entry.topTrackCount >= 3 -> "${entry.topTrackCount} tracks in rotation"
                            else -> "Core taste"
                        },
                        thumbnailUrl = entry.thumbnailUrl,
                        isFollowed = entry.isFollowed,
                    )
                }
            }

        // Also pull real artist browse items surfaced alongside Explore/Home shelves
        (exploreShelves + homeShelves).forEach { shelf ->
            shelf.items.forEach { item ->
                val bId = item.browseId
                if (bId != null && bId.startsWith("UC")) {
                    val key = normalizeName(item.title)
                    val existing = out[key]
                    if (existing == null) {
                        out[key] = ExploreArtistCard(
                            browseId = bId,
                            name = item.title,
                            subtitle = item.subtitle.ifBlank { "Suggested artist" },
                            thumbnailUrl = item.thumbnailUrl,
                            isFollowed = false,
                        )
                    } else if (existing.browseId.startsWith(ARTIST_SEARCH_PREFIX) || existing.thumbnailUrl == null) {
                        out[key] = existing.copy(
                            browseId = bId,
                            thumbnailUrl = item.thumbnailUrl ?: existing.thumbnailUrl,
                        )
                    }
                }
            }
        }
        return out.values.take(10)
    }

    private fun prioritizeMoodGenres(
        sections: List<MoodGenreSection>,
        topGenres: List<String>,
        selectedInterests: List<String>,
        dominantVibe: String,
    ): Pair<List<MoodGenre>, List<MoodGenre>> {
        val moods = mutableListOf<MoodGenre>()
        val genres = mutableListOf<MoodGenre>()
        sections.forEach { section ->
            val title = section.title.lowercase(Locale.US)
            when {
                title.contains("mood") || title.contains("moment") -> moods += section.items
                else -> genres += section.items
            }
        }
        fun score(item: MoodGenre): Int {
            val t = item.title.lowercase(Locale.US)
            var pts = 0
            selectedInterests.forEach { interest ->
                if (t.contains(interest.lowercase(Locale.US)) ||
                    interest.lowercase(Locale.US).contains(t)
                ) pts += 40
            }
            topGenres.forEachIndexed { idx, genre ->
                val cluster = GENRE_CLUSTERS.firstOrNull { it.label == genre }
                if (t.contains(genre.lowercase(Locale.US)) ||
                    (cluster?.keywords?.any { t.contains(it) } == true)
                ) {
                    pts += (20 - idx * 3).coerceAtLeast(5)
                }
            }
            if (dominantVibe.contains("Night", true) && (t.contains("chill") || t.contains("sleep") || t.contains("focus"))) {
                pts += 12
            }
            if (dominantVibe.contains("Spark", true) && (t.contains("feel good") || t.contains("energy") || t.contains("workout"))) {
                pts += 12
            }
            return pts
        }
        val rankedMoods = moods.distinctBy { "${it.browseId}:${it.params}" }.sortedByDescending(::score).take(8)
        val rankedGenres = genres.distinctBy { "${it.browseId}:${it.params}" }.sortedByDescending(::score).take(12)
        return rankedMoods to rankedGenres
    }

    private fun buildTasteSummary(
        isNewListener: Boolean,
        topArtists: List<String>,
        topGenres: List<String>,
        selectedInterests: List<String>,
        dominantVibe: String,
        hasImported: Boolean,
    ): TasteProfileSummary {
        val headline = when {
            isNewListener && selectedInterests.isEmpty() -> "Shape your discovery radar"
            isNewListener -> "Tuned to your picks"
            topArtists.isNotEmpty() -> "Built around your sound"
            else -> "Live taste discovery"
        }
        val subheadline = when {
            isNewListener && selectedInterests.isEmpty() ->
                "Tap vibes below or stream a few tracks to evolve this feed."
            isNewListener ->
                "Seeded with ${selectedInterests.take(3).joinToString(" · ")}. Refines as you listen."
            hasImported && topArtists.isEmpty() ->
                "Guided by your saved & imported library · $dominantVibe."
            topArtists.isNotEmpty() ->
                listOfNotNull(
                    topArtists.take(2).joinToString(" & ").takeIf { it.isNotBlank() },
                    topGenres.firstOrNull(),
                    dominantVibe,
                ).joinToString(" · ")
            else -> dominantVibe
        }
        return TasteProfileSummary(
            headline = headline,
            subheadline = subheadline,
            dominantVibe = dominantVibe,
            topArtists = topArtists,
            topGenres = (selectedInterests + topGenres).distinct().take(4),
            selectedInterests = selectedInterests,
            availableInterests = CURATED_INTERESTS,
            isNewListener = isNewListener,
        )
    }

    private fun computeTimeVibe(hour: Int, hourPlays: List<Int>): String {
        val currentBucket = hourPlays.getOrNull(hour) ?: 0
        val peakHour = hourPlays.indices.maxByOrNull { hourPlays[it] } ?: hour
        val activeNow = currentBucket > 0 || kotlin.math.abs(hour - peakHour) <= 2
        return when {
            hour in 22..23 || hour in 0..4 -> if (activeNow) "Late-Night Orbit" else "Midnight Frequencies"
            hour in 5..11 -> "Morning Momentum"
            hour in 12..16 -> "Midday Flow"
            else -> "Golden-Hour Pulse"
        }
    }

    private fun fallbackReason(sourceTitle: String, vibe: String): String = when {
        sourceTitle.isNotBlank() && !sourceTitle.equals("Discovery Radar", ignoreCase = true) ->
            "From $sourceTitle"
        else -> "Tuned for $vibe"
    }

    private fun primaryArtistFromSubtitle(subtitle: String): String =
        subtitle.substringBefore(" · ").substringBefore(" • ").trim()

    private fun splitArtists(raw: String): List<String> = raw
        .split(",", "&", "feat.", "featuring", "ft.", " x ", "·", "•")
        .map { it.trim() }
        .filter { it.length > 1 && !isNoiseArtist(it) }
        .distinctBy { normalizeName(it) }

    private fun isNoiseArtist(value: String): Boolean {
        val v = value.trim().lowercase(Locale.US)
        return v in setOf(
            "unknown", "unknown artist", "various artists", "song", "video",
            "album", "ep", "single", "playlist", "artist", "explicit",
        ) || v.all { it.isDigit() || it == ':' || it == '-' }
    }

    private fun normalizeName(value: String): String =
        value.lowercase(Locale.US).replace(Regex("[^a-z0-9]"), "")
}
