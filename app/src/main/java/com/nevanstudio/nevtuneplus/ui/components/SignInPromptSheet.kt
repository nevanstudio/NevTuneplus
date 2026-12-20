// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.components

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Which user action opened [SignInPromptSheet]. */
enum class SignInPromptTrigger {
    PLAYS,
    PLAYLIST,
    SAVE,
}

private val SheetEasing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
private const val SHEET_SLIDE_MS = 380
private const val SCRIM_FADE_MS = 250
private const val TIP_ANIM_MS = 280
private const val TIP_AUTO_HIDE_MS = 9_000L

@Composable
internal fun rememberReduceMotion(): Boolean {
    val context = LocalContext.current
    val appReduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val systemAnimationsOff = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f,
            ) == 0f
        }.getOrDefault(false)
    }
    return appReduceAnimation || systemAnimationsOff
}

/**
 * Contextual iOS-style bottom sheet inviting a signed-out listener to sign in
 * with YouTube. Styled exclusively from dynamic Material 3 theme tokens.
 */
@Composable
fun SignInPromptSheet(
    trigger: SignInPromptTrigger?,
    onSignIn: () -> Unit,
    onDismiss: (dontShowAgain: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastTrigger by remember { mutableStateOf(trigger) }
    if (trigger != null && trigger != lastTrigger) {
        SideEffect { lastTrigger = trigger }
    }
    val open = trigger != null
    val shownTrigger = trigger ?: lastTrigger ?: return

    var dontShowAgain by remember { mutableStateOf(false) }
    LaunchedEffect(open, trigger) {
        if (open) dontShowAgain = false
    }

    val reduceMotion = rememberReduceMotion()
    val scrimAlpha = remember { Animatable(0f) }
    val sheetProgress = remember { Animatable(0f) }
    var keepComposed by remember { mutableStateOf(open) }

    LaunchedEffect(open, reduceMotion) {
        if (open) {
            keepComposed = true
            if (reduceMotion) {
                scrimAlpha.snapTo(1f)
                sheetProgress.snapTo(1f)
            } else {
                launch {
                    scrimAlpha.animateTo(1f, tween(SCRIM_FADE_MS))
                }
                sheetProgress.animateTo(1f, tween(SHEET_SLIDE_MS, easing = SheetEasing))
            }
        } else {
            if (reduceMotion) {
                scrimAlpha.snapTo(0f)
                sheetProgress.snapTo(0f)
            } else {
                val scrimJob = launch {
                    scrimAlpha.animateTo(0f, tween(SCRIM_FADE_MS))
                }
                sheetProgress.animateTo(0f, tween(SHEET_SLIDE_MS, easing = SheetEasing))
                scrimJob.join()
            }
            keepComposed = false
        }
    }

    if (!open && !keepComposed) return

    BackHandler(enabled = open) {
        onDismiss(dontShowAgain)
    }

    val colorScheme = MaterialTheme.colorScheme
    val lineColor = colorScheme.onSurface.copy(alpha = 0.09f)
    val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)

    Box(modifier = modifier.fillMaxSize()) {
        // Dim scrim; tapping counts as "Not now" (respecting checkbox state).
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = scrimAlpha.value }
                .background(colorScheme.scrim.copy(alpha = 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = open,
                ) { onDismiss(dontShowAgain) },
        )

        // Bottom sheet card.
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    val hiddenOffset = size.height * 1.05f
                    translationY = hiddenOffset * (1f - sheetProgress.value)
                }
                .clip(sheetShape)
                .background(colorScheme.surfaceContainerHigh)
                .drawBehind {
                    val strokePx = 1.dp.toPx()
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, strokePx / 2f),
                        end = Offset(size.width, strokePx / 2f),
                        strokeWidth = strokePx,
                    )
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {}
                .navigationBarsPadding()
                .padding(start = 22.dp, end = 22.dp, top = 10.dp, bottom = 28.dp),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Grabber handle.
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(colorScheme.onSurface.copy(alpha = 0.18f)),
                )
                Spacer(Modifier.height(18.dp))

                // Context card.
                ContextSummaryCard(trigger = shownTrigger)
                Spacer(Modifier.height(20.dp))

                // Headline.
                val (headlineRes, bodyRes) = when (shownTrigger) {
                    SignInPromptTrigger.PLAYS ->
                        R.string.signin_prompt_plays_headline to R.string.signin_prompt_plays_body
                    SignInPromptTrigger.PLAYLIST ->
                        R.string.signin_prompt_playlist_headline to R.string.signin_prompt_playlist_body
                    SignInPromptTrigger.SAVE ->
                        R.string.signin_prompt_save_headline to R.string.signin_prompt_save_body
                }
                Text(
                    text = stringResource(headlineRes),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = 24.sp,
                        fontWeight = FontWeight.W800,
                        letterSpacing = (-0.72).sp,
                        lineHeight = 27.6.sp,
                    ),
                    color = colorScheme.onSurface,
                    modifier = Modifier.semantics { heading() },
                )

                // Body text.
                Text(
                    text = stringResource(bodyRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        lineHeight = 21.sp,
                    ),
                    color = colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
                )

                // Three perk rows with checkmarks.
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PerkRow(text = stringResource(R.string.signin_prompt_perk_saved))
                    PerkRow(text = stringResource(R.string.signin_prompt_perk_sync))
                    PerkRow(text = stringResource(R.string.signin_prompt_perk_recommendations))
                }
                Spacer(Modifier.height(22.dp))

                // Primary CTA button.
                PrimaryYouTubeButton(
                    label = stringResource(R.string.signin_prompt_cta_youtube),
                    reduceMotion = reduceMotion,
                    onClick = onSignIn,
                )

                Spacer(Modifier.height(6.dp))

                // Secondary text button "Not now".
                val laterInteraction = remember { MutableInteractionSource() }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = laterInteraction,
                            indication = null,
                            role = Role.Button,
                        ) { onDismiss(dontShowAgain) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.signin_prompt_not_now),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.W600,
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(10.dp))

                // "Don't show this again" checkbox.
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(8.dp))
                        .toggleable(
                            value = dontShowAgain,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Checkbox,
                            onValueChange = { dontShowAgain = it },
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PrototypeCheckbox(
                        checked = dontShowAgain,
                        reduceMotion = reduceMotion,
                    )
                    Text(
                        text = stringResource(R.string.signin_prompt_dont_show_again),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                        ),
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ContextSummaryCard(trigger: SignInPromptTrigger) {
    val colorScheme = MaterialTheme.colorScheme
    val (titleRes, subtitleRes, pillRes, icon) = when (trigger) {
        SignInPromptTrigger.PLAYS -> Quad(
            R.string.signin_prompt_plays_title,
            R.string.signin_prompt_plays_subtitle,
            R.string.signin_prompt_plays_pill,
            PlaysContextIcon,
        )
        SignInPromptTrigger.PLAYLIST -> Quad(
            R.string.signin_prompt_playlist_title,
            R.string.signin_prompt_playlist_subtitle,
            R.string.signin_prompt_playlist_pill,
            PlaylistContextIcon,
        )
        SignInPromptTrigger.SAVE -> Quad(
            R.string.signin_prompt_save_title,
            R.string.signin_prompt_save_subtitle,
            R.string.signin_prompt_save_pill,
            SaveContextIcon,
        )
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, colorScheme.onSurface.copy(alpha = 0.09f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(lerp(colorScheme.surfaceContainer, colorScheme.primary, 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(titleRes),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.W700,
                    ),
                    color = colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(subtitleRes),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    color = colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 50))
                    .background(colorScheme.primary.copy(alpha = 0.16f))
                    .padding(horizontal = 9.dp, vertical = 5.dp),
            ) {
                Text(
                    text = stringResource(pillRes),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.W700,
                    ),
                    color = colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun PerkRow(text: String) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(
            imageVector = PerkCheckIcon,
            contentDescription = null,
            tint = colorScheme.primary,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.W600,
            ),
            color = colorScheme.onSurface,
        )
    }
}

