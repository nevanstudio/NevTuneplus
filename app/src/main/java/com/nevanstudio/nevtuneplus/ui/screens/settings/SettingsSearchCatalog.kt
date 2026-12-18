// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens.settings

import androidx.compose.ui.graphics.vector.ImageVector
import com.nevanstudio.nevtuneplus.ui.navigation.AppRoute
import com.nevanstudio.nevtuneplus.ui.navigation.SettingsSection

internal data class SettingsSearchItem(
    val id: String,
    val title: String,
    val parentLabel: String,
    val icon: ImageVector,
    val route: AppRoute,
    val keywords: List<String>,
)

/**
 * Full-depth catalog of every setting across Settings, Advanced, and sub-screens.
 * Selecting a match pushes directly onto [AppRoute.Settings] while preserving search state.
 */
internal object SettingsSearchCatalog {
    val allItems: List<SettingsSearchItem> = listOf(
        // ---- Account & Integrations ----
        SettingsSearchItem(
            id = "account_integrations",
            title = "Account & integrations",
            parentLabel = "Profile",
            icon = SettingsIcons.Person,
            route = AppRoute.AccountScrobbling,
            keywords = listOf("youtube music", "sign in", "scrobbling", "last.fm", "listenbrainz", "discord", "spotify"),
        ),
        SettingsSearchItem(
            id = "lastfm_scrobbling",
            title = "Last.fm scrobbling",
            parentLabel = "Account & integrations",
            icon = SettingsIcons.Person,
            route = AppRoute.AccountScrobbling,
            keywords = listOf("last.fm", "lastfm", "scrobble", "now playing"),
        ),
        SettingsSearchItem(
            id = "listenbrainz",
            title = "ListenBrainz",
            parentLabel = "Account & integrations",
            icon = SettingsIcons.Person,
            route = AppRoute.AccountScrobbling,
            keywords = listOf("listenbrainz", "scrobble", "token"),
        ),
        SettingsSearchItem(
            id = "discord_rpc",
            title = "Discord Rich Presence",
            parentLabel = "Account & integrations",
            icon = SettingsIcons.Person,
            route = AppRoute.Discord,
            keywords = listOf("discord", "rich presence", "status", "rpc"),
        ),
        SettingsSearchItem(
            id = "spotify_library",
            title = "Spotify library & Canvas",
            parentLabel = "Account & integrations",
            icon = SettingsIcons.Person,
            route = AppRoute.Spotify,
            keywords = listOf("spotify", "playlists", "import"),
        ),

        // ---- Data Usage & Streaming Quality ----
        SettingsSearchItem(
            id = "data_saver",
            title = "Data Saver Mode",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("data saver", "mobile data", "save data", "cellular", "bandwidth", "preloading"),
        ),
        SettingsSearchItem(
            id = "wifi_only_high_quality",
            title = "Wi-Fi-only high-quality streaming",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("wi-fi", "high quality", "mobile data", "normal", "very high"),
        ),
        SettingsSearchItem(
            id = "artwork_mobile_data",
            title = "Disable artwork loading on mobile data",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("artwork", "thumbnails", "cover art", "mobile data"),
        ),
        SettingsSearchItem(
            id = "background_data_restriction",
            title = "Background data restriction",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("background data", "sync", "prefetch", "preload"),
        ),
        SettingsSearchItem(
            id = "audio_sources",
            title = "Sources",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.Sources,
            keywords = listOf("addon", "lossless", "source", "tidal", "qobuz", "webdav", "smb", "jiosaavn"),
        ),
        SettingsSearchItem(
            id = "audio_wifi",
            title = "On Wi-Fi",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("wi-fi", "wifi", "streaming quality", "bitrate", "lossless", "very high", "normal"),
        ),
        SettingsSearchItem(
            id = "audio_mobile",
            title = "On mobile data",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("cellular", "mobile data", "streaming quality", "bitrate", "mb/hr"),
        ),
        SettingsSearchItem(
            id = "dolby_atmos",
            title = "Dolby Atmos",
            parentLabel = "Data usage & quality",
            icon = SettingsIcons.AudioQuality,
            route = AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY),
            keywords = listOf("dolby", "atmos", "surround", "e-ac-3"),
        ),

