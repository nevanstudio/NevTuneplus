// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.canvas.AppleArtistArt
import com.nevanstudio.nevtuneplus.data.canvas.ArtistSignature
import com.nevanstudio.nevtuneplus.data.canvas.CanvasArtwork
import com.nevanstudio.nevtuneplus.data.model.CARD_ART_PX
import com.nevanstudio.nevtuneplus.data.model.DetailPage
import com.nevanstudio.nevtuneplus.data.model.HEADER_ART_PX
import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.data.model.LibraryState
import com.nevanstudio.nevtuneplus.data.model.ROW_ART_PX
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.model.UiState
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import com.nevanstudio.nevtuneplus.data.model.playingRowMatcher
import com.nevanstudio.nevtuneplus.data.model.stableHomeShelfComposeKeys
import com.nevanstudio.nevtuneplus.data.model.stableShelfComposeKeys
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.stats.ArtistExtraMetadata
import com.nevanstudio.nevtuneplus.data.stats.ArtistFacts
import com.nevanstudio.nevtuneplus.data.stats.ArtistMetadataRepository
import com.nevanstudio.nevtuneplus.data.stats.ArtistReleaseAlerts
import com.nevanstudio.nevtuneplus.playback.QueueShuffle
import com.nevanstudio.nevtuneplus.ui.animation.sharedArtworkModifier
import com.nevanstudio.nevtuneplus.ui.components.MessageState
import com.nevanstudio.nevtuneplus.ui.components.longPressMenuClickable
import com.nevanstudio.nevtuneplus.ui.components.optimizedHazeEffect
import com.nevanstudio.nevtuneplus.ui.haptics.Haptic
import com.nevanstudio.nevtuneplus.ui.haptics.rememberHaptics
import com.nevanstudio.nevtuneplus.ui.player.CanvasArtworkPlayer
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

// ── Design tokens (matching HTML prototype proportions; ZERO hardcoded theme colors) ──

private val HORIZONTAL_MARGIN = 20.dp
private val HERO_HEIGHT_PHONE = 450.dp
private val HERO_HEIGHT_MEDIUM = 380.dp
private val HERO_HEIGHT_EXPANDED_MAX = 560.dp
private val MEDIUM_CONTENT_MAX_WIDTH = 680.dp
private val EXPANDED_CONTENT_MAX_WIDTH = 1200.dp
private val TABLET_CONTENT_MAX_WIDTH = 680.dp
private val STICKY_MAX_WIDTH = 420.dp
private val STICKY_TABLET_MAX_WIDTH = 680.dp

private val GLASS_RADIUS_CARD = 26.dp
private val GLASS_RADIUS_COVER = 18.dp
private val GLASS_RADIUS_LATEST_COVER = 16.dp
private val GLASS_RADIUS_SONG_COVER = 12.dp
private val GLASS_RADIUS_SONG_ROW = 18.dp
private val GLASS_RADIUS_SHEET = 28.dp
private val GLASS_RADIUS_PILL = 24.dp
private val GLASS_RADIUS_STICKY = 26.dp
private val GLASS_RADIUS_TOAST = 20.dp
private val GLASS_RADIUS_FACT = 16.dp

private val ACTION_HEIGHT = 48.dp
private val ACTION_GAP = 10.dp
private val CHIP_HEIGHT = 36.dp
private val LATEST_COVER_SIZE = 76.dp
private val LATEST_ADD_SIZE = 40.dp
private val SONG_COVER_SIZE = 48.dp
private val RANK_COLUMN_WIDTH = 18.dp

private val ALBUM_CARD_SIZE = 164.dp
private val SINGLE_CARD_SIZE = 140.dp
private val PLAYLIST_CARD_SIZE = 132.dp
private val FAN_AVATAR_SIZE = 96.dp
private val CAROUSEL_GAP = 14.dp
private val FANS_CAROUSEL_GAP = 18.dp
private val PLAY_BADGE_SIZE = 36.dp

private val SECTION_BOTTOM_SPACING = 36.dp
private val SECTION_HEADER_GAP = 14.dp
private val CAROUSEL_FADE_WIDTH = 24.dp
private val TOP_SONGS_PREVIEW_COUNT = 5

private val EASE_OUT_IOS = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private const val STICKY_ANIM_MS = 300
private const val TOAST_ANIM_MS = 240
private const val TOAST_DURATION_MS = 1800L
private const val STICKY_SCROLL_THRESHOLD_OFFSET_DP = 120f

private const val PREFS_ARTIST_NOTIFICATIONS = "artist_release_notifications"
private const val PREFS_KEY_NOTIFY_IDS = "notify_ids"

private enum class ArtistShelfKind {
    ALBUMS,
    SINGLES,
    FEATURED,
    PLAYLISTS,
    FANS,
    OTHER,
}

private enum class ArtistChipId {
    POPULAR,
    ALBUMS,
    SINGLES,
    PLAYLISTS,
    ABOUT,
}

private data class ArtistChip(
    val id: ArtistChipId,
    val label: String,
    val itemKey: String,
)

private data class ArtistToast(
    val id: Int,
    val message: String,
)

private data class ArtistFact(
    val label: String,
    val value: String,
)

private data class ClassifiedShelf(
    val key: String,
    val shelf: HomeShelf,
    val kind: ArtistShelfKind,
)

/**
 * Dynamic glass palette derived purely from [MaterialTheme.colorScheme] —
 * zero hardcoded theme colors.
 */
private data class ArtistThemeTokens(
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
    val factFill: Color,
    val rowActiveFill: Color,
    val explicitBg: Color,
    val scrim: Color,
)

@Composable
private fun rememberArtistTokens(): ArtistThemeTokens {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.background.luminance() < 0.5f
    return remember(scheme, isDark) {
        val baseInk = scheme.onBackground
        val accent = scheme.primary
        ArtistThemeTokens(
            isDark = isDark,
            background = scheme.background,
            onBackground = baseInk,
            secondary = scheme.onSurfaceVariant,
            quiet = scheme.onSurfaceVariant.copy(alpha = 0.72f),
            accent = accent,
            onAccent = scheme.onPrimary,
            accentTint = accent.copy(alpha = 0.24f),
            glassFill = if (isDark) Color.White.copy(alpha = 0.08f) else baseInk.copy(alpha = 0.06f),
            glassStrongFill = if (isDark) Color.White.copy(alpha = 0.12f) else baseInk.copy(alpha = 0.09f),
            glassBorder = if (isDark) Color.White.copy(alpha = 0.14f) else baseInk.copy(alpha = 0.12f),
            stickyFill = scheme.surfaceContainer.copy(alpha = if (isDark) 0.68f else 0.84f),
            sheetFill = scheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.88f else 0.94f),
            toastFill = scheme.surfaceContainerHigh.copy(alpha = if (isDark) 0.78f else 0.90f),
            factFill = if (isDark) Color.White.copy(alpha = 0.06f) else baseInk.copy(alpha = 0.05f),
            rowActiveFill = if (isDark) Color.White.copy(alpha = 0.07f) else baseInk.copy(alpha = 0.06f),
            explicitBg = if (isDark) Color.White.copy(alpha = 0.22f) else baseInk.copy(alpha = 0.18f),
            scrim = scheme.scrim.copy(alpha = 0.55f),
        )
    }
}

/**
 * Glass surface modifier with real backdrop blur (26dp) when supported and
 * Reduce Dynamic Blur is disabled, falling back cleanly to translucent glass fill + hairline.
 */
@Composable
private fun Modifier.artistGlass(
    shape: Shape,
    fill: Color,
    border: Color,
    hazeState: HazeState?,
    blurEnabled: Boolean,
    blurRadius: Dp = 26.dp,
    borderWidth: Dp = 1.dp,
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
    return base.border(borderWidth, border, shape)
}

