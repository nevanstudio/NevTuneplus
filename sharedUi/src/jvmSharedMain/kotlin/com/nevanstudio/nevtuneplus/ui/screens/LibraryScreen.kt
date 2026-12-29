// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Lan
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Podcasts
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nevanstudio.nevtuneplus.data.YtMusicRepository
import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.data.model.LibraryPage
import com.nevanstudio.nevtuneplus.data.model.ROW_ART_PX
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.UiState
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import com.nevanstudio.nevtuneplus.data.model.stableShelfComposeKeys
import com.nevanstudio.nevtuneplus.data.settings.LibrarySort
import com.nevanstudio.nevtuneplus.sharedui.resources.*
import com.nevanstudio.nevtuneplus.ui.AppUi
import com.nevanstudio.nevtuneplus.ui.components.LIBRARY_GRID_SPACING
import com.nevanstudio.nevtuneplus.ui.components.MessageState
import com.nevanstudio.nevtuneplus.ui.components.PAGE_GUTTER
import com.nevanstudio.nevtuneplus.ui.components.PullToRefresh
import com.nevanstudio.nevtuneplus.ui.components.SHELF_CARD_WIDTH
import com.nevanstudio.nevtuneplus.ui.components.ShelfRow
import com.nevanstudio.nevtuneplus.ui.components.YouTubeMixArtworkBadge
import com.nevanstudio.nevtuneplus.ui.components.ShimmerBox
import com.nevanstudio.nevtuneplus.ui.components.contextClick
import com.nevanstudio.nevtuneplus.ui.components.libraryGrid
import com.nevanstudio.nevtuneplus.ui.components.longPressMenuClickable
import com.nevanstudio.nevtuneplus.ui.icons.NevTunePlusIcons
import com.nevanstudio.nevtuneplus.ui.motion.MotionTokens
import com.nevanstudio.nevtuneplus.ui.motion.microPressScale
import com.nevanstudio.nevtuneplus.ui.motion.microRipple
import com.nevanstudio.nevtuneplus.ui.player.PlayerSettings
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Top-level navigation filter for the Library hub. */
private enum class LibraryFilter {
    ALL,
    PLAYLISTS,
    ALBUMS,
    ARTISTS,
    PODCASTS,
    ON_DEVICE,
}

/** Internal model unifying platform folder links and Smart Playlists into one clean hub. */
private data class QuickHubEntry(
    val key: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val logo: DrawableResource? = null,
    val onClick: () -> Unit,
)

private const val LIBRARY_OVERVIEW_LIST_LIMIT = 5
private const val LIBRARY_OVERVIEW_SHELF_LIMIT = 6
private val TILE_CORNER = RoundedCornerShape(16.dp)
private val CARD_CORNER = RoundedCornerShape(14.dp)
private val ROW_ART_CORNER = RoundedCornerShape(10.dp)
private val ROW_CORNER = RoundedCornerShape(14.dp)
private val LIST_ART_SIZE = 50.dp
private val PLAYLISTS = YtMusicRepository.PLAYLISTS_SHELF