        // ---- Playback ----
        SettingsSearchItem(
            id = "prefer_music_only",
            title = "Prefer music-only tracks",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("video", "audio", "music only"),
        ),
        SettingsSearchItem(
            id = "output_precision",
            title = "Output precision",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("pcm", "bit depth", "sample rate", "dac", "hi-res"),
        ),
        SettingsSearchItem(
            id = "prefer_usb_dac",
            title = "Prefer USB DAC",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("usb", "dac", "headphone", "output", "bit-perfect"),
        ),
        SettingsSearchItem(
            id = "loudness_normalization",
            title = "Loudness normalization",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("loudness", "volume", "normalize", "replaygain", "lufs", "speaker"),
        ),
        SettingsSearchItem(
            id = "automix",
            title = "Automix",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("smart fade", "crossfade", "mix", "cpu", "battery"),
        ),
        SettingsSearchItem(
            id = "crossfade",
            title = "Crossfade",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("fade", "gapless", "crossfade", "seconds"),
        ),
        SettingsSearchItem(
            id = "skip_silence",
            title = "Skip silence",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("silence", "skip"),
        ),
        SettingsSearchItem(
            id = "pause_on_mute",
            title = "Pause on mute",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("mute", "volume", "pause"),
        ),
        SettingsSearchItem(
            id = "resume_on_bluetooth",
            title = "Resume on Bluetooth",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("bluetooth", "headphones", "earbuds", "auto play"),
        ),
        SettingsSearchItem(
            id = "spatial_audio",
            title = "Spatial audio",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("spatial", "surround", "3d"),
        ),
        SettingsSearchItem(
            id = "swipe_play_next",
            title = "Play next on swipe",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("swipe", "queue", "play next"),
        ),
        SettingsSearchItem(
            id = "dont_repeat_songs",
            title = "Don't repeat songs",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("radio", "suggestions", "repeat"),
        ),
        SettingsSearchItem(
            id = "player_controls_ui",
            title = "Player display & queue history",
            parentLabel = "Playback",
            icon = SettingsIcons.Playback,
            route = AppRoute.SettingsDetail(SettingsSection.PLAYBACK),
            keywords = listOf("hide volume bar", "status bar", "immersive", "fullscreen", "queue history", "song status"),
        ),

        // ---- Equalizer ----
        SettingsSearchItem(
            id = "equalizer",
            title = "Equalizer",
            parentLabel = "Settings",
            icon = SettingsIcons.Equalizer,
            route = AppRoute.Equalizer,
            keywords = listOf("eq", "equalizer", "bass", "treble", "tone", "balance", "dsp", "bands"),
        ),

        // ---- Appearance ----
        SettingsSearchItem(
            id = "theme_amoled",
            title = "Theme & AMOLED pitch black",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("dark mode", "light mode", "amoled", "pitch black", "oled", "theme"),
        ),
        SettingsSearchItem(
            id = "dynamic_colors",
            title = "Dynamic color source & palette",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("monet", "material you", "wallpaper", "album art", "presets", "custom colors", "accent"),
        ),
        SettingsSearchItem(
            id = "typography_fonts",
            title = "Typography & fonts",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("font", "typeface", "typography", "geom", "sf pro", "system"),
        ),
        SettingsSearchItem(
            id = "motion_blur_glass",
            title = "Animations, blur & liquid glass",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("reduce animation", "motion", "blur", "liquid glass", "scroll edge", "performance"),
        ),
        SettingsSearchItem(
            id = "artwork_canvas",
            title = "Cover art, mesh gradient & Canvas",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("full screen cover", "mesh", "animated cover", "canvas", "spotify", "cellular", "artist signatures"),
        ),
        SettingsSearchItem(
            id = "synced_lyrics",
            title = "Synced lyrics & translation",
            parentLabel = "Appearance",
            icon = SettingsIcons.Appearance,
            route = AppRoute.SettingsDetail(SettingsSection.APPEARANCE),
            keywords = listOf("lyrics", "lrclib", "musixmatch", "translation", "blur unfocused"),
        ),

