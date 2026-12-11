// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class DoneRingSpec(
    val size: Dp,
    val alpha: Float,
    val delayMs: Int,
)

private val DoneRings = listOf(
    DoneRingSpec(size = 256.dp, alpha = 0.30f, delayMs = 140),
    DoneRingSpec(size = 184.dp, alpha = 0.16f, delayMs = 80),
)

/**
 * Screen 5 — Done (Figma node 3:142).
 * Renders the green check circle inside two concentric rings and final completion copy.
 */
@Composable
internal fun DoneStep(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    OnboardingStepStage(modifier = modifier) {
        DoneCelebrationHero(reduceMotion = reduceMotion)

        Spacer(Modifier.height(44.dp))

        OnboardingCopyBlock(
            title = "You’re all set.",
            subtitle = "Your library is ready.",
            reduceMotion = reduceMotion,
        )
    }
}

@Composable
private fun DoneCelebrationHero(reduceMotion: Boolean) {
    val circleAlpha = remember { Animatable(0f) }
    val circleScale = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0.8f) }
    val checkProgress = remember(reduceMotion) { Animatable(if (reduceMotion) 1f else 0f) }
    val ringAlphas = remember { List(DoneRings.size) { Animatable(0f) } }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            circleScale.snapTo(1f)
            checkProgress.snapTo(1f)
            val fadeSpec = tween<Float>(
                durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                easing = LinearEasing,
            )
            launch { circleAlpha.animateTo(1f, fadeSpec) }
            ringAlphas.forEach { ring -> launch { ring.animateTo(1f, fadeSpec) } }
        } else {
            launch {
                val spec = tween<Float>(durationMillis = 280, easing = LinearOutSlowInEasing)
                launch { circleAlpha.animateTo(1f, spec) }
                launch { circleScale.animateTo(1f, spec) }
            }
            launch {
                delay(140L)
                checkProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing),
                )
            }
            DoneRings.forEachIndexed { index, ring ->
                launch {
                    delay(ring.delayMs.toLong())
                    ringAlphas[index].animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
                    )
                }
            }
        }
    }

    Box(
        modifier = Modifier.size(256.dp),
        contentAlignment = Alignment.Center,
    ) {
        DoneRings.forEachIndexed { index, ring ->
            OnboardingConcentricRing(
                size = ring.size,
                ringAlpha = ring.alpha,
                alpha = { ringAlphas[index].value },
            )
        }

        Box(
            modifier = Modifier
                .size(96.dp)
                .graphicsLayer {
                    val s = circleScale.value
                    scaleX = s
                    scaleY = s
                    alpha = circleAlpha.value
                }
                .clip(CircleShape)
                .background(OnboardingColors.Green),
            contentAlignment = Alignment.Center,
        ) {
            val fullPath = remember { Path() }
            val drawnPath = remember { Path() }
            val pathMeasure = remember { PathMeasure() }

            Canvas(modifier = Modifier.size(40.dp)) {
                val w = size.width
                val h = size.height
                fullPath.reset()
                fullPath.moveTo(w * 0.22f, h * 0.52f)
                fullPath.lineTo(w * 0.42f, h * 0.72f)
                fullPath.lineTo(w * 0.78f, h * 0.30f)

                pathMeasure.setPath(fullPath, forceClosed = false)
                drawnPath.reset()
                pathMeasure.getSegment(
                    startDistance = 0f,
                    stopDistance = pathMeasure.length * checkProgress.value,
                    destination = drawnPath,
                    startWithMoveTo = true,
                )

                drawPath(
                    path = drawnPath,
                    color = OnboardingColors.Black,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}