/**
 * Clean, foundation-first Library hub.
 *
 * Organized into calm, scannable sections with zero divider clutter:
 * - Compact header with Create / Import menu and List ↔ Grid view toggle
 * - Single-row category pills (`All`, `Playlists`, `Albums`, `Artists`, `Podcasts`, `On Device`)
 * - Symmetrical Quick Access tile grid for device folders, Spotify, and Smart Playlists
 * - Clean List (default) or Artwork Grid presentation for every collection
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    signedIn: Boolean,
    state: UiState<LibraryPage>,
    listState: LazyListState,
    onShelfItemClick: (ShelfItem) -> Unit,
    onShelfItemLongPress: (ShelfItem) -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)? = null,
    onShowAll: (HomeShelf) -> Unit,
    replay: @Composable () -> Unit,
    onSignIn: () -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues,
    links: List<LibraryLink>,
    deviceItems: List<ShelfItem>,
    deviceEmptyText: String,
    showTitle: Boolean = true,
    onSmartPlaylists: (() -> Unit)? = null,
) {
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val reduceAnimation by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val onDeviceLabel = stringResource(Res.string.on_device)
    val smartPlaylistsLabel = stringResource(Res.string.smart_playlists)
    val smartPlaylistsSubtitle = stringResource(Res.string.smart_playlists_subtitle)

    var selectedFilter by rememberSaveable { mutableStateOf(LibraryFilter.ALL) }
    var isGridView by rememberSaveable { mutableStateOf(false) }

    val loadedShelves = (state as? UiState.Success)?.data?.shelves.orEmpty()
    val playlistsShelf = remember(loadedShelves, pinnedPlaylists) {
        (loadedShelves.firstOrNull { it.title == PLAYLISTS } ?: HomeShelf(PLAYLISTS, emptyList()))
            .pinnedFirst(pinnedPlaylists)
    }
    val albumShelves = remember(loadedShelves) {
        loadedShelves.filter { it.title.equals("Albums", ignoreCase = true) }
    }
    val artistShelves = remember(loadedShelves) {
        loadedShelves.filter { isArtistShelf(it.title) }
    }
    val podcastShelves = remember(loadedShelves) {
        loadedShelves.filter { it.title.equals("Podcasts", ignoreCase = true) }
    }
    val otherShelves = remember(loadedShelves) {
        loadedShelves.filter { shelf ->
            shelf.title != PLAYLISTS &&
                !shelf.title.equals("Albums", ignoreCase = true) &&
                !isArtistShelf(shelf.title) &&
                !shelf.title.equals("Podcasts", ignoreCase = true)
        }
    }

    val quickHubEntries = remember(links, onSmartPlaylists, smartPlaylistsLabel, smartPlaylistsSubtitle) {
        buildList {
            links.forEach { link ->
                add(
                    QuickHubEntry(
                        key = link.item.browseId ?: link.item.title,
                        title = link.item.title,
                        subtitle = link.item.subtitle,
                        icon = link.icon,
                        logo = link.logo,
                        onClick = { onShelfItemClick(link.item) },
                    ),
                )
            }
            if (onSmartPlaylists != null) {
                add(
                    QuickHubEntry(
                        key = "app:smart-playlists",
                        title = smartPlaylistsLabel,
                        subtitle = smartPlaylistsSubtitle,
                        icon = Icons.Rounded.AutoAwesome,
                        onClick = onSmartPlaylists,
                    ),
                )
            }
        }
    }

    val hasOnDeviceSection = quickHubEntries.isNotEmpty() || deviceItems.isNotEmpty()
    val availableFilters = remember(
        signedIn,
        playlistsShelf.items.size,
        albumShelves.size,
        artistShelves.size,
        podcastShelves.size,
        hasOnDeviceSection,
    ) {
        buildList {
            add(LibraryFilter.ALL)
            if (signedIn || playlistsShelf.items.isNotEmpty()) add(LibraryFilter.PLAYLISTS)
            if (albumShelves.any { it.items.isNotEmpty() }) add(LibraryFilter.ALBUMS)
            if (artistShelves.any { it.items.isNotEmpty() }) add(LibraryFilter.ARTISTS)
            if (podcastShelves.any { it.items.isNotEmpty() }) add(LibraryFilter.PODCASTS)
            if (hasOnDeviceSection) add(LibraryFilter.ON_DEVICE)
        }
    }

    LaunchedEffect(availableFilters) {
        if (selectedFilter !in availableFilters) {
            selectedFilter = LibraryFilter.ALL
        }
    }

    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = (contentPadding.calculateTopPadding() - if (showTitle) 8.dp else 0.dp).coerceAtLeast(0.dp),
                bottom = contentPadding.calculateBottomPadding() + 12.dp,
            ),
        ) {
            if (showTitle) {
                item(key = "library:header") {
                    LibraryHeader(
                        listState = listState,
                        reduceAnimation = reduceAnimation,
                        isGridView = isGridView,
                        onToggleView = { isGridView = !isGridView },
                        onNewPlaylist = onNewPlaylist,
                        onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                    )
                }
            }

            if (availableFilters.size > 1 || !showTitle) {
                item(key = "library:filters") {
                    LibraryFilterBar(
                        filters = availableFilters,
                        selected = selectedFilter,
                        onSelect = { selectedFilter = it },
                        showActions = !showTitle,
                        isGridView = isGridView,
                        onToggleView = { isGridView = !isGridView },
                        onNewPlaylist = onNewPlaylist,
                        onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                    )
                }
            }

            when (selectedFilter) {
                LibraryFilter.ALL -> {
                    if (quickHubEntries.isNotEmpty()) {
                        item(key = "library:quick-hub") {
                            LibraryQuickAccessGrid(
                                entries = quickHubEntries,
                                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
                            )
                        }
                    }

                    if (!signedIn) {
                        item(key = "library:sign-in") {
                            LibrarySignInCard(
                                onSignIn = onSignIn,
                                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
                            )
                        }
                        if (deviceItems.isNotEmpty()) {
                            libraryCollectionSection(
                                keyPrefix = "all:device",
                                shelf = HomeShelf(title = onDeviceLabel, items = deviceItems),
                                isGridView = isGridView,
                                isCircularArt = false,
                                pinnedPlaylists = emptyList(),
                                previewLimit = if (isGridView) LIBRARY_OVERVIEW_SHELF_LIMIT else LIBRARY_OVERVIEW_LIST_LIMIT,
                                onItemClick = onShelfItemClick,
                                onItemLongPress = onShelfItemLongPress,
                                onShowAll = { onShowAll(HomeShelf(title = onDeviceLabel, items = deviceItems)) },
                            )
                        }
                        item(key = "library:signed-out-playlists") {
                            Column(Modifier.padding(top = 20.dp)) {
                                LibrarySectionHeader(
                                    title = PLAYLISTS,
                                    count = 0,
                                )
                                LibraryEmptyPlaylistsCard(
                                    onNewPlaylist = onNewPlaylist,
                                    onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                                    modifier = Modifier.padding(horizontal = PAGE_GUTTER),
                                )
                            }
                        }
                        return@LazyColumn
                    }

                    when (state) {
                        is UiState.Loading -> libraryFoundationSkeleton(isGridView = isGridView)
                        is UiState.Error -> item(key = "library:error") {
                            MessageState(
                                state.message,
                                actionLabel = stringResource(Res.string.retry),
                                onAction = onRetry,
                            )
                        }
                        is UiState.Success -> {
                            // 1. Playlists (pinned first; clean empty action card when new)
                            if (playlistsShelf.items.isEmpty()) {
                                item(key = "library:empty-playlists") {
                                    Column(Modifier.padding(bottom = 24.dp)) {
                                        LibrarySectionHeader(title = PLAYLISTS, count = 0)
                                        LibraryEmptyPlaylistsCard(
                                            onNewPlaylist = onNewPlaylist,
                                            onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                                            modifier = Modifier.padding(horizontal = PAGE_GUTTER),
                                        )
                                    }
                                }
                            } else {
                                libraryCollectionSection(
                                    keyPrefix = "all:playlists",
                                    shelf = playlistsShelf,
                                    isGridView = isGridView,
                                    isCircularArt = false,
                                    pinnedPlaylists = pinnedPlaylists,
                                    previewLimit = if (isGridView) LIBRARY_OVERVIEW_SHELF_LIMIT else LIBRARY_OVERVIEW_LIST_LIMIT,
                                    onItemClick = onShelfItemClick,
                                    onItemLongPress = onShelfItemLongPress,
                                    onShowAll = { onShowAll(playlistsShelf) },
                                )
                            }

                            // 2. On Device saved releases (shown in overview only when populated)
                            if (deviceItems.isNotEmpty()) {
                                val onDeviceShelf = HomeShelf(title = onDeviceLabel, items = deviceItems)
                                libraryCollectionSection(
                                    keyPrefix = "all:device",
                                    shelf = onDeviceShelf,
                                    isGridView = isGridView,
                                    isCircularArt = false,
                                    pinnedPlaylists = emptyList(),
                                    previewLimit = if (isGridView) LIBRARY_OVERVIEW_SHELF_LIMIT else LIBRARY_OVERVIEW_LIST_LIMIT,
                                    onItemClick = onShelfItemClick,
                                    onItemLongPress = onShelfItemLongPress,
                                    onShowAll = { onShowAll(onDeviceShelf) },
                                )
                            }

                            // 3. Replay (renders nothing when user has insufficient history)
                            item(key = "library:replay") {
                                Box(Modifier.padding(bottom = 8.dp)) { replay() }
                            }

                            // 4. Albums, Artists, Subscriptions, Podcasts, and any extra shelves
                            (albumShelves + artistShelves + podcastShelves + otherShelves)
                                .filter { it.items.isNotEmpty() }
                                .forEach { shelf ->
                                    libraryCollectionSection(
                                        keyPrefix = "all:${shelf.title}",
                                        shelf = shelf,
                                        isGridView = isGridView,
                                        isCircularArt = isArtistShelf(shelf.title),
                                        pinnedPlaylists = emptyList(),
                                        previewLimit = if (isGridView) LIBRARY_OVERVIEW_SHELF_LIMIT else LIBRARY_OVERVIEW_LIST_LIMIT,
                                        onItemClick = onShelfItemClick,
                                        onItemLongPress = onShelfItemLongPress,
                                        onShowAll = { onShowAll(shelf) },
                                    )
                                }
                        }
                    }
                }

                LibraryFilter.PLAYLISTS -> {
                    item(key = "playlists:actions") {
                        LibraryPlaylistActionsRow(
                            onNewPlaylist = onNewPlaylist,
                            onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                            modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 10.dp),
                        )
                    }
                    if (!signedIn) {
                        item(key = "playlists:sign-in") {
                            LibrarySignInCard(
                                onSignIn = onSignIn,
                                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
                            )
                        }
                    } else if (state is UiState.Loading) {
                        libraryFoundationSkeleton(isGridView = isGridView)
                    } else if (state is UiState.Error) {
                        item(key = "playlists:error") {
                            MessageState(
                                state.message,
                                actionLabel = stringResource(Res.string.retry),
                                onAction = onRetry,
                            )
                        }
                    } else if (playlistsShelf.items.isEmpty()) {
                        item(key = "playlists:empty") {
                            LibraryEmptyPlaylistsCard(
                                onNewPlaylist = onNewPlaylist,
                                onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
                            )
                        }
                    } else {
                        libraryFullCollectionItems(
                            keyPrefix = "tab:playlists",
                            items = playlistsShelf.items,
                            isGridView = isGridView,
                            isCircularArt = false,
                            pinnedPlaylists = pinnedPlaylists,
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }

                LibraryFilter.ALBUMS -> {
                    albumShelves.filter { it.items.isNotEmpty() }.forEach { shelf ->
                        item(key = "tab:albums:header:${shelf.title}") {
                            LibrarySectionHeader(
                                title = shelf.title,
                                count = shelf.items.size,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        libraryFullCollectionItems(
                            keyPrefix = "tab:albums:${shelf.title}",
                            items = shelf.items,
                            isGridView = isGridView,
                            isCircularArt = false,
                            pinnedPlaylists = emptyList(),
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }

                LibraryFilter.ARTISTS -> {
                    artistShelves.filter { it.items.isNotEmpty() }.forEach { shelf ->
                        item(key = "tab:artists:header:${shelf.title}") {
                            LibrarySectionHeader(
                                title = shelf.title,
                                count = shelf.items.size,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        libraryFullCollectionItems(
                            keyPrefix = "tab:artists:${shelf.title}",
                            items = shelf.items,
                            isGridView = isGridView,
                            isCircularArt = true,
                            pinnedPlaylists = emptyList(),
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }

                LibraryFilter.PODCASTS -> {
                    podcastShelves.filter { it.items.isNotEmpty() }.forEach { shelf ->
                        item(key = "tab:podcasts:header:${shelf.title}") {
                            LibrarySectionHeader(
                                title = shelf.title,
                                count = shelf.items.size,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        libraryFullCollectionItems(
                            keyPrefix = "tab:podcasts:${shelf.title}",
                            items = shelf.items,
                            isGridView = isGridView,
                            isCircularArt = false,
                            pinnedPlaylists = emptyList(),
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }

                LibraryFilter.ON_DEVICE -> {
                    if (quickHubEntries.isNotEmpty()) {
                        item(key = "device:quick-hub") {
                            LibraryQuickAccessGrid(
                                entries = quickHubEntries,
                                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
                            )
                        }
                    }
                    item(key = "device:header") {
                        LibrarySectionHeader(
                            title = onDeviceLabel,
                            count = deviceItems.size,
                        )
                    }
                    if (deviceItems.isEmpty()) {
                        item(key = "device:empty") {
                            LibraryInfoCard(
                                icon = Icons.Rounded.Download,
                                text = deviceEmptyText,
                                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 4.dp),
                            )
                        }
                    } else {
                        libraryFullCollectionItems(
                            keyPrefix = "tab:device",
                            items = deviceItems,
                            isGridView = isGridView,
                            isCircularArt = false,
                            pinnedPlaylists = emptyList(),
                            onItemClick = onShelfItemClick,
                            onItemLongPress = onShelfItemLongPress,
                        )
                    }
                }
            }
        }
    }
}

/** Header row: bold Library title on the left, clean View toggle + Create button on the right. */
@Composable
private fun LibraryHeader(
    listState: LazyListState,
    reduceAnimation: Boolean,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(top = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.library),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .weight(1f)
                .graphicsLayer {
                    if (!reduceAnimation && listState.firstVisibleItemIndex == 0) {
                        translationY = listState.firstVisibleItemScrollOffset * 0.10f
                    }
                },
        )
        LibraryHeaderActions(
            isGridView = isGridView,
            onToggleView = onToggleView,
            onNewPlaylist = onNewPlaylist,
            onImportSpotifyPlaylist = onImportSpotifyPlaylist,
        )
    }
}

