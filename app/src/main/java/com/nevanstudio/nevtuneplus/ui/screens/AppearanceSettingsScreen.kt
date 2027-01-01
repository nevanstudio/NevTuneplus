// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.data.lyrics.translationLanguageName
import com.nevanstudio.nevtuneplus.data.settings.AppFontChoice
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.settings.ThemeColorSource
import com.nevanstudio.nevtuneplus.data.settings.ThemeMode
import com.nevanstudio.nevtuneplus.ui.components.isGlassSupported
import com.nevanstudio.nevtuneplus.ui.screens.settings.rememberSettingsReduceMotion
import com.nevanstudio.nevtuneplus.ui.theme.GeomFont
import com.nevanstudio.nevtuneplus.ui.theme.SFProDisplay
import com.nevanstudio.nevtuneplus.ui.theme.ThemeColorPresets

@Composable
internal fun AppearanceSettingsScreen(
    windowWidth: Dp,
    onOpenCustomTheme: () -> Unit,
    onSpotifyCanvasAuth: () -> Unit,
    onLyricsSources: () -> Unit,
    onTranslationLanguage: () -> Unit,
) {
    val theme by AppSettings.themeMode.collectAsStateWithLifecycle()
    val amoled by AppSettings.amoledTheme.collectAsStateWithLifecycle()
    val colorSource by AppSettings.colorSource.collectAsStateWithLifecycle()
    val customColorScheme by AppSettings.customColorScheme.collectAsStateWithLifecycle()
    val useExactArtworkColors by AppSettings.useExactArtworkColors.collectAsStateWithLifecycle()
    val extractedAlbumSeed by AppSettings.extractedAlbumSeedColor.collectAsStateWithLifecycle()
    val fontChoice by AppSettings.fontChoice.collectAsStateWithLifecycle()
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceBlur by AppSettings.reduceDynamicBlur.collectAsStateWithLifecycle()
    val edgeBlur by AppSettings.progressiveScrollEdgeBlur.collectAsStateWithLifecycle()
    val liquidGlass by AppSettings.liquidGlass.collectAsStateWithLifecycle()
    val fullBleedArtwork by AppSettings.fullBleedArtwork.collectAsStateWithLifecycle()
    val animatedCanvas by AppSettings.animatedCanvas.collectAsStateWithLifecycle()
    val canvasOverCellular by AppSettings.canvasOverCellular.collectAsStateWithLifecycle()
    val legacyMeshGradient by AppSettings.legacyMeshGradient.collectAsStateWithLifecycle()
    val syncedLyrics by AppSettings.syncedLyrics.collectAsStateWithLifecycle()
    val lyricsBlur by AppSettings.lyricsBlur.collectAsStateWithLifecycle()
    val lyricsSources by AppSettings.lyricsSources.collectAsStateWithLifecycle()
    val translationLanguage by AppSettings.translationLanguage.collectAsStateWithLifecycle()
    val systemReduceMotion = rememberSettingsReduceMotion()
    val glassSupported = isGlassSupported()
    val locale = androidx.compose.ui.platform.LocalLocale.current.platformLocale

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = windowWidth.coerceAtMost(760.dp))
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 28.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
        LiveAppearancePreview(
            fontChoice = fontChoice,
            fullBleedArtwork = fullBleedArtwork,
            legacyMeshGradient = legacyMeshGradient,
            reduceAnimation = systemReduceMotion,
            reduceBlur = reduceBlur,
            liquidGlass = liquidGlass && glassSupported,
            syncedLyrics = syncedLyrics,
            lyricsBlur = lyricsBlur,
        )

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Colour")
            if (colorSource == ThemeColorSource.CUSTOM) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ThemeColorPresets.forEach { preset ->
                        val selected = customColorScheme == preset.id
                        PaletteDisc(
                            name = preset.displayName,
                            color = preset.primaryColor,
                            selected = selected,
                            onClick = { AppSettings.setCustomColorScheme(preset.id) },
                        )
                    }
                    PaletteDisc(
                        name = "Custom",
                        color = MaterialTheme.colorScheme.primary,
                        selected = customColorScheme.startsWith("custom_"),
                        custom = true,
                        onClick = onOpenCustomTheme,
                    )
                }
            }
            AppearanceSegmentedControl(
                options = listOf("Presets", "System", "Album art"),
                enabled = { index -> index != 1 || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S },
                selectedIndex = when (colorSource) {
                    ThemeColorSource.CUSTOM -> 0
                    ThemeColorSource.MONET -> 1
                    ThemeColorSource.ALBUM_ART -> 2
                },
                onSelect = { index ->
                    AppSettings.setColorSource(
                        when (index) {
                            1 -> ThemeColorSource.MONET
                            2 -> ThemeColorSource.ALBUM_ART
                            else -> ThemeColorSource.CUSTOM
                        },
                    )
                },
            )
            if (colorSource == ThemeColorSource.ALBUM_ART) {
                AppearanceCard {
                    AppearanceToggleRow(
                        title = "Use exact artwork colours",
                        subtitle = if (extractedAlbumSeed != null) {
                            "Keep the dominant colour close to the cover"
                        } else {
                            "Play a track to preview its cover colours"
                        },
                        checked = useExactArtworkColors,
                        onCheckedChange = AppSettings::setUseExactArtworkColors,
                    )
                }
            }
            if (colorSource == ThemeColorSource.MONET && Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                Text(
                    text = "System colours need Android 12 or later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Theme and type")
            AppearanceSegmentedControl(
                options = listOf("System", "Light", "Dark"),
                selectedIndex = ThemeMode.entries.indexOf(theme),
                onSelect = { AppSettings.setThemeMode(ThemeMode.entries[it]) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FontChoiceTile("NevTune+", GeomFont, AppFontChoice.AUDIFY, fontChoice, Modifier.weight(1f))
                FontChoiceTile("SF Pro", SFProDisplay, AppFontChoice.SF_PRO, fontChoice, Modifier.weight(1f))
                FontChoiceTile("System", FontFamily.Default, AppFontChoice.SYSTEM, fontChoice, Modifier.weight(1f))
                FontChoiceTile("Serif", FontFamily.Serif, AppFontChoice.SERIF, fontChoice, Modifier.weight(1f))
            }
            AppearanceCard {
                AppearanceToggleRow(
                    title = "AMOLED pitch black",
                    subtitle = "Pure black backgrounds and cards",
                    checked = amoled,
                    onCheckedChange = AppSettings::setAmoledTheme,
                    enabled = theme == ThemeMode.DARK || (theme == ThemeMode.SYSTEM && isSystemInDarkTheme()),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Motion and glass")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MotionSettingTile(
                        title = "Reduce animation",
                        checked = reduceAnimation,
                        subtitle = if (reduceAnimation) "Gradient stays still" else "Gradient drifts",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setReduceAnimation(!reduceAnimation) },
                    )
                    MotionSettingTile(
                        title = "Reduce blur",
                        checked = reduceBlur,
                        subtitle = if (reduceBlur) "Solid surfaces" else "Frosted surfaces",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setReduceDynamicBlur(!reduceBlur) },
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MotionSettingTile(
                        title = "Edge blur",
                        checked = edgeBlur,
                        subtitle = if (edgeBlur) "Soft scroll edges" else "Clear scroll edges",
                        modifier = Modifier.weight(1f),
                        onClick = { AppSettings.setProgressiveScrollEdgeBlur(!edgeBlur) },
                    )
                    MotionSettingTile(
                        title = "Liquid Glass",
                        checked = liquidGlass,
                        subtitle = if (!glassSupported) "Available on Android 12+" else if (reduceBlur) {
                            "Paused while blur is reduced"
                        } else if (liquidGlass) {
                            "On"
                        } else {
                            "Off"
                        },
                        modifier = Modifier.weight(1f),
                        enabled = glassSupported,
                        onClick = { AppSettings.setLiquidGlass(!liquidGlass) },
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Now playing")
            AppearanceCard {
                AppearanceToggleRow(
                    title = "Full-screen cover art",
                    subtitle = "Cover art fills the screen",
                    checked = fullBleedArtwork,
                    onCheckedChange = AppSettings::setFullBleedArtwork,
                )
                AppearanceToggleRow(
                    title = "Animated cover art",
                    subtitle = "Show looping art when available",
                    checked = animatedCanvas,
                    onCheckedChange = AppSettings::setAnimatedCanvas,
                )
                AppearanceToggleRow(
                    title = "Animate on mobile data",
                    subtitle = if (animatedCanvas) "Uses mobile data" else "Turn on animated cover art first",
                    checked = canvasOverCellular,
                    enabled = animatedCanvas,
                    onCheckedChange = AppSettings::setCanvasOverCellular,
                )
                AppearanceToggleRow(
                    title = "Legacy mesh gradient",
                    subtitle = "Show drifting colour blobs",
                    checked = legacyMeshGradient,
                    onCheckedChange = AppSettings::setLegacyMeshGradient,
                )
                AppearanceLinkRow(
                    title = "Spotify Canvas",
                    subtitle = "Set up",
                    onClick = onSpotifyCanvasAuth,
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AppearanceSectionHeading("Lyrics")
            AppearanceCard {
                AppearanceToggleRow(
                    title = "Synced lyrics",
                    subtitle = "Words light up as they are sung",
                    checked = syncedLyrics,
                    onCheckedChange = AppSettings::setSyncedLyrics,
                )
                AppearanceToggleRow(
                    title = "Blur unfocused lines",
                    subtitle = "Keep attention on the current line",
                    checked = lyricsBlur,
                    onCheckedChange = AppSettings::setLyricsBlur,
                )
                AppearanceLinkRow(
                    title = "Lyrics sources",
                    subtitle = "${lyricsSources.size} ${if (lyricsSources.size == 1) "source" else "sources"}",
                    onClick = onLyricsSources,
                )
                AppearanceLinkRow(
                    title = "Translation language",
                    subtitle = if (translationLanguage.isBlank()) {
                        "Follows the app language"
                    } else {
                        translationLanguageName(translationLanguage, locale)
                    },
                    onClick = onTranslationLanguage,
                )
            }
        }
    }
    }
}

@Composable
private fun LiveAppearancePreview(
    fontChoice: AppFontChoice,
    fullBleedArtwork: Boolean,
    legacyMeshGradient: Boolean,
    reduceAnimation: Boolean,
    reduceBlur: Boolean,
    liquidGlass: Boolean,
    syncedLyrics: Boolean,
    lyricsBlur: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val previewHeight = maxOf(340.dp, 100.dp + 240.dp * fontScale)
    val selectedFont = when (fontChoice) {
        AppFontChoice.AUDIFY -> GeomFont
        AppFontChoice.SF_PRO -> SFProDisplay
        AppFontChoice.SYSTEM -> FontFamily.Default
        AppFontChoice.SERIF -> FontFamily.Serif
    }
    val transition = rememberInfiniteTransition(label = "appearancePreviewDisc")
    val discRotation = if (reduceAnimation) {
        0f
    } else {
        val rotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "appearancePreviewDiscRotation",
        )
        rotation
    }
    val shape = RoundedCornerShape(32.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(previewHeight)
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outline.copy(alpha = 0.55f), shape),
    ) {
        if (legacyMeshGradient) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (fullBleedArtwork) 156.dp else 176.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                colors.primary.copy(alpha = 0.82f),
                                colors.background.copy(alpha = 0.7f),
                                colors.surface,
                            ),
                        ),
                    ),
            )
        }
        if (!fullBleedArtwork) {
            Box(
                modifier = Modifier
                    .padding(start = 20.dp, top = 18.dp)
                    .size(132.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.linearGradient(listOf(colors.primary, colors.background, colors.surface)),
                    ),
            )
        }
        Box(
            modifier = Modifier
                .align(if (fullBleedArtwork) Alignment.TopCenter else Alignment.TopStart)
                .padding(
                    start = if (fullBleedArtwork) 0.dp else 36.dp,
                    top = if (fullBleedArtwork) 22.dp else 30.dp,
                )
                .size(112.dp)
                .rotate(if (reduceAnimation) 0f else discRotation)
                .clip(CircleShape)
                .background(
                    Brush.sweepGradient(
                        listOf(colors.background, colors.onSurfaceVariant, colors.surface, colors.onSurfaceVariant, colors.background),
                    ),
                )
                .border(3.dp, colors.background, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(colors.primary)
                    .border(4.dp, colors.background, CircleShape),
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 24.dp, end = 24.dp, top = 164.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            PreviewLyricLine("This is your live preview", selectedFont, blurred = lyricsBlur)
            Text(
                text = if (syncedLyrics) "Your lyrics light up here" else "Lyrics preview is paused",
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = selectedFont, fontSize = 20.sp),
                color = if (syncedLyrics) colors.primary else colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            PreviewLyricLine("Change anything below", selectedFont, blurred = lyricsBlur)
        }

        val navShape = RoundedCornerShape(28.dp)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(navShape)
                .background(
                    when {
                        reduceBlur -> colors.surface
                        liquidGlass -> colors.surface.copy(alpha = 0.72f)
                        else -> colors.surface.copy(alpha = 0.94f)
                    },
                )
                .border(
                    if (liquidGlass && !reduceBlur) 1.dp else 0.dp,
                    if (liquidGlass && !reduceBlur) colors.onSurface.copy(alpha = 0.24f) else Color.Transparent,
                    navShape,
                )
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf("Home", "Explore", "Library").forEachIndexed { index, label ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = selectedFont, fontSize = 14.sp),
                    color = if (index == 0) colors.primary else colors.onSurface,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PreviewLyricLine(text: String, font: FontFamily, blurred: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = font, fontSize = 18.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (blurred) 0.64f else 1f),
        modifier = if (blurred) Modifier.blur(2.dp) else Modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun PaletteDisc(
    name: String,
    color: Color,
    selected: Boolean,
    custom: Boolean = false,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(84.dp)
            .heightIn(min = 100.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { stateDescription = if (selected) "Selected" else "Not selected" },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .then(
                    if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    else Modifier.border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f), CircleShape),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (custom) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(BorderStroke(2.dp, MaterialTheme.colorScheme.outline), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(color),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape),
                    )
                }
            }
        }
        Text(
            text = name,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

@Composable
internal fun AppearanceSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    enabled: (Int) -> Boolean = { true },
    onSelect: (Int) -> Unit,
    maxLabelLines: Int = 1,
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .selectable(
                        selected = selected,
                        enabled = enabled(index),
                        role = Role.RadioButton,
                        onClick = { onSelect(index) },
                    )
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
                    color = when {
                        !enabled(index) -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                        selected -> MaterialTheme.colorScheme.onPrimary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = maxLabelLines,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun RowScope.FontChoiceTile(
    label: String,
    font: FontFamily,
    choice: AppFontChoice,
    selectedChoice: AppFontChoice,
    modifier: Modifier = Modifier,
) {
    val selected = choice == selectedChoice
    Column(
        modifier = modifier
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                RoundedCornerShape(22.dp),
            )
            .selectable(selected = selected, role = Role.RadioButton) {
                AppSettings.setFontChoice(choice)
            }
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Aa",
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = font, fontSize = 27.sp),
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
internal fun MotionSettingTile(
    title: String,
    checked: Boolean,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
    maxTitleLines: Int = 2,
    maxSubtitleLines: Int = 2,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = modifier
            .heightIn(min = 144.dp)
            .clip(shape)
            .background(
                if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)
                else MaterialTheme.colorScheme.surface,
            )
            .border(
                if (checked) 2.dp else 1.dp,
                if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                shape,
            )
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = { onClick() },
            )
            .semantics { stateDescription = if (enabled) if (checked) "On" else "Off" else subtitle }
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(
                    if (checked) {
                        Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.background))
                    } else {
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                MaterialTheme.colorScheme.surface,
                            ),
                        )
                    },
                )
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f), CircleShape),
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxTitleLines,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = maxSubtitleLines,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun AppearanceSectionHeading(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onSurface,
    )
}

@Composable
internal fun AppearanceCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(26.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        content()
    }
}

@Composable
internal fun AppearanceToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            modifier = Modifier.clearAndSetSemantics { },
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedBorderColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            ),
        )
    }
}

@Composable
internal fun AppearanceLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        androidx.compose.material3.Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
