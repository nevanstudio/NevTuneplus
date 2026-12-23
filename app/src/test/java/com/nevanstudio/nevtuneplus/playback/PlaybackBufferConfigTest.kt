// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.playback

import androidx.media3.exoplayer.DefaultLoadControl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackBufferConfigTest {

    @Test
    fun allProfileCombinationsSatisfyDefaultLoadControlInvariants() {
        for (isTv in listOf(false, true)) {
            for (isLowRam in listOf(false, true)) {
                for (saveData in listOf(false, true)) {
                    val config = resolvePlaybackBufferConfig(
                        isTv = isTv,
                        isLowRam = isLowRam,
                        saveData = saveData,
                    )
                    assertTrue(
                        "maxBufferMs (${config.maxBufferMs}) < minBufferMs (${config.minBufferMs}) " +
                            "for isTv=$isTv, isLowRam=$isLowRam, saveData=$saveData",
                        config.maxBufferMs >= config.minBufferMs,
                    )
                    assertTrue(config.minBufferMs >= config.startPlaybackMs)
                    assertTrue(config.minBufferMs >= config.resumePlaybackMs)

                    // Exercise Media3's own validation directly.
                    DefaultLoadControl.Builder()
                        .setBufferDurationsMs(
                            config.minBufferMs,
                            config.maxBufferMs,
                            config.startPlaybackMs,
                            config.resumePlaybackMs,
                        )
                        .setTargetBufferBytes(config.targetBufferBytes)
                        .setBackBuffer(config.backBufferMs, true)
                        .build()
                }
            }
        }
    }

    @Test
    fun dataSaverLowersMinBufferBelowMaxBuffer() {
        val config = resolvePlaybackBufferConfig(
            isTv = false,
            isLowRam = false,
            saveData = true,
        )
        assertEquals(DATA_SAVER_MIN_BUFFER_MS, config.minBufferMs)
        assertEquals(DATA_SAVER_MAX_BUFFER_MS, config.maxBufferMs)
        assertTrue(config.minBufferMs < config.maxBufferMs)
        assertEquals(2 * 1024 * 1024, config.targetBufferBytes)
    }

    @Test
    fun defaultProfileRetainsFullFarBuffer() {
        val config = resolvePlaybackBufferConfig(
            isTv = false,
            isLowRam = false,
            saveData = false,
        )
        assertEquals(DefaultLoadControl.DEFAULT_MIN_BUFFER_MS, config.minBufferMs)
        assertEquals(PLAYBACK_FAR_BUFFER_MS, config.maxBufferMs)
        assertEquals(PLAYBACK_FAR_BUFFER_BYTES, config.targetBufferBytes)
    }
}