@Composable
private fun LibraryHeaderActions(
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)?,
) {
    var createMenuOpen by remember { mutableStateOf(false) }
    val viewInteraction = remember { MutableInteractionSource() }
    val addInteraction = remember { MutableInteractionSource() }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
            modifier = Modifier
                .size(40.dp)
                .microPressScale(viewInteraction)
                .clip(CircleShape)
                .clickable(
                    interactionSource = viewInteraction,
                    indication = microRipple(),
                    role = Role.Button,
                    onClick = onToggleView,
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isGridView) NevTunePlusIcons.ListView else NevTunePlusIcons.GridView,
                    contentDescription = stringResource(
                        if (isGridView) Res.string.switch_to_list_view else Res.string.switch_to_grid_view,
                    ),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                )
            }
        }

        Box {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .size(40.dp)
                    .microPressScale(addInteraction)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = addInteraction,
                        indication = microRipple(),
                        role = Role.Button,
                        onClick = {
                            if (onImportSpotifyPlaylist != null) {
                                createMenuOpen = true
                            } else {
                                onNewPlaylist()
                            }
                        },
                    ),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = NevTunePlusIcons.Plus,
                        contentDescription = stringResource(Res.string.new_playlist),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (onImportSpotifyPlaylist != null) {
                DropdownMenu(
                    expanded = createMenuOpen,
                    onDismissRequest = { createMenuOpen = false },
                    shape = RoundedCornerShape(16.dp),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.new_playlist)) },
                        leadingIcon = {
                            Icon(
                                imageVector = NevTunePlusIcons.Plus,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        onClick = {
                            createMenuOpen = false
                            onNewPlaylist()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(Res.string.import_spotify)) },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(Res.drawable.spotify_logo),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        },
                        onClick = {
                            createMenuOpen = false
                            onImportSpotifyPlaylist()
                        },
                    )
                }
            }
        }
    }
}

