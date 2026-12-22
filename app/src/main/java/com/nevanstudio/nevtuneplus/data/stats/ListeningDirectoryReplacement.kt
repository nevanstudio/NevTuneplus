// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.stats

import java.io.File
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Snapshots must not share mutable counters with the live playback bucket. */
internal fun TrackEntry.detachedCopy(): TrackEntry =
    copy(days = days.mapValuesTo(mutableMapOf()) { it.value.copy() })

internal fun NameEntry.detachedCopy(key: String?): NameEntry =
    copy(key = key, days = days.mapValuesTo(mutableMapOf()) { it.value.copy() })

private fun previousDirectory(directory: File): File =
    File(directory.parentFile, "${directory.name}.previous")

private fun moveDirectory(from: File, to: File) {
    try {
        Files.move(from.toPath(), to.toPath(), StandardCopyOption.ATOMIC_MOVE)
    } catch (_: AtomicMoveNotSupportedException) {
        Files.move(from.toPath(), to.toPath())
    }
}

/** Recover the previous directory if the process stopped between the two moves. */
internal fun recoverListeningDirectory(directory: File) {
    val previous = previousDirectory(directory)
    if (!previous.exists()) return
    if (!directory.exists()) moveDirectory(previous, directory)
    else previous.deleteRecursively()
}

/**
 * Install a fully written sibling directory. If installation fails, put the
 * original back. A failed rollback leaves the previous directory available
 * for recovery on the next launch.
 */
internal fun replaceListeningDirectory(
    directory: File,
    staged: File,
    move: (File, File) -> Unit = ::moveDirectory,
) {
    recoverListeningDirectory(directory)
    val previous = previousDirectory(directory)
    val hadPrevious = directory.exists()
    if (hadPrevious) move(directory, previous)
    try {
        move(staged, directory)
    } catch (failure: Exception) {
        if (hadPrevious) {
            try {
                move(previous, directory)
            } catch (rollbackFailure: Exception) {
                failure.addSuppressed(rollbackFailure)
            }
        }
        throw failure
    }
    if (hadPrevious) previous.deleteRecursively()
}
