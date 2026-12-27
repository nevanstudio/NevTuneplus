// Copyright (c) 2026 NevanStudio. All rights reserved.
// Project: NevTune+
package com.nevanstudio.nevtuneplus.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import com.nevanstudio.nevtuneplus.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.ArrayDeque
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Captures, stores, and analyzes application crashes and silent background terminations.
 *
 * Crash reports are persisted locally on crash and silently uploaded in the background
 * on the next app launch to the NevTune+ website (`POST /api/crashes`), which files a
 * clean, deduplicated GitHub issue without exposing any GitHub token in the client or
 * disturbing the user. No personal/user-identifying data is included.
 */
object CrashReporter {
    private const val TAG = "CrashReporter"
    private const val CRASH_FILE_NAME = "last_crash.txt"
    private const val HISTORY_FILE_NAME = "crash_history.log"
    private const val PENDING_DIR_NAME = "pending_crashes"
    private const val MAX_BREADCRUMBS = 50
    private const val MAX_UPLOAD_BREADCRUMBS = 30
    private const val MAX_PENDING_REPORTS = 5
    private const val MAX_REPORT_AGE_MS = 14L * 24 * 60 * 60 * 1000
    private const val MAX_MESSAGE_CHARS = 500
    private const val MAX_STACK_TRACE_CHARS = 12_000
    private const val MAX_BREADCRUMB_CHARS = 240
    private const val UPLOAD_TIMEOUT_SEC = 15L
    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val EMAIL_REGEX = Regex("[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}")
    private val BEARER_REGEX = Regex("(?i)(bearer\\s+)[A-Za-z0-9._\\-+/=]+")
    private val COOKIE_REGEX = Regex("(?i)(cookie|set-cookie|authorization|x-api-key)\\s*[:=]\\s*[^\\r\\n,;]+")
    private val QUERY_SECRET_REGEX = Regex("(?i)([?&](?:token|access_token|key|api_key|apikey|sig|signature|auth|cookie|session|password)=)[^&\\s]+")

    private val uploadScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val uploadInFlight = AtomicBoolean(false)

    private val breadcrumbs = ArrayDeque<String>(MAX_BREADCRUMBS)
    private val breadcrumbLock = Any()

    private val _lastCrashState = MutableStateFlow<String?>(null)
    val lastCrashState: StateFlow<String?> = _lastCrashState.asStateFlow()

    private val _lastLowMemoryLevel = MutableStateFlow<Int?>(null)
    val lastLowMemoryLevel: StateFlow<Int?> = _lastLowMemoryLevel.asStateFlow()

    private var appContext: Context? = null

    fun install(context: Context) {
        appContext = context.applicationContext
        refreshCrashState()

        val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            recordCrash(thread, throwable)
            defaultHandler?.uncaughtException(thread, throwable)
        }

