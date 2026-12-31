// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Notes
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BlurOff
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Gradient
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MotionPhotosOff
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WebAssetOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.halilibo.richtext.markdown.Markdown
import com.halilibo.richtext.ui.RichTextStyle
import com.halilibo.richtext.ui.material3.RichText
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.AppUpdateChecker
import com.nevanstudio.nevtuneplus.data.CrashReporter
import com.nevanstudio.nevtuneplus.data.LocalMediaRepository
import com.nevanstudio.nevtuneplus.data.NerdStats
import com.nevanstudio.nevtuneplus.data.lyrics.translationLanguageName
import com.nevanstudio.nevtuneplus.data.settings.AppFontChoice
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.settings.AudioQuality
import com.nevanstudio.nevtuneplus.data.settings.AutomixPerformanceMode
import com.nevanstudio.nevtuneplus.data.settings.DownloadQuality
import com.nevanstudio.nevtuneplus.data.settings.OutputPcmMode
import com.nevanstudio.nevtuneplus.data.settings.SearchHistory
import com.nevanstudio.nevtuneplus.data.settings.ThemeColorSource
import com.nevanstudio.nevtuneplus.data.settings.ThemeMode
import com.nevanstudio.nevtuneplus.data.sources.DeviceCodecs
import com.nevanstudio.nevtuneplus.data.stats.Backup
import com.nevanstudio.nevtuneplus.data.stats.ListeningStats
import com.nevanstudio.nevtuneplus.data.stats.LocalLibraryStore
import com.nevanstudio.nevtuneplus.playback.AudioCache
import com.nevanstudio.nevtuneplus.playback.AudioOutputStatus
import com.nevanstudio.nevtuneplus.ui.components.NevTunePlusAlertDialog as AlertDialog
import com.nevanstudio.nevtuneplus.ui.components.isGlassSupported
import com.nevanstudio.nevtuneplus.ui.components.languageDisplayNameRes
import com.nevanstudio.nevtuneplus.ui.icons.NevTunePlusIcons
import com.nevanstudio.nevtuneplus.ui.navigation.SettingsSection
import com.nevanstudio.nevtuneplus.ui.performance.AdaptivePerformanceEngine
import com.nevanstudio.nevtuneplus.ui.performance.PerformanceProfileMode
import com.nevanstudio.nevtuneplus.ui.performance.PerformanceTier
import com.nevanstudio.nevtuneplus.ui.performance.isProfileDemandingForHardware
import com.nevanstudio.nevtuneplus.ui.performance.resolvePerformanceRefreshRate
import com.nevanstudio.nevtuneplus.ui.performance.supportedPerformanceRefreshRates
import com.nevanstudio.nevtuneplus.ui.player.fullBleedArtworkAvailable
import com.nevanstudio.nevtuneplus.ui.screens.settings.SettingsLargeTitle
import com.nevanstudio.nevtuneplus.ui.screens.settings.SettingsTopBar
import com.nevanstudio.nevtuneplus.wear.WatchInstaller
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/**
 * Pushed detail screens for every redesigned Settings section.
 * All per-screen scroll offsets and dialog/sheet states survive back navigation
 * and recreation via [rememberSaveable] keyed on [settingsEntryId].
 */
