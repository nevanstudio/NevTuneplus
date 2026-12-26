// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.nevanstudio.nevtuneplus.sharedui.resources.Res
import com.nevanstudio.nevtuneplus.sharedui.resources.play_next
import com.nevanstudio.nevtuneplus.sharedui.resources.queue
import com.nevanstudio.nevtuneplus.ui.haptics.Haptic
import com.nevanstudio.nevtuneplus.ui.haptics.rememberHaptics
import com.nevanstudio.nevtuneplus.ui.performance.LocalAdaptivePerformance
import com.nevanstudio.nevtuneplus.ui.player.PlayerSettings
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/** A horizontal swipe reveals the action and returns the row to rest on release. */
@Composable
fun SwipeQueueRow(
    onSwipe: () -> Unit,
    playNext: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    tint: Color = accent.copy(alpha = 0.18f),
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val trigger = with(density) { 80.dp.toPx() }
    val maxPull = with(density) { 128.dp.toPx() }
    val haptics = rememberHaptics()
    val scope = rememberCoroutineScope()
    val reduceAnimation by PlayerSettings.reduceAnimation.collectAsStateWithLifecycle()
    val reduceMotion = reduceAnimation || LocalAdaptivePerformance.current.reduceAnimations
    val currentOnSwipe by rememberUpdatedState(onSwipe)
    val currentReduceMotion by rememberUpdatedState(reduceMotion)
    val label = stringResource(if (playNext) Res.string.play_next else Res.string.queue)
    var offset by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableFloatStateOf(0f) }
    var armed by remember { mutableStateOf(false) }
    var returnJob by remember { mutableStateOf<Job?>(null) }
    val triggerDistance = if (width > 0f) minOf(trigger, width * 0.35f) else trigger

    fun returnToRest() {
        returnJob?.cancel()
        armed = false
        if (currentReduceMotion) {
            offset = 0f
        } else {
            val start = offset
            returnJob = scope.launch {
                animate(
                    initialValue = start,
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium),
                ) { value, _ -> offset = value }
            }
        }
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { width = it.width.toFloat() }
            .semantics {
                customActions = listOf(CustomAccessibilityAction(label) {
                    currentOnSwipe()
                    true
                })
            }
            .pointerInput(trigger, maxPull) {
                var raw = 0f
                detectHorizontalDragGestures(
                    onDragStart = {
                        returnJob?.cancel()
                        raw = offset
                        armed = false
                    },
                    onDragCancel = { returnToRest() },
                    onDragEnd = {
                        val commit = armed
                        returnToRest()
                        if (commit) {
                            haptics.play(Haptic.Select)
                            currentOnSwipe()
                        }
                    },
                ) { change, dragAmount ->
                    change.consume()
                    raw += dragAmount
                    val distance = abs(raw)
                    val limit = if (width > 0f) minOf(trigger, width * 0.35f) else trigger
                    val extra = (distance - limit).coerceAtLeast(0f)
                    val resistance = (maxPull - limit).coerceAtLeast(1f)
                    offset = sign(raw) * (minOf(distance, limit) + extra / (1f + extra / resistance))
                    val nowArmed = if (armed) abs(offset) >= limit * 0.85f else abs(offset) >= limit
                    if (nowArmed && !armed) haptics.play(Haptic.Tick)
                    armed = nowArmed
                }
            },
    ) {
        val progress = (abs(offset) / triggerDistance).coerceIn(0f, 1f)
        if (abs(offset) > 0.5f) {
            Box(
                modifier = Modifier.fillMaxSize().drawWithContent {
                    val reveal = abs(offset).coerceAtMost(size.width)
                    if (offset > 0f) {
                        clipRect(right = reveal) { this@drawWithContent.drawContent() }
                    } else {
                        clipRect(left = size.width - reveal) { this@drawWithContent.drawContent() }
                    }
                }.background(tint.copy(alpha = (tint.alpha * (0.65f + 0.35f * progress)).coerceIn(0f, 1f)))
                    .padding(horizontal = 16.dp),
                contentAlignment = if (offset > 0f) androidx.compose.ui.AbsoluteAlignment.CenterLeft else androidx.compose.ui.AbsoluteAlignment.CenterRight,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (playNext) Icons.AutoMirrored.Rounded.PlaylistPlay else Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp).graphicsLayer {
                            val scale = if (reduceMotion) 1f else 0.9f + 0.1f * progress
                            scaleX = scale
                            scaleY = scale
                        },
                    )
                    if (progress >= 0.8f) {
                        Spacer(Modifier.width(8.dp))
                        Text(label, color = accent, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
        Box(Modifier.absoluteOffset { IntOffset(offset.roundToInt(), 0) }) { content() }
    }
}


