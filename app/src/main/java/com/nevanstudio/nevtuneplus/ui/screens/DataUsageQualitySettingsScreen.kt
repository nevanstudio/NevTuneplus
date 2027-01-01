// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.settings.AudioQuality
import com.nevanstudio.nevtuneplus.playback.AudioCache
import com.nevanstudio.nevtuneplus.ui.screens.settings.SettingsTopBar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DataUsageQualitySettingsScreen(
    windowWidth: Dp,
    settingsEntryId: Long?,
    onBack: () -> Unit,
    onSources: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberSaveable(settingsEntryId, saver = androidx.compose.foundation.ScrollState.Saver) {
        androidx.compose.foundation.ScrollState(0)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = windowWidth.coerceAtMost(760.dp))
                .fillMaxWidth()
                .fillMaxHeight(),
        ) {
            SettingsTopBar(
                onBack = onBack,
                appearanceStyle = true,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 6.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Data and quality",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 40.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 14.dp, bottom = 4.dp),
                )
                DataUsageQualityContent(
                    settingsEntryId = settingsEntryId,
                    onSources = onSources,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DataUsageQualityContent(
    settingsEntryId: Long?,
    onSources: () -> Unit,
) {
    val context = LocalContext.current
    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val mobileQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val metered by AppSettings.meteredConnection.collectAsStateWithLifecycle()
    val bandwidthKbps by AppSettings.downstreamBandwidthKbps.collectAsStateWithLifecycle()
    val streamCeiling by AppSettings.streamCeilingOverride.collectAsStateWithLifecycle()
    val dataSaver by AppSettings.dataSaverEnabled.collectAsStateWithLifecycle()
    val wifiOnlyHighQuality by AppSettings.wifiOnlyHighQuality.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by AppSettings.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val autoLoadArtwork by AppSettings.autoLoadArtworkOnMobileData.collectAsStateWithLifecycle()
    val backgroundDataRestricted by AppSettings.backgroundDataRestricted.collectAsStateWithLifecycle()
    val preloadAudio by AppSettings.preloadAudioEnabled.collectAsStateWithLifecycle()
    val dolbyAtmos by AppSettings.dolbyAtmos.collectAsStateWithLifecycle()
    val cacheLimitBytes by AppSettings.audioCacheLimitBytes.collectAsStateWithLifecycle()

    var previewNetworkOverride by rememberSaveable(settingsEntryId) { mutableStateOf<Boolean?>(null) }
    val previewMobile = previewNetworkOverride ?: (metered == true)
    val selectedQuality = if (previewMobile) mobileQuality else wifiQuality
    val effectivePreviewQuality = remember(
        previewMobile,
        wifiQuality,
        mobileQuality,
        bandwidthKbps,
        dataSaver,
        wifiOnlyHighQuality,
        streamCeiling,
    ) {
        AppSettings.effectiveAudioQualityForNetwork(previewMobile)
    }
    val estimateReason = remember(
        previewMobile,
        selectedQuality,
        effectivePreviewQuality,
        bandwidthKbps,
        dataSaver,
        wifiOnlyHighQuality,
        streamCeiling,
    ) {
        when {
            dataSaver && selectedQuality.ordinal > AudioQuality.LOW.ordinal ->
                "Capped at Low by Data Saver"
            previewMobile && wifiOnlyHighQuality && selectedQuality.ordinal > AudioQuality.MEDIUM.ordinal ->
                "Capped at Normal by Wi-Fi-only high quality"
            effectivePreviewQuality.ordinal < selectedQuality.ordinal && bandwidthKbps in 1..499 ->
                "Capped at Low by current network speed"
            effectivePreviewQuality.ordinal < selectedQuality.ordinal && bandwidthKbps in 500..1499 ->
                "Capped at Normal by current network speed"
            effectivePreviewQuality.ordinal < selectedQuality.ordinal && bandwidthKbps in 1500..4999 ->
                "Capped at High by current network speed"
            streamCeiling != null && effectivePreviewQuality == streamCeiling &&
                effectivePreviewQuality.ordinal < selectedQuality.ordinal ->
                "Capped at ${effectivePreviewQuality.label} for this output"
            else -> "Your selection: ${selectedQuality.label}"
        }
    }

    var showEstimateDetails by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var showStorageDetails by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var confirmClearSongs by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var confirmClearArtwork by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var cacheRevision by rememberSaveable(settingsEntryId) { mutableIntStateOf(0) }

    val audioCacheBytes = remember(settingsEntryId, cacheRevision) { AudioCache.cacheSizeBytes() }
    val imageCacheBytes = remember(settingsEntryId, cacheRevision) {
        runCatching { SingletonImageLoader.get(context).diskCache?.size ?: 0L }.getOrDefault(0L)
    }
    val browseCacheBytes = remember(settingsEntryId, cacheRevision) {
        com.nevanstudio.nevtuneplus.data.innertube.Innertube.browseCacheSizeBytes()
    }
    val totalCacheBytes = audioCacheBytes + imageCacheBytes + browseCacheBytes

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(32.dp),
    ) {
        LiveDataEstimateCard(
            previewMobile = previewMobile,
            onNetworkSelected = { previewNetworkOverride = it },
            quality = effectivePreviewQuality,
            reason = estimateReason,
            onOpenDetails = { showEstimateDetails = true },
        )

        AppearanceCard {
            AppearanceToggleRow(
                title = "Data Saver",
                subtitle = if (dataSaver) {
                    "Low quality, small list art, no preloading"
                } else {
                    "Reduce data use on mobile and in the background"
                },
                checked = dataSaver,
                onCheckedChange = AppSettings::setDataSaverEnabled,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("On mobile data")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MotionSettingTile(
                        title = "High quality on Wi-Fi only",
                        checked = wifiOnlyHighQuality,
                        subtitle = if (wifiOnlyHighQuality) "On · Mobile capped at Normal" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setWifiOnlyHighQuality(!wifiOnlyHighQuality) },
                        maxTitleLines = 3,
                        maxSubtitleLines = 3,
                    )
                    MotionSettingTile(
                        title = "Downloads on Wi-Fi only",
                        checked = wifiOnlyDownloads,
                        subtitle = if (wifiOnlyDownloads) "On · Downloads wait for Wi-Fi" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setWifiOnlyDownloads(!wifiOnlyDownloads) },
                        maxTitleLines = 3,
                        maxSubtitleLines = 3,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MotionSettingTile(
                        title = "Cached artwork only",
                        checked = !autoLoadArtwork,
                        subtitle = if (!autoLoadArtwork) "On · Now Playing stays full quality" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setAutoLoadArtworkOnMobileData(!autoLoadArtwork) },
                        maxTitleLines = 3,
                        maxSubtitleLines = 3,
                    )
                    MotionSettingTile(
                        title = "Limit background data",
                        checked = backgroundDataRestricted,
                        subtitle = if (backgroundDataRestricted) "On · Sync and lookups are limited" else "Off",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setBackgroundDataRestricted(!backgroundDataRestricted) },
                        maxTitleLines = 3,
                        maxSubtitleLines = 3,
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            AppearanceSectionHeading("Streaming quality")
            QualityChoiceCard(
                title = "On Wi-Fi",
                inUse = metered == false,
                selected = wifiQuality,
                onSelect = AppSettings::setAudioQualityWifi,
            )
            QualityChoiceCard(
                title = "On mobile data",
                inUse = metered == true,
                selected = mobileQuality,
                onSelect = AppSettings::setAudioQualityCellular,
            )
            Text(
                text = "Very high includes lossless and Hi-Res where available.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Playback")
            AppearanceCard {
                AppearanceToggleRow(
                    title = "Preload next track",
                    subtitle = if (dataSaver) "Paused by Data Saver" else "Load the next track ahead of time",
                    checked = preloadAudio,
                    enabled = !dataSaver,
                    onCheckedChange = AppSettings::setPreloadAudioEnabled,
                )
                AppearanceToggleRow(
                    title = "Dolby Atmos",
                    subtitle = if (dolbyAtmos) "Surround sound when available" else "Use a Dolby Atmos version when available",
                    checked = dolbyAtmos,
                    enabled = com.nevanstudio.nevtuneplus.data.sources.DeviceCodecs.playsDolbyAtmos,
                    onCheckedChange = AppSettings::setDolbyAtmos,
                )
                AppearanceLinkRow(
                    title = "Sources",
                    subtitle = "Where audio comes from and in what order",
                    onClick = onSources,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Storage")
            AppearanceCard {
                StorageSummary(
                    audioBytes = audioCacheBytes,
                    artworkBytes = imageCacheBytes,
                    pagesBytes = browseCacheBytes,
                    totalBytes = totalCacheBytes,
                    onClick = { showStorageDetails = true },
                )
                SongCacheLimit(
                    limitBytes = cacheLimitBytes,
                    onLimitChanged = AppSettings::setAudioCacheLimitBytes,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CacheActionButton(
                    label = "Clear songs",
                    freed = audioCacheBytes,
                    modifier = Modifier.weight(1f),
                    onClick = { confirmClearSongs = true },
                )
                CacheActionButton(
                    label = "Clear artwork and pages",
                    freed = imageCacheBytes + browseCacheBytes,
                    modifier = Modifier.weight(1f),
                    onClick = { confirmClearArtwork = true },
                )
            }
        }
    }

    if (showEstimateDetails) {
        ModalBottomSheet(
            onDismissRequest = { showEstimateDetails = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppearanceSectionHeading("Estimated use")
                Text(
                    text = "Approximate streaming data for one hour. Your current selection is capped by active data settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AudioQuality.entries.forEach { quality ->
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(quality.label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(quality.hourly, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (quality != AudioQuality.entries.last()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }

    if (showStorageDetails) {
        ModalBottomSheet(
            onDismissRequest = { showStorageDetails = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 22.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppearanceSectionHeading("Cached data")
                StorageDetailRow("Audio", audioCacheBytes)
                StorageDetailRow("Artwork", imageCacheBytes)
                StorageDetailRow("Pages", browseCacheBytes)
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                StorageDetailRow("Total", totalCacheBytes, emphasized = true)
            }
        }
    }

    if (confirmClearSongs) {
        AlertDialog(
            onDismissRequest = { confirmClearSongs = false },
            title = { Text("Clear cached songs?") },
            text = { Text("This will free about ${formatBytes(audioCacheBytes)}. Downloaded songs are not affected.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearSongs = false
                    AudioCache.clear {
                        cacheRevision += 1
                        Toast.makeText(context, "Song cache cleared", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Clear songs") }
            },
            dismissButton = { TextButton(onClick = { confirmClearSongs = false }) { Text("Cancel") } },
        )
    }

    if (confirmClearArtwork) {
        val artworkAndPagesBytes = imageCacheBytes + browseCacheBytes
        AlertDialog(
            onDismissRequest = { confirmClearArtwork = false },
            title = { Text("Clear artwork and pages?") },
            text = { Text("This will free about ${formatBytes(artworkAndPagesBytes)} of cached artwork and catalog pages.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearArtwork = false
                    val loader = SingletonImageLoader.get(context)
                    loader.memoryCache?.clear()
                    loader.diskCache?.clear()
                    com.nevanstudio.nevtuneplus.data.innertube.Innertube.clearBrowseCache()
                    cacheRevision += 1
                    Toast.makeText(context, "Artwork and pages cleared", Toast.LENGTH_SHORT).show()
                }) { Text("Clear cache") }
            },
            dismissButton = { TextButton(onClick = { confirmClearArtwork = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun LiveDataEstimateCard(
    previewMobile: Boolean,
    onNetworkSelected: (Boolean) -> Unit,
    quality: AudioQuality,
    reason: String,
    onOpenDetails: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(32.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.primary.copy(alpha = 0.22f), colors.surface, colors.background)))
            .border(1.dp, colors.outline.copy(alpha = 0.5f), shape)
            .clickable(role = Role.Button, onClick = onOpenDetails)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        AppearanceSegmentedControl(
            options = listOf("Wi-Fi", "Mobile"),
            selectedIndex = if (previewMobile) 1 else 0,
            onSelect = { onNetworkSelected(it == 1) },
        )
        Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = quality.hourly.removeSuffix(" MB/hr"),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, lineHeight = 58.sp, fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
            Text(
                text = "MB/hr",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        Text(
            text = reason,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            AudioQuality.entries.forEach { entry ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = entry.hourly,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((28 + entry.ordinal * 14).dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (entry == quality) colors.primary
                                else colors.onSurfaceVariant.copy(alpha = 0.22f),
                            ),
                    )
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (entry == quality) colors.primary else colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QualityChoiceCard(
    title: String,
    inUse: Boolean,
    selected: AudioQuality,
    onSelect: (AudioQuality) -> Unit,
) {
    AppearanceCard {
        Column(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                if (inUse) {
                    Text(
                        "In use",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            AppearanceSegmentedControl(
                options = AudioQuality.entries.map(AudioQuality::label),
                selectedIndex = AudioQuality.entries.indexOf(selected).coerceAtLeast(0),
                onSelect = { onSelect(AudioQuality.entries[it]) },
                maxLabelLines = 2,
            )
        }
    }
}

@Composable
private fun StorageSummary(
    audioBytes: Long,
    artworkBytes: Long,
    pagesBytes: Long,
    totalBytes: Long,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(top = 16.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = formatBytes(totalBytes).substringBefore(' '),
                        style = MaterialTheme.typography.displaySmall.copy(fontSize = 42.sp, fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                    )
                    Text(
                        text = "${formatBytes(totalBytes).substringAfter(' ')} cached",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            }
            Icon(Icons.Rounded.Info, contentDescription = "Show cache details", tint = colors.onSurfaceVariant)
        }

        Row(
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            val denominator = totalBytes.coerceAtLeast(1L).toFloat()
            if (audioBytes > 0) Box(Modifier.weight(audioBytes.toFloat() / denominator).fillMaxHeight().background(colors.primary))
            if (artworkBytes > 0) Box(Modifier.weight(artworkBytes.toFloat() / denominator).fillMaxHeight().background(colors.primary.copy(alpha = 0.58f)))
            if (pagesBytes > 0) Box(Modifier.weight(pagesBytes.toFloat() / denominator).fillMaxHeight().background(colors.onSurfaceVariant.copy(alpha = 0.7f)))
            if (totalBytes <= 0) Box(Modifier.fillMaxSize().background(colors.outline.copy(alpha = 0.35f)))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            StorageLegend("Audio", audioBytes, colors.primary, Modifier.weight(1f))
            StorageLegend("Artwork", artworkBytes, colors.primary.copy(alpha = 0.58f), Modifier.weight(1f))
            StorageLegend("Pages", pagesBytes, colors.onSurfaceVariant.copy(alpha = 0.7f), Modifier.weight(1f))
        }
    }
}

@Composable
private fun StorageLegend(label: String, bytes: Long, color: androidx.compose.ui.graphics.Color, modifier: Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
        Text(
            text = "$label ${formatBytes(bytes)}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SongCacheLimit(
    limitBytes: Long,
    onLimitChanged: (Long) -> Unit,
) {
    val unlimited = limitBytes == AppSettings.UNLIMITED_CACHE_LIMIT_BYTES
    val currentIndex = if (unlimited) {
        CACHE_LIMIT_STEPS
    } else {
        (((limitBytes / BYTES_PER_MB).toInt() - MIN_CACHE_LIMIT_MB) / CACHE_LIMIT_STEP_MB)
            .coerceIn(0, CACHE_LIMIT_STEPS - 1)
    }
    val label = if (unlimited) "Unlimited" else formatCacheLimit(MIN_CACHE_LIMIT_MB + currentIndex * CACHE_LIMIT_STEP_MB)
    val sliderColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.outline,
    )
    Column(modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Song cache limit", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
        }
        Slider(
            value = currentIndex.toFloat(),
            onValueChange = { rawIndex ->
                val index = rawIndex.toInt().coerceIn(0, CACHE_LIMIT_STEPS)
                if (index == CACHE_LIMIT_STEPS) {
                    onLimitChanged(AppSettings.UNLIMITED_CACHE_LIMIT_BYTES)
                } else {
                    val limitMb = MIN_CACHE_LIMIT_MB + index * CACHE_LIMIT_STEP_MB
                    onLimitChanged(limitMb.toLong() * BYTES_PER_MB)
                }
            },
            valueRange = 0f..CACHE_LIMIT_STEPS.toFloat(),
            steps = CACHE_LIMIT_STEPS - 1,
            colors = sliderColors,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .semantics { stateDescription = label },
            track = { state ->
                SliderDefaults.Track(
                    sliderState = state,
                    colors = sliderColors,
                    drawStopIndicator = null,
                    drawTick = { _, _ -> },
                )
            },
        )
    }
}

@Composable
private fun CacheActionButton(
    label: String,
    freed: Long,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 72.dp),
        shape = RoundedCornerShape(22.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
            Text(formatBytes(freed), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StorageDetailRow(label: String, bytes: Long, emphasized: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            label,
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            formatBytes(bytes),
            style = if (emphasized) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (emphasized) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (BYTES_PER_MB.toFloat())
    if (mb < 1f) return "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    if (mb < 1024f) return "%.1f MB".format(Locale.ROOT, mb)
    return "%.2f GB".format(Locale.ROOT, mb / 1024f)
}

private fun formatCacheLimit(mb: Int): String =
    if (mb < 1024) "$mb MB" else {
        val gb = mb / 1024f
        if (gb == gb.toInt().toFloat()) "${gb.toInt()} GB" else "%.1f GB".format(Locale.ROOT, gb)
    }

private const val BYTES_PER_MB = 1024L * 1024L
private const val MIN_CACHE_LIMIT_MB = 512
private const val CACHE_LIMIT_STEP_MB = 512
private const val CACHE_LIMIT_STEPS = 20
