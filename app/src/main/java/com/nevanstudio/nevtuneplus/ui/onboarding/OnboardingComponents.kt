// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.ui.icons.NevTunePlusIcons
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Shared top bar for all onboarding steps.
 * Remains mounted at 44dp height so page content below does not shift vertically.
 */
@Composable
internal fun OnboardingTopBar(
    showBack: Boolean,
    showSkip: Boolean,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val fadeMs = if (reduceMotion) OnboardingMotion.REDUCE_MOTION_FADE_MS else 200
    val backAlpha by animateFloatAsState(
        targetValue = if (showBack) 1f else 0f,
        animationSpec = tween(durationMillis = fadeMs, easing = LinearOutSlowInEasing),
        label = "topBarBackAlpha",
    )
    val skipAlpha by animateFloatAsState(
        targetValue = if (showSkip) 1f else 0f,
        animationSpec = tween(durationMillis = fadeMs, easing = LinearOutSlowInEasing),
        label = "topBarSkipAlpha",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(OnboardingDimens.TopBarHeight),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        TopBarActionSlot(
            visible = showBack,
            alpha = backAlpha,
            alignment = Alignment.CenterStart,
            onClick = onBack,
        ) {
            Icon(
                imageVector = NevTunePlusIcons.ChevronRight,
                contentDescription = if (showBack) stringResource(R.string.onboarding_back) else null,
                tint = OnboardingColors.White,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer { scaleX = -1f },
            )
        }

        TopBarActionSlot(
            visible = showSkip,
            alpha = skipAlpha,
            alignment = Alignment.CenterEnd,
            onClick = onSkip,
        ) {
            Text(
                text = "Skip",
                style = OnboardingTypography.TextButton,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun TopBarActionSlot(
    visible: Boolean,
    alpha: Float,
    alignment: Alignment,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .widthIn(min = 60.dp)
            .height(OnboardingDimens.TopBarHeight)
            .graphicsLayer { this.alpha = alpha }
            .then(
                if (visible) {
                    Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    Modifier.clearAndSetSemantics { }
                },
            ),
        contentAlignment = alignment,
    ) {
        content()
    }
}

/**
 * 5-step pager dots: 6dp inactive dots, 22dp active green pill.
 * Drawn in a fixed-size Canvas so pill width transitions perform zero relayout.
 */
@Composable
internal fun OnboardingPagerDots(
    currentStep: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    totalSteps: Int = 5,
) {
    val dotSize = 6.dp
    val activeWidth = 22.dp
    val gap = 8.dp
    val totalWidth = activeWidth + dotSize * (totalSteps - 1) + gap * (totalSteps - 1)

    val animatedStep by animateFloatAsState(
        targetValue = currentStep.toFloat(),
        animationSpec = tween(
            durationMillis = OnboardingMotion.PILL_MS,
            easing = LinearOutSlowInEasing,
        ),
        label = "pagerPillStep",
    )

    val reduceColors = List(totalSteps) { index ->
        animateColorAsState(
            targetValue = if (index == currentStep) OnboardingColors.Green else OnboardingColors.Line,
            animationSpec = tween(
                durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                easing = LinearEasing,
            ),
            label = "pagerDotReduceColor_$index",
        )
    }

    Canvas(
        modifier = modifier
            .width(totalWidth)
            .height(dotSize)
            .semantics { contentDescription = "Step ${currentStep + 1} of $totalSteps" },
    ) {
        val dotPx = dotSize.toPx()
        val extraWidthPx = (activeWidth - dotSize).toPx()
        val gapPx = gap.toPx()
        val radiusPx = dotPx / 2f
        val corner = CornerRadius(radiusPx, radiusPx)

        var x = 0f
        for (i in 0 until totalSteps) {
            val activeFraction = if (reduceMotion) {
                if (i == currentStep) 1f else 0f
            } else {
                (1f - abs(animatedStep - i)).coerceIn(0f, 1f)
            }
            val width = dotPx + extraWidthPx * activeFraction
            val color = if (reduceMotion) {
                reduceColors[i].value
            } else {
                lerp(OnboardingColors.Line, OnboardingColors.Green, activeFraction)
            }

            drawRoundRect(
                color = color,
                topLeft = Offset(x, 0f),
                size = Size(width, dotPx),
                cornerRadius = corner,
            )
            x += width + gapPx
        }
    }
}

/**
 * Primary green onboarding CTA: 56dp tall, 14dp radius, black semibold 17sp label,
 * with a 100ms 0.97 press scale (disabled under reduce motion).
 */
@Composable
internal fun OnboardingPrimaryButton(
    label: String,
    onClick: () -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !reduceMotion) OnboardingMotion.PRESSED_SCALE else 1f,
        animationSpec = tween(
            durationMillis = OnboardingMotion.BUTTON_PRESS_MS,
            easing = LinearOutSlowInEasing,
        ),
        label = "primaryBtnScale",
    )

    val shape = RoundedCornerShape(OnboardingDimens.PrimaryButtonRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(OnboardingDimens.PrimaryButtonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .clip(shape)
            .background(OnboardingColors.Green)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OnboardingTypography.PrimaryButton,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

/**
 * Secondary green text button: 44dp tall, semibold 17sp.
 */
@Composable
internal fun OnboardingTextButton(
    label: String,
    onClick: () -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val alpha by animateFloatAsState(
        targetValue = if (pressed && !reduceMotion) 0.65f else 1f,
        animationSpec = tween(
            durationMillis = OnboardingMotion.BUTTON_PRESS_MS,
            easing = LinearOutSlowInEasing,
        ),
        label = "textBtnAlpha",
    )

    Box(
        modifier = modifier
            .height(OnboardingDimens.TextButtonHeight)
            .graphicsLayer { this.alpha = alpha }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = OnboardingTypography.TextButton,
            maxLines = 1,
        )
    }
}

/**
 * Staggered entrance wrapper: fades in and translates up 8dp (opacity-only 150ms fade under reduce motion).
 */
@Composable
internal fun OnboardingEntranceItem(
    delayMs: Int,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val offsetPx = with(LocalDensity.current) { OnboardingDimens.EntranceOffset.toPx() }
    val alpha = remember { Animatable(0f) }
    val translationY = remember { Animatable(if (reduceMotion) 0f else offsetPx) }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            translationY.snapTo(0f)
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                    easing = LinearEasing,
                ),
            )
        } else {
            if (delayMs > 0) delay(delayMs.toLong())
            val spec = tween<Float>(
                durationMillis = OnboardingMotion.ENTRANCE_ITEM_MS,
                easing = LinearOutSlowInEasing,
            )
            launch { alpha.animateTo(1f, spec) }
            launch { translationY.animateTo(0f, spec) }
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = translationY.value
        },
    ) {
        content()
    }
}

