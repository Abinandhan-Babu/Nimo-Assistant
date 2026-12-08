package dev.abinandhan.nimo

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.util.Log
import android.view.RoundedCorner
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import dev.abinandhan.nimo.ui.TouchAssistantApp
import dev.abinandhan.nimo.ui.TouchAssistantExpressiveTheme
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashRecovery.install(applicationContext)
        Analytics.applyConsent(this)
        Analytics.track(applicationContext, "app_open")
        SuggestionsRepo.ensureAuth(applicationContext)
        try {
            val debuggable = (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE) != 0
            com.google.firebase.appcheck.FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                if (debuggable) {
                    com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory.getInstance()
                } else {
                    com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory.getInstance()
                }
            )
        } catch (_: Exception) {
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        if (Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        setContent {
            var themeMode by remember { mutableStateOf(AssistantRepo.getSettings(this).themeMode) }
            val isDark = when (themeMode) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }
            TouchAssistantExpressiveTheme(darkTheme = isDark) {
                TouchAssistantApp(
                    activity = this,
                    onThemeModeChanged = { themeMode = it }
                )
            }
        }
    }
}

data class AssistantSettings(
    val themeMode: String = "system",
    val bubbleSize: String = "medium",
    val idleOpacity: Float = 0.92f,
    val hubTheme: String = "dark",
    val snapToEdge: Boolean = true,
    val haptics: Boolean = true,
    val autoDim: Boolean = false,
    val analyticsEnabled: Boolean = false
)

data class InstalledApp(
    val packageName: String,
    val label: String,
    val icon: Drawable?
)

object AssistantRepo {
    private const val PREFS_NAME = "touch_assistant_prefs"
    val defaultRingActions = listOf("lock", "back", "recents", "screenshot", "torch", "power")

