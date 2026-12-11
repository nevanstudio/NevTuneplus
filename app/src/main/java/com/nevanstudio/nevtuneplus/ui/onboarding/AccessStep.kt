// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.onboarding

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.nevanstudio.nevtuneplus.data.LocalMediaRepository

/**
 * Screen 4 — Access (Figma node 3:101).
 * Drives real storage and notification permission requests from 180ms toggles,
 * syncing on resume and opening system settings gracefully when permanently denied.
 */
@Composable
internal fun AccessStep(
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val audioPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    val audioControl = rememberRuntimePermissionToggle(
        permission = audioPermission,
        checkGranted = { LocalMediaRepository.hasStoragePermission(context) },
        openSettings = { openAppDetailsSettings(context) },
        activity = activity,
    )

    val notifyControl = rememberRuntimePermissionToggle(
        permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.POST_NOTIFICATIONS
        } else {
            null
        },
        checkGranted = { isNotificationsGranted(context) },
        openSettings = { openAppNotificationSettings(context) },
        activity = activity,
    )

    DisposableEffect(lifecycle, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                audioControl.refresh()
                notifyControl.refresh()
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    OnboardingStepStage(modifier = modifier) {
        OnboardingCopyBlock(
            title = "Allow access",
            subtitle = "Two quick permissions.",
            reduceMotion = reduceMotion,
        )

        Spacer(Modifier.height(32.dp))

        OnboardingGroupedCard {
            OnboardingEntranceItem(
                delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 2,
                reduceMotion = reduceMotion,
            ) {
                AccessPermissionRow(
                    icon = AccessIcons.Folder,
                    title = "Music files",
                    subtitle = "Find audio on this device",
                    checked = audioControl.granted,
                    onClick = audioControl.onToggle,
                    reduceMotion = reduceMotion,
                )
            }

            OnboardingCardDivider()

            OnboardingEntranceItem(
                delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 3,
                reduceMotion = reduceMotion,
            ) {
                AccessPermissionRow(
                    icon = AccessIcons.Bell,
                    title = "Notifications",
                    subtitle = "Lock screen controls",
                    checked = notifyControl.granted,
                    onClick = notifyControl.onToggle,
                    reduceMotion = reduceMotion,
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        OnboardingEntranceItem(
            delayMs = OnboardingMotion.ENTRANCE_STAGGER_MS * 4,
            reduceMotion = reduceMotion,
        ) {
            Text(
                text = "Change anytime in Settings.",
                style = OnboardingTypography.Caption,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private class PermissionToggleControl(
    val granted: Boolean,
    val onToggle: () -> Unit,
    val refresh: () -> Unit,
)

@Composable
private fun rememberRuntimePermissionToggle(
    permission: String?,
    checkGranted: () -> Boolean,
    openSettings: () -> Unit,
    activity: Activity?,
): PermissionToggleControl {
    var granted by remember { mutableStateOf(checkGranted()) }
    var permanentlyDenied by remember { mutableStateOf(false) }
    var launchTimeMs by remember { mutableLongStateOf(0L) }
    var hadRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        granted = checkGranted()
        if (granted) {
            permanentlyDenied = false
        } else if (!isGranted && permission != null && activity != null) {
            val elapsed = System.currentTimeMillis() - launchTimeMs
            val hasRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            if (!hasRationale && (hadRationale || elapsed < 250L)) {
                permanentlyDenied = true
            }
        }
    }

    val refresh: () -> Unit = {
        granted = checkGranted()
        if (granted) permanentlyDenied = false
    }

    val onToggle: () -> Unit = {
        if (permission != null && !granted && !permanentlyDenied) {
            hadRationale = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
            launchTimeMs = System.currentTimeMillis()
            launcher.launch(permission)
        } else {
            openSettings()
        }
    }

    return PermissionToggleControl(
        granted = granted,
        onToggle = onToggle,
        refresh = refresh,
    )
}

@Composable
private fun AccessPermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onClick: () -> Unit,
    reduceMotion: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                toggleableState = ToggleableState(checked)
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(OnboardingColors.Green),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = OnboardingColors.Black,
                modifier = Modifier.size(20.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, style = OnboardingTypography.RowTitle)
            Text(text = subtitle, style = OnboardingTypography.RowSubtitle)
        }

        OnboardingToggle(
            checked = checked,
            reduceMotion = reduceMotion,
        )
    }
}

@Composable
private fun OnboardingToggle(
    checked: Boolean,
    reduceMotion: Boolean,
) {
    val trackWidth = 50.dp
    val trackHeight = 30.dp
    val knobSize = 26.dp
    val padding = 2.dp
    val travelPx = with(LocalDensity.current) { (trackWidth - padding * 2 - knobSize).toPx() }

    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(
            durationMillis = 180,
            easing = LinearOutSlowInEasing,
        ),
        label = "toggleKnobProgress",
    )

    val reduceTrackColor by animateColorAsState(
        targetValue = if (checked) OnboardingColors.Green else OnboardingColors.Line,
        animationSpec = tween(
            durationMillis = OnboardingMotion.REDUCE_MOTION_FADE_MS,
            easing = LinearEasing,
        ),
        label = "toggleReduceTrackColor",
    )

    Box(
        modifier = Modifier
            .size(width = trackWidth, height = trackHeight)
            .drawBehind {
                val trackColor = if (reduceMotion) {
                    reduceTrackColor
                } else {
                    lerp(OnboardingColors.Line, OnboardingColors.Green, progress)
                }
                val radius = size.height / 2f
                drawRoundRect(
                    color = trackColor,
                    cornerRadius = CornerRadius(radius, radius),
                )
            }
            .padding(padding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(knobSize)
                .graphicsLayer {
                    translationX = if (reduceMotion) {
                        if (checked) travelPx else 0f
                    } else {
                        travelPx * progress
                    }
                }
                .clip(CircleShape)
                .background(OnboardingColors.White),
        )
    }
}

private fun isNotificationsGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
}

private fun openAppDetailsSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}

private fun openAppNotificationSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
        .onFailure { openAppDetailsSettings(context) }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private object AccessIcons {
    val Folder: ImageVector by lazy {
        onboardingStrokeIcon("onboarding_folder") {
            moveTo(20f, 20f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2f, -2f)
            verticalLineTo(8f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, -2f, -2f)
            horizontalLineTo(12.1f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = true, -1.69f, -0.9f)
            lineTo(9.6f, 3.9f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 7.93f, 3f)
            horizontalLineTo(4f)
            arcTo(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2f, 5f)
            verticalLineTo(18f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 2f, 2f)
            close()
        }
    }

    val Bell: ImageVector by lazy {
        onboardingStrokeIcon("onboarding_bell") {
            moveTo(10.268f, 21f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = false, isPositiveArc = false, 3.464f, 0f)
            moveTo(3.262f, 15.326f)
            arcTo(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, 4f, 17f)
            horizontalLineTo(20f)
            arcToRelative(1f, 1f, 0f, isMoreThanHalf = false, isPositiveArc = false, 0.74f, -1.673f)
            curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
            arcTo(6f, 6f, 0f, isMoreThanHalf = false, isPositiveArc = false, 6f, 8f)
            curveTo(6f, 12.499f, 4.589f, 13.956f, 3.262f, 15.326f)
        }
    }
}
