// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Downloading
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.LocalMediaRepository
import com.nevanstudio.nevtuneplus.data.model.ROW_ART_PX
import com.nevanstudio.nevtuneplus.data.model.Song
import com.nevanstudio.nevtuneplus.data.model.artworkAt
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.download.DownloadFileCheckState
import com.nevanstudio.nevtuneplus.download.DownloadFileCheckStatus
import com.nevanstudio.nevtuneplus.download.DownloadProgress
import com.nevanstudio.nevtuneplus.download.DownloadSession
import com.nevanstudio.nevtuneplus.download.DownloadVerificationScheduler
import com.nevanstudio.nevtuneplus.download.Downloads
import com.nevanstudio.nevtuneplus.download.formatStorageBudget
import com.nevanstudio.nevtuneplus.download.formatStorageBytes
import com.nevanstudio.nevtuneplus.ui.components.ExplicitSongTitle
import com.nevanstudio.nevtuneplus.ui.components.NevTunePlusAlertDialog as AlertDialog
import com.nevanstudio.nevtuneplus.ui.components.PAGE_GUTTER
import com.nevanstudio.nevtuneplus.ui.haptics.Haptic
import com.nevanstudio.nevtuneplus.ui.haptics.rememberHaptics
import kotlinx.coroutines.launch

private enum class DownloadsFilter { ALL, ACTIVE, FAILED, DOWNLOADED }
private enum class DownloadsSort { RECENT, TITLE, ARTIST, ALBUM }