/**
 * Vertically centered, scrollable stage shared by all five onboarding steps.
 */
@Composable
internal fun OnboardingStepStage(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

/**
 * Shared centered title + subtitle stack with 40ms entrance stagger.
 */
@Composable
internal fun OnboardingCopyBlock(
    title: String,
    subtitle: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingEntranceItem(
            delayMs = 0,
            reduceMotion = reduceMotion,
        ) {
            Text(
                text = title,
                style = OnboardingTypography.Title,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(Modifier.height(12.dp))

        OnboardingEntranceItem(
            delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS,
            reduceMotion = reduceMotion,
        ) {
            Text(
                text = subtitle,
                style = OnboardingTypography.Subtitle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/**
 * Surface container (#1E1E22, 14dp radius) for grouped onboarding rows.
 */
@Composable
internal fun OnboardingGroupedCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(OnboardingColors.Surface),
        content = content,
    )
}

/**
 * Full-width 1dp divider (#3A3A3C) inside [OnboardingGroupedCard].
 */
@Composable
internal fun OnboardingCardDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(OnboardingColors.Line),
    )
}

/**
 * Concentric green ring stroke drawn in the draw phase with GPU transform/opacity only.
 */
@Composable
internal fun OnboardingConcentricRing(
    size: Dp,
    ringAlpha: Float,
    alpha: () -> Float,
    scale: () -> Float = { 1f },
) {
    val ringColor = OnboardingColors.Green.copy(alpha = ringAlpha)
    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                val s = scale()
                scaleX = s
                scaleY = s
                this.alpha = alpha()
            }
            .drawBehind {
                val strokePx = 1.5.dp.toPx()
                drawCircle(
                    color = ringColor,
                    radius = this.size.minDimension / 2f - strokePx / 2f,
                    style = Stroke(width = strokePx),
                )
            },
    )
}

internal fun onboardingStrokeIcon(
    name: String,
    buildPath: PathBuilder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 2f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = buildPath,
    )
}.build()
