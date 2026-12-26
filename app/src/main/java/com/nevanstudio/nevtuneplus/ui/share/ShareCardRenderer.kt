// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.share

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.text.TextUtils
import android.util.LruCache
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.createBitmap
import androidx.core.graphics.drawable.toBitmap
import androidx.core.graphics.scale
import com.nevanstudio.nevtuneplus.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

const val SHARE_CARD_MAX_LYRIC_CHARS = 220

enum class ShareCardKind { LYRICS, ARTIST }

enum class ShareCardFormat(val refHeightPt: Int, val exportWidth: Int, val exportHeight: Int) {
    STORY(refHeightPt = 640, exportWidth = 1080, exportHeight = 1920),
    SQUARE(refHeightPt = 360, exportWidth = 1080, exportHeight = 1080),
}

enum class ShareCardStyle { DARK, LIGHT, ACCENT }

enum class ShareColorMode { FROM_ARTWORK, SINGLE_COLOR }

/** Preset swatches for "Single color" mode (computed dynamically without locking the user to one hue). */
val SHARE_PRESET_SWATCHES: List<Int> = listOf(
    0xFF1B9FC4.toInt(),
    0xFFD8352A.toInt(),
    0xFF7A5CF0.toInt(),
    0xFFE8A23B.toInt(),
    0xFF2FAD1F.toInt(),
)

/** Request payload handed to the Share Card Composer from any entry point. */
data class ShareCardRequest(
    val initialKind: ShareCardKind,
    val lyricText: String = "",
    val songTitle: String = "",
    val artistName: String = "",
    val albumName: String = "",
    val artworkUrl: String? = null,
    val shareUrl: String? = null,
    val lyricsRestricted: Boolean = false,
)

/** Complete immutable state needed to draw one exact share card bitmap. */
data class ShareCardRenderSpec(
    val kind: ShareCardKind,
    val format: ShareCardFormat,
    val style: ShareCardStyle,
    val colors: List<Int>,
    val lyricText: String,
    val songTitle: String,
    val artistName: String,
    val albumName: String,
    val artwork: Bitmap?,
    val themeAccent: Int,
    val themeOnAccent: Int,
    val themeLightAccent: Int,
    val isRtl: Boolean = false,
)

/** LRU palette cache keyed by artwork URL/identifier so reopening the composer is instant. */
object SharePaletteCache {
    private val cache = LruCache<String, List<Int>>(48)

    fun get(key: String): List<Int>? = cache.get(key)

    fun put(key: String, palette: List<Int>) {
        if (palette.isNotEmpty()) cache.put(key, palette)
    }
}

/**
 * Extracts up to 4 vivid, distinct colors from [bitmap] on-device:
 * - Downscales to 40x40
 * - Skips transparent pixels (alpha < 200) and near-black/white (lightness < 0.12 or > 0.92)
 * - 3-bit-per-channel buckets weighted by count * (0.4 + avgSaturation)
 * - Keeps colors with RGB Manhattan distance > 110
 */
suspend fun extractArtworkPalette(
    bitmap: Bitmap?,
    cacheKey: String? = null,
    fallbackAccent: Int,
): List<Int> = withContext(Dispatchers.Default) {
    if (cacheKey != null) {
        SharePaletteCache.get(cacheKey)?.let { return@withContext it }
    }
    if (bitmap == null || bitmap.isRecycled) {
        return@withContext listOf(fallbackAccent)
    }
    val scaled = runCatching { bitmap.scale(40, 40, filter = true) }.getOrNull()
        ?: return@withContext listOf(fallbackAccent)
    val pixels = IntArray(40 * 40)
    scaled.getPixels(pixels, 0, 40, 0, 0, 40, 40)
    if (scaled !== bitmap) scaled.recycle()

    val extracted = extractPaletteFromPixels(pixels)
    val result = extracted.ifEmpty { listOf(fallbackAccent) }
    if (cacheKey != null) SharePaletteCache.put(cacheKey, result)
    result
}

