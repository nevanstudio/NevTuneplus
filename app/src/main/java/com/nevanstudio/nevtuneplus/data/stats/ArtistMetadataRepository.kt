// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.stats

import android.content.Context
import com.nevanstudio.nevtuneplus.BuildConfig
import com.nevanstudio.nevtuneplus.data.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/** Real artist metadata fetched from MusicBrainz (never invented). */
@Serializable
data class ArtistExtraMetadata(
    val origin: String? = null,
    val debutYear: String? = null,
    val genre: String? = null,
    val fetchedAtMs: Long = 0L,
)

/**
 * Looks up artist origin, debut year, and fallback genre via MusicBrainz's public
 * JSON API (no API key required). Cached in memory and on disk so repeat visits
 * are instant and respect MusicBrainz rate limits.
 */
object ArtistMetadataRepository {

    private const val FILE_NAME = "artist_metadata_cache.json"
    private const val USER_AGENT = "NevTune+/${BuildConfig.VERSION_NAME} (https://github.com/nevanstudio/NevTuneplus)"
    private const val MAX_ENTRIES = 500
    private val TTL_MS = TimeUnit.DAYS.toMillis(30)
    private val MISS_TTL_MS = TimeUnit.DAYS.toMillis(3)

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val cache = ConcurrentHashMap<String, ArtistExtraMetadata>()

    @Volatile private var cacheFile: File? = null
    @Volatile private var loaded = false

    private fun ensureLoaded(context: Context) {
        if (loaded) return
        synchronized(this) {
            if (loaded) return
            val file = File(context.applicationContext.filesDir, FILE_NAME)
            cacheFile = file
            if (file.exists()) {
                runCatching {
                    val map = json.decodeFromString<Map<String, ArtistExtraMetadata>>(file.readText())
                    cache.putAll(map)
                }
            }
            loaded = true
        }
    }

    private fun persist() {
        val file = cacheFile ?: return
        runCatching {
            val trimmed = if (cache.size > MAX_ENTRIES) {
                cache.entries.sortedByDescending { it.value.fetchedAtMs }.take(MAX_ENTRIES)
                    .associate { it.key to it.value }
            } else {
                cache.toMap()
            }
            file.writeText(json.encodeToString(kotlinx.serialization.serializer<Map<String, ArtistExtraMetadata>>(), trimmed))
        }
    }

    fun cached(artistName: String): ArtistExtraMetadata? = cache[normalizeKey(artistName)]

    suspend fun fetchFor(context: Context, artistName: String): ArtistExtraMetadata? {
        val cleanName = artistName.trim()
        if (cleanName.isEmpty()) return null
        ensureLoaded(context)
        val key = normalizeKey(cleanName)
        val existing = cache[key]
        if (existing != null) {
            val hasData = !existing.origin.isNullOrBlank() || !existing.debutYear.isNullOrBlank() || !existing.genre.isNullOrBlank()
            val age = System.currentTimeMillis() - existing.fetchedAtMs
            if (age < if (hasData) TTL_MS else MISS_TTL_MS) return existing
        }
        val fetched = withContext(Dispatchers.IO) {
            runCatching { queryMusicBrainz(cleanName) }.getOrNull()
        } ?: return existing
        cache[key] = fetched
        withContext(Dispatchers.IO) { persist() }
        return fetched
    }

    private fun queryMusicBrainz(artistName: String): ArtistExtraMetadata {
        val q = URLEncoder.encode("artist:\"$artistName\"", "UTF-8")
        val url = "https://musicbrainz.org/ws/2/artist/?query=$q&fmt=json&limit=5"
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "application/json")
            .build()
        val body = Http.client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            resp.body?.string().orEmpty()
        }
        val artists = json.parseToJsonElement(body).jsonObject["artists"]?.jsonArray.orEmpty()
        val target = normalizeKey(artistName)
        val match = artists.firstOrNull { el ->
            val obj = el.jsonObject
            val name = obj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val score = obj["score"]?.jsonPrimitive?.intOrNull ?: 0
            normalizeKey(name) == target || score >= 95
        }?.jsonObject ?: return ArtistExtraMetadata(fetchedAtMs = System.currentTimeMillis())

        // Origin: prefer country display name, then area/begin-area name
        val areaName = match["area"]?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
        val beginAreaName = match["begin-area"]?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
        val countryCode = match["country"]?.jsonPrimitive?.contentOrNull
        val countryDisplay = countryCode?.takeIf { it.length == 2 }?.let { code ->
            Locale.Builder().setRegion(code).build().getDisplayCountry(Locale.ENGLISH).takeIf { it.isNotBlank() }
        }
        val origin = countryDisplay ?: areaName ?: beginAreaName

        // Debut / formation year from life-span.begin (first 4 digits)
        val begin = match["life-span"]?.jsonObject?.get("begin")?.jsonPrimitive?.contentOrNull
        val debutYear = begin?.take(4)?.takeIf { it.length == 4 && it.all(Char::isDigit) }

        // Fallback genre from highest-count tag
        val topTag = match["tags"]?.jsonArray
            ?.maxByOrNull { it.jsonObject["count"]?.jsonPrimitive?.intOrNull ?: 0 }
            ?.jsonObject?.get("name")?.jsonPrimitive?.contentOrNull
            ?.trim()
            ?.takeIf { it.isNotBlank() && it.length <= 24 }
            ?.split(' ')
            ?.joinToString(" ") { w -> w.replaceFirstChar { it.titlecase(Locale.ROOT) } }

        return ArtistExtraMetadata(
            origin = origin?.takeIf { it.isNotBlank() },
            debutYear = debutYear,
            genre = topTag,
            fetchedAtMs = System.currentTimeMillis(),
        )
    }

    private fun normalizeKey(name: String): String =
        Normalizer.normalize(name.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
            .filter { it.isLetterOrDigit() }
}
