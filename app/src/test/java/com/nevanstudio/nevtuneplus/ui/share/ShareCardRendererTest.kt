// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ShareCardRendererTest {

    @Test
    fun lyricFontSizeLadder_matchesSpec() {
        assertEquals(40f, lyricFontSizePt(49, square = false), 0f)
        assertEquals(35f, lyricFontSizePt(50, square = false), 0f)
        assertEquals(35f, lyricFontSizePt(89, square = false), 0f)
        assertEquals(31f, lyricFontSizePt(90, square = false), 0f)
        assertEquals(31f, lyricFontSizePt(139, square = false), 0f)
        assertEquals(27f, lyricFontSizePt(140, square = false), 0f)
        assertEquals(27f, lyricFontSizePt(220, square = false), 0f)

        assertEquals(30f, lyricFontSizePt(49, square = true), 0f)
        assertEquals(25f, lyricFontSizePt(50, square = true), 0f)
        assertEquals(21f, lyricFontSizePt(90, square = true), 0f)
        assertEquals(17f, lyricFontSizePt(140, square = true), 0f)
        assertEquals(17f, lyricFontSizePt(220, square = true), 0f)
    }

    @Test
    fun artistCardSizes_matchSpec() {
        assertEquals(30f, artistNameFontSizePt(18, square = false), 0f)
        assertEquals(26f, artistNameFontSizePt(19, square = false), 0f)
        assertEquals(26f, artistNameFontSizePt(28, square = false), 0f)
        assertEquals(24f, artistNameFontSizePt(30, square = false), 0f)

        assertEquals(24f, artistNameFontSizePt(18, square = true), 0f)
        assertEquals(22f, artistNameFontSizePt(24, square = true), 0f)
        assertEquals(20f, artistNameFontSizePt(30, square = true), 0f)

        assertEquals(19f, artistLyricFontSizePt(49, square = false), 0f)
        assertEquals(17f, artistLyricFontSizePt(89, square = false), 0f)
        assertEquals(15f, artistLyricFontSizePt(139, square = false), 0f)
        assertEquals(14f, artistLyricFontSizePt(220, square = false), 0f)

        assertEquals(15f, artistLyricFontSizePt(49, square = true), 0f)
        assertEquals(14f, artistLyricFontSizePt(89, square = true), 0f)
        assertEquals(13f, artistLyricFontSizePt(139, square = true), 0f)
        assertEquals(12f, artistLyricFontSizePt(220, square = true), 0f)
    }

    @Test
    fun paletteExtraction_handlesEdgeCases() {
        // Very dark cover: all skipped -> empty (caller falls back to theme accent)
        assertTrue(extractPaletteFromPixels(IntArray(1600) { argbColor(255, 10, 10, 10) }).isEmpty())
        // Very bright cover: all skipped -> empty
        assertTrue(extractPaletteFromPixels(IntArray(1600) { argbColor(255, 250, 250, 250) }).isEmpty())
        // Transparent cover: all skipped -> empty
        assertTrue(extractPaletteFromPixels(IntArray(1600) { argbColor(100, 255, 0, 0) }).isEmpty())
        // Black & white cover: lightness filters out extremes
        val bw = IntArray(1600) { if (it % 2 == 0) 0xFF000000.toInt() else 0xFFFFFFFF.toInt() }
        assertTrue(extractPaletteFromPixels(bw).isEmpty())

        // Multi-color cover keeps distinct colors (Manhattan distance > 110), max 4
        val colors = listOf(
            argbColor(255, 20, 150, 200),
            argbColor(255, 220, 120, 40),
            argbColor(255, 120, 80, 220),
            argbColor(255, 50, 180, 90),
            argbColor(255, 220, 50, 150),
        )
        val mixed = IntArray(1600) { colors[it % colors.size] }
        val extracted = extractPaletteFromPixels(mixed)
        assertTrue(extracted.size in 1..4)
        for (i in extracted.indices) {
            for (j in i + 1 until extracted.size) {
                val dist = abs(argbRed(extracted[i]) - argbRed(extracted[j])) +
                    abs(argbGreen(extracted[i]) - argbGreen(extracted[j])) +
                    abs(argbBlue(extracted[i]) - argbBlue(extracted[j]))
                assertTrue("Expected distance > 110, got $dist", dist > 110)
            }
        }
    }

    @Test
    fun contrastGuard_enforcesMinimumRatio() {
        val darkText = 0xFF0D1210.toInt()
        val badDarkBg = argbColor(255, 30, 30, 30)
        val fixedLightBg = applyContrastGuard(darkText, badDarkBg)
        assertTrue(wcagContrastRatio(darkText, fixedLightBg) >= 4.5)

        val whiteText = 0xFFFFFFFF.toInt()
        val badLightBg = argbColor(255, 230, 230, 230)
        val fixedDarkBg = applyContrastGuard(whiteText, badLightBg)
        assertTrue(wcagContrastRatio(whiteText, fixedDarkBg) >= 4.5)
    }
}
