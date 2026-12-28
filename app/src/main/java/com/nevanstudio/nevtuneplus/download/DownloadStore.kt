// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.download

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import androidx.core.net.toUri
import com.nevanstudio.nevtuneplus.data.DebugLog as Log
import com.nevanstudio.nevtuneplus.data.settings.AppSettings
import androidx.annotation.RequiresApi
import com.nevanstudio.nevtuneplus.data.model.Song
import java.io.File
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale

/**
 * Where a downloaded track goes, and how it gets there.
 *
 * The destination is the device's own Music folder, in a `NevTune+`
 * subfolder — somewhere the file manager lists, other players can open, and a
 * user can back up or delete without going through this app. That choice is
 * what makes this class necessary at all: an app-private directory would be
 * four lines of [File], but a shared one crosses the scoped-storage line and
 * the two sides of that line have nothing in common.
 *
 * It goes through the audio collection rather than Downloads because that is
 * where audio belongs and where every other player on the device looks. What
 * first ruled Downloads out was narrower and is worth keeping on the record:
 * the files were `.webm` then — a container extension Android's own mime table
 * ties to video regardless of what MIME type this class declares for it — and a
 * Gallery app crawling Downloads for video-looking files does not care what a
 * column says otherwise. Nothing writes `.webm` any more (see [storable] and
 * `StreamResolver.resolveForDownload`), so that particular trap is behind us;
 * the conclusion it led to is still the right one.
 *
 *  - **API 29+** goes through [MediaStore]. There is no filesystem path to
 *    write to; the store mints a row, hands back a content uri, and the file
 *    exists at a location it chooses. `IS_PENDING` keeps the row invisible to
 *    everything else until the bytes are all there, so a cancelled download is
 *    never a half-file somebody can find and play.
 *  - **API 26–28** is a real path and a runtime permission. The file is written
 *    beside its final name with a `.part` suffix and renamed on completion,
 *    which is the same guarantee `IS_PENDING` gives for free above, and the
 *    media scanner is told afterwards or the file stays invisible to everything
 *    that reads the index rather than the disk.
 *
 * Neither side writes tags — this class only ever copies the bytes the server
 * on the other end sent. [MediaTagger] rewrites the finished file afterwards to
 * add them; the filename below is what every downloaded track carries
 * regardless of whether that rewrite finds a layout it recognises.
 */
object DownloadStore {

    private const val TAG = "NevTunePlus"

    /** The subfolder of Music that everything lands in. */
    const val FOLDER = "NevTune+"

    private val relativePath = "${Environment.DIRECTORY_MUSIC}/$FOLDER"

    /** Stable, filesystem-safe category names for the best available genre tag. */
    fun genreFolder(genre: String?): String {
        val value = genre.orEmpty().trim().lowercase(Locale.ROOT)
        val canonical = when {
            value.contains("amapiano") || value.contains("piano house") -> "Amapiano"
            value.contains("hip-hop") || value.contains("hip hop") || value.contains("rap") -> "Hip-Hop"
            value.contains("r&b") || value.contains("rnb") || value.contains("rhythm and blues") -> "R&B"
            value.contains("pop") -> "Pop"
            value.contains("rock") -> "Rock"
            value.contains("jazz") -> "Jazz"
            value.contains("afrobeats") || value.contains("afrobeat") -> "Afrobeats"
            value.contains("house") || value.contains("electronic") || value.contains("dance") -> "Electronic"
            value.contains("country") -> "Country"
            value.contains("classical") -> "Classical"
            value.isBlank() -> "Other"
            else -> genre.orEmpty().trim().replace(Regex("[\\\\/:*?\"<>|\\x00-\\x1F]"), " ")
                .replace(Regex("\\s+"), " ").trim().take(48).ifBlank { "Other" }
        }
        return canonical
    }

    private fun relativePath(genre: String?) = "$relativePath/${genreFolder(genre)}"

    /**
     * Whether saving needs `WRITE_EXTERNAL_STORAGE` asked for at runtime.
     *
     * Only below API 29. From there on the app writes through the media store,
     * which grants access to rows it created and needs no permission for them —
     * and the permission it would ask for isn't grantable anyway.
     *
     * Every version check in this file is written out inline rather than
     * routed through this, deliberately: lint reads an inline `SDK_INT`
     * comparison as a guard around the API-29 calls beside it and does not
     * read a boolean property the same way, so hiding the check behind a name
     * costs a `NewApi` error on the release build.
     */
    fun needsLegacyPermission(): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.Q

