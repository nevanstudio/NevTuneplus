// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.YtMusicRepository
import com.nevanstudio.nevtuneplus.data.canvas.CanvasArtwork
import com.nevanstudio.nevtuneplus.data.matchesSearch
import com.nevanstudio.nevtuneplus.data.model.BrowseType
import com.nevanstudio.nevtuneplus.data.model.CARD_ART_PX
import com.nevanstudio.nevtuneplus.data.model.DetailPage
import com.nevanstudio.nevtuneplus.data.model.HEADER_ART_PX
import com.nevanstudio.nevtuneplus.data.model.LikeStatus
import com.nevanstudio.nevtuneplus.data.model.ROW_ART_PX
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.model.UiState
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import com.nevanstudio.nevtuneplus.data.model.durationMillis
import com.nevanstudio.nevtuneplus.data.model.playingRowMatcher
import com.nevanstudio.nevtuneplus.data.model.stableShelfComposeKeys
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.stats.ArtistFacts
import com.nevanstudio.nevtuneplus.download.DownloadState
import com.nevanstudio.nevtuneplus.download.Downloads
import com.nevanstudio.nevtuneplus.ui.animation.sharedArtworkModifier
import com.nevanstudio.nevtuneplus.ui.components.MessageState
import com.nevanstudio.nevtuneplus.ui.components.optimizedHazeEffect
import com.nevanstudio.nevtuneplus.ui.haptics.Haptic
import com.nevanstudio.nevtuneplus.ui.haptics.rememberHaptics
import com.nevanstudio.nevtuneplus.ui.player.CanvasArtworkPlayer
import com.nevanstudio.nevtuneplus.ui.theme.ArtworkPalette
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private enum class ReleaseWidthClass { COMPACT, MEDIUM, EXPANDED }

private enum class ReleaseSortMode { ORDER, TITLE, DURATION }

enum class ReleaseDownloadStatus { IDLE, DOWNLOADING, DOWNLOADED }

private data class ReleaseToast(val id: Int, val message: String)

private data class ReleaseThemeTokens(
    val isDark: Boolean,
    val background: Color,
    val onBackground: Color,
    val secondary: Color,
    val quiet: Color,
    val accent: Color,
    val onAccent: Color,
    val accentTint: Color,
    val glassFill: Color,
    val glassStrongFill: Color,
    val glassBorder: Color,
    val stickyFill: Color,
    val sheetFill: Color,
    val toastFill: Color,
    val rowActiveFill: Color,
    val rowHoverFill: Color,
    val explicitBg: Color,
    val scrim: Color,
    val coverTint: Color,
)

@Composable
private fun rememberReleaseTokens(palette: ArtworkPalette): ReleaseThemeTokens {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    return remember(scheme, isDark, palette) {
        val ink = scheme.onBackground
        val accent = scheme.primary
        ReleaseThemeTokens(
            isDark = isDark,
            background = scheme.background,
            onBackground = ink,
            secondary = scheme.onSurfaceVariant,
            quiet = scheme.onSurfaceVariant.copy(alpha = 0.72f),
            accent = accent,
            onAccent = scheme.onPrimary,
            accentTint = accent.copy(alpha = 0.24f),
            glassFill = if (isDark) Color.White.copy(alpha = 0.08f) else ink.copy(alpha = 0.06f),
            glassStrongFill = if (isDark) Color.White.copy(alpha = 0.12f) else ink.copy(alpha = 0.09f),
            glassBorder = if (isDark) Color.White.copy(alpha = 0.14f) else ink.copy(alpha = 0.12f),
            stickyFill = scheme.surfaceContainer.copy(alpha = if (isDark) 0.68f else 0.84f),
            sheetFill = scheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.90f else 0.95f),
            toastFill = scheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.78f else 0.92f),
            rowActiveFill = if (isDark) Color.White.copy(alpha = 0.08f) else ink.copy(alpha = 0.06f),
            rowHoverFill = if (isDark) Color.White.copy(alpha = 0.05f) else ink.copy(alpha = 0.04f),
            explicitBg = if (isDark) Color.White.copy(alpha = 0.22f) else ink.copy(alpha = 0.18f),
            scrim = scheme.scrim.copy(alpha = 0.55f),
            coverTint = palette.background,
        )
    }
}

private val RELEASE_RADIUS_CARD = 26.dp
private val RELEASE_RADIUS_COVER_SIDE = 26.dp
private val RELEASE_RADIUS_CAROUSEL_COVER = 18.dp
private val RELEASE_RADIUS_PLAYLIST_COVER = 12.dp
private val RELEASE_RADIUS_ROW = 18.dp
private val RELEASE_RADIUS_PILL = 24.dp
private val RELEASE_RADIUS_STICKY = 26.dp
private val RELEASE_RADIUS_SHEET = 28.dp
private val RELEASE_RADIUS_TOAST = 20.dp

private val RELEASE_ACTION_HEIGHT = 48.dp
private val RELEASE_ACTION_GAP = 10.dp
private val RELEASE_CAROUSEL_CARD_BASE = 140.dp
private val RELEASE_CAROUSEL_GAP = 14.dp
private val RELEASE_GRID_GAP = 16.dp
private val RELEASE_CAROUSEL_FADE_WIDTH = 24.dp
private val RELEASE_SECTION_GAP = 36.dp
private val RELEASE_MEDIUM_MAX_WIDTH = 680.dp
private val RELEASE_EXPANDED_MAX_WIDTH = 1200.dp
private val RELEASE_LEFT_PANE_WIDTH = 380.dp

private val RELEASE_EASE_OUT = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private const val RELEASE_STICKY_MS = 300
private const val RELEASE_TOAST_MS = 220
private const val RELEASE_TOAST_HOLD_MS = 1800L
private const val PLAYLIST_INITIAL_PAGE_SIZE = 20

@Composable
private fun Modifier.releaseGlass(
    shape: Shape,
    fill: Color,
    border: Color,
    hazeState: HazeState?,
    blurEnabled: Boolean,
    blurRadius: Dp = 26.dp,
): Modifier {
    val canBlur = blurEnabled && hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val base = clip(shape).let { mod ->
        if (canBlur) {
            mod.optimizedHazeEffect(
                state = hazeState,
                style = HazeBlurStyle {
                    backgroundColor(Color.Transparent)
                    colorEffects(listOf(HazeColorEffect.tint(fill)))
                    this.blurRadius(blurRadius)
                    noiseFactor(0f)
                    fallbackColorEffect(HazeColorEffect.tint(fill))
                },
                performanceMode = HazePerformanceMode.Performance,
            )
        } else {
            mod.background(fill, shape)
        }
    }
    return base.border(1.dp, border, shape)
}