/** Single-row pill navigation for switching cleanly between Library sections. */
@Composable
private fun LibraryFilterBar(
    filters: List<LibraryFilter>,
    selected: LibraryFilter,
    onSelect: (LibraryFilter) -> Unit,
    showActions: Boolean,
    isGridView: Boolean,
    onToggleView: () -> Unit,
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(start = PAGE_GUTTER, end = if (showActions) 8.dp else PAGE_GUTTER),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            filters.forEach { filter ->
                val isSelected = filter == selected
                val container by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    animationSpec = tween(MotionTokens.CONTENT_TRANSITION_MS),
                    label = "libraryFilterBg",
                )
                val content by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    animationSpec = tween(MotionTokens.CONTENT_TRANSITION_MS),
                    label = "libraryFilterFg",
                )
                val label = when (filter) {
                    LibraryFilter.ALL -> "All"
                    LibraryFilter.PLAYLISTS -> stringResource(Res.string.playlists)
                    LibraryFilter.ALBUMS -> stringResource(Res.string.albums)
                    LibraryFilter.ARTISTS -> stringResource(Res.string.artists)
                    LibraryFilter.PODCASTS -> "Podcasts"
                    LibraryFilter.ON_DEVICE -> stringResource(Res.string.on_device)
                }
                Surface(
                    shape = CircleShape,
                    color = container,
                    border = if (isSelected) {
                        null
                    } else {
                        BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f))
                    },
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Tab) { onSelect(filter) },
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        ),
                        color = content,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 15.dp, vertical = 7.dp),
                    )
                }
            }
        }
        if (showActions) {
            Box(Modifier.padding(end = PAGE_GUTTER)) {
                LibraryHeaderActions(
                    isGridView = isGridView,
                    onToggleView = onToggleView,
                    onNewPlaylist = onNewPlaylist,
                    onImportSpotifyPlaylist = onImportSpotifyPlaylist,
                )
            }
        }
    }
}