@Composable
private fun PrimaryYouTubeButton(
    label: String,
    reduceMotion: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 120),
        label = "signInCtaScale",
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .background(colorScheme.primary)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = YouTubeGlyphIcon,
            contentDescription = null,
            tint = colorScheme.onPrimary,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.W700,
            ),
            color = colorScheme.onPrimary,
        )
    }
}

@Composable
private fun PrototypeCheckbox(
    checked: Boolean,
    reduceMotion: Boolean,
) {
    val colorScheme = MaterialTheme.colorScheme
    val spec = if (reduceMotion) snap<Color>() else tween<Color>(durationMillis = 150)
    val fillColor by animateColorAsState(
        targetValue = if (checked) colorScheme.primary else Color.Transparent,
        animationSpec = spec,
        label = "signInCheckboxFill",
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) colorScheme.primary else colorScheme.onSurface.copy(alpha = 0.28f),
        animationSpec = spec,
        label = "signInCheckboxBorder",
    )
    val checkAlpha by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else tween(durationMillis = 150),
        label = "signInCheckboxCheck",
    )
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(shape)
            .background(fillColor)
            .border(width = 1.5.dp, color = borderColor, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(12.dp)
                .graphicsLayer { alpha = checkAlpha },
        ) {
            val path = Path().apply {
                moveTo(size.width * 0.14f, size.height * 0.52f)
                lineTo(size.width * 0.41f, size.height * 0.78f)
                lineTo(size.width * 0.86f, size.height * 0.24f)
            }
            drawPath(
                path = path,
                color = colorScheme.onPrimary,
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }
    }
}