/** Tactile scale-on-press feedback honoring Reduce Motion. */
@Composable
private fun Modifier.pressScale(
    pressed: Boolean,
    targetScale: Float,
    reduceMotion: Boolean,
): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) targetScale else 1f,
        animationSpec = tween(durationMillis = if (reduceMotion) 10 else 120, easing = EASE_OUT_IOS),
        label = "artist_press_scale",
    )
    return graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ArtistScreen(
    page: DetailPage,
    songs: List<Song>,
    currentSong: Song?,
    isPlaying: Boolean,
    appleArt: AppleArtistArt?,
    signature: ArtistSignature?,
    canvas: CanvasArtwork?,
    listState: LazyListState,
    contentPadding: PaddingValues,
    releaseLibrary: Map<String, LibraryState>,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onSongClick: (List<Song>, Int) -> Unit,
    onTogglePlayPause: () -> Unit,
    onShuffle: (List<Song>) -> Unit,
    onStartRadio: (Song) -> Unit,
    onAddToQueue: (Song) -> Unit,
    onGoToAlbum: (String, String, String?) -> Unit,
    onShareSong: (Song) -> Unit,
    onShareArtist: () -> Unit,
    onDownloadTopSongs: (List<Song>) -> Unit,
    onSectionItemClick: (ShelfItem) -> Unit,
    onSectionItemLongPress: ((ShelfItem) -> Unit)?,
    onShowAllShelf: (HomeShelf) -> Unit,
    onToggleSubscription: (() -> Unit)?,
    onGuestSaveClick: (() -> Unit)?,
    onToggleReleaseLibrary: ((String) -> Unit)?,
    onSongSwipe: (Song) -> Unit = {},
    onRefresh: () -> Unit = onRetry,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val tokens = rememberArtistTokens()

    val reduceMotion by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val blurEnabled = !reduceBlur
    val shuffleEnabled by QueueShuffle.enabled.collectAsStateWithLifecycle()

    // Real cached / Last.fm genre + MusicBrainz origin, debut year & fallback genre (never invented)
    val factsRevision by ArtistFacts.revision.collectAsStateWithLifecycle()
    var extraMeta by remember(page.browseId, page.title) {
        mutableStateOf<ArtistExtraMetadata?>(ArtistMetadataRepository.cached(page.title))
    }
    LaunchedEffect(page.title) {
        if (page.title.isNotBlank()) {
            ArtistFacts.noticed(page.title)
            extraMeta = ArtistMetadataRepository.fetchFor(context, page.title) ?: extraMeta
        }
    }
    val artistGenre = remember(page.title, factsRevision, extraMeta) {
        ArtistFacts.genresFor(page.title).firstOrNull()?.takeIf { it.isNotBlank() }
            ?: extraMeta?.genre?.takeIf { it.isNotBlank() }
    }
    val artistOrigin = extraMeta?.origin?.takeIf { it.isNotBlank() }
    val artistDebut = extraMeta?.debutYear?.takeIf { it.isNotBlank() }

    // Per-artist notification bell backed by WorkManager periodic release checks
    var notifyEnabled by remember(page.browseId) {
        mutableStateOf(ArtistReleaseAlerts.isEnabled(context, page.browseId))
    }
    fun toggleNotify(latestReleaseId: String?): Boolean {
        val next = !notifyEnabled
        notifyEnabled = next
        ArtistReleaseAlerts.setEnabled(
            context = context,
            browseId = page.browseId,
            artistName = page.title,
            enabled = next,
            latestReleaseId = latestReleaseId,
        )
        haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
        return next
    }

    // Toast state
    var toast by remember { mutableStateOf<ArtistToast?>(null) }
    var toastSeq by remember { mutableIntStateOf(0) }
    fun showToast(message: String) {
        toast = ArtistToast(++toastSeq, message)
    }
    LaunchedEffect(toast?.id) {
        if (toast != null) {
            delay(TOAST_DURATION_MS)
            toast = null
        }
    }

    // Pull-to-refresh state
    var isRefreshing by remember { mutableStateOf(false) }
    LaunchedEffect(page.songs) {
        if (page.songs !is UiState.Loading) isRefreshing = false
    }

    // Song more-actions sheet & Artist more sheet & Top songs "Show all" sheet
    var menuSong by remember { mutableStateOf<Song?>(null) }
    var showArtistMenu by remember { mutableStateOf(false) }
    var showAllSongsSheet by remember { mutableStateOf(false) }

    // Pre-resolved strings for toast/action callbacks
    val followingFmt = stringResource(R.string.artist_following_toast)
    val unfollowedMsg = stringResource(R.string.artist_unfollowed_toast)
    val shuffleOnMsg = stringResource(R.string.shuffle_on)
    val shuffleOffMsg = stringResource(R.string.shuffle_off)
    val addedToLibraryMsg = stringResource(R.string.artist_added_to_library_toast)
    val removedFromLibraryMsg = stringResource(R.string.artist_removed_from_library_toast)
    val linkCopiedMsg = stringResource(R.string.artist_link_copied_toast)
    val downloadingMsg = stringResource(R.string.artist_downloading_top_songs_toast)
    val notifyOnMsg = stringResource(R.string.artist_notifications_on_toast)
    val notifyOffMsg = stringResource(R.string.artist_notifications_off_toast)
    val startingRadioFmt = stringResource(R.string.artist_starting_radio_toast)

    // Synced follow state (shared between action row heart, sticky header heart, About Follow button)
    val isFollowed = page.subscription?.subscribed == true
    val handleFollowToggle: () -> Unit = {
        if (onToggleSubscription != null && page.subscription != null) {
            val next = !isFollowed
            haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
            onToggleSubscription()
            showToast(if (next) String.format(Locale.getDefault(), followingFmt, page.title) else unfollowedMsg)
        } else {
            haptics.play(Haptic.Tap)
            onGuestSaveClick?.invoke()
        }
    }

    val topSongs = remember(songs) { songs }
    val previewSongs = remember(topSongs) { topSongs.take(TOP_SONGS_PREVIEW_COUNT) }
    val isCurrentRow = remember(topSongs, currentSong) { playingRowMatcher(topSongs, currentSong) }
    val isArtistTrackCurrent = remember(topSongs, currentSong) {
        currentSong != null && topSongs.any { isCurrentRow(it) }
    }
    val isArtistPlaying = isArtistTrackCurrent && isPlaying

    val handlePlayAll: () -> Unit = {
        haptics.play(if (isArtistPlaying) Haptic.Pause else Haptic.Resume)
        when {
            isArtistTrackCurrent -> onTogglePlayPause()
            topSongs.isNotEmpty() -> onSongClick(topSongs, 0)
        }
    }

    val handleShuffleToggle: () -> Unit = {
        val next = !shuffleEnabled
        haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
        showToast(if (next) shuffleOnMsg else shuffleOffMsg)
        if (next) {
            if (topSongs.isNotEmpty()) {
                onShuffle(topSongs)
            } else {
                QueueShuffle.setEnabled(true)
            }
        } else {
            QueueShuffle.setEnabled(false)
        }
    }

    val handleStartArtistRadio: () -> Unit = {
        haptics.play(Haptic.Resume)
        val seed = topSongs.firstOrNull()
        if (seed != null) {
            showToast(String.format(Locale.getDefault(), startingRadioFmt, page.title))
            onStartRadio(seed)
        }
    }

    val handleCopyAndShareArtist: () -> Unit = {
        haptics.play(Haptic.Tap)
        if (page.browseId.startsWith("UC")) {
            val url = "https://music.youtube.com/channel/${page.browseId}"
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(page.title, url))
            showToast(linkCopiedMsg)
        }
        onShareArtist()
    }

    val handleDownloadTop: () -> Unit = {
        haptics.play(Haptic.Tap)
        if (topSongs.isNotEmpty()) {
            showToast(downloadingMsg)
            onDownloadTopSongs(topSongs.take(TOP_SONGS_PREVIEW_COUNT))
        }
    }

    // Latest release from real sections
    val latestRelease = remember(page.sections) { page.sections.findTopRelease() }

    // Classify real shelves into prototype buckets without dropping any real data
    val classifiedShelves = remember(page.sections) {
        val keys = page.sections.stableHomeShelfComposeKeys()
        page.sections.mapIndexed { idx, shelf ->
            ClassifiedShelf(
                key = "shelf_${keys[idx]}",
                shelf = shelf,
                kind = classifyShelf(shelf),
            )
        }
    }

    // Build dynamic chips ONLY for sections that exist on this artist page
    val popularLabel = stringResource(R.string.artist_popular)
    val albumsLabel = stringResource(R.string.albums)
    val singlesLabel = stringResource(R.string.artist_singles)
    val playlistsLabel = stringResource(R.string.playlists)
    val aboutLabel = stringResource(R.string.artist_about)

    val chips = remember(topSongs.isNotEmpty(), page.songs is UiState.Loading, classifiedShelves, popularLabel, albumsLabel, singlesLabel, playlistsLabel, aboutLabel) {
        buildList {
            if (topSongs.isNotEmpty() || page.songs is UiState.Loading) {
                add(ArtistChip(ArtistChipId.POPULAR, popularLabel, "s_popular"))
            }
            classifiedShelves.firstOrNull { it.kind == ArtistShelfKind.ALBUMS }?.let {
                add(ArtistChip(ArtistChipId.ALBUMS, albumsLabel, it.key))
            }
            classifiedShelves.firstOrNull { it.kind == ArtistShelfKind.SINGLES }?.let {
                add(ArtistChip(ArtistChipId.SINGLES, singlesLabel, it.key))
            }
            classifiedShelves.firstOrNull {
                it.kind == ArtistShelfKind.PLAYLISTS || it.kind == ArtistShelfKind.FEATURED
            }?.let {
                add(ArtistChip(ArtistChipId.PLAYLISTS, playlistsLabel, it.key))
            }
            add(ArtistChip(ArtistChipId.ABOUT, aboutLabel, "s_about"))
        }
    }

    // Hero URL & Haze states
    val heroArtUrl = appleArt?.heroUrl ?: page.thumbnailUrl.artworkAt(HEADER_ART_PX)
    val backdropHazeState = remember { HazeState() }
    val scrollHazeState = remember { HazeState() }

    val statusBarTop = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
    val safeStart = WindowInsets.displayCutout.asPaddingValues().calculateLeftPadding(LayoutDirection.Ltr)
    val safeEnd = WindowInsets.displayCutout.asPaddingValues().calculateRightPadding(LayoutDirection.Ltr)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.background)
            .padding(start = safeStart, end = safeEnd),
    ) {
        val isExpanded = maxWidth >= 840.dp
        val isMedium = maxWidth in 600.dp..839.dp
        val screenMaxHeight = maxHeight
        val isTablet = isMedium || isExpanded
        val isCompact = maxWidth < 360.dp
        val horizontalMargin = when {
            isExpanded -> 40.dp
            isMedium -> 28.dp
            else -> HORIZONTAL_MARGIN
        }
        val heroHeight = when {
            maxHeight < 520.dp -> (maxHeight * 0.65f).coerceAtLeast(280.dp)
            isMedium -> HERO_HEIGHT_MEDIUM
            else -> HERO_HEIGHT_PHONE
        }
        val contentMaxWidth = if (isMedium) MEDIUM_CONTENT_MAX_WIDTH else Dp.Unspecified
        val stickyThresholdPx = with(density) { (heroHeight.value - STICKY_SCROLL_THRESHOLD_OFFSET_DP).coerceAtLeast(180f).dp.toPx() }
        val chipHighlightOffsetPx = with(density) { 170.dp.toPx() }
        val chipScrollOffsetPx = with(density) { (statusBarTop + 76.dp).toPx() }.roundToInt()

        // Track scroll position for sticky header & active chip
        val showStickyHeader by remember(listState, stickyThresholdPx, isExpanded) {
            derivedStateOf {
                !isExpanded && (listState.firstVisibleItemIndex > 0 ||
                    listState.firstVisibleItemScrollOffset > stickyThresholdPx)
            }
        }

        val activeChipIndex by remember(listState, chips, chipHighlightOffsetPx) {
            derivedStateOf {
                val visible = listState.layoutInfo.visibleItemsInfo
                if (visible.isEmpty() || chips.isEmpty()) return@derivedStateOf 0
                var active = 0
                chips.forEachIndexed { idx, chip ->
                    val info = visible.firstOrNull { it.key == chip.itemKey }
                    if (info != null) {
                        if (info.offset <= chipHighlightOffsetPx) active = idx
                    } else {
                        val firstVisibleKey = visible.firstOrNull()?.key
                        if (firstVisibleKey != null && chipKeyPrecedes(chip.itemKey, firstVisibleKey, chips, classifiedShelves)) {
                            active = idx
                        }
                    }
                }
                active
            }
        }

        // ── Layer 1: Background + Ambient Accent Glows (blurred source for cards inside LazyColumn) ──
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
                .hazeSource(scrollHazeState),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tokens.background)
                    .hazeSource(backdropHazeState),
            ) {
                AmbientAccentGlows(
                    accent = tokens.accent,
                    listState = listState,
                    modifier = Modifier.matchParentSize(),
                )
            }

            if (isExpanded) {
                // ── EXPANDED: Two-pane layout (40% pinned hero, 60% scrolling content), max 1200dp centered ──
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Row(
                        modifier = Modifier
                            .widthIn(max = EXPANDED_CONTENT_MAX_WIDTH)
                            .fillMaxSize(),
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.40f)
                                .fillMaxHeight()
                                .padding(start = horizontalMargin, end = 20.dp, top = statusBarTop + 14.dp, bottom = contentPadding.calculateBottomPadding() + 20.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f, fill = false)
                                    .heightIn(max = HERO_HEIGHT_EXPANDED_MAX)
                                    .clip(RoundedCornerShape(GLASS_RADIUS_CARD)),
                            ) {
                                ArtistHero(
                                    page = page,
                                    heroArtUrl = heroArtUrl,
                                    canvas = canvas,
                                    heroHeight = minOf(screenMaxHeight - statusBarTop - 110.dp, HERO_HEIGHT_EXPANDED_MAX).coerceAtLeast(320.dp),
                                    statusBarTop = 0.dp,
                                    contentMaxWidth = Dp.Unspecified,
                                    isCompact = false,
                                    tokens = tokens,
                                    hazeState = backdropHazeState,
                                    blurEnabled = blurEnabled,
                                    reduceMotion = reduceMotion,
                                    onBack = { haptics.play(Haptic.Tap); onBack() },
                                    onShare = handleCopyAndShareArtist,
                                    onDownload = handleDownloadTop,
                                    onMore = { haptics.play(Haptic.Tap); showArtistMenu = true },
                                )
                            }
                            Spacer(Modifier.height(14.dp))
                            ArtistActionRow(
                                isPlaying = isArtistPlaying,
                                shuffleOn = shuffleEnabled,
                                isFollowed = isFollowed,
                                hasSongs = topSongs.isNotEmpty(),
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onPlayToggle = handlePlayAll,
                                onShuffleToggle = handleShuffleToggle,
                                onRadio = handleStartArtistRadio,
                                onFollowToggle = handleFollowToggle,
                            )
                        }

                        LazyColumn(
                            state = listState,
                            modifier = Modifier.weight(0.60f).fillMaxHeight(),
                            contentPadding = PaddingValues(
                                top = statusBarTop + 16.dp,
                                end = horizontalMargin,
                                bottom = contentPadding.calculateBottomPadding() + 40.dp,
                            ),
                        ) {
                            if (latestRelease != null) {
                                item(key = "latest_release") {
                                    val saved = latestRelease.browseId?.let { releaseLibrary[it]?.saved }
                                    ArtistLatestReleaseCard(
                                        item = latestRelease,
                                        saved = saved,
                                        tokens = tokens,
                                        hazeState = backdropHazeState,
                                        blurEnabled = blurEnabled,
                                        reduceMotion = reduceMotion,
                                        onClick = { haptics.play(Haptic.Tap); onSectionItemClick(latestRelease) },
                                        onLongPress = onSectionItemLongPress?.let { { it(latestRelease) } },
                                        onToggleSave = if (onToggleReleaseLibrary != null && latestRelease.browseId != null) {
                                            {
                                                val next = saved != true
                                                haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
                                                onToggleReleaseLibrary(latestRelease.browseId!!)
                                                showToast(if (next) addedToLibraryMsg else removedFromLibraryMsg)
                                            }
                                        } else null,
                                    )
                                }
                            }
                            item(key = "s_popular") {
                                when (val state = page.songs) {
                                    is UiState.Loading -> ArtistTopSongsSkeleton(tokens = tokens)
                                    is UiState.Error -> Box(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                        MessageState(state.message, actionLabel = stringResource(R.string.try_again), onAction = onRetry)
                                    }
                                    is UiState.Success -> if (previewSongs.isNotEmpty()) {
                                        Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                            ArtistSectionHeader(
                                                title = stringResource(R.string.top_songs),
                                                tokens = tokens,
                                                onShowAll = if (topSongs.size > TOP_SONGS_PREVIEW_COUNT) { { showAllSongsSheet = true } } else null,
                                            )
                                            Spacer(Modifier.height(SECTION_HEADER_GAP))
                                            // Two-column Top songs on Expanded (rows 1-3 left, 4-5 right)
                                            val leftSongs = previewSongs.take(3)
                                            val rightSongs = previewSongs.drop(3)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = HORIZONTAL_MARGIN),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.Top,
                                            ) {
                                                ArtistTopSongsSubCard(
                                                    songs = leftSongs,
                                                    startRank = 1,
                                                    isCurrentRow = isCurrentRow,
                                                    isPlaying = isPlaying,
                                                    tokens = tokens,
                                                    hazeState = backdropHazeState,
                                                    blurEnabled = blurEnabled,
                                                    reduceMotion = reduceMotion,
                                                    modifier = Modifier.weight(1f),
                                                    onRowClick = { song ->
                                                        if (isCurrentRow(song)) {
                                                            haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                                            onTogglePlayPause()
                                                        } else {
                                                            haptics.play(Haptic.Resume)
                                                            onSongClick(topSongs, topSongs.indexOf(song).coerceAtLeast(0))
                                                        }
                                                    },
                                                    onRowMore = { song -> haptics.play(Haptic.Tap); menuSong = song },
                                                    onRowSwipe = { song ->
                                                        haptics.play(Haptic.Tap)
                                                        onSongSwipe(song)
                                                        showToast(context.getString(R.string.add_to_queue))
                                                    },
                                                )
                                                if (rightSongs.isNotEmpty()) {
                                                    ArtistTopSongsSubCard(
                                                        songs = rightSongs,
                                                        startRank = 4,
                                                        isCurrentRow = isCurrentRow,
                                                        isPlaying = isPlaying,
                                                        tokens = tokens,
                                                        hazeState = backdropHazeState,
                                                        blurEnabled = blurEnabled,
                                                        reduceMotion = reduceMotion,
                                                        modifier = Modifier.weight(1f),
                                                        onRowClick = { song ->
                                                            if (isCurrentRow(song)) {
                                                                haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                                                onTogglePlayPause()
                                                            } else {
                                                                haptics.play(Haptic.Resume)
                                                                onSongClick(topSongs, topSongs.indexOf(song).coerceAtLeast(0))
                                                            }
                                                        },
                                                        onRowMore = { song -> haptics.play(Haptic.Tap); menuSong = song },
                                                    onRowSwipe = { song ->
                                                        haptics.play(Haptic.Tap)
                                                        onSongSwipe(song)
                                                        showToast(context.getString(R.string.add_to_queue))
                                                    },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            itemsIndexed(items = classifiedShelves, key = { _, entry -> entry.key }) { _, entry ->
                                val shelf = entry.shelf
                                val isPlaylist = entry.kind == ArtistShelfKind.PLAYLISTS || entry.kind == ArtistShelfKind.FEATURED
                                val isFans = entry.kind == ArtistShelfKind.FANS
                                val cardSize = when (entry.kind) {
                                    ArtistShelfKind.ALBUMS -> ALBUM_CARD_SIZE
                                    ArtistShelfKind.SINGLES -> SINGLE_CARD_SIZE
                                    ArtistShelfKind.FEATURED, ArtistShelfKind.PLAYLISTS -> PLAYLIST_CARD_SIZE
                                    ArtistShelfKind.FANS -> FAN_AVATAR_SIZE
                                    ArtistShelfKind.OTHER -> 156.dp
                                }
                                Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                    ArtistSectionHeader(
                                        title = shelf.title,
                                        tokens = tokens,
                                        horizontalPadding = HORIZONTAL_MARGIN,
                                        onShowAll = if (shelf.items.size > 3) { { onShowAllShelf(shelf) } } else null,
                                    )
                                    Spacer(Modifier.height(SECTION_HEADER_GAP))
                                    if (shelf.items.size <= 6) {
                                        ArtistWrappingGrid(
                                            items = shelf.items,
                                            cardSize = cardSize,
                                            isCircular = isFans,
                                            showPlayBadge = isPlaylist,
                                            horizontalPadding = HORIZONTAL_MARGIN,
                                            tokens = tokens,
                                            hazeState = backdropHazeState,
                                            blurEnabled = blurEnabled,
                                            reduceMotion = reduceMotion,
                                            onItemClick = { item -> haptics.play(Haptic.Tap); onSectionItemClick(item) },
                                            onItemLongPress = onSectionItemLongPress?.let { cb -> { item -> cb(item) } },
                                        )
                                    } else {
                                        ArtistCarousel(
                                            items = shelf.items,
                                            cardSize = cardSize,
                                            isCircular = isFans,
                                            showPlayBadge = isPlaylist,
                                            horizontalPadding = HORIZONTAL_MARGIN,
                                            gap = if (isFans) FANS_CAROUSEL_GAP else CAROUSEL_GAP,
                                            tokens = tokens,
                                            hazeState = backdropHazeState,
                                            blurEnabled = blurEnabled,
                                            reduceMotion = reduceMotion,
                                            onItemClick = { item -> haptics.play(Haptic.Tap); onSectionItemClick(item) },
                                            onItemLongPress = onSectionItemLongPress?.let { cb -> { item -> cb(item) } },
                                        )
                                    }
                                }
                            }
                            item(key = "s_about") {
                                Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                    ArtistSectionHeader(title = stringResource(R.string.artist_about), tokens = tokens)
                                    Spacer(Modifier.height(SECTION_HEADER_GAP))
                                    val facts = buildList {
                                        artistGenre?.let { add(ArtistFact(stringResource(R.string.artist_genre), it)) }
                                        artistOrigin?.let { add(ArtistFact(stringResource(R.string.artist_origin), it)) }
                                        artistDebut?.let { add(ArtistFact(stringResource(R.string.artist_debut), it)) }
                                    }
                                    ArtistAboutCard(
                                        artistName = page.title,
                                        bannerUrl = heroArtUrl,
                                        bio = page.description?.takeIf { it.isNotBlank() },
                                        facts = facts,
                                        isFollowed = isFollowed,
                                        notifyEnabled = notifyEnabled,
                                        signature = signature,
                                        tokens = tokens,
                                        hazeState = backdropHazeState,
                                        blurEnabled = blurEnabled,
                                        reduceMotion = reduceMotion,
                                        onFollowToggle = handleFollowToggle,
                                        onBellToggle = {
                                            val enabled = toggleNotify(latestRelease?.browseId)
                                            showToast(if (enabled) notifyOnMsg else notifyOffMsg)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            } else LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 40.dp),
            ) {
                // 1. Hero (full-bleed photo fading to background; on Medium actions sit beside name)
                item(key = "hero") {
                    if (isMedium) {
                        Box(Modifier.fillMaxWidth()) {
                            ArtistHero(
                                page = page,
                                heroArtUrl = heroArtUrl,
                                canvas = canvas,
                                heroHeight = heroHeight,
                                statusBarTop = statusBarTop,
                                contentMaxWidth = Dp.Unspecified,
                                isCompact = false,
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onBack = { haptics.play(Haptic.Tap); onBack() },
                                onShare = handleCopyAndShareArtist,
                                onDownload = handleDownloadTop,
                                onMore = { haptics.play(Haptic.Tap); showArtistMenu = true },
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = horizontalMargin, bottom = 22.dp)
                                    .widthIn(max = 320.dp),
                            ) {
                                ArtistActionRow(
                                    isPlaying = isArtistPlaying,
                                    shuffleOn = shuffleEnabled,
                                    isFollowed = isFollowed,
                                    hasSongs = topSongs.isNotEmpty(),
                                    tokens = tokens,
                                    hazeState = backdropHazeState,
                                    blurEnabled = blurEnabled,
                                    reduceMotion = reduceMotion,
                                    onPlayToggle = handlePlayAll,
                                    onShuffleToggle = handleShuffleToggle,
                                    onRadio = handleStartArtistRadio,
                                    onFollowToggle = handleFollowToggle,
                                )
                            }
                        }
                    } else {
                        ArtistHero(
                            page = page,
                            heroArtUrl = heroArtUrl,
                            canvas = canvas,
                            heroHeight = heroHeight,
                            statusBarTop = statusBarTop,
                            contentMaxWidth = contentMaxWidth,
                            isCompact = isCompact,
                            tokens = tokens,
                            hazeState = backdropHazeState,
                            blurEnabled = blurEnabled,
                            reduceMotion = reduceMotion,
                            onBack = {
                                haptics.play(Haptic.Tap)
                                onBack()
                            },
                            onShare = handleCopyAndShareArtist,
                            onDownload = handleDownloadTop,
                            onMore = {
                                haptics.play(Haptic.Tap)
                                showArtistMenu = true
                            },
                        )
                    }
                }

                // 2. Action row (Compact only; Medium places it beside the name in hero)
                if (!isMedium) {
                    item(key = "actions") {
                        CenteredArtistContainer(maxWidth = contentMaxWidth) {
                            ArtistActionRow(
                                isPlaying = isArtistPlaying,
                                shuffleOn = shuffleEnabled,
                                isFollowed = isFollowed,
                                hasSongs = topSongs.isNotEmpty(),
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onPlayToggle = handlePlayAll,
                                onShuffleToggle = handleShuffleToggle,
                                onRadio = handleStartArtistRadio,
                                onFollowToggle = handleFollowToggle,
                            )
                        }
                    }
                }

                // 3. Chip row (36dp, horizontally scrollable)
                if (chips.isNotEmpty()) {
                    item(key = "chips") {
                        CenteredArtistContainer(maxWidth = contentMaxWidth) {
                            ArtistChipRow(
                                chips = chips,
                                activeIndex = activeChipIndex,
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onChipClick = { chip ->
                                    haptics.play(Haptic.Select)
                                    val index = resolveItemIndex(
                                        targetKey = chip.itemKey,
                                        hasActions = !isMedium,
                                        hasChips = true,
                                        hasLatestRelease = latestRelease != null,
                                        shelves = classifiedShelves,
                                    )
                                    if (index >= 0) {
                                        scope.launch {
                                            if (reduceMotion) {
                                                listState.scrollToItem(index, -chipScrollOffsetPx)
                                            } else {
                                                listState.animateScrollToItem(index, -chipScrollOffsetPx)
                                            }
                                        }
                                    }
                                },
                            )
                        }
                    }
                }

                // 4. Latest release glass card
                if (latestRelease != null) {
                    item(key = "latest_release") {
                        val saved = latestRelease.browseId?.let { releaseLibrary[it]?.saved }
                        CenteredArtistContainer(maxWidth = contentMaxWidth) {
                            ArtistLatestReleaseCard(
                                item = latestRelease,
                                saved = saved,
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onClick = {
                                    haptics.play(Haptic.Tap)
                                    onSectionItemClick(latestRelease)
                                },
                                onLongPress = onSectionItemLongPress?.let { { it(latestRelease) } },
                                onToggleSave = if (onToggleReleaseLibrary != null && latestRelease.browseId != null) {
                                    {
                                        val next = saved != true
                                        haptics.play(if (next) Haptic.ToggleOn else Haptic.ToggleOff)
                                        onToggleReleaseLibrary(latestRelease.browseId!!)
                                        showToast(if (next) addedToLibraryMsg else removedFromLibraryMsg)
                                    }
                                } else null,
                            )
                        }
                    }
                }

                // 5. Top songs (5 rows in glass card)
                item(key = "s_popular") {
                    CenteredArtistContainer(maxWidth = contentMaxWidth) {
                        when (val state = page.songs) {
                            is UiState.Loading -> ArtistTopSongsSkeleton(tokens = tokens)
                            is UiState.Error -> Box(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                MessageState(
                                    message = state.message,
                                    actionLabel = stringResource(R.string.try_again),
                                    onAction = onRetry,
                                )
                            }
                            is UiState.Success -> if (previewSongs.isNotEmpty()) {
                                Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                                    ArtistSectionHeader(
                                        title = stringResource(R.string.top_songs),
                                        tokens = tokens,
                                        onShowAll = if (topSongs.size > TOP_SONGS_PREVIEW_COUNT) {
                                            { showAllSongsSheet = true }
                                        } else null,
                                    )
                                    Spacer(Modifier.height(SECTION_HEADER_GAP))
                                    ArtistTopSongsCard(
                                        songs = previewSongs,
                                        isCurrentRow = isCurrentRow,
                                        isPlaying = isPlaying,
                                        tokens = tokens,
                                        hazeState = backdropHazeState,
                                        blurEnabled = blurEnabled,
                                        reduceMotion = reduceMotion,
                                        onRowClick = { song ->
                                            if (isCurrentRow(song)) {
                                                haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                                onTogglePlayPause()
                                            } else {
                                                haptics.play(Haptic.Resume)
                                                onSongClick(topSongs, topSongs.indexOf(song).coerceAtLeast(0))
                                            }
                                        },
                                        onRowMore = { song ->
                                            haptics.play(Haptic.Tap)
                                            menuSong = song
                                        },
                                        onRowSwipe = { song ->
                                            haptics.play(Haptic.Tap)
                                            onSongSwipe(song)
                                            showToast(context.getString(R.string.add_to_queue))
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // 6-10. Albums / Singles & EPs / Featured on / Playlists by / Fans might also like
                itemsIndexed(
                    items = classifiedShelves,
                    key = { _, entry -> entry.key },
                ) { _, entry ->
                    val shelf = entry.shelf
                    val isPlaylist = entry.kind == ArtistShelfKind.PLAYLISTS || entry.kind == ArtistShelfKind.FEATURED
                    val isFans = entry.kind == ArtistShelfKind.FANS
                    val cardSize = when (entry.kind) {
                        ArtistShelfKind.ALBUMS -> ALBUM_CARD_SIZE
                        ArtistShelfKind.SINGLES -> SINGLE_CARD_SIZE
                        ArtistShelfKind.FEATURED, ArtistShelfKind.PLAYLISTS -> PLAYLIST_CARD_SIZE
                        ArtistShelfKind.FANS -> FAN_AVATAR_SIZE
                        ArtistShelfKind.OTHER -> 156.dp
                    }
                    CenteredArtistContainer(maxWidth = if (isTablet) Dp.Unspecified else contentMaxWidth) {
                        Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                            ArtistSectionHeader(
                                title = shelf.title,
                                tokens = tokens,
                                horizontalPadding = if (isTablet) 28.dp else HORIZONTAL_MARGIN,
                                onShowAll = if (shelf.items.size > 3) {
                                    { onShowAllShelf(shelf) }
                                } else null,
                            )
                            Spacer(Modifier.height(SECTION_HEADER_GAP))
                            if (isTablet && shelf.items.size <= 6) {
                                ArtistWrappingGrid(
                                    items = shelf.items,
                                    cardSize = cardSize,
                                    isCircular = isFans,
                                    showPlayBadge = isPlaylist,
                                    horizontalPadding = if (isTablet) horizontalMargin else HORIZONTAL_MARGIN,
                                    tokens = tokens,
                                    hazeState = backdropHazeState,
                                    blurEnabled = blurEnabled,
                                    reduceMotion = reduceMotion,
                                    onItemClick = { item ->
                                        haptics.play(Haptic.Tap)
                                        onSectionItemClick(item)
                                    },
                                    onItemLongPress = onSectionItemLongPress?.let { cb -> { item -> cb(item) } },
                                )
                            } else {
                                ArtistCarousel(
                                    items = shelf.items,
                                    cardSize = cardSize,
                                    isCircular = isFans,
                                    showPlayBadge = isPlaylist,
                                    horizontalPadding = if (isTablet) horizontalMargin else HORIZONTAL_MARGIN,
                                    gap = if (isFans) FANS_CAROUSEL_GAP else CAROUSEL_GAP,
                                    tokens = tokens,
                                    hazeState = backdropHazeState,
                                    blurEnabled = blurEnabled,
                                    reduceMotion = reduceMotion,
                                    onItemClick = { item ->
                                        haptics.play(Haptic.Tap)
                                        onSectionItemClick(item)
                                    },
                                    onItemLongPress = onSectionItemLongPress?.let { cb -> { item -> cb(item) } },
                                )
                            }
                        }
                    }
                }

                // 11. About card
                item(key = "s_about") {
                    CenteredArtistContainer(maxWidth = contentMaxWidth) {
                        Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
                            ArtistSectionHeader(
                                title = stringResource(R.string.artist_about),
                                tokens = tokens,
                            )
                            Spacer(Modifier.height(SECTION_HEADER_GAP))
                            val facts = buildList {
                                artistGenre?.let { add(ArtistFact(stringResource(R.string.artist_genre), it)) }
                                artistOrigin?.let { add(ArtistFact(stringResource(R.string.artist_origin), it)) }
                                artistDebut?.let { add(ArtistFact(stringResource(R.string.artist_debut), it)) }
                            }
                            ArtistAboutCard(
                                artistName = page.title,
                                bannerUrl = heroArtUrl,
                                bio = page.description?.takeIf { it.isNotBlank() },
                                facts = facts,
                                isFollowed = isFollowed,
                                notifyEnabled = notifyEnabled,
                                signature = signature,
                                tokens = tokens,
                                hazeState = backdropHazeState,
                                blurEnabled = blurEnabled,
                                reduceMotion = reduceMotion,
                                onFollowToggle = handleFollowToggle,
                                onBellToggle = {
                                    val enabled = toggleNotify(latestRelease?.browseId)
                                    showToast(if (enabled) notifyOnMsg else notifyOffMsg)
                                },
                            )
                        }
                    }
                }
            }
        }
        }

        // ── Layer 3: Floating Sticky Glass Header (52dp, radius 26dp) ──
        AnimatedVisibility(
            visible = showStickyHeader,
            enter = slideInVertically(
                animationSpec = tween(if (reduceMotion) 10 else STICKY_ANIM_MS, easing = EASE_OUT_IOS),
            ) { -it - 40 } + fadeIn(tween(if (reduceMotion) 10 else STICKY_ANIM_MS, easing = EASE_OUT_IOS)),
            exit = slideOutVertically(
                animationSpec = tween(if (reduceMotion) 10 else STICKY_ANIM_MS, easing = EASE_OUT_IOS),
            ) { -it - 40 } + fadeOut(tween(if (reduceMotion) 10 else 200)),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusBarTop + 10.dp, start = 12.dp, end = 12.dp),
        ) {
            val stickyMax = if (isTablet) STICKY_TABLET_MAX_WIDTH else STICKY_MAX_WIDTH
            ArtistStickyHeader(
                artistName = page.title,
                isPlaying = isArtistPlaying,
                isFollowed = isFollowed,
                tokens = tokens,
                hazeState = scrollHazeState,
                blurEnabled = blurEnabled,
                reduceMotion = reduceMotion,
                modifier = Modifier
                    .widthIn(max = stickyMax)
                    .fillMaxWidth(),
                onBackToTop = {
                    haptics.play(Haptic.Tap)
                    scope.launch {
                        if (reduceMotion) listState.scrollToItem(0) else listState.animateScrollToItem(0)
                    }
                },
                onPlayToggle = handlePlayAll,
                onFollowToggle = handleFollowToggle,
            )
        }

        // ── Layer 4: Glass Toast Pill below top safe area ──
        AnimatedVisibility(
            visible = toast != null,
            enter = fadeIn(tween(if (reduceMotion) 10 else TOAST_ANIM_MS)) +
                slideInVertically(tween(if (reduceMotion) 10 else TOAST_ANIM_MS, easing = EASE_OUT_IOS)) { -it / 2 },
            exit = fadeOut(tween(if (reduceMotion) 10 else 180)) +
                slideOutVertically(tween(if (reduceMotion) 10 else 180)) { -it / 2 },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = statusBarTop + 74.dp, start = 20.dp, end = 20.dp),
        ) {
            toast?.let { current ->
                Box(
                    modifier = Modifier
                        .artistGlass(
                            shape = RoundedCornerShape(GLASS_RADIUS_TOAST),
                            fill = tokens.toastFill,
                            border = tokens.glassBorder,
                            hazeState = scrollHazeState,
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

    // ── Song More Bottom Sheet (glass, radius 28dp) ──
    menuSong?.let { song ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { menuSong = null },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = GLASS_RADIUS_SHEET, topEnd = GLASS_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { SheetGrabHandle(tokens) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = song.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                )
                SheetActionRow(
                    icon = Icons.Rounded.Add,
                    label = stringResource(R.string.add_to_queue),
                    tokens = tokens,
                    onClick = {
                        menuSong = null
                        haptics.play(Haptic.Tap)
                        onAddToQueue(song)
                        showToast(context.getString(R.string.add_to_queue))
                    },
                )
                SheetActionRow(
                    icon = Icons.Rounded.Radio,
                    label = stringResource(R.string.artist_start_song_radio),
                    tokens = tokens,
                    onClick = {
                        menuSong = null
                        haptics.play(Haptic.Resume)
                        onStartRadio(song)
                        showToast(String.format(Locale.getDefault(), startingRadioFmt, song.title))
                    },
                )
                if (!song.albumId.isNullOrBlank()) {
                    SheetActionRow(
                        icon = Icons.Rounded.Album,
                        label = stringResource(R.string.artist_go_to_album),
                        tokens = tokens,
                        onClick = {
                            menuSong = null
                            haptics.play(Haptic.Tap)
                            onGoToAlbum(
                                song.albumId!!,
                                song.albumName ?: song.title,
                                song.thumbnailUrl,
                            )
                        },
                    )
                }
                SheetActionRow(
                    icon = Icons.Rounded.Share,
                    label = stringResource(R.string.share),
                    tokens = tokens,
                    onClick = {
                        menuSong = null
                        haptics.play(Haptic.Tap)
                        onShareSong(song)
                        showToast(linkCopiedMsg)
                    },
                )
            }
        }
    }

    // ── Artist More Bottom Sheet ──
    if (showArtistMenu) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showArtistMenu = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = GLASS_RADIUS_SHEET, topEnd = GLASS_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { SheetGrabHandle(tokens) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Text(
                    text = page.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                )
                if (topSongs.isNotEmpty()) {
                    SheetActionRow(
                        icon = if (isArtistPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        label = stringResource(if (isArtistPlaying) R.string.pause else R.string.play),
                        tokens = tokens,
                        onClick = {
                            showArtistMenu = false
                            handlePlayAll()
                        },
                    )
                    SheetActionRow(
                        icon = Icons.Rounded.Shuffle,
                        label = stringResource(R.string.shuffle),
                        tokens = tokens,
                        onClick = {
                            showArtistMenu = false
                            handleShuffleToggle()
                        },
                    )
                    SheetActionRow(
                        icon = Icons.Rounded.Radio,
                        label = stringResource(R.string.start_radio),
                        tokens = tokens,
                        onClick = {
                            showArtistMenu = false
                            handleStartArtistRadio()
                        },
                    )
                    SheetActionRow(
                        icon = Icons.Rounded.Download,
                        label = stringResource(R.string.download),
                        tokens = tokens,
                        onClick = {
                            showArtistMenu = false
                            handleDownloadTop()
                        },
                    )
                }
                SheetActionRow(
                    icon = if (isFollowed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = stringResource(if (isFollowed) R.string.artist_following else R.string.artist_follow),
                    tokens = tokens,
                    onClick = {
                        showArtistMenu = false
                        handleFollowToggle()
                    },
                )
                SheetActionRow(
                    icon = if (notifyEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                    label = stringResource(R.string.artist_notify_new_releases),
                    tokens = tokens,
                    onClick = {
                        showArtistMenu = false
                        val enabled = toggleNotify(latestRelease?.browseId)
                        showToast(if (enabled) notifyOnMsg else notifyOffMsg)
                    },
                )
                if (page.browseId.startsWith("UC")) {
                    SheetActionRow(
                        icon = Icons.Rounded.Share,
                        label = stringResource(R.string.share),
                        tokens = tokens,
                        onClick = {
                            showArtistMenu = false
                            handleCopyAndShareArtist()
                        },
                    )
                }
            }
        }
    }

    // ── Show All Top Songs Bottom Sheet ──
    if (showAllSongsSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
        ModalBottomSheet(
            onDismissRequest = { showAllSongsSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = GLASS_RADIUS_SHEET, topEnd = GLASS_RADIUS_SHEET),
            containerColor = tokens.sheetFill,
            contentColor = tokens.onBackground,
            scrimColor = tokens.scrim,
            dragHandle = { SheetGrabHandle(tokens) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
            ) {
                Text(
                    text = stringResource(R.string.top_songs),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = tokens.onBackground,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                )
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                ) {
                    itemsIndexed(
                        items = topSongs,
                        key = { idx, song -> "all_${idx}_${song.videoId}" },
                    ) { index, song ->
                        ArtistSongRow(
                            rank = index + 1,
                            song = song,
                            isCurrent = isCurrentRow(song),
                            isPlaying = isCurrentRow(song) && isPlaying,
                            tokens = tokens,
                            reduceMotion = reduceMotion,
                            onClick = {
                                if (isCurrentRow(song)) {
                                    haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                                    onTogglePlayPause()
                                } else {
                                    haptics.play(Haptic.Resume)
                                    onSongClick(topSongs, index)
                                }
                            },
                            onMore = {
                                showAllSongsSheet = false
                                menuSong = song
                            },
                        )
                    }
                }
            }
        }
    }
}

// ── Ambient accent radial glows ─────────────────────────────────────────────

@Composable
private fun AmbientAccentGlows(
    accent: Color,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val parallax by remember(listState) {
        derivedStateOf {
            (listState.firstVisibleItemIndex * 260 + listState.firstVisibleItemScrollOffset).toFloat()
        }
    }
    Box(modifier.clipToBounds()) {
        GlowBlob(
            color = accent.copy(alpha = 0.22f),
            size = 360.dp,
            modifier = Modifier.offset {
                IntOffset(
                    x = with(density) { (-110).dp.roundToPx() },
                    y = with(density) { 490.dp.roundToPx() } - (parallax * 0.25f).roundToInt(),
                )
            },
        )
        GlowBlob(
            color = accent.copy(alpha = 0.14f),
            size = 340.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset {
                    IntOffset(
                        x = with(density) { 100.dp.roundToPx() },
                        y = with(density) { 1180.dp.roundToPx() } - (parallax * 0.2f).roundToInt(),
                    )
                },
        )
        GlowBlob(
            color = accent.copy(alpha = 0.14f),
            size = 360.dp,
            modifier = Modifier.offset {
                IntOffset(
                    x = with(density) { (-100).dp.roundToPx() },
                    y = with(density) { 1820.dp.roundToPx() } - (parallax * 0.18f).roundToInt(),
                )
            },
        )
    }
}

@Composable
private fun GlowBlob(
    color: Color,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(
                brush = Brush.radialGradient(
                    0f to color,
                    0.5f to color.copy(alpha = color.alpha * 0.35f),
                    1f to Color.Transparent,
                ),
                shape = CircleShape,
            ),
    )
}

// ── Layout helper for centered tablet column ────────────────────────────────

@Composable
private fun CenteredArtistContainer(
    maxWidth: Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = if (maxWidth != Dp.Unspecified) {
                Modifier.widthIn(max = maxWidth).fillMaxWidth()
            } else {
                Modifier.fillMaxWidth()
            },
        ) {
            content()
        }
    }
}

// ── 1. Hero ─────────────────────────────────────────────────────────────────

@Composable
private fun ArtistHero(
    page: DetailPage,
    heroArtUrl: String?,
    canvas: CanvasArtwork?,
    heroHeight: Dp,
    statusBarTop: Dp,
    contentMaxWidth: Dp,
    isCompact: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onDownload: () -> Unit,
    onMore: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(heroHeight)
            .clipToBounds(),
    ) {
        // Fallback accent wash when artwork hasn't loaded
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to tokens.accent.copy(alpha = if (tokens.isDark) 0.24f else 0.16f),
                        1f to tokens.background,
                    ),
                ),
        )

        // Full-bleed artist photo
        if (heroArtUrl != null) {
            AsyncImage(
                model = heroArtUrl,
                contentDescription = page.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .then(sharedArtworkModifier(page.browseId)),
            )
        }

        // Animated Apple canvas video if available & enabled
        canvas?.let { clip ->
            CanvasArtworkPlayer(
                canvas = clip,
                isPlaying = true,
                modifier = Modifier.matchParentSize(),
            )
        }

        // Fade to page background (matches linear-gradient(transparent, bg 85%) starting ~42% down)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.20f),
                        0.18f to Color.Transparent,
                        0.42f to Color.Transparent,
                        0.68f to tokens.background.copy(alpha = 0.48f),
                        0.88f to tokens.background.copy(alpha = 0.92f),
                        1.0f to tokens.background,
                    ),
                ),
        )

        // Top floating bar (back circle left, share/download/more pill right)
        CenteredArtistContainer(maxWidth = contentMaxWidth) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 14.dp, start = HORIZONTAL_MARGIN, end = HORIZONTAL_MARGIN),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GlassCircleButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.back),
                    size = 44.dp,
                    iconSize = 24.dp,
                    active = false,
                    tokens = tokens,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                    reduceMotion = reduceMotion,
                    onClick = onBack,
                )

                Row(
                    modifier = Modifier
                        .artistGlass(
                            shape = RoundedCornerShape(GLASS_RADIUS_PILL),
                            fill = tokens.glassFill,
                            border = tokens.glassBorder,
                            hazeState = hazeState,
                            blurEnabled = blurEnabled,
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    HeroPillIconButton(
                        icon = Icons.Rounded.IosShare,
                        contentDescription = stringResource(R.string.share),
                        tint = tokens.onBackground,
                        onClick = onShare,
                    )
                    HeroPillIconButton(
                        icon = Icons.Rounded.Download,
                        contentDescription = stringResource(R.string.download),
                        tint = tokens.onBackground,
                        onClick = onDownload,
                    )
                    HeroPillIconButton(
                        icon = Icons.Rounded.MoreHoriz,
                        contentDescription = stringResource(R.string.artist_more_options),
                        tint = tokens.onBackground,
                        onClick = onMore,
                    )
                }
            }
        }

        // Bottom-left title + monthly listeners
        val monthlyText = page.monthlyListenerCount?.trim()?.takeIf { it.isNotEmpty() }
        val metaLine = when {
            monthlyText == null -> stringResource(R.string.artist_label)
            monthlyText.contains("monthly", ignoreCase = true) ->
                stringResource(R.string.artist_label_with_listeners, monthlyText)
            else -> stringResource(
                R.string.artist_label_with_listeners,
                stringResource(R.string.monthly_listeners, monthlyText),
            )
        }
        val titleSize: TextUnit = when {
            isCompact -> 34.sp
            page.title.length > 22 -> 36.sp
            else -> 44.sp
        }
        val titleLineHeight: TextUnit = when {
            isCompact -> 38.sp
            page.title.length > 22 -> 40.sp
            else -> 50.sp
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 26.dp),
        ) {
            CenteredArtistContainer(maxWidth = contentMaxWidth) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HORIZONTAL_MARGIN),
                ) {
                    Text(
                        text = page.title,
                        color = tokens.onBackground,
                        fontSize = titleSize,
                        lineHeight = titleLineHeight,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.4).sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = metaLine,
                        color = tokens.secondary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroPillIconButton(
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
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp),
        )
    }
}

