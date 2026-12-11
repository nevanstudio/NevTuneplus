// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens.settings

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.CrashReporter
import com.nevanstudio.nevtuneplus.ui.navigation.AppRoute
import com.nevanstudio.nevtuneplus.ui.navigation.SettingsSection

/**
 * Screen 2 — Advanced settings hub.
 * Uses dynamic MaterialTheme tokens and preserves scroll & entrance state per stack entry.
 */
@Composable
internal fun SettingsAdvancedScreen(
    version: String,
    settingsEntryId: Long?,
    onBack: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    modifier: Modifier = Modifier,
    forceSkipEntrance: Boolean = false,
) {
    val lastCrash by CrashReporter.lastCrashState.collectAsStateWithLifecycle()
    val reduceMotion = rememberSettingsReduceMotion()
    val scrollState = rememberSaveable(settingsEntryId, saver = ScrollState.Saver) { ScrollState(0) }
    var hasPlayedEntrance by rememberSaveable(settingsEntryId) { mutableStateOf(false) }

    val skipEntrance = forceSkipEntrance || hasPlayedEntrance
    LaunchedEffect(settingsEntryId) {
        hasPlayedEntrance = true
    }

    val isHealthy = lastCrash == null
    val diagnosticsValue = if (isHealthy) "Healthy" else "Log Ready"
    val diagnosticsColor = if (isHealthy) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 24.dp),
    ) {
        SettingsTopBar(
            backLabel = stringResource(R.string.settings),
            onBack = onBack,
        )

        Spacer(Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            SettingsEntranceItem(
                delayMs = 0,
                reduceMotion = reduceMotion,
                skipEntrance = skipEntrance,
            ) {
                SettingsLargeTitle(title = "Advanced")
            }

            SettingsEntranceItem(
                delayMs = 40,
                reduceMotion = reduceMotion,
                skipEntrance = skipEntrance,
            ) {
                SettingsNavCard {
                    SettingsNavRow(
                        icon = SettingsIcons.Performance,
                        title = "Performance",
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.PERFORMANCE)) },
                        reduceMotion = reduceMotion,
                    )
                    SettingsNavDivider()
                    SettingsNavRow(
                        icon = SettingsIcons.Diagnostics,
                        title = "Diagnostics & logs",
                        value = diagnosticsValue,
                        valueColor = diagnosticsColor,
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.DIAGNOSTICS)) },
                        reduceMotion = reduceMotion,
                    )
                }
            }

            SettingsEntranceItem(
                delayMs = 80,
                reduceMotion = reduceMotion,
                skipEntrance = skipEntrance,
            ) {
                SettingsNavCard {
                    SettingsNavRow(
                        icon = SettingsIcons.BackupRestore,
                        title = "Backup & restore",
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.BACKUP)) },
                        reduceMotion = reduceMotion,
                    )
                    SettingsNavDivider()
                    SettingsNavRow(
                        icon = SettingsIcons.PrivacyData,
                        title = "Privacy & data",
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.PRIVACY_DATA)) },
                        reduceMotion = reduceMotion,
                    )
                }
            }

            SettingsEntranceItem(
                delayMs = 120,
                reduceMotion = reduceMotion,
                skipEntrance = skipEntrance,
            ) {
                SettingsNavCard {
                    SettingsNavRow(
                        icon = SettingsIcons.Language,
                        title = "Language",
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.LANGUAGE)) },
                        reduceMotion = reduceMotion,
                    )
                    SettingsNavDivider()
                    SettingsNavRow(
                        icon = SettingsIcons.Updates,
                        title = "Updates",
                        value = "v$version",
                        onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.UPDATES)) },
                        reduceMotion = reduceMotion,
                    )
                }
            }

            SettingsEntranceItem(
                delayMs = 160,
                reduceMotion = reduceMotion,
                skipEntrance = skipEntrance,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    SettingsNavCard {
                        SettingsNavRow(
                            icon = SettingsIcons.Experimental,
                            title = "Experimental",
                            onClick = { onNavigate(AppRoute.SettingsDetail(SettingsSection.EXPERIMENTAL)) },
                            reduceMotion = reduceMotion,
                        )
                    }
                    Text(
                        text = "Signature editor, task policies and developer tools.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp),
                    )
                }
            }
        }
    }
}