    fun getInstalledApps(context: Context): List<InstalledApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val activities = pm.queryIntentActivities(intent, 0)
        val seen = HashSet<String>()
        val result = ArrayList<InstalledApp>()
        for (ri in activities) {
            val pkg = ri.activityInfo?.packageName ?: continue
            if (pkg == context.packageName || !seen.add(pkg)) continue
            val label = try { ri.loadLabel(pm)?.toString() ?: pkg } catch (_: Exception) { pkg }
            val icon = try { ri.loadIcon(pm) } catch (_: Exception) { null }
            result.add(InstalledApp(pkg, label, icon))
        }
        result.sortBy { it.label.lowercase() }
        return result
    }

    fun getAppLabel(context: Context, packageName: String): String = try {
        val pm = context.packageManager
        val ai = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(ai).toString()
    } catch (_: Exception) {
        packageName
    }

    fun getAppIcon(context: Context, packageName: String): Drawable? = try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (_: Exception) {
        null
    }

    fun isAccessibilityEnabled(context: Context): Boolean {
        val expected = ComponentName(context, TouchAccessibilityService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabled)
        while (splitter.hasNext()) {
            if (splitter.next().equals(expected, ignoreCase = true)) return true
        }
        return false
    }

    fun isAccessibilityConnected(): Boolean = TouchAccessibilityService.isConnected()

    fun hasOverlayPermission(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun isOverlayRunning(): Boolean = FloatingAssistantService.isRunning

    fun openAccessibilitySettings(context: Context): Boolean {
        val componentName = ComponentName(context, TouchAccessibilityService::class.java).flattenToString()
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
            putExtra(":settings:fragment_args_key", componentName)
            putExtra(
                ":settings:show_fragment_args",
                Bundle().apply { putString(":settings:fragment_args_key", componentName) }
            )
        }
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                true
            } catch (_: Exception) {
                false
            }
        }
    }

    fun openAppInfo(context: Context): Boolean {
        return try {
            val intent = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${context.packageName}")
            )
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openOverlaySettings(context: Context): Boolean {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            openAppInfo(context)
        }
    }

    fun repairOverlay(context: Context): Boolean {
        stopOverlay(context)
        if (!Settings.canDrawOverlays(context)) return false
        return try {
            val intent = Intent(context, FloatingAssistantService::class.java).apply {
                action = FloatingAssistantService.ACTION_RESET_POSITION
            }
            context.startService(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openSystemSettings(context: Context, target: String) {
        val action = when (target) {
            "captions" -> Settings.ACTION_CAPTIONING_SETTINGS
            "display" -> Settings.ACTION_DISPLAY_SETTINGS
            "sound" -> Settings.ACTION_SOUND_SETTINGS
            else -> Settings.ACTION_ACCESSIBILITY_SETTINGS
        }
        try {
            context.startActivity(Intent(action))
        } catch (_: Exception) {
            context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }

    fun startOverlay(context: Context): Boolean {
        if (!Settings.canDrawOverlays(context)) return false
        return try {
            context.startService(Intent(context, FloatingAssistantService::class.java))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stopOverlay(context: Context) {
        context.stopService(Intent(context, FloatingAssistantService::class.java))
    }

    fun getRingActions(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString("ring_actions", null)
        return if (saved.isNullOrBlank()) defaultRingActions
        else saved.split(",").filter { it.isNotBlank() }
    }

    fun setRingActions(context: Context, actions: List<String>) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString("ring_actions", actions.joinToString(",")).apply()
    }

    fun getSettings(context: Context): AssistantSettings {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AssistantSettings(
            themeMode = prefs.getString("theme_mode", "system") ?: "system",
            bubbleSize = prefs.getString("bubble_size", "medium") ?: "medium",
            idleOpacity = prefs.getFloat("idle_opacity", 0.92f).coerceIn(0.4f, 1.0f),
            hubTheme = prefs.getString("hub_theme", "dark") ?: "dark",
            snapToEdge = prefs.getBoolean("snap_to_edge", true),
            haptics = prefs.getBoolean("haptics_enabled", true),
            autoDim = prefs.getBoolean("auto_dim", false),
            analyticsEnabled = prefs.getBoolean(Analytics.KEY_ENABLED, false)
        )
    }

    fun setSettings(context: Context, settings: AssistantSettings) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("theme_mode", settings.themeMode)
            .putString("bubble_size", settings.bubbleSize)
            .putFloat("idle_opacity", settings.idleOpacity.coerceIn(0.4f, 1.0f))
            .putString("hub_theme", settings.hubTheme)
            .putBoolean("snap_to_edge", settings.snapToEdge)
            .putBoolean("haptics_enabled", settings.haptics)
            .putBoolean("auto_dim", settings.autoDim)
            .apply()
        Analytics.setEnabled(context, settings.analyticsEnabled)
        FloatingAssistantService.refreshLive()
    }

    fun getConcentricSheetRadiusDp(activity: Activity): Float {
        val displayDp = if (Build.VERSION.SDK_INT >= 31) {
            val corner = activity.window.decorView.rootWindowInsets
                ?.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT)
            if (corner != null && corner.radius > 0) {
                corner.radius / activity.resources.displayMetrics.density
            } else 44f
        } else 44f
        return (displayDp - 8f).coerceIn(32f, 52f)
    }

    fun hasCameraPermission(context: Context): Boolean =
        context.checkSelfPermission(android.Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

    fun getAppVersion(context: Context): String = try {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
    } catch (_: Exception) {
        "1.0.0"
    }

    /** Bump this together with versionName for every release. */
    const val LAST_UPDATED = "December 7, 2026"

    private const val KEY_LATEST_VERSION = "latest_known_version"
    private const val KEY_LAST_UPDATE_CHECK = "last_update_check_ms"
    private const val UPDATE_CHECK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    private const val RELEASES_API =
        "https://api.github.com/repos/Abinandhan-Babu/Nimo-Assistant/releases/latest"

    /** Compares dotted versions like "1.2.0" vs "1.10.0". Returns > 0 when [a] is newer. */
    fun compareVersions(a: String, b: String): Int {
        val pa = a.split('.').map { it.toIntOrNull() ?: 0 }
        val pb = b.split('.').map { it.toIntOrNull() ?: 0 }
        for (i in 0 until maxOf(pa.size, pb.size)) {
            val diff = pa.getOrElse(i) { 0 } - pb.getOrElse(i) { 0 }
            if (diff != 0) return diff
        }
        return 0
    }

    fun getLatestKnownVersion(context: Context): String? =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LATEST_VERSION, null)

    fun isUpdateAvailable(context: Context): Boolean {
        val latest = getLatestKnownVersion(context) ?: return false
        return compareVersions(latest, getAppVersion(context)) > 0
    }

    /**
     * Read-only check of the public GitHub release feed. No user or device data is
     * sent; the answer is cached locally and refreshed at most once every 6 hours.
     */
    fun checkForUpdate(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val cached = prefs.getString(KEY_LATEST_VERSION, null)
        val lastCheck = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        if (System.currentTimeMillis() - lastCheck < UPDATE_CHECK_INTERVAL_MS) return cached
        return try {
            val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Nimo-Android")
            }
            val code = conn.responseCode
            val body = if (code in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else ""
            conn.disconnect()
            val tag = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(body)?.groupValues?.get(1)
            val version = tag?.trim()?.removePrefix("v")?.takeIf { it.isNotBlank() }
            prefs.edit()
                .putString(KEY_LATEST_VERSION, version)
                .putLong(KEY_LAST_UPDATE_CHECK, System.currentTimeMillis())
                .apply()
            version ?: cached
        } catch (_: Exception) {
            cached
        }
    }

    /**
     * Keeps track of the last version the user opened. Returns (previous, current)
     * when the app was updated since the last launch, so the UI can notify the user.
     */
    fun trackAppVersion(context: Context): Pair<String, String>? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = getAppVersion(context)
        val previous = prefs.getString("last_seen_version", null)
        if (previous != current) {
            prefs.edit().putString("last_seen_version", current).apply()
            if (previous != null) return previous to current
        }
        return null
    }
}

object CrashRecovery {
    private const val PREFS_NAME = "touch_assistant_prefs"
    private const val KEY_LAST_CRASH = "last_crash_summary"
    private const val CRASH_LOG_FILE = "crash_reports.log"
    private const val MAX_LOG_BYTES = 64L * 1024L
    @Volatile private var installed = false

    fun install(appContext: Context) {
        if (installed) return
        installed = true
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val summary = "${throwable.javaClass.simpleName}: ${throwable.message ?: "Unknown error"} (${Build.MODEL}, Android ${Build.VERSION.RELEASE})"
                appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LAST_CRASH, summary)
                    .commit()
                appendCrashLog(appContext, thread, throwable, summary)
            } catch (_: Exception) {
            }
            prev?.uncaughtException(thread, throwable)
        }
    }

    /**
     * Appends a full crash report to app-private storage (filesDir/crash_reports.log).
     * The file never leaves the device and is removed by Android when the app is uninstalled.
     */
    private fun appendCrashLog(context: Context, thread: Thread, throwable: Throwable, summary: String) {
        try {
            val file = File(context.filesDir, CRASH_LOG_FILE)
            if (file.length() > MAX_LOG_BYTES) {
                // Keep only the newest half so the log can never grow unbounded
                val existing = file.readText()
                file.writeText(existing.takeLast((MAX_LOG_BYTES / 2).toInt()))
            }
            val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val version = try {
                val pkg = context.packageManager.getPackageInfo(context.packageName, 0)
                "${pkg.versionName} (${pkg.longVersionCode})"
            } catch (_: Exception) {
                "unknown"
            }
            val report = buildString {
                appendLine("===== CRASH $timestamp =====")
                appendLine("App: Nimo v$version")
                appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
                appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
                appendLine("ABI: ${Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"}")
                appendLine("Thread: ${thread.name}")
                appendLine("Summary: $summary")
                appendLine(Log.getStackTraceString(throwable))
                appendLine()
            }
            file.appendText(report)
        } catch (_: Exception) {
        }
    }

    fun readCrashLog(context: Context): String = try {
        val file = File(context.filesDir, CRASH_LOG_FILE)
        if (file.exists()) file.readText() else ""
    } catch (_: Exception) {
        ""
    }

    fun clearCrashLog(context: Context) {
        try {
            File(context.filesDir, CRASH_LOG_FILE).delete()
        } catch (_: Exception) {
        }
    }

    fun consumeLastCrash(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val msg = prefs.getString(KEY_LAST_CRASH, null)
        if (msg != null) {
            prefs.edit().remove(KEY_LAST_CRASH).apply()
        }
        return msg
    }
}

object TorchController {
    @Volatile private var torchOn = false

    fun isOn(): Boolean = torchOn

    @Synchronized
    fun toggle(context: Context): Boolean {
        return try {
            val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = manager.cameraIdList.firstOrNull { id ->
                manager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            } ?: return false
            torchOn = !torchOn
            manager.setTorchMode(cameraId, torchOn)
            true
        } catch (_: Exception) {
            torchOn = false
            false
        }
    }
}