internal fun extractPaletteFromPixels(pixels: IntArray): List<Int> {
    class Bucket(var n: Int = 0, var r: Long = 0, var g: Long = 0, var b: Long = 0, var s: Float = 0f)
    val buckets = HashMap<Int, Bucket>()
    for (px in pixels) {
        val a = argbAlpha(px)
        if (a < 200) continue
        val r = argbRed(px)
        val g = argbGreen(px)
        val b = argbBlue(px)
        val mx = max(r, max(g, b))
        val mn = min(r, min(g, b))
        val sat = if (mx > 0) (mx - mn).toFloat() / mx.toFloat() else 0f
        val l = (mx + mn) / 510f
        if (l < 0.12f || l > 0.92f) continue
        val key = ((r shr 5) shl 6) or ((g shr 5) shl 3) or (b shr 5)
        val bucket = buckets.getOrPut(key) { Bucket() }
        bucket.n++
        bucket.r += r
        bucket.g += g
        bucket.b += b
        bucket.s += sat
    }
    data class Candidate(val r: Int, val g: Int, val b: Int, val weight: Float)
    val sorted = buckets.values
        .map { o ->
            val avgS = o.s / o.n
            Candidate(
                r = (o.r.toFloat() / o.n).roundToInt(),
                g = (o.g.toFloat() / o.n).roundToInt(),
                b = (o.b.toFloat() / o.n).roundToInt(),
                weight = o.n * (0.4f + avgS),
            )
        }
        .sortedByDescending { it.weight }

    val kept = mutableListOf<Candidate>()
    for (c in sorted) {
        if (kept.size >= 4) break
        val distinct = kept.all { p ->
            abs(p.r - c.r) + abs(p.g - c.g) + abs(p.b - c.b) > 110
        }
        if (distinct) kept.add(c)
    }
    return kept.map { argbColor(255, it.r, it.g, it.b) }
}

// ── Typography scale helpers (matching HTML prototype reference 360pt) ──────

internal fun lyricFontSizePt(charCount: Int, square: Boolean): Float {
    val base = if (square) 30f else 40f
    return when {
        charCount < 50 -> base
        charCount < 90 -> base - 5f
        charCount < 140 -> base - 9f
        else -> base - 13f
    }
}

internal fun artistNameFontSizePt(charCount: Int, square: Boolean): Float = when {
    charCount > 28 -> if (square) 20f else 24f
    charCount > 18 -> if (square) 22f else 26f
    else -> if (square) 24f else 30f
}

internal fun artistLyricFontSizePt(charCount: Int, square: Boolean): Float = when {
    charCount < 50 -> if (square) 15f else 19f
    charCount < 90 -> if (square) 14f else 17f
    charCount < 140 -> if (square) 13f else 15f
    else -> if (square) 12f else 14f
}

// ── Theme & WCAG 4.5:1 Contrast Guard ────────────────────────────────────────

private data class ResolvedCardTheme(
    val bgTop: Int,
    val bgBottom: Int,
    val glow1: Int?,
    val glow2: Int?,
    val glow3: Int?,
    val textColor: Int,
    val quoteColor: Int,
    val plusColor: Int,
    val glassFill: Int,
    val ruleColor: Int,
    val innerBorderColor: Int,
    val logoCutoutColor: Int,
    val shadowColor: Int,
    val gradientAngleDeg: Float,
)

internal fun argbAlpha(color: Int): Int = (color ushr 24) and 0xFF
internal fun argbRed(color: Int): Int = (color ushr 16) and 0xFF
internal fun argbGreen(color: Int): Int = (color ushr 8) and 0xFF
internal fun argbBlue(color: Int): Int = color and 0xFF
internal fun argbColor(a: Int, r: Int, g: Int, b: Int): Int =
    ((a and 0xFF) shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)

