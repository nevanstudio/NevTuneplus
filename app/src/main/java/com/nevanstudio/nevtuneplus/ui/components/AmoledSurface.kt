// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.nevanstudio.nevtuneplus.ui.theme.LocalAmoledBlack
import dev.chrisbanes.haze.HazePerformanceMode
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle

/** Keeps bars and dialogs black when AMOLED is active, even over artwork. */
@Composable
fun Modifier.amoledHazeEffect(
    state: HazeState,
    style: HazeBlurStyle = HazeBlurStyle {},
    performanceMode: HazePerformanceMode = HazePerformanceMode.Performance,
): Modifier = if (LocalAmoledBlack.current) {
    background(Color.Black)
} else {
    optimizedHazeEffect(state, style, performanceMode)
}