@Composable
fun DownloadsScreen(
    contentPadding: PaddingValues,
    onPlaySong: (Song, List<Song>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()

    val session by DownloadSession.state.collectAsStateWithLifecycle()
    val savedMetadata by Downloads.savedMetadata.collectAsStateWithLifecycle()
    val fileChecks by Downloads.fileChecks.collectAsStateWithLifecycle()
    val storageBudget by Downloads.storageBudgetBytes.collectAsStateWithLifecycle()
    val storagePrompt by Downloads.storagePrompt.collectAsStateWithLifecycle()
    val exportDownloads by AppSettings.exportDownloads.collectAsStateWithLifecycle()
    val exportFolderUri by AppSettings.exportDownloadsFolderUri.collectAsStateWithLifecycle()

    var filter by rememberSaveable { mutableStateOf(DownloadsFilter.ALL) }
    var sort by rememberSaveable { mutableStateOf(DownloadsSort.RECENT) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<String>()) }
    var confirmDeleteSelected by remember { mutableStateOf(false) }
    var confirmStorageDeletion by remember { mutableStateOf(false) }

    val exportFolderPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree(),
    ) { folder ->
        if (folder == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                folder,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        AppSettings.setExportDownloadsFolderUri(folder.toString())
    }

    val activeItems = remember(session.items, query) {
        session.items
            .filter { !it.progress.settled }
            .sortedBy { it.sequence }
            .filter { item ->
                query.isBlank() ||
                    item.song.title.contains(query, ignoreCase = true) ||
                    item.song.artist.contains(query, ignoreCase = true)
            }
    }

    val failedItems = remember(session.items, query) {
        session.items
            .filter { it.progress is DownloadProgress.Failed }
            .sortedByDescending { it.sequence }
            .filter { item ->
                query.isBlank() ||
                    item.song.title.contains(query, ignoreCase = true) ||
                    item.song.artist.contains(query, ignoreCase = true)
            }
    }

    val downloadedSongs = remember(savedMetadata, query, sort) {
        val list = savedMetadata.values
            .map { it to it.toSong() }
            .filter { (_, song) ->
                query.isBlank() ||
                    song.title.contains(query, ignoreCase = true) ||
                    song.artist.contains(query, ignoreCase = true) ||
                    (song.albumName?.contains(query, ignoreCase = true) == true)
            }
        when (sort) {
            DownloadsSort.RECENT -> list.sortedByDescending { it.first.dateAddedSeconds ?: 0L }
            DownloadsSort.TITLE -> list.sortedBy { it.second.title.lowercase() }
            DownloadsSort.ARTIST -> list.sortedWith(compareBy({ it.second.artist.lowercase() }, { it.second.title.lowercase() }))
            DownloadsSort.ALBUM -> list.sortedWith(compareBy({ (it.second.albumName ?: "").lowercase() }, { it.second.title.lowercase() }))
        }.map { it.second }
    }

    val totalActiveCount = remember(session.items) { session.items.count { !it.progress.settled } }
    val totalFailedCount = remember(session.items) { session.items.count { it.progress is DownloadProgress.Failed } }
    val totalDownloadedCount = savedMetadata.size

    val visibleIds = remember(filter, activeItems, failedItems, downloadedSongs) {
        when (filter) {
            DownloadsFilter.ALL -> (failedItems.map { it.videoId } + downloadedSongs.map { it.videoId }).distinct()
            DownloadsFilter.ACTIVE -> activeItems.map { it.videoId }
            DownloadsFilter.FAILED -> failedItems.map { it.videoId }
            DownloadsFilter.DOWNLOADED -> downloadedSongs.map { it.videoId }
        }
    }

    val selectedFailedItems = remember(selectedIds, failedItems) {
        failedItems.filter { it.videoId in selectedIds }
    }
    val selectedDownloadedIds = remember(selectedIds, savedMetadata) {
        selectedIds.filter { it in savedMetadata }
    }

    val toggleSelect: (String) -> Unit = { id ->
        haptics.play(Haptic.Select)
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
        if (selectedIds.isEmpty()) selectionMode = false
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = PAGE_GUTTER,
            end = PAGE_GUTTER,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 32.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // ---- Summary metrics card ----
        item(key = "stats") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatCell(
                            label = stringResource(R.string.downloads_stat_downloaded),
                            value = totalDownloadedCount.toString(),
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f),
                        )
                        StatCell(
                            label = stringResource(R.string.downloads_stat_active),
                            value = totalActiveCount.toString(),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        StatCell(
                            label = stringResource(R.string.downloads_stat_failed),
                            value = totalFailedCount.toString(),
                            color = if (totalFailedCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        StatCell(
                            label = stringResource(R.string.downloads_stat_storage),
                            value = formatStorageBudget(storageBudget),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .weight(1.1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = !session.busy) { Downloads.cycleStorageBudget() },
                        )
                    }

                    if (session.busy) {
                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { session.fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.downloads_progress, (session.fraction * 100).toInt()),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    session.items.filterNot { it.progress.settled }
                                        .forEach { Downloads.cancel(it.videoId) }
                                },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            ) {
                                Text(stringResource(R.string.cancel_all))
                            }
                        }
                    }
                }
            }
        }

        // ---- Failed retry banner ----
        if (totalFailedCount > 0) {
            item(key = "retry_banner") {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = pluralStringResource(R.plurals.download_failed_count, totalFailedCount, totalFailedCount),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f),
                        )
                        Button(
                            onClick = {
                                haptics.play(Haptic.Select)
                                Downloads.retryAllFailed(context)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.retry_all_failed))
                        }
                    }
                }
            }
        }

        // ---- Export & Storage Controls Card ----
        item(key = "export_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { AppSettings.setExportDownloads(!exportDownloads) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.export_compatible_downloads),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (exportDownloads) {
                                    LocalMediaRepository.selectedFolderLabel(exportFolderUri)
                                        ?: stringResource(R.string.downloads_export_folder_default)
                                } else {
                                    stringResource(R.string.downloads_export_folder_private)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Switch(
                            checked = exportDownloads,
                            onCheckedChange = AppSettings::setExportDownloads,
                        )
                    }

                    AnimatedVisibility(
                        visible = exportDownloads,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        Column {
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { exportFolderPicker.launch(null) }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(R.string.downloads_export_folder),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = LocalMediaRepository.selectedFolderLabel(exportFolderUri)
                                            ?: stringResource(R.string.downloads_export_folder_default),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (exportFolderUri.isNotBlank()) {
                                    IconButton(
                                        onClick = { AppSettings.setExportDownloadsFolderUri("") },
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RestartAlt,
                                            contentDescription = stringResource(R.string.downloads_export_folder_reset),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(4.dp))
                    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextButton(
                            onClick = { DownloadVerificationScheduler.checkNow(context) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.downloads_verify_files))
                        }
                        if (session.items.any { it.progress is DownloadProgress.Done } && !session.busy) {
                            TextButton(
                                onClick = { DownloadSession.clear() },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(stringResource(R.string.downloads_clear_finished))
                            }
                        }
                    }
                }
            }
        }

        // ---- Search bar + Sort + Select ----
        item(key = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.downloads_search_hint)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.clear))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.Transparent,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DownloadFilterChip(
                        selected = filter == DownloadsFilter.ALL,
                        label = stringResource(R.string.downloads_tab_all),
                        onClick = { filter = DownloadsFilter.ALL },
                    )
                    DownloadFilterChip(
                        selected = filter == DownloadsFilter.ACTIVE,
                        label = if (totalActiveCount > 0) "${stringResource(R.string.downloads_tab_active)} ($totalActiveCount)" else stringResource(R.string.downloads_tab_active),
                        onClick = { filter = DownloadsFilter.ACTIVE },
                    )
                    DownloadFilterChip(
                        selected = filter == DownloadsFilter.FAILED,
                        label = if (totalFailedCount > 0) "${stringResource(R.string.downloads_tab_failed)} ($totalFailedCount)" else stringResource(R.string.downloads_tab_failed),
                        onClick = { filter = DownloadsFilter.FAILED },
                    )
                    DownloadFilterChip(
                        selected = filter == DownloadsFilter.DOWNLOADED,
                        label = if (totalDownloadedCount > 0) "${stringResource(R.string.downloads_tab_downloaded)} ($totalDownloadedCount)" else stringResource(R.string.downloads_tab_downloaded),
                        onClick = { filter = DownloadsFilter.DOWNLOADED },
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Box {
                        TextButton(onClick = { sortMenuOpen = true }) {
                            Icon(Icons.Rounded.Sort, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (sort) {
                                    DownloadsSort.RECENT -> stringResource(R.string.downloads_sort_recent)
                                    DownloadsSort.TITLE -> stringResource(R.string.downloads_sort_title)
                                    DownloadsSort.ARTIST -> stringResource(R.string.downloads_sort_artist)
                                    DownloadsSort.ALBUM -> stringResource(R.string.downloads_sort_album)
                                },
                            )
                        }
                        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                            DownloadsSort.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            when (option) {
                                                DownloadsSort.RECENT -> stringResource(R.string.downloads_sort_recent)
                                                DownloadsSort.TITLE -> stringResource(R.string.downloads_sort_title)
                                                DownloadsSort.ARTIST -> stringResource(R.string.downloads_sort_artist)
                                                DownloadsSort.ALBUM -> stringResource(R.string.downloads_sort_album)
                                            },
                                        )
                                    },
                                    onClick = {
                                        sort = option
                                        sortMenuOpen = false
                                    },
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = {
                            selectionMode = !selectionMode
                            if (!selectionMode) selectedIds = emptySet()
                        },
                    ) {
                        Icon(
                            if (selectionMode) Icons.Rounded.Close else Icons.Rounded.Checklist,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (selectionMode) stringResource(R.string.clear_selection)
                            else stringResource(R.string.select_mode),
                        )
                    }
                }
            }
        }

        // ---- Multi-select action bar ----
        if (selectionMode) {
            item(key = "selection_bar") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.selected_count, selectedIds.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(
                                onClick = {
                                    selectedIds = if (visibleIds.all { it in selectedIds } && visibleIds.isNotEmpty()) {
                                        selectedIds - visibleIds.toSet()
                                    } else {
                                        selectedIds + visibleIds
                                    }
                                },
                            ) {
                                Text(
                                    if (visibleIds.isNotEmpty() && visibleIds.all { it in selectedIds }) {
                                        stringResource(R.string.deselect_all)
                                    } else {
                                        stringResource(R.string.select_all)
                                    },
                                )
                            }
                        }
                        if (selectedIds.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (selectedFailedItems.isNotEmpty()) {
                                    Button(
                                        onClick = {
                                            Downloads.retryItems(context, selectedFailedItems)
                                            selectedIds = emptySet()
                                            selectionMode = false
                                        },
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.retry_selected))
                                    }
                                }
                                if (selectedDownloadedIds.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = { confirmDeleteSelected = true },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(stringResource(R.string.delete_selected))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ---- Sections & Rows ----
        val showActive = (filter == DownloadsFilter.ALL || filter == DownloadsFilter.ACTIVE) && activeItems.isNotEmpty()
        val showFailed = (filter == DownloadsFilter.ALL || filter == DownloadsFilter.FAILED) && failedItems.isNotEmpty()
        val showDownloaded = (filter == DownloadsFilter.ALL || filter == DownloadsFilter.DOWNLOADED) && downloadedSongs.isNotEmpty()

        if (showActive) {
            item(key = "hdr_active") {
                SectionHeader(stringResource(R.string.downloads_section_active), activeItems.size)
            }
            items(activeItems, key = { "active:${it.videoId}" }) { item ->
                SessionDownloadRow(
                    item = item,
                    fileCheckStatus = fileChecks[item.videoId],
                    selectionMode = false,
                    selected = false,
                    onToggleSelect = {},
                    onCancel = { Downloads.cancel(item.videoId) },
                    onRetry = { Downloads.enqueue(context, item.song, item.from) },
                )
            }
        }

        if (showFailed) {
            item(key = "hdr_failed") {
                SectionHeader(stringResource(R.string.downloads_section_failed), failedItems.size)
            }
            items(failedItems, key = { "failed:${it.videoId}" }) { item ->
                SessionDownloadRow(
                    item = item,
                    fileCheckStatus = fileChecks[item.videoId],
                    selectionMode = selectionMode,
                    selected = item.videoId in selectedIds,
                    onToggleSelect = { toggleSelect(item.videoId) },
                    onCancel = { Downloads.cancel(item.videoId) },
                    onRetry = { Downloads.enqueue(context, item.song, item.from) },
                )
            }
        }

        if (showDownloaded) {
            item(key = "hdr_downloaded") {
                SectionHeader(stringResource(R.string.downloads_section_downloaded), downloadedSongs.size)
            }
            items(downloadedSongs, key = { "saved:${it.videoId}" }) { song ->
                SavedDownloadRow(
                    song = song,
                    fileCheckStatus = fileChecks[song.videoId],
                    selectionMode = selectionMode,
                    selected = song.videoId in selectedIds,
                    onClick = {
                        if (selectionMode) {
                            toggleSelect(song.videoId)
                        } else {
                            onPlaySong(song, downloadedSongs)
                        }
                    },
                    onDelete = {
                        scope.launch { Downloads.delete(context, song.videoId) }
                    },
                )
            }
        }

        if (!showActive && !showFailed && !showDownloaded) {
            item(key = "empty") {
                EmptyDownloadsState(filter = filter)
            }
        }
    }

    if (confirmDeleteSelected) {
        AlertDialog(
            onDismissRequest = { confirmDeleteSelected = false },
            title = { Text(stringResource(R.string.downloads_delete_confirm_title)) },
            text = {
                Text(
                    pluralStringResource(
                        R.plurals.downloads_delete_confirm_body,
                        selectedDownloadedIds.size,
                        selectedDownloadedIds.size,
                    ),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val toDelete = selectedDownloadedIds
                        confirmDeleteSelected = false
                        selectedIds = emptySet()
                        selectionMode = false
                        scope.launch { Downloads.deleteAll(context, toDelete) }
                    },
                ) {
                    Text(stringResource(R.string.delete_selected), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteSelected = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    storagePrompt?.let { prompt ->
        val plan = prompt.plan
        AlertDialog(
            onDismissRequest = {
                confirmStorageDeletion = false
                Downloads.dismissStoragePrompt()
            },
            title = {
                Text(
                    stringResource(
                        if (plan == null && prompt.unknown) R.string.download_storage_unknown_title
                        else R.string.download_storage_budget_title,
                    ),
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 280.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    if (plan == null) {
                        Text(prompt.reason.orEmpty())
                        prompt.files.forEach { file ->
                            Text(
                                text = "${file.artist} · ${file.title} — ${formatStorageBytes(file.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    } else {
                        Text(
                            stringResource(
                                R.string.download_storage_budget_detail,
                                formatStorageBytes(plan.usedBytes),
                                formatStorageBytes(plan.projectedBytes),
                                formatStorageBudget(plan.budgetBytes),
                            ),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(stringResource(R.string.download_storage_free_detail, formatStorageBytes(plan.requiredFreeBytes)))
                        plan.oldestFiles.forEach { file ->
                            Text(
                                text = "${file.artist} · ${file.title} — ${formatStorageBytes(file.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (plan != null) {
                    TextButton(onClick = { confirmStorageDeletion = true }) {
                        Text(stringResource(R.string.download_storage_review_delete))
                    }
                } else {
                    TextButton(onClick = Downloads::dismissStoragePrompt) { Text(stringResource(R.string.close)) }
                }
            },
            dismissButton = {
                if (plan != null) {
                    TextButton(onClick = Downloads::dismissStoragePrompt) { Text(stringResource(R.string.cancel)) }
                }
            },
        )

        if (confirmStorageDeletion && plan != null) {
            AlertDialog(
                onDismissRequest = { confirmStorageDeletion = false },
                title = { Text(stringResource(R.string.download_storage_confirm_title)) },
                text = {
                    Column(
                        modifier = Modifier
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(stringResource(R.string.download_storage_delete_warning))
                        Spacer(Modifier.height(8.dp))
                        plan.oldestFiles.forEach { file ->
                            Text(
                                text = "${file.artist} · ${file.title} — ${formatStorageBytes(file.sizeBytes)}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            confirmStorageDeletion = false
                            scope.launch { Downloads.confirmStorageDeletion(context, plan.oldestFiles) }
                        },
                    ) { Text(stringResource(R.string.download_storage_delete_files)) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmStorageDeletion = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                },
            )
        }
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = color,
            maxLines = 1,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DownloadFilterChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
            selectedLabelColor = MaterialTheme.colorScheme.primary,
        ),
    )
}

@Composable
private fun SectionHeader(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SessionDownloadRow(
    item: DownloadSession.Item,
    fileCheckStatus: DownloadFileCheckStatus?,
    selectionMode: Boolean,
    selected: Boolean,
    onToggleSelect: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
) {
    val progress = item.progress
    val failed = progress as? DownloadProgress.Failed

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = selectionMode && failed != null, onClick = onToggleSelect),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode && failed != null) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 10.dp).size(22.dp),
                )
            }
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = item.song.artworkAt(ROW_ART_PX),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                )
                if (progress.settled) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black.copy(alpha = 0.48f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (failed != null) Icons.Rounded.ErrorOutline else Icons.Rounded.DownloadDone,
                            contentDescription = null,
                            tint = if (failed != null) MaterialTheme.colorScheme.error else Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ExplicitSongTitle(
                    song = item.song,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = listOfNotNull(
                        item.song.artist.takeIf { it.isNotBlank() },
                        item.from?.takeIf { it.isNotBlank() && it != item.song.artist },
                    ).joinToString(" · ").ifBlank { stringResource(R.string.unknown_artist) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                when (progress) {
                    is DownloadProgress.Queued -> Text(
                        text = stringResource(R.string.queued),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    is DownloadProgress.Running -> {
                        LinearProgressIndicator(
                            progress = { progress.fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,
                            drawStopIndicator = {},
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (progress.fraction > 0f) {
                                stringResource(R.string.downloading_progress, (progress.fraction * 100).toInt())
                            } else {
                                stringResource(R.string.starting)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    is DownloadProgress.Done -> Text(
                        text = when (fileCheckStatus?.state ?: DownloadFileCheckState.UNCHECKED) {
                            DownloadFileCheckState.UNCHECKED -> stringResource(R.string.download_file_check_unchecked)
                            DownloadFileCheckState.AVAILABLE -> stringResource(R.string.download_file_check_available)
                            DownloadFileCheckState.UNAVAILABLE -> stringResource(R.string.download_file_check_unavailable)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fileCheckStatus?.state == DownloadFileCheckState.UNAVAILABLE) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    is DownloadProgress.Failed -> Text(
                        text = progress.reason,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (!selectionMode) {
                when {
                    failed != null -> SmallIconAction(Icons.Rounded.Refresh, stringResource(R.string.retry), onRetry)
                    !progress.settled -> SmallIconAction(Icons.Rounded.Close, stringResource(R.string.cancel), onCancel)
                }
            }
        }
    }
}

@Composable
private fun SavedDownloadRow(
    song: Song,
    fileCheckStatus: DownloadFileCheckStatus?,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectionMode) {
                Icon(
                    imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 10.dp).size(22.dp),
                )
            }
            AsyncImage(
                model = song.artworkAt(ROW_ART_PX),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                ExplicitSongTitle(
                    song = song,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = listOfNotNull(
                        song.artist.takeIf { it.isNotBlank() },
                        song.albumName?.takeIf { it.isNotBlank() },
                        song.downloadFormat?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ").ifBlank { stringResource(R.string.unknown_artist) },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (fileCheckStatus?.state == DownloadFileCheckState.UNAVAILABLE) {
                    Text(
                        text = stringResource(R.string.download_file_check_unavailable),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            if (!selectionMode) {
                SmallIconAction(Icons.Rounded.PlayArrow, stringResource(R.string.play), onClick)
                SmallIconAction(Icons.Rounded.DeleteOutline, stringResource(R.string.delete_download), onDelete)
            }
        }
    }
}

@Composable
private fun SmallIconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .sizeIn(minWidth = 40.dp, minHeight = 40.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EmptyDownloadsState(filter: DownloadsFilter) {
    val icon = when (filter) {
        DownloadsFilter.ACTIVE -> Icons.Rounded.Downloading
        DownloadsFilter.FAILED -> Icons.Rounded.CheckCircle
        else -> Icons.Rounded.DownloadDone
    }
    val title = when (filter) {
        DownloadsFilter.ALL -> stringResource(R.string.downloads_empty_all)
        DownloadsFilter.ACTIVE -> stringResource(R.string.downloads_empty_active)
        DownloadsFilter.FAILED -> stringResource(R.string.downloads_empty_failed)
        DownloadsFilter.DOWNLOADED -> stringResource(R.string.downloads_empty_downloaded)
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(44.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (filter == DownloadsFilter.ALL) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.downloads_empty_all_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