private fun relativeLuminance(color: Int): Double {
    fun linear(channel: Int): Double {
        val c = channel / 255.0
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linear(argbRed(color)) + 0.7152 * linear(argbGreen(color)) + 0.0722 * linear(argbBlue(color))
}

internal fun mixColor(a: Int, b: Int, t: Float): Int {
    val ct = t.coerceIn(0f, 1f)
    return argbColor(
        255,
        (argbRed(a) * (1f - ct) + argbRed(b) * ct).roundToInt(),
        (argbGreen(a) * (1f - ct) + argbGreen(b) * ct).roundToInt(),
        (argbBlue(a) * (1f - ct) + argbBlue(b) * ct).roundToInt(),
    )
}

internal fun withAlpha(color: Int, alpha: Float): Int =
    argbColor((alpha.coerceIn(0f, 1f) * 255f).roundToInt(), argbRed(color), argbGreen(color), argbBlue(color))

internal fun wcagContrastRatio(fg: Int, bg: Int): Double {
    val l1 = relativeLuminance(fg)
    val l2 = relativeLuminance(bg)
    return (max(l1, l2) + 0.05) / (min(l1, l2) + 0.05)
}

/**
 * Adjusts [bgColor] darker or lighter (never changing [textColor]) until WCAG contrast
 * against [textColor] is at least 4.5:1.
 */
internal fun applyContrastGuard(textColor: Int, bgColor: Int, minContrast: Double = 4.5): Int {
    if (wcagContrastRatio(textColor, bgColor) >= minContrast) return bgColor
    val targetEndpoint = if (relativeLuminance(textColor) > 0.5) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
    var candidate = bgColor
    for (step in 1..20) {
        candidate = mixColor(bgColor, targetEndpoint, step / 20f)
        if (wcagContrastRatio(textColor, candidate) >= minContrast) return candidate
    }
    return targetEndpoint
}

private fun resolveCardTheme(spec: ShareCardRenderSpec): ResolvedCardTheme {
    val c1 = spec.colors.getOrNull(0) ?: spec.themeAccent
    val c2 = spec.colors.getOrNull(1) ?: c1
    val c3 = spec.colors.getOrNull(2) ?: c2

    return when (spec.style) {
        ShareCardStyle.LIGHT -> {
            val text = 0xFF0D1210.toInt()
            val top = applyContrastGuard(text, mixColor(c1, Color.WHITE, 0.88f))
            val bot = applyContrastGuard(text, mixColor(c2, Color.WHITE, 0.72f))
            val mid = mixColor(top, bot, 0.5f)
            ResolvedCardTheme(
                bgTop = top,
                bgBottom = bot,
                glow1 = null,
                glow2 = null,
                glow3 = null,
                textColor = text,
                quoteColor = mixColor(c1, Color.BLACK, 0.15f),
                plusColor = mixColor(spec.themeAccent, Color.BLACK, 0.12f),
                glassFill = Color.argb(15, 0, 0, 0), // 6% black
                ruleColor = Color.argb(46, 0, 0, 0), // 18%
                innerBorderColor = Color.argb(30, 0, 0, 0),
                logoCutoutColor = mid,
                shadowColor = withAlpha(c1, 0.45f),
                gradientAngleDeg = 160f,
            )
        }
        ShareCardStyle.ACCENT -> {
            val text = spec.themeOnAccent
            val lighter = mixColor(spec.themeAccent, Color.WHITE, 0.10f)
            val darker = mixColor(spec.themeAccent, Color.BLACK, 0.28f)
            val top = applyContrastGuard(text, lighter)
            val bot = applyContrastGuard(text, darker)
            val mid = mixColor(top, bot, 0.5f)
            ResolvedCardTheme(
                bgTop = top,
                bgBottom = bot,
                glow1 = null,
                glow2 = null,
                glow3 = null,
                textColor = text,
                quoteColor = text,
                plusColor = text,
                glassFill = Color.argb(36, 0, 0, 0), // 14% black
                ruleColor = Color.argb(46, Color.red(text), Color.green(text), Color.blue(text)),
                innerBorderColor = Color.argb(40, 255, 255, 255),
                logoCutoutColor = mid,
                shadowColor = withAlpha(Color.BLACK, 0.35f),
                gradientAngleDeg = 160f,
            )
        }
        ShareCardStyle.DARK -> {
            val text = Color.WHITE
            val top = applyContrastGuard(text, mixColor(c1, Color.BLACK, 0.80f))
            val bot = applyContrastGuard(text, mixColor(c1, Color.BLACK, 0.92f))
            val mid = mixColor(top, bot, 0.5f)
            ResolvedCardTheme(
                bgTop = top,
                bgBottom = bot,
                glow1 = withAlpha(c1, 0.55f),
                glow2 = withAlpha(c2, 0.40f),
                glow3 = withAlpha(c3, 0.20f),
                textColor = text,
                quoteColor = spec.themeLightAccent,
                plusColor = spec.themeAccent,
                glassFill = Color.argb(26, 255, 255, 255), // 10% white
                ruleColor = Color.argb(46, 255, 255, 255), // 18% white
                innerBorderColor = Color.argb(36, 255, 255, 255), // 14% white
                logoCutoutColor = mid,
                shadowColor = withAlpha(c1, 0.80f),
                gradientAngleDeg = 180f,
            )
        }
    }
}

// ── Single Source-of-Truth Off-Screen Renderer ──────────────────────────────

/**
 * Renders either a Lyrics card or an Artist card at full export resolution
 * (1080×1920 Story or 1080×1080 Square), opaque sRGB PNG with NO rounded outer corners.
 *
 * The composer preview displays this exact bitmap, guaranteeing preview and export match 1:1.
 */
suspend fun renderShareCard(
    context: Context,
    spec: ShareCardRenderSpec,
): Bitmap = withContext(Dispatchers.Default) {
    val w = spec.format.exportWidth
    val h = spec.format.exportHeight
    val s = w / 360f // 3.0x scale factor (360pt -> 1080px)
    val square = spec.format == ShareCardFormat.SQUARE

    val theme = resolveCardTheme(spec)
    val bitmap = createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    // 1. Opaque background gradient + optional dark radial glows
    drawCardBackground(canvas, w.toFloat(), h.toFloat(), theme)

    // 2. Load fonts (ExtraBold/Bold/SemiBold/Medium)
    val extraBold = loadFont(context, R.font.sf_pro_display_heavy, Typeface.BOLD)
    val bold = loadFont(context, R.font.sf_pro_display_bold, Typeface.BOLD)
    val semiBold = loadFont(context, R.font.sf_pro_display_semibold, Typeface.BOLD)
    val medium = loadFont(context, R.font.sf_pro_display_medium, Typeface.NORMAL)

    val padX = 26f * s
    val padTop = 26f * s
    val padBottom = 24f * s
    val contentW = w - padX * 2f

    // 3. Top row: real NevTune+ logo mark asset + card tag ("LYRICS" or "ARTIST")
    val topRowHeight = 32f * s
    drawTopRow(
        canvas = canvas,
        context = context,
        padX = padX,
        padTop = padTop,
        contentW = contentW,
        rowHeight = topRowHeight,
        scale = s,
        tagText = context.getString(
            if (spec.kind == ShareCardKind.LYRICS) R.string.share_card_tag_lyrics
            else R.string.share_card_tag_artist,
        ).uppercase(Locale.getDefault()),
        theme = theme,
        extraBold = extraBold,
        bold = bold,
        isRtl = spec.isRtl,
    )

    val bodyTop = padTop + topRowHeight
    val rawLyric = spec.lyricText.trim().take(SHARE_CARD_MAX_LYRIC_CHARS)
        .ifBlank { context.getString(R.string.share_card_lyric_placeholder) }

    when (spec.kind) {
        ShareCardKind.LYRICS -> drawLyricsCardBody(
            canvas = canvas,
            context = context,
            spec = spec,
            theme = theme,
            lyric = rawLyric,
            padX = padX,
            bodyTop = bodyTop,
            bottomEdge = h - padBottom,
            contentW = contentW,
            scale = s,
            square = square,
            extraBold = extraBold,
            bold = bold,
            semiBold = semiBold,
            medium = medium,
        )
        ShareCardKind.ARTIST -> drawArtistCardBody(
            canvas = canvas,
            context = context,
            spec = spec,
            theme = theme,
            lyric = rawLyric,
            padX = padX,
            bodyTop = bodyTop,
            bottomEdge = h - padBottom,
            contentW = contentW,
            scale = s,
            square = square,
            extraBold = extraBold,
            semiBold = semiBold,
            medium = medium,
        )
    }

    bitmap
}

private fun drawCardBackground(canvas: Canvas, w: Float, h: Float, theme: ResolvedCardTheme) {
    val rad = (theme.gradientAngleDeg - 90f) * (PI / 180.0)
    val dx = cos(rad).toFloat() * w * 0.5f
    val dy = sin(rad).toFloat() * h * 0.5f
    val cx = w * 0.5f
    val cy = h * 0.5f
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            cx - dx, cy - dy, cx + dx, cy + dy,
            theme.bgTop, theme.bgBottom,
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, w, h, bgPaint)

    val maxDim = max(w, h)
    theme.glow1?.let { color ->
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.85f, h * 0.08f, maxDim * 0.55f,
                intArrayOf(color, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, p)
    }
    theme.glow2?.let { color ->
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.10f, h * 0.95f, maxDim * 0.55f,
                intArrayOf(color, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, p)
    }
    theme.glow3?.let { color ->
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.15f, h * 0.40f, maxDim * 0.45f,
                intArrayOf(color, Color.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, p)
    }
}

