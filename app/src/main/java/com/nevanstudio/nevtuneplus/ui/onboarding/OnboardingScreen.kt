// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

private const val PAGE_WELCOME = 0
private const val PAGE_NAME = 1
private const val PAGE_CONNECT = 2
private const val PAGE_PERMISSIONS = 3
private const val PAGE_DONE = 4
private const val TOTAL_PAGES = 5

private const val NAME_LIMIT = 40

private enum class OnboardingTransitionDirection {
    FORWARD,
    BACKWARD,
    CROSS_FADE,
}

/**
 * Shared onboarding container hosting the persistent top bar, animated page stage,
 * pager dots, primary CTA, and secondary action slot across all 5 steps.
 */
@Composable
fun OnboardingScreen(
    signedIn: Boolean,
    initialName: String,
    onNameChosen: (String) -> Unit,
    onSignIn: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var page by rememberSaveable { mutableIntStateOf(PAGE_WELCOME) }
    var name by rememberSaveable { mutableStateOf(initialName) }
    var transitionDirection by remember { mutableStateOf(OnboardingTransitionDirection.FORWARD) }
    val focusManager = LocalFocusManager.current
    val reduceMotion = rememberOnboardingReduceMotion()
    val density = LocalDensity.current

    fun goForward(target: Int) {
        focusManager.clearFocus()
        transitionDirection = OnboardingTransitionDirection.FORWARD
        page = target
    }

    fun goBack(target: Int) {
        focusManager.clearFocus()
        transitionDirection = OnboardingTransitionDirection.BACKWARD
        page = target
    }

    fun goCrossFade(target: Int) {
        focusManager.clearFocus()
        transitionDirection = OnboardingTransitionDirection.CROSS_FADE
        page = target
    }

    val submitName: () -> Unit = {
        val chosen = name.trim()
        if (chosen.isNotEmpty()) {
            focusManager.clearFocus()
            onNameChosen(chosen)
            goForward(if (signedIn) PAGE_PERMISSIONS else PAGE_CONNECT)
        }
    }

    val backAction: () -> Unit = {
        when (page) {
            PAGE_NAME -> goBack(PAGE_WELCOME)
            PAGE_CONNECT -> goBack(PAGE_NAME)
            PAGE_PERMISSIONS -> goBack(if (signedIn) PAGE_NAME else PAGE_CONNECT)
            PAGE_DONE -> goBack(PAGE_PERMISSIONS)
        }
    }

    BackHandler(enabled = page != PAGE_WELCOME) {
        backAction()
    }

    LaunchedEffect(signedIn, page) {
        if (signedIn && page == PAGE_CONNECT) {
            goForward(PAGE_PERMISSIONS)
        }
    }

    val initialFooterAlpha = remember { Animatable(0f) }
    LaunchedEffect(reduceMotion) {
        initialFooterAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (reduceMotion) OnboardingMotion.REDUCE_MOTION_FADE_MS else OnboardingMotion.CROSS_FADE_MS,
                easing = LinearOutSlowInEasing,
            ),
        )
    }

    Box(
        modifier
            .fillMaxSize()
            .background(OnboardingColors.Black)
            .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } },
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = OnboardingDimens.HorizontalMargin)
                .padding(top = OnboardingDimens.TopMargin, bottom = OnboardingDimens.BottomPadding),
        ) {
            OnboardingTopBar(
                showBack = page != PAGE_WELCOME,
                showSkip = page != PAGE_WELCOME && page != PAGE_DONE,
                onBack = backAction,
                onSkip = { goCrossFade(PAGE_DONE) },
                reduceMotion = reduceMotion,
            )

            AnimatedContent(
                targetState = page,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                transitionSpec = {
                    val slidePx = with(density) { OnboardingDimens.PageSlideOffset.roundToPx() }
                    val spec = when {
                        reduceMotion -> {
                            val fadeSpec = tween<Float>(
                                durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
                                easing = LinearEasing,
                            )
                            fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
                        }
                        transitionDirection == OnboardingTransitionDirection.CROSS_FADE -> {
                            val fadeSpec = tween<Float>(
                                durationMillis = OnboardingMotion.CROSS_FADE_MS,
                                easing = LinearOutSlowInEasing,
                            )
                            fadeIn(fadeSpec) togetherWith fadeOut(fadeSpec)
                        }
                        transitionDirection == OnboardingTransitionDirection.BACKWARD -> {
                            val fadeSpec = tween<Float>(
                                durationMillis = OnboardingMotion.PAGE_SLIDE_MS,
                                easing = LinearOutSlowInEasing,
                            )
                            val slideSpec = tween<IntOffset>(
                                durationMillis = OnboardingMotion.PAGE_SLIDE_MS,
                                easing = LinearOutSlowInEasing,
                            )
                            (fadeIn(fadeSpec) + slideInHorizontally(slideSpec) { -slidePx }) togetherWith
                                (fadeOut(fadeSpec) + slideOutHorizontally(slideSpec) { slidePx })
                        }
                        else -> {
                            val fadeSpec = tween<Float>(
                                durationMillis = OnboardingMotion.PAGE_SLIDE_MS,
                                easing = LinearOutSlowInEasing,
                            )
                            val slideSpec = tween<IntOffset>(
                                durationMillis = OnboardingMotion.PAGE_SLIDE_MS,
                                easing = LinearOutSlowInEasing,
                            )
                            (fadeIn(fadeSpec) + slideInHorizontally(slideSpec) { slidePx }) togetherWith
                                (fadeOut(fadeSpec) + slideOutHorizontally(slideSpec) { -slidePx })
                        }
                    }
                    spec using SizeTransform(clip = false)
                },
                label = "onboardingPage",
            ) { targetPage ->
                when (targetPage) {
                    PAGE_WELCOME -> WelcomeStep(
                        isVisible = page == PAGE_WELCOME,
                        reduceMotion = reduceMotion,
                    )

                    PAGE_NAME -> NameStep(
                        name = name,
                        onNameChange = { name = it.take(NAME_LIMIT) },
                        onSubmit = submitName,
                        reduceMotion = reduceMotion,
                    )

                    PAGE_CONNECT -> ConnectStep(
                        reduceMotion = reduceMotion,
                    )

                    PAGE_PERMISSIONS -> AccessStep(
                        reduceMotion = reduceMotion,
                    )

                    else -> DoneStep(
                        reduceMotion = reduceMotion,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { alpha = initialFooterAlpha.value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                OnboardingPagerDots(
                    currentStep = page,
                    reduceMotion = reduceMotion,
                    totalSteps = TOTAL_PAGES,
                )
                OnboardingPrimaryButton(
                    label = when (page) {
                        PAGE_WELCOME -> "Get Started"
                        PAGE_CONNECT -> "Continue with Google"
                        PAGE_DONE -> "Start Listening"
                        else -> "Continue"
                    },
                    onClick = when (page) {
                        PAGE_WELCOME -> { { goForward(PAGE_NAME) } }
                        PAGE_NAME -> submitName
                        PAGE_CONNECT -> onSignIn
                        PAGE_PERMISSIONS -> { { goForward(PAGE_DONE) } }
                        else -> onFinish
                    },
                    reduceMotion = reduceMotion,
                    enabled = page != PAGE_NAME || name.trim().isNotEmpty(),
                )
                if (page == PAGE_CONNECT) {
                    OnboardingTextButton(
                        label = "Not now",
                        onClick = { goCrossFade(PAGE_PERMISSIONS) },
                        reduceMotion = reduceMotion,
                    )
                } else {
                    Spacer(Modifier.height(OnboardingDimens.TextButtonHeight))
                }
            }
        }
    }
}
