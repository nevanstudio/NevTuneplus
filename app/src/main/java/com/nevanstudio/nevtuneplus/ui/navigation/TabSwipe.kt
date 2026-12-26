// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.navigation

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** Resolve a completed horizontal drag to an adjacent tab, without wrapping. */
internal fun tabAfterSwipe(
    current: Int,
    tabCount: Int,
    dragPx: Float,
    thresholdPx: Float,
    isRtl: Boolean,
): Int? {
    if (current !in 0 until tabCount || thresholdPx <= 0f || kotlin.math.abs(dragPx) < thresholdPx) return null
    val forward = if (isRtl) dragPx > 0f else dragPx < 0f
    return (current + if (forward) 1 else -1).takeIf { it in 0 until tabCount }
}

/** Swipe only after a deliberate horizontal drag. Child row gestures take precedence. */
@Composable
internal fun Modifier.pageSwipe(enabled: Boolean, onStep: (Int) -> Unit): Modifier {
    val direction = LocalLayoutDirection.current
    val step by rememberUpdatedState(onStep)
    if (!enabled) return this
    return pointerInput(direction) {
        var drag = 0f
        detectHorizontalDragGestures(
            onDragStart = { drag = 0f },
            onDragCancel = { drag = 0f },
            onDragEnd = {
                if (kotlin.math.abs(drag) >= 56.dp.toPx()) {
                    val forward = if (direction == LayoutDirection.Rtl) drag > 0 else drag < 0
                    step(if (forward) 1 else -1)
                }
                drag = 0f
            },
            onHorizontalDrag = { _, amount -> drag += amount },
        )
    }
}

internal data class DetailSwipeTarget(val id: String, val open: () -> Unit)