private fun drawTopRow(
    canvas: Canvas,
    context: Context,
    padX: Float,
    padTop: Float,
    contentW: Float,
    rowHeight: Float,
    scale: Float,
    tagText: String,
    theme: ResolvedCardTheme,
    extraBold: Typeface,
    bold: Typeface,
    isRtl: Boolean,
) {
    val logoSize = (30f * scale).roundToInt()
    val logoBitmap = loadBrandMarkBitmap(context, logoSize, theme.textColor, theme.logoCutoutColor)
    val logoY = padTop + (rowHeight - logoSize) / 2f

    val wordPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = extraBold
        textSize = 16f * scale
        color = theme.textColor
        letterSpacing = -0.02f
    }
    val plusPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = extraBold
        textSize = 16f * scale
        color = theme.plusColor
    }
    val wordWidth = wordPaint.measureText("NevTune")
    val plusWidth = plusPaint.measureText("+")
    val logoGap = 7f * scale
    val wordBaseline = padTop + rowHeight / 2f - (wordPaint.descent() + wordPaint.ascent()) / 2f

    if (isRtl) {
        val rightEdge = padX + contentW
        val logoX = rightEdge - logoSize
        logoBitmap?.let { canvas.drawBitmap(it, logoX, logoY, null) }
        val wordX = logoX - logoGap - wordWidth - plusWidth
        canvas.drawText("+", wordX, wordBaseline, plusPaint)
        canvas.drawText("NevTune", wordX + plusWidth, wordBaseline, wordPaint)
    } else {
        logoBitmap?.let { canvas.drawBitmap(it, padX, logoY, null) }
        val wordX = padX + logoSize + logoGap
        canvas.drawText("NevTune", wordX, wordBaseline, wordPaint)
        canvas.drawText("+", wordX + wordWidth, wordBaseline, plusPaint)
    }

    val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = bold
        textSize = 11f * scale
        color = withAlpha(theme.textColor, 0.60f)
        letterSpacing = 0.08f
        textAlign = if (isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
    }
    val tagBaseline = padTop + rowHeight / 2f - (tagPaint.descent() + tagPaint.ascent()) / 2f
    val tagX = if (isRtl) padX else padX + contentW
    canvas.drawText(tagText, tagX, tagBaseline, tagPaint)
}