@Composable
private fun Modifier.releasePressScale(
    pressed: Boolean,
    targetScale: Float,
    reduceMotion: Boolean,
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) targetScale else 1f,
        animationSpec = tween(if (reduceMotion) 10 else 120, easing = RELEASE_EASE_OUT),
        label = "release_press_scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ReleaseScreen(
    page: DetailPage,
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    palette: ArtworkPalette,
    canvas: CanvasArtwork?,
    listState: LazyListState,
    contentPadding: PaddingValues,
    likeStatuses: Map<String, LikeStatus>,
    downloadStatus: ReleaseDownloadStatus,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onToggleLibrary: (() -> Unit)?,
    onGuestSaveClick: (() -> Unit)?,
    onDownloadRelease: (List<Song>) -> Unit,
    onRemoveDownload: () -> Unit,
    onAddToQueue: (Song) -> Unit,
    onPlayNext: (Song) -> Unit,
    onAddSongsToQueue: (List<Song>) -> Unit,
    onToggleLikeSong: (Song) -> Unit,
    onAddToPlaylist: (Song) -> Unit,
    onStartRadio: (Song) -> Unit,
    onArtistClick: (String, String) -> Unit,
    onShareSong: (Song) -> Unit,
    onShareRelease: () -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onSectionItemLongPress: ((ShelfItem) -> Unit)?,
    onSongSwipe: (Song) -> Unit = {},
    onRefresh: () -> Unit = onRetry,
    onRetryTrackDownload: (Song) -> Unit = {},
    onCancelTrackDownload: (Song) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isPlaylist = page.type == BrowseType.PLAYLIST
    val tokens = rememberReleaseTokens(palette)
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()

    val reduceMotion by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val blurEnabled = !reduceBlur
    val savedDownloads by Downloads.saved.collectAsStateWithLifecycle()
    val activeDownloads by Downloads.active.collectAsStateWithLifecycle()

    // Local UI state
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(page.songs) {
        if (page.songs !is UiState.Loading) isRefreshing = false
    }
    var selectedIds by remember(page.browseId) { mutableStateOf<Set<String>>(emptySet()) }
    val selectionMode = selectedIds.isNotEmpty()
    BackHandler(enabled = selectionMode) { selectedIds = emptySet() }

    var searchOpen by rememberSaveable(page.browseId) { mutableStateOf(false) }
    var query by rememberSaveable(page.browseId) { mutableStateOf("") }
    var sortMode by rememberSaveable(page.browseId) { mutableStateOf(ReleaseSortMode.ORDER) }
    var shuffleActive by rememberSaveable(page.browseId) { mutableStateOf(false) }
    var visibleCount by rememberSaveable(page.browseId) { mutableIntStateOf(PLAYLIST_INITIAL_PAGE_SIZE) }
    var focusSearch by remember(page.browseId) { mutableStateOf(false) }
    var focusedTrackIdx by remember(page.browseId) { mutableIntStateOf(-1) }

    var menuSong by remember { mutableStateOf<Song?>(null) }
    var popoverSongId by remember { mutableStateOf<String?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }

    var toast by remember { mutableStateOf<ReleaseToast?>(null) }
    var toastSeq by remember { mutableIntStateOf(0) }
    fun showToast(msg: String) {
        toast = ReleaseToast(++toastSeq, msg)
    }
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(RELEASE_TOAST_HOLD_MS)
            toast = null
        }
    }

    // Track original indices so album track numbers stay accurate under filter/sort
    val originalNumberById = remember(songs) {
        songs.withIndex().associate { (idx, s) -> s.videoId to ((s.trackNumber ?: (idx + 1))) }
    }

    val filteredSorted = remember(songs, query, sortMode) {
        val filtered = if (query.isBlank()) songs else songs.filter { it.matchesSearch(query) }
        when (sortMode) {
            ReleaseSortMode.ORDER -> filtered
            ReleaseSortMode.TITLE -> filtered.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title })
            ReleaseSortMode.DURATION -> filtered.sortedByDescending { it.durationMillis() }
        }
    }

    val shownTracks = remember(filteredSorted, isPlaylist, visibleCount, query) {
        if (isPlaylist && query.isBlank()) filteredSorted.take(visibleCount) else filteredSorted
    }
    val hasMoreTracks = isPlaylist && query.isBlank() && filteredSorted.size > shownTracks.size

    // Header metadata parsed ONLY from real page data
    val headerInfo = remember(page.subtitle, page.type, songs, isPlaylist) {
        parseReleaseHeaderInfo(page, songs, isPlaylist)
    }
    val primaryArtistId = remember(songs) { songs.firstOrNull { !it.artistId.isNullOrBlank() }?.artistId }
    val factsRevision by ArtistFacts.revision.collectAsStateWithLifecycle()
    LaunchedEffect(headerInfo.primaryArtistName) {
        if (headerInfo.primaryArtistName.isNotBlank() && !isPlaylist) {
            ArtistFacts.noticed(headerInfo.primaryArtistName)
        }
    }
    val artistAvatarUrl = remember(headerInfo.primaryArtistName, factsRevision) {
        if (!isPlaylist && headerInfo.primaryArtistName.isNotBlank()) {
            ArtistFacts.imageFor(headerInfo.primaryArtistName)
        } else null
    }

    // Real "More by <artist>" items (only if page.sections empty on Album)
    var fetchedArtistReleases by remember(page.browseId, primaryArtistId) { mutableStateOf<List<ShelfItem>>(emptyList()) }
    LaunchedEffect(page.browseId, primaryArtistId, isPlaylist, page.sections.size) {
        if (!isPlaylist && page.sections.isEmpty() && !primaryArtistId.isNullOrBlank()) {
            val artist = YtMusicRepository.artistPage(primaryArtistId).getOrNull()
            if (artist != null) {
                val others = artist.sections
                    .flatMap { it.items }
                    .filter { it.browseId?.startsWith("MPRE") == true && it.browseId != page.browseId }
                    .distinctBy { it.browseId }
                    .take(10)
                fetchedArtistReleases = others
            }
        }
    }

    val relatedItems = remember(page.sections, fetchedArtistReleases) {
        val fromSections = page.sections.flatMap { it.items }.filter { it.browseId != null && it.browseId != page.browseId }
        if (fromSections.isNotEmpty()) fromSections.distinctBy { it.browseId }.take(12) else fetchedArtistReleases
    }
    val relatedTitle = if (isPlaylist) {
        stringResource(R.string.release_you_might_like)
    } else {
        stringResource(R.string.release_more_by, headerInfo.primaryArtistName.ifBlank { page.title })
    }

    val isCurrentRow = remember(filteredSorted, currentSong) { playingRowMatcher(filteredSorted, currentSong) }
    val isReleaseCurrent = remember(songs, currentSong) {
        currentSong != null && songs.any { it.videoId == currentSong.videoId || (it.title == currentSong.title && it.artist == currentSong.artist) }
    }
    val isReleasePlaying = isReleaseCurrent && isPlaying
    val isSaved = page.library?.saved == true

    // Toast strings
    val addedLibMsg = stringResource(R.string.artist_added_to_library_toast)
    val removedLibMsg = stringResource(R.string.artist_removed_from_library_toast)
    val dlStartedMsg = stringResource(R.string.release_download_started)
    val dlRemovedMsg = stringResource(R.string.release_download_removed)
    val shufflingMsg = stringResource(if (isPlaylist) R.string.release_shuffling_playlist else R.string.release_shuffling_album)
    val addedQueueMsg = stringResource(R.string.add_to_queue)
    val playNextMsg = stringResource(R.string.play_next)
    val likedMsg = stringResource(R.string.release_liked_song)
    val linkCopiedMsg = stringResource(R.string.artist_link_copied_toast)

    val handlePlayToggle: () -> Unit = {
        haptics.play(if (isReleasePlaying) Haptic.Pause else Haptic.Resume)
        when {
            isReleaseCurrent -> onTogglePlayPause()
            filteredSorted.isNotEmpty() -> onSongClick(filteredSorted, 0)
        }
    }

    val handleShuffle: () -> Unit = {
        if (filteredSorted.isNotEmpty()) {
            shuffleActive = true
            haptics.play(Haptic.ToggleOn)
            showToast(shufflingMsg)
            onShuffle(filteredSorted)
        }
    }

    val handleDownloadClick: () -> Unit = {
        when (downloadStatus) {
            ReleaseDownloadStatus.DOWNLOADING -> Unit
            ReleaseDownloadStatus.DOWNLOADED -> {
                haptics.play(Haptic.ToggleOff)
                onRemoveDownload()
                showToast(dlRemovedMsg)
            }
            ReleaseDownloadStatus.IDLE -> if (songs.isNotEmpty()) {
                haptics.play(Haptic.Tap)
                onDownloadRelease(songs)
                showToast(dlStartedMsg)
            }
        }
    }

    val handleToggleSave: () -> Unit = {
        if (onToggleLibrary != null && page.library != null) {
            val next = !isSaved
            haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
            onToggleLibrary()
            showToast(if (next) addedLibMsg else removedLibMsg)
        } else {
            haptics.play(Haptic.Tap)
            onGuestSaveClick?.invoke()
        }
    }

    val handleOpenArtist: () -> Unit = {
        if (!primaryArtistId.isNullOrBlank()) {
            haptics.play(Haptic.Tap)
            onArtistClick(primaryArtistId, headerInfo.primaryArtistName.ifBlank { page.title })
        }
    }

    val orderLabel = stringResource(if (isPlaylist) R.string.release_playlist_order else R.string.release_track_order)
    val sortLabel = when (sortMode) {
        ReleaseSortMode.ORDER -> orderLabel
        ReleaseSortMode.TITLE -> stringResource(R.string.release_sort_title)
        ReleaseSortMode.DURATION -> stringResource(R.string.release_sort_duration)
    }

    val coverUrl = page.thumbnailUrl.artworkAt(HEADER_ART_PX)
    val safeTop = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
    val safeStart = WindowInsets.displayCutout.asPaddingValues().calculateLeftPadding(LayoutDirection.Ltr)
    val safeEnd = WindowInsets.displayCutout.asPaddingValues().calculateRightPadding(LayoutDirection.Ltr)
    val density = LocalDensity.current

    val backgroundHaze = remember { HazeState() }
    val scrollHaze = remember { HazeState() }

    // Total real duration formatted ("1h 8m" / "42 min")
    val totalDuration = remember(songs) { formatTotalDuration(songs) }
    val countLabel = if (songs.isNotEmpty()) pluralStringResource(R.plurals.track_count_plural, songs.size, songs.size) else null
    val metaLine = remember(headerInfo, countLabel, totalDuration) {
        listOfNotNull(headerInfo.kindLabel, headerInfo.year, countLabel, totalDuration)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
    }
    val footerText = when {
        isPlaylist && hasMoreTracks -> stringResource(R.string.release_showing_of, shownTracks.size, filteredSorted.size)
        countLabel != null && totalDuration != null -> "$countLabel · $totalDuration"
        else -> countLabel
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .padding(start = safeStart, end = safeEnd)
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.Spacebar -> if (!searchOpen) {
                        handlePlayToggle()
                        true
                    } else false
                    Key.DirectionDown -> if (shownTracks.isNotEmpty() && !searchOpen) {
                        focusedTrackIdx = (focusedTrackIdx + 1).coerceIn(0, shownTracks.lastIndex)
                        true
                    } else false
                    Key.DirectionUp -> if (shownTracks.isNotEmpty() && !searchOpen) {
                        focusedTrackIdx = if (focusedTrackIdx <= 0) 0 else focusedTrackIdx - 1
                        true
                    } else false
                    Key.Enter -> if (focusedTrackIdx in shownTracks.indices && !searchOpen) {
                        val s = shownTracks[focusedTrackIdx]
                        if (isCurrentRow(s)) onTogglePlayPause() else onSongClick(filteredSorted, filteredSorted.indexOf(s).coerceAtLeast(0))
                        true
                    } else false
                    else -> false
                }
            },
    ) {
        val widthClass = when {
            maxWidth >= 840.dp -> ReleaseWidthClass.EXPANDED
            maxWidth >= 600.dp -> ReleaseWidthClass.MEDIUM
            else -> ReleaseWidthClass.COMPACT
        }
        val horizontalMargin = when (widthClass) {
            ReleaseWidthClass.COMPACT -> 20.dp
            ReleaseWidthClass.MEDIUM -> 28.dp
            ReleaseWidthClass.EXPANDED -> 40.dp
        }
        val usePopoverMenus = widthClass != ReleaseWidthClass.COMPACT

        // Background tint glow derived from cover dominant color + accent glow
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                isRefreshing = true
                onRefresh()
            },
            modifier = Modifier.fillMaxSize(),
        ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .hazeSource(scrollHaze),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.background)
                    .hazeSource(backgroundHaze),
            ) {
                if (widthClass != ReleaseWidthClass.COMPACT) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(520.dp)
                            .background(
                                Brush.verticalGradient(
                                    0f to tokens.coverTint.copy(alpha = if (tokens.isDark) 0.65f else 0.25f),
                                    0.6f to tokens.coverTint.copy(alpha = if (tokens.isDark) 0.22f else 0.08f),
                                    1f to tokens.background,
                                ),
                            ),
                    )
                }
                ReleaseAmbientGlow(
                    color = tokens.accent.copy(alpha = 0.14f),
                    size = 320.dp,
                    modifier = Modifier.offset(x = (-90).dp, y = 780.dp),
                )
            }

            if (widthClass == ReleaseWidthClass.EXPANDED) {
                // ── EXPANDED: Two-pane layout (380dp pinned left, scrolling right), max 1200dp centered ──
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = RELEASE_EXPANDED_MAX_WIDTH)
                            .fillMaxSize()
                            .padding(
                                top = safeTop + 16.dp,
                                start = horizontalMargin,
                                end = horizontalMargin,
                            ),
                        horizontalArrangement = Arrangement.spacedBy(40.dp),
                    ) {
                        // Left pinned pane
                        Column(
                            modifier = Modifier
                                .width(RELEASE_LEFT_PANE_WIDTH)
                                .fillMaxHeight(),
                        ) {
                            ReleaseTopBarInline(
                                tokens = tokens,
                                hazeState = backgroundHaze,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onBack = onBack,
                                onSearch = {
                                    searchOpen = true
                                    focusSearch = true
                                },
                                onSort = { showSortMenu = true },
                                onMore = { showMoreMenu = true },
                            )
                            Spacer(Modifier.height(24.dp))
                            SideCoverArt(
                                coverUrl = coverUrl,
                                title = page.title,
                                canvas = canvas,
                                size = 340.dp,
                                shadowColor = tokens.coverTint,
                                sharedKey = page.browseId,
                                tokens = tokens,
                            )
                            Spacer(Modifier.height(24.dp))
                            Text(
                                text = page.title,
                                color = tokens.onBackground,
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.65).sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (isPlaylist && headerInfo.artistsLine.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = headerInfo.artistsLine,
                                    color = tokens.secondary,
                                    fontSize = 15.sp,
                                    lineHeight = 21.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (headerInfo.creatorOrArtist.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                ArtistGlassPill(
                                    name = headerInfo.creatorOrArtist,
                                    avatarUrl = artistAvatarUrl,
                                    tokens = tokens,
                                    hazeState = backgroundHaze,
                                    blurEnabled = blurEnabled,
                                    clickable = !primaryArtistId.isNullOrBlank(),
                                    onClick = handleOpenArtist,
                                )
                            }
                            if (metaLine.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = metaLine,
                                    color = tokens.secondary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Spacer(Modifier.height(20.dp))
                            ReleaseActionRow(
                                isPlaying = isReleasePlaying,
                                shuffleActive = shuffleActive,
                                downloadStatus = downloadStatus,
                                isSaved = isSaved,
                                hasSongs = songs.isNotEmpty(),
                                isPlaylist = isPlaylist,
                                showSave = page.library != null || onGuestSaveClick != null,
                                tokens = tokens,
                                hazeState = backgroundHaze,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onPlayToggle = handlePlayToggle,
                                onShuffle = handleShuffle,
                                onDownloadClick = handleDownloadClick,
                                onSaveToggle = handleToggleSave,
                            )
                        }

                        // Right scrolling pane
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            contentPadding = PaddingValues(
                                top = 8.dp,
                                bottom = contentPadding.calculateBottomPadding() + 36.dp,
                            ),
                        ) {
                            releaseTracksAndMoreItems(
                                page = page,
                                isPlaylist = isPlaylist,
                                shownTracks = shownTracks,
                                filteredSorted = filteredSorted,
                                originalNumberById = originalNumberById,
                                isCurrentRow = isCurrentRow,
                                isPlaying = isPlaying,
                                hasMoreTracks = hasMoreTracks,
                                relatedTitle = relatedTitle,
                                relatedItems = relatedItems,
                                footerText = footerText,
                                searchOpen = searchOpen,
                                query = query,
                                focusSearch = focusSearch,
                                sortLabel = sortLabel,
                                sortMode = sortMode,
                                focusedTrackIdx = focusedTrackIdx,
                                widthClass = widthClass,
                                horizontalMargin = 0.dp,
                                usePopoverMenus = usePopoverMenus,
                                popoverSongId = popoverSongId,
                                likeStatuses = likeStatuses,
                                savedDownloads = savedDownloads,
                                activeDownloads = activeDownloads,
                                selectedIds = selectedIds,
                                tokens = tokens,
                                hazeState = backgroundHaze,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onQueryChange = { query = it },
                                onClearSearch = { query = ""; searchOpen = false },
                                onFocusedSearch = { focusSearch = false },
                                onOpenSort = { showSortMenu = true },
                                onRetry = onRetry,
                                onTrackClick = { song ->
                                    if (selectionMode) {
                                        selectedIds = if (song.videoId in selectedIds) selectedIds - song.videoId else selectedIds + song.videoId
                                        haptics.play(Haptic.Select)
                                    } else if (isCurrentRow(song)) {
                                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                        onTogglePlayPause()
                                    } else {
                                        haptics.play(Haptic.Resume)
                                        onSongClick(filteredSorted, filteredSorted.indexOf(song).coerceAtLeast(0))
                                    }
                                },
                                onTrackLongPress = { song ->
                                    haptics.play(Haptic.Select)
                                    selectedIds = if (song.videoId in selectedIds) selectedIds - song.videoId else selectedIds + song.videoId
                                },
                                onTrackSwipe = { song ->
                                    haptics.play(Haptic.Tap)
                                    onSongSwipe(song)
                                    showToast(addedQueueMsg)
                                },
                                onRetryTrackDownload = onRetryTrackDownload,
                                onCancelTrackDownload = onCancelTrackDownload,
                                onTrackMore = { song ->
                                    haptics.play(Haptic.Tap)
                                    if (usePopoverMenus) popoverSongId = song.videoId else menuSong = song
                                },
                                onDismissPopover = { popoverSongId = null },
                                onShowMoreTracks = { visibleCount += PLAYLIST_INITIAL_PAGE_SIZE },
                                onSectionItemClick = onSectionItemClick,
                                onSectionItemLongPress = onSectionItemLongPress,
                                onMenuAction = { action, song ->
                                    popoverSongId = null
                                    when (action) {
                                        TrackMenuAction.QUEUE -> { onAddToQueue(song); showToast(addedQueueMsg) }
                                        TrackMenuAction.NEXT -> { onPlayNext(song); showToast(playNextMsg) }
                                        TrackMenuAction.LIKE -> { onToggleLikeSong(song); showToast(likedMsg) }
                                        TrackMenuAction.PLAYLIST -> onAddToPlaylist(song)
                                        TrackMenuAction.RADIO -> onStartRadio(song)
                                        TrackMenuAction.ARTIST -> song.artistId?.let { onArtistClick(it, song.artist) }
                                        TrackMenuAction.SHARE -> { onShareSong(song); showToast(linkCopiedMsg) }
                                    }
                                },
                            )
                        }
                    }
                }
            } else {
                // ── COMPACT & MEDIUM ──
                val contentMaxWidth = if (widthClass == ReleaseWidthClass.MEDIUM) RELEASE_MEDIUM_MAX_WIDTH else Dp.Unspecified
                val stickyThresholdPx = with(density) { (if (widthClass == ReleaseWidthClass.COMPACT) 420.dp else 280.dp).toPx() }
                val showSticky by remember(listState, stickyThresholdPx) {
                    derivedStateOf {
                        listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > stickyThresholdPx
                    }
                }

                Box(Modifier.fillMaxSize()) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 40.dp),
                    ) {
                        if (widthClass == ReleaseWidthClass.COMPACT) {
                            // Full-bleed edge-to-edge square cover under status bar
                            item(key = "header") {
                                CompactReleaseHeader(
                                    page = page,
                                    isPlaylist = isPlaylist,
                                    coverUrl = coverUrl,
                                    canvas = canvas,
                                    headerInfo = headerInfo,
                                    artistAvatarUrl = artistAvatarUrl,
                                    metaLine = metaLine,
                                    safeTop = safeTop,
                                    tokens = tokens,
                                    hazeState = backgroundHaze,
                                    blurEnabled = blurEnabled,
                                    reduceMotion = reduceMotion,
                                    artistClickable = !primaryArtistId.isNullOrBlank(),
                                    onBack = onBack,
                                    onSearch = {
                                        searchOpen = true
                                        focusSearch = true
                                        scope.launch {
                                            if (reduceMotion) listState.scrollToItem(2) else listState.animateScrollToItem(2)
                                        }
                                    },
                                    onSort = { showSortMenu = true },
                                    onMore = { showMoreMenu = true },
                                    onArtistClick = handleOpenArtist,
                                )
                            }
                            item(key = "actions") {
                                Box(Modifier.padding(horizontal = horizontalMargin).padding(bottom = 32.dp)) {
                                    ReleaseActionRow(
                                        isPlaying = isReleasePlaying,
                                        shuffleActive = shuffleActive,
                                        downloadStatus = downloadStatus,
                                        isSaved = isSaved,
                                        hasSongs = songs.isNotEmpty(),
                                        isPlaylist = isPlaylist,
                                        showSave = page.library != null || onGuestSaveClick != null,
                                        tokens = tokens,
                                        hazeState = backgroundHaze,
                                        blurEnabled = blurEnabled,
                                        reduceMotion = reduceMotion,
                                        onPlayToggle = handlePlayToggle,
                                        onShuffle = handleShuffle,
                                        onDownloadClick = handleDownloadClick,
                                        onSaveToggle = handleToggleSave,
                                    )
                                }
                            }
                        } else {
                            // MEDIUM: Left 280dp cover + right metadata/actions aligned to bottom of cover
                            item(key = "header") {
                                CenteredReleaseContainer(contentMaxWidth) {
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = safeTop + 14.dp, start = horizontalMargin, end = horizontalMargin, bottom = 28.dp),
                                    ) {
                                        ReleaseTopBarInline(
                                            tokens = tokens,
                                            hazeState = backgroundHaze,
                                            blurEnabled = blurEnabled,
                                            reduceMotion = reduceMotion,
                                            onBack = onBack,
                                            onSearch = {
                                                searchOpen = true
                                                focusSearch = true
                                            },
                                            onSort = { showSortMenu = true },
                                            onMore = { showMoreMenu = true },
                                        )
                                        Spacer(Modifier.height(20.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                                            verticalAlignment = Alignment.Bottom,
                                        ) {
                                            SideCoverArt(
                                                coverUrl = coverUrl,
                                                title = page.title,
                                                canvas = canvas,
                                                size = 248.dp,
                                                shadowColor = tokens.coverTint,
                                                sharedKey = page.browseId,
                                                tokens = tokens,
                                            )
                                            Column(Modifier.weight(1f)) {
                                                Text(
                                                    text = page.title,
                                                    color = tokens.onBackground,
                                                    fontSize = 26.sp,
                                                    lineHeight = 32.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = (-0.65).sp,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                if (isPlaylist && headerInfo.artistsLine.isNotBlank()) {
                                                    Spacer(Modifier.height(6.dp))
                                                    Text(
                                                        text = headerInfo.artistsLine,
                                                        color = tokens.secondary,
                                                        fontSize = 15.sp,
                                                        lineHeight = 20.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                if (headerInfo.creatorOrArtist.isNotBlank()) {
                                                    Spacer(Modifier.height(10.dp))
                                                    ArtistGlassPill(
                                                        name = headerInfo.creatorOrArtist,
                                                        avatarUrl = artistAvatarUrl,
                                                        tokens = tokens,
                                                        hazeState = backgroundHaze,
                                                        blurEnabled = blurEnabled,
                                                        clickable = !primaryArtistId.isNullOrBlank(),
                                                        onClick = handleOpenArtist,
                                                    )
                                                }
                                                if (metaLine.isNotBlank()) {
                                                    Spacer(Modifier.height(10.dp))
                                                    Text(
                                                        text = metaLine,
                                                        color = tokens.secondary,
                                                        fontSize = 13.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                                Spacer(Modifier.height(16.dp))
                                                ReleaseActionRow(
                                                    isPlaying = isReleasePlaying,
                                                    shuffleActive = shuffleActive,
                                                    downloadStatus = downloadStatus,
                                                    isSaved = isSaved,
                                                    hasSongs = songs.isNotEmpty(),
                                                    isPlaylist = isPlaylist,
                                                    showSave = page.library != null || onGuestSaveClick != null,
                                                    tokens = tokens,
                                                    hazeState = backgroundHaze,
                                                    blurEnabled = blurEnabled,
                                                    reduceMotion = reduceMotion,
                                                    onPlayToggle = handlePlayToggle,
                                                    onShuffle = handleShuffle,
                                                    onDownloadClick = handleDownloadClick,
                                                    onSaveToggle = handleToggleSave,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        releaseTracksAndMoreItems(
                            page = page,
                            isPlaylist = isPlaylist,
                            shownTracks = shownTracks,
                            filteredSorted = filteredSorted,
                            originalNumberById = originalNumberById,
                            isCurrentRow = isCurrentRow,
                            isPlaying = isPlaying,
                            hasMoreTracks = hasMoreTracks,
                            relatedTitle = relatedTitle,
                            relatedItems = relatedItems,
                            footerText = footerText,
                            searchOpen = searchOpen,
                            query = query,
                            focusSearch = focusSearch,
                            sortLabel = sortLabel,
                            sortMode = sortMode,
                            focusedTrackIdx = focusedTrackIdx,
                            widthClass = widthClass,
                            horizontalMargin = horizontalMargin,
                            maxWidth = contentMaxWidth,
                            usePopoverMenus = usePopoverMenus,
                            popoverSongId = popoverSongId,
                            likeStatuses = likeStatuses,
                            savedDownloads = savedDownloads,
                            activeDownloads = activeDownloads,
                            selectedIds = selectedIds,
                            tokens = tokens,
                            hazeState = backgroundHaze,
                            blurEnabled = blurEnabled,
                            reduceMotion = reduceMotion,
                            onQueryChange = { query = it },
                            onClearSearch = { query = ""; searchOpen = false },
                            onFocusedSearch = { focusSearch = false },
                            onOpenSort = { showSortMenu = true },
                            onRetry = onRetry,
                            onTrackClick = { song ->
                                if (selectionMode) {
                                    selectedIds = if (song.videoId in selectedIds) selectedIds - song.videoId else selectedIds + song.videoId
                                    haptics.play(Haptic.Select)
                                } else if (isCurrentRow(song)) {
                                    haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                    onTogglePlayPause()
                                } else {
                                    haptics.play(Haptic.Resume)
                                    onSongClick(filteredSorted, filteredSorted.indexOf(song).coerceAtLeast(0))
                                }
                            },
                            onTrackLongPress = { song ->
                                haptics.play(Haptic.Select)
                                selectedIds = if (song.videoId in selectedIds) selectedIds - song.videoId else selectedIds + song.videoId
                            },
                            onTrackSwipe = { song ->
                                haptics.play(Haptic.Tap)
                                onSongSwipe(song)
                                showToast(addedQueueMsg)
                            },
                            onRetryTrackDownload = onRetryTrackDownload,
                            onCancelTrackDownload = onCancelTrackDownload,
                            onTrackMore = { song ->
                                haptics.play(Haptic.Tap)
                                if (usePopoverMenus) popoverSongId = song.videoId else menuSong = song
                            },
                            onDismissPopover = { popoverSongId = null },
                            onShowMoreTracks = { visibleCount += PLAYLIST_INITIAL_PAGE_SIZE },
                            onSectionItemClick = onSectionItemClick,
                            onSectionItemLongPress = onSectionItemLongPress,
                            onMenuAction = { action, song ->
                                popoverSongId = null
                                when (action) {
                                    TrackMenuAction.QUEUE -> { onAddToQueue(song); showToast(addedQueueMsg) }
                                    TrackMenuAction.NEXT -> { onPlayNext(song); showToast(playNextMsg) }
                                    TrackMenuAction.LIKE -> { onToggleLikeSong(song); showToast(likedMsg) }
                                    TrackMenuAction.PLAYLIST -> onAddToPlaylist(song)
                                    TrackMenuAction.RADIO -> onStartRadio(song)
                                    TrackMenuAction.ARTIST -> song.artistId?.let { onArtistClick(it, song.artist) }
                                    TrackMenuAction.SHARE -> { onShareSong(song); showToast(linkCopiedMsg) }
                                }
                            },
                        )
                    }

                    // Sticky glass header (Compact & Medium)
                    AnimatedVisibility(
                        visible = showSticky,
                        enter = slideInVertically(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS, easing = RELEASE_EASE_OUT)) { -it - 40 } +
                            fadeIn(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS, easing = RELEASE_EASE_OUT)),
                        exit = slideOutVertically(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS, easing = RELEASE_EASE_OUT)) { -it - 40 } +
                            fadeOut(tween(if (reduceMotion) 10 else 200)),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = safeTop + 10.dp, start = 12.dp, end = 12.dp),
                    ) {
                        ReleaseStickyHeader(
                            title = page.title,
                            isPlaying = isReleasePlaying,
                            isSaved = isSaved,
                            showSave = page.library != null || onGuestSaveClick != null,
                            tokens = tokens,
                            hazeState = scrollHaze,
                            blurEnabled = blurEnabled,
                            modifier = Modifier
                                .widthIn(max = if (widthClass == ReleaseWidthClass.MEDIUM) RELEASE_MEDIUM_MAX_WIDTH else 420.dp)
                                .fillMaxWidth(),
                            onBackToTop = {
                                haptics.play(Haptic.Tap)
                                scope.launch {
                                    if (reduceMotion) listState.scrollToItem(0) else listState.animateScrollToItem(0)
                                }
                            },
                            onPlayToggle = handlePlayToggle,
                            onSaveToggle = handleToggleSave,
                        )
                    }
                }
            }
        }
        }

        // Bulk multi-select glass action bar
        AnimatedVisibility(
            visible = selectionMode,
            enter = slideInVertically(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS, easing = RELEASE_EASE_OUT)) { -it - 40 } +
                fadeIn(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS)),
            exit = slideOutVertically(tween(if (reduceMotion) 10 else RELEASE_STICKY_MS, easing = RELEASE_EASE_OUT)) { -it - 40 } +
                fadeOut(tween(if (reduceMotion) 10 else 180)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = safeTop + 10.dp, start = 12.dp, end = 12.dp),
        ) {
            val selectedSongs = remember(filteredSorted, selectedIds) {
                filteredSorted.filter { it.videoId in selectedIds }
            }
            Row(
                modifier = Modifier
                    .widthIn(max = if (widthClass == ReleaseWidthClass.COMPACT) 420.dp else RELEASE_MEDIUM_MAX_WIDTH)
                    .fillMaxWidth()
                    .height(52.dp)
                    .releaseGlass(RoundedCornerShape(RELEASE_RADIUS_STICKY), tokens.stickyFill, tokens.glassBorder, scrollHaze, blurEnabled)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button) { selectedIds = emptySet() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.release_clear), tint = tokens.onBackground, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = stringResource(R.string.release_selected_count, selectedIds.size),
                    color = tokens.onBackground,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(role = Role.Button) {
                            selectedIds = if (selectedIds.size == filteredSorted.size) emptySet() else filteredSorted.map { it.videoId }.toSet()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.release_select_all),
                        color = tokens.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button) {
                        if (selectedSongs.isNotEmpty()) {
                            onAddSongsToQueue(selectedSongs)
                            showToast(addedQueueMsg)
                            selectedIds = emptySet()
                        }
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = stringResource(R.string.add_to_queue), tint = tokens.onBackground, modifier = Modifier.size(20.dp))
                }
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button) {
                        if (selectedSongs.isNotEmpty()) {
                            onDownloadRelease(selectedSongs)
                            showToast(dlStartedMsg)
                            selectedIds = emptySet()
                        }
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = stringResource(R.string.download), tint = tokens.onBackground, modifier = Modifier.size(20.dp))
                }
            }
        }

        // Glass toast pill below top safe area
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(if (reduceMotion) 10 else RELEASE_TOAST_MS)) +
                slideInVertically(tween(if (reduceMotion) 10 else RELEASE_TOAST_MS, easing = RELEASE_EASE_OUT)) { -it / 2 },
            exit = fadeOut(tween(if (reduceMotion) 10 else 180)) +
                slideOutVertically(tween(if (reduceMotion) 10 else 180)) { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = safeTop + 74.dp, start = 20.dp, end = 20.dp),
        ) {
            toast?.let { current ->
                Box(
                    modifier = Modifier
                        .releaseGlass(
                            shape = RoundedCornerShape(RELEASE_RADIUS_TOAST),
                            fill = tokens.toastFill,
                            border = tokens.glassBorder,
                            hazeState = scrollHaze,
                            blurEnabled = blurEnabled,
                            blurRadius = 24.dp,
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                ) {
                    Text(
                        text = current.message,
                        color = tokens.onBackground,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    // ── Sort Bottom Sheet ──
    if (showSortMenu) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showSortMenu = false },
            sheetState = state,
            shape = RoundedCornerShape(topStart = RELEASE_RADIUS_SHEET, topEnd = RELEASE_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { ReleaseSheetHandle(tokens) },
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text(
                    text = stringResource(R.string.release_sort_tracks),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onBackground,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                )
                listOf(
                    ReleaseSortMode.ORDER to orderLabel,
                    ReleaseSortMode.TITLE to stringResource(R.string.release_sort_title_az),
                    ReleaseSortMode.DURATION to stringResource(R.string.release_sort_longest),
                ).forEach { (mode, label) ->
                    ReleaseSheetRow(
                        icon = Icons.AutoMirrored.Rounded.Sort,
                        label = label,
                        tokens = tokens,
                        selected = sortMode == mode,
                        onClick = {
                            sortMode = mode
                            showSortMenu = false
                        },
                    )
                }
            }
        }
    }

    // ── Release More Bottom Sheet ──
    if (showMoreMenu) {
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMoreMenu = false },
            sheetState = state,
            shape = RoundedCornerShape(topStart = RELEASE_RADIUS_SHEET, topEnd = RELEASE_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { ReleaseSheetHandle(tokens) },
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text(
                    text = page.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                )
                if (songs.isNotEmpty()) {
                    ReleaseSheetRow(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        label = stringResource(R.string.add_to_queue),
                        tokens = tokens,
                        onClick = {
                            showMoreMenu = false
                            onAddSongsToQueue(songs)
                            showToast(addedQueueMsg)
                        },
                    )
                    ReleaseSheetRow(
                        icon = Icons.Rounded.Radio,
                        label = stringResource(if (isPlaylist) R.string.release_start_playlist_radio else R.string.release_start_album_radio),
                        tokens = tokens,
                        onClick = {
                            showMoreMenu = false
                            onStartRadio(songs.first())
                        },
                    )
                }
                if (page.library != null || onGuestSaveClick != null) {
                    ReleaseSheetRow(
                        icon = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                        label = stringResource(if (isSaved) R.string.remove_from_library else R.string.release_save_to_library),
                        tokens = tokens,
                        onClick = {
                            showMoreMenu = false
                            handleToggleSave()
                        },
                    )
                }
                if (!isPlaylist && !primaryArtistId.isNullOrBlank()) {
                    ReleaseSheetRow(
                        icon = Icons.Rounded.Person,
                        label = stringResource(R.string.release_go_to_artist),
                        tokens = tokens,
                        onClick = {
                            showMoreMenu = false
                            handleOpenArtist()
                        },
                    )
                }
                ReleaseSheetRow(
                    icon = Icons.Rounded.Share,
                    label = stringResource(if (isPlaylist) R.string.release_share_playlist else R.string.release_share_album),
                    tokens = tokens,
                    onClick = {
                        showMoreMenu = false
                        onShareRelease()
                        showToast(linkCopiedMsg)
                    },
                )
            }
        }
    }

    // ── Track More Bottom Sheet (Compact only; Medium/Expanded use popover next to row) ──
    menuSong?.let { song ->
        val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val liked = (likeStatuses[song.videoId] ?: LikeStatus.INDIFFERENT) == LikeStatus.LIKE
        ModalBottomSheet(
            onDismissRequest = { menuSong = null },
            sheetState = state,
            shape = RoundedCornerShape(topStart = RELEASE_RADIUS_SHEET, topEnd = RELEASE_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { ReleaseSheetHandle(tokens) },
        ) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
                Text(
                    text = song.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                )
                trackMenuEntries(song, liked).forEach { entry ->
                    ReleaseSheetRow(
                        icon = entry.icon,
                        label = stringResource(entry.labelRes),
                        tokens = tokens,
                        selected = entry.accent,
                        onClick = {
                            menuSong = null
                            haptics.play(Haptic.Tap)
                            when (entry.action) {
                                TrackMenuAction.QUEUE -> { onAddToQueue(song); showToast(addedQueueMsg) }
                                TrackMenuAction.NEXT -> { onPlayNext(song); showToast(playNextMsg) }
                                TrackMenuAction.LIKE -> { onToggleLikeSong(song); showToast(likedMsg) }
                                TrackMenuAction.PLAYLIST -> onAddToPlaylist(song)
                                TrackMenuAction.RADIO -> onStartRadio(song)
                                TrackMenuAction.ARTIST -> song.artistId?.let { onArtistClick(it, song.artist) }
                                TrackMenuAction.SHARE -> { onShareSong(song); showToast(linkCopiedMsg) }
                            }
                        },
                    )
                }
            }
        }
    }
}

