// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.download

import com.nevanstudio.nevtuneplus.data.DebugLog as Log
import com.nevanstudio.nevtuneplus.data.Http
import com.nevanstudio.nevtuneplus.data.innertube.Innertube
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.sources.TrackMatcher
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import okhttp3.Request
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Best-effort metadata lookup for downloaded tracks so embedded tags carry
 * the real album, genre, and release date/year even when the source row
 * (e.g. a YouTube video, Home card, or playlist entry) omitted them.
 *
 * Without an embedded album tag, Android's MediaScanner falls back to naming
 * the album after the parent folder (`NevTune+`).
 */
internal object TrackMetadataEnricher {

    private const val TAG = "NevTunePlus"
    private const val LOOKUP_TIMEOUT_MS = 6_000L
    private val YT_VIDEO_ID = Regex("""[A-Za-z0-9_-]{11}""")
    private val YEAR_TEXT = Regex("""^(19\d{2}|20\d{2})$""")
    private val DATE_PREFIX = Regex("""^(\d{4}-\d{2}-\d{2})""")
    private val NOISE = Regex("""\s*[\(\[](?:official\s*(?:music\s*)?video|official\s*audio|lyric\s*video|lyrics|audio|hd|4k|explicit|clean)[\)\]]""", RegexOption.IGNORE_CASE)
    private val NON_ALNUM = Regex("""[^\p{L}\p{N}\s]""")
    private val WHITESPACE = Regex("""\s+""")

    private val json = Json { ignoreUnknownKeys = true }

    data class EnrichedMetadata(
        val album: String? = null,
        val genre: String? = null,
        val releaseDate: String? = null,
    )

    suspend fun enrich(track: Song): EnrichedMetadata {
        if (track.title.isBlank()) return EnrichedMetadata()
        return withTimeoutOrNull(LOOKUP_TIMEOUT_MS) {
            var album = track.albumName?.takeIf { it.isNotBlank() }
            var genre: String? = null
            var releaseDate: String? = null

            val itunes = fetchFromItunes(track)
            if (itunes != null) {
                if (album == null) album = itunes.album
                genre = itunes.genre
                releaseDate = itunes.releaseDate
            }

            if ((album == null || releaseDate == null) && YT_VIDEO_ID.matches(track.videoId)) {
                val yt = fetchFromInnertube(track.videoId)
                if (yt != null) {
                    if (album == null) album = yt.album
                    if (releaseDate == null) releaseDate = yt.releaseDate
                }
            }

            EnrichedMetadata(
                album = album?.takeIf { it.isNotBlank() },
                genre = genre?.takeIf { it.isNotBlank() },
                releaseDate = releaseDate?.takeIf { it.isNotBlank() },
            )
        } ?: EnrichedMetadata(album = track.albumName?.takeIf { it.isNotBlank() })
    }

    private suspend fun fetchFromItunes(track: Song): EnrichedMetadata? = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = cleanTitle(track.title)
            val cleanArtist = track.artist.substringBefore(',').substringBefore(" feat.").substringBefore(" ft.").trim()
            val query = listOf(cleanArtist, cleanTitle).filter { it.isNotBlank() }.joinToString(" ")
            if (query.isBlank()) return@withContext null