        recordBreadcrumb("App", "Application started (version=${BuildConfig.VERSION_NAME}, code=${BuildConfig.VERSION_CODE})")
        flushPendingReportsInBackground()
    }

    fun recordBreadcrumb(tag: String, message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).format(Date())
        val entry = "[$timestamp] [$tag] $message"
        synchronized(breadcrumbLock) {
            if (breadcrumbs.size >= MAX_BREADCRUMBS) {
                breadcrumbs.removeFirst()
            }
            breadcrumbs.addLast(entry)
        }
    }

    fun recordLowMemory(level: Int) {
        _lastLowMemoryLevel.value = level
        recordBreadcrumb("Memory", "onTrimMemory received: level=$level")
    }

    private fun recordCrash(thread: Thread, throwable: Throwable) {
        val context = appContext ?: return
        val now = Date()
        val timeString = SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).format(now)
        val isoTimestamp = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(now)
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)

        val recentBreadcrumbs: List<String>
        synchronized(breadcrumbLock) {
            recentBreadcrumbs = breadcrumbs.toList()
        }

        val rawStackTrace = throwable.stackTraceToString()
        val signature = computeSignature(throwable)
        val availRamMb = memoryInfo.availMem / (1024 * 1024)
        val totalRamMb = memoryInfo.totalMem / (1024 * 1024)

        val report = buildString {
            appendLine("═══════════════════════════════════════════════════════════")
            appendLine("           NEVTUNE+ CRASH REPORT")
            appendLine("═══════════════════════════════════════════════════════════")
            appendLine("Timestamp: $timeString")
            appendLine("Signature: $signature")
            appendLine("Thread: ${thread.name} (id=${thread.id}, priority=${thread.priority})")
            appendLine("Exception: ${throwable.javaClass.name}")
            appendLine("Message: ${sanitizeText(throwable.message ?: "No message", MAX_MESSAGE_CHARS)}")
            appendLine()
            appendLine("─── Device & Environment ───")
            appendLine("Model: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.PRODUCT})")
            appendLine("Android OS: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("App Version: ${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
            appendLine("Build Type: ${BuildConfig.BUILD_TYPE}")
            appendLine("Available RAM: $availRamMb MB")
            appendLine("Total RAM: $totalRamMb MB")
            appendLine("Low Memory Threshold: ${memoryInfo.lowMemory}")
            appendLine()
            appendLine("─── Recent Breadcrumbs (Last ${recentBreadcrumbs.size}) ───")
            if (recentBreadcrumbs.isEmpty()) {
                appendLine("  (None recorded)")
            } else {
                recentBreadcrumbs.forEach { appendLine("  ${sanitizeText(it, MAX_BREADCRUMB_CHARS)}") }
            }
            appendLine()
            appendLine("─── Stack Trace ───")
            appendLine(sanitizeText(rawStackTrace, MAX_STACK_TRACE_CHARS))
            appendLine("═══════════════════════════════════════════════════════════")
        }

        runCatching {
            val file = File(context.filesDir, CRASH_FILE_NAME)
            file.writeText(report)
            _lastCrashState.value = report

            val history = File(context.filesDir, HISTORY_FILE_NAME)
            history.appendText(report + "\n\n")
        }

        runCatching {
            val payload = buildJsonObject {
                put("signature", signature)
                put("exception", throwable.javaClass.name)
                put("message", sanitizeText(throwable.message ?: "", MAX_MESSAGE_CHARS))
                put("thread", thread.name.take(80))
                put("timestamp", isoTimestamp)
                put("appVersion", BuildConfig.VERSION_NAME)
                put("appVersionCode", BuildConfig.VERSION_CODE)
                put("buildType", BuildConfig.BUILD_TYPE)
                put("flavor", BuildConfig.FLAVOR)
                put(
                    "device",
                    buildJsonObject {
                        put("manufacturer", Build.MANUFACTURER)
                        put("model", Build.MODEL)
                        put("product", Build.PRODUCT)
                        put("androidVersion", Build.VERSION.RELEASE)
                        put("apiLevel", Build.VERSION.SDK_INT)
                        put("abi", Build.SUPPORTED_ABIS.firstOrNull().orEmpty())
                        put("availRamMb", availRamMb)
                        put("totalRamMb", totalRamMb)
                        put("lowMemory", memoryInfo.lowMemory)
                    },
                )
                put(
                    "breadcrumbs",
                    JsonArray(
                        recentBreadcrumbs
                            .takeLast(MAX_UPLOAD_BREADCRUMBS)
                            .map { JsonPrimitive(sanitizeText(it, MAX_BREADCRUMB_CHARS)) },
                    ),
                )
                put("stackTrace", sanitizeText(rawStackTrace, MAX_STACK_TRACE_CHARS))
            }.toString()

            queuePendingReport(context, signature, payload)
        }
    }

    private fun queuePendingReport(context: Context, signature: String, jsonPayload: String) {
        val dir = File(context.filesDir, PENDING_DIR_NAME)
        if (!dir.exists() && !dir.mkdirs()) return

        val fileName = "${System.currentTimeMillis()}_${signature}.json"
        File(dir, fileName).writeText(jsonPayload)

        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
            ?.sortedBy { it.lastModified() }
            ?: return
        if (files.size > MAX_PENDING_REPORTS) {
            files.take(files.size - MAX_PENDING_REPORTS).forEach { runCatching { it.delete() } }
        }
    }

    /**
     * Silently uploads any queued crash reports in the background.
     * Never displays UI, throws, or disturbs the user if offline or unconfigured.
     */
    fun flushPendingReportsInBackground() {
        val context = appContext ?: return
        val endpoint = BuildConfig.CRASH_REPORT_URL.trim()
        if (endpoint.isEmpty()) return
        if (!uploadInFlight.compareAndSet(false, true)) return

        uploadScope.launch {
            try {
                val dir = File(context.filesDir, PENDING_DIR_NAME)
                if (!dir.exists()) return@launch
                val now = System.currentTimeMillis()
                val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".json") }
                    ?.sortedBy { it.lastModified() }
                    ?: return@launch

                for (file in files) {
                    if (now - file.lastModified() > MAX_REPORT_AGE_MS) {
                        runCatching { file.delete() }
                        continue
                    }
                    val payload = runCatching { file.readText() }.getOrNull()
                    if (payload.isNullOrBlank()) {
                        runCatching { file.delete() }
                        continue
                    }
                    val outcome = uploadReport(endpoint, payload)
                    when (outcome) {
                        UploadOutcome.DELETE -> runCatching { file.delete() }
                        UploadOutcome.RETRY_LATER -> break
                    }
                }
            } catch (e: Exception) {
                DebugLog.d(TAG, "background crash upload skipped: ${e.message}")
            } finally {
                uploadInFlight.set(false)
            }
        }
    }

    private enum class UploadOutcome { DELETE, RETRY_LATER }

    private fun uploadReport(endpoint: String, jsonPayload: String): UploadOutcome {
        return try {
            val request = Request.Builder()
                .url(endpoint)
                .post(jsonPayload.toRequestBody(JSON_MEDIA_TYPE))
                .build()
            val call = Http.client.newCall(request)
            call.timeout().timeout(UPLOAD_TIMEOUT_SEC, TimeUnit.SECONDS)
            call.execute().use { response ->
                when {
                    response.isSuccessful -> UploadOutcome.DELETE
                    // Client errors that will never succeed on retry (bad payload/too large)
                    response.code in 400..499 && response.code != 408 && response.code != 429 -> UploadOutcome.DELETE
                    else -> UploadOutcome.RETRY_LATER
                }
            }
        } catch (e: Exception) {
            DebugLog.d(TAG, "crash report upload failed: ${e.message}")
            UploadOutcome.RETRY_LATER
        }
    }

    private fun computeSignature(throwable: Throwable): String {
        val topFrame = throwable.stackTrace.firstOrNull {
            it.className.startsWith("com.nevanstudio.")
        } ?: throwable.stackTrace.firstOrNull()
        val seed = "${throwable.javaClass.name}|${topFrame?.className.orEmpty()}|${topFrame?.methodName.orEmpty()}|${topFrame?.lineNumber ?: -1}"
        val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
        return digest.take(6).joinToString("") { "%02x".format(it) }
    }

    internal fun sanitizeText(input: String, maxChars: Int): String {
        val redacted = input
            .replace(EMAIL_REGEX, "[redacted-email]")
            .replace(BEARER_REGEX, "$1[redacted]")
            .replace(COOKIE_REGEX, "$1: [redacted]")
            .replace(QUERY_SECRET_REGEX, "$1[redacted]")
        return if (redacted.length > maxChars) redacted.take(maxChars) + "\n…[truncated]" else redacted
    }

    fun refreshCrashState() {
        val context = appContext ?: return
        val file = File(context.filesDir, CRASH_FILE_NAME)
        _lastCrashState.value = if (file.exists() && file.length() > 0) file.readText() else null
    }

    fun getLastCrash(): String? {
        val context = appContext ?: return null
        val file = File(context.filesDir, CRASH_FILE_NAME)
        return if (file.exists() && file.length() > 0) file.readText() else null
    }

    fun hasCrash(): Boolean {
        val context = appContext ?: return false
        val file = File(context.filesDir, CRASH_FILE_NAME)
        return file.exists() && file.length() > 0
    }

    fun clearCrashLog() {
        val context = appContext ?: return
        runCatching {
            val file = File(context.filesDir, CRASH_FILE_NAME)
            if (file.exists()) file.delete()
            _lastCrashState.value = null
        }
    }

    /**
     * Checks if the app is currently excluded from Android's aggressive Doze & battery optimizations.
     * When false, OEM task killers or Doze mode can silently stop background playback with no crash log.
     */
    fun isBatteryOptimizationIgnored(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            powerManager?.isIgnoringBatteryOptimizations(context.packageName) ?: false
        } else {
            true
        }
    }

    /**
     * Launches the system dialog requesting exclusion from battery optimization to prevent silent kills.
     */
    fun requestIgnoreBatteryOptimization(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }.onFailure {
                // Fallback to standard battery settings
                runCatching {
                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }
            }
        }
    }

    /**
     * Formats comprehensive diagnostic data for bug reports and troubleshooting.
     */
    fun getFullDiagnosticReport(context: Context): String {
        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memoryInfo)
        val batteryIgnored = isBatteryOptimizationIgnored(context)

        return buildString {
            appendLine("NevTune+ Diagnostics Report")
            appendLine("Generated: ${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())}")
            appendLine("Version: ${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (Android ${Build.VERSION.RELEASE}, API ${Build.VERSION.SDK_INT})")
            appendLine("Battery Optimization Ignored: $batteryIgnored (Silent kill protection)")
            appendLine("Total RAM: ${memoryInfo.totalMem / (1024 * 1024)} MB")
            appendLine("Available RAM: ${memoryInfo.availMem / (1024 * 1024)} MB")
            appendLine("Low Memory State: ${memoryInfo.lowMemory}")
            appendLine("Last Low Memory Trim: ${_lastLowMemoryLevel.value ?: "None"}")
            appendLine("Last Crash Log Present: ${hasCrash()}")
            getLastCrash()?.let { crash ->
                appendLine()
                appendLine("--- LAST CRASH DETAILS ---")
                appendLine(crash)
            }
        }
    }
}