private enum class TrackMenuAction { QUEUE, NEXT, LIKE, PLAYLIST, RADIO, ARTIST, SHARE }

private data class TrackMenuEntry(
    val action: TrackMenuAction,
    val icon: ImageVector,
    val labelRes: Int,
    val accent: Boolean = false,
)

private fun trackMenuEntries(song: Song, liked: Boolean): List<TrackMenuEntry> = buildList {
    add(TrackMenuEntry(TrackMenuAction.QUEUE, Icons.AutoMirrored.Rounded.QueueMusic, R.string.add_to_queue))
    add(TrackMenuEntry(TrackMenuAction.NEXT, Icons.AutoMirrored.Rounded.PlaylistPlay, R.string.play_next))
    add(TrackMenuEntry(TrackMenuAction.LIKE, if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, R.string.release_like_song, accent = liked))
    add(TrackMenuEntry(TrackMenuAction.PLAYLIST, Icons.AutoMirrored.Rounded.PlaylistAdd, R.string.add_to_playlist))
    add(TrackMenuEntry(TrackMenuAction.RADIO, Icons.Rounded.Radio, R.string.artist_start_song_radio))
    if (!song.artistId.isNullOrBlank()) {
        add(TrackMenuEntry(TrackMenuAction.ARTIST, Icons.Rounded.Person, R.string.release_go_to_artist))
    }
    add(TrackMenuEntry(TrackMenuAction.SHARE, Icons.Rounded.Share, R.string.share))
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
private fun androidx.compose.foundation.lazy.LazyListScope.releaseTracksAndMoreItems(
    page: DetailPage,
    isPlaylist: Boolean,
    shownTracks: List<Song>,
    filteredSorted: List<Song>,
    originalNumberById: Map<String, Int>,
    isCurrentRow: (Song) -> Boolean,
    isPlaying: Boolean,
    hasMoreTracks: Boolean,
    relatedTitle: String,
    relatedItems: List<ShelfItem>,
    footerText: String?,
    searchOpen: Boolean,
    query: String,
    focusSearch: Boolean,
    sortLabel: String,
    sortMode: ReleaseSortMode,
    focusedTrackIdx: Int,
    widthClass: ReleaseWidthClass,
    horizontalMargin: Dp,
    maxWidth: Dp = Dp.Unspecified,
    usePopoverMenus: Boolean,
    popoverSongId: String?,
    likeStatuses: Map<String, LikeStatus>,
    savedDownloads: Map<String, String>,
    activeDownloads: Map<String, DownloadState>,
    selectedIds: Set<String>,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit,
    onFocusedSearch: () -> Unit,
    onOpenSort: () -> Unit,
    onRetry: () -> Unit,
    onTrackClick: (Song) -> Unit,
    onTrackLongPress: (Song) -> Unit,
    onTrackSwipe: (Song) -> Unit,
    onRetryTrackDownload: (Song) -> Unit,
    onCancelTrackDownload: (Song) -> Unit,
    onTrackMore: (Song) -> Unit,
    onDismissPopover: () -> Unit,
    onShowMoreTracks: () -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onSectionItemLongPress: ((ShelfItem) -> Unit)?,
    onMenuAction: (TrackMenuAction, Song) -> Unit,
) {
    // Tracks section header
    item(key = "tracks_head") {
        CenteredReleaseContainer(maxWidth) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = horizontalMargin, end = horizontalMargin, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.release_tracks),
                    color = tokens.onBackground,
                    fontSize = 22.sp,
                    lineHeight = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.55).sp,
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(role = Role.Button, onClick = onOpenSort)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = sortLabel,
                        color = tokens.quiet,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = null,
                        tint = tokens.quiet,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }

    // Inline search box
    if (searchOpen) {
        item(key = "tracks_search") {
            CenteredReleaseContainer(maxWidth) {
                ReleaseSearchBox(
                    query = query,
                    placeholder = stringResource(if (isPlaylist) R.string.release_search_playlist else R.string.release_search_album),
                    autoFocus = focusSearch,
                    tokens = tokens,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                    onQueryChange = onQueryChange,
                    onClear = onClearSearch,
                    onFocused = onFocusedSearch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = horizontalMargin, end = horizontalMargin, bottom = 12.dp),
                )
            }
        }
    }

    // Tracks card
    item(key = "tracks_card") {
        CenteredReleaseContainer(maxWidth) {
            when (val state = page.songs) {
                is UiState.Loading -> ReleaseTracksSkeleton(
                    isPlaylist = isPlaylist,
                    horizontalMargin = horizontalMargin,
                    tokens = tokens,
                )
                is UiState.Error -> Box(Modifier.padding(bottom = RELEASE_SECTION_GAP)) {
                    MessageState(state.message, actionLabel = stringResource(R.string.try_again), onAction = onRetry)
                }
                is UiState.Success -> {
                    Column(Modifier.padding(bottom = RELEASE_SECTION_GAP)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalMargin)
                                .releaseGlass(
                                    shape = RoundedCornerShape(RELEASE_RADIUS_CARD),
                                    fill = tokens.glassFill,
                                    border = tokens.glassBorder,
                                    hazeState = hazeState,
                                    blurEnabled = blurEnabled,
                                )
                                .padding(8.dp),
                        ) {
                            if (shownTracks.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.release_no_matches),
                                    color = tokens.secondary,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                                )
                            } else {
                                shownTracks.forEachIndexed { idx, song ->
                                    val isCurrent = isCurrentRow(song)
                                    val displayRank = if (sortMode == ReleaseSortMode.ORDER) {
                                        originalNumberById[song.videoId] ?: (idx + 1)
                                    } else {
                                        idx + 1
                                    }
                                    val liked = (likeStatuses[song.videoId] ?: LikeStatus.INDIFFERENT) == LikeStatus.LIKE
                                    val dlState = activeDownloads[song.videoId]
                                    val isDownloaded = song.videoId in savedDownloads
                                    val selectionMode = selectedIds.isNotEmpty()
                                    val isSelected = song.videoId in selectedIds
                                    ReleaseTrackRow(
                                        song = song,
                                        rank = displayRank,
                                        isPlaylist = isPlaylist,
                                        isCurrent = isCurrent,
                                        isPlaying = isCurrent && isPlaying,
                                        keyboardFocused = idx == focusedTrackIdx,
                                        selectionMode = selectionMode,
                                        isSelected = isSelected,
                                        downloadState = dlState,
                                        isDownloaded = isDownloaded,
                                        tokens = tokens,
                                        reduceMotion = reduceMotion,
                                        popoverExpanded = usePopoverMenus && popoverSongId == song.videoId,
                                        liked = liked,
                                        onClick = { onTrackClick(song) },
                                        onLongPress = { onTrackLongPress(song) },
                                        onSwipe = if (!selectionMode) ({ onTrackSwipe(song) }) else null,
                                        onRetryDownload = { onRetryTrackDownload(song) },
                                        onCancelDownload = { onCancelTrackDownload(song) },
                                        onMoreClick = { onTrackMore(song) },
                                        onDismissPopover = onDismissPopover,
                                        onMenuAction = { action -> onMenuAction(action, song) },
                                    )
                                }
                            }
                        }
                        if (hasMoreTracks) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = horizontalMargin)
                                    .padding(top = 12.dp)
                                    .height(46.dp)
                                    .releaseGlass(
                                        shape = RoundedCornerShape(23.dp),
                                        fill = tokens.glassFill,
                                        border = tokens.glassBorder,
                                        hazeState = hazeState,
                                        blurEnabled = blurEnabled,
                                    )
                                    .clickable(role = Role.Button, onClick = onShowMoreTracks),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(R.string.release_show_more_tracks),
                                    color = tokens.onBackground.copy(alpha = 0.88f),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // "More by <artist>" / "You might also like"
    if (relatedItems.isNotEmpty()) {
        item(key = "related") {
            CenteredReleaseContainer(maxWidth) {
                Column(Modifier.padding(bottom = RELEASE_SECTION_GAP)) {
                    Text(
                        text = relatedTitle,
                        color = tokens.onBackground,
                        fontSize = 22.sp,
                        lineHeight = 27.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.55).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = horizontalMargin, end = horizontalMargin, bottom = 14.dp),
                    )
                    val useGrid = widthClass != ReleaseWidthClass.COMPACT && relatedItems.size <= 6
                    if (useGrid) {
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalMargin),
                            horizontalArrangement = Arrangement.spacedBy(RELEASE_GRID_GAP),
                            verticalArrangement = Arrangement.spacedBy(RELEASE_GRID_GAP),
                        ) {
                            relatedItems.forEach { item ->
                                ReleaseRelatedCard(
                                    item = item,
                                    cardSize = RELEASE_CAROUSEL_CARD_BASE,
                                    tokens = tokens,
                                    reduceMotion = reduceMotion,
                                    onClick = { onSectionItemClick(item) },
                                    onLongPress = onSectionItemLongPress?.let { { it(item) } },
                                )
                            }
                        }
                    } else {
                        val carState = rememberLazyListState()
                        val keys = remember(relatedItems) { relatedItems.stableShelfComposeKeys() }
                        val fadePx = with(LocalDensity.current) { RELEASE_CAROUSEL_FADE_WIDTH.toPx() }
                        LazyRow(
                            state = carState,
                            contentPadding = PaddingValues(horizontal = horizontalMargin),
                            horizontalArrangement = Arrangement.spacedBy(RELEASE_CAROUSEL_GAP),
                            flingBehavior = rememberSnapFlingBehavior(lazyListState = carState),
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                                .drawWithContent {
                                    drawContent()
                                    val start = (size.width - fadePx).coerceAtLeast(0f)
                                    drawRect(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(Color.Black, Color.Transparent),
                                            startX = start,
                                            endX = size.width,
                                        ),
                                        blendMode = BlendMode.DstIn,
                                    )
                                },
                        ) {
                            itemsIndexed(relatedItems, key = { idx, _ -> keys[idx] }) { _, item ->
                                ReleaseRelatedCard(
                                    item = item,
                                    cardSize = RELEASE_CAROUSEL_CARD_BASE,
                                    tokens = tokens,
                                    reduceMotion = reduceMotion,
                                    onClick = { onSectionItemClick(item) },
                                    onLongPress = onSectionItemLongPress?.let { { it(item) } },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (!footerText.isNullOrBlank()) {
        item(key = "footer") {
            CenteredReleaseContainer(maxWidth) {
                Text(
                    text = footerText,
                    color = tokens.quiet,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalMargin)
                        .padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactReleaseHeader(
    page: DetailPage,
    isPlaylist: Boolean,
    coverUrl: String?,
    canvas: CanvasArtwork?,
    headerInfo: ReleaseHeaderInfo,
    artistAvatarUrl: String?,
    metaLine: String,
    safeTop: Dp,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    artistClickable: Boolean,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onSort: () -> Unit,
    onMore: () -> Unit,
    onArtistClick: () -> Unit,
) {
    Box(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clipToBounds(),
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to tokens.coverTint.copy(alpha = 0.7f),
                            1f to tokens.background,
                        ),
                    ),
            )
            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = page.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .then(sharedArtworkModifier(page.browseId)),
                )
            }
            canvas?.let { clip ->
                CanvasArtworkPlayer(
                    canvas = clip,
                    isPlaying = true,
                    modifier = Modifier.matchParentSize(),
                )
            }
            // Top dark scrim for glass buttons
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(Brush.verticalGradient(0f to Color.Black.copy(alpha = 0.50f), 1f to Color.Transparent)),
            )
            // Bottom fade into theme background
            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.40f to Color.Transparent,
                            0.85f to tokens.background,
                            1.00f to tokens.background,
                        ),
                    ),
            )
            // Floating buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = safeTop + 14.dp, start = 20.dp, end = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ReleaseCircleButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.back),
                    size = 44.dp,
                    iconSize = 24.dp,
                    active = false,
                    busy = false,
                    tokens = tokens,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                    reduceMotion = reduceMotion,
                    onClick = onBack,
                )
                Row(
                    modifier = Modifier
                        .releaseGlass(
                            shape = RoundedCornerShape(RELEASE_RADIUS_PILL),
                            fill = tokens.glassFill,
                            border = tokens.glassBorder,
                            hazeState = hazeState,
                            blurEnabled = blurEnabled,
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ReleasePillIcon(Icons.Rounded.Search, stringResource(R.string.search_this_list), tokens.onBackground, onSearch)
                    ReleasePillIcon(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.release_sort_tracks), tokens.onBackground, onSort)
                    ReleasePillIcon(Icons.Rounded.MoreHoriz, stringResource(R.string.more), tokens.onBackground, onMore)
                }
            }
        }

        // Overlapping title block resting on the cover's bottom fade (and growing downward naturally)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 290.dp, start = 20.dp, end = 20.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = page.title,
                color = tokens.onBackground,
                fontSize = 26.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.65).sp,
                textAlign = TextAlign.Center,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (isPlaylist && headerInfo.artistsLine.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = headerInfo.artistsLine,
                    color = tokens.onBackground.copy(alpha = 0.82f),
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 330.dp),
                )
            }
            if (headerInfo.creatorOrArtist.isNotBlank()) {
                Spacer(Modifier.height(if (isPlaylist) 14.dp else 12.dp))
                ArtistGlassPill(
                    name = headerInfo.creatorOrArtist,
                    avatarUrl = artistAvatarUrl,
                    tokens = tokens,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                    clickable = artistClickable,
                    onClick = onArtistClick,
                )
            }
            if (metaLine.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = metaLine,
                    color = tokens.secondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ReleaseTopBarInline(
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onSort: () -> Unit,
    onMore: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ReleaseCircleButton(
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = stringResource(R.string.back),
            size = 44.dp,
            iconSize = 24.dp,
            active = false,
            busy = false,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onBack,
        )
        Row(
            modifier = Modifier
                .releaseGlass(
                    shape = RoundedCornerShape(RELEASE_RADIUS_PILL),
                    fill = tokens.glassFill,
                    border = tokens.glassBorder,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReleasePillIcon(Icons.Rounded.Search, stringResource(R.string.search_this_list), tokens.onBackground, onSearch)
            ReleasePillIcon(Icons.AutoMirrored.Rounded.Sort, stringResource(R.string.release_sort_tracks), tokens.onBackground, onSort)
            ReleasePillIcon(Icons.Rounded.MoreHoriz, stringResource(R.string.more), tokens.onBackground, onMore)
        }
    }
}

@Composable
private fun SideCoverArt(
    coverUrl: String?,
    title: String,
    canvas: CanvasArtwork?,
    size: Dp,
    shadowColor: Color,
    sharedKey: String,
    tokens: ReleaseThemeTokens,
) {
    val shape = RoundedCornerShape(RELEASE_RADIUS_COVER_SIDE)
    Box(
        modifier = Modifier
            .size(size)
            .shadow(
                elevation = 24.dp,
                shape = shape,
                ambientColor = shadowColor.copy(alpha = 0.65f),
                spotColor = shadowColor.copy(alpha = 0.70f),
            )
            .clip(shape)
            .background(tokens.glassStrongFill)
            .border(1.dp, tokens.glassBorder, shape),
    ) {
        if (coverUrl != null) {
            AsyncImage(
                model = coverUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize().then(sharedArtworkModifier(sharedKey)),
            )
        }
        canvas?.let { clip ->
            CanvasArtworkPlayer(canvas = clip, isPlaying = true, modifier = Modifier.matchParentSize())
        }
    }
}

@Composable
private fun ArtistGlassPill(
    name: String,
    avatarUrl: String?,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    clickable: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .heightIn(min = 34.dp)
            .releaseGlass(
                shape = RoundedCornerShape(17.dp),
                fill = tokens.glassFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            )
            .clickable(enabled = clickable, role = Role.Button, onClick = onClick)
            .padding(start = 5.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (avatarUrl != null) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(24.dp).clip(CircleShape).background(tokens.glassStrongFill),
            )
        } else {
            Box(
                modifier = Modifier.size(24.dp).clip(CircleShape).background(tokens.accentTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(14.dp))
            }
        }
        Text(
            text = name,
            color = tokens.onBackground,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (clickable) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = tokens.secondary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun ReleaseActionRow(
    isPlaying: Boolean,
    shuffleActive: Boolean,
    downloadStatus: ReleaseDownloadStatus,
    isSaved: Boolean,
    hasSongs: Boolean,
    isPlaylist: Boolean,
    showSave: Boolean,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onPlayToggle: () -> Unit,
    onShuffle: () -> Unit,
    onDownloadClick: () -> Unit,
    onSaveToggle: () -> Unit,
) {
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(RELEASE_ACTION_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(RELEASE_ACTION_HEIGHT)
                .releasePressScale(playPressed, 0.98f, reduceMotion)
                .clip(RoundedCornerShape(RELEASE_RADIUS_PILL))
                .background(tokens.accent)
                .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(RELEASE_RADIUS_PILL))
                .clickable(
                    enabled = hasSongs,
                    interactionSource = playInteraction,
                    indication = null,
                    role = Role.Button,
                    onClick = onPlayToggle,
                ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = tokens.onAccent,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(if (isPlaying) R.string.pause else R.string.play),
                color = tokens.onAccent,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
        ReleaseCircleButton(
            icon = Icons.Rounded.Shuffle,
            contentDescription = stringResource(R.string.shuffle),
            size = RELEASE_ACTION_HEIGHT,
            iconSize = 21.dp,
            active = shuffleActive,
            busy = false,
            enabled = hasSongs,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onShuffle,
        )
        ReleaseCircleButton(
            icon = if (downloadStatus == ReleaseDownloadStatus.DOWNLOADED) Icons.Rounded.Check else Icons.Rounded.Download,
            contentDescription = stringResource(if (isPlaylist) R.string.release_download_playlist else R.string.release_download_album),
            size = RELEASE_ACTION_HEIGHT,
            iconSize = 21.dp,
            active = downloadStatus == ReleaseDownloadStatus.DOWNLOADED,
            busy = downloadStatus == ReleaseDownloadStatus.DOWNLOADING,
            enabled = hasSongs || downloadStatus == ReleaseDownloadStatus.DOWNLOADED,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onDownloadClick,
        )
        if (showSave) {
            ReleaseCircleButton(
                icon = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = stringResource(if (isSaved) R.string.remove_from_library else R.string.add_to_library),
                size = RELEASE_ACTION_HEIGHT,
                iconSize = 22.dp,
                active = isSaved,
                busy = false,
                tokens = tokens,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
                reduceMotion = reduceMotion,
                onClick = onSaveToggle,
            )
        }
    }
}

@Composable
private fun ReleaseCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    iconSize: Dp,
    active: Boolean,
    busy: Boolean,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState?,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val fill by animateColorAsState(if (active) tokens.accentTint else tokens.glassFill, tween(if (reduceMotion) 10 else 180), label = "rc_fill")
    val border by animateColorAsState(if (active) tokens.accent else tokens.glassBorder, tween(if (reduceMotion) 10 else 180), label = "rc_border")
    val tint by animateColorAsState(
        when {
            !enabled -> tokens.onBackground.copy(alpha = 0.38f)
            active -> tokens.accent
            else -> tokens.onBackground
        },
        tween(if (reduceMotion) 10 else 180),
        label = "rc_tint",
    )

    Box(
        modifier = Modifier
            .size(size)
            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .releasePressScale(pressed, 0.93f, reduceMotion)
            .releaseGlass(CircleShape, fill, border, hazeState, blurEnabled)
            .clickable(enabled = enabled && !busy, interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
            .semantics {
                this.contentDescription = contentDescription
                this.selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        if (busy) {
            if (reduceMotion) {
                Icon(icon, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(iconSize))
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.size(size - 4.dp),
                    color = tokens.accent,
                    trackColor = Color.Transparent,
                    strokeWidth = 2.dp,
                )
                Icon(icon, contentDescription = null, tint = tokens.onBackground, modifier = Modifier.size(iconSize - 3.dp))
            }
        } else {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
        }
    }
}

@Composable
private fun ReleasePillIcon(
    icon: ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(width = 38.dp, height = 40.dp)
            .sizeIn(minWidth = 36.dp, minHeight = 40.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ReleaseSearchBox(
    query: String,
    placeholder: String,
    autoFocus: Boolean,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val requester = remember { FocusRequester() }
    LaunchedEffect(autoFocus) {
        if (autoFocus) {
            requester.requestFocus()
            onFocused()
        }
    }
    Row(
        modifier = modifier
            .heightIn(min = 44.dp)
            .releaseGlass(RoundedCornerShape(22.dp), tokens.glassFill, tokens.glassBorder, hazeState, blurEnabled)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = tokens.secondary, modifier = Modifier.size(18.dp))
        Box(Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text(placeholder, color = tokens.secondary, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = tokens.onBackground, fontSize = 15.sp),
                cursorBrush = SolidColor(tokens.accent),
                modifier = Modifier.fillMaxWidth().focusRequester(requester),
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClear),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.release_clear), tint = tokens.secondary, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ReleaseTrackRow(
    song: Song,
    rank: Int,
    isPlaylist: Boolean,
    isCurrent: Boolean,
    isPlaying: Boolean,
    keyboardFocused: Boolean,
    selectionMode: Boolean,
    isSelected: Boolean,
    downloadState: DownloadState?,
    isDownloaded: Boolean,
    tokens: ReleaseThemeTokens,
    reduceMotion: Boolean,
    popoverExpanded: Boolean,
    liked: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    onSwipe: (() -> Unit)?,
    onRetryDownload: () -> Unit,
    onCancelDownload: () -> Unit,
    onMoreClick: () -> Unit,
    onDismissPopover: () -> Unit,
    onMenuAction: (TrackMenuAction) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    val rowShape = RoundedCornerShape(RELEASE_RADIUS_ROW)
    val bg = when {
        isSelected -> tokens.accentTint.copy(alpha = 0.22f)
        isCurrent -> tokens.rowActiveFill
        hovered || focused || keyboardFocused -> tokens.rowHoverFill
        else -> Color.Transparent
    }
    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (isPlaylist) 66.dp else 56.dp)
                .clip(rowShape)
                .background(bg)
                .then(
                    if (focused || keyboardFocused) Modifier.border(1.dp, tokens.accent.copy(alpha = 0.7f), rowShape) else Modifier,
                )
                .hoverable(interaction)
                .focusable(interactionSource = interaction)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongPress,
                )
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (isSelected) tokens.accent else tokens.secondary,
                    modifier = Modifier.size(22.dp),
                )
            }
            if (isPlaylist) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(RELEASE_RADIUS_PLAYLIST_COVER))
                        .background(tokens.glassStrongFill)
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(RELEASE_RADIUS_PLAYLIST_COVER)),
                ) {
                    AsyncImage(
                        model = song.artworkAt(ROW_ART_PX),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize(),
                    )
                    if (isCurrent) {
                        Box(
                            modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.50f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (isPlaying) {
                                ReleaseEqBars(tokens.accent, reduceMotion)
                            } else {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            } else {
                Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
                    if (isCurrent && isPlaying) {
                        ReleaseEqBars(tokens.accent, reduceMotion)
                    } else {
                        Text(
                            text = rank.toString(),
                            color = if (isCurrent) tokens.accent else tokens.secondary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
            Column(Modifier.weight(1f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (song.isExplicit == true) {
                        Box(
                            modifier = Modifier.size(15.dp).clip(RoundedCornerShape(4.dp)).background(tokens.explicitBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("E", color = tokens.onBackground, fontSize = 9.sp, fontWeight = FontWeight.Bold, lineHeight = 9.sp)
                        }
                    }
                    Text(
                        text = song.title,
                        color = if (isCurrent) tokens.accent else tokens.onBackground,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (song.artist.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = song.artist,
                        color = tokens.secondary,
                        fontSize = 13.sp,
                        lineHeight = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            when (downloadState) {
                is DownloadState.Running, DownloadState.Queued -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onCancelDownload),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            progress = { (downloadState as? DownloadState.Running)?.fraction?.takeIf { it > 0f } ?: 0.25f },
                            modifier = Modifier.size(16.dp),
                            color = tokens.accent,
                            trackColor = tokens.glassBorder,
                            strokeWidth = 2.dp,
                        )
                    }
                }
                is DownloadState.Failed -> {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onRetryDownload),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = stringResource(R.string.release_retry_download),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                null -> if (isDownloaded) {
                    Icon(
                        imageVector = Icons.Rounded.DownloadDone,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            if (!song.durationText.isNullOrBlank()) {
                Text(
                    text = song.durationText!!,
                    color = tokens.secondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                )
            }
            Box {
                Box(
                    modifier = Modifier
                        .sizeIn(minWidth = 40.dp, minHeight = 44.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onMoreClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.MoreVert, contentDescription = stringResource(R.string.more), tint = tokens.secondary, modifier = Modifier.size(20.dp))
                }
                DropdownMenu(
                    expanded = popoverExpanded,
                    onDismissRequest = onDismissPopover,
                    containerColor = tokens.sheetFill,
                ) {
                    trackMenuEntries(song, liked).forEach { entry ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = stringResource(entry.labelRes),
                                    color = if (entry.accent) tokens.accent else tokens.onBackground,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    entry.icon,
                                    contentDescription = null,
                                    tint = if (entry.accent) tokens.accent else tokens.onBackground,
                                )
                            },
                            onClick = { onMenuAction(entry.action) },
                        )
                    }
                }
            }
        }
    }
    if (onSwipe != null) {
        val swipeState = rememberSwipeToDismissBoxState(
            confirmValueChange = { value ->
                if (value == SwipeToDismissBoxValue.StartToEnd) {
                    onSwipe()
                }
                false
            },
        )
        SwipeToDismissBox(
            state = swipeState,
            enableDismissFromStartToEnd = true,
            enableDismissFromEndToStart = false,
            backgroundContent = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(rowShape)
                        .background(tokens.accentTint)
                        .padding(start = 16.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Icon(Icons.AutoMirrored.Rounded.QueueMusic, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                }
            },
            content = { rowContent() },
        )
    } else {
        rowContent()
    }
}

@Composable
private fun ReleaseEqBars(color: Color, reduceMotion: Boolean) {
    if (reduceMotion) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(14.dp)) {
            repeat(3) { Box(Modifier.width(3.dp).height(10.dp).clip(RoundedCornerShape(2.dp)).background(color)) }
        }
        return
    }
    val tr = rememberInfiniteTransition(label = "rel_eq")
    val bars = listOf(0, 200, 400).map { delay ->
        tr.animateFloat(
            initialValue = 4f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(tween(450, delayMillis = delay, easing = LinearEasing), RepeatMode.Reverse),
            label = "rel_eq_$delay",
        )
    }
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(14.dp)) {
        bars.forEach { Box(Modifier.width(3.dp).height(it.value.dp).clip(RoundedCornerShape(2.dp)).background(color)) }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ReleaseRelatedCard(
    item: ShelfItem,
    cardSize: Dp,
    tokens: ReleaseThemeTokens,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    Column(
        modifier = Modifier
            .width(cardSize)
            .releasePressScale(pressed, 0.98f, reduceMotion)
            .hoverable(interaction)
            .combinedClickable(interactionSource = interaction, indication = null, onClick = onClick, onLongClick = onLongPress),
    ) {
        Box(
            modifier = Modifier
                .size(cardSize)
                .clip(RoundedCornerShape(RELEASE_RADIUS_CAROUSEL_COVER))
                .background(tokens.glassStrongFill)
                .then(if (hovered) Modifier.border(1.dp, tokens.accent.copy(alpha = 0.55f), RoundedCornerShape(RELEASE_RADIUS_CAROUSEL_COVER)) else Modifier),
        ) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = item.title,
            color = tokens.onBackground,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (item.subtitle.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = item.subtitle,
                color = tokens.secondary,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ReleaseTracksSkeleton(isPlaylist: Boolean, horizontalMargin: Dp, tokens: ReleaseThemeTokens) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalMargin)
            .padding(bottom = RELEASE_SECTION_GAP)
            .clip(RoundedCornerShape(RELEASE_RADIUS_CARD))
            .background(tokens.glassFill)
            .border(1.dp, tokens.glassBorder, RoundedCornerShape(RELEASE_RADIUS_CARD))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        repeat(6) {
            Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(if (isPlaylist) 50.dp else 24.dp, if (isPlaylist) 50.dp else 14.dp)
                        .clip(RoundedCornerShape(if (isPlaylist) 12.dp else 4.dp))
                        .background(tokens.glassStrongFill),
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.fillMaxWidth(0.6f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(tokens.glassStrongFill))
                    Box(Modifier.fillMaxWidth(0.36f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(tokens.glassFill))
                }
            }
        }
    }
}

@Composable
private fun ReleaseStickyHeader(
    title: String,
    isPlaying: Boolean,
    isSaved: Boolean,
    showSave: Boolean,
    tokens: ReleaseThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    onBackToTop: () -> Unit,
    onPlayToggle: () -> Unit,
    onSaveToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .releaseGlass(RoundedCornerShape(RELEASE_RADIUS_STICKY), tokens.stickyFill, tokens.glassBorder, hazeState, blurEnabled)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onBackToTop),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = stringResource(R.string.back), tint = tokens.onBackground, modifier = Modifier.size(24.dp))
        }
        Text(
            text = title,
            color = tokens.onBackground,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
        )
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(tokens.accent).clickable(role = Role.Button, onClick = onPlayToggle),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                tint = tokens.onAccent,
                modifier = Modifier.size(20.dp),
            )
        }
        if (showSave) {
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onSaveToggle),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = stringResource(if (isSaved) R.string.remove_from_library else R.string.add_to_library),
                    tint = if (isSaved) tokens.accent else tokens.onBackground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ReleaseSheetHandle(tokens: ReleaseThemeTokens) {
    Box(
        Modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(tokens.onBackground.copy(alpha = 0.22f)),
    )
}

