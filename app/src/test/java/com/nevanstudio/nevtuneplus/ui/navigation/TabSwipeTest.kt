// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TabSwipeTest {
    @Test
    fun swipesIntoLibraryFromEitherNeighbor() {
        assertEquals(2, tabAfterSwipe(1, 4, -80f, 56f, false))
        assertEquals(2, tabAfterSwipe(3, 4, 80f, 56f, false))
    }

    @Test
    fun respectsRtlAndDoesNotWrap() {
        assertEquals(2, tabAfterSwipe(1, 4, 80f, 56f, true))
        assertNull(tabAfterSwipe(0, 4, 80f, 56f, false))
        assertNull(tabAfterSwipe(3, 4, -80f, 56f, false))
    }

    @Test
    fun ignoresShortDragsAndInvalidTabs() {
        assertNull(tabAfterSwipe(1, 4, -20f, 56f, false))
        assertNull(tabAfterSwipe(-1, 4, -80f, 56f, false))
    }
}