// ── 2. Action Row ───────────────────────────────────────────────────────────

@Composable
private fun ArtistActionRow(
    isPlaying: Boolean,
    shuffleOn: Boolean,
    isFollowed: Boolean,
    hasSongs: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onPlayToggle: () -> Unit,
    onShuffleToggle: () -> Unit,
    onRadio: () -> Unit,
    onFollowToggle: () -> Unit,
) {
    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = HORIZONTAL_MARGIN,
                end = HORIZONTAL_MARGIN,
                top = 4.dp,
                bottom = 20.dp,
            ),
        horizontalArrangement = Arrangement.spacedBy(ACTION_GAP),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Wide accent Play/Pause pill
        Row(
            modifier = Modifier
                .weight(1f)
                .height(ACTION_HEIGHT)
                .pressScale(playPressed, targetScale = 0.98f, reduceMotion = reduceMotion)
                .clip(RoundedCornerShape(GLASS_RADIUS_PILL))
                .background(tokens.accent)
                .border(1.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(GLASS_RADIUS_PILL))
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

        GlassCircleButton(
            icon = Icons.Rounded.Shuffle,
            contentDescription = stringResource(R.string.shuffle),
            size = ACTION_HEIGHT,
            iconSize = 21.dp,
            active = shuffleOn,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onShuffleToggle,
        )
        GlassCircleButton(
            icon = Icons.Rounded.Radio,
            contentDescription = stringResource(R.string.start_radio),
            size = ACTION_HEIGHT,
            iconSize = 21.dp,
            active = false,
            enabled = hasSongs,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onRadio,
        )
        GlassCircleButton(
            icon = if (isFollowed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = stringResource(R.string.artist_like_and_follow),
            size = ACTION_HEIGHT,
            iconSize = 21.dp,
            active = isFollowed,
            tokens = tokens,
            hazeState = hazeState,
            blurEnabled = blurEnabled,
            reduceMotion = reduceMotion,
            onClick = onFollowToggle,
        )
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    size: Dp,
    iconSize: Dp,
    active: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState?,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val fill by animateColorAsState(
        targetValue = if (active) tokens.accentTint else tokens.glassFill,
        animationSpec = tween(if (reduceMotion) 10 else 180),
        label = "glass_circle_fill",
    )
    val border by animateColorAsState(
        targetValue = if (active) tokens.accent else tokens.glassBorder,
        animationSpec = tween(if (reduceMotion) 10 else 180),
        label = "glass_circle_border",
    )
    val tint by animateColorAsState(
        targetValue = when {
            !enabled -> tokens.onBackground.copy(alpha = 0.38f)
            active -> tokens.accent
            else -> tokens.onBackground
        },
        animationSpec = tween(if (reduceMotion) 10 else 180),
        label = "glass_circle_tint",
    )

    Box(
        modifier = Modifier
            .size(size)
            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
            .pressScale(pressed, targetScale = 0.93f, reduceMotion = reduceMotion)
            .artistGlass(
                shape = CircleShape,
                fill = fill,
                border = border,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics {
                this.contentDescription = contentDescription
                this.selected = active
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

// ── 3. Chip Row ─────────────────────────────────────────────────────────────

@Composable
private fun ArtistChipRow(
    chips: List<ArtistChip>,
    activeIndex: Int,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onChipClick: (ArtistChip) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = HORIZONTAL_MARGIN),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp),
    ) {
        itemsIndexed(chips, key = { _, chip -> chip.id.name }) { index, chip ->
            val selected = index == activeIndex
            val bg by animateColorAsState(
                targetValue = if (selected) tokens.accent else tokens.glassFill,
                animationSpec = tween(if (reduceMotion) 10 else 200),
                label = "chip_bg",
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) Color.Transparent else tokens.glassBorder,
                animationSpec = tween(if (reduceMotion) 10 else 200),
                label = "chip_border",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) tokens.onAccent else tokens.onBackground.copy(alpha = 0.86f),
                animationSpec = tween(if (reduceMotion) 10 else 200),
                label = "chip_fg",
            )
            Box(
                modifier = Modifier
                    .height(CHIP_HEIGHT)
                    .artistGlass(
                        shape = RoundedCornerShape(18.dp),
                        fill = bg,
                        border = borderColor,
                        hazeState = if (selected) null else hazeState,
                        blurEnabled = blurEnabled && !selected,
                    )
                    .clickable(role = Role.Tab) { onChipClick(chip) }
                    .padding(horizontal = 16.dp)
                    .semantics { this.selected = selected },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = chip.label,
                    color = fg,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
    }
}

// ── 4. Latest Release Card ──────────────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArtistLatestReleaseCard(
    item: ShelfItem,
    saved: Boolean?,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
    onToggleSave: (() -> Unit)?,
) {
    val shape = RoundedCornerShape(GLASS_RADIUS_CARD)
    val coverShape = RoundedCornerShape(GLASS_RADIUS_LATEST_COVER)
    val isSaved = saved == true

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = HORIZONTAL_MARGIN, end = HORIZONTAL_MARGIN, bottom = SECTION_BOTTOM_SPACING)
            .artistGlass(
                shape = shape,
                fill = tokens.glassFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            )
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(LATEST_COVER_SIZE)
                .clip(coverShape)
                .background(tokens.glassStrongFill),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.artist_latest_release),
                color = tokens.accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (item.isExplicit == true) {
                    ArtistExplicitBadge(tokens)
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = item.title,
                    color = tokens.onBackground,
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.subtitle.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.subtitle,
                    color = tokens.secondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onToggleSave != null) {
            Spacer(Modifier.width(10.dp))
            GlassCircleButton(
                icon = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                contentDescription = stringResource(
                    if (isSaved) R.string.remove_from_library else R.string.add_to_library,
                ),
                size = LATEST_ADD_SIZE,
                iconSize = 20.dp,
                active = isSaved,
                tokens = tokens,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
                reduceMotion = reduceMotion,
                onClick = onToggleSave,
            )
        }
    }
}