        // ---- Library & storage ----
        SettingsSearchItem(
            id = "downloads",
            title = "Downloads & export",
            parentLabel = "Library & storage",
            icon = SettingsIcons.LibraryStorage,
            route = AppRoute.SettingsDetail(SettingsSection.LIBRARY_STORAGE),
            keywords = listOf("download quality", "offline", "wi-fi only", "export", "music folder"),
        ),
        SettingsSearchItem(
            id = "local_music",
            title = "Local music folders & filters",
            parentLabel = "Library & storage",
            icon = SettingsIcons.LibraryStorage,
            route = AppRoute.SettingsDetail(SettingsSection.LIBRARY_STORAGE),
            keywords = listOf("local music", "folder", "explicit", "podcast", "recording", "filter"),
        ),
        SettingsSearchItem(
            id = "storage_cache",
            title = "Song & image cache",
            parentLabel = "Library & storage",
            icon = SettingsIcons.LibraryStorage,
            route = AppRoute.SettingsDetail(SettingsSection.LIBRARY_STORAGE),
            keywords = listOf("storage", "cache", "limit", "clear song cache", "clear image cache", "free space", "unlimited"),
        ),

        // ---- Listen together ----
        SettingsSearchItem(
            id = "listen_together",
            title = "Listen together",
            parentLabel = "Settings",
            icon = SettingsIcons.ListenTogether,
            route = AppRoute.ListenTogether,
            keywords = listOf("jam", "party", "sync", "friends", "server"),
        ),

        // ---- Advanced ----
        SettingsSearchItem(
            id = "advanced",
            title = "Advanced",
            parentLabel = "Settings",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsAdvanced,
            keywords = listOf("advanced", "performance", "diagnostics", "backup", "privacy", "language", "updates", "experimental"),
        ),
        SettingsSearchItem(
            id = "performance_profile",
            title = "Performance & refresh rate",
            parentLabel = "Advanced · Performance",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.PERFORMANCE),
            keywords = listOf("performance", "auto", "lite", "balanced", "high quality", "hz", "frame rate", "hardware"),
        ),
        SettingsSearchItem(
            id = "wear_os",
            title = "NevTune+ for Wear OS",
            parentLabel = "Advanced · Performance",
            icon = SettingsIcons.Advanced,
            route = AppRoute.WearOs,
            keywords = listOf("watch", "wear os", "galaxy watch", "pixel watch", "install"),
        ),
        SettingsSearchItem(
            id = "diagnostics_logs",
            title = "Diagnostics & logs",
            parentLabel = "Advanced · Diagnostics & logs",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.DIAGNOSTICS),
            keywords = listOf("health", "crash", "battery optimization", "doze", "stop on task removed", "wakelock", "cpu lock", "diagnostic report"),
        ),
        SettingsSearchItem(
            id = "backup_restore",
            title = "Backup & restore",
            parentLabel = "Advanced · Backup & restore",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.BACKUP),
            keywords = listOf("backup", "export", "import", "restore"),
        ),
        SettingsSearchItem(
            id = "privacy_data",
            title = "Privacy & data",
            parentLabel = "Advanced · Privacy & data",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.PRIVACY_DATA),
            keywords = listOf("clear search history", "clear listening history", "replay", "onboarding", "welcome guide", "genres", "time-aware", "youtube sync"),
        ),
        SettingsSearchItem(
            id = "language",
            title = "Language",
            parentLabel = "Advanced · Language",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.LANGUAGE),
            keywords = listOf("language", "locale", "app language"),
        ),
        SettingsSearchItem(
            id = "updates",
            title = "Updates",
            parentLabel = "Advanced · Updates",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.UPDATES),
            keywords = listOf("updates", "check for updates", "version", "changelog", "download apk"),
        ),
        SettingsSearchItem(
            id = "experimental",
            title = "Experimental",
            parentLabel = "Advanced · Experimental",
            icon = SettingsIcons.Advanced,
            route = AppRoute.SettingsDetail(SettingsSection.EXPERIMENTAL),
            keywords = listOf("experimental", "signature editor", "smart version alignment", "nerd stats", "debug", "task policies", "developer"),
        ),

        // ---- About ----
        SettingsSearchItem(
            id = "about",
            title = "About",
            parentLabel = "Settings",
            icon = SettingsIcons.About,
            route = AppRoute.SettingsDetail(SettingsSection.ABOUT),
            keywords = listOf("about", "version", "report a problem", "request a feature", "contact support", "license", "gpl", "source code", "github", "nevanstudio"),
        ),
    )

    fun filter(query: String): List<SettingsSearchItem> {
        val needle = query.trim()
        if (needle.isEmpty()) return emptyList()
        return allItems.filter { item ->
            item.title.contains(needle, ignoreCase = true) ||
                item.parentLabel.contains(needle, ignoreCase = true) ||
                item.keywords.any { it.contains(needle, ignoreCase = true) }
        }
    }
}