            val url = "https://itunes.apple.com/search?term=${URLEncoder.encode(query, "UTF-8")}&entity=song&limit=8"
            val request = Request.Builder().url(url).build()
            val callClient = Http.client.newBuilder()
                .callTimeout(5, TimeUnit.SECONDS)
                .build()
            val body = callClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                response.body.string()
            }
            val results = json.parseToJsonElement(body).jsonObject["results"]?.jsonArray ?: return@withContext null
            val targetDurationSec = TrackMatcher.secondsOf(track.durationText)
            val normTitle = normalize(cleanTitle)
            val normArtist = normalize(cleanArtist)

            var bestScore = -1
            var best: EnrichedMetadata? = null
            for (el in results) {
                val obj = el as? JsonObject ?: continue
                val rTitle = obj.str("trackName") ?: continue
                val rArtist = obj.str("artistName") ?: continue
                val nTitle = normalize(cleanTitle(rTitle))
                val nArtist = normalize(rArtist)

                if (nTitle.isBlank() || nArtist.isBlank()) continue
                val titleMatch = nTitle == normTitle || nTitle.contains(normTitle) || normTitle.contains(nTitle)
                val artistMatch = nArtist == normArtist || nArtist.contains(normArtist) || normArtist.contains(nArtist)
                if (!titleMatch || !artistMatch) continue

                var score = 0
                if (nTitle == normTitle) score += 4
                if (nArtist == normArtist) score += 4
                val durationMs = (obj["trackTimeMillis"] as? JsonPrimitive)?.longOrNull
                if (targetDurationSec != null && durationMs != null) {
                    val diff = kotlin.math.abs((durationMs / 1000L).toInt() - targetDurationSec)
                    if (diff <= 3) score += 3
                    else if (diff <= 8) score += 1
                    else if (diff > 20) continue
                }

                if (score > bestScore) {
                    bestScore = score
                    val rAlbum = obj.str("collectionName")
                        ?.replace(Regex("""\s*-\s*(Single|EP)$""", RegexOption.IGNORE_CASE), "")
                        ?.trim()
                    val rGenre = obj.str("primaryGenreName")
                    val rDate = obj.str("releaseDate")?.let { raw ->
                        DATE_PREFIX.find(raw)?.groupValues?.get(1) ?: raw.take(4).takeIf { YEAR_TEXT.matches(it) }
                    }
                    best = EnrichedMetadata(album = rAlbum, genre = rGenre, releaseDate = rDate)
                }
            }
            best
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "iTunes metadata lookup skipped for ${track.videoId}: ${e.message}")
            null
        }
    }

    private suspend fun fetchFromInnertube(videoId: String): EnrichedMetadata? = try {
        val response = Innertube.next(videoId)
        extractFromPanel(response, videoId)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.d(TAG, "Innertube metadata lookup skipped for $videoId: ${e.message}")
        null
    }

    private fun extractFromPanel(element: JsonElement, videoId: String): EnrichedMetadata? {
        when (element) {
            is JsonObject -> {
                val panel = element["playlistPanelVideoRenderer"] as? JsonObject
                if (panel != null && panel.str("videoId") == videoId) {
                    val runs = (panel["longBylineText"] as? JsonObject)?.get("runs") as? JsonArray
                    if (runs != null) {
                        var album: String? = null
                        var year: String? = null
                        for (run in runs) {
                            val runObj = run as? JsonObject ?: continue
                            val text = runObj.str("text")?.trim() ?: continue
                            val pageType = ((((runObj["navigationEndpoint"] as? JsonObject)
                                ?.get("browseEndpoint") as? JsonObject)
                                ?.get("browseEndpointContextSupportedConfigs") as? JsonObject)
                                ?.get("browseEndpointContextMusicConfig") as? JsonObject)
                                ?.str("pageType")
                            if (pageType == "MUSIC_PAGE_TYPE_ALBUM") {
                                album = text
                            } else if (YEAR_TEXT.matches(text)) {
                                year = text
                            }
                        }
                        if (album != null || year != null) {
                            return EnrichedMetadata(album = album, releaseDate = year)
                        }
                    }
                }
                for (value in element.values) {
                    extractFromPanel(value, videoId)?.let { return it }
                }
            }
            is JsonArray -> {
                for (item in element) {
                    extractFromPanel(item, videoId)?.let { return it }
                }
            }
            else -> Unit
        }
        return null
    }

    private fun cleanTitle(raw: String): String =
        raw.replace(NOISE, "").trim()

    private fun normalize(raw: String): String =
        raw.lowercase(Locale.ROOT)
            .replace(NON_ALNUM, " ")
            .replace(WHITESPACE, " ")
            .trim()

    private fun JsonObject.str(key: String): String? =
        (this[key] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
}