/**
 * Floating tip anchored below the top-bar account icon after the user
 * dismisses the sign-in sheet with "Don't show this again" checked.
 */
@Composable
fun AccountSignInTip(
    visible: Boolean,
    anchorBoundsInRoot: Rect?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = rememberReduceMotion()
    val progress = remember { Animatable(0f) }
    var keepComposed by remember { mutableStateOf(visible) }

    LaunchedEffect(visible, reduceMotion) {
        if (visible) {
            keepComposed = true
            if (reduceMotion) {
                progress.snapTo(1f)
            } else {
                progress.animateTo(1f, tween(TIP_ANIM_MS, easing = SheetEasing))
            }
        } else {
            if (reduceMotion) {
                progress.snapTo(0f)
            } else {
                progress.animateTo(0f, tween(TIP_ANIM_MS, easing = SheetEasing))
            }
            keepComposed = false
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            delay(TIP_AUTO_HIDE_MS)
            onDismiss()
        }
    }

    if (!visible && !keepComposed) return

    val colorScheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val tipWidth = 226.dp
    val arrowSize = 14.dp
    val marginEnd = 14.dp

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val parentWidthPx = with(density) { maxWidth.toPx() }
        val tipWidthPx = with(density) { tipWidth.toPx() }
        val arrowSizePx = with(density) { arrowSize.toPx() }
        val marginPx = with(density) { marginEnd.toPx() }
        val gapPx = with(density) { 8.dp.toPx() }
        val risePx = with(density) { (-6).dp.toPx() }

        val anchorCenterX = anchorBoundsInRoot?.center?.x ?: (parentWidthPx - with(density) { 36.dp.toPx() })
        val anchorBottomY = anchorBoundsInRoot?.bottom ?: with(density) { 92.dp.toPx() }

        val desiredLeftPx = (anchorCenterX - tipWidthPx + with(density) { 21.dp.toPx() })
            .coerceIn(marginPx, (parentWidthPx - tipWidthPx - marginPx).coerceAtLeast(marginPx))
        val tipTopPx = anchorBottomY + gapPx
        val arrowOffsetX = (anchorCenterX - desiredLeftPx - arrowSizePx / 2f)
            .coerceIn(with(density) { 14.dp.toPx() }, tipWidthPx - arrowSizePx - with(density) { 14.dp.toPx() })
        val originFractionX = ((arrowOffsetX + arrowSizePx / 2f) / tipWidthPx).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = desiredLeftPx.roundToInt(),
                        y = (tipTopPx + risePx * (1f - progress.value)).roundToInt(),
                    )
                }
                .width(tipWidth)
                .graphicsLayer {
                    alpha = progress.value
                    val s = 0.97f + 0.03f * progress.value
                    scaleX = s
                    scaleY = s
                    transformOrigin = TransformOrigin(originFractionX, 0f)
                },
        ) {
            // Arrow diamond rotated 45deg pointing straight at the account icon.
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = arrowOffsetX.roundToInt(),
                            y = (-with(density) { 6.dp.toPx() }).roundToInt(),
                        )
                    }
                    .size(arrowSize)
                    .rotate(45f)
                    .clip(RoundedCornerShape(3.dp))
                    .background(colorScheme.onSurface),
            )

            // Tip card surface.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colorScheme.onSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = stringResource(R.string.signin_prompt_tip_body),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        fontWeight = FontWeight.W600,
                        lineHeight = 18.85.sp,
                    ),
                    color = colorScheme.surface,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.signin_prompt_tip_got_it),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.W700,
                    ),
                    color = colorScheme.surface.copy(alpha = 0.55f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Button,
                            onClick = onDismiss,
                        ),
                )
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

