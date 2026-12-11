// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nevanstudio.nevtuneplus.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class WelcomeRingSpec(
    val size: Dp,
    val alpha: Float,
    val staggerIndex: Int,
)

private val WelcomeRings = listOf(
    WelcomeRingSpec(size = 296.dp, alpha = 0.34f, staggerIndex = 2),
    WelcomeRingSpec(size = 232.dp, alpha = 0.18f, staggerIndex = 1),
    WelcomeRingSpec(size = 168.dp, alpha = 0.08f, staggerIndex = 0),
)

/**
 * Screen 1 — Welcome (Figma node 3:2).
 * Renders the concentric green rings + logo tile hero and welcome copy.
 */
@Composable
internal fun WelcomeStep(
    isVisible: Boolean,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    OnboardingStepStage(modifier = modifier) {
        WelcomeHeroRings(
            isVisible = isVisible,
            reduceMotion = reduceMotion,
        )

        Spacer(Modifier.height(44.dp))

        OnboardingCopyBlock(
            title = "Your music.\nEverywhere.",
            subtitle = "Local files and YouTube Music\nin one player.",
            reduceMotion = reduceMotion,
        )
    }
}

@Composable
private fun WelcomeHeroRings(
    isVisible: Boolean,
    reduceMotion: Boolean,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var isResumed by remember(lifecycle) {
        mutableStateOf(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, _ ->
            isResumed = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    val ringAlphas = remember { List(WelcomeRings.size) { Animatable(0f) } }
    val ringScales = remember(reduceMotion) {
        List(WelcomeRings.size) { Animatable(if (reduceMotion) 1f else 0.9f) }
    }
    val logoAlpha = remember { Animatable(0f) }
    val pulseScale = remember { Animatable(1f) }
    var entranceFinished by remember { mutableStateOf(false) }

    LaunchedEffect(reduceMotion) {
        entranceFinished = false
        if (reduceMotion) {
            ringScales.forEach { it.snapTo(1f) }
            val fadeSpec = tween<Float>(
                durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                easing = LinearEasing,
            )
            launch { logoAlpha.animateTo(1f, fadeSpec) }
            WelcomeRings.forEachIndexed { index, _ ->
                launch { ringAlphas[index].animateTo(1f, fadeSpec) }
            }
            entranceFinished = true
        } else {
            launch {
                logoAlpha.animateTo(
                    1f,
                    tween(
                        durationMillis = OnboardingMotion.CROSS_FADE_MS,
                        easing = LinearOutSlowInEasing,
                    ),
                )
            }
            val entranceJobs = WelcomeRings.mapIndexed { index, ring ->
                launch {
                    val delayMs = ring.staggerIndex * OnboardingMotion.RING_STAGGER_MS
                    if (delayMs > 0) delay(delayMs.toLong())
                    val spec = tween<Float>(
                        durationMillis = OnboardingMotion.RING_ENTRANCE_MS,
                        easing = LinearOutSlowInEasing,
                    )
                    launch { ringAlphas[index].animateTo(1f, spec) }
                    launch { ringScales[index].animateTo(1f, spec) }
                }
            }
            entranceJobs.forEach { it.join() }
            entranceFinished = true
        }
    }

    LaunchedEffect(entranceFinished, isVisible, isResumed, reduceMotion) {
        if (!entranceFinished || !isVisible || !isResumed || reduceMotion) {
            pulseScale.snapTo(1f)
            return@LaunchedEffect
        }
        while (true) {
            pulseScale.animateTo(
                targetValue = 1.03f,
                animationSpec = tween(
                    durationMillis = OnboardingMotion.RING_PULSE_HALF_MS,
                    easing = EaseInOutSine,
                ),
            )
            pulseScale.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(
                    durationMillis = OnboardingMotion.RING_PULSE_HALF_MS,
                    easing = EaseInOutSine,
                ),
            )
        }
    }

    Box(
        modifier = Modifier.size(296.dp),
        contentAlignment = Alignment.Center,
    ) {
        WelcomeRings.forEachIndexed { index, ring ->
            OnboardingConcentricRing(
                size = ring.size,
                ringAlpha = ring.alpha,
                alpha = { ringAlphas[index].value },
                scale = { ringScales[index].value * pulseScale.value },
            )
        }

        val tileShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer { alpha = logoAlpha.value }
                .clip(tileShape)
                .background(OnboardingColors.Surface)
                .border(1.5.dp, OnboardingColors.Line, tileShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_onboarding_logo_mark),
                contentDescription = null,
                modifier = Modifier.size(60.dp),
            )
        }
    }
}