/**
 * Loads the real vector asset [R.drawable.ic_onboarding_logo_mark] (never redrawn manually),
 * tinting the mark to [fgColor] and swapping its inner triangle fill to [innerTriangleColor].
 */
private fun loadBrandMarkBitmap(
    context: Context,
    sizePx: Int,
    fgColor: Int,
    innerTriangleColor: Int,
): Bitmap? {
    val drawable = ContextCompat.getDrawable(context, R.drawable.ic_onboarding_logo_mark) ?: return null
    val raw = drawable.toBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(sizePx * sizePx)
    raw.getPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    val fgR = Color.red(fgColor)
    val fgG = Color.green(fgColor)
    val fgB = Color.blue(fgColor)
    val bgR = Color.red(innerTriangleColor)
    val bgG = Color.green(innerTriangleColor)
    val bgB = Color.blue(innerTriangleColor)
    for (i in pixels.indices) {
        val px = pixels[i]
        val a = Color.alpha(px)
        if (a < 10) continue
        val r = Color.red(px)
        val g = Color.green(px)
        val b = Color.blue(px)
        // Original asset uses green (#2FAD1F) for circle + arcs and dark gray (#1E1E22) for the inner triangle.
        val isGreenMark = g > r + 40 && g > b + 40
        pixels[i] = if (isGreenMark) {
            Color.argb(a, fgR, fgG, fgB)
        } else {
            Color.argb(a, bgR, bgG, bgB)
        }
    }
    raw.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
    return raw
}