// ── 5. Top Songs Card ───────────────────────────────────────────────────────

@Composable
private fun ArtistTopSongsSubCard(
    songs: List<Song>,
    startRank: Int,
    isCurrentRow: (Song) -> Boolean,
    isPlaying: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onRowClick: (Song) -> Unit,
    onRowMore: (Song) -> Unit,
    onRowSwipe: ((Song) -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .artistGlass(
                shape = RoundedCornerShape(GLASS_RADIUS_CARD),
                fill = tokens.glassFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            )
            .padding(8.dp),
    ) {
        songs.forEachIndexed { index, song ->
            val current = isCurrentRow(song)
            ArtistSongRow(
                rank = startRank + index,
                song = song,
                isCurrent = current,
                isPlaying = current && isPlaying,
                tokens = tokens,
                reduceMotion = reduceMotion,
                onClick = { onRowClick(song) },
                onMore = { onRowMore(song) },
                onSwipe = onRowSwipe?.let { cb -> { cb(song) } },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArtistWrappingGrid(
    items: List<ShelfItem>,
    cardSize: Dp,
    isCircular: Boolean,
    showPlayBadge: Boolean,
    horizontalPadding: Dp,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
) {
    FlowRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        items.forEach { item ->
            ArtistCarouselCard(
                item = item,
                cardSize = cardSize,
                isCircular = isCircular,
                showPlayBadge = showPlayBadge,
                tokens = tokens,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
                reduceMotion = reduceMotion,
                onClick = { onItemClick(item) },
                onLongPress = onItemLongPress?.let { { it(item) } },
            )
        }
    }
}

@Composable
private fun ArtistTopSongsCard(
    songs: List<Song>,
    isCurrentRow: (Song) -> Boolean,
    isPlaying: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onRowClick: (Song) -> Unit,
    onRowMore: (Song) -> Unit,
    onRowSwipe: ((Song) -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HORIZONTAL_MARGIN)
            .artistGlass(
                shape = RoundedCornerShape(GLASS_RADIUS_CARD),
                fill = tokens.glassFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            )
            .padding(8.dp),
    ) {
        songs.forEachIndexed { index, song ->
            val current = isCurrentRow(song)
            ArtistSongRow(
                rank = index + 1,
                song = song,
                isCurrent = current,
                isPlaying = current && isPlaying,
                tokens = tokens,
                reduceMotion = reduceMotion,
                onClick = { onRowClick(song) },
                onMore = { onRowMore(song) },
                onSwipe = onRowSwipe?.let { cb -> { cb(song) } },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArtistSongRow(
    rank: Int,
    song: Song,
    isCurrent: Boolean,
    isPlaying: Boolean,
    tokens: ArtistThemeTokens,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
    onSwipe: (() -> Unit)? = null,
) {
    val rowShape = RoundedCornerShape(GLASS_RADIUS_SONG_ROW)
    val rowContent: @Composable () -> Unit = {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(rowShape)
                .background(if (isCurrent) tokens.rowActiveFill else Color.Transparent)
                .clickable(onClick = onClick)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier.width(RANK_COLUMN_WIDTH),
                contentAlignment = Alignment.Center,
            ) {
                if (isPlaying) {
                    ArtistEqualizerBars(color = tokens.accent, reduceMotion = reduceMotion)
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
            Spacer(Modifier.width(10.dp))
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(SONG_COVER_SIZE)
                    .clip(RoundedCornerShape(GLASS_RADIUS_SONG_COVER))
                    .background(tokens.glassStrongFill),
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = song.title,
                    color = if (isCurrent) tokens.accent else tokens.onBackground,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (song.isExplicit == true) {
                        ArtistExplicitBadge(tokens)
                    }
                    Text(
                        text = song.artist,
                        color = tokens.secondary,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!song.durationText.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = song.durationText!!,
                    color = tokens.secondary,
                    fontSize = 13.sp,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .sizeIn(minWidth = 40.dp, minHeight = 44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onMore),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.more),
                    tint = tokens.secondary,
                    modifier = Modifier.size(20.dp),
                )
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
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
            content = { rowContent() },
        )
    } else {
        rowContent()
    }
}

@Composable
private fun ArtistEqualizerBars(
    color: Color,
    reduceMotion: Boolean,
) {
    if (reduceMotion) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.height(14.dp),
        ) {
            repeat(3) {
                Box(
                    Modifier
                        .width(3.dp)
                        .height(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(color),
                )
            }
        }
        return
    }
    val transition = rememberInfiniteTransition(label = "artist_eq")
    val heights = listOf(0, 200, 400).map { delay ->
        transition.animateFloat(
            initialValue = 4f,
            targetValue = 14f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 450, delayMillis = delay, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "eq_bar_$delay",
        )
    }
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(14.dp),
    ) {
        heights.forEach { barHeight ->
            Box(
                Modifier
                    .width(3.dp)
                    .height(barHeight.value.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color),
            )
        }
    }
}

@Composable
private fun ArtistExplicitBadge(tokens: ArtistThemeTokens) {
    Box(
        modifier = Modifier
            .size(15.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(tokens.explicitBg),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "E",
            color = tokens.onBackground,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 9.sp,
        )
    }
}

@Composable
private fun ArtistTopSongsSkeleton(tokens: ArtistThemeTokens) {
    Column(Modifier.padding(bottom = SECTION_BOTTOM_SPACING)) {
        ArtistSectionHeader(title = stringResource(R.string.top_songs), tokens = tokens)
        Spacer(Modifier.height(SECTION_HEADER_GAP))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = HORIZONTAL_MARGIN)
                .clip(RoundedCornerShape(GLASS_RADIUS_CARD))
                .background(tokens.glassFill)
                .border(1.dp, tokens.glassBorder, RoundedCornerShape(GLASS_RADIUS_CARD))
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            repeat(TOP_SONGS_PREVIEW_COUNT) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(RANK_COLUMN_WIDTH).height(12.dp).clip(RoundedCornerShape(4.dp)).background(tokens.glassStrongFill))
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(SONG_COVER_SIZE).clip(RoundedCornerShape(GLASS_RADIUS_SONG_COVER)).background(tokens.glassStrongFill))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(Modifier.fillMaxWidth(0.62f).height(14.dp).clip(RoundedCornerShape(6.dp)).background(tokens.glassStrongFill))
                        Box(Modifier.fillMaxWidth(0.38f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(tokens.glassFill))
                    }
                }
            }
        }
    }
}

