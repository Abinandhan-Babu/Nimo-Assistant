package dev.abinandhan.nimo

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import java.util.concurrent.Executors

/**
 * Minimal, privacy-first usage analytics for Nimo.
 *
 * - Only anonymous events (event name + small props). No personal data, no
 *   screen content, no accessibility events, no hardware identifiers.
 * - A random install id (UUID) instead of anything device-derived.
 * - Events are batched in app-private storage and uploaded to a collector
 *   endpoint the developer owns. The queue is deleted when the app is
 *   uninstalled and never backed up.
 * - Users can switch it off in Settings ("Usage analytics").
 */
object Analytics {
    /**
     * Paste your collector URL here, e.g. a Google Apps Script Web App.
     * See analytics/collector.gs in the repo for a ready-to-deploy collector.
     * Leave blank to keep analytics local-only.
     */
    private const val ENDPOINT = ""

    private const val PREFS = "touch_assistant_prefs"
    const val KEY_ENABLED = "analytics_enabled"
    private const val KEY_CONSENT_ASKED = "analytics_consent_asked"
    private const val KEY_INSTALL_ID = "analytics_install_id"
    private const val KEY_QUEUE = "analytics_queue"
    private const val KEY_LAST_UPLOAD = "analytics_last_upload"
    private const val MAX_QUEUE = 200
    private const val UPLOAD_INTERVAL_MS = 15 * 60 * 1000L

    /** Only these events are ever sent. Keep in sync with the case study event table. */
    private val TRACKED_EVENTS = setOf(
        "app_open",
        "assistant_opened",
        "shortcut_used",
        "shortcut_customized",
        "permission_granted",
        "permission_denied",
        "settings_changed"
    )

    private val executor = Executors.newSingleThreadExecutor()

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_ENABLED, false)

    fun consentAsked(context: Context): Boolean = prefs(context).getBoolean(KEY_CONSENT_ASKED, false)

    /** Stores the user's answer from the first-run consent dialog. */
    fun recordConsent(context: Context, allow: Boolean) {
        prefs(context).edit()
            .putBoolean(KEY_CONSENT_ASKED, true)
            .putBoolean(KEY_ENABLED, allow)
            .apply()
        try {
            firebase(context)?.setAnalyticsCollectionEnabled(allow)
        } catch (_: Exception) {
        }
    }

    private fun firebase(context: Context): FirebaseAnalytics? = try {
        if (FirebaseApp.getApps(context).isNotEmpty()) FirebaseAnalytics.getInstance(context) else null
    } catch (_: Exception) {
        null
    }

    /** Keeps Firebase's own collection flag in sync with the in-app toggle. */
    fun applyConsent(context: Context) {
        try {
            firebase(context)?.setAnalyticsCollectionEnabled(isEnabled(context))
        } catch (_: Exception) {
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        val editor = prefs(context).edit().putBoolean(KEY_ENABLED, enabled)
        if (!enabled) editor.remove(KEY_QUEUE)
        editor.apply()
        try {
            firebase(context)?.setAnalyticsCollectionEnabled(enabled)
        } catch (_: Exception) {
        }
    }

    /** Records one anonymous event. Never blocks the caller. */
    fun track(context: Context, name: String, props: Map<String, Any?> = emptyMap()) {
        if (name !in TRACKED_EVENTS) return
        if (!isEnabled(context)) return
        try {
            val bundle = Bundle().apply {
                props.forEach { (key, value) ->
                    when (value) {
                        is Int -> putInt(key, value)
                        is Long -> putLong(key, value)
                        is Double -> putDouble(key, value)
                        is Boolean -> putBoolean(key, value)
                        else -> putString(key, value?.toString() ?: "")
                    }
                }
            }
            firebase(context)?.logEvent(name, bundle)
        } catch (_: Exception) {
        }
        val appContext = context.applicationContext
        executor.execute {
            try {
                val p = prefs(appContext)
                val queue = JSONArray(p.getString(KEY_QUEUE, "[]"))
                queue.put(
                    JSONObject()
                        .put("name", name)
                        .put("ts", System.currentTimeMillis())
                        .put("props", JSONObject(props))
                )
                val bounded = if (queue.length() > MAX_QUEUE) {
                    JSONArray().also { arr ->
                        for (i in queue.length() - MAX_QUEUE until queue.length()) arr.put(queue.get(i))
                    }
                } else {
                    queue
                }
                p.edit().putString(KEY_QUEUE, bounded.toString()).apply()
                maybeUpload(appContext, p)
            } catch (_: Exception) {
            }
        }
    }

    /** Uploads pending events now (used when the app goes to the background). */
    fun flush(context: Context) {
        if (!isEnabled(context)) return
        val appContext = context.applicationContext
        executor.execute {
            try {
                maybeUpload(appContext, prefs(appContext), force = true)
            } catch (_: Exception) {
            }
        }
    }

    private fun maybeUpload(context: Context, p: SharedPreferences, force: Boolean = false) {
        if (ENDPOINT.isBlank()) return
        val now = System.currentTimeMillis()
        if (!force && now - p.getLong(KEY_LAST_UPLOAD, 0L) < UPLOAD_INTERVAL_MS) return
        val queue = JSONArray(p.getString(KEY_QUEUE, "[]"))
        if (queue.length() == 0) return
        val installId = p.getString(KEY_INSTALL_ID, null) ?: UUID.randomUUID().toString().also {
            p.edit().putString(KEY_INSTALL_ID, it).apply()
        }
        val payload = JSONObject()
            .put("install_id", installId)
            .put("version", AssistantRepo.getAppVersion(context))
            .put("device", Build.MODEL)
            .put("android", Build.VERSION.RELEASE)
            .put("events", queue)
        try {
            val conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 6000
                readTimeout = 6000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("User-Agent", "Nimo-Android")
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
            if (conn.responseCode in 200..299) {
                p.edit().putString(KEY_QUEUE, "[]").putLong(KEY_LAST_UPLOAD, now).apply()
            }
            conn.disconnect()
        } catch (_: Exception) {
            // Keep the queue: retried on the next event or app start.
        }
    }
}
