// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.ui.share

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import com.nevanstudio.nevtuneplus.ui.haptics.Haptic
import com.nevanstudio.nevtuneplus.ui.haptics.rememberHaptics
import com.nevanstudio.nevtuneplus.ui.replay.cacheForSharing
import com.nevanstudio.nevtuneplus.ui.replay.loadBitmap
import com.nevanstudio.nevtuneplus.ui.replay.saveToGallery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * App-level modal sheet hosting [ShareCardComposerBody]. Used by Artist screen,
 * track more menus, and any non-player entry point.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareCardSheet(
    request: ShareCardRequest,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        contentColor = MaterialTheme.colorScheme.onSurface,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.22f)),
            )
        },
    ) {
        ShareCardComposerBody(
            request = request,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
        )
    }
}

/**
 * Shared composer UI used both in [ShareCardSheet] and inside `PlayerDrawer`
 * (for the Now Playing / Lyrics screen entry point).
 *
 * Phone (<840dp): stacked preview on top, controls below.
 * Tablet (>=840dp): two columns, preview + Share/Save left, controls right.
 */
@Composable
fun ShareCardComposerBody(
    request: ShareCardRequest,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val reduceMotion by AppSettings.reduceAnimation.collectAsStateWithLifecycle()

    val themeAccent = MaterialTheme.colorScheme.primary
    val themeOnAccent = MaterialTheme.colorScheme.onPrimary
    val themeLightAccent = remember(themeAccent) {
        Color(mixColor(themeAccent.toArgb(), android.graphics.Color.WHITE, 0.30f))
    }

    var kind by rememberSaveable(request) { mutableStateOf(request.initialKind) }
    var format by rememberSaveable(request) { mutableStateOf(ShareCardFormat.STORY) }
    var style by rememberSaveable(request) { mutableStateOf(ShareCardStyle.DARK) }
    var colorMode by rememberSaveable(request) { mutableStateOf(ShareColorMode.FROM_ARTWORK) }
    var singleColor by rememberSaveable(request) { mutableIntStateOf(SHARE_PRESET_SWATCHES.first()) }

    var lyricText by rememberSaveable(request) {
        mutableStateOf(request.lyricText.take(SHARE_CARD_MAX_LYRIC_CHARS))
    }
    var songTitle by rememberSaveable(request) { mutableStateOf(request.songTitle) }
    var artistName by rememberSaveable(request) { mutableStateOf(request.artistName) }
    var albumName by rememberSaveable(request) { mutableStateOf(request.albumName) }

    // Always loads the artwork of the SHARED track (never the currently playing track)
    var artworkBitmap by remember(request.artworkUrl) { mutableStateOf<Bitmap?>(null) }
    var artworkKey by remember(request.artworkUrl) { mutableStateOf(request.artworkUrl) }
    var palette by remember(request.artworkUrl) { mutableStateOf<List<Int>>(emptyList()) }

    LaunchedEffect(request.artworkUrl) {
        val url = request.artworkUrl
        if (!url.isNullOrBlank()) {
            val loaded = runCatching { loadBitmap(context, url) }.getOrNull()
            artworkBitmap = loaded
            artworkKey = url
            palette = extractArtworkPalette(loaded, cacheKey = url, fallbackAccent = themeAccent.toArgb())
        } else {
            artworkBitmap = null
            palette = listOf(themeAccent.toArgb())
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream)
                        }
                    }.getOrNull()
                }
                if (bmp != null) {
                    artworkBitmap = bmp
                    artworkKey = uri.toString()
                    palette = extractArtworkPalette(bmp, cacheKey = uri.toString(), fallbackAccent = themeAccent.toArgb())
                }
            }
        }
    }

    val activeColors = if (colorMode == ShareColorMode.FROM_ARTWORK && palette.isNotEmpty()) {
        palette
    } else {
        listOf(singleColor)
    }

    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var rendering by remember { mutableStateOf(false) }
    var savedOnce by remember { mutableStateOf(false) }

    val spec = remember(
        kind, format, style, activeColors, lyricText, songTitle, artistName, albumName,
        artworkBitmap, themeAccent, themeOnAccent, themeLightAccent, isRtl,
    ) {
        ShareCardRenderSpec(
            kind = kind,
            format = format,
            style = style,
            colors = activeColors,
            lyricText = lyricText,
            songTitle = songTitle,
            artistName = artistName,
            albumName = albumName,
            artwork = artworkBitmap,
            themeAccent = themeAccent.toArgb(),
            themeOnAccent = themeOnAccent.toArgb(),
            themeLightAccent = themeLightAccent.toArgb(),
            isRtl = isRtl,
        )
    }

    // Re-render off-screen at full export size (single source of truth for preview & export)
    LaunchedEffect(spec) {
        rendering = true
        savedOnce = false
        val bmp = runCatching { renderShareCard(context, spec) }.getOrNull()
        previewBitmap = bmp
        rendering = false
    }

    val savedToast = stringResource(R.string.share_card_image_saved)
    val saveFailedToast = stringResource(R.string.share_card_save_failed)
    val shareFailedToast = stringResource(R.string.share_card_share_failed)

    val performSave: () -> Unit = {
        val bmp = previewBitmap
        if (bmp != null) {
            haptics.play(Haptic.Tap)
            scope.launch {
                val ok = saveToGallery(
                    context = context,
                    bitmap = bmp,
                    label = songTitle.ifBlank { artistName.ifBlank { "card" } },
                    prefix = if (kind == ShareCardKind.LYRICS) "nevtuneplus-lyrics" else "nevtuneplus-artist",
                )
                if (ok) {
                    savedOnce = true
                    Toast.makeText(context, savedToast, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, saveFailedToast, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val storagePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) performSave() else Toast.makeText(context, saveFailedToast, Toast.LENGTH_SHORT).show()
    }

    val onSaveClick: () -> Unit = {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            performSave()
        }
    }

    val onShareClick: () -> Unit = {
        val bmp = previewBitmap
        if (bmp != null) {
            haptics.play(Haptic.Tap)
            scope.launch {
                val fileName = if (kind == ShareCardKind.LYRICS) "nevtune_lyrics_card.png" else "nevtune_artist_card.png"
                val uri = cacheForSharing(context, bmp, fileName)
                if (uri == null) {
                    Toast.makeText(context, shareFailedToast, Toast.LENGTH_SHORT).show()
                    return@launch
                }
                val caption = buildString {
                    if (songTitle.isNotBlank()) append(songTitle)
                    if (artistName.isNotBlank()) {
                        if (isNotEmpty()) append(" · ")
                        append(artistName)
                    }
                    if (!request.shareUrl.isNullOrBlank()) {
                        if (isNotEmpty()) append("\n")
                        append(request.shareUrl)
                    }
                }
                runCatching {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        if (caption.isNotBlank()) putExtra(Intent.EXTRA_TEXT, caption)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent, songTitle.ifBlank { artistName }))
                }.onFailure {
                    Toast.makeText(context, shareFailedToast, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isTablet = maxWidth >= 840.dp
        val scroll = rememberScrollState()

        if (isTablet) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(0.48f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    ShareCardSegmented(
                        options = listOf(
                            ShareCardKind.LYRICS to stringResource(R.string.share_card_lyrics_tab),
                            ShareCardKind.ARTIST to stringResource(R.string.share_card_artist_tab),
                        ),
                        selected = kind,
                        reduceMotion = reduceMotion,
                        onSelect = { kind = it; haptics.play(Haptic.Select) },
                    )
                    CardPreviewFrame(
                        bitmap = previewBitmap,
                        format = format,
                        rendering = rendering,
                        modifier = Modifier.widthIn(max = 360.dp).fillMaxWidth(),
                    )
                    ActionButtonsRow(
                        enabled = previewBitmap != null,
                        savedOnce = savedOnce,
                        onShare = onShareClick,
                        onSave = onSaveClick,
                    )
                }
                Column(
                    modifier = Modifier
                        .weight(0.52f)
                        .verticalScroll(scroll)
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StyleControlsPanel(
                        format = format,
                        style = style,
                        colorMode = colorMode,
                        palette = palette,
                        singleColor = singleColor,
                        reduceMotion = reduceMotion,
                        onFormatChange = { format = it; haptics.play(Haptic.Select) },
                        onStyleChange = { style = it; haptics.play(Haptic.Select) },
                        onColorModeChange = { colorMode = it; haptics.play(Haptic.Select) },
                        onPickPaletteColor = { idx ->
                            if (idx in palette.indices) {
                                val next = palette.toMutableList()
                                val picked = next.removeAt(idx)
                                next.add(0, picked)
                                palette = next
                                haptics.play(Haptic.Select)
                            }
                        },
                        onPickSingleColor = { singleColor = it; haptics.play(Haptic.Select) },
                    )
                    EditableFieldsPanel(
                        lyricText = lyricText,
                        songTitle = songTitle,
                        artistName = artistName,
                        albumName = albumName,
                        lyricsRestricted = request.lyricsRestricted,
                        onLyricChange = { lyricText = it.take(SHARE_CARD_MAX_LYRIC_CHARS) },
                        onSongChange = { songTitle = it },
                        onArtistChange = { artistName = it },
                        onAlbumChange = { albumName = it },
                        onUploadArtwork = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ShareCardSegmented(
                    options = listOf(
                        ShareCardKind.LYRICS to stringResource(R.string.share_card_lyrics_tab),
                        ShareCardKind.ARTIST to stringResource(R.string.share_card_artist_tab),
                    ),
                    selected = kind,
                    reduceMotion = reduceMotion,
                    onSelect = { kind = it; haptics.play(Haptic.Select) },
                )
                CardPreviewFrame(
                    bitmap = previewBitmap,
                    format = format,
                    rendering = rendering,
                    modifier = Modifier.widthIn(max = if (format == ShareCardFormat.STORY) 280.dp else 340.dp).fillMaxWidth(),
                )
                ActionButtonsRow(
                    enabled = previewBitmap != null,
                    savedOnce = savedOnce,
                    onShare = onShareClick,
                    onSave = onSaveClick,
                )
                StyleControlsPanel(
                    format = format,
                    style = style,
                    colorMode = colorMode,
                    palette = palette,
                    singleColor = singleColor,
                    reduceMotion = reduceMotion,
                    onFormatChange = { format = it; haptics.play(Haptic.Select) },
                    onStyleChange = { style = it; haptics.play(Haptic.Select) },
                    onColorModeChange = { colorMode = it; haptics.play(Haptic.Select) },
                    onPickPaletteColor = { idx ->
                        if (idx in palette.indices) {
                            val next = palette.toMutableList()
                            val picked = next.removeAt(idx)
                            next.add(0, picked)
                            palette = next
                            haptics.play(Haptic.Select)
                        }
                    },
                    onPickSingleColor = { singleColor = it; haptics.play(Haptic.Select) },
                )
                EditableFieldsPanel(
                    lyricText = lyricText,
                    songTitle = songTitle,
                    artistName = artistName,
                    albumName = albumName,
                    lyricsRestricted = request.lyricsRestricted,
                    onLyricChange = { lyricText = it.take(SHARE_CARD_MAX_LYRIC_CHARS) },
                    onSongChange = { songTitle = it },
                    onArtistChange = { artistName = it },
                    onAlbumChange = { albumName = it },
                    onUploadArtwork = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                )
            }
        }
    }
}

@Composable
private fun CardPreviewFrame(
    bitmap: Bitmap?,
    format: ShareCardFormat,
    rendering: Boolean,
    modifier: Modifier = Modifier,
) {
    val ratio = format.exportWidth.toFloat() / format.exportHeight.toFloat()
    val cd = stringResource(R.string.share_card_preview_cd)
    Box(
        modifier = modifier
            .aspectRatio(ratio)
            .clip(RoundedCornerShape(28.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .semantics { contentDescription = cd },
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = cd,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        }
        if (rendering || bitmap == null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ActionButtonsRow(
    enabled: Boolean,
    savedOnce: Boolean,
    onShare: () -> Unit,
    onSave: () -> Unit,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(onSurface.copy(alpha = if (enabled) 0.09f else 0.04f))
                .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(25.dp))
                .clickable(enabled = enabled, role = Role.Button, onClick = onShare),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.IosShare, contentDescription = null, tint = onSurface, modifier = Modifier.size(18.dp))
            Text(stringResource(R.string.share), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = onSurface)
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .clip(RoundedCornerShape(25.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 1f else 0.45f))
                .clickable(enabled = enabled, role = Role.Button, onClick = onSave),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                if (savedOnce) Icons.Rounded.Check else Icons.Rounded.Download,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(18.dp),
            )
            Text(
                stringResource(if (savedOnce) R.string.saved_bang else R.string.share_card_save_image),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun StyleControlsPanel(
    format: ShareCardFormat,
    style: ShareCardStyle,
    colorMode: ShareColorMode,
    palette: List<Int>,
    singleColor: Int,
    reduceMotion: Boolean,
    onFormatChange: (ShareCardFormat) -> Unit,
    onStyleChange: (ShareCardStyle) -> Unit,
    onColorModeChange: (ShareColorMode) -> Unit,
    onPickPaletteColor: (Int) -> Unit,
    onPickSingleColor: (Int) -> Unit,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val sec = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(onSurface.copy(alpha = 0.06f))
            .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.share_card_format), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
        ShareCardSegmented(
            options = listOf(
                ShareCardFormat.STORY to stringResource(R.string.share_card_format_story),
                ShareCardFormat.SQUARE to stringResource(R.string.share_card_format_square),
            ),
            selected = format,
            reduceMotion = reduceMotion,
            onSelect = onFormatChange,
        )

        Text(stringResource(R.string.share_card_style), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
        ShareCardSegmented(
            options = listOf(
                ShareCardStyle.DARK to stringResource(R.string.share_card_style_dark),
                ShareCardStyle.LIGHT to stringResource(R.string.share_card_style_light),
                ShareCardStyle.ACCENT to stringResource(R.string.share_card_style_accent),
            ),
            selected = style,
            reduceMotion = reduceMotion,
            onSelect = onStyleChange,
        )

        Text(stringResource(R.string.share_card_colors), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
        ShareCardSegmented(
            options = listOf(
                ShareColorMode.FROM_ARTWORK to stringResource(R.string.share_card_colors_artwork),
                ShareColorMode.SINGLE_COLOR to stringResource(R.string.share_card_colors_single),
            ),
            selected = colorMode,
            reduceMotion = reduceMotion,
            onSelect = onColorModeChange,
        )

        if (colorMode == ShareColorMode.FROM_ARTWORK) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                palette.forEachIndexed { idx, argb ->
                    val cd = stringResource(R.string.share_card_swatch_cd, idx + 1)
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onPickPaletteColor(idx) }
                            .semantics {
                                contentDescription = cd
                                this.selected = idx == 0
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (idx == 0) 2.5.dp else 1.dp,
                                    color = if (idx == 0) onSurface else onSurface.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }
            Text(stringResource(R.string.share_card_palette_hint), fontSize = 12.sp, color = sec)
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SHARE_PRESET_SWATCHES.forEachIndexed { idx, argb ->
                    val cd = stringResource(R.string.share_card_preset_cd, idx + 1)
                    val isSel = singleColor == argb
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button) { onPickSingleColor(argb) }
                            .semantics {
                                contentDescription = cd
                                this.selected = isSel
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .border(
                                    width = if (isSel) 2.5.dp else 1.dp,
                                    color = if (isSel) onSurface else onSurface.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditableFieldsPanel(
    lyricText: String,
    songTitle: String,
    artistName: String,
    albumName: String,
    lyricsRestricted: Boolean,
    onLyricChange: (String) -> Unit,
    onSongChange: (String) -> Unit,
    onArtistChange: (String) -> Unit,
    onAlbumChange: (String) -> Unit,
    onUploadArtwork: () -> Unit,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val sec = MaterialTheme.colorScheme.onSurfaceVariant
    val limitReached = lyricText.length >= SHARE_CARD_MAX_LYRIC_CHARS
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(onSurface.copy(alpha = 0.06f))
            .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(22.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.share_card_lyric_lines), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
            Text(
                text = if (limitReached) {
                    "${lyricText.length}/$SHARE_CARD_MAX_LYRIC_CHARS · ${stringResource(R.string.share_card_limit_reached)}"
                } else {
                    "${lyricText.length}/$SHARE_CARD_MAX_LYRIC_CHARS"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (limitReached) MaterialTheme.colorScheme.primary else sec,
            )
        }
        ShareCardTextField(
            value = lyricText,
            onValueChange = { if (!lyricsRestricted) onLyricChange(it) },
            readOnly = lyricsRestricted,
            minLines = 3,
            placeholder = stringResource(R.string.share_card_lyric_placeholder),
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.share_card_song), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
                ShareCardTextField(value = songTitle, onValueChange = onSongChange, singleLine = true)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(stringResource(R.string.share_card_artist), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
                ShareCardTextField(value = artistName, onValueChange = onArtistChange, singleLine = true)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.share_card_album), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = sec)
            ShareCardTextField(value = albumName, onValueChange = onAlbumChange, singleLine = true)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(onSurface.copy(alpha = 0.07f))
                .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                .clickable(role = Role.Button, onClick = onUploadArtwork)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = onSurface, modifier = Modifier.size(18.dp))
            Text(
                stringResource(R.string.share_card_upload_artwork),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = onSurface,
            )
        }
    }
}

@Composable
private fun ShareCardTextField(
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = false,
    minLines: Int = 1,
    readOnly: Boolean = false,
    placeholder: String = "",
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (minLines > 1) 82.dp else 46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(onSurface.copy(alpha = 0.07f))
            .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
    ) {
        if (value.isEmpty() && placeholder.isNotEmpty()) {
            Text(placeholder, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            readOnly = readOnly,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = onSurface, fontSize = 15.sp),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun <T> ShareCardSegmented(
    options: List<Pair<T, String>>,
    selected: T,
    reduceMotion: Boolean,
    onSelect: (T) -> Unit,
) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val sec = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(onSurface.copy(alpha = 0.07f))
            .border(1.dp, onSurface.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEach { (value, label) ->
            val active = value == selected
            val bg by animateColorAsState(
                targetValue = if (active) onSurface.copy(alpha = 0.14f) else Color.Transparent,
                animationSpec = tween(if (reduceMotion) 10 else 180),
                label = "seg_bg",
            )
            val fg by animateColorAsState(
                targetValue = if (active) onSurface else sec,
                animationSpec = tween(if (reduceMotion) 10 else 180),
                label = "seg_fg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .sizeIn(minHeight = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg)
                    .clickable(role = Role.Tab) { onSelect(value) }
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .semantics { this.selected = active },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = fg,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