// ── Section Header ──────────────────────────────────────────────────────────

@Composable
private fun ArtistSectionHeader(
    title: String,
    tokens: ArtistThemeTokens,
    horizontalPadding: Dp = HORIZONTAL_MARGIN,
    onShowAll: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = tokens.onBackground,
            fontSize = 22.sp,
            lineHeight = 27.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.55).sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        if (onShowAll != null) {
            Text(
                text = stringResource(R.string.show_all),
                color = tokens.quiet,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Button, onClick = onShowAll)
                    .padding(horizontal = 6.dp, vertical = 4.dp),
            )
        }
    }
}

// ── 6-10. Horizontal Carousels with right-edge fade ─────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArtistCarousel(
    items: List<ShelfItem>,
    cardSize: Dp,
    isCircular: Boolean,
    showPlayBadge: Boolean,
    horizontalPadding: Dp,
    gap: Dp,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: ((ShelfItem) -> Unit)?,
) {
    val carouselState = rememberLazyListState()
    val itemKeys = remember(items) { items.stableShelfComposeKeys() }
    val fadeWidthPx = with(LocalDensity.current) { CAROUSEL_FADE_WIDTH.toPx() }

    LazyRow(
        state = carouselState,
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(gap),
        flingBehavior = rememberSnapFlingBehavior(lazyListState = carouselState),
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawWithContent {
                drawContent()
                val start = (size.width - fadeWidthPx).coerceAtLeast(0f)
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
        itemsIndexed(items, key = { index, _ -> itemKeys[index] }) { _, item ->
            ArtistCarouselCard(
                item = item,
                cardSize = cardSize,
                isCircular = isCircular,
                showPlayBadge = showPlayBadge,
                tokens = tokens,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
                reduceMotion = reduceMotion,
                onClick = { onItemClick(item) },
                onLongPress = onItemLongPress?.let { { it(item) } },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ArtistCarouselCard(
    item: ShelfItem,
    cardSize: Dp,
    isCircular: Boolean,
    showPlayBadge: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)?,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val coverShape = if (isCircular) CircleShape else RoundedCornerShape(GLASS_RADIUS_COVER)

    Column(
        modifier = Modifier
            .width(cardSize)
            .pressScale(pressed, targetScale = 0.98f, reduceMotion = reduceMotion)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
                onLongClick = onLongPress,
            ),
        horizontalAlignment = if (isCircular) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        Box(
            modifier = Modifier
                .size(cardSize)
                .clip(coverShape)
                .background(tokens.glassStrongFill),
        ) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            if (showPlayBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .size(PLAY_BADGE_SIZE)
                        .artistGlass(
                            shape = CircleShape,
                            fill = Color.Black.copy(alpha = 0.36f),
                            border = Color.White.copy(alpha = 0.22f),
                            hazeState = hazeState,
                            blurEnabled = blurEnabled,
                            blurRadius = 18.dp,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(if (isCircular) 12.dp else 10.dp))
        Text(
            text = item.title,
            color = tokens.onBackground,
            fontSize = if (isCircular) 14.sp else 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = if (isCircular) 1 else 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = if (isCircular) TextAlign.Center else TextAlign.Start,
        )
        if (!isCircular && item.subtitle.isNotBlank()) {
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

// ── 11. About Card ──────────────────────────────────────────────────────────

@Composable
private fun ArtistAboutCard(
    artistName: String,
    bannerUrl: String?,
    bio: String?,
    facts: List<ArtistFact>,
    isFollowed: Boolean,
    notifyEnabled: Boolean,
    signature: ArtistSignature?,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onFollowToggle: () -> Unit,
    onBellToggle: () -> Unit,
) {
    var expanded by remember(bio) { mutableStateOf(false) }
    var clipped by remember(bio) { mutableStateOf(false) }
    val cardShape = RoundedCornerShape(GLASS_RADIUS_CARD)
    val followInteraction = remember { MutableInteractionSource() }
    val followPressed by followInteraction.collectIsPressedAsState()

    val followFill by animateColorAsState(
        targetValue = if (isFollowed) tokens.accentTint else tokens.glassFill,
        animationSpec = tween(if (reduceMotion) 10 else 200),
        label = "follow_fill",
    )
    val followBorder by animateColorAsState(
        targetValue = if (isFollowed) tokens.accent else tokens.glassBorder,
        animationSpec = tween(if (reduceMotion) 10 else 200),
        label = "follow_border",
    )
    val followText by animateColorAsState(
        targetValue = if (isFollowed) tokens.accent else tokens.onBackground,
        animationSpec = tween(if (reduceMotion) 10 else 200),
        label = "follow_text",
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = HORIZONTAL_MARGIN)
            .artistGlass(
                shape = cardShape,
                fill = tokens.glassFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
            ),
    ) {
        // Banner image fading into card
        if (bannerUrl != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clipToBounds(),
            ) {
                AsyncImage(
                    model = bannerUrl,
                    contentDescription = artistName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize(),
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                0.35f to Color.Transparent,
                                1.0f to tokens.background.copy(alpha = 0.90f),
                            ),
                        ),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = if (bannerUrl != null) 14.dp else 20.dp),
        ) {
            if (!bio.isNullOrBlank()) {
                Text(
                    text = bio,
                    color = tokens.onBackground.copy(alpha = 0.86f),
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    maxLines = if (expanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                    onTextLayout = { result -> if (!expanded) clipped = result.hasVisualOverflow },
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(
                            animationSpec = tween(if (reduceMotion) 10 else 220, easing = EASE_OUT_IOS),
                        ),
                )
                if (clipped || expanded) {
                    Text(
                        text = stringResource(if (expanded) R.string.artist_show_less else R.string.artist_read_more),
                        color = tokens.accent,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) { expanded = !expanded }
                            .padding(vertical = 4.dp),
                    )
                }
            }

            if (facts.isNotEmpty()) {
                Spacer(Modifier.height(if (!bio.isNullOrBlank()) 18.dp else 4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    facts.forEach { fact ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(GLASS_RADIUS_FACT))
                                .background(tokens.factFill)
                                .padding(12.dp),
                        ) {
                            Text(
                                text = fact.label,
                                color = tokens.secondary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = fact.value,
                                color = tokens.onBackground,
                                fontSize = 15.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(if (!bio.isNullOrBlank() || facts.isNotEmpty()) 18.dp else 4.dp))

            // Full-width Follow + 48dp glass Bell button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ACTION_GAP),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(ACTION_HEIGHT)
                        .pressScale(followPressed, targetScale = 0.98f, reduceMotion = reduceMotion)
                        .clip(RoundedCornerShape(GLASS_RADIUS_PILL))
                        .background(followFill)
                        .border(1.dp, followBorder, RoundedCornerShape(GLASS_RADIUS_PILL))
                        .clickable(
                            interactionSource = followInteraction,
                            indication = null,
                            role = Role.Button,
                            onClick = onFollowToggle,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(if (isFollowed) R.string.artist_following else R.string.artist_follow),
                        color = followText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }

                GlassCircleButton(
                    icon = if (notifyEnabled) Icons.Rounded.NotificationsActive else Icons.Rounded.NotificationsNone,
                    contentDescription = stringResource(R.string.artist_notify_new_releases),
                    size = ACTION_HEIGHT,
                    iconSize = 20.dp,
                    active = notifyEnabled,
                    tokens = tokens,
                    hazeState = hazeState,
                    blurEnabled = blurEnabled,
                    reduceMotion = reduceMotion,
                    onClick = onBellToggle,
                )
            }

            // Optional handwritten signature from user's configured signature API
            if (signature != null) {
                var loaded by remember(signature.imageUrl) { mutableStateOf(false) }
                val aspect = signature.aspect.coerceIn(0.4f, 6f)
                val sigTint = if (signature.format == "svg") {
                    androidx.compose.ui.graphics.ColorFilter.tint(tokens.onBackground)
                } else null
                AsyncImage(
                    model = signature.imageUrl,
                    contentDescription = artistName,
                    contentScale = ContentScale.Fit,
                    colorFilter = sigTint,
                    onState = { if (it is AsyncImagePainter.State.Success) loaded = true },
                    modifier = Modifier
                        .padding(top = if (loaded) 18.dp else 0.dp)
                        .height(if (loaded) 44.dp else 1.dp)
                        .aspectRatio(aspect),
                )
            }
        }
    }
}

// ── Sticky Floating Glass Header ────────────────────────────────────────────

@Composable
private fun ArtistStickyHeader(
    artistName: String,
    isPlaying: Boolean,
    isFollowed: Boolean,
    tokens: ArtistThemeTokens,
    hazeState: HazeState,
    blurEnabled: Boolean,
    reduceMotion: Boolean,
    onBackToTop: () -> Unit,
    onPlayToggle: () -> Unit,
    onFollowToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .height(52.dp)
            .artistGlass(
                shape = RoundedCornerShape(GLASS_RADIUS_STICKY),
                fill = tokens.stickyFill,
                border = tokens.glassBorder,
                hazeState = hazeState,
                blurEnabled = blurEnabled,
                blurRadius = 26.dp,
            )
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBackToTop),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.back),
                tint = tokens.onBackground,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = artistName,
            color = tokens.onBackground,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
        )
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(tokens.accent)
                .clickable(role = Role.Button, onClick = onPlayToggle),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                contentDescription = stringResource(if (isPlaying) R.string.pause else R.string.play),
                tint = tokens.onAccent,
                modifier = Modifier.size(20.dp),
            )
        }
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onFollowToggle),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (isFollowed) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = stringResource(R.string.artist_like_and_follow),
                tint = if (isFollowed) tokens.accent else tokens.onBackground,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// ── Bottom Sheet Helpers ────────────────────────────────────────────────────

@Composable
private fun SheetGrabHandle(tokens: ArtistThemeTokens) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, bottom = 6.dp)
            .width(36.dp)
            .height(4.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(tokens.onBackground.copy(alpha = 0.22f)),
    )
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tokens: ArtistThemeTokens,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tokens.onBackground,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            color = tokens.onBackground,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── Shelf Classification & Helpers ──────────────────────────────────────────

