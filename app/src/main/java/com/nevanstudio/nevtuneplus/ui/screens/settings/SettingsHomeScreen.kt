// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens.settings

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.model.Account
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.settings.AudioQuality
import com.nevanstudio.nevtuneplus.data.settings.ThemeMode
import com.nevanstudio.nevtuneplus.ui.navigation.AppRoute
import com.nevanstudio.nevtuneplus.ui.navigation.SettingsSection

/**
 * Screen 1 — Settings home (Figma node 24:183).
 * Uses dynamic theme tokens exclusively, preserves search & scroll across back navigation
 * and recreation, and never replays entrance animations on return.
 */
@Composable
internal fun SettingsHomeScreen(
    signedIn: Boolean,
    account: Account?,
    version: String,
    settingsEntryId: Long?,
    onBack: () -> Unit,
    onSignIn: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
    forceSkipEntrance: Boolean = false,
) {
    val wifiQuality by AppSettings.audioQualityWifi.collectAsStateWithLifecycle()
    val themeMode by AppSettings.themeMode.collectAsStateWithLifecycle()
    val reduceMotion = rememberSettingsReduceMotion()
    val focusManager = LocalFocusManager.current

    var searchFieldValue by rememberSaveable(settingsEntryId, stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(""))
    }
    val searchQuery = searchFieldValue.text
    val homeScrollState = rememberSaveable(settingsEntryId, saver = ScrollState.Saver) { ScrollState(0) }
    val searchScrollState = rememberSaveable(settingsEntryId, saver = ScrollState.Saver) { ScrollState(0) }
    var hasPlayedEntrance by rememberSaveable(settingsEntryId) { mutableStateOf(false) }

    val skipEntrance = forceSkipEntrance || hasPlayedEntrance
    LaunchedEffect(settingsEntryId) {
        hasPlayedEntrance = true
    }

    val isSearching = searchQuery.isNotBlank()
    val searchResults = remember(searchQuery) { SettingsSearchCatalog.filter(searchQuery) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
    ) {
        SettingsTopBar(onBack = onBack)

        Spacer(Modifier.height(8.dp))

        SettingsEntranceItem(
            delayMs = 0,
            reduceMotion = reduceMotion,
            skipEntrance = skipEntrance,
        ) {
            SettingsLargeTitle(title = "Settings")
        }

        Spacer(Modifier.height(16.dp))

        SettingsEntranceItem(
            delayMs = 40,
            reduceMotion = reduceMotion,
            skipEntrance = skipEntrance,
        ) {
            SettingsSearchBar(
                value = searchFieldValue,
                onValueChange = { searchFieldValue = it },
                onClear = {
                    searchFieldValue = TextFieldValue("")
                    focusManager.clearFocus()
                },
            )
        }

        Spacer(Modifier.height(20.dp))

        if (isSearching) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(searchScrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (searchResults.isEmpty()) {
                    Text(
                        text = stringResource(R.string.settings_search_empty, searchQuery.trim()),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 12.dp),
                    )
                } else {
                    SettingsNavGroupRows(
                        items = searchResults,
                        reduceMotion = reduceMotion,
                        onSelect = { item ->
                            focusManager.clearFocus()
                            onNavigate(item.route)
                        },
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(homeScrollState),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                SettingsEntranceItem(
                    delayMs = 80,
                    reduceMotion = reduceMotion,
                    skipEntrance = skipEntrance,
                ) {
                    SettingsProfileCard(
                        signedIn = signedIn,
                        account = account,
                        reduceMotion = reduceMotion,
                        onCardClick = { onNavigate(AppRoute.AccountScrobbling) },
                        onSignInClick = onSignIn,
                    )
                }

                SettingsEntranceItem(
                    delayMs = 120,
                    reduceMotion = reduceMotion,
                    skipEntrance = skipEntrance,
                ) {
                    SettingsNavCard {
                        SettingsNavRow(
                            icon = SettingsIcons.AudioQuality,
                            title = "Data usage & quality",
                            value = if (AppSettings.dataSaverEnabled.collectAsStateWithLifecycle().value) {
                                "Data Saver"
                            } else {
                                wifiQuality.homeValueLabel()
                            },
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.AUDIO_QUALITY)) },
                            reduceMotion = reduceMotion,
                        )
                        SettingsNavDivider()
                        SettingsNavRow(
                            icon = SettingsIcons.Playback,
                            title = "Playback",
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.PLAYBACK)) },
                            reduceMotion = reduceMotion,
                        )
                        SettingsNavDivider()
                        SettingsNavRow(
                            icon = SettingsIcons.Equalizer,
                            title = "Equalizer",
                            onClick = { onNavigate(AppRoute.Equalizer) },
                            reduceMotion = reduceMotion,
                        )
                    }
                }

                SettingsEntranceItem(
                    delayMs = 160,
                    reduceMotion = reduceMotion,
                    skipEntrance = skipEntrance,
                ) {
                    SettingsNavCard {
                        SettingsNavRow(
                            icon = SettingsIcons.Appearance,
                            title = "Appearance",
                            value = themeMode.homeValueLabel(),
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.APPEARANCE)) },
                            reduceMotion = reduceMotion,
                        )
                        SettingsNavDivider()
                        SettingsNavRow(
                            icon = SettingsIcons.LibraryStorage,
                            title = "Library & storage",
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.LIBRARY_STORAGE)) },
                            reduceMotion = reduceMotion,
                        )
                        SettingsNavDivider()
                        SettingsNavRow(
                            icon = SettingsIcons.ListenTogether,
                            title = "Listen together",
                            onClick = { onNavigate(AppRoute.ListenTogether) },
                            reduceMotion = reduceMotion,
                        )
                    }
                }

                SettingsEntranceItem(
                    delayMs = 200,
                    reduceMotion = reduceMotion,
                    skipEntrance = skipEntrance,
                ) {
                    SettingsNavCard {
                        SettingsNavRow(
                            icon = SettingsIcons.Advanced,
                            title = "Advanced",
                            onClick = { onNavigate(AppRoute.SettingsAdvanced) },
                            reduceMotion = reduceMotion,
                        )
                        SettingsNavDivider()
                        SettingsNavRow(
                            icon = SettingsIcons.About,
                            title = "About",
                            value = "v$version",
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.ABOUT)) },
                            reduceMotion = reduceMotion,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSearchBar(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onClear: () -> Unit,
) {
    val query = value.text
    val textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = 17.sp,
        fontWeight = FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .amoledSettingsOutline(RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = SettingsIcons.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "Search settings",
                    style = textStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = textStyle,
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = "Search settings" },
            )
        }

        if (query.isNotEmpty()) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.clear),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onClear,
                    ),
            )
        }
    }
}

