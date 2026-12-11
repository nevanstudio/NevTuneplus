// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Screen 2 — Name (Figma node 3:29).
 * Renders the live-initial avatar circle, prompt copy, and focus-animated display-name field.
 */
@Composable
internal fun NameStep(
    name: String,
    onNameChange: (String) -> Unit,
    onSubmit: () -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty()

    OnboardingStepStage(modifier = modifier) {
        NameAvatarBadge(
            initial = initial,
            reduceMotion = reduceMotion,
        )

        Spacer(Modifier.height(32.dp))

        OnboardingCopyBlock(
            title = "What should we\ncall you?",
            subtitle = "Friends see this in Listen Together.",
            reduceMotion = reduceMotion,
        )

        Spacer(Modifier.height(32.dp))

        OnboardingEntranceItem(
            delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 2,
            reduceMotion = reduceMotion,
        ) {
            OnboardingNameField(
                value = name,
                onValueChange = onNameChange,
                onDone = onSubmit,
                reduceMotion = reduceMotion,
            )
        }
    }
}

@Composable
private fun NameAvatarBadge(
    initial: String,
    reduceMotion: Boolean,
) {
    val initialScale = remember { Animatable(1f) }
    var hasRendered by remember { mutableStateOf(false) }

    LaunchedEffect(initial, reduceMotion) {
        if (!hasRendered) {
            hasRendered = true
            initialScale.snapTo(1f)
            return@LaunchedEffect
        }
        if (initial.isNotEmpty() && !reduceMotion) {
            initialScale.snapTo(0.9f)
            initialScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 120,
                    easing = LinearOutSlowInEasing,
                ),
            )
        } else {
            initialScale.snapTo(1f)
        }
    }

    val borderColor by animateColorAsState(
        targetValue = if (initial.isNotEmpty()) OnboardingColors.Green else OnboardingColors.Line,
        animationSpec = tween(
            durationMillis = if (reduceMotion) OnboardingMotion.REDUCE_MOTION_FADE_MS else 200,
            easing = LinearOutSlowInEasing,
        ),
        label = "avatarBorderColor",
    )

    Box(
        modifier = Modifier
            .size(112.dp)
            .clip(CircleShape)
            .background(OnboardingColors.Surface)
            .border(2.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (initial.isNotEmpty()) {
            Text(
                text = initial,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    color = OnboardingColors.Green,
                ),
                modifier = Modifier.graphicsLayer {
                    val s = initialScale.value
                    scaleX = s
                    scaleY = s
                },
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = null,
                tint = OnboardingColors.GrayText,
                modifier = Modifier.size(40.dp),
            )
        }
    }
}

@Composable
private fun OnboardingNameField(
    value: String,
    onValueChange: (String) -> Unit,
    onDone: () -> Unit,
    reduceMotion: Boolean,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColorState: State<Color> = animateColorAsState(
        targetValue = if (isFocused) OnboardingColors.Green else OnboardingColors.Line,
        animationSpec = tween(
            durationMillis = if (reduceMotion) OnboardingMotion.REDUCE_MOTION_FADE_MS else 200,
            easing = if (reduceMotion) LinearEasing else LinearOutSlowInEasing,
        ),
        label = "nameInputBorderColor",
    )

    val inputStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        color = OnboardingColors.White,
    )

    val cornerRadius = 14.dp
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(OnboardingColors.Surface)
            .drawBehind {
                val strokePx = 1.5.dp.toPx()
                val halfStroke = strokePx / 2f
                val r = cornerRadius.toPx() - halfStroke
                drawRoundRect(
                    color = borderColorState.value,
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(size.width - strokePx, size.height - strokePx),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = strokePx),
                )
            }
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            Text(
                text = "Your name",
                style = inputStyle.copy(color = OnboardingColors.GrayText.copy(alpha = 0.6f)),
                maxLines = 1,
            )
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = inputStyle,
            cursorBrush = SolidColor(OnboardingColors.Green),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .semantics { contentDescription = "Your name" },
        )
    }
}
