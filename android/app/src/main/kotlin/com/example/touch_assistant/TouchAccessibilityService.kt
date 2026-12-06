package com.example.touch_assistant

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.view.accessibility.AccessibilityEvent

class TouchAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        CrashRecovery.install(applicationContext)
        // OS-grade battery optimization: request ZERO accessibility events over Binder
        // so this service sleeps at 0% CPU until the user explicitly taps a shortcut.
        serviceInfo = serviceInfo?.apply {
            eventTypes = 0
            flags = 0
            notificationTimeout = 1000L
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Intentionally does not inspect or store screen content or events.
    }

    override fun onInterrupt() = Unit

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    fun runAction(action: String): Boolean {
        val globalAction = when (action) {
            "back" -> GLOBAL_ACTION_BACK
            "home" -> GLOBAL_ACTION_HOME
            "notifications" -> GLOBAL_ACTION_NOTIFICATIONS
            "quick_settings" -> GLOBAL_ACTION_QUICK_SETTINGS
            "power" -> GLOBAL_ACTION_POWER_DIALOG
            "screenshot" -> if (Build.VERSION.SDK_INT >= 28) GLOBAL_ACTION_TAKE_SCREENSHOT else return false
            "lock" -> if (Build.VERSION.SDK_INT >= 28) GLOBAL_ACTION_LOCK_SCREEN else return false
            "recents" -> GLOBAL_ACTION_RECENTS
            "split_screen" -> if (Build.VERSION.SDK_INT >= 24) GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN else return false
            "all_apps" -> if (Build.VERSION.SDK_INT >= 31) GLOBAL_ACTION_ACCESSIBILITY_ALL_APPS else return false
            "accessibility_menu" -> if (Build.VERSION.SDK_INT >= 31) GLOBAL_ACTION_ACCESSIBILITY_SHORTCUT else return false
            "dismiss_shade" -> if (Build.VERSION.SDK_INT >= 31) GLOBAL_ACTION_DISMISS_NOTIFICATION_SHADE else return false
            else -> return false
        }
        return try { performGlobalAction(globalAction) } catch (_: Exception) { false }
    }

    companion object {
        @Volatile private var instance: TouchAccessibilityService? = null

        fun isConnected(): Boolean = instance != null

        fun perform(action: String): Boolean = instance?.runAction(action) ?: false
    }
}
