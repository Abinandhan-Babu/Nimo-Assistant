package com.example.touch_assistant

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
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
import com.example.touch_assistant.ui.TouchAssistantApp
import com.example.touch_assistant.ui.TouchAssistantExpressiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
    val autoDim: Boolean = false
)

object AssistantRepo {
    private const val PREFS_NAME = "touch_assistant_prefs"
    val defaultRingActions = listOf("torch", "screenshot", "lock", "power", "notifications", "back")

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

    fun hasOverlayPermission(context: Context): Boolean = Settings.canDrawOverlays(context)

    fun isOverlayRunning(): Boolean = FloatingAssistantService.isRunning

    fun openAccessibilitySettings(context: Context) {
        context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
    }

    fun openOverlaySettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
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
        context.startService(Intent(context, FloatingAssistantService::class.java))
        return true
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
            autoDim = prefs.getBoolean("auto_dim", false)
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