@Composable
private fun SettingsProfileCard(
    signedIn: Boolean,
    account: Account?,
    reduceMotion: Boolean,
    onCardClick: () -> Unit,
    onSignInClick: () -> Unit,
) {
    val primaryTitle = if (signedIn) {
        account?.name?.takeIf { it.isNotBlank() }
            ?: account?.email?.takeIf { it.isNotBlank() }
            ?: stringResource(R.string.signed_in)
    } else {
        "Not signed in"
    }
    val secondarySubtitle = if (signedIn) {
        account?.email?.takeIf { it.isNotBlank() && it != primaryTitle }
            ?: "YouTube Music & scrobbling"
    } else {
        "Local session"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .clickable(role = Role.Button, onClick = onCardClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SettingsIcons.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = primaryTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = secondarySubtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (!signedIn) {
            val pillInteraction = remember { MutableInteractionSource() }
            val pillPressed by pillInteraction.collectIsPressedAsState()
            val pillScale by animateFloatAsState(
                targetValue = if (pillPressed && !reduceMotion) 0.97f else 1f,
                animationSpec = tween(durationMillis = 100, easing = LinearOutSlowInEasing),
                label = "signInPillScale",
            )
            Box(
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = pillScale
                        scaleY = pillScale
                    }
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(
                        interactionSource = pillInteraction,
                        indication = null,
                        role = Role.Button,
                        onClick = onSignInClick,
                    )
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Sign in",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 1,
                )
            }
        } else {
            Icon(
                imageVector = SettingsIcons.RowChevron,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

@Composable
private fun SettingsNavGroupRows(
    items: List<SettingsSearchItem>,
    reduceMotion: Boolean,
    onSelect: (SettingsSearchItem) -> Unit,
) {
    SettingsNavCard {
        items.forEachIndexed { index, item ->
            if (index > 0) SettingsNavDivider()
            SettingsNavRow(
                icon = item.icon,
                title = item.title,
                subtitle = item.parentLabel,
                onClick = { onSelect(item) },
                reduceMotion = reduceMotion,
            )
        }
    }
}

@Composable
private fun AudioQuality.homeValueLabel(): String = when (this) {
    AudioQuality.LOW -> stringResource(R.string.low)
    AudioQuality.MEDIUM -> stringResource(R.string.medium)
    AudioQuality.HIGH -> stringResource(R.string.high)
    AudioQuality.LOSSLESS -> stringResource(R.string.lossless)
}

@Composable
private fun ThemeMode.homeValueLabel(): String = when (this) {
    ThemeMode.SYSTEM -> stringResource(R.string.system)
    ThemeMode.LIGHT -> stringResource(R.string.light)
    ThemeMode.DARK -> stringResource(R.string.dark)
}
