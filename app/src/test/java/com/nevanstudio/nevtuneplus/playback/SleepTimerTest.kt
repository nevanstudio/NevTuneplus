// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.playback

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerTest {
    @After
    fun resetTimer() {
        SleepTimer.cancel()
    }

    @Test
    fun naturalEndConsumesAfterTrackTimerOnce() {
        SleepTimer.startAfterTrack()

        assertTrue(SleepTimer.consumeAfterTrack(previousEnded = true))
        assertFalse(SleepTimer.afterTrack.value)
        assertFalse(SleepTimer.consumeAfterTrack(previousEnded = true))
    }

    @Test
    fun skippingDoesNotConsumeAfterTrackTimer() {
        SleepTimer.startAfterTrack()

        assertFalse(SleepTimer.consumeAfterTrack(previousEnded = false))
        assertTrue(SleepTimer.afterTrack.value)
    }

    @Test
    fun naturalEndLeavesTimedTimerAlone() {
        SleepTimer.deadline.value = 123L

        assertFalse(SleepTimer.consumeAfterTrack(previousEnded = true))
        assertEquals(123L, SleepTimer.deadline.value)
    }
}