// Exact vector paths from the HTML prototype.
private val PlaysContextIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SignInPlaysContext",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9f, 18f)
            verticalLineTo(6f)
            lineTo(19f, 4f)
            verticalLineTo(16f)
        }
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 18f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 9f, 18f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 4f, 18f)
            close()
        }
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(14f, 16f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 19f, 16f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = true, isPositiveArc = true, 14f, 16f)
            close()
        }
    }.build()
}

private val PlaylistContextIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SignInPlaylistContext",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
        ) {
            moveTo(4f, 7f)
            horizontalLineTo(16f)
            moveTo(4f, 12f)
            horizontalLineTo(12f)
            moveTo(4f, 17f)
            horizontalLineTo(12f)
            moveTo(17f, 14f)
            verticalLineTo(20f)
            moveTo(14f, 17f)
            horizontalLineTo(20f)
        }
    }.build()
}

private val SaveContextIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SignInSaveContext",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 20f)
            curveTo(12f, 20f, 5f, 15.6f, 5f, 10f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12f, 7.4f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 19f, 10f)
            curveTo(19f, 15.6f, 12f, 20f, 12f, 20f)
            close()
        }
    }.build()
}

private val PerkCheckIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SignInPerkCheck",
        defaultWidth = 18.dp,
        defaultHeight = 18.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2.2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(5f, 12f)
            lineTo(10f, 17f)
            lineTo(19f, 7f)
        }
    }.build()
}

private val YouTubeGlyphIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "SignInYouTubeGlyph",
        defaultWidth = 20.dp,
        defaultHeight = 20.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(21.6f, 7.2f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 19.8f, 5.4f)
            curveTo(18.2f, 5f, 12f, 5f, 12f, 5f)
            reflectiveCurveTo(5.8f, 5f, 4.2f, 5.4f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2.4f, 7.2f)
            curveTo(2f, 8.8f, 2f, 12f, 2f, 12f)
            reflectiveCurveTo(2f, 15.2f, 2.4f, 16.8f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 4.2f, 18.6f)
            curveTo(5.8f, 19f, 12f, 19f, 12f, 19f)
            reflectiveCurveTo(18.2f, 19f, 19.8f, 18.6f)
            arcTo(2.5f, 2.5f, 0f, isMoreThanHalf = false, isPositiveArc = false, 21.6f, 16.8f)
            curveTo(22f, 15.2f, 22f, 12f, 22f, 12f)
            reflectiveCurveTo(22f, 8.8f, 21.6f, 7.2f)
            close()
            moveTo(10f, 15f)
            verticalLineTo(9f)
            lineTo(15.2f, 12f)
            close()
        }
    }.build()
}