private fun drawLyricsCardBody(
    canvas: Canvas,
    context: Context,
    spec: ShareCardRenderSpec,
    theme: ResolvedCardTheme,
    lyric: String,
    padX: Float,
    bodyTop: Float,
    bottomEdge: Float,
    contentW: Float,
    scale: Float,
    square: Boolean,
    extraBold: Typeface,
    bold: Typeface,
    semiBold: Typeface,
    medium: Typeface,
) {
    val artSize = (if (square) 50f else 58f) * scale
    val footerTop = bottomEdge - artSize
    val ruleY = footerTop - 18f * scale
    val freeTop = bodyTop + 10f * scale
    val freeBottom = ruleY - 14f * scale
    val freeH = (freeBottom - freeTop).coerceAtLeast(1f)

    // Lyric text layout at prototype size ladder
    val fontSizePx = lyricFontSizePt(lyric.length, square) * scale
    val lyricPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = extraBold
        textSize = fontSizePx
        color = theme.textColor
        letterSpacing = -0.03f
    }
    val quoteHeight = 46f * scale
    val maxLyricH = (freeH - quoteHeight).coerceAtLeast(fontSizePx * 1.2f)
    val lyricLayout = buildClippedStaticLayout(
        text = lyric,
        paint = lyricPaint,
        widthPx = contentW.roundToInt(),
        maxHeightPx = maxLyricH.roundToInt(),
        lineSpacingMult = 1.14f,
        alignment = Layout.Alignment.ALIGN_NORMAL,
        isRtl = spec.isRtl,
    )

    val totalBlockH = quoteHeight + lyricLayout.height
    val blockStartY = freeTop + ((freeH - totalBlockH) / 2f).coerceAtLeast(0f)

    // 76pt quote mark
    val quotePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = extraBold
        textSize = 76f * scale
        color = theme.quoteColor
        textAlign = if (spec.isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
    }
    val quoteX = if (spec.isRtl) padX + contentW else padX
    val quoteBaseline = blockStartY - quotePaint.ascent() * 0.72f
    canvas.drawText("“", quoteX, quoteBaseline, quotePaint)

    // Lyric block (strictly clipped to free space)
    canvas.save()
    canvas.clipRect(padX, freeTop, padX + contentW, freeBottom)
    canvas.translate(padX, blockStartY + quoteHeight)
    lyricLayout.draw(canvas)
    canvas.restore()

    // 1pt divider rule
    val rulePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = theme.ruleColor
        strokeWidth = 1f * scale
    }
    canvas.drawLine(padX, ruleY, padX + contentW, ruleY, rulePaint)

    // Footer: artwork + title/artist + "Listen on\nNevTune+"
    val listenPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = semiBold
        textSize = 11f * scale
        color = withAlpha(theme.textColor, 0.60f)
        textAlign = if (spec.isRtl) Paint.Align.LEFT else Paint.Align.RIGHT
    }
    val line1 = context.getString(R.string.share_card_listen_line1)
    val line2 = "NevTune+"
    val listenW = max(listenPaint.measureText(line1), listenPaint.measureText(line2)) + 8f * scale
    val listenX = if (spec.isRtl) padX else padX + contentW
    val listenCenterY = footerTop + artSize / 2f
    canvas.drawText(line1, listenX, listenCenterY - 2f * scale, listenPaint)
    canvas.drawText(line2, listenX, listenCenterY + 13f * scale, listenPaint)

    val artX = if (spec.isRtl) padX + contentW - artSize else padX
    drawRoundedArtwork(
        canvas = canvas,
        bitmap = spec.artwork,
        fallbackColor = spec.colors.firstOrNull() ?: spec.themeAccent,
        left = artX,
        top = footerTop,
        size = artSize,
        cornerRadius = 14f * scale,
        innerBorderColor = theme.innerBorderColor,
        innerBorderWidth = 1f * scale,
    )

    val textGap = 14f * scale
    val textW = (contentW - artSize - listenW - textGap * 2f).coerceAtLeast(10f)
    val textStartX = if (spec.isRtl) padX + listenW + textGap else padX + artSize + textGap

    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = bold
        textSize = 17f * scale
        color = theme.textColor
        textAlign = if (spec.isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
    }
    val artistPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = medium
        textSize = 15f * scale
        color = withAlpha(theme.textColor, 0.65f)
        textAlign = if (spec.isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
    }
    val ellTitle = TextUtils.ellipsize(spec.songTitle, titlePaint, textW, TextUtils.TruncateAt.END).toString()
    val ellArtist = TextUtils.ellipsize(spec.artistName, artistPaint, textW, TextUtils.TruncateAt.END).toString()
    val drawTextX = if (spec.isRtl) textStartX + textW else textStartX
    val titleY = footerTop + artSize * 0.44f
    val artistY = footerTop + artSize * 0.80f
    canvas.drawText(ellTitle, drawTextX, titleY, titlePaint)
    canvas.drawText(ellArtist, drawTextX, artistY, artistPaint)
}