    // ---- Naming -------------------------------------------------------------

    /**
     * What the file is called: `Artist - Title [track ID digest].ext`.
     *
     * Artist first because a Music folder is sorted by name and nothing
     * else — no tags to group by — so leading with the artist is the only thing
     * that puts an album back together in the listing.
     */
    fun fileNameFor(song: Song, extension: String): String {
        val stem = displayStem(song)
        // Titles and artists are not unique. Include a stable identifier so a
        // different track with the same display name cannot be adopted.
        val digest = MessageDigest.getInstance("SHA-256").digest(song.videoId.toByteArray(Charsets.UTF_8))
        val hex = "0123456789abcdef"
        val id = buildString {
            for (byte in digest.take(16)) {
                val value = byte.toInt() and 0xff
                append(hex[value ushr 4])
                append(hex[value and 15])
            }
        }
        return "${boundedStem(stem)} [$id].$extension"
    }

    /** Old names are used only to locate files whose track ID is already recorded. */
    internal fun legacyFileNameFor(song: Song, extension: String): String =
        "${displayStem(song).take(MAX_STEM_CHARS).trimEnd()}.$extension"

    private fun displayStem(song: Song): String {
        val artist = sanitise(song.artist)
        val title = sanitise(song.title)
        return when {
            artist.isEmpty() -> title
            title.isEmpty() -> artist
            else -> "$artist - $title"
        }.ifEmpty { sanitise(song.videoId).ifEmpty { "Track" } }
    }

    /** Leave room for the ID and extension within common 255-byte filename limits. */
    private fun boundedStem(stem: String): String {
        val result = StringBuilder()
        var index = 0
        var bytes = 0
        while (index < stem.length && index < MAX_STEM_CHARS) {
            val count = Character.charCount(stem.codePointAt(index))
            val character = stem.substring(index, index + count)
            val size = character.toByteArray(Charsets.UTF_8).size
            if (bytes + size > 180) break
            result.append(character)
            bytes += size
            index += count
        }
        return result.toString().trimEnd()
    }

    /**
     * Everything a FAT32 volume, the media store or a shell would each object
     * to for its own reasons, plus the whitespace that survives them.
     */
    private fun sanitise(raw: String): String = raw
        .replace(ILLEGAL, " ")
        .replace(WHITESPACE, " ")
        .trim()
        .trim('.')

    private val ILLEGAL = Regex("""[\\/:*?"<>|\x00-\x1F]""")
    private val WHITESPACE = Regex("""\s+""")

    /** Long enough for anything real, short of the 255-byte filename ceiling. */
    private const val MAX_STEM_CHARS = 120

    /** What a file of some codec is called and what the store is told it is. */
    class Storable(val extension: String, val mimeType: String)

    /**
     * How to file a track of [codec], or null if this device won't have it.
     *
     * A source that can serve lossless does not thereby serve something Android
     * will keep: the media store's audio collection accepts a closed list of
     * MIME types, and one it doesn't recognise is refused outright at [begin] —
     * which is a download that cannot start rather than one that sounds worse
     * than hoped. Anything not answered for here falls the caller back to
     * YouTube's AAC, so an unfamiliar codec costs quality and not the download.
     *
     * Kept as a table rather than derived from the codec string because two of
     * these are not the identity mapping they look like. WAV's registered type
     * is `audio/x-wav` on Android, and ALAC ships inside an MP4 container, so an
     * ALAC file is an `.m4a` as far as both the store and [Mp4Tagger] are
     * concerned — the tagger works on the box tree and never asks what the
     * samples inside are.
     */
    fun storable(codec: String?): Storable? = when (codec?.lowercase(Locale.ROOT)?.trim()) {
        "flac", "x-flac" -> Storable("flac", "audio/flac")
        "wav", "x-wav", "wave" -> Storable("wav", "audio/x-wav")
        "alac", "m4a", "mp4", "eac3-joc", "ec3-joc", "dolby-atmos" -> Storable("m4a", "audio/mp4")
        else -> null
    }

    // ---- Lookup -------------------------------------------------------------