@Composable
private fun ReleaseSheetRow(
    icon: ImageVector,
    label: String,
    tokens: ReleaseThemeTokens,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = if (selected) tokens.accent else tokens.onBackground, modifier = Modifier.size(22.dp))
        Text(
            text = label,
            color = if (selected) tokens.accent else tokens.onBackground,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun ReleaseAmbientGlow(color: Color, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                Brush.radialGradient(0f to color, 0.5f to color.copy(alpha = color.alpha * 0.35f), 1f to Color.Transparent),
                CircleShape,
            ),
    )
}

@Composable
private fun CenteredReleaseContainer(maxWidth: Dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            if (maxWidth != Dp.Unspecified) Modifier.widthIn(max = maxWidth).fillMaxWidth() else Modifier.fillMaxWidth(),
        ) {
            content()
        }
    }
}

private data class ReleaseHeaderInfo(
    val kindLabel: String?,
    val year: String?,
    val primaryArtistName: String,
    val creatorOrArtist: String,
    val artistsLine: String,
)

private val RELEASE_KIND_WORDS = setOf("album", "single", "ep", "playlist")

private fun parseReleaseHeaderInfo(page: DetailPage, songs: List<Song>, isPlaylist: Boolean): ReleaseHeaderInfo {
    val parts = page.subtitle.split("•", "·").map { it.trim() }.filter { it.isNotEmpty() }
    val year = parts.lastOrNull { it.length == 4 && it.all(Char::isDigit) }
    val kind = parts.firstOrNull { it.lowercase(Locale.ROOT) in RELEASE_KIND_WORDS }
        ?: if (isPlaylist) "Playlist" else "Album"
    val credit = parts.filter { it != year && it.lowercase(Locale.ROOT) !in RELEASE_KIND_WORDS }.joinToString(", ")
    val firstArtist = songs.firstOrNull()?.artist.orEmpty()
    val artistsLine = if (isPlaylist) {
        songs.mapNotNull { it.artist.takeIf(String::isNotBlank) }.distinct().take(4).joinToString(", ")
    } else ""
    return ReleaseHeaderInfo(
        kindLabel = kind,
        year = year,
        primaryArtistName = if (isPlaylist) credit else (credit.ifBlank { firstArtist }),
        creatorOrArtist = credit.ifBlank { if (!isPlaylist) firstArtist else "" },
        artistsLine = artistsLine,
    )
}

private fun formatTotalDuration(songs: List<Song>): String? {
    val totalMinutes = songs.sumOf { it.durationMillis() } / 60_000L
    if (totalMinutes <= 0) return null
    val h = totalMinutes / 60
    val m = totalMinutes % 60
    return if (h > 0) "${h}h ${m}m" else "${m} min"
}
