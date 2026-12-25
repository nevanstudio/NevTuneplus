// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data.stats

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nevanstudio.nevtuneplus.R
import com.nevanstudio.nevtuneplus.data.YtMusicRepository
import java.util.concurrent.TimeUnit

/**
 * Schedules background checks for new releases from artists whose bell icon
 * is turned on in [ArtistScreen].
 */
object ArtistReleaseAlerts {
    const val PREFS_NAME = "artist_release_notifications"
    const val KEY_NOTIFY_IDS = "notify_ids"
    private const val KEY_NAMES_PREFIX = "name_"
    private const val KEY_LAST_RELEASE_PREFIX = "last_release_"
    private const val UNIQUE_WORK = "nevtuneplus-artist-release-alerts"
    internal const val CHANNEL_ID = "artist_new_releases"

    private val YEAR_REGEX = Regex("""\b(19|20)\d{2}\b""")

    fun isEnabled(context: Context, browseId: String): Boolean =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getStringSet(KEY_NOTIFY_IDS, emptySet())
            ?.contains(browseId) == true

    fun setEnabled(
        context: Context,
        browseId: String,
        artistName: String,
        enabled: Boolean,
        latestReleaseId: String? = null,
    ) {
        val app = context.applicationContext
        val prefs = app.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet(KEY_NOTIFY_IDS, emptySet())?.toMutableSet() ?: mutableSetOf()
        val editor = prefs.edit()
        if (enabled) {
            ids.add(browseId)
            editor.putString("$KEY_NAMES_PREFIX$browseId", artistName)
            if (!latestReleaseId.isNullOrBlank()) {
                editor.putString("$KEY_LAST_RELEASE_PREFIX$browseId", latestReleaseId)
            }
        } else {
            ids.remove(browseId)
            editor.remove("$KEY_NAMES_PREFIX$browseId")
            editor.remove("$KEY_LAST_RELEASE_PREFIX$browseId")
        }
        editor.putStringSet(KEY_NOTIFY_IDS, ids).apply()
        syncSchedule(app, ids.isNotEmpty())
    }

    private fun syncSchedule(context: Context, hasSubscriptions: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!hasSubscriptions) {
            wm.cancelUniqueWork(UNIQUE_WORK)
            return
        }
        val req = PeriodicWorkRequestBuilder<ArtistReleaseAlertWorker>(12, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()
        wm.enqueueUniquePeriodicWork(UNIQUE_WORK, ExistingPeriodicWorkPolicy.KEEP, req)
    }

    internal fun artistName(context: Context, browseId: String): String =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_NAMES_PREFIX$browseId", null)
            .orEmpty()

    internal fun lastReleaseId(context: Context, browseId: String): String? =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString("$KEY_LAST_RELEASE_PREFIX$browseId", null)

    internal fun saveLastReleaseId(context: Context, browseId: String, releaseId: String) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString("$KEY_LAST_RELEASE_PREFIX$browseId", releaseId)
            .apply()
    }

    internal fun newestReleaseOf(sections: List<com.nevanstudio.nevtuneplus.data.model.HomeShelf>) =
        sections.asSequence()
            .flatMap { it.items.asSequence() }
            .filter { it.browseId?.startsWith("MPRE") == true }
            .withIndex()
            .maxWithOrNull(
                compareBy<IndexedValue<com.nevanstudio.nevtuneplus.data.model.ShelfItem>> {
                    YEAR_REGEX.find(it.value.subtitle)?.value?.toIntOrNull() ?: 0
                }.thenByDescending { it.index },
            )?.value
}

class ArtistReleaseAlertWorker(
    context: Context,
    parameters: WorkerParameters,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences(ArtistReleaseAlerts.PREFS_NAME, Context.MODE_PRIVATE)
        val ids = prefs.getStringSet(ArtistReleaseAlerts.KEY_NOTIFY_IDS, emptySet()).orEmpty()
        if (ids.isEmpty()) return Result.success()

        ensureChannel()
        val canPost = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

        for (browseId in ids) {
            val page = YtMusicRepository.artistPage(browseId).getOrNull() ?: continue
            val newest = ArtistReleaseAlerts.newestReleaseOf(page.sections) ?: continue
            val newestId = newest.browseId ?: continue
            val previousId = ArtistReleaseAlerts.lastReleaseId(applicationContext, browseId)
            // Seed silently on first check so turning the bell on never fires a false alert.
            if (previousId == null) {
                ArtistReleaseAlerts.saveLastReleaseId(applicationContext, browseId, newestId)
                continue
            }
            if (previousId != newestId) {
                ArtistReleaseAlerts.saveLastReleaseId(applicationContext, browseId, newestId)
                if (canPost) {
                    val artist = page.name ?: ArtistReleaseAlerts.artistName(applicationContext, browseId).ifBlank {
                        applicationContext.getString(R.string.artist_label)
                    }
                    val notification = NotificationCompat.Builder(applicationContext, ArtistReleaseAlerts.CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification_logo)
                        .setContentTitle(applicationContext.getString(R.string.artist_new_release_title, artist))
                        .setContentText(newest.title)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setAutoCancel(true)
                        .build()
                    runCatching {
                        NotificationManagerCompat.from(applicationContext)
                            .notify(browseId.hashCode(), notification)
                    }
                }
            }
        }
        return Result.success()
    }

    private fun ensureChannel() {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            ArtistReleaseAlerts.CHANNEL_ID,
            applicationContext.getString(R.string.artist_release_alerts_channel),
            NotificationManager.IMPORTANCE_DEFAULT,
        )
        manager.createNotificationChannel(channel)
    }
}
