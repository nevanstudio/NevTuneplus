// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.nevanstudio.nevtuneplus.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Screen 3 — Connect (Figma node 3:53).
 * Renders the logo + link dots + cloud hero, title/subtitle, and 2-row benefit list.
 */
@Composable
internal fun ConnectStep(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    OnboardingStepStage(modifier = modifier) {
        ConnectHeroVisual(reduceMotion = reduceMotion)

        Spacer(Modifier.height(36.dp))

        OnboardingCopyBlock(
            title = "Connect\nYouTube Music",
            subtitle = "Stream online. Play local files too.",
            reduceMotion = reduceMotion,
        )

        Spacer(Modifier.height(32.dp))

        OnboardingGroupedCard {
            OnboardingEntranceItem(
                delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 2,
                reduceMotion = reduceMotion,
            ) {
                ConnectBenefitRow(
                    icon = ConnectIcons.ListMusic,
                    label = "Streaming and local, together",
                )
            }

            OnboardingCardDivider()

            OnboardingEntranceItem(
                delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 3,
                reduceMotion = reduceMotion,
            ) {
                ConnectBenefitRow(
                    icon = ConnectIcons.Lock,
                    label = "Password is never stored",
                )
            }
        }
    }
}

@Composable
private fun ConnectHeroVisual(reduceMotion: Boolean) {
    val dotAlphas = remember { List(3) { Animatable(0f) } }

    LaunchedEffect(reduceMotion) {
        if (reduceMotion) {
            val fadeSpec = tween<Float>(
                durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                easing = LinearEasing,
            )
            dotAlphas.forEach { dot -> launch { dot.animateTo(1f, fadeSpec) } }
        } else {
            dotAlphas.forEachIndexed { index, dot ->
                launch {
                    if (index > 0) delay(index * 80L)
                    dot.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 200,
                            easing = LinearOutSlowInEasing,
                        ),
                    )
                }
            }
        }
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ConnectTile {
            Image(
                painter = painterResource(R.drawable.ic_onboarding_logo_mark),
                contentDescription = null,
                modifier = Modifier.size(48.dp),
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            dotAlphas.forEach { dotAlpha ->
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .graphicsLayer { alpha = dotAlpha.value * 0.7f }
                        .clip(CircleShape)
                        .background(OnboardingColors.Green),
                )
            }
        }

        ConnectTile {
            Icon(
                imageVector = ConnectIcons.Cloud,
                contentDescription = null,
                tint = OnboardingColors.Green,
                modifier = Modifier.size(36.dp),
            )
        }
    }
}

@Composable
private fun ConnectTile(content: @Composable BoxScope.() -> Unit) {
    val tileShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(tileShape)
            .background(OnboardingColors.Surface)
            .border(1.5.dp, OnboardingColors.Line, tileShape),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
private fun ConnectBenefitRow(
    icon: ImageVector,
    label: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = OnboardingColors.Green,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = OnboardingTypography.RowBody,
        )
    }
}

private object ConnectIcons {
    val Cloud: ImageVector by lazy {
        onboardingStrokeIcon("onboarding_cloud") {
            moveTo(17.5f, 19f)
            lineTo(9f, 19f)
            arcToRelative(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, 6.71f, -9f)
            lineTo(17.5f, 10f)
            arcToRelative(4.5f, 4.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, 9f)
            close()
        }
    }

    val ListMusic: ImageVector by lazy {
        onboardingStrokeIcon("onboarding_list_music") {
            moveTo(3f, 6f)
            lineTo(14f, 6f)
            moveTo(3f, 12f)
            lineTo(12f, 12f)
            moveTo(3f, 18f)
            lineTo(10f, 18f)
            moveTo(16f, 16.5f)
            verticalLineTo(6.5f)
            lineTo(21f, 5.5f)
            moveTo(16f, 16.5f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, -4f, 0f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4f, 0f)
        }
    }

    val Lock: ImageVector by lazy {
        onboardingStrokeIcon("onboarding_lock") {
            moveTo(6f, 11f)
            lineTo(18f, 11f)
            quadTo(20f, 11f, 20f, 13f)
            lineTo(20f, 19f)
            quadTo(20f, 21f, 18f, 21f)
            lineTo(6f, 21f)
            quadTo(4f, 21f, 4f, 19f)
            lineTo(4f, 13f)
            quadTo(4f, 11f, 6f, 11f)
            close()
            moveTo(8f, 11f)
            verticalLineTo(7f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 8f, 0f)
            verticalLineTo(11f)
        }
    }
}
