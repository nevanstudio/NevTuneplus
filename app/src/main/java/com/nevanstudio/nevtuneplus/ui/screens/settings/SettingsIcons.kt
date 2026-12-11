// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Stroke-based icons matching the Figma Settings frames (24:183 / 24:274).
 * Tinted dynamically at call sites via MaterialTheme.colorScheme roles.
 */
internal object SettingsIcons {
    val BackChevron: ImageVector by lazy {
        strokeIcon("settings_back_chevron", 24.dp, 24f, 2.4f) {
            moveTo(15f, 5f)
            lineTo(8f, 12f)
            lineTo(15f, 19f)
        }
    }

    val RowChevron: ImageVector by lazy {
        strokeIcon("settings_row_chevron", 14.dp, 14f, 1.5167f) {
            moveTo(5.25f, 2.9167f)
            lineTo(9.3333f, 7f)
            lineTo(5.25f, 11.0833f)
        }
    }

    val Search: ImageVector by lazy {
        strokeIcon("settings_search", 18.dp, 18f, 1.575f) {
            moveTo(15.75f, 15.75f)
            lineTo(12f, 12f)
            moveTo(8.25f, 3f)
            arcToRelative(5.25f, 5.25f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, 10.5f)
            arcToRelative(5.25f, 5.25f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, -10.5f)
        }
    }

    val Person: ImageVector by lazy {
        strokeIcon("settings_person", 24.dp, 24f, 2f) {
            moveTo(12f, 12f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, -8f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, 8f)
            moveTo(4f, 20f)
            arcToRelative(8f, 8f, 0f, isMoreThanHalf = false, isPositiveArc = true, 16f, 0f)
        }
    }

    val AudioQuality: ImageVector by lazy {
        strokeIcon("settings_audio_quality", 18.dp, 18f, 1.575f) {
            moveTo(3f, 7.5f); verticalLineTo(10.5f)
            moveTo(6f, 4.5f); verticalLineTo(13.5f)
            moveTo(9f, 2.25f); verticalLineTo(15.75f)
            moveTo(12f, 5.25f); verticalLineTo(12.75f)
            moveTo(15f, 7.5f); verticalLineTo(10.5f)
        }
    }

    val Playback: ImageVector by lazy {
        strokeIcon("settings_playback", 18.dp, 18f, 1.575f) {
            moveTo(6f, 3.75f)
            verticalLineTo(14.25f)
            lineTo(14.25f, 9f)
            lineTo(6f, 3.75f)
            close()
        }
    }

    val Equalizer: ImageVector by lazy {
        strokeIcon("settings_equalizer", 18.dp, 18f, 1.575f) {
            moveTo(3f, 5.25f); lineTo(9.75f, 5.25f)
            moveTo(12.75f, 5.25f); lineTo(15f, 5.25f)
            moveTo(3f, 12.75f); lineTo(5.25f, 12.75f)
            moveTo(8.25f, 12.75f); lineTo(15f, 12.75f)
            moveTo(9.75f, 3.75f); verticalLineTo(6.75f)
            moveTo(5.25f, 11.25f); verticalLineTo(14.25f)
        }
    }

    val Appearance: ImageVector by lazy {
        strokeIcon("settings_appearance", 18.dp, 18f, 1.575f) {
            moveTo(9f, 2.25f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, 13.5f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, -13.5f)
            moveTo(9f, 2.25f)
            verticalLineTo(15.75f)
        }
    }

    val LibraryStorage: ImageVector by lazy {
        strokeIcon("settings_library_storage", 18.dp, 18f, 1.575f) {
            moveTo(3f, 9f); lineTo(9f, 12f); lineTo(15f, 9f)
            moveTo(3f, 12.75f); lineTo(9f, 15.75f); lineTo(15f, 12.75f)
            moveTo(3f, 5.25f); lineTo(9f, 2.25f); lineTo(15f, 5.25f); lineTo(9f, 8.25f); close()
        }
    }

    val ListenTogether: ImageVector by lazy {
        strokeIcon("settings_listen_together", 18.dp, 18f, 1.575f) {
            moveTo(1.875f, 15f)
            arcToRelative(4.875f, 4.875f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9.75f, 0f)
            moveTo(12f, 3.375f)
            arcToRelative(2.625f, 2.625f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0f, 4.875f)
            moveTo(13.5f, 10.5f)
            arcToRelative(4.875f, 4.875f, 0f, isMoreThanHalf = false, isPositiveArc = true, 2.625f, 4.5f)
            moveTo(6.75f, 8.25f)
            arcToRelative(2.625f, 2.625f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, -5.25f)
            arcToRelative(2.625f, 2.625f, 0f, isMoreThanHalf = true, isPositiveArc = true, 0f, 5.25f)
        }
    }

    val Advanced: ImageVector by lazy {
        strokeIcon("settings_advanced", 18.dp, 18f, 1.575f) {
            moveTo(7.5f, 2.25f); verticalLineTo(5.25f)
            moveTo(10.5f, 2.25f); verticalLineTo(5.25f)
            moveTo(7.5f, 12.75f); verticalLineTo(15.75f)
            moveTo(10.5f, 12.75f); verticalLineTo(15.75f)
            moveTo(2.25f, 7.5f); horizontalLineTo(5.25f)
            moveTo(2.25f, 10.5f); horizontalLineTo(5.25f)
            moveTo(12.75f, 7.5f); horizontalLineTo(15.75f)
            moveTo(12.75f, 10.5f); horizontalLineTo(15.75f)
            moveTo(5.25f, 5.25f)
            horizontalLineTo(12.75f)
            verticalLineTo(12.75f)
            horizontalLineTo(5.25f)
            close()
        }
    }

