// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.media.AudioFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.NerdStats
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.data.settings.AutomixPerformanceMode
import com.nevanstudio.nevtuneplus.data.settings.OutputPcmMode
import com.nevanstudio.nevtuneplus.playback.AudioOutputStatus
import com.nevanstudio.nevtuneplus.playback.AudioRouting
import com.nevanstudio.nevtuneplus.ui.screens.settings.SettingsTopBar
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun PlaybackSettingsScreen(
    windowWidth: Dp,
    settingsEntryId: Long?,
    onBack: () -> Unit,
    onEqualizer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberSaveable(settingsEntryId, saver = androidx.compose.foundation.ScrollState.Saver) {
        androidx.compose.foundation.ScrollState(0)
    }
    val outputStatus by AudioOutputStatus.current.collectAsStateWithLifecycle()
    val playingFormat by NerdStats.current.collectAsStateWithLifecycle()
    val outputPcmMode by AppSettings.outputPcmMode.collectAsStateWithLifecycle()
    val preferUsbDac by AppSettings.preferUsbDac.collectAsStateWithLifecycle()
    val loudnessNormalization by AppSettings.loudnessNormalization.collectAsStateWithLifecycle()
    val loudnessOffOnSpeaker by AppSettings.loudnessOffOnSpeaker.collectAsStateWithLifecycle()
    val preferMusicOnly by AppSettings.preferMusicOnly.collectAsStateWithLifecycle()
    val automixEnabled by AppSettings.smartFadeEnabled.collectAsStateWithLifecycle()
    val automixPerformance by AppSettings.automixPerformanceMode.collectAsStateWithLifecycle()
    val crossfadeSeconds by AppSettings.crossfadeSeconds.collectAsStateWithLifecycle()
    val skipSilence by AppSettings.skipSilence.collectAsStateWithLifecycle()
    val pauseOnMute by AppSettings.pauseOnMute.collectAsStateWithLifecycle()
    val resumeOnBluetooth by AppSettings.resumeOnBluetooth.collectAsStateWithLifecycle()
    val spatialAudio by AppSettings.spatialAudio.collectAsStateWithLifecycle()
    val swipeToPlayNext by AppSettings.swipeToPlayNext.collectAsStateWithLifecycle()
    val dontRepeatSuggestions by AppSettings.dontRepeatSuggestions.collectAsStateWithLifecycle()
    val showQueueHistory by AppSettings.showQueueHistory.collectAsStateWithLifecycle()
    val hideVolumeBar by AppSettings.hideVolumeBar.collectAsStateWithLifecycle()
    val hideStatusBar by AppSettings.hideStatusBarInPlayer.collectAsStateWithLifecycle()
    val hideSongStatus by AppSettings.hideSongStatus.collectAsStateWithLifecycle()

    val floatAdvertised = outputStatus.encodings.contains(AudioFormat.ENCODING_PCM_FLOAT) ||
        outputStatus.directSupport?.supportsFloat == true
    val floatOutputAvailable = outputStatus.routeKind != AudioRouting.Kind.PHONE && floatAdvertised
    val isPlaying = playingFormat != null
    val isAtmosTrack = playingFormat?.isDolbyAtmos == true
    val effectiveLoudness = loudnessNormalization &&
        !(loudnessOffOnSpeaker && outputStatus.routeKind == AudioRouting.Kind.PHONE)
    val activeRateHz = if (isPlaying) {
        (outputStatus.actualSampleRateHz ?: outputStatus.systemMixerRateHz)?.takeIf { it > 0 }
    } else {
        null
    }
    val rateLabel = activeRateHz?.let(::formatSampleRate)
    val encodingLabel = if (isPlaying) {
        AudioOutputStatus.encodingLabel(outputStatus)
    } else {
        outputPcmMode.label
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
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
                modifier = Modifier.padding(horizontal = 16.dp).padding(top = 6.dp),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(bottom = 28.dp),
            ) {
                Text(
                    text = "Playback",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 40.sp,
                        lineHeight = 48.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp).padding(top = 14.dp, bottom = 4.dp),
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 20.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    LiveSignalCard(
                        outputStatus = outputStatus,
                        isPlaying = isPlaying,
                        rateLabel = rateLabel,
                        encodingLabel = encodingLabel,
                        loudnessActive = effectiveLoudness,
                        loudnessValue = when {
                            !loudnessNormalization -> "Off"
                            !effectiveLoudness -> "Bypassed"
                            outputStatus.loudnessGainDb != null -> "Levelled"
                            else -> "On"
                        },
                        transitionValue = when {
                            automixEnabled -> "Automix"
                            crossfadeSeconds > 0 -> "${crossfadeSeconds}s"
                            else -> "Off"
                        },
                        transitionActive = automixEnabled || crossfadeSeconds > 0,
                        spatialValue = when {
                            isAtmosTrack && spatialAudio -> "Paused by Atmos"
                            spatialAudio && !outputStatus.dspAvailable -> "Unavailable"
                            spatialAudio -> "On"
                            else -> "Off"
                        },
                        spatialActive = spatialAudio && !isAtmosTrack && outputStatus.dspAvailable,
                        outputValue = encodingLabel.removeSuffix(" PCM"),
                        outputActive = !outputStatus.floatFallback || outputPcmMode == OutputPcmMode.PCM_16,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppearanceSectionHeading("Sound")
                        AppearanceCard {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Output precision",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                AppearanceSegmentedControl(
                                    options = OutputPcmMode.entries.map(OutputPcmMode::label),
                                    selectedIndex = OutputPcmMode.entries.indexOf(outputPcmMode).coerceAtLeast(0),
                                    enabled = { index -> index == OutputPcmMode.PCM_16.ordinal || floatOutputAvailable },
                                    onSelect = { AppSettings.setOutputPcmMode(OutputPcmMode.entries[it]) },
                                    maxLabelLines = 2,
                                )
                                if (!floatOutputAvailable) {
                                    Text(
                                        text = "32-bit float is unavailable on this output.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        AppearanceCard {
                            AppearanceToggleRow(
                                title = "Prefer USB DAC",
                                subtitle = if (outputStatus.isUsb) "USB audio is active" else "Use a connected USB DAC when available",
                                checked = preferUsbDac,
                                onCheckedChange = AppSettings::setPreferUsbDac,
                            )
                            AppearanceToggleRow(
                                title = "Loudness normalisation",
                                subtitle = "Keep playback level consistent between tracks",
                                checked = loudnessNormalization,
                                onCheckedChange = AppSettings::setLoudnessNormalization,
                            )
                            AppearanceToggleRow(
                                title = "Not on phone speaker",
                                subtitle = "Skip levelling on the built-in speaker",
                                checked = loudnessOffOnSpeaker,
                                enabled = loudnessNormalization,
                                onCheckedChange = AppSettings::setLoudnessOffOnSpeaker,
                            )
                            AppearanceToggleRow(
                                title = "Prefer music-only version",
                                subtitle = "Use album audio instead of a music video",
                                checked = preferMusicOnly,
                                onCheckedChange = AppSettings::setPreferMusicOnly,
                            )
                            AppearanceLinkRow(
                                title = "Equalizer",
                                subtitle = "Tone, seven bands and balance",
                                onClick = onEqualizer,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppearanceSectionHeading("Transitions")
                        AppearanceCard {
                            AppearanceToggleRow(
                                title = "Automix (beta)",
                                subtitle = if (automixEnabled) {
                                    "Blends songs automatically"
                                } else {
                                    "Use the crossfade setting below"
                                },
                                checked = automixEnabled,
                                onCheckedChange = AppSettings::setSmartFadeEnabled,
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "Background CPU use",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (automixEnabled) MaterialTheme.colorScheme.onSurface
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                AppearanceSegmentedControl(
                                    options = listOf(
                                        stringResource(R.string.automix_mode_efficient),
                                        stringResource(R.string.automix_mode_balanced),
                                        stringResource(R.string.automix_mode_performance),
                                    ),
                                    selectedIndex = AutomixPerformanceMode.entries.indexOf(automixPerformance).coerceAtLeast(0),
                                    enabled = { automixEnabled },
                                    onSelect = { AppSettings.setAutomixPerformanceMode(AutomixPerformanceMode.entries[it]) },
                                    maxLabelLines = 2,
                                )
                                if (!automixEnabled) {
                                    Text(
                                        text = "Turn on Automix to change its analysis budget.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            CrossfadeControl(
                                seconds = crossfadeSeconds,
                                handledByAutomix = automixEnabled,
                                onSecondsChanged = AppSettings::setCrossfadeSeconds,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppearanceSectionHeading("Listening")
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MotionSettingTile(
                                    title = "Skip silence",
                                    checked = skipSilence,
                                    subtitle = if (skipSilence) "On" else "Off",
                                    modifier = Modifier.weight(1f),
                                    onClick = { AppSettings.setSkipSilence(!skipSilence) },
                                    maxTitleLines = 3,
                                )
                                MotionSettingTile(
                                    title = "Pause on mute",
                                    checked = pauseOnMute,
                                    subtitle = if (pauseOnMute) "On" else "Off",
                                    modifier = Modifier.weight(1f),
                                    onClick = { AppSettings.setPauseOnMute(!pauseOnMute) },
                                    maxTitleLines = 3,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                MotionSettingTile(
                                    title = "Resume on Bluetooth",
                                    checked = resumeOnBluetooth,
                                    subtitle = if (resumeOnBluetooth) "On" else "Off",
                                    modifier = Modifier.weight(1f),
                                    onClick = { AppSettings.setResumeOnBluetooth(!resumeOnBluetooth) },
                                    maxTitleLines = 3,
                                )
                                MotionSettingTile(
                                    title = "Spatial audio",
                                    checked = spatialAudio,
                                    subtitle = if (spatialAudio) "On" else "Off",
                                    modifier = Modifier.weight(1f),
                                    onClick = { AppSettings.setSpatialAudio(!spatialAudio) },
                                    maxTitleLines = 3,
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppearanceSectionHeading("Queue")
                        AppearanceCard {
                            AppearanceToggleRow(
                                title = "Play next on swipe",
                                subtitle = if (swipeToPlayNext) "Swiped songs play next" else "Swiped songs go to the end",
                                checked = swipeToPlayNext,
                                onCheckedChange = AppSettings::setSwipeToPlayNext,
                            )
                            AppearanceToggleRow(
                                title = "No repeats this session",
                                subtitle = "AutoPlay skips songs already played or suggested",
                                checked = dontRepeatSuggestions,
                                onCheckedChange = AppSettings::setDontRepeatSuggestions,
                            )
                            AppearanceToggleRow(
                                title = "Show queue history",
                                subtitle = "Show earlier songs in the queue",
                                checked = showQueueHistory,
                                onCheckedChange = AppSettings::setShowQueueHistory,
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        AppearanceSectionHeading("Player screen")
                        AppearanceCard {
                            AppearanceToggleRow(
                                title = "Hide volume bar",
                                subtitle = "Remove the volume slider from the player",
                                checked = hideVolumeBar,
                                onCheckedChange = AppSettings::setHideVolumeBar,
                            )
                            AppearanceToggleRow(
                                title = "Hide status bar",
                                subtitle = "Hide the clock and battery while the player is open",
                                checked = hideStatusBar,
                                onCheckedChange = AppSettings::setHideStatusBarInPlayer,
                            )
                            AppearanceToggleRow(
                                title = "Hide song status",
                                subtitle = "Hide the playing-from and played-by labels",
                                checked = hideSongStatus,
                                onCheckedChange = AppSettings::setHideSongStatus,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveSignalCard(
    outputStatus: AudioOutputStatus.Snapshot,
    isPlaying: Boolean,
    rateLabel: Pair<String, String>?,
    encodingLabel: String,
    loudnessActive: Boolean,
    loudnessValue: String,
    transitionValue: String,
    transitionActive: Boolean,
    spatialValue: String,
    spatialActive: Boolean,
    outputValue: String,
    outputActive: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(32.dp)
    val largeText = LocalDensity.current.fontScale >= 1.3f
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(colors.primary.copy(alpha = 0.14f), colors.surface, colors.background)))
            .border(1.dp, colors.outline.copy(alpha = 0.45f), shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = outputStatus.deviceName.ifBlank { "System default" },
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 26.sp, fontWeight = FontWeight.SemiBold),
                color = colors.onSurface,
            )
            Text(
                text = outputStatus.transportType.label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant,
            )
        }

        if (largeText) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = rateLabel?.let { "${it.first} ${it.second}" } ?: "—",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp, lineHeight = 52.sp, fontWeight = FontWeight.Bold),
                    color = colors.onSurface,
                )
                Text(
                    text = if (isPlaying) encodingLabel else "No active signal · Output set to ${outputStatus.requestedPcmMode.label}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant,
                )
            }
        } else Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = rateLabel?.first ?: "—",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 54.sp, lineHeight = 60.sp, fontWeight = FontWeight.Bold),
                color = colors.onSurface,
            )
            Column(modifier = Modifier.padding(bottom = 7.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (rateLabel != null) rateLabel.second else "No active signal",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurfaceVariant,
                )
                Text(
                    text = if (isPlaying) encodingLabel else "Output set to ${outputStatus.requestedPcmMode.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LiveSignalChip("Loudness", loudnessValue, loudnessActive)
            LiveSignalChip("Transition", transitionValue, transitionActive)
            LiveSignalChip("Spatial", spatialValue, spatialActive)
            LiveSignalChip("Output", outputValue, outputActive)
        }
    }
}

@Composable
private fun LiveSignalChip(label: String, value: String, active: Boolean) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = Modifier
            .widthIn(min = 104.dp)
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(if (active) colors.primary.copy(alpha = 0.13f) else colors.surface.copy(alpha = 0.72f))
            .border(
                width = 1.dp,
                color = if (active) colors.primary else colors.outline.copy(alpha = 0.5f),
                shape = shape,
            )
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .semantics { stateDescription = "$label: $value" },
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = if (active) colors.primary else colors.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CrossfadeControl(
    seconds: Int,
    handledByAutomix: Boolean,
    onSecondsChanged: (Int) -> Unit,
) {
    val label = if (handledByAutomix) "Handled by Automix" else if (seconds == 0) "Off" else "${seconds}s"
    val sliderColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.outline,
        disabledThumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
        disabledActiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        disabledInactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
    )
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Crossfade",
                style = MaterialTheme.typography.bodyLarge,
                color = if (handledByAutomix) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = if (handledByAutomix) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
            )
        }
        Slider(
            value = seconds.coerceIn(0, 12).toFloat(),
            onValueChange = { onSecondsChanged(it.roundToInt().coerceIn(0, 12)) },
            enabled = !handledByAutomix,
            valueRange = 0f..12f,
            steps = 11,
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

private fun formatSampleRate(sampleRateHz: Int): Pair<String, String> {
    val megahertz = NerdStats.megahertzLabel(sampleRateHz)
    if (megahertz != null) return megahertz to "MHz"
    val khz = sampleRateHz / 1000f
    val formatted = "%.1f".format(Locale.ROOT, khz).removeSuffix(".0")
    return formatted to "kHz"
}
