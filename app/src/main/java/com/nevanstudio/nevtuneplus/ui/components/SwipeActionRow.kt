// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.data.settings.AppSettings

@Composable
fun SwipeActionRow(
    shape: Shape,
    accentColor: Color,
    accentTintColor: Color,
    onSwipe: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    val playNext by AppSettings.swipeToPlayNext.collectAsStateWithLifecycle()
    if (!enabled) {
        content()
        return
    }
    SwipeQueueRow(
        onSwipe = onSwipe,
        playNext = playNext,
        accent = accentColor,
        tint = accentTintColor,
        modifier = modifier.clip(shape),
        content = content,
    )
}
