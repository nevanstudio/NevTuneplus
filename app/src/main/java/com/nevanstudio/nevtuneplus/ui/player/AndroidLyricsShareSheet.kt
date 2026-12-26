// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.player

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.ui.share.SHARE_CARD_MAX_LYRIC_CHARS
import com.nevanstudio.nevtuneplus.ui.share.ShareCardComposerBody
import com.nevanstudio.nevtuneplus.ui.share.ShareCardKind
import com.nevanstudio.nevtuneplus.ui.share.ShareCardRequest
import dev.chrisbanes.haze.HazeState

/**
 * Hosts the native [ShareCardComposerBody] inside [PlayerDrawer] when opened
 * from the Lyrics view or Now Playing screen.
 */
@Composable
internal fun AndroidLyricsShareSheet(
    hazeState: HazeState,
    request: LyricsShareRequest,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shareRequest = remember(request) {
        val joined = request.lines
            .joinToString("\n") { line -> if (line.isGap) "…" else line.text }
            .trim()
            .take(SHARE_CARD_MAX_LYRIC_CHARS)
        val link = request.song.videoId.takeIf { it.isNotBlank() }?.let {
            "https://music.youtube.com/watch?v=$it"
        }
        ShareCardRequest(
            initialKind = ShareCardKind.LYRICS,
            lyricText = joined,
            songTitle = request.song.title,
            artistName = request.song.artist,
            albumName = request.song.albumName.orEmpty(),
            artworkUrl = request.artworkUrl ?: request.song.thumbnailUrl,
            shareUrl = link,
        )
    }

    PlayerDrawer(
        hazeState = hazeState,
        title = stringResource(R.string.lyrics_share_title),
        onDismiss = onDismiss,
        modifier = modifier,
        titleGap = 2.dp,
    ) {
        ShareCardComposerBody(
            request = shareRequest,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