private fun drawArtistCardBody(
    canvas: Canvas,
    context: Context,
    spec: ShareCardRenderSpec,
    theme: ResolvedCardTheme,
    lyric: String,
    padX: Float,
    bodyTop: Float,
    bottomEdge: Float,
    contentW: Float,
    scale: Float,
    square: Boolean,
    extraBold: Typeface,
    semiBold: Typeface,
    medium: Typeface,
) {
    // Bottom footer label centered
    val listenPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = semiBold
        textSize = 11f * scale
        color = withAlpha(theme.textColor, 0.60f)
        textAlign = Paint.Align.CENTER
    }
    val footerBaseline = bottomEdge - listenPaint.descent()
    canvas.drawText(context.getString(R.string.share_card_listen_single), padX + contentW / 2f, footerBaseline, listenPaint)
    val availBottom = footerBaseline + listenPaint.ascent() - 12f * scale
    val availH = (availBottom - bodyTop).coerceAtLeast(1f)

    val artistFontPx = artistNameFontSizePt(spec.artistName.length, square) * scale
    val artistPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = extraBold
        textSize = artistFontPx
        color = theme.textColor
        letterSpacing = -0.03f
    }
    val metaLine = buildString {
        append(spec.songTitle)
        if (spec.albumName.isNotBlank()) {
            append(" · ")
            append(spec.albumName)
        }
    }
    val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = medium
        textSize = 14f * scale
        color = withAlpha(theme.textColor, 0.65f)
    }

    val panelPadH = 16f * scale
    val panelPadV = 14f * scale
    val panelMaxH = (if (square) 112f else 150f) * scale
    val lyricFontPx = artistLyricFontSizePt(lyric.length, square) * scale
    val lyricPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = semiBold
        textSize = lyricFontPx
        color = theme.textColor
    }
    val quotedLyric = "“$lyric”"
    val maxLyricInnerH = (panelMaxH - panelPadV * 2f).coerceAtLeast(lyricFontPx)
    val lyricLayout = buildClippedStaticLayout(
        text = quotedLyric,
        paint = lyricPaint,
        widthPx = (contentW - panelPadH * 2f).roundToInt(),
        maxHeightPx = maxLyricInnerH.roundToInt(),
        lineSpacingMult = 1.35f,
        alignment = Layout.Alignment.ALIGN_NORMAL,
        isRtl = spec.isRtl,
    )
    val panelH = min(panelMaxH, lyricLayout.height + panelPadV * 2f)

    if (square) {
        val artSize = 116f * scale
        val gap = 16f * scale
        val textW = (contentW - artSize - gap).coerceAtLeast(10f)
        val artistLayout = buildClippedStaticLayout(
            text = spec.artistName,
            paint = artistPaint,
            widthPx = textW.roundToInt(),
            maxHeightPx = (artistFontPx * 2.4f).roundToInt(),
            lineSpacingMult = 1.12f,
            alignment = Layout.Alignment.ALIGN_NORMAL,
            isRtl = spec.isRtl,
            maxLines = 2,
        )
        val rowH = max(artSize, artistLayout.height + 24f * scale)
        val panelGap = 14f * scale
        val totalH = rowH + panelGap + panelH
        val startY = bodyTop + ((availH - totalH) / 2f).coerceAtLeast(0f)

        val artX = if (spec.isRtl) padX + contentW - artSize else padX
        val artY = startY + (rowH - artSize) / 2f
        drawArtworkShadow(canvas, artX, artY, artSize, 18f * scale, theme.shadowColor, 22f * scale, 44f * scale)
        drawRoundedArtwork(
            canvas, spec.artwork, spec.colors.firstOrNull() ?: spec.themeAccent,
            artX, artY, artSize, 18f * scale, theme.innerBorderColor, 1f * scale,
        )

        val textX = if (spec.isRtl) padX else padX + artSize + gap
        val textBlockH = artistLayout.height + 24f * scale
        val textY = startY + (rowH - textBlockH) / 2f
        canvas.save()
        canvas.translate(textX, textY)
        artistLayout.draw(canvas)
        canvas.restore()

        val ellMeta = TextUtils.ellipsize(metaLine, metaPaint, textW, TextUtils.TruncateAt.END).toString()
        metaPaint.textAlign = if (spec.isRtl) Paint.Align.RIGHT else Paint.Align.LEFT
        val metaX = if (spec.isRtl) textX + textW else textX
        canvas.drawText(ellMeta, metaX, textY + artistLayout.height + 18f * scale, metaPaint)

        val panelTop = startY + rowH + panelGap
        drawLyricPanel(canvas, padX, panelTop, contentW, panelH, 20f * scale, theme.glassFill, panelPadH, panelPadV, lyricLayout)
    } else {
        val artSize = 236f * scale
        val artistLayout = buildClippedStaticLayout(
            text = spec.artistName,
            paint = artistPaint,
            widthPx = contentW.roundToInt(),
            maxHeightPx = (artistFontPx * 2.4f).roundToInt(),
            lineSpacingMult = 1.12f,
            alignment = Layout.Alignment.ALIGN_CENTER,
            isRtl = spec.isRtl,
            maxLines = 2,
        )
        val totalH = artSize + 20f * scale + artistLayout.height + 22f * scale + 18f * scale + panelH
        val startY = bodyTop + ((availH - totalH) / 2f).coerceAtLeast(0f)

        val artX = padX + (contentW - artSize) / 2f
        drawArtworkShadow(canvas, artX, startY, artSize, 26f * scale, theme.shadowColor, 22f * scale, 44f * scale)
        drawRoundedArtwork(
            canvas, spec.artwork, spec.colors.firstOrNull() ?: spec.themeAccent,
            artX, startY, artSize, 26f * scale, theme.innerBorderColor, 1f * scale,
        )

        val artistY = startY + artSize + 20f * scale
        canvas.save()
        canvas.translate(padX, artistY)
        artistLayout.draw(canvas)
        canvas.restore()

        val ellMeta = TextUtils.ellipsize(metaLine, metaPaint, contentW, TextUtils.TruncateAt.END).toString()
        metaPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(ellMeta, padX + contentW / 2f, artistY + artistLayout.height + 18f * scale, metaPaint)

        val panelTop = artistY + artistLayout.height + 22f * scale + 18f * scale
        drawLyricPanel(canvas, padX, panelTop, contentW, panelH, 20f * scale, theme.glassFill, panelPadH, panelPadV, lyricLayout)
    }
}