/**
 * Symmetrical Quick Access tile grid for device folders, connected services,
 * and Smart Playlists. Adapts from 2 columns (phone) to 3–4 (tablet/desktop),
 * spanning any lone trailing tile cleanly so there are never empty holes.
 */
@Composable
private fun LibraryQuickAccessGrid(
    entries: List<QuickHubEntry>,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER),
    ) {
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 620.dp -> 3
            else -> 2
        }
        val rows = remember(entries, columns) { entries.chunked(columns) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val isSingleFullWidth = rowItems.size == 1 && columns > 1
                    rowItems.forEach { entry ->
                        QuickAccessTile(
                            entry = entry,
                            showTrailingChevron = isSingleFullWidth,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!isSingleFullWidth && rowItems.size < columns) {
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    entry: QuickHubEntry,
    showTrailingChevron: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        shape = TILE_CORNER,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        modifier = modifier
            .heightIn(min = 66.dp)
            .microPressScale(interactionSource, pressedScale = 0.97f)
            .clip(TILE_CORNER)
            .clickable(
                interactionSource = interactionSource,
                indication = microRipple(),
                role = Role.Button,
                onClick = entry.onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(
                        if (entry.logo != null) {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        } else {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (entry.logo != null) {
                    Icon(
                        painter = painterResource(entry.logo),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Icon(
                        imageVector = entry.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (entry.subtitle.isNotBlank()) {
                    Text(
                        text = entry.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (showTrailingChevron) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = NevTunePlusIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

/** Clean section heading with count pill and quiet Show all action. */
@Composable
private fun LibrarySectionHeader(
    title: String,
    count: Int? = null,
    onShowAll: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val displayTitle = localizeShelfTitle(title)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = displayTitle,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (count != null && count > 0) {
            Spacer(Modifier.width(8.dp))
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.weight(1f))
        if (onShowAll != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onShowAll),
            ) {
                Text(
                    text = stringResource(Res.string.show_all),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                )
            }
        }
    }
}

/** Emits a clean overview section in either List or horizontal Shelf Grid mode. */
private fun LazyListScope.libraryCollectionSection(
    keyPrefix: String,
    shelf: HomeShelf,
    isGridView: Boolean,
    isCircularArt: Boolean,
    pinnedPlaylists: List<String>,
    previewLimit: Int,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onShowAll: () -> Unit,
) {
    val visibleItems = shelf.items.take(previewLimit)
    val hasOverflow = shelf.items.size > previewLimit

    item(key = "$keyPrefix:header") {
        LibrarySectionHeader(
            title = shelf.title,
            count = shelf.items.size,
            onShowAll = onShowAll.takeIf { hasOverflow },
        )
    }

    if (isGridView) {
        item(key = "$keyPrefix:shelf") {
            val itemKeys = remember(visibleItems) { visibleItems.stableShelfComposeKeys() }
            ShelfRow(
                contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
                modifier = Modifier.padding(bottom = 24.dp),
            ) {
                itemsIndexed(visibleItems, key = { index, _ -> itemKeys[index] }) { _, item ->
                    ShelfCard(
                        item = item,
                        modifier = Modifier.width(SHELF_CARD_WIDTH).animateItem(),
                        onClick = { onItemClick(item) },
                        onLongPress = { onItemLongPress(item) },
                        isPinned = item.browseId != null && item.browseId in pinnedPlaylists,
                        shape = if (isCircularArt) CircleShape else CARD_CORNER,
                    )
                }
            }
        }
    } else {
        val itemKeys = visibleItems.stableShelfComposeKeys()
        itemsIndexed(
            items = visibleItems,
            key = { index, _ -> "$keyPrefix:row:${itemKeys[index]}" },
        ) { _, item ->
            LibraryListRow(
                item = item,
                isCircularArt = isCircularArt,
                isPinned = item.browseId != null && item.browseId in pinnedPlaylists,
                onClick = { onItemClick(item) },
                onLongPress = { onItemLongPress(item) },
                modifier = Modifier
                    .padding(horizontal = PAGE_GUTTER, vertical = 2.dp)
                    .animateItem(),
            )
        }
        item(key = "$keyPrefix:spacer") {
            Spacer(Modifier.height(22.dp))
        }
    }
}

/** Emits every item in a filtered category tab as either clean rows or responsive grid rows. */
private fun LazyListScope.libraryFullCollectionItems(
    keyPrefix: String,
    items: List<ShelfItem>,
    isGridView: Boolean,
    isCircularArt: Boolean,
    pinnedPlaylists: List<String>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
) {
    if (isGridView) {
        item(key = "$keyPrefix:grid") {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER)
                    .padding(bottom = 24.dp),
            ) {
                val spec = libraryGrid(maxWidth)
                val rows = remember(items, spec.columns) { items.chunked(spec.columns) }
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
                        ) {
                            rowItems.forEach { item ->
                                ShelfCard(
                                    item = item,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onItemClick(item) },
                                    onLongPress = { onItemLongPress(item) },
                                    isPinned = item.browseId != null && item.browseId in pinnedPlaylists,
                                    shape = if (isCircularArt) CircleShape else CARD_CORNER,
                                )
                            }
                            if (rowItems.size < spec.columns) {
                                repeat(spec.columns - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        val itemKeys = items.stableShelfComposeKeys()
        itemsIndexed(
            items = items,
            key = { index, _ -> "$keyPrefix:row:${itemKeys[index]}" },
        ) { _, item ->
            LibraryListRow(
                item = item,
                isCircularArt = isCircularArt,
                isPinned = item.browseId != null && item.browseId in pinnedPlaylists,
                onClick = { onItemClick(item) },
                onLongPress = { onItemLongPress(item) },
                modifier = Modifier
                    .padding(horizontal = PAGE_GUTTER, vertical = 2.dp)
                    .animateItem(),
            )
        }
        item(key = "$keyPrefix:spacer") {
            Spacer(Modifier.height(20.dp))
        }
    }
}

/** Airy, divider-free collection row with rounded/circular artwork and clear hierarchy. */
@Composable
private fun LibraryListRow(
    item: ShelfItem,
    isCircularArt: Boolean,
    isPinned: Boolean,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val artShape: Shape = if (isCircularArt) CircleShape else ROW_ART_CORNER
    val fallbackIcon = remember(item.browseId, isCircularArt) {
        when {
            item.browseId == "local:downloads" -> Icons.Rounded.Download
            item.browseId == "local:all" -> Icons.Rounded.Folder
            item.browseId == "local:cache" -> Icons.Rounded.Storage
            item.browseId == "local:webdav" -> Icons.Rounded.Cloud
            item.browseId == "local:smb" -> Icons.Rounded.Lan
            isCircularArt -> Icons.Rounded.Person
            item.browseId?.startsWith("MPRE") == true -> Icons.Rounded.Album
            item.browseId?.startsWith("MPSPP") == true -> Icons.Rounded.Podcasts
            else -> Icons.AutoMirrored.Rounded.QueueMusic
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(ROW_CORNER)
            .longPressMenuClickable(onClick = onClick, onLongClick = onLongPress)
            .contextClick(onLongPress)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(LIST_ART_SIZE)
                .clip(artShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            if (!item.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                YouTubeMixArtworkBadge(
                    title = item.title,
                    browseId = item.browseId,
                    modifier = Modifier.align(Alignment.TopStart),
                    size = 12.dp,
                )
            } else {
                Icon(
                    imageVector = fallbackIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isPinned) {
                    Icon(
                        imageVector = NevTunePlusIcons.Pin,
                        contentDescription = stringResource(Res.string.pinned),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (item.subtitle.isNotBlank()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = NevTunePlusIcons.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
            modifier = Modifier.size(18.dp),
        )
    }
}

/** Compact action pills shown at the top of the Playlists filter view. */
@Composable
private fun LibraryPlaylistActionsRow(
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onNewPlaylist),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = NevTunePlusIcons.Plus,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(Res.string.new_playlist),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
        if (onImportSpotifyPlaylist != null) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onImportSpotifyPlaylist),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.spotify_logo),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = stringResource(Res.string.import_spotify),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

/** Calm empty-playlists card offering New playlist and optional Spotify import. */
@Composable
private fun LibraryEmptyPlaylistsCard(
    onNewPlaylist: () -> Unit,
    onImportSpotifyPlaylist: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = TILE_CORNER,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.Button, onClick = onNewPlaylist)
                    .padding(vertical = 2.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = NevTunePlusIcons.Plus,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.new_playlist),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(Res.string.saved_to_youtube_music),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = NevTunePlusIcons.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp),
                )
            }
            if (onImportSpotifyPlaylist != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onImportSpotifyPlaylist),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            painter = painterResource(Res.drawable.spotify_logo),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = stringResource(Res.string.import_spotify),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}

/** Calm, modern sign-in card matching the foundation surface system. */
@Composable
private fun LibrarySignInCard(
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = NevTunePlusIcons.Library,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(Res.string.sign_in_youtube_music),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.library_sign_in_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onSignIn,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text(
                    text = stringResource(Res.string.sign_in),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

/** Quiet single-row info card for empty states (e.g. On Device with no downloads yet). */
@Composable
private fun LibraryInfoCard(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = TILE_CORNER,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Loading placeholders matching the new clean List / Grid layout. */
private fun LazyListScope.libraryFoundationSkeleton(isGridView: Boolean) {
    item(key = "library:skeleton:header") {
        ShimmerBox(
            modifier = Modifier
                .padding(horizontal = PAGE_GUTTER, vertical = 10.dp)
                .width(120.dp)
                .height(22.dp),
            shape = RoundedCornerShape(6.dp),
        )
    }
    if (isGridView) {
        item(key = "library:skeleton:grid") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER),
                horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            ) {
                repeat(2) {
                    Column(Modifier.weight(1f)) {
                        ShimmerBox(
                            modifier = Modifier.fillMaxWidth().height(150.dp),
                            shape = CARD_CORNER,
                        )
                        Spacer(Modifier.height(8.dp))
                        ShimmerBox(
                            modifier = Modifier.fillMaxWidth(0.72f).height(14.dp),
                            shape = RoundedCornerShape(4.dp),
                        )
                    }
                }
            }
        }
    } else {
        items(5, key = { "library:skeleton:row:$it" }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ShimmerBox(Modifier.size(LIST_ART_SIZE), ROW_ART_CORNER)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    ShimmerBox(Modifier.fillMaxWidth(0.56f).height(14.dp), RoundedCornerShape(4.dp))
                    Spacer(Modifier.height(7.dp))
                    ShimmerBox(Modifier.fillMaxWidth(0.34f).height(11.dp), RoundedCornerShape(4.dp))
                }
            }
        }
    }
}

/** One of the Library's folder rows: the page [item] opens, behind [icon]. */
/** [logo], when set, is drawn in place of [icon] — a service's own mark. */
data class LibraryLink(val item: ShelfItem, val icon: ImageVector, val logo: DrawableResource? = null)

/**
 * Everything a Library shelf's "Show all" opens onto — clean responsive grid
 * (or list via the inline toggle) with live pinning and sorting.
 */
@Composable
fun LibraryGridPage(
    shelf: HomeShelf,
    gridState: LazyGridState,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    onNewPlaylist: (() -> Unit)? = null,
) {
    val pinnedPlaylists by AppUi.host.pinnedPlaylists.collectAsStateWithLifecycle()
    val librarySort by AppUi.host.librarySort.collectAsStateWithLifecycle()
    val sortedShelf = shelf.pinnedFirst(pinnedPlaylists).sortedForLibrary(librarySort)
    val sortedItemKeys = remember(sortedShelf.items) { sortedShelf.items.stableShelfComposeKeys() }
    val isCircular = remember(shelf.title) { isArtistShelf(shelf.title) }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val grid = libraryGrid(maxWidth - PAGE_GUTTER * 2)
        LazyVerticalGrid(
            columns = GridCells.Fixed(grid.columns),
            state = gridState,
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(LIBRARY_GRID_SPACING),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(horizontal = PAGE_GUTTER),
        ) {
            if (onNewPlaylist != null) {
                item(key = "leading") {
                    NewShelfCard(
                        icon = NevTunePlusIcons.Plus,
                        label = stringResource(Res.string.new_playlist),
                        subtitle = stringResource(Res.string.saved_to_youtube_music),
                        onClick = onNewPlaylist,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            gridItemsIndexed(sortedShelf.items, key = { index, _ -> sortedItemKeys[index] }) { _, item ->
                ShelfCard(
                    item = item,
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    onClick = { onItemClick(item) },
                    onLongPress = { onItemLongPress(item) },
                    isPinned = item.browseId != null && item.browseId in pinnedPlaylists,
                    shape = if (isCircular) CircleShape else CARD_CORNER,
                )
            }
        }
    }
}

private fun isArtistShelf(title: String): Boolean {
    val trimmed = title.trim()
    return trimmed.equals("Artists", ignoreCase = true) ||
        trimmed.equals("Subscriptions", ignoreCase = true)
}

private fun HomeShelf.pinnedFirst(pinned: List<String>): HomeShelf {
    if (pinned.isEmpty()) return this
    val byId = items.filter { it.browseId != null }.associateBy { it.browseId }
    val pinnedItems = pinned.mapNotNull { byId[it] }
    if (pinnedItems.isEmpty()) return this
    val pinnedSet = pinnedItems.toSet()
    return copy(items = pinnedItems + items.filter { it !in pinnedSet })
}

private fun HomeShelf.sortedForLibrary(sort: LibrarySort): HomeShelf = when (sort) {
    LibrarySort.DEFAULT -> this
    LibrarySort.TITLE_ASC -> copy(items = items.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.title }))
    LibrarySort.TITLE_DESC -> copy(
        items = items.sortedWith(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.title }),
    )
}