    val About: ImageVector by lazy {
        strokeIcon("settings_about", 18.dp, 18f, 1.575f) {
            moveTo(9f, 8.25f); verticalLineTo(12f)
            moveTo(9f, 6f); verticalLineTo(6.0075f)
            moveTo(9f, 2.25f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, 13.5f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, -13.5f)
        }
    }

    val Performance: ImageVector by lazy {
        strokeIcon("settings_performance", 18.dp, 18f, 1.575f) {
            // Speedometer arc + needle
            moveTo(3.3f, 12.75f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = true, 11.4f, 0f)
            moveTo(9f, 10.5f)
            lineTo(12.2f, 6.9f)
            moveTo(9f, 10.5f)
            lineTo(9.01f, 10.51f)
        }
    }

    val Diagnostics: ImageVector by lazy {
        strokeIcon("settings_diagnostics", 18.dp, 18f, 1.575f) {
            // Pulse / waveform trace
            moveTo(2.25f, 9f)
            lineTo(5.25f, 9f)
            lineTo(7.25f, 4.25f)
            lineTo(10.75f, 13.75f)
            lineTo(12.75f, 9f)
            lineTo(15.75f, 9f)
        }
    }

    val BackupRestore: ImageVector by lazy {
        strokeIcon("settings_backup_restore", 18.dp, 18f, 1.575f) {
            // Arrow up from tray
            moveTo(9f, 11.25f); verticalLineTo(3f)
            moveTo(5.75f, 6.25f); lineTo(9f, 3f); lineTo(12.25f, 6.25f)
            moveTo(3f, 11.75f); verticalLineTo(14.25f); horizontalLineTo(15f); verticalLineTo(11.75f)
        }
    }

    val PrivacyData: ImageVector by lazy {
        strokeIcon("settings_privacy_data", 18.dp, 18f, 1.575f) {
            // Shield outline
            moveTo(9f, 2.25f)
            lineTo(14.5f, 4.75f)
            verticalLineTo(9.25f)
            curveTo(14.5f, 12.5f, 12.1f, 15.1f, 9f, 16f)
            curveTo(5.9f, 15.1f, 3.5f, 12.5f, 3.5f, 9.25f)
            verticalLineTo(4.75f)
            close()
        }
    }

    val Language: ImageVector by lazy {
        strokeIcon("settings_language", 18.dp, 18f, 1.575f) {
            // Globe with meridian and equator
            moveTo(9f, 2.25f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, 13.5f)
            arcToRelative(6.75f, 6.75f, 0f, isMoreThanHalf = true, isPositiveArc = false, 0f, -13.5f)
            moveTo(2.5f, 9f); horizontalLineTo(15.5f)
            moveTo(9f, 2.25f)
            curveTo(10.8f, 4.5f, 11.4f, 6.7f, 11.4f, 9f)
            curveTo(11.4f, 11.3f, 10.8f, 13.5f, 9f, 15.75f)
            moveTo(9f, 2.25f)
            curveTo(7.2f, 4.5f, 6.6f, 6.7f, 6.6f, 9f)
            curveTo(6.6f, 11.3f, 7.2f, 13.5f, 9f, 15.75f)
        }
    }

    val Updates: ImageVector by lazy {
        strokeIcon("settings_updates", 18.dp, 18f, 1.575f) {
            // Circular refresh arrow
            moveTo(14.5f, 6.2f)
            arcToRelative(6.2f, 6.2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -10.4f, -0.5f)
            moveTo(15f, 3.2f); verticalLineTo(6.5f); horizontalLineTo(11.7f)
            moveTo(3.5f, 11.8f)
            arcToRelative(6.2f, 6.2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 10.4f, 0.5f)
            moveTo(3f, 14.8f); verticalLineTo(11.5f); horizontalLineTo(6.3f)
        }
    }

    val Experimental: ImageVector by lazy {
        strokeIcon("settings_experimental", 18.dp, 18f, 1.575f) {
            // Laboratory flask
            moveTo(7f, 2.75f); horizontalLineTo(11f)
            moveTo(7.75f, 2.75f); verticalLineTo(6.8f); lineTo(4.1f, 13.4f)
            curveTo(3.6f, 14.3f, 4.25f, 15.25f, 5.25f, 15.25f)
            horizontalLineTo(12.75f)
            curveTo(13.75f, 15.25f, 14.4f, 14.3f, 13.9f, 13.4f)
            lineTo(10.25f, 6.8f); verticalLineTo(2.75f)
        }
    }
}

private fun strokeIcon(
    name: String,
    size: Dp,
    viewport: Float,
    strokeWidth: Float,
    buildPath: PathBuilder.() -> Unit,
): ImageVector = ImageVector.Builder(
    name = name,
    defaultWidth = size,
    defaultHeight = size,
    viewportWidth = viewport,
    viewportHeight = viewport,
).apply {
    path(
        stroke = SolidColor(Color.Black),
        strokeLineWidth = strokeWidth,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round,
        pathBuilder = buildPath,
    )
}.build()