    /**
     * The uri of a file already saved under this name, or null.
     *
     * Worth asking before every download because the media store does not
     * refuse a duplicate — it silently renames it to `… (1)`, and a user who
     * taps download twice gets two copies rather than being told they already
     * have one.
     */
    fun existing(context: Context, name: String, genre: String? = null): Uri? {
        if (!AppSettings.exportDownloads.value) {
            return privateFile(context, name).takeIf { it.exists() }?.let(Uri::fromFile)
        }
        // A missing file in the selected tree must remain a miss. Falling
        // through here would adopt a file from the default Music folder.
        val treeUri = customTreeUri()
        if (treeUri != null) return safDocumentEntry(context, treeUri, name, genre)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            mediaStoreEntry(context, name, genre)
        } else {
            legacyFile(name, genre).takeIf { it.exists() }?.let(Uri::fromFile)
        }
    }

    /** Finds a same-title, same-artist export left on disk after app data was removed. */
    fun matchingExport(context: Context, song: Song, genre: String?): Uri? {
        if (!AppSettings.exportDownloads.value) return null
        if (customTreeUri() != null || Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            // The filename is deliberately human-readable before its stable ID.
            // This also covers SAF folders, where providers do not expose tags.
            val prefix = "${sanitise(song.artist)} - ${sanitise(song.title)}".trim().lowercase(Locale.ROOT)
            if (prefix.isBlank()) return null
            val base = customTreeUri()?.let { uri ->
                val id = DocumentsContract.getTreeDocumentId(uri)
                val children = DocumentsContract.buildChildDocumentsUriUsingTree(uri, id)
                val c = context.contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
                var child: String? = null
                c?.use { cur ->
                    val idCol = cur.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cur.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    while (idCol >= 0 && nameCol >= 0 && cur.moveToNext()) if (cur.getString(nameCol) == genreFolder(genre)) child = cur.getString(idCol)
                }
                child?.let { DocumentsContract.buildDocumentUriUsingTree(uri, it) }
            } ?: Uri.fromFile(legacyFile("", genre).parentFile!!)
            if (base == null) return null
            return runCatching {
                if (base.scheme == "file") {
                    base.path?.let(::File)?.listFiles()?.firstOrNull { it.nameWithoutExtension.lowercase(Locale.ROOT).startsWith(prefix) }?.let(Uri::fromFile)
                } else {
                    val id = DocumentsContract.getDocumentId(base)
                    val children = DocumentsContract.buildChildDocumentsUriUsingTree(base, id)
                    val c = context.contentResolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
                    var found: Uri? = null
                    c?.use { cur ->
                        val idCol = cur.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                        val nameCol = cur.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                        while (idCol >= 0 && nameCol >= 0 && cur.moveToNext()) {
                            if (cur.getString(nameCol).substringBeforeLast('.').lowercase(Locale.ROOT).startsWith(prefix)) {
                                found = DocumentsContract.buildDocumentUriUsingTree(base, cur.getString(idCol)); break
                            }
                        }
                    }
                    found
                }
            }.getOrNull()
        }
        return runCatching {
            val cursor = context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST),
                "${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
                arrayOf("${relativePath(genre)}/"), null,
            ) ?: return@runCatching null
            cursor.use { c ->
                val idCol = c.getColumnIndex(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                while (c.moveToNext()) {
                    if (normaliseMatch(c.getString(titleCol)) == normaliseMatch(song.title) &&
                        normaliseMatch(c.getString(artistCol)) == normaliseMatch(song.artist)) {
                        return@runCatching MediaStore.Audio.Media.EXTERNAL_CONTENT_URI.buildUpon().appendPath(c.getLong(idCol).toString()).build()
                    }
                }
                null
            }
        }.getOrNull()
    }

    /** Exact-ID check used by row badges after an app reinstall. */
    fun exportedFileExists(context: Context, song: Song): Boolean {
        if (!AppSettings.exportDownloads.value) return false
        val extensions = listOf("m4a", "flac", "wav")
        if (customTreeUri() != null) {
            return runCatching {
                val tree = customTreeUri()!!
                val rootId = DocumentsContract.getTreeDocumentId(tree)
                val folders = context.contentResolver.query(
                    DocumentsContract.buildChildDocumentsUriUsingTree(tree, rootId),
                    arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID), null, null, null,
                ) ?: return@runCatching false
                folders.use { dirs ->
                    val idCol = dirs.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    while (idCol >= 0 && dirs.moveToNext()) {
                        val folderId = dirs.getString(idCol)
                        val children = context.contentResolver.query(
                            DocumentsContract.buildChildDocumentsUriUsingTree(tree, folderId),
                            arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null,
                        ) ?: continue
                        val names = children.use { c ->
                            val nameCol = c.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                            buildSet { while (nameCol >= 0 && c.moveToNext()) add(c.getString(nameCol)) }
                        }
                        if (extensions.any { fileNameFor(song, it) in names }) return@runCatching true
                    }
                    false
                }
            }.getOrDefault(false)
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return extensions.any { ext ->
                val expected = fileNameFor(song, ext)
                val root = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), FOLDER)
                root.listFiles()?.any { folder -> folder.isDirectory && File(folder, expected).exists() } == true
            }
        }
        return extensions.any { ext -> runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                arrayOf(MediaStore.Audio.Media._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
                arrayOf(fileNameFor(song, ext), "$relativePath/%"), null,
            )?.use { it.moveToFirst() } == true
        }.getOrDefault(false) }
    }

    private fun normaliseMatch(value: String?): String = value.orEmpty().lowercase(Locale.ROOT)
        .replace(Regex("[^\\p{L}\\p{N}]"), "")

    private fun customTreeUri(): Uri? =
        AppSettings.exportDownloadsFolderUri.value.takeIf { it.isNotBlank() }?.toUri()

    private fun safDocumentEntry(context: Context, treeUri: Uri, name: String, genre: String?): Uri? = runCatching {
        val treeDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val parentId = if (genre.isNullOrBlank()) treeDocId else {
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeDocId)
            val cursor = context.contentResolver.query(childrenUri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
            var found: String? = null
            cursor?.use { c ->
                val idCol = c.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = c.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                while (idCol >= 0 && nameCol >= 0 && c.moveToNext()) if (c.getString(nameCol) == genreFolder(genre)) found = c.getString(idCol)
            }
            found ?: return@runCatching null
        }
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentId)
        val cursor = context.contentResolver.query(
            childrenUri,
            arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            ),
            null,
            null,
            null,
        ) ?: return@runCatching null
        try {
            val idIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
            val nameIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
            if (idIndex < 0 || nameIndex < 0) return@runCatching null
            while (cursor.moveToNext()) {
                if (cursor.getString(nameIndex) == name) {
                    return@runCatching DocumentsContract.buildDocumentUriUsingTree(
                        treeUri,
                        cursor.getString(idIndex),
                    )
                }
            }
            null
        } finally {
            cursor.close()
        }
    }.onFailure { Log.w(TAG, "SAF lookup failed for $name: ${it.message}") }.getOrNull()

    private fun isSafDocument(context: Context, uri: Uri): Boolean =
        uri.scheme == "content" && uri.authority != MediaStore.AUTHORITY && DocumentsContract.isDocumentUri(context, uri)

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun mediaStoreEntry(context: Context, name: String, genre: String?): Uri? = runCatching {
        val cursor = context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND " +
                "${MediaStore.MediaColumns.RELATIVE_PATH} = ?",
            arrayOf(name, "${relativePath(genre)}/"),
            null,
        ) ?: return@runCatching null
        try {
            if (!cursor.moveToFirst()) null
            else MediaStore.Audio.Media.EXTERNAL_CONTENT_URI.buildUpon()
                    .appendPath(cursor.getLong(0).toString())
                    .build()
        } finally {
            cursor.close()
        }
    }.onFailure { Log.w(TAG, "media store lookup failed for $name: ${it.message}") }.getOrNull()

    /**
     * Whether [uri] still names a file that is there.
     *
     * The record of what has been downloaded is kept by this app, but the files
     * are not this app's to keep: they sit in a folder built for the user to
     * manage, and one deleted from a file manager leaves the record behind
     * claiming a download that no longer exists. Cheap to ask, and the answer
     * is what stops the menu offering to delete nothing.
     */
    fun exists(context: Context, uri: Uri): Boolean = runCatching {
        if (uri.scheme == "file") return uri.path?.let { File(it).exists() } == true
        context.contentResolver.openFileDescriptor(uri, "r")?.use { true } == true
    }.getOrDefault(false)

    /** Exact bytes currently occupied by [uri], or null when the provider won't say. */
    fun sizeBytes(context: Context, uri: Uri): Long? = runCatching {
        if (uri.scheme == "file") {
            val path = uri.path ?: return null
            val file = File(path)
            if (!file.exists()) return null
            // Offline HLS/DASH records point at the playlist; their storage cost
            // is the whole package (segments and sidecars), not the tiny index.
            if (file.name == "playlist.m3u8" && file.parentFile?.parentFile?.name == "offline-hls") {
                return file.parentFile?.walkTopDown()?.filter(File::isFile)?.fold(0L) { total, child ->
                    if (Long.MAX_VALUE - total < child.length()) return null
                    total + child.length()
                }
            }
            return file.takeIf(File::isFile)?.length()
        }
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
            descriptor.length.takeIf { it >= 0L }
        } ?: run {
            val cursor = context.contentResolver.query(
                uri,
                arrayOf(MediaStore.MediaColumns.SIZE),
                null,
                null,
                null,
            ) ?: return@runCatching null
            try {
                if (!cursor.moveToFirst()) null
                else cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)).takeIf { it >= 0L }
            } finally {
                cursor.close()
            }
        }
    }.getOrNull()

    /** Best available added/modified time for legacy metadata without a timestamp. */
    fun lastModifiedMillis(context: Context, uri: Uri): Long? = runCatching {
        if (uri.scheme == "file") return uri.path?.let(::File)?.lastModified()?.takeIf { it > 0L }
        if (isSafDocument(context, uri)) {
            val cursor = context.contentResolver.query(
                uri,
                arrayOf(DocumentsContract.Document.COLUMN_LAST_MODIFIED),
                null,
                null,
                null,
            ) ?: return@runCatching null
            return@runCatching try {
                if (!cursor.moveToFirst()) null
                else cursor.getLong(cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED))
                    .takeIf { it > 0L }
            } finally {
                cursor.close()
            }
        }
        val cursor = context.contentResolver.query(
            uri,
            arrayOf(MediaStore.MediaColumns.DATE_ADDED),
            null,
            null,
            null,
        ) ?: return@runCatching null
        try {
            if (!cursor.moveToFirst()) null
            else cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_ADDED))
                .takeIf { it > 0L }?.times(1_000L)
        } finally {
            cursor.close()
        }
    }.getOrNull()

    fun delete(context: Context, uri: Uri): Boolean = runCatching {
        if (uri.scheme == "file") {
            uri.path?.let { path ->
                val file = File(path)
                if (file.name == "playlist.m3u8" && file.parentFile?.parentFile?.name == "offline-hls") {
                    file.parentFile?.deleteRecursively() == true
                } else file.delete()
            } == true
        } else if (isSafDocument(context, uri)) {
            DocumentsContract.deleteDocument(context.contentResolver, uri)
        } else {
            context.contentResolver.delete(uri, null, null) > 0
        }
    }.onFailure { Log.w(TAG, "could not delete $uri: ${it.message}") }.getOrDefault(false)

    // ---- Writing ------------------------------------------------------------

    /**
     * A destination that exists but is not yet a file anyone else can see.
     *
     * Every path out of here is either [commit] or [abort]; there is no third
     * option, because the thing being protected against is a partial file
     * surviving a failure and looking like a whole one.
     */
    class Pending internal constructor(
        private val context: Context,
        val uri: Uri,
        val name: String,
        /** Set on the legacy path only: the `.part` file being written. */
        private val part: File?,
        /** Set on the legacy path only: what [part] is renamed to. */
        private val target: File?,
        /** True when writing into a user-selected SAF document tree. */
        private val isSaf: Boolean = false,
    ) {
        /** The bytes being built, whether this is a MediaStore row, SAF doc, or legacy `.part` file. */
        val tagUri: Uri get() = part?.let(Uri::fromFile) ?: uri

        fun openStream(): OutputStream =
            part?.outputStream()
                ?: context.contentResolver.openOutputStream(uri)
                ?: error("Could not open $name for writing")

        /** @return the uri the finished file can be reached at. */
        fun commit(): Uri {
            if (part != null && target != null) {
                if (!part.renameTo(target)) error("Could not finish writing $name")
                // Nothing indexes a file that simply appeared; without this it
                // is on disk and invisible to every app that lists media.
                MediaScannerConnection.scanFile(
                    context,
                    arrayOf(target.absolutePath),
                    null,
                    null,
                )
                return Uri.fromFile(target)
            }
            if (isSaf) {
                return uri
            }
            val publishedRows = context.contentResolver.update(
                uri,
                ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) },
                null,
                null,
            )
            requireMediaStorePublishSucceeded(publishedRows, name)
            return uri
        }

        fun abort() {
            part?.delete()
            if (part == null) {
                runCatching {
                    if (isSaf) {
                        DocumentsContract.deleteDocument(context.contentResolver, uri)
                    } else {
                        context.contentResolver.delete(uri, null, null)
                    }
                }
            }
        }
    }

    /**
     * Reserve [name] and return somewhere to write it.
     *
     * @throws IllegalStateException if the folder or the store row can't be
     *   made — a failure worth surfacing, since every one of them means the
     *   download cannot start rather than that it might not finish.
     */
    fun begin(context: Context, name: String, mimeType: String, genre: String? = null): Pending {
        if (!AppSettings.exportDownloads.value) {
            val target = privateFile(context, name)
            val folder = target.parentFile ?: error("No download folder")
            if (!folder.exists() && !folder.mkdirs()) error("Could not create ${folder.path}")
            val part = File(folder, ".$name.part")
            part.delete()
            return Pending(context, Uri.fromFile(target), name, part = part, target = target)
        }
        customTreeUri()?.let { treeUri ->
            var parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri),
            )
            if (!genre.isNullOrBlank()) {
                val folderName = genreFolder(genre)
                val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
                val cursor = context.contentResolver.query(childrenUri, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)
                var childId: String? = null
                cursor?.use { c ->
                    val idCol = c.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = c.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    while (idCol >= 0 && nameCol >= 0 && c.moveToNext()) if (c.getString(nameCol) == folderName) childId = c.getString(idCol)
                }
                if (childId == null) childId = DocumentsContract.createDocument(context.contentResolver, parentDocUri, DocumentsContract.Document.MIME_TYPE_DIR, folderName)?.let(DocumentsContract::getDocumentId)
                parentDocUri = childId?.let { DocumentsContract.buildDocumentUriUsingTree(treeUri, it) } ?: error("Could not create genre folder")
            }
            val created = runCatching {
                DocumentsContract.createDocument(context.contentResolver, parentDocUri, mimeType, name)
            }.getOrElse { cause ->
                Log.w(TAG, "could not create $name in selected folder: ${cause.message}")
                error("Could not write to the selected download folder")
            } ?: error("Could not create $name in the selected download folder")
            return Pending(context, created, name, part = null, target = null, isSaf = true)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(genre))
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            // A MIME type the audio collection doesn't recognise is not a null
            // return but an IllegalArgumentException thrown from inside the
            // resolver, several frames away from anything that names the
            // download it belongs to. Every type written here came from
            // [storable] or from the stream resolver, so landing in this branch
            // means one of those two is wrong about this device — worth saying
            // in those words the first time it happens again.
            val uri = runCatching {
                context.contentResolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
            }.getOrElse { cause ->
                Log.w(TAG, "the media store refused $mimeType for $name: ${cause.message}")
                error("Android won't store ${name.substringAfterLast('.', mimeType)} files in Music")
            } ?: error("Could not create $name in Music")
            return Pending(context, uri, name, part = null, target = null)
        }

        val target = legacyFile(name, genre)
        val folder = target.parentFile ?: error("No Music folder on this device")
        if (!folder.exists() && !folder.mkdirs()) error("Could not create ${folder.path}")
        val part = File(folder, "$name.part")
        part.delete()
        return Pending(context, Uri.fromFile(target), name, part = part, target = target)
    }

    @Suppress("DEPRECATION")
    private fun legacyFile(name: String, genre: String? = null) = File(
        File(File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC), FOLDER), genreFolder(genre)),
        name,
    )

    private fun privateFile(context: Context, name: String) =
        File(File(context.filesDir, "downloads"), name)
}

/** A download is not complete until Android makes its pending MediaStore row visible. */
internal fun requireMediaStorePublishSucceeded(updatedRows: Int, name: String) {
    check(updatedRows == 1) {
        if (updatedRows == 0) "Android did not publish $name in Music"
        else "Android returned an unexpected publish count for $name: $updatedRows"
    }
}
