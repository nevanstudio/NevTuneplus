// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.nevanstudio.nevtuneplus.data.model.CARD_ART_PX
import com.nevanstudio.nevtuneplus.data.model.ExploreArtistCard
import com.nevanstudio.nevtuneplus.data.model.ExploreRecommendation
import com.nevanstudio.nevtuneplus.data.model.HEADER_ART_PX
import com.nevanstudio.nevtuneplus.data.model.HomeShelf
import com.nevanstudio.nevtuneplus.data.model.MoodGenre
import com.nevanstudio.nevtuneplus.data.model.MoodGenreSection
import com.nevanstudio.nevtuneplus.data.model.PersonalizedExploreFeed
import com.nevanstudio.nevtuneplus.data.model.ROW_ART_PX
import com.nevanstudio.nevtuneplus.data.model.ShelfItem
import com.nevanstudio.nevtuneplus.data.model.UiState
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import com.nevanstudio.nevtuneplus.data.model.stableHomeShelfComposeKeys
import com.nevanstudio.nevtuneplus.sharedui.resources.*
import com.nevanstudio.nevtuneplus.ui.components.MessageState
import com.nevanstudio.nevtuneplus.ui.components.PAGE_GUTTER
import com.nevanstudio.nevtuneplus.ui.components.PullToRefresh
import com.nevanstudio.nevtuneplus.ui.components.ShimmerBox
import com.nevanstudio.nevtuneplus.ui.components.YouTubeMixArtworkBadge
import com.nevanstudio.nevtuneplus.ui.components.feedSkeleton
import com.nevanstudio.nevtuneplus.ui.motion.microPressScale
import com.nevanstudio.nevtuneplus.ui.motion.microRipple
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalizedExploreScreen(
    state: UiState<PersonalizedExploreFeed>,
    listState: LazyListState,
    onItemClick: (ShelfItem, String) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
    onArtistClick: (ExploreArtistCard) -> Unit,
    onCategoryClick: (MoodGenre) -> Unit,
    onToggleInterest: (String) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
) {
    var tunerExpanded by rememberSaveable { mutableStateOf(false) }
    var showFullCatalogue by rememberSaveable { mutableStateOf(false) }

    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = moodColumns(maxWidth)
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (showTitle) {
                    item(key = "explore:header") {
                        ExploreHeader(
                            feed = (state as? UiState.Success)?.data,
                            tunerExpanded = tunerExpanded,
                            onToggleTuner = { tunerExpanded = !tunerExpanded },
                        )
                    }
                }

                when (state) {
                    UiState.Loading -> item(key = "explore:loading") {
                        PersonalizedExploreSkeleton(columns)
                    }

                    is UiState.Error -> item(key = "explore:error") {
                        MessageState(
                            state.message,
                            actionLabel = stringResource(Res.string.retry),
                            onAction = onRetry,
                        )
                    }

                    is UiState.Success -> {
                        val feed = state.data
                        val showInterests = tunerExpanded || feed.tasteProfile.isNewListener
                        item(key = "explore:tuner") {
                            AnimatedVisibility(
                                visible = showInterests,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                TasteTunerPanel(
                                    interests = feed.tasteProfile.availableInterests,
                                    selected = feed.tasteProfile.selectedInterests.toSet(),
                                    onToggle = onToggleInterest,
                                    isNewListener = feed.tasteProfile.isNewListener,
                                )
                            }
                        }

                        feed.spotlight?.let { spotlight ->
                            item(key = "explore:spotlight") {
                                SpotlightHeroCard(
                                    recommendation = spotlight,
                                    onClick = { onItemClick(spotlight.item, "Spotlight") },
                                    onLongPress = { onItemLongPress(spotlight.item) },
                                )
                            }
                        }

                        if (feed.forYou.isNotEmpty()) {
                            item(key = "explore:for_you_header") {
                                ExploreSectionHeading(
                                    title = "Picked for Your Sound",
                                    subtitle = feed.tasteProfile.topGenres.take(2).joinToString(" · ").ifBlank {
                                        feed.tasteProfile.dominantVibe
                                    },
                                )
                            }
                            item(key = "explore:for_you_row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        items = feed.forYou,
                                        key = { it.item.videoId ?: it.item.browseId ?: it.item.title },
                                    ) { rec ->
                                        EditorialDiscoveryCard(
                                            recommendation = rec,
                                            onClick = { onItemClick(rec.item, "Picked for Your Sound") },
                                            onLongPress = { onItemLongPress(rec.item) },
                                        )
                                    }
                                }
                            }
                        }

                        if (feed.artistsInOrbit.isNotEmpty()) {
                            item(key = "explore:orbit_header") {
                                ExploreSectionHeading(
                                    title = "Artists in Your Orbit",
                                    subtitle = "Familiar anchors & voices circling your taste",
                                )
                            }
                            item(key = "explore:orbit_row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                ) {
                                    items(
                                        items = feed.artistsInOrbit,
                                        key = { it.browseId + "|" + it.name },
                                    ) { artist ->
                                        ArtistOrbitMedallion(
                                            artist = artist,
                                            onClick = { onArtistClick(artist) },
                                        )
                                    }
                                }
                            }
                        }

                        if (feed.freshReleases.isNotEmpty()) {
                            item(key = "explore:releases_header") {
                                ExploreSectionHeading(
                                    title = "Fresh Releases",
                                    subtitle = "New drops prioritized by your rotation",
                                )
                            }
                            item(key = "explore:releases_row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        items = feed.freshReleases,
                                        key = { "rel:" + (it.item.browseId ?: it.item.videoId ?: it.item.title) },
                                    ) { rec ->
                                        FreshReleaseCard(
                                            recommendation = rec,
                                            onClick = { onItemClick(rec.item, "Fresh Releases") },
                                            onLongPress = { onItemLongPress(rec.item) },
                                        )
                                    }
                                }
                            }
                        }

                        if (feed.hiddenGems.isNotEmpty()) {
                            item(key = "explore:gems_header") {
                                ExploreSectionHeading(
                                    title = "Hidden Gems & Unreleased Cuts",
                                    subtitle = "Unplayed deep cuts & raw uploads off the beaten path",
                                )
                            }
                            item(key = "explore:gems_grid") {
                                HiddenGemsCluster(
                                    gems = feed.hiddenGems,
                                    onItemClick = { item -> onItemClick(item, "Hidden Gems") },
                                    onItemLongPress = onItemLongPress,
                                )
                            }
                        }

                        if (feed.moodCollections.isNotEmpty()) {
                            item(key = "explore:moods_header") {
                                ExploreSectionHeading(
                                    title = "Mood Collections",
                                    subtitle = "Aligned to ${feed.tasteProfile.dominantVibe}",
                                )
                            }
                            item(key = "explore:moods_row") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = PAGE_GUTTER),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    items(
                                        items = feed.moodCollections,
                                        key = { "mood:" + it.browseId + "|" + it.params },
                                    ) { mood ->
                                        MoodGenreCard(
                                            item = mood,
                                            onClick = { onCategoryClick(mood) },
                                            modifier = Modifier.width(172.dp),
                                        )
                                    }
                                }
                            }
                        }

                        if (feed.genreExplorations.isNotEmpty()) {
                            item(key = "explore:genres_header") {
                                ExploreSectionHeading(
                                    title = "Genre Explorations",
                                    subtitle = "Scenes & sub-cultures ordered for your profile",
                                )
                            }
                            val genreRows = feed.genreExplorations.chunked(columns)
                            items(
                                items = genreRows,
                                key = { row -> "g:" + row.first().let { "${it.browseId}|${it.params}" } },
                            ) { row ->
                                MoodGenreRow(row = row, columns = columns, onCategoryClick = onCategoryClick)
                            }
                        }

                        val extraCategories = feed.allSections.flatMap(MoodGenreSection::items)
                            .distinctBy { it.browseId to it.params }
                        if (extraCategories.size > feed.moodCollections.size + feed.genreExplorations.size) {
                            item(key = "explore:all_toggle") {
                                CatalogueToggleRow(
                                    expanded = showFullCatalogue,
                                    totalCount = extraCategories.size,
                                    onToggle = { showFullCatalogue = !showFullCatalogue },
                                )
                            }
                            if (showFullCatalogue) {
                                val rows = extraCategories.chunked(columns)
                                items(
                                    items = rows,
                                    key = { row -> "all:" + row.first().let { "${it.browseId}|${it.params}" } },
                                ) { row ->
                                    MoodGenreRow(row = row, columns = columns, onCategoryClick = onCategoryClick)
                                }
                            }
                        }

                        if (feed.spotlight == null && feed.forYou.isEmpty() && extraCategories.isEmpty()) {
                            item(key = "explore:empty") {
                                MessageState(
                                    stringResource(Res.string.explore_empty),
                                    actionLabel = stringResource(Res.string.retry),
                                    onAction = onRetry,
                                )
                            }
                        }

                        item(key = "explore:bottom_spacer") { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExploreHeader(
    feed: PersonalizedExploreFeed?,
    tunerExpanded: Boolean,
    onToggleTuner: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = PAGE_GUTTER, end = PAGE_GUTTER, top = 8.dp, bottom = 14.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = stringResource(Res.string.explore),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (feed != null) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
                    border = BorderStroke(
                        1.dp,
                        if (tunerExpanded) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onToggleTuner),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (tunerExpanded) "Done" else "Tune Taste",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }

        if (feed != null) {
            Spacer(Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.76f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.75f),
                                    ),
                                ),
                            ),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = feed.tasteProfile.headline,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = feed.tasteProfile.subheadline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasteTunerPanel(
    interests: List<String>,
    selected: Set<String>,
    onToggle: (String) -> Unit,
    isNewListener: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.56f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(bottom = 16.dp),
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isNewListener) "Pick 2+ sounds to seed Explore" else "Adjust your active discovery seeds",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                interests.forEach { label ->
                    val isSelected = label in selected
                    Surface(
                        shape = CircleShape,
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        ),
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(role = Role.Checkbox, onClick = { onToggle(label) }),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SpotlightHeroCard(
    recommendation: ExploreRecommendation,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val item = recommendation.item
    val shape = RoundedCornerShape(26.dp)
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER)
            .padding(bottom = 18.dp)
            .height(232.dp)
            .clip(shape)
            .microPressScale(interaction)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f), shape)
            .combinedClickable(
                interactionSource = interaction,
                indication = microRipple(),
                onClick = onClick,
                onLongClick = onLongPress,
            ),
    ) {
        AsyncImage(
            model = item.thumbnailUrl.artworkAt(HEADER_ART_PX),
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        YouTubeMixArtworkBadge(
            title = item.title,
            browseId = item.browseId,
            modifier = Modifier.align(Alignment.TopEnd).padding(14.dp),
            size = 24.dp,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.22f),
                        0.45f to Color.Black.copy(alpha = 0.25f),
                        1f to Color.Black.copy(alpha = 0.88f),
                    ),
                ),
        )
        recommendation.badge?.let { badge ->
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.56f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
            ) {
                Text(
                    text = badge.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
        }
        Row(
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = recommendation.reason,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.subtitle.isNotBlank()) {
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.76f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
    }
}

