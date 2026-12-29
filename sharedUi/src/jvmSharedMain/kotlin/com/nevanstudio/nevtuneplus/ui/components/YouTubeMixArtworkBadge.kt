// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nevanstudio.nevtuneplus.sharedui.resources.Res
import com.nevanstudio.nevtuneplus.sharedui.resources.nevtune_mark
import org.jetbrains.compose.resources.painterResource

/** True for YouTube Music's generated mix artwork, whose covers carry its own source mark. */
fun isYouTubeGeneratedMixArtwork(title: String, browseId: String?): Boolean {
    if (browseId.isNullOrBlank() || browseId.startsWith("spotify:", ignoreCase = true)) return false
    val id = browseId.removePrefix("VL")
    val normalized = title.trim().lowercase()
    return id.startsWith("RD") ||
        normalized == "supermix" ||
        normalized == "your mix" ||
        normalized.matches(Regex("my mix(?:\\s+\\d+)?")) ||
        normalized.matches(Regex("(?:daily|artist|discover|discovery|new release|chill|workout|focus) mix(?:\\s+\\d+)?"))
}

/** Covers the tiny YouTube Music source mark baked into generated mix artwork. */
@Composable
fun YouTubeMixArtworkBadge(
    title: String,
    browseId: String?,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
) {
    if (!isYouTubeGeneratedMixArtwork(title, browseId)) return
    Surface(
        shape = CircleShape,
        color = Color(0xE617191C),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f),
        ),
        modifier = modifier.size(size),
    ) {
        Image(
            painter = painterResource(Res.drawable.nevtune_mark),
            contentDescription = "NevTune+",
            contentScale = ContentScale.Fit,
            modifier = Modifier.padding(size * 0.19f).size(size * 0.62f),
        )
    }
}
