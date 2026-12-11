// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.data.settings.AppSettings

internal object OnboardingColors {
    val Green = Color(0xFF2FAD1F)
    val Black = Color(0xFF000000)
    val Surface = Color(0xFF1E1E22)
    val Line = Color(0xFF3A3A3C)
    val GrayText = Color(0xFF8E8E93)
    val White = Color(0xFFFFFFFF)
}

internal object OnboardingDimens {
    val HorizontalMargin = 24.dp
    val TopMargin = 10.dp
    val BottomPadding = 34.dp
    val TopBarHeight = 44.dp
    val PrimaryButtonHeight = 56.dp
    val PrimaryButtonRadius = 14.dp
    val TextButtonHeight = 44.dp
    val PageSlideOffset = 24.dp
    val EntranceOffset = 8.dp
}

internal object OnboardingMotion {
    const val PAGE_SLIDE_MS = 300
    const val CROSS_FADE_MS = 250
    const val PILL_MS = 250
    const val BUTTON_PRESS_MS = 100
    const val REDUCE_MOTION_FADE_MS = 150
    const val ENTRANCE_ITEM_MS = 250
    const val ENTRANCE_STAGGER_MS = 40
    const val RING_ENTRANCE_MS = 400
    const val RING_STAGGER_MS = 60
    const val RING_PULSE_HALF_MS = 1500
    const val PRESSED_SCALE = 0.97f
}

internal object OnboardingTypography {
    val Title = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        color = OnboardingColors.White,
    )

    val Subtitle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = OnboardingColors.GrayText,
    )

    val PrimaryButton = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = OnboardingColors.Black,
    )

    val TextButton = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        color = OnboardingColors.Green,
    )

    val RowTitle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = OnboardingColors.White,
    )

    val RowBody = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        color = OnboardingColors.White,
    )

    val RowSubtitle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        color = OnboardingColors.GrayText,
    )

    val Caption = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = OnboardingColors.GrayText,
    )
}

/**
 * Resolves whether motion should be reduced, honoring both the system
 * animator duration scale (observed live) and the in-app reduce animation setting.
 */
@Composable
internal fun rememberOnboardingReduceMotion(): Boolean {
    val context = LocalContext.current
    val appReduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()

    var systemAnimationsOff by remember(context) {
        mutableStateOf(isSystemAnimatorScaleZero(context))
    }

    DisposableEffect(context) {
        val resolver = context.contentResolver
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                systemAnimationsOff = isSystemAnimatorScaleZero(context)
            }
        }
        if (uri != null) {
            runCatching { resolver.registerContentObserver(uri, false, observer) }
        }
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
        }
    }

    return appReduceAnimation || systemAnimationsOff
}

private fun isSystemAnimatorScaleZero(context: Context): Boolean =
    runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }.getOrDefault(false)