@Composable
private fun ExploreSectionHeading(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = PAGE_GUTTER, end = PAGE_GUTTER, top = 14.dp, bottom = 10.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EditorialDiscoveryCard(
    recommendation: ExploreRecommendation,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val item = recommendation.item
    val shape = RoundedCornerShape(20.dp)
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.85f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f)),
        modifier = Modifier
            .width(158.dp)
            .height(228.dp)
            .clip(shape)
            .microPressScale(interaction)
            .combinedClickable(
                interactionSource = interaction,
                indication = microRipple(),
                onClick = onClick,
                onLongClick = onLongPress,
            ),
    ) {
        Column(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp),
            ) {
                AsyncImage(
                    model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )
                YouTubeMixArtworkBadge(
                    title = item.title,
                    browseId = item.browseId,
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp),
                    size = 18.dp,
                )
                recommendation.badge?.let { badge ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.62f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(8.dp),
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = recommendation.reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ArtistOrbitMedallion(
    artist: ExploreArtistCard,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(102.dp)
            .clip(RoundedCornerShape(16.dp))
            .microPressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = microRipple(),
                onClick = onClick,
            )
            .padding(vertical = 4.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .border(
                    width = if (artist.isFollowed) 2.dp else 1.dp,
                    color = if (artist.isFollowed) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                    shape = CircleShape,
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(fallbackMoodColor(artist.name).copy(alpha = 0.35f)),
        ) {
            if (!artist.thumbnailUrl.isNullOrBlank()) {
                AsyncImage(
                    model = artist.thumbnailUrl.artworkAt(ROW_ART_PX),
                    contentDescription = artist.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = artist.name.trim().take(2).uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = artist.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FreshReleaseCard(
    recommendation: ExploreRecommendation,
    onClick: () -> Unit,
    onLongPress: () -> Unit,
) {
    val item = recommendation.item
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .width(146.dp)
            .clip(shape)
            .microPressScale(interaction)
            .combinedClickable(
                interactionSource = interaction,
                indication = microRipple(),
                onClick = onClick,
                onLongClick = onLongPress,
            )
            .padding(bottom = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(shape)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.28f), shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        ) {
            AsyncImage(
                model = item.thumbnailUrl.artworkAt(CARD_ART_PX),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            YouTubeMixArtworkBadge(
                title = item.title,
                browseId = item.browseId,
                modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                size = 18.dp,
            )
            recommendation.badge?.let { badge ->
                Surface(
                    shape = CircleShape,
                    color = if (badge == "Artist Match") MaterialTheme.colorScheme.primary
                    else Color.Black.copy(alpha = 0.65f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (badge == "Artist Match") MaterialTheme.colorScheme.onPrimary else Color.White,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(7.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.subtitle.ifBlank { recommendation.reason },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HiddenGemsCluster(
    gems: List<ExploreRecommendation>,
    onItemClick: (ShelfItem) -> Unit,
    onItemLongPress: (ShelfItem) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER),
    ) {
        gems.chunked(2).forEach { pair ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                pair.forEach { rec ->
                    val shape = RoundedCornerShape(16.dp)
                    val interaction = remember { MutableInteractionSource() }
                    Surface(
                        shape = shape,
                        color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .microPressScale(interaction)
                            .combinedClickable(
                                interactionSource = interaction,
                                indication = microRipple(),
                                onClick = { onItemClick(rec.item) },
                                onLongClick = { onItemLongPress(rec.item) },
                            ),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp),
                        ) {
                            Box(Modifier.size(48.dp).clip(RoundedCornerShape(11.dp))) {
                                AsyncImage(
                                    model = rec.item.thumbnailUrl.artworkAt(ROW_ART_PX),
                                    contentDescription = rec.item.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                                )
                                YouTubeMixArtworkBadge(
                                    title = rec.item.title,
                                    browseId = rec.item.browseId,
                                    modifier = Modifier.align(Alignment.TopStart),
                                    size = 12.dp,
                                )
                            }
                            Spacer(Modifier.width(9.dp))
                            Column(Modifier.weight(1f)) {
                                rec.badge?.let { badge ->
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                    )
                                }
                                Text(
                                    text = rec.item.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = rec.item.subtitle.ifBlank { rec.reason },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CatalogueToggleRow(
    expanded: Boolean,
    totalCount: Int,
    onToggle: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PAGE_GUTTER, vertical = 10.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onToggle),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 11.dp),
        ) {
            Text(
                text = if (expanded) "Hide full catalogue" else "Explore all $totalCount moods & genres",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun PersonalizedExploreSkeleton(columns: Int) {
    Column(Modifier.padding(horizontal = PAGE_GUTTER)) {
        ShimmerBox(Modifier.fillMaxWidth().height(64.dp), RoundedCornerShape(20.dp))
        Spacer(Modifier.height(14.dp))
        ShimmerBox(Modifier.fillMaxWidth().height(232.dp), RoundedCornerShape(26.dp))
        Spacer(Modifier.height(18.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
            repeat(3) {
                ShimmerBox(Modifier.width(158.dp).height(216.dp), RoundedCornerShape(20.dp))
            }
        }
        Spacer(Modifier.height(18.dp))
        ExploreSkeletonRows(columns)
    }
}

/** Legacy Explore grid entry kept intact for desktop or direct catalogue views. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    state: UiState<List<MoodGenreSection>>,
    listState: LazyListState,
    onCategoryClick: (MoodGenre) -> Unit,
    onRetry: () -> Unit,
    refreshing: Boolean,
    onRefresh: () -> Unit,
    pullState: PullToRefreshState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    showTitle: Boolean = true,
) {
    PullToRefresh(
        refreshing = refreshing,
        onRefresh = onRefresh,
        state = pullState,
        modifier = modifier,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val columns = moodColumns(maxWidth)
            LazyColumn(
                state = listState,
                contentPadding = contentPadding,
                modifier = Modifier.fillMaxSize(),
            ) {
                if (showTitle) {
                    item(key = "explore:title") {
                        Text(
                            text = stringResource(Res.string.explore),
                            style = MaterialTheme.typography.displayLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(
                                start = PAGE_GUTTER,
                                end = PAGE_GUTTER,
                                top = 8.dp,
                                bottom = 14.dp,
                            ),
                        )
                    }
                }
                when (state) {
                    UiState.Loading -> item(key = "explore:loading") { ExploreSkeletonRows(columns) }
                    is UiState.Error -> item(key = "explore:error") {
                        MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
                    }
                    is UiState.Success -> {
                        val rows = state.data.flatMap(MoodGenreSection::items)
                            .distinctBy { it.browseId to it.params }
                            .chunked(columns)
                        if (rows.isEmpty()) {
                            item(key = "explore:empty") {
                                MessageState(
                                    stringResource(Res.string.explore_empty),
                                    actionLabel = stringResource(Res.string.retry),
                                    onAction = onRetry,
                                )
                            }
                        } else {
                            items(rows, key = { row -> row.first().let { "${it.browseId}|${it.params}" } }) { row ->
                                MoodGenreRow(row = row, columns = columns, onCategoryClick = onCategoryClick)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodGenreRow(
    row: List<MoodGenre>,
    columns: Int,
    onCategoryClick: (MoodGenre) -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MOOD_SPACING),
        modifier = Modifier
            .padding(horizontal = PAGE_GUTTER)
            .padding(bottom = MOOD_SPACING),
    ) {
        row.forEach { item ->
            MoodGenreCard(
                item = item,
                onClick = { onCategoryClick(item) },
                modifier = Modifier.weight(1f),
            )
        }
        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

@Composable
private fun MoodGenreCard(
    item: MoodGenre,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    MoodGenreSleeve(
        item = item,
        modifier = modifier
            .aspectRatio(MOOD_CARD_ASPECT)
            .clip(MOOD_CARD_SHAPE)
            .microPressScale(interaction)
            .clickable(
                interactionSource = interaction,
                indication = microRipple(),
                role = Role.Button,
                onClick = onClick,
            ),
    )
}

@Composable
fun MoodGenreSleeve(
    item: MoodGenre,
    modifier: Modifier = Modifier,
    titleStyle: TextStyle = MaterialTheme.typography.titleMedium,
) {
    val tone = remember(item.stripeColor, item.title) { moodTone(item) }
    Box(modifier = modifier.background(tone.stripe)) {
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth(1f - MOOD_STRIPE_FRACTION)
                .background(tone.placeholder),
        ) {
            item.thumbnailUrl?.let { artwork ->
                AsyncImage(
                    model = artwork,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = tone.duotone,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = .30f),
                        .48f to Color.Black.copy(alpha = .04f),
                        1f to Color.Black.copy(alpha = .36f),
                    ),
                ),
        )
        Text(
            text = item.title,
            style = titleStyle.copy(
                shadow = Shadow(Color.Black.copy(alpha = .35f), offset = Offset(0f, 1f), blurRadius = 6f),
            ),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

private class MoodTone(val stripe: Color, val placeholder: Color, val duotone: ColorFilter)

private fun moodTone(item: MoodGenre): MoodTone {
    val base = item.stripeColor?.let { Color(it.toInt()) } ?: fallbackMoodColor(item.title)
    val stripe = lerp(base, Color.Black, .08f)
    val shadow = lerp(base, Color.Black, .68f)
    val highlight = lerp(base, Color.White, .32f)
    return MoodTone(
        stripe = stripe,
        placeholder = lerp(shadow, highlight, .45f),
        duotone = duotone(shadow, highlight),
    )
}

private fun duotone(shadow: Color, highlight: Color): ColorFilter {
    fun channel(from: Float, to: Float): FloatArray {
        val span = to - from
        return floatArrayOf(span * .299f, span * .587f, span * .114f, 0f, from * 255f)
    }
    return ColorFilter.colorMatrix(
        ColorMatrix(
            channel(shadow.red, highlight.red) +
                channel(shadow.green, highlight.green) +
                channel(shadow.blue, highlight.blue) +
                floatArrayOf(0f, 0f, 0f, 1f, 0f),
        ),
    )
}

private fun fallbackMoodColor(title: String): Color = when ((title.hashCode() and Int.MAX_VALUE) % 8) {
    0 -> Color(0xFFCC6A55)
    1 -> Color(0xFFC07A92)
    2 -> Color(0xFF9C8AC0)
    3 -> Color(0xFF8090C8)
    4 -> Color(0xFFD0A060)
    5 -> Color(0xFF6A88B0)
    6 -> Color(0xFF7AAED0)
    else -> Color(0xFF86B890)
}

private val MOOD_SPACING = 12.dp
private val MOOD_CARD_SHAPE = RoundedCornerShape(22.dp)
const val MOOD_CARD_ASPECT = 1.42f
private const val MOOD_STRIPE_FRACTION = .34f
private val MOOD_MIN_CARD_WIDTH = 176.dp
private const val MOOD_MAX_COLUMNS = 4

internal fun moodColumns(available: Dp): Int {
    val row = available - PAGE_GUTTER * 2
    return ((row + MOOD_SPACING) / (MOOD_MIN_CARD_WIDTH + MOOD_SPACING)).toInt().coerceIn(2, MOOD_MAX_COLUMNS)
}

@Composable
private fun ExploreSkeletonRows(columns: Int) {
    Column(Modifier.padding(horizontal = PAGE_GUTTER)) {
        repeat(4) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MOOD_SPACING),
                modifier = Modifier.padding(bottom = MOOD_SPACING),
            ) {
                repeat(columns) {
                    ShimmerBox(Modifier.weight(1f).aspectRatio(MOOD_CARD_ASPECT), MOOD_CARD_SHAPE)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoodGenrePlaylistsScreen(
    title: String,
    state: UiState<List<HomeShelf>>,
    listState: LazyListState,
    onItemClick: (ShelfItem) -> Unit,
    onRetry: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val shelfKeys = remember(state) {
        (state as? UiState.Success)?.data?.stableHomeShelfComposeKeys().orEmpty()
    }
    LazyColumn(
        state = listState,
        contentPadding = contentPadding,
        modifier = modifier.fillMaxSize(),
    ) {
        item(key = "explore-feed:title:$title") {
            Text(
                text = title,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = PAGE_GUTTER, vertical = 8.dp),
            )
        }
        when (state) {
            UiState.Loading -> feedSkeleton()
            is UiState.Error -> item(key = "explore-feed:error") {
                MessageState(state.message, actionLabel = stringResource(Res.string.retry), onAction = onRetry)
            }
            is UiState.Success -> if (state.data.isEmpty()) {
                item(key = "explore-feed:empty") {
                    MessageState(
                        stringResource(Res.string.explore_empty),
                        actionLabel = stringResource(Res.string.retry),
                        onAction = onRetry,
                    )
                }
            } else {
                itemsIndexed(state.data, key = { index, _ -> shelfKeys[index] }) { _, shelf ->
                    Shelf(shelf = shelf, onItemClick = onItemClick)
                }
            }
        }
    }
}