private fun drawLyricPanel(
    canvas: Canvas,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    radius: Float,
    fillColor: Int,
    padH: Float,
    padV: Float,
    layout: StaticLayout,
) {
    val rect = RectF(left, top, left + width, top + height)
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
    canvas.drawRoundRect(rect, radius, radius, bgPaint)
    canvas.save()
    canvas.clipRect(left + padH, top + padV, left + width - padH, top + height - padV)
    canvas.translate(left + padH, top + padV)
    layout.draw(canvas)
    canvas.restore()
}

private fun drawArtworkShadow(
    canvas: Canvas,
    left: Float,
    top: Float,
    size: Float,
    radius: Float,
    color: Int,
    offsetY: Float,
    blurRadius: Float,
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        maskFilter = BlurMaskFilter((blurRadius * 0.55f).coerceAtLeast(1f), BlurMaskFilter.Blur.NORMAL)
    }
    canvas.drawRoundRect(
        RectF(left + 12f, top + offsetY, left + size - 12f, top + size + offsetY - 12f),
        radius, radius, paint,
    )
}

private fun drawRoundedArtwork(
    canvas: Canvas,
    bitmap: Bitmap?,
    fallbackColor: Int,
    left: Float,
    top: Float,
    size: Float,
    cornerRadius: Float,
    innerBorderColor: Int,
    innerBorderWidth: Float,
) {
    val rect = RectF(left, top, left + size, top + size)
    if (bitmap != null && !bitmap.isRecycled) {
        val shader = BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val matrix = Matrix()
        val scaleFactor = max(size / bitmap.width, size / bitmap.height)
        val dx = left + (size - bitmap.width * scaleFactor) * 0.5f
        val dy = top + (size - bitmap.height * scaleFactor) * 0.5f
        matrix.setScale(scaleFactor, scaleFactor)
        matrix.postTranslate(dx, dy)
        shader.setLocalMatrix(matrix)
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, p)
    } else {
        // Missing artwork placeholder gradient from theme accent / palette color
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                left, top, left + size, top + size,
                mixColor(fallbackColor, Color.WHITE, 0.10f),
                mixColor(fallbackColor, Color.BLACK, 0.70f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(rect, cornerRadius, cornerRadius, p)
    }
    val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = innerBorderWidth
        color = innerBorderColor
    }
    canvas.drawRoundRect(
        RectF(
            left + innerBorderWidth / 2f,
            top + innerBorderWidth / 2f,
            left + size - innerBorderWidth / 2f,
            top + size - innerBorderWidth / 2f,
        ),
        cornerRadius, cornerRadius, border,
    )
}

private fun buildClippedStaticLayout(
    text: String,
    paint: TextPaint,
    widthPx: Int,
    maxHeightPx: Int,
    lineSpacingMult: Float,
    alignment: Layout.Alignment,
    isRtl: Boolean,
    maxLines: Int = Int.MAX_VALUE,
): StaticLayout {
    val dir = if (isRtl) TextDirectionHeuristics.RTL else TextDirectionHeuristics.FIRSTSTRONG_LTR
    val full = StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(1))
        .setAlignment(alignment)
        .setTextDirection(dir)
        .setLineSpacing(0f, lineSpacingMult)
        .setIncludePad(false)
        .build()

    var allowedLines = min(full.lineCount, maxLines)
    while (allowedLines > 1 && full.getLineBottom(allowedLines - 1) > maxHeightPx) {
        allowedLines--
    }
    if (allowedLines >= full.lineCount && full.height <= maxHeightPx) {
        return full
    }
    return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx.coerceAtLeast(1))
        .setAlignment(alignment)
        .setTextDirection(dir)
        .setLineSpacing(0f, lineSpacingMult)
        .setIncludePad(false)
        .setMaxLines(allowedLines.coerceAtLeast(1))
        .setEllipsize(TextUtils.TruncateAt.END)
        .build()
}

private fun loadFont(context: Context, resId: Int, fallbackStyle: Int): Typeface =
    runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
        ?: Typeface.create(Typeface.DEFAULT, fallbackStyle)