@OptIn(ExperimentalMaterial3Api::class)
@androidx.annotation.OptIn(markerClass = [androidx.media3.common.util.UnstableApi::class])
@Composable
internal fun SettingsDetailRouteScreen(
    section: SettingsSection,
    parentLabel: String,
    windowWidth: Dp,
    onBack: () -> Unit,
    onEqualizer: () -> Unit,
    onOpenReplay: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onLyricsSources: () -> Unit,
    onTranslationLanguage: () -> Unit,
    onSources: () -> Unit,
    onWearOs: () -> Unit,
    onSpotifyCanvasAuth: () -> Unit,
    onAppLanguage: () -> Unit,
    onEditSignatureApi: () -> Unit,
    latestRelease: AppUpdateChecker.LatestReleaseInfo?,
    updateCheckInProgress: Boolean,
    onCheckForUpdates: () -> Unit,
    onDownloadLatest: () -> Unit,
    modifier: Modifier = Modifier,
    settingsEntryId: Long? = null,
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val locale = LocalLocale.current.platformLocale
    val exportSucceededFormat = stringResource(R.string.export_succeeded)
    val exportFailedFormat = stringResource(R.string.export_failed)
    val importSucceededFormat = stringResource(R.string.import_succeeded)
    val importFailedFormat = stringResource(R.string.import_failed)
    val unknownErrorMessage = stringResource(R.string.unknown_error)
    val imageCacheClearedMessage = stringResource(R.string.image_cache_cleared)
    val songCacheClearedMessage = stringResource(R.string.song_cache_cleared)

    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val cellularQuality by AppSettings.audioQualityCellular.collectAsStateWithLifecycle()
    val metered by AppSettings.meteredConnection.collectAsStateWithLifecycle()
    val dataSaverEnabled by AppSettings.dataSaverEnabled.collectAsStateWithLifecycle()
    val wifiOnlyHighQuality by AppSettings.wifiOnlyHighQuality.collectAsStateWithLifecycle()
    val preloadAudioEnabled by AppSettings.preloadAudioEnabled.collectAsStateWithLifecycle()
    val autoLoadArtworkOnMobileData by AppSettings.autoLoadArtworkOnMobileData.collectAsStateWithLifecycle()
    val backgroundDataRestricted by AppSettings.backgroundDataRestricted.collectAsStateWithLifecycle()
    val crossfade by AppSettings.crossfadeSeconds.collectAsStateWithLifecycle()
    val smartFade by AppSettings.smartFadeEnabled.collectAsStateWithLifecycle()
    val automixPerformance by AppSettings.automixPerformanceMode.collectAsStateWithLifecycle()
    val skipSilence by AppSettings.skipSilence.collectAsStateWithLifecycle()
    val pauseOnMute by AppSettings.pauseOnMute.collectAsStateWithLifecycle()
    val resumeOnBluetooth by AppSettings.resumeOnBluetooth.collectAsStateWithLifecycle()
    val dolbyAtmos by AppSettings.dolbyAtmos.collectAsStateWithLifecycle()
    val dolbyAtmosSupported = DeviceCodecs.playsDolbyAtmos
    val spatialAudio by AppSettings.spatialAudio.collectAsStateWithLifecycle()
    val nerdStats by AppSettings.showNerdStats.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceDynamicBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val progressiveScrollEdgeBlur by AppSettings.progressiveScrollEdgeBlur.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val liquidGlassSupported = isGlassSupported()
    val lyricsBlur by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val animatedCanvas by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val canvasOverCellular by AppSettings.canvasOverCellular.collectAsStateWithLifecycle()
    val signatureApiEnabled by AppSettings.signatureApiEnabled.collectAsStateWithLifecycle()
    val signatureApiUrl by AppSettings.signatureApiUrl.collectAsStateWithLifecycle()
    val fullBleedArtwork by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val legacyMeshGradient by AppSettings.legacyMeshGradient.collectAsStateWithLifecycle()
    val syncedLyrics by AppSettings.syncedLyrics.collectAsStateWithLifecycle()
    val lyricsSources by AppSettings.lyricsSources.collectAsStateWithLifecycle()
    val translationLanguage by AppSettings.translationLanguage.collectAsStateWithLifecycle()
    val theme by AppSettings.themeMode.collectAsStateWithLifecycle()
    val amoledTheme by AppSettings.amoledTheme.collectAsStateWithLifecycle()
    val colorSource by AppSettings.colorSource.collectAsStateWithLifecycle()
    val customColorScheme by AppSettings.customColorScheme.collectAsStateWithLifecycle()
    val useExactArtworkColors by AppSettings.useExactArtworkColors.collectAsStateWithLifecycle()
    val extractedAlbumSeedColor by AppSettings.extractedAlbumSeedColor.collectAsStateWithLifecycle()
    var showCustomColorSheet by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    val fontChoice by AppSettings.fontChoice.collectAsStateWithLifecycle()
    val outputPcmMode by AppSettings.outputPcmMode.collectAsStateWithLifecycle()
    val preferUsbDac by AppSettings.preferUsbDac.collectAsStateWithLifecycle()
    val loudnessNormalization by AppSettings.loudnessNormalization.collectAsStateWithLifecycle()
    val loudnessOffOnSpeaker by AppSettings.loudnessOffOnSpeaker.collectAsStateWithLifecycle()
    val outputStatus by AudioOutputStatus.current.collectAsStateWithLifecycle()
    val playingFormat by NerdStats.current.collectAsStateWithLifecycle()
    val playingDolbyAtmos = playingFormat?.isDolbyAtmos == true
    val cacheLimitBytes by AppSettings.audioCacheLimitBytes.collectAsStateWithLifecycle()
    val showCacheFolder by AppSettings.showCacheFolder.collectAsStateWithLifecycle()
    val downloadQuality by AppSettings.downloadQuality.collectAsStateWithLifecycle()
    val wifiOnlyDownloads by AppSettings.wifiOnlyDownloads.collectAsStateWithLifecycle()
    val exportDownloads by AppSettings.exportDownloads.collectAsStateWithLifecycle()
    val exportDownloadsFolderUri by AppSettings.exportDownloadsFolderUri.collectAsStateWithLifecycle()
    val pendingYoutubeSync by com.nevanstudio.nevtuneplus.data.local.LocalFirstRepository.pendingCount.collectAsStateWithLifecycle()
    val youtubeSyncConflicts by com.nevanstudio.nevtuneplus.data.local.LocalFirstRepository.conflictCount.collectAsStateWithLifecycle()
    val stopOnTaskRemoved by AppSettings.stopOnTaskRemoved.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val hideStatusBarInPlayer by AppSettings.hideStatusBarInPlayer.collectAsStateWithLifecycle()
    val hideSongStatus by AppSettings.hideSongStatus.collectAsStateWithLifecycle()
    val showQueueHistory by AppSettings.showQueueHistory.collectAsStateWithLifecycle()
    val swipeToPlayNext by AppSettings.swipeToPlayNext.collectAsStateWithLifecycle()
    val dontRepeatSuggestions by AppSettings.dontRepeatSuggestions.collectAsStateWithLifecycle()
    val preferMusicOnly by AppSettings.preferMusicOnly.collectAsStateWithLifecycle()
    val smartVersionAlignment by AppSettings.smartVersionAlignment.collectAsStateWithLifecycle()
    val filterNonMusicAudio by AppSettings.filterNonMusicAudio.collectAsStateWithLifecycle()
    val hideExplicitContent by AppSettings.hideExplicitContent.collectAsStateWithLifecycle()
    val localMusicFolderUri by AppSettings.localMusicFolderUri.collectAsStateWithLifecycle()
    val performanceProfileMode by AppSettings.performanceProfileMode.collectAsStateWithLifecycle()
    val adaptivePerf by AppSettings.adaptivePerformance.collectAsStateWithLifecycle()
    val hardwareSnapshot by AdaptivePerformanceEngine.hardwareSnapshot.collectAsStateWithLifecycle()
    val highPerformanceMode by AppSettings.highPerformanceMode.collectAsStateWithLifecycle()
    val performanceRefreshRate by AppSettings.performanceRefreshRate.collectAsStateWithLifecycle()
    val currentDisplay = LocalView.current.display
    val supportedRefreshRates = remember(currentDisplay) {
        currentDisplay.supportedPerformanceRefreshRates()
    }
    val selectedPerformanceRefreshRate = remember(currentDisplay, performanceRefreshRate) {
        currentDisplay.resolvePerformanceRefreshRate(performanceRefreshRate)
    }

    LaunchedEffect(selectedPerformanceRefreshRate, performanceRefreshRate) {
        if (selectedPerformanceRefreshRate != performanceRefreshRate) {
            AppSettings.setPerformanceRefreshRate(selectedPerformanceRefreshRate)
        }
    }

    val replayGenres by AppSettings.replayGenres.collectAsStateWithLifecycle()
    val showTimeAwareShelf by AppSettings.showTimeAwareShelf.collectAsStateWithLifecycle()
    val lastCrashLog by CrashReporter.lastCrashState.collectAsStateWithLifecycle()

    var picking by rememberSaveable(settingsEntryId) { mutableStateOf<QualityTarget?>(null) }
    var pickingDownloadQuality by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var pickingAutomixPerformance by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var exportStatus by rememberSaveable(settingsEntryId) { mutableStateOf<String?>(null) }
    var importStatus by rememberSaveable(settingsEntryId) { mutableStateOf<String?>(null) }
    var confirmImport by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var pendingImportUri by remember { mutableStateOf<Uri?>(null) }
    var importPreview by remember { mutableStateOf<Backup.Preview?>(null) }
    var youtubeSyncDetails by rememberSaveable(settingsEntryId) { mutableStateOf<String?>(null) }
    var confirmClearSongCache by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var confirmClearListeningData by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var showPerformanceWarning by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var showPerformanceConfirmation by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var pendingDemandingProfile by rememberSaveable(settingsEntryId) { mutableStateOf<PerformanceProfileMode?>(null) }
    val backupScope = rememberCoroutineScope()

    val batterySettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        showPerformanceConfirmation = true
    }
    val exportDownloadsFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        saveDownloadFolderSelection(context, folder)
    }
    val localMusicFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        }
        AppSettings.setLocalMusicFolderUri(folder.toString())
    }
    val exportPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { target ->
        if (target == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            exportStatus = Backup.exportTo(context, target).fold(
                onSuccess = { months ->
                    String.format(Locale.getDefault(), exportSucceededFormat, context.countOfMonths(months))
                },
                onFailure = {
                    String.format(Locale.getDefault(), exportFailedFormat, it.message ?: unknownErrorMessage)
                },
            )
        }
    }
    val importPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { source ->
        if (source == null) return@rememberLauncherForActivityResult
        backupScope.launch {
            Backup.preview(context, source).fold(
                onSuccess = { preview -> pendingImportUri = source; importPreview = preview },
                onFailure = {
                    importStatus = String.format(
                        Locale.getDefault(),
                        importFailedFormat,
                        it.message ?: unknownErrorMessage,
                    )
                },
            )
        }
    }

    var feedbackRequestType by rememberSaveable(settingsEntryId) { mutableStateOf<String?>(null) }
    var feedbackDescription by rememberSaveable(settingsEntryId) { mutableStateOf("") }
    var feedbackCategory by rememberSaveable(settingsEntryId) { mutableStateOf("") }
    var feedbackIncludeDiagnostics by rememberSaveable(settingsEntryId) { mutableStateOf(false) }
    var feedbackCategoryMenuExpanded by remember { mutableStateOf(false) }

    val version = remember(context) {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    val screenTitle = when (section) {
        SettingsSection.AUDIO_QUALITY -> "Data Usage & Streaming Quality"
        SettingsSection.PLAYBACK -> stringResource(R.string.playback)
        SettingsSection.APPEARANCE -> stringResource(R.string.appearance)
        SettingsSection.LIBRARY_STORAGE -> "Library & storage"
        SettingsSection.ABOUT -> "About"
        SettingsSection.PERFORMANCE -> stringResource(R.string.performance)
        SettingsSection.DIAGNOSTICS -> "Diagnostics & logs"
        SettingsSection.BACKUP -> "Backup & restore"
        SettingsSection.PRIVACY_DATA -> "Privacy & data"
        SettingsSection.LANGUAGE -> stringResource(R.string.language)
        SettingsSection.UPDATES -> stringResource(R.string.updates)
        SettingsSection.EXPERIMENTAL -> "Experimental"
    }

    val scrollState = rememberSaveable(settingsEntryId, saver = ScrollState.Saver) { ScrollState(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        SettingsTopBar(
            backLabel = parentLabel,
            onBack = onBack,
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
            SettingsLargeTitle(
                title = screenTitle,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 6.dp),
            )

            when (section) {
                SettingsSection.AUDIO_QUALITY -> {
                    val audioCacheBytes = remember(settingsEntryId, confirmClearSongCache) {
                        AudioCache.cacheSizeBytes()
                    }
                    val imageCacheBytes = remember(settingsEntryId) {
                        runCatching {
                            SingletonImageLoader.get(context).diskCache?.size ?: 0L
                        }.getOrDefault(0L)
                    }
                    val browseCacheBytes = remember(settingsEntryId) {
                        com.nevanstudio.nevtuneplus.data.innertube.Innertube.browseCacheSizeBytes()
                    }
                    val totalCacheBytes = audioCacheBytes + imageCacheBytes + browseCacheBytes

                    SettingsGroup(header = "Data Saver & Network Controls", topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.Shield,
                            title = "Data Saver Mode",
                            subtitle = if (dataSaverEnabled) {
                                "Active · Caps streaming to Low (~29 MB/hr), caps list artwork at 256px (Now Playing stays high quality), and pauses preloading"
                            } else {
                                "Reduces mobile data by capping stream bitrate, list artwork resolution, and preloading"
                            },
                            badge = if (dataSaverEnabled) "ON" else null,
                            trailing = {
                                Switch(
                                    checked = dataSaverEnabled,
                                    onCheckedChange = AppSettings::setDataSaverEnabled,
                                )
                            },
                            onClick = { AppSettings.setDataSaverEnabled(!dataSaverEnabled) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Wifi,
                            title = "Wi-Fi-only high-quality streaming",
                            subtitle = "Caps mobile data streaming to Normal (~77 MB/hr) while keeping High/Very High on Wi-Fi",
                            trailing = {
                                Switch(
                                    checked = wifiOnlyHighQuality,
                                    onCheckedChange = AppSettings::setWifiOnlyHighQuality,
                                )
                            },
                            onClick = { AppSettings.setWifiOnlyHighQuality(!wifiOnlyHighQuality) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Download,
                            title = "Disable automatic downloads on mobile data",
                            subtitle = "Only download tracks over unmetered Wi-Fi connections",
                            badge = stringResource(R.string.blocking).takeIf { wifiOnlyDownloads && metered == true },
                            trailing = {
                                Switch(
                                    checked = wifiOnlyDownloads,
                                    onCheckedChange = AppSettings::setWifiOnlyDownloads,
                                )
                            },
                            onClick = { AppSettings.setWifiOnlyDownloads(!wifiOnlyDownloads) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.WebAssetOff,
                            title = "Disable artwork loading on mobile data",
                            subtitle = "Shows cached covers only on cellular; stops uncached thumbnail fetches (Now Playing still loads high quality)",
                            trailing = {
                                Switch(
                                    checked = !autoLoadArtworkOnMobileData,
                                    onCheckedChange = { AppSettings.setAutoLoadArtworkOnMobileData(!it) },
                                )
                            },
                            onClick = { AppSettings.setAutoLoadArtworkOnMobileData(!autoLoadArtworkOnMobileData) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.MotionPhotosOff,
                            title = "Background data restriction",
                            subtitle = "Blocks background sync, queue prefetching, and remote lookups when minimized or on cellular",
                            trailing = {
                                Switch(
                                    checked = backgroundDataRestricted,
                                    onCheckedChange = AppSettings::setBackgroundDataRestricted,
                                )
                            },
                            onClick = { AppSettings.setBackgroundDataRestricted(!backgroundDataRestricted) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Cached,
                            title = "Audio preloading",
                            subtitle = if (preloadAudioEnabled) {
                                "Pre-buffers the next track for instant skips (paused automatically under Data Saver)"
                            } else {
                                "Disabled · Only fetches audio for the track currently playing"
                            },
                            trailing = {
                                Switch(
                                    checked = preloadAudioEnabled,
                                    onCheckedChange = AppSettings::setPreloadAudioEnabled,
                                )
                            },
                            onClick = { AppSettings.setPreloadAudioEnabled(!preloadAudioEnabled) },
                        )
                    }

                    SettingsGroup(header = "Streaming Quality & Estimated Usage") {
                        SettingsRow(
                            icon = Icons.Rounded.Extension,
                            title = stringResource(R.string.source),
                            subtitle = stringResource(R.string.sources_subtitle),
                            onClick = onSources,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Wifi,
                            title = stringResource(R.string.on_wifi),
                            subtitle = "${wifiQuality.detail} · ${wifiQuality.hourly}",
                            badge = stringResource(R.string.in_use).takeIf { metered == false },
                            value = wifiQuality.localizedLabel(),
                            onClick = { picking = QualityTarget.WIFI },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.SignalCellularAlt,
                            title = stringResource(R.string.on_mobile_data),
                            subtitle = "${cellularQuality.detail} · ${cellularQuality.hourly}",
                            badge = stringResource(R.string.in_use).takeIf { metered == true },
                            value = cellularQuality.localizedLabel(),
                            onClick = { picking = QualityTarget.CELLULAR },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.BarChart,
                            title = "Estimated hourly consumption",
                            subtitle = AudioQuality.entries.joinToString(" · ") { "${it.label}: ${it.hourly}" },
                            onClick = { picking = if (metered == true) QualityTarget.CELLULAR else QualityTarget.WIFI },
                        )
                        RowDivider()
                        SettingsRow(
                            iconPainter = painterResource(R.drawable.ic_dolby_atmos),
                            title = stringResource(R.string.dolby_atmos),
                            subtitle = stringResource(
                                if (dolbyAtmosSupported) {
                                    R.string.dolby_atmos_subtitle
                                } else {
                                    R.string.dolby_atmos_unavailable
                                },
                            ),
                            enabled = dolbyAtmosSupported,
                            trailing = {
                                Switch(
                                    checked = dolbyAtmos && dolbyAtmosSupported,
                                    onCheckedChange = AppSettings::setDolbyAtmos,
                                    enabled = dolbyAtmosSupported,
                                    colors = SwitchDefaults.colors(
                                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                                        checkedBorderColor = MaterialTheme.colorScheme.primary,
                                    ),
                                )
                            },
                            onClick = { AppSettings.setDolbyAtmos(!dolbyAtmos) },
                        )
                    }

                    val cacheUnlimited = cacheLimitBytes == AppSettings.UNLIMITED_CACHE_LIMIT_BYTES
                    val cacheLimitMb = if (cacheUnlimited) {
                        CACHE_UNLIMITED_STOP_MB
                    } else {
                        (cacheLimitBytes / (1024 * 1024)).toInt()
                    }
                    val unlimitedLabel = stringResource(R.string.song_cache_unlimited)
                    val cacheLimitLabel = if (cacheUnlimited) unlimitedLabel else formatCacheSize(cacheLimitMb)
                    SettingsGroup(header = "Cache & Storage Information") {
                        SettingsRow(
                            icon = Icons.Rounded.Storage,
                            title = "Cached data used",
                            subtitle = "Audio: ${formatBytes(audioCacheBytes)} · Artwork: ${formatBytes(imageCacheBytes)} · Pages: ${formatBytes(browseCacheBytes)}",
                            value = formatBytes(totalCacheBytes),
                        )
                        RowDivider()
                        SliderRow(
                            icon = Icons.Rounded.Storage,
                            title = stringResource(R.string.song_cache_limit),
                            subtitle = when {
                                cacheUnlimited -> stringResource(R.string.song_cache_unlimited_subtitle)
                                cacheLimitMb > CACHE_WARNING_MB ->
                                    stringResource(R.string.song_cache_large_subtitle, cacheLimitLabel)
                                else -> stringResource(R.string.song_cache_limit_subtitle)
                            },
                            value = cacheLimitLabel,
                            sliderValue = cacheLimitMb.toFloat(),
                            onSliderValue = {
                                AppSettings.setAudioCacheLimitBytes(it.roundToInt().toLong() * 1024 * 1024)
                            },
                            valueRange = (AppSettings.DEFAULT_CACHE_LIMIT_BYTES / (1024 * 1024)).toFloat()..
                                CACHE_UNLIMITED_STOP_MB.toFloat(),
                            steps = 19,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = stringResource(R.string.clear_song_cache),
                            subtitle = stringResource(R.string.clear_song_cache_subtitle),
                            onClick = { confirmClearSongCache = true },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "Clear artwork & page cache",
                            subtitle = "Frees ${formatBytes(imageCacheBytes + browseCacheBytes)} of cached thumbnails and catalog pages",
                            onClick = {
                                val loader = SingletonImageLoader.get(context)
                                loader.memoryCache?.clear()
                                loader.diskCache?.clear()
                                com.nevanstudio.nevtuneplus.data.innertube.Innertube.clearBrowseCache()
                                Toast.makeText(context, imageCacheClearedMessage, Toast.LENGTH_SHORT).show()
                            },
                        )
                    }
                }

                SettingsSection.PLAYBACK -> {
                    AudioEngineStatusBanner(
                        outputStatus = outputStatus,
                        playingDolbyAtmos = playingDolbyAtmos,
                    )
                    SettingsGroup(header = "Audio & Output", topSpacing = 8.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.SmartDisplay,
                            title = stringResource(R.string.prefer_music_only),
                            subtitle = stringResource(R.string.prefer_music_only_subtitle),
                            trailing = {
                                Switch(
                                    checked = preferMusicOnly,
                                    onCheckedChange = AppSettings::setPreferMusicOnly,
                                )
                            },
                            onClick = { AppSettings.setPreferMusicOnly(!preferMusicOnly) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.GraphicEq,
                            title = stringResource(R.string.output_precision),
                            subtitle = buildString {
                                append(outputStatus.sink)
                                append(" · ")
                                append(outputStatus.deviceName)
                                (outputStatus.actualSampleRateHz ?: outputStatus.sampleRatesHz.firstOrNull())
                                    ?.let { append(" · ${it / 1000.0} kHz") }
                                append(" · ")
                                append(AudioOutputStatus.encodingLabel(outputStatus))
                            },
                        )
                        SegmentedControl(
                            options = OutputPcmMode.entries.map(OutputPcmMode::label),
                            selectedIndex = OutputPcmMode.entries.indexOf(outputPcmMode),
                            onSelect = { AppSettings.setOutputPcmMode(OutputPcmMode.entries[it]) },
                            modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 14.dp),
                        )
                        SettingsSubRow(
                            title = stringResource(R.string.prefer_usb_dac),
                            checked = preferUsbDac,
                            onCheckedChange = AppSettings::setPreferUsbDac,
                            badge = stringResource(R.string.connected).takeIf { outputStatus.isUsb },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            title = stringResource(R.string.loudness_normalization),
                            subtitle = stringResource(R.string.loudness_normalization_subtitle),
                            trailing = {
                                Switch(
                                    checked = loudnessNormalization,
                                    onCheckedChange = AppSettings::setLoudnessNormalization,
                                )
                            },
                            onClick = { AppSettings.setLoudnessNormalization(!loudnessNormalization) },
                        )
                        SettingsSubRow(
                            title = stringResource(R.string.loudness_off_on_speaker),
                            checked = loudnessOffOnSpeaker,
                            onCheckedChange = AppSettings::setLoudnessOffOnSpeaker,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Tune,
                            title = stringResource(R.string.equalizer),
                            subtitle = stringResource(R.string.equalizer_subtitle),
                            onClick = onEqualizer,
                        )
                    }

                    SettingsGroup(header = "Transitions & Mix") {
                        SettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.automix),
                            subtitle = if (smartFade) {
                                stringResource(R.string.automix_enabled_subtitle)
                            } else {
                                stringResource(R.string.automix_disabled_subtitle)
                            },
                            trailing = {
                                Switch(
                                    checked = smartFade,
                                    onCheckedChange = AppSettings::setSmartFadeEnabled,
                                )
                            },
                            onClick = { AppSettings.setSmartFadeEnabled(!smartFade) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Tune,
                            title = stringResource(R.string.automix_performance),
                            subtitle = stringResource(R.string.automix_performance_subtitle),
                            value = automixPerformance.localizedLabel(),
                            onClick = { pickingAutomixPerformance = true },
                        )
                        if (!smartFade) {
                            RowDivider()
                            SliderRow(
                                icon = Icons.Rounded.Waves,
                                title = stringResource(R.string.crossfade),
                                subtitle = stringResource(R.string.crossfade_subtitle),
                                value = if (crossfade == 0) stringResource(R.string.off) else "${crossfade}s",
                                sliderValue = crossfade.toFloat(),
                                onSliderValue = { AppSettings.setCrossfadeSeconds(it.roundToInt()) },
                                valueRange = 0f..12f,
                                steps = 11,
                            )
                        }
                        RowDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeOff,
                            title = stringResource(R.string.skip_silence),
                            subtitle = if (outputStatus.actualEncoding == AudioFormat.ENCODING_PCM_FLOAT) {
                                stringResource(R.string.skip_silence_float_subtitle)
                            } else {
                                stringResource(R.string.skip_silence_subtitle)
                            },
                            trailing = {
                                Switch(
                                    checked = skipSilence,
                                    onCheckedChange = AppSettings::setSkipSilence,
                                )
                            },
                            onClick = { AppSettings.setSkipSilence(!skipSilence) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeOff,
                            title = stringResource(R.string.pause_on_mute),
                            subtitle = stringResource(R.string.pause_on_mute_subtitle),
                            trailing = {
                                Switch(
                                    checked = pauseOnMute,
                                    onCheckedChange = AppSettings::setPauseOnMute,
                                )
                            },
                            onClick = { AppSettings.setPauseOnMute(!pauseOnMute) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Bluetooth,
                            title = stringResource(R.string.resume_on_bluetooth),
                            subtitle = stringResource(R.string.resume_on_bluetooth_subtitle),
                            trailing = {
                                Switch(
                                    checked = resumeOnBluetooth,
                                    onCheckedChange = AppSettings::setResumeOnBluetooth,
                                )
                            },
                            onClick = { AppSettings.setResumeOnBluetooth(!resumeOnBluetooth) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.SurroundSound,
                            title = stringResource(R.string.spatial_audio),
                            subtitle = if (playingDolbyAtmos) {
                                stringResource(R.string.spatial_audio_atmos_subtitle)
                            } else {
                                stringResource(R.string.spatial_audio_subtitle)
                            },
                            trailing = {
                                Switch(
                                    checked = spatialAudio,
                                    onCheckedChange = AppSettings::setSpatialAudio,
                                )
                            },
                            onClick = { AppSettings.setSpatialAudio(!spatialAudio) },
                        )
                    }

                    SettingsGroup(header = "Queue & Player Controls") {
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.PlaylistPlay,
                            title = stringResource(R.string.play_next_on_swipe),
                            subtitle = if (swipeToPlayNext) {
                                stringResource(R.string.swipe_plays_next)
                            } else {
                                stringResource(R.string.swipe_adds_to_queue)
                            },
                            trailing = {
                                Switch(
                                    checked = swipeToPlayNext,
                                    onCheckedChange = AppSettings::setSwipeToPlayNext,
                                )
                            },
                            onClick = { AppSettings.setSwipeToPlayNext(!swipeToPlayNext) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.History,
                            title = stringResource(R.string.dont_repeat_songs),
                            subtitle = stringResource(R.string.dont_repeat_songs_subtitle),
                            trailing = {
                                Switch(
                                    checked = dontRepeatSuggestions,
                                    onCheckedChange = AppSettings::setDontRepeatSuggestions,
                                )
                            },
                            onClick = { AppSettings.setDontRepeatSuggestions(!dontRepeatSuggestions) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.VolumeOff,
                            title = stringResource(R.string.hide_volume_bar),
                            subtitle = stringResource(R.string.hide_volume_bar_subtitle),
                            trailing = {
                                Switch(
                                    checked = hideVolumeBar,
                                    onCheckedChange = AppSettings::setHideVolumeBar,
                                )
                            },
                            onClick = { AppSettings.setHideVolumeBar(!hideVolumeBar) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.WebAssetOff,
                            title = stringResource(R.string.hide_status_bar_in_player),
                            subtitle = stringResource(R.string.hide_status_bar_in_player_subtitle),
                            trailing = {
                                Switch(
                                    checked = hideStatusBarInPlayer,
                                    onCheckedChange = AppSettings::setHideStatusBarInPlayer,
                                )
                            },
                            onClick = { AppSettings.setHideStatusBarInPlayer(!hideStatusBarInPlayer) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.History,
                            title = stringResource(R.string.show_queue_history),
                            subtitle = stringResource(R.string.show_queue_history_subtitle),
                            trailing = {
                                Switch(
                                    checked = showQueueHistory,
                                    onCheckedChange = AppSettings::setShowQueueHistory,
                                )
                            },
                            onClick = { AppSettings.setShowQueueHistory(!showQueueHistory) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.VisibilityOff,
                            title = stringResource(R.string.hide_song_status),
                            subtitle = stringResource(R.string.hide_song_status_subtitle),
                            trailing = {
                                Switch(
                                    checked = hideSongStatus,
                                    onCheckedChange = AppSettings::setHideSongStatus,
                                )
                            },
                            onClick = { AppSettings.setHideSongStatus(!hideSongStatus) },
                        )
                    }
                }

                SettingsSection.APPEARANCE -> {
                    SettingsGroup(header = "Theme & Typography", topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.Brightness4,
                            title = stringResource(R.string.theme),
                        )
                        SegmentedControl(
                            options = ThemeMode.entries.map { it.localizedLabel() },
                            selectedIndex = ThemeMode.entries.indexOf(theme),
                            onSelect = { AppSettings.setThemeMode(ThemeMode.entries[it]) },
                            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                        )
                        RowDivider()
                        AmoledBlackSettingRow(
                            themeMode = theme,
                            amoledTheme = amoledTheme,
                            onToggleAmoled = AppSettings::setAmoledTheme,
                        )
                        RowDivider()
                        ColorSourceSettingRow(
                            colorSource = colorSource,
                            onSelectSource = AppSettings::setColorSource,
                        )
                        if (colorSource == ThemeColorSource.ALBUM_ART) {
                            RowDivider()
                            AlbumArtOptionsContent(
                                useExactArtworkColors = useExactArtworkColors,
                                onToggleExactArtworkColors = AppSettings::setUseExactArtworkColors,
                                extractedSeedArgb = extractedAlbumSeedColor,
                            )
                        }
                        if (colorSource == ThemeColorSource.CUSTOM) {
                            RowDivider()
                            ThemePresetsRowContent(
                                activeSchemeId = customColorScheme,
                                onSelectPreset = AppSettings::setCustomColorScheme,
                                onOpenCustomPicker = { showCustomColorSheet = true },
                            )
                        }
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Draw,
                            title = stringResource(R.string.font_choice),
                            subtitle = stringResource(R.string.font_choice_subtitle),
                        )
                        SegmentedControl(
                            options = AppFontChoice.entries.map { it.label },
                            selectedIndex = AppFontChoice.entries.indexOf(fontChoice),
                            onSelect = { AppSettings.setFontChoice(AppFontChoice.entries[it]) },
                            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
                        )
                    }

                    SettingsGroup(header = "Effects & Motion") {
                        SettingsRow(
                            icon = Icons.Rounded.MotionPhotosOff,
                            title = stringResource(R.string.reduce_animation),
                            subtitle = stringResource(R.string.reduce_animation_subtitle),
                            trailing = {
                                Switch(
                                    checked = reduceAnimation,
                                    onCheckedChange = AppSettings::setReduceAnimation,
                                )
                            },
                            onClick = { AppSettings.setReduceAnimation(!reduceAnimation) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.BlurOff,
                            title = stringResource(R.string.reduce_dynamic_blur),
                            subtitle = stringResource(R.string.reduce_dynamic_blur_subtitle),
                            trailing = {
                                Switch(
                                    checked = reduceDynamicBlur,
                                    onCheckedChange = AppSettings::setReduceDynamicBlur,
                                )
                            },
                            onClick = { AppSettings.setReduceDynamicBlur(!reduceDynamicBlur) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.BlurOn,
                            title = stringResource(R.string.progressive_scroll_edge_blur),
                            subtitle = stringResource(R.string.progressive_scroll_edge_blur_subtitle),
                            trailing = {
                                Switch(
                                    checked = progressiveScrollEdgeBlur,
                                    onCheckedChange = AppSettings::setProgressiveScrollEdgeBlur,
                                )
                            },
                            onClick = { AppSettings.setProgressiveScrollEdgeBlur(!progressiveScrollEdgeBlur) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.liquid_glass),
                            subtitle = stringResource(
                                if (liquidGlassSupported) {
                                    R.string.liquid_glass_subtitle
                                } else {
                                    R.string.liquid_glass_unavailable
                                },
                            ),
                            enabled = liquidGlassSupported,
                            trailing = {
                                Switch(
                                    checked = liquidGlass,
                                    onCheckedChange = AppSettings::setLiquidGlass,
                                    enabled = liquidGlassSupported,
                                )
                            },
                            onClick = { AppSettings.setLiquidGlass(!liquidGlass) },
                        )
                    }

                    SettingsGroup(header = "Now Playing & Lyrics") {
                        if (fullBleedArtworkAvailable(windowWidth)) {
                            SettingsRow(
                                icon = Icons.Rounded.Fullscreen,
                                title = stringResource(R.string.full_screen_cover_art),
                                subtitle = stringResource(R.string.full_screen_cover_art_subtitle),
                                trailing = {
                                    Switch(
                                        checked = fullBleedArtwork,
                                        onCheckedChange = AppSettings::setFullBleedArtwork,
                                    )
                                },
                                onClick = { AppSettings.setFullBleedArtwork(!fullBleedArtwork) },
                            )
                            RowDivider()
                        }
                        SettingsRow(
                            icon = Icons.Rounded.Gradient,
                            title = stringResource(R.string.legacy_mesh_gradient),
                            subtitle = stringResource(R.string.legacy_mesh_gradient_subtitle),
                            trailing = {
                                Switch(
                                    checked = legacyMeshGradient,
                                    onCheckedChange = AppSettings::setLegacyMeshGradient,
                                )
                            },
                            onClick = { AppSettings.setLegacyMeshGradient(!legacyMeshGradient) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Animation,
                            title = stringResource(R.string.animated_cover_art),
                            subtitle = stringResource(R.string.animated_cover_art_subtitle),
                            trailing = {
                                Switch(
                                    checked = animatedCanvas,
                                    onCheckedChange = AppSettings::setAnimatedCanvas,
                                )
                            },
                            onClick = { AppSettings.setAnimatedCanvas(!animatedCanvas) },
                        )
                        if (animatedCanvas) {
                            SettingsSubRow(
                                title = stringResource(R.string.animated_cover_cellular),
                                checked = canvasOverCellular,
                                onCheckedChange = AppSettings::setCanvasOverCellular,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onSpotifyCanvasAuth)
                                    .padding(start = ROW_INSET, end = ROW_INSET, top = 4.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.integrate_spotify_canvas),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Chevron()
                            }
                        }
                        RowDivider()
                        SettingsRow(
                            icon = Icons.AutoMirrored.Rounded.Notes,
                            title = stringResource(R.string.synced_lyrics),
                            subtitle = stringResource(R.string.synced_lyrics_subtitle),
                            trailing = {
                                Switch(
                                    checked = syncedLyrics,
                                    onCheckedChange = AppSettings::setSyncedLyrics,
                                )
                            },
                            onClick = { AppSettings.setSyncedLyrics(!syncedLyrics) },
                        )
                        if (syncedLyrics) {
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.BlurOn,
                                title = stringResource(R.string.blur_unfocused_lyrics),
                                subtitle = stringResource(R.string.blur_unfocused_lyrics_subtitle),
                                trailing = {
                                    Switch(
                                        checked = lyricsBlur,
                                        onCheckedChange = AppSettings::setLyricsBlur,
                                    )
                                },
                                onClick = { AppSettings.setLyricsBlur(!lyricsBlur) },
                            )
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.Language,
                                title = stringResource(R.string.lyrics_sources),
                                subtitle = lyricsSources
                                    .sortedBy { it.ordinal }
                                    .joinToString(", ") { it.label }
                                    .ifEmpty { stringResource(R.string.no_lyrics_sources_enabled) },
                                trailing = { Chevron() },
                                onClick = onLyricsSources,
                            )
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.Translate,
                                title = stringResource(R.string.translation_language),
                                subtitle = if (translationLanguage.isBlank()) {
                                    stringResource(R.string.translation_language_subtitle)
                                } else {
                                    translationLanguageName(translationLanguage, locale)
                                },
                                trailing = { Chevron() },
                                onClick = onTranslationLanguage,
                            )
                        }
                    }
                }

                SettingsSection.LIBRARY_STORAGE -> {
                    SettingsGroup(header = stringResource(R.string.downloads), topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.Download,
                            title = stringResource(R.string.download_quality),
                            subtitle = stringResource(R.string.download_quality_subtitle, downloadQuality.perTrack),
                            value = downloadQuality.localizedLabel(),
                            onClick = { pickingDownloadQuality = true },
                        )
                        SettingsSubRow(
                            title = stringResource(R.string.download_wifi_only),
                            checked = wifiOnlyDownloads,
                            onCheckedChange = AppSettings::setWifiOnlyDownloads,
                            badge = stringResource(R.string.blocking).takeIf { wifiOnlyDownloads && metered == true },
                        )
                        SettingsSubRow(
                            title = stringResource(R.string.export_compatible_downloads),
                            checked = exportDownloads,
                            onCheckedChange = AppSettings::setExportDownloads,
                            subtitle = LocalMediaRepository.selectedFolderLabel(exportDownloadsFolderUri)
                                ?.takeIf { exportDownloads }
                                ?: "Music/NevTune+".takeIf { exportDownloads },
                        )
                        if (exportDownloads) {
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.Folder,
                                title = stringResource(R.string.downloads_export_folder),
                                subtitle = LocalMediaRepository.selectedFolderLabel(exportDownloadsFolderUri)
                                    ?: stringResource(R.string.downloads_export_folder_default),
                                onClick = { exportDownloadsFolderPicker.launch(null) },
                            )
                            if (exportDownloadsFolderUri.isNotBlank()) {
                                RowDivider()
                                SettingsRow(
                                    icon = Icons.Rounded.Refresh,
                                    title = stringResource(R.string.downloads_export_folder_reset),
                                    subtitle = stringResource(R.string.downloads_export_folder_reset_subtitle),
                                    onClick = { AppSettings.setExportDownloadsFolderUri("") },
                                )
                            }
                        }
                    }

                    SettingsGroup(header = stringResource(R.string.local_music)) {
                        SettingsRow(
                            icon = Icons.Rounded.Folder,
                            title = stringResource(R.string.local_music_folder),
                            subtitle = LocalMediaRepository.selectedFolderLabel(localMusicFolderUri)
                                ?: stringResource(R.string.all_audio_folders),
                            onClick = { localMusicFolderPicker.launch(null) },
                        )
                        if (localMusicFolderUri.isNotBlank()) {
                            RowDivider()
                            SettingsRow(
                                icon = Icons.Rounded.LibraryMusic,
                                title = stringResource(R.string.use_all_audio_folders),
                                subtitle = stringResource(R.string.use_all_audio_folders_subtitle),
                                onClick = { AppSettings.setLocalMusicFolderUri("") },
                            )
                        }
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.FilterAlt,
                            title = stringResource(R.string.hide_explicit_content),
                            subtitle = stringResource(R.string.hide_explicit_content_subtitle),
                            trailing = {
                                Switch(
                                    checked = hideExplicitContent,
                                    onCheckedChange = AppSettings::setHideExplicitContent,
                                )
                            },
                            onClick = { AppSettings.setHideExplicitContent(!hideExplicitContent) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.FilterAlt,
                            title = stringResource(R.string.filter_non_music_audio),
                            subtitle = stringResource(R.string.filter_non_music_audio_subtitle),
                            trailing = {
                                Switch(
                                    checked = filterNonMusicAudio,
                                    onCheckedChange = AppSettings::setFilterNonMusicAudio,
                                )
                            },
                            onClick = { AppSettings.setFilterNonMusicAudio(!filterNonMusicAudio) },
                        )
                    }

                    val cacheUnlimited = cacheLimitBytes == AppSettings.UNLIMITED_CACHE_LIMIT_BYTES
                    val cacheLimitMb = if (cacheUnlimited) {
                        CACHE_UNLIMITED_STOP_MB
                    } else {
                        (cacheLimitBytes / (1024 * 1024)).toInt()
                    }
                    val unlimitedLabel = stringResource(R.string.song_cache_unlimited)
                    val cacheLimitLabel = if (cacheUnlimited) unlimitedLabel else formatCacheSize(cacheLimitMb)
                    SettingsGroup(header = stringResource(R.string.storage)) {
                        SettingsRow(
                            icon = Icons.Rounded.Cached,
                            title = stringResource(R.string.show_cache_folder),
                            subtitle = stringResource(R.string.show_cache_folder_subtitle),
                            trailing = {
                                Switch(
                                    checked = showCacheFolder,
                                    onCheckedChange = AppSettings::setShowCacheFolder,
                                )
                            },
                            onClick = { AppSettings.setShowCacheFolder(!showCacheFolder) },
                        )
                        RowDivider()
                        SliderRow(
                            icon = Icons.Rounded.Storage,
                            title = stringResource(R.string.song_cache_limit),
                            subtitle = when {
                                cacheUnlimited -> stringResource(R.string.song_cache_unlimited_subtitle)
                                cacheLimitMb > CACHE_WARNING_MB ->
                                    stringResource(R.string.song_cache_large_subtitle, cacheLimitLabel)
                                else -> stringResource(R.string.song_cache_limit_subtitle)
                            },
                            value = cacheLimitLabel,
                            sliderValue = cacheLimitMb.toFloat(),
                            onSliderValue = {
                                AppSettings.setAudioCacheLimitBytes(it.roundToInt().toLong() * 1024 * 1024)
                            },
                            valueRange = (AppSettings.DEFAULT_CACHE_LIMIT_BYTES / (1024 * 1024)).toFloat()..
                                CACHE_UNLIMITED_STOP_MB.toFloat(),
                            steps = 19,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = stringResource(R.string.clear_song_cache),
                            subtitle = stringResource(R.string.clear_song_cache_subtitle),
                            onClick = { confirmClearSongCache = true },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = stringResource(R.string.clear_image_cache),
                            subtitle = stringResource(R.string.clear_image_cache_subtitle),
                            onClick = {
                                val loader = SingletonImageLoader.get(context)
                                loader.memoryCache?.clear()
                                loader.diskCache?.clear()
                                Toast.makeText(context, imageCacheClearedMessage, Toast.LENGTH_SHORT).show()
                            },
                        )
                    }
                }

                SettingsSection.ABOUT -> {
                    SettingsGroup(header = "Feedback & Support", topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.BugReport,
                            title = "Report a problem",
                            subtitle = "Tell us what went wrong",
                            onClick = { feedbackRequestType = "Bug report" },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "Request a feature",
                            subtitle = "Suggest something you'd like to see",
                            onClick = { feedbackRequestType = "Feature request" },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Feedback,
                            title = "Contact support",
                            subtitle = "nevanherris@gmail.com",
                            onClick = {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:nevanherris@gmail.com"))
                                runCatching { context.startActivity(intent) }.onFailure {
                                    Toast.makeText(context, "No email app is available", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                    SettingsGroup(header = "About NevTune+") {
                        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(64.dp).clip(RoundedCornerShape(18.dp))) {
                                        Image(
                                            painter = painterResource(R.drawable.ic_launcher_background),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Image(
                                            painter = painterResource(R.drawable.ic_launcher_foreground),
                                            contentDescription = "NevTune+ app logo",
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.fillMaxSize().padding(8.dp),
                                        )
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            "NevTune+",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            "Version $version",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Spacer(Modifier.height(20.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "TEAM",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(
                                        model = "https://github.com/nevanstudio.png",
                                        contentDescription = "NevanStudio's GitHub profile picture",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(38.dp).clip(CircleShape),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("NevanStudio", fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    Text(
                                        "Creator & Developer",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    "Copyright © 2026 NevTune+ Contributors. NevTune+ comes with absolutely no warranty. It is free software, and you are welcome to redistribute it under the terms of the GNU General Public License version 3 or later. NevTune+ is unofficial and is not affiliated with Spotify AB.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                    Text(
                                        "License",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.gnu.org/licenses/gpl-3.0.html")))
                                        },
                                    )
                                    Text(
                                        "Source code",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/nevanstudio/NevTuneplus")))
                                        },
                                    )
                                    Text(
                                        "Developer",
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.clickable {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/nevanstudio")))
                                        },
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = buildAnnotatedString {
                            append("nevtuneplus $version  ")
                            val linkStyles = TextLinkStyles(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline,
                                ),
                            )
                            withLink(LinkAnnotation.Url("https://github.com/nevanstudio/NevTuneplus", linkStyles)) {
                                append("GitHub")
                            }
                            append("  ")
                            withLink(LinkAnnotation.Url("https://github.com/nevanstudio", linkStyles)) {
                                append("Developer")
                            }
                            append("  ")
                            withLink(LinkAnnotation.Url("https://nevtuneplus.vercel.app/", linkStyles)) {
                                append("Website")
                            }
                            append("\n~YouTube Music & Listen Together Backend")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp, bottom = 8.dp),
                    )
                }

                SettingsSection.PERFORMANCE -> {
                    SettingsGroup(header = stringResource(R.string.performance), topSpacing = 12.dp) {
                        val profileLabels = listOf(
                            stringResource(R.string.performance_profile_auto),
                            stringResource(R.string.performance_profile_lite),
                            stringResource(R.string.performance_profile_balanced),
                            stringResource(R.string.performance_profile_high_quality),
                        )
                        val activeTierDescription = when (adaptivePerf.tier) {
                            PerformanceTier.LOW_END -> stringResource(R.string.performance_profile_lite_description)
                            PerformanceTier.MID_RANGE -> stringResource(R.string.performance_profile_balanced_description)
                            PerformanceTier.HIGH_END -> stringResource(R.string.performance_profile_high_description)
                        }
                        val activeProfileSubtitle = if (adaptivePerf.runtimeDowngraded && adaptivePerf.downgradeReason != null) {
                            stringResource(
                                R.string.performance_profile_downgraded_summary,
                                adaptivePerf.tier.label,
                                adaptivePerf.downgradeReason!!,
                                activeTierDescription,
                            )
                        } else {
                            stringResource(
                                R.string.performance_profile_active_summary,
                                adaptivePerf.tier.label,
                                activeTierDescription,
                            )
                        }
                        SettingsRow(
                            icon = NevTunePlusIcons.Performance,
                            title = stringResource(R.string.performance_profile),
                            subtitle = activeProfileSubtitle,
                        )
                        SegmentedControl(
                            options = profileLabels,
                            selectedIndex = PerformanceProfileMode.entries.indexOf(performanceProfileMode).coerceAtLeast(0),
                            onSelect = { index ->
                                val selected = PerformanceProfileMode.entries[index]
                                if (selected == performanceProfileMode) return@SegmentedControl
                                when {
                                    isProfileDemandingForHardware(selected, adaptivePerf.hardwareTier) -> {
                                        pendingDemandingProfile = selected
                                    }
                                    selected == PerformanceProfileMode.HIGH_QUALITY -> {
                                        showPerformanceWarning = true
                                    }
                                    else -> {
                                        AppSettings.setPerformanceProfileMode(selected)
                                    }
                                }
                            },
                            modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 12.dp),
                        )
                        RowDivider()
                        val hardwareSubtitle = buildString {
                            hardwareSnapshot?.let { append(it.summaryLabel()).append(" · ") }
                            append("Recommended: ")
                            append(adaptivePerf.hardwareTier.label)
                            if (adaptivePerf.tier == PerformanceTier.HIGH_END && highPerformanceMode) {
                                append(" · ")
                                append(stringResource(R.string.high_performance_active, selectedPerformanceRefreshRate))
                            }
                        }
                        SettingsRow(
                            icon = Icons.Rounded.Apps,
                            title = stringResource(R.string.performance_hardware_detected),
                            subtitle = hardwareSubtitle,
                        )
                        if (highPerformanceMode) {
                            RowDivider()
                            SettingsRow(
                                icon = NevTunePlusIcons.FrameRate,
                                title = stringResource(R.string.refresh_rate),
                            )
                            SegmentedControl(
                                options = supportedRefreshRates.map { "$it Hz" },
                                selectedIndex = supportedRefreshRates.indexOf(selectedPerformanceRefreshRate),
                                onSelect = { index ->
                                    AppSettings.setPerformanceRefreshRate(supportedRefreshRates[index])
                                },
                                modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 14.dp),
                            )
                        }
                    }
                    if (remember { WatchInstaller.available(context) }) {
                        SettingsGroup(header = "Wearable") {
                            WearOsSettingsRow(onClick = onWearOs)
                        }
                    }
                }

                SettingsSection.DIAGNOSTICS -> {
                    DiagnosticsGroupContent(
                        version = version,
                        stopOnTaskRemoved = stopOnTaskRemoved,
                        highPerformanceMode = highPerformanceMode,
                    )
                }

                SettingsSection.BACKUP -> {
                    SettingsGroup(header = stringResource(R.string.backup), topSpacing = 12.dp) {
                        val backupStatus = remember(context, resources, locale, exportStatus) {
                            val formatter = java.text.DateFormat.getDateTimeInstance(
                                java.text.DateFormat.MEDIUM,
                                java.text.DateFormat.SHORT,
                                locale,
                            )
                            val automaticAt = Backup.lastAutomaticBackupAt(context)
                            val externalAt = Backup.lastExternalBackupAt(context)
                            val automatic = if (automaticAt > 0L) {
                                resources.getString(R.string.nevtune_backup_automatic_last, formatter.format(java.util.Date(automaticAt)))
                            } else {
                                resources.getString(R.string.nevtune_backup_automatic_pending)
                            }
                            val external = if (externalAt > 0L && System.currentTimeMillis() - externalAt in 0..(30L * 24 * 60 * 60 * 1000)) {
                                resources.getString(R.string.nevtune_backup_external_last, formatter.format(java.util.Date(externalAt)))
                            } else {
                                resources.getString(R.string.nevtune_backup_external_due)
                            }
                            "$automatic\n$external"
                        }
                        SettingsRow(
                            icon = Icons.Rounded.FileUpload,
                            title = stringResource(R.string.export_data),
                            subtitle = exportStatus ?: "${stringResource(R.string.nevtune_backup_export_scope)}\n$backupStatus",
                            onClick = { exportPicker.launch(Backup.suggestedName()) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.FileDownload,
                            title = stringResource(R.string.import_data),
                            subtitle = importStatus ?: stringResource(R.string.import_data_subtitle),
                            onClick = { confirmImport = true },
                        )
                    }
                }

                SettingsSection.PRIVACY_DATA -> {
                    SettingsGroup(header = stringResource(R.string.your_data), topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "Clear search history",
                            subtitle = "Remove recent searches saved on this device.",
                            onClick = {
                                SearchHistory.clearAll()
                                Toast.makeText(context, "Search history cleared", Toast.LENGTH_SHORT).show()
                            },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.History,
                            title = "Clear listening history & stats",
                            subtitle = "Remove recently played tracks and all Replay listening statistics.",
                            onClick = { confirmClearListeningData = true },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Person,
                            title = "Replay welcome guide",
                            subtitle = "Review your profile, sign-in, and nevanstudio setup steps.",
                            onClick = onReplayOnboarding,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.BarChart,
                            title = stringResource(R.string.replay),
                            subtitle = stringResource(R.string.replay_subtitle),
                            onClick = onOpenReplay,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.LocalOffer,
                            title = stringResource(R.string.work_out_genres),
                            subtitle = if (replayGenres) {
                                stringResource(R.string.replay_genres_enabled_subtitle)
                            } else {
                                stringResource(R.string.replay_genres_disabled_subtitle)
                            },
                            trailing = {
                                Switch(
                                    checked = replayGenres,
                                    onCheckedChange = AppSettings::setReplayGenres,
                                )
                            },
                            onClick = { AppSettings.setReplayGenres(!replayGenres) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.AutoAwesome,
                            title = stringResource(R.string.time_aware_shelf_setting),
                            subtitle = stringResource(R.string.time_aware_shelf_setting_subtitle),
                            trailing = {
                                Switch(
                                    checked = showTimeAwareShelf,
                                    onCheckedChange = AppSettings::setShowTimeAwareShelf,
                                )
                            },
                            onClick = { AppSettings.setShowTimeAwareShelf(!showTimeAwareShelf) },
                        )
                        RowDivider()
                        val syncSubtitle = when {
                            youtubeSyncConflicts > 0 -> stringResource(R.string.youtube_sync_needs_review, pendingYoutubeSync, youtubeSyncConflicts)
                            pendingYoutubeSync > 0 -> stringResource(R.string.youtube_sync_pending, pendingYoutubeSync)
                            else -> stringResource(R.string.youtube_sync_complete)
                        }
                        SettingsRow(
                            icon = Icons.Rounded.Cloud,
                            title = stringResource(R.string.youtube_sync_status),
                            subtitle = syncSubtitle,
                            onClick = {
                                backupScope.launch {
                                    val auth = com.nevanstudio.nevtuneplus.auth.AuthStore(context)
                                    val session = auth.activeSession
                                    val profileId = auth.activeProfileId ?: session?.activeProfileId
                                    youtubeSyncDetails = if (session == null || profileId == null) {
                                        "Sign in to YouTube Music to view account-specific sync status."
                                    } else {
                                        runCatching {
                                            com.nevanstudio.nevtuneplus.data.local.LocalFirstRepository.initialize(context)
                                            com.nevanstudio.nevtuneplus.data.local.LocalFirstRepository.syncStatusText(
                                                session.accountId,
                                                profileId,
                                            )
                                        }.getOrElse { "Could not load sync status: ${it.message ?: "Unknown error"}" }
                                    }
                                }
                            },
                        )
                    }
                }

                SettingsSection.LANGUAGE -> {
                    SettingsGroup(header = stringResource(R.string.language), topSpacing = 12.dp) {
                        val selectedLanguage = AppCompatDelegate.getApplicationLocales().get(0)?.toLanguageTag()
                            ?: locale.toLanguageTag()
                        SettingsRow(
                            icon = Icons.Rounded.Language,
                            title = stringResource(R.string.app_language),
                            subtitle = stringResource(languageDisplayNameRes(selectedLanguage)),
                            onClick = onAppLanguage,
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.Translate,
                            title = stringResource(R.string.translation_language),
                            subtitle = if (translationLanguage.isBlank()) {
                                stringResource(R.string.translation_language_subtitle)
                            } else {
                                translationLanguageName(translationLanguage, locale)
                            },
                            trailing = { Chevron() },
                            onClick = onTranslationLanguage,
                        )
                    }
                }

                SettingsSection.UPDATES -> {
                    LatestVersionSectionGroup(
                        latestRelease = latestRelease,
                        currentVersion = version,
                        checking = updateCheckInProgress,
                        onCheckForUpdates = onCheckForUpdates,
                        onDownload = onDownloadLatest,
                    )
                }

                SettingsSection.EXPERIMENTAL -> {
                    SettingsGroup(header = "Signature & Playback Experiments", topSpacing = 12.dp) {
                        SettingsRow(
                            icon = Icons.Rounded.Draw,
                            title = stringResource(R.string.artist_signatures),
                            subtitle = stringResource(R.string.artist_signatures_subtitle),
                            trailing = {
                                Switch(
                                    checked = signatureApiEnabled,
                                    onCheckedChange = AppSettings::setSignatureApiEnabled,
                                )
                            },
                            onClick = { AppSettings.setSignatureApiEnabled(!signatureApiEnabled) },
                        )
                        if (signatureApiEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onEditSignatureApi)
                                    .padding(start = ROW_INSET, end = ROW_INSET, top = 4.dp, bottom = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = signatureApiUrl.ifBlank {
                                        stringResource(R.string.artist_signatures_unconfigured)
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Chevron()
                            }
                        }
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.GraphicEq,
                            title = stringResource(R.string.smart_version_alignment),
                            subtitle = stringResource(R.string.smart_version_alignment_subtitle),
                            trailing = {
                                Switch(
                                    checked = smartVersionAlignment,
                                    onCheckedChange = AppSettings::setSmartVersionAlignment,
                                )
                            },
                            onClick = { AppSettings.setSmartVersionAlignment(!smartVersionAlignment) },
                        )
                        RowDivider()
                        SettingsRow(
                            icon = Icons.Rounded.BarChart,
                            title = stringResource(R.string.show_nerd_stats),
                            subtitle = stringResource(R.string.show_nerd_stats_subtitle),
                            trailing = {
                                Switch(
                                    checked = nerdStats,
                                    onCheckedChange = AppSettings::setShowNerdStats,
                                )
                            },
                            onClick = { AppSettings.setShowNerdStats(!nerdStats) },
                        )
                    }
                    SettingsGroup(header = "Task Policies") {
                        SettingsRow(
                            icon = Icons.Rounded.MusicOff,
                            title = stringResource(R.string.stop_music_on_close),
                            subtitle = stringResource(R.string.stop_music_on_close_subtitle),
                            trailing = {
                                Switch(
                                    checked = stopOnTaskRemoved,
                                    onCheckedChange = AppSettings::setStopOnTaskRemoved,
                                )
                            },
                            onClick = { AppSettings.setStopOnTaskRemoved(!stopOnTaskRemoved) },
                        )
                    }
                }
            }
        }
    }

    picking?.let { target ->
        ModalBottomSheet(
            onDismissRequest = { picking = null },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            DetailQualitySheet(
                target = target,
                selected = when (target) {
                    QualityTarget.WIFI -> wifiQuality
                    QualityTarget.CELLULAR -> cellularQuality
                },
                onSelect = { quality ->
                    when (target) {
                        QualityTarget.WIFI -> AppSettings.setAudioQualityWifi(quality)
                        QualityTarget.CELLULAR -> AppSettings.setAudioQualityCellular(quality)
                    }
                    picking = null
                },
            )
        }
    }

    if (showCustomColorSheet) {
        CustomColorsSheet(
            currentSchemeId = customColorScheme,
            onDismiss = { showCustomColorSheet = false },
            onApply = { newSchemeId ->
                AppSettings.setColorSource(ThemeColorSource.CUSTOM)
                AppSettings.setCustomColorScheme(newSchemeId)
                showCustomColorSheet = false
            },
        )
    }

    if (pickingDownloadQuality) {
        ModalBottomSheet(
            onDismissRequest = { pickingDownloadQuality = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            DetailDownloadQualitySheet(
                selected = downloadQuality,
                onSelect = { quality ->
                    AppSettings.setDownloadQuality(quality)
                    pickingDownloadQuality = false
                },
            )
        }
    }

    if (pickingAutomixPerformance) {
        ModalBottomSheet(
            onDismissRequest = { pickingAutomixPerformance = false },
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            DetailAutomixPerformanceSheet(
                selected = automixPerformance,
                onSelect = { mode ->
                    AppSettings.setAutomixPerformanceMode(mode)
                    pickingAutomixPerformance = false
                },
            )
        }
    }

    if (confirmClearSongCache) {
        AlertDialog(
            onDismissRequest = { confirmClearSongCache = false },
            title = { Text(stringResource(R.string.clear_song_cache_title)) },
            text = { Text(stringResource(R.string.clear_song_cache_warning)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearSongCache = false
                    AudioCache.clear {
                        Toast.makeText(context, songCacheClearedMessage, Toast.LENGTH_SHORT).show()
                    }
                }) {
                    Text(stringResource(R.string.clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearSongCache = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (confirmClearListeningData) {
        AlertDialog(
            onDismissRequest = { confirmClearListeningData = false },
            title = { Text("Clear listening history and stats?") },
            text = {
                Text("This permanently removes your recently played list and all listening statistics used by Replay. Your favourites, playlists, downloads and search history will remain unchanged.")
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmClearListeningData = false
                    backupScope.launch {
                        runCatching {
                            LocalLibraryStore.clearHistory()
                            ListeningStats.clearAll()
                        }.onSuccess {
                            Toast.makeText(context, "Listening history and stats cleared", Toast.LENGTH_SHORT).show()
                        }.onFailure {
                            Toast.makeText(
                                context,
                                "Could not clear listening data: ${it.message ?: "Unknown error"}",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                    }
                }) {
                    Text("Clear listening data")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearListeningData = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (confirmImport) {
        AlertDialog(
            onDismissRequest = { confirmImport = false },
            title = { Text(stringResource(R.string.import_backup_title)) },
            text = { Text(stringResource(R.string.import_backup_warning)) },
            confirmButton = {
                TextButton(onClick = {
                    confirmImport = false
                    importPicker.launch(arrayOf("application/json", "text/plain", "*/*"))
                }) {
                    Text(stringResource(R.string.choose_file))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmImport = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    importPreview?.let { preview ->
        AlertDialog(
            onDismissRequest = { importPreview = null; pendingImportUri = null },
            title = { Text(stringResource(R.string.restore_preview_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.restore_preview_body,
                        preview.songs,
                        preview.history,
                        preview.playlists,
                        preview.months,
                        preview.settings,
                        preview.from.ifBlank { "Unknown" },
                        preview.at.ifBlank { "Unknown" },
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val uri = pendingImportUri
                    importPreview = null
                    pendingImportUri = null
                    if (uri != null) {
                        backupScope.launch {
                            importStatus = Backup.importFrom(context, uri).fold(
                                onSuccess = {
                                    String.format(
                                        Locale.getDefault(),
                                        importSucceededFormat,
                                        context.countOfMonths(it.months),
                                        it.from,
                                    )
                                },
                                onFailure = {
                                    String.format(
                                        Locale.getDefault(),
                                        importFailedFormat,
                                        it.message ?: unknownErrorMessage,
                                    )
                                },
                            )
                        }
                    }
                }) { Text(stringResource(R.string.restore_backup)) }
            },
            dismissButton = {
                TextButton(onClick = { importPreview = null; pendingImportUri = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    youtubeSyncDetails?.let { details ->
        AlertDialog(
            onDismissRequest = { youtubeSyncDetails = null },
            title = { Text(stringResource(R.string.youtube_sync_status)) },
            text = { Text(details) },
            confirmButton = {
                TextButton(onClick = { youtubeSyncDetails = null }) {
                    Text(stringResource(R.string.close))
                }
            },
        )
    }

    if (showPerformanceWarning) {
        AlertDialog(
            onDismissRequest = { showPerformanceWarning = false },
            title = { Text(stringResource(R.string.high_performance_before_enabling)) },
            text = { Text(stringResource(R.string.high_performance_battery_warning)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPerformanceWarning = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        val settingsIntent = intent.takeIf {
                            it.resolveActivity(context.packageManager) != null
                        } ?: Intent(Settings.ACTION_SETTINGS)
                        batterySettingsLauncher.launch(settingsIntent)
                    },
                ) {
                    Text(stringResource(R.string.open_battery_settings))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPerformanceWarning = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showPerformanceConfirmation) {
        AlertDialog(
            onDismissRequest = { showPerformanceConfirmation = false },
            title = { Text(stringResource(R.string.enable_high_performance_title)) },
            text = { Text(stringResource(R.string.enable_high_performance_confirmation)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPerformanceConfirmation = false
                        AppSettings.setPerformanceProfileMode(PerformanceProfileMode.HIGH_QUALITY)
                    },
                ) {
                    Text(stringResource(R.string.enable))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPerformanceConfirmation = false }) {
                    Text(stringResource(R.string.not_yet))
                }
            },
        )
    }

    pendingDemandingProfile?.let { demandingMode ->
        val hardwareSummary = hardwareSnapshot?.summaryLabel() ?: adaptivePerf.hardwareTier.label
        AlertDialog(
            onDismissRequest = { pendingDemandingProfile = null },
            title = {
                Text(stringResource(R.string.performance_override_warning_title, demandingMode.label))
            },
            text = {
                Text(
                    stringResource(
                        R.string.performance_override_warning_message,
                        hardwareSummary,
                        adaptivePerf.hardwareTier.label,
                        demandingMode.label,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDemandingProfile = null
                        AppSettings.setPerformanceProfileMode(demandingMode)
                    },
                ) {
                    Text(stringResource(R.string.performance_override_apply, demandingMode.label))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingDemandingProfile = null
                        AppSettings.setPerformanceProfileMode(PerformanceProfileMode.AUTO)
                    },
                ) {
                    Text(stringResource(R.string.performance_keep_recommended, adaptivePerf.hardwareTier.label))
                }
            },
        )
    }

    feedbackRequestType?.let { requestType ->
        val categories = if (requestType == "Bug report") {
            listOf("Playback", "Downloads", "Library", "Account", "Appearance", "Performance", "Other")
        } else {
            listOf("Playback", "Playlists", "Discovery", "Library", "Appearance", "Accessibility", "Other")
        }
        AlertDialog(
            onDismissRequest = {
                feedbackRequestType = null
                feedbackDescription = ""
                feedbackCategory = ""
                feedbackIncludeDiagnostics = false
            },
            title = { Text(if (requestType == "Bug report") "Report a Problem" else "Request a Feature") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        "Your email app will open with the details addressed to NevTune+ support. Review and send the email to submit.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(Modifier.height(12.dp))
                    Box {
                        OutlinedTextField(
                            value = feedbackCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            placeholder = { Text("Choose a category") },
                            trailingIcon = { Icon(Icons.Rounded.ExpandMore, contentDescription = "Choose category") },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Box(
                            Modifier.matchParentSize().clickable { feedbackCategoryMenuExpanded = true },
                        )
                        DropdownMenu(
                            expanded = feedbackCategoryMenuExpanded,
                            onDismissRequest = { feedbackCategoryMenuExpanded = false },
                        ) {
                            categories.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category) },
                                    onClick = {
                                        feedbackCategory = category
                                        feedbackCategoryMenuExpanded = false
                                    },
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = feedbackDescription,
                        onValueChange = { feedbackDescription = it },
                        label = { Text(if (requestType == "Bug report") "What happened?" else "What would you like NevTune+ to do?") },
                        minLines = 4,
                        maxLines = 7,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = feedbackIncludeDiagnostics,
                            onCheckedChange = { feedbackIncludeDiagnostics = it },
                        )
                        Column(Modifier.weight(1f)) {
                            Text("Include diagnostic details", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                "App version, Android version and device model. No personal files or raw logs.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = feedbackCategory.isNotBlank() && feedbackDescription.isNotBlank(),
                    onClick = {
                        val subject = "NevTune+ $requestType - $feedbackCategory"
                        val body = buildString {
                            appendLine("Category: $feedbackCategory")
                            appendLine()
                            appendLine(feedbackDescription.trim())
                            if (feedbackIncludeDiagnostics) {
                                appendLine()
                                appendLine("--- Diagnostic details ---")
                                appendLine("NevTune+ version: $version")
                                appendLine("Android version: ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})")
                                appendLine("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}")
                            }
                        }
                        val emailUri = Uri.parse(
                            "mailto:nevanherris@gmail.com?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}",
                        )
                        val intent = Intent(Intent.ACTION_SENDTO, emailUri)
                        val launchResult = runCatching { context.startActivity(intent) }
                        launchResult.onFailure {
                            Toast.makeText(
                                context,
                                "No email app is available. Install or enable an email app, then try again.",
                                Toast.LENGTH_LONG,
                            ).show()
                        }
                        if (launchResult.isSuccess) {
                            feedbackRequestType = null
                            feedbackDescription = ""
                            feedbackCategory = ""
                            feedbackIncludeDiagnostics = false
                        }
                    },
                ) { Text("Continue to email") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        feedbackRequestType = null
                        feedbackDescription = ""
                        feedbackCategory = ""
                        feedbackIncludeDiagnostics = false
                    },
                ) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@Composable
private fun DiagnosticsGroupContent(
    version: String,
    stopOnTaskRemoved: Boolean,
    highPerformanceMode: Boolean,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val lastCrash by CrashReporter.lastCrashState.collectAsStateWithLifecycle()
    val lowMemoryLevel by CrashReporter.lastLowMemoryLevel.collectAsStateWithLifecycle()
    var batteryIgnored by remember { mutableStateOf(CrashReporter.isBatteryOptimizationIgnored(context)) }

    SettingsGroup(header = "Diagnostics & Crash Logs", topSpacing = 12.dp) {
        val isHealthy = lastCrash == null
        val statusColor = if (isHealthy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = statusColor.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ROW_INSET, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isHealthy) Icons.Rounded.Check else Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = if (isHealthy) "System Status: Healthy" else "Crash Log Detected",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (isHealthy) {
                            "No unhandled crashes or silent stops recorded. NevTune+ background audio services are operating cleanly."
                        } else {
                            "A fatal exception was caught. Review the log details below or share them to report this issue."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 16.sp,
                    )
                }
            }
        }
        RowDivider()
        SettingsRow(
            icon = Icons.Rounded.Shield,
            title = "Battery Optimization",
            subtitle = if (batteryIgnored) {
                "Unrestricted · Protected from silent Android background kills"
            } else {
                "Restricted · Android or OEM battery savers may silently stop playback when locked"
            },
            badge = if (batteryIgnored) "Protected" else "Restricted",
            onClick = {
                CrashReporter.requestIgnoreBatteryOptimization(context)
                batteryIgnored = CrashReporter.isBatteryOptimizationIgnored(context)
            },
        )
        RowDivider()
        SettingsRow(
            icon = Icons.Rounded.Apps,
            title = "Stop on Task Removed",
            subtitle = "When enabled, swiping NevTune+ away from the Recent Apps screen immediately stops playback.",
            trailing = {
                Switch(
                    checked = stopOnTaskRemoved,
                    onCheckedChange = AppSettings::setStopOnTaskRemoved,
                )
            },
            onClick = { AppSettings.setStopOnTaskRemoved(!stopOnTaskRemoved) },
        )
        RowDivider()
        SettingsRow(
            icon = Icons.Rounded.BarChart,
            title = "High-Performance CPU Lock",
            subtitle = "Prevents deep CPU sleep during high-bitrate playback to eliminate buffer under-runs.",
            trailing = {
                Switch(
                    checked = highPerformanceMode,
                    onCheckedChange = AppSettings::setHighPerformanceMode,
                )
            },
            onClick = { AppSettings.setHighPerformanceMode(!highPerformanceMode) },
        )
        if (lowMemoryLevel != null) {
            RowDivider()
            SettingsRow(
                icon = Icons.Rounded.Storage,
                title = "System Low Memory Alert",
                subtitle = "Android sent a memory pressure warning (trim level: $lowMemoryLevel). Image caches were cleared to prevent OOM kills.",
            )
        }
        if (lastCrash != null) {
            RowDivider()
            Column(modifier = Modifier.padding(horizontal = ROW_INSET, vertical = 8.dp)) {
                Text(
                    text = "LAST RECORDED CRASH LOG",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    Text(
                        text = lastCrash!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(lastCrash!!))
                            Toast.makeText(context, "Crash log copied to clipboard", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Copy Log", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "NevTune+ Crash Report (v$version)")
                                putExtra(Intent.EXTRA_TEXT, lastCrash!!)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Crash Report"))
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Share", style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = {
                            CrashReporter.clearCrashLog()
                            Toast.makeText(context, "Crash log cleared", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Clear", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        RowDivider()
        SettingsRow(
            icon = Icons.Rounded.BugReport,
            title = "Copy Full Diagnostic Report",
            subtitle = "Copies hardware specs, Android OS version, RAM allocation, and app telemetry to clipboard for bug reporting.",
            onClick = {
                val report = CrashReporter.getFullDiagnosticReport(context)
                clipboard.setText(AnnotatedString(report))
                Toast.makeText(context, "Full diagnostic report copied to clipboard", Toast.LENGTH_SHORT).show()
            },
        )
        if (com.nevanstudio.nevtuneplus.BuildConfig.DEBUG) {
            RowDivider()
            SettingsRow(
                icon = Icons.Rounded.BugReport,
                title = "Trigger Test Crash (Debug Only)",
                subtitle = "Crashes the app now so you can verify auto-reporting on the next launch. Not shown in release builds.",
                onClick = {
                    throw RuntimeException("NevTune+ debug test crash")
                },
            )
        }
    }
}

private fun Context.countOfMonths(months: Int): String = if (months == 0) {
    getString(R.string.no_listening_history)
} else {
    resources.getQuantityString(R.plurals.listening_month_count, months, months)
}

private enum class QualityTarget(val icon: ImageVector) {
    WIFI(Icons.Rounded.Wifi),
    CELLULAR(Icons.Rounded.SignalCellularAlt),
}

@Composable
private fun QualityTarget.localizedTitle(): String = stringResource(
    if (this == QualityTarget.WIFI) R.string.wifi else R.string.mobile_data,
)

@Composable
private fun AudioQuality.localizedLabel(): String = stringResource(
    when (this) {
        AudioQuality.LOW -> R.string.low
        AudioQuality.MEDIUM -> R.string.medium
        AudioQuality.HIGH -> R.string.high
        AudioQuality.LOSSLESS -> R.string.lossless
    },
)

@Composable
private fun DownloadQuality.localizedLabel(): String = stringResource(
    when (this) {
        DownloadQuality.STANDARD -> R.string.standard
        DownloadQuality.HIGH -> R.string.high
        DownloadQuality.LOSSLESS -> R.string.lossless
    },
)

@Composable
private fun ThemeMode.localizedLabel(): String = stringResource(
    when (this) {
        ThemeMode.SYSTEM -> R.string.system
        ThemeMode.LIGHT -> R.string.light
        ThemeMode.DARK -> R.string.dark
    },
)

@Composable
private fun AutomixPerformanceMode.localizedLabel(): String = stringResource(
    when (this) {
        AutomixPerformanceMode.EFFICIENT -> R.string.automix_mode_efficient
        AutomixPerformanceMode.BALANCED -> R.string.automix_mode_balanced
        AutomixPerformanceMode.PERFORMANCE -> R.string.automix_mode_performance
    },
)

private const val CACHE_WARNING_MB = 2048
private const val CACHE_UNLIMITED_STOP_MB = 10 * 1024 + 512

private fun formatCacheSize(mb: Int): String {
    if (mb < 1024) return "$mb MB"
    val gb = mb / 1024f
    return if (gb == gb.toInt().toFloat()) "${gb.toInt()} GB" else "%.1f GB".format(Locale.ROOT, gb)
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 MB"
    val mb = bytes / (1024f * 1024f)
    if (mb < 1f) return "${(bytes / 1024L).coerceAtLeast(1L)} KB"
    if (mb < 1024f) return "%.1f MB".format(Locale.ROOT, mb)
    return "%.2f GB".format(Locale.ROOT, mb / 1024f)
}

@Composable
private fun DetailQualitySheet(
    target: QualityTarget,
    selected: AudioQuality,
    onSelect: (AudioQuality) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val locale = LocalLocale.current.platformLocale
    Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = target.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.audio_quality),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(
                        R.string.audio_quality_connection,
                        target.localizedTitle().lowercase(locale),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        AudioQuality.entries.reversed().forEach { quality ->
            val chosen = quality == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(quality)
                    }
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = quality.localizedLabel(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.quality_hourly, quality.detail, quality.hourly),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (chosen) {
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.audify_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailAutomixPerformanceSheet(
    selected: AutomixPerformanceMode,
    onSelect: (AutomixPerformanceMode) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.automix_performance),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.automix_performance_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        AutomixPerformanceMode.entries.forEach { mode ->
            val chosen = mode == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(mode)
                    }
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = mode.localizedLabel(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(
                            when (mode) {
                                AutomixPerformanceMode.EFFICIENT -> R.string.automix_mode_efficient_subtitle
                                AutomixPerformanceMode.BALANCED -> R.string.automix_mode_balanced_subtitle
                                AutomixPerformanceMode.PERFORMANCE -> R.string.automix_mode_performance_subtitle
                            },
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (chosen) {
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.audify_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailDownloadQualitySheet(
    selected: DownloadQuality,
    onSelect: (DownloadQuality) -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Column(Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
        Row(
            modifier = Modifier.padding(start = 22.dp, end = 22.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = stringResource(R.string.download_quality),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = stringResource(R.string.download_quality_dialog_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outline)
        DownloadQuality.entries.reversed().forEach { quality ->
            val chosen = quality == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(quality)
                    }
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = quality.localizedLabel(),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = stringResource(R.string.quality_per_track, quality.detail, quality.perTrack),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (chosen) {
                    Spacer(Modifier.width(12.dp))
                    Icon(
                        Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.audify_selected),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestVersionSectionGroup(
    latestRelease: AppUpdateChecker.LatestReleaseInfo?,
    currentVersion: String,
    checking: Boolean,
    onCheckForUpdates: () -> Unit,
    onDownload: () -> Unit,
) {
    val status = when {
        latestRelease == null && checking -> stringResource(R.string.latest_version_checking)
        latestRelease == null -> stringResource(R.string.latest_version_unavailable)
        !latestRelease.updateAvailable -> stringResource(R.string.latest_version_current)
        else -> {
            val distance = patchVersionsBehind(currentVersion, latestRelease.version)
            if (distance != null) {
                pluralStringResource(R.plurals.latest_version_behind, distance, distance)
            } else {
                stringResource(R.string.latest_version_update_available)
            }
        }
    }

    SettingsGroup(header = stringResource(R.string.latest_version), topSpacing = 12.dp) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = status,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Button(
                onClick = if (latestRelease?.updateAvailable == true) onDownload else onCheckForUpdates,
                enabled = !checking,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(
                        if (latestRelease?.updateAvailable == true) R.string.download_latest_version
                        else R.string.check_for_updates,
                    ),
                )
            }
            if (latestRelease != null) {
                Text(
                    text = stringResource(R.string.latest_version_number, latestRelease.version),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (!latestRelease.notes.isNullOrBlank()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = stringResource(R.string.whats_new),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                        RichText(style = RichTextStyle.Default) {
                            Markdown(latestRelease.notes)
                        }
                    }
                }
            }
        }
    }
}

private fun patchVersionsBehind(current: String, latest: String): Int? {
    val currentParts = current.substringBefore('-').split('.').map { it.toIntOrNull() ?: return null }
    val latestParts = latest.substringBefore('-').split('.').map { it.toIntOrNull() ?: return null }
    if (currentParts.size < 3 || latestParts.size < 3) return null
    if (currentParts[0] != latestParts[0] || currentParts[1] != latestParts[1]) return null
    return (latestParts[2] - currentParts[2]).takeIf { it > 0 }
}