private val ARTIST_RELEASE_YEAR = Regex("""\b(19|20)\d{2}\b""")

private fun List<HomeShelf>.findTopRelease(): ShelfItem? =
    asSequence()
        .flatMap { it.items.asSequence() }
        .filter { it.browseId?.startsWith("MPRE") == true }
        .withIndex()
        .maxWithOrNull(
            compareBy<IndexedValue<ShelfItem>> {
                ARTIST_RELEASE_YEAR.find(it.value.subtitle)?.value?.toIntOrNull() ?: 0
            }.thenByDescending { it.index },
        )?.value

private fun classifyShelf(shelf: HomeShelf): ArtistShelfKind {
    val t = shelf.title.lowercase(Locale.ROOT)
    return when {
        "fans" in t || "also like" in t || "similar artist" in t || "related artist" in t ->
            ArtistShelfKind.FANS
        "single" in t || Regex("""\bep(s)?\b""").containsMatchIn(t) ->
            ArtistShelfKind.SINGLES
        "featured" in t || "appears on" in t ->
            ArtistShelfKind.FEATURED
        "playlist" in t ->
            ArtistShelfKind.PLAYLISTS
        "album" in t ->
            ArtistShelfKind.ALBUMS
        shelf.items.isNotEmpty() && shelf.items.all { it.browseId?.startsWith("UC") == true } ->
            ArtistShelfKind.FANS
        shelf.items.isNotEmpty() && shelf.items.all {
            it.browseId?.startsWith("VL") == true || it.browseId?.startsWith("PL") == true
        } -> ArtistShelfKind.PLAYLISTS
        else -> ArtistShelfKind.OTHER
    }
}

private fun resolveItemIndex(
    targetKey: String,
    hasActions: Boolean = true,
    hasChips: Boolean,
    hasLatestRelease: Boolean,
    shelves: List<ClassifiedShelf>,
): Int {
    val keys = mutableListOf("hero")
    if (hasActions) keys.add("actions")
    if (hasChips) keys.add("chips")
    if (hasLatestRelease) keys.add("latest_release")
    keys.add("s_popular")
    shelves.forEach { keys.add(it.key) }
    keys.add("s_about")
    return keys.indexOf(targetKey)
}

private fun chipKeyPrecedes(
    chipKey: Any,
    visibleKey: Any,
    chips: List<ArtistChip>,
    shelves: List<ClassifiedShelf>,
): Boolean {
    val order = mutableListOf<Any>("hero", "actions", "chips", "latest_release", "s_popular")
    shelves.forEach { order.add(it.key) }
    order.add("s_about")
    val c = order.indexOf(chipKey)
    val v = order.indexOf(visibleKey)
    return c in 0 until v
}
