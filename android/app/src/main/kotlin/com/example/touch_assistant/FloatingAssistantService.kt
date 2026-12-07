package com.example.touch_assistant

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.Shape
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

class FloatingAssistantService : Service() {
    private lateinit var windowManager: WindowManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var bubble: FrameLayout? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelBackdrop: FrameLayout? = null
    private var activeMorphAnimator: ValueAnimator? = null
    private var isPanelDismissing: Boolean = false
    private var logoBitmap: Bitmap? = null
    private var logoBitmapIsDark: Boolean? = null
    private var lastNightMode: Int = Configuration.UI_MODE_NIGHT_UNDEFINED
    private var blackoutView: FrameLayout? = null
    private var screenOffReceiverRegistered = false
    private val screenOffReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                // OS-grade sleep: cancel all pending UI timers/animators & dismiss transient overlays
                mainHandler.removeCallbacksAndMessages(null)
                activeMorphAnimator?.cancel()
                activeMorphAnimator = null
                bubble?.animate()?.cancel()
                if (panelBackdrop != null) removePanel(animated = false)
                if (blackoutView != null) removeBlackoutOverlay()
                // Keep bubble at resting dimmed alpha so it doesn't schedule a timer while screen is off
                if (autoDimEnabled()) bubble?.alpha = dimmedAlpha()
            }
        }
    }
    private val autoDimRunnable = Runnable {
        if (autoDimEnabled()) {
            bubble?.animate()?.alpha(dimmedAlpha())?.setDuration(320L)?.start()
        }
    }

    private data class RadialAction(
        val angleDeg: Double,
        val iconRes: Int,
        val label: String,
        val action: String,
        val customDrawable: Drawable? = null
    )

    /**
     * Material 3 Expressive 8-sided soft scallop / flower shape used
     * consistently across all floating assistant icon containers.
     */
    private class M3Scallop8Shape(
        private val lobeAmplitude: Double = 0.062,
        private val insetPx: Float = 0f
    ) : Shape() {
        private val path = Path()

        override fun onResize(width: Float, height: Float) {
            super.onResize(width, height)
            path.reset()
            val maxRx = (width / 2f - insetPx).coerceAtLeast(1f)
            val maxRy = (height / 2f - insetPx).coerceAtLeast(1f)
            val baseRx = maxRx / (1.0 + lobeAmplitude)
            val baseRy = maxRy / (1.0 + lobeAmplitude)
            val cx = width / 2f
            val cy = height / 2f
            val steps = 160
            for (i in 0..steps) {
                val theta = (2.0 * Math.PI * i) / steps
                val factor = 1.0 + lobeAmplitude * cos(8.0 * theta)
                val x = (cx + baseRx * factor * cos(theta)).toFloat()
                val y = (cy + baseRy * factor * sin(theta)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }

        override fun draw(canvas: Canvas, paint: Paint) {
            canvas.drawPath(path, paint)
        }

        override fun clone(): Shape = M3Scallop8Shape(lobeAmplitude, insetPx)
    }

    companion object {
        const val ACTION_REFRESH_CONFIG = "com.example.touch_assistant.REFRESH_CONFIG"
        const val ACTION_RESET_POSITION = "com.example.touch_assistant.RESET_POSITION"
        @Volatile private var activeInstance: FloatingAssistantService? = null
        val isRunning: Boolean
            get() = activeInstance != null

        fun refreshLive() {
            val svc = activeInstance ?: return
            svc.mainHandler.post { svc.applyBubbleConfig() }
        }

        private const val COLOR_HUB_BG = 0xF2222B34.toInt()
        private const val COLOR_HUB_STROKE = 0x22FFFFFF
        private const val COLOR_RING_BTN_BG = 0xFF4B5662.toInt()
        private const val COLOR_RING_ICON = 0xFFE8F0FE.toInt()
        private const val COLOR_ACCENT_BG = 0xFFD3E3FD.toInt()
        private const val COLOR_ACCENT_ICON = 0xFF1A2634.toInt()
        private const val COLOR_RIPPLE_LIGHT = 0x33FFFFFF
        private const val COLOR_RIPPLE_DARK = 0x331A2634
    }

    private data class ThemePalette(
        val hubBg: Int,
        val hubStroke: Int,
        val ringBtnBg: Int,
        val ringIcon: Int,
        val accentBg: Int,
        val accentIcon: Int,
        val rippleRing: Int
    )

    private fun readPrefs() = getSharedPreferences("touch_assistant_prefs", MODE_PRIVATE)

    private fun withAlpha(color: Int, alpha: Int): Int =
        (color and 0x00FFFFFF) or ((alpha.coerceIn(0, 255)) shl 24)

    private fun currentPalette(): ThemePalette = when (readPrefs().getString("hub_theme", "dark")) {
        "blue" -> ThemePalette(
            hubBg = 0xF20A5CE6.toInt(),
            hubStroke = 0x38FFFFFF,
            ringBtnBg = 0x33FFFFFF,
            ringIcon = 0xFFFFFFFF.toInt(),
            accentBg = 0xFFFFFFFF.toInt(),
            accentIcon = 0xFF0A5CE6.toInt(),
            rippleRing = 0x44FFFFFF
        )
        "light" -> ThemePalette(
            hubBg = 0xF5EEF2F8.toInt(),
            hubStroke = 0x1F000000,
            ringBtnBg = 0xFFDCE4F0.toInt(),
            ringIcon = 0xFF1A2634.toInt(),
            accentBg = 0xFF0A74FF.toInt(),
            accentIcon = 0xFFFFFFFF.toInt(),
            rippleRing = 0x22000000
        )
        else -> if (isSystemDarkMode() && Build.VERSION.SDK_INT >= 31) {
            // Matches M3 Dynamic Color sheet visual (surfaceContainerLow + primary/onPrimary)
            ThemePalette(
                hubBg = withAlpha(getColor(android.R.color.system_neutral1_900), 0xF5),
                hubStroke = 0x28FFFFFF,
                ringBtnBg = getColor(android.R.color.system_neutral1_800),
                ringIcon = 0xFFE8EAED.toInt(),
                accentBg = getColor(android.R.color.system_accent1_200),
                accentIcon = getColor(android.R.color.system_accent1_900),
                rippleRing = COLOR_RIPPLE_LIGHT
            )
        } else {
            // Matches app's #101929 deep-navy floating sheet visual
            ThemePalette(
                hubBg = 0xF5101929.toInt(),
                hubStroke = 0x24FFFFFF,
                ringBtnBg = 0x24FFFFFF,
                ringIcon = 0xFFFFFFFF.toInt(),
                accentBg = 0xFFFFFFFF.toInt(),
                accentIcon = 0xFF1D36A8.toInt(),
                rippleRing = COLOR_RIPPLE_LIGHT
            )
        }
    }

    private fun bubbleSizeDp(): Int = when (readPrefs().getString("bubble_size", "medium")) {
        "small" -> 44
        "large" -> 74
        else -> 58
    }

    private fun bubbleIconSizeDp(): Int = when (readPrefs().getString("bubble_size", "medium")) {
        "small" -> 19
        "large" -> 34
        else -> 26
    }

    private fun baseAlpha(): Float =
        readPrefs().getFloat("idle_opacity", 0.92f).coerceIn(0.40f, 1.0f)

    private fun autoDimEnabled(): Boolean = readPrefs().getBoolean("auto_dim", false)

    private fun dimmedAlpha(): Float = (baseAlpha() * 0.32f).coerceAtLeast(0.18f)

    private fun hapticsEnabled(): Boolean = readPrefs().getBoolean("haptics_enabled", true)

    private fun snapToEdgeEnabled(): Boolean = readPrefs().getBoolean("snap_to_edge", true)

    private fun triggerHaptic(heavy: Boolean = false) {
        if (!hapticsEnabled()) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= 31) {
                (getSystemService(VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= 29) {
                val effect = if (heavy) VibrationEffect.EFFECT_HEAVY_CLICK else VibrationEffect.EFFECT_CLICK
                vibrator.vibrate(VibrationEffect.createPredefined(effect))
            } else if (Build.VERSION.SDK_INT >= 26) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(if (heavy) 35L else 18L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (heavy) 35L else 18L)
            }
        } catch (_: Exception) {
        }
    }

    private fun scheduleAutoDim() {
        mainHandler.removeCallbacks(autoDimRunnable)
        if (autoDimEnabled()) {
            mainHandler.postDelayed(autoDimRunnable, 2000L)
        }
    }

    private fun snapBubbleToEdge(animated: Boolean) {
        val view = bubble ?: return
        val params = bubbleParams ?: return
        val screenW = resources.displayMetrics.widthPixels
        val margin = dp(14)
        val maxX = (screenW - params.width - margin).coerceAtLeast(margin)
        val targetX = if (params.x + params.width / 2 < screenW / 2) margin else maxX
        if (!animated || params.x == targetX) {
            params.x = targetX
            try { windowManager.updateViewLayout(view, params) } catch (_: Exception) {}
            return
        }
        ValueAnimator.ofInt(params.x, targetX).apply {
            duration = 260L
            interpolator = OvershootInterpolator(1.1f)
            addUpdateListener { anim ->
                params.x = (anim.animatedValue as Int).coerceAtLeast(0)
                try { windowManager.updateViewLayout(view, params) } catch (_: Exception) {}
            }
            start()
        }
    }

    override fun onCreate() {
        super.onCreate()
        activeInstance = this
        CrashRecovery.install(applicationContext)
        lastNightMode = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        try {
            registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
            screenOffReceiverRegistered = true
        } catch (_: Exception) {
        }
        showBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_REFRESH_CONFIG -> applyBubbleConfig()
            ACTION_RESET_POSITION -> {
                removePanel(animated = false)
                bubbleParams?.let { bp ->
                    bp.x = dp(14)
                    bp.y = dp(240)
                    bubble?.let { bView ->
                        bView.visibility = View.VISIBLE
                        bView.alpha = baseAlpha()
                        try { windowManager.updateViewLayout(bView, bp) } catch (_: Exception) {}
                    }
                }
            }
        }
        return START_STICKY
    }

    private fun showUserToast(message: String) {
        mainHandler.post {
            try {
                Toast.makeText(applicationContext, message, Toast.LENGTH_SHORT).show()
            } catch (_: Exception) {
            }
        }
    }

    private fun clampBubbleToScreen() {
        val view = bubble ?: return
        val params = bubbleParams ?: return
        val maxX = (resources.displayMetrics.widthPixels - params.width).coerceAtLeast(0)
        val maxY = (resources.displayMetrics.heightPixels - params.height - dp(24)).coerceAtLeast(dp(24))
        params.x = params.x.coerceIn(0, maxX)
        params.y = params.y.coerceIn(dp(24), maxY)
        try { windowManager.updateViewLayout(view, params) } catch (_: Exception) {}
    }

    private fun isSystemDarkMode(): Boolean = when (readPrefs().getString("theme_mode", "system")) {
        "light" -> false
        "dark" -> true
        else -> (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val nightNow = newConfig.uiMode and Configuration.UI_MODE_NIGHT_MASK
        if (nightNow != lastNightMode) {
            lastNightMode = nightNow
            logoBitmap?.recycle()
            logoBitmap = null
            logoBitmapIsDark = null
        }
        // Prevent bubble from getting stuck off-screen after rotation or foldable resize
        if (panelBackdrop != null) removePanel(animated = false)
        clampBubbleToScreen()
        // Always redraw the floating rounded-square assistant on Light/Dark or Material You change
        bubble?.invalidate()
        bubble?.getChildAt(0)?.invalidate()
    }

    private fun getLogoBitmap(): Bitmap? {
        val dark = isSystemDarkMode()
        if (logoBitmap == null || logoBitmap?.isRecycled == true || logoBitmapIsDark != dark) {
            logoBitmap?.recycle()
            val resId = if (dark) R.drawable.ic_launcher_dark else R.drawable.ic_launcher_light
            logoBitmapIsDark = dark
            logoBitmap = try {
                // Decode downsampled to ~256px (16x less RAM & GPU texture bandwidth than 1024px)
                val targetPx = dp(84).coerceIn(128, 256)
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeResource(resources, resId, bounds)
                var sample = 1
                val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
                while (maxDim / (sample * 2) >= targetPx) sample *= 2
                val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                val decoded = BitmapFactory.decodeResource(resources, resId, opts)
                if (decoded != null && (decoded.width > targetPx || decoded.height > targetPx)) {
                    val scaled = Bitmap.createScaledBitmap(decoded, targetPx, targetPx, true)
                    if (scaled !== decoded) decoded.recycle()
                    scaled
                } else {
                    decoded
                }
            } catch (_: Exception) {
                null
            }
        }
        return logoBitmap
    }

    private fun dynamicDarkBgTop(): Int = if (Build.VERSION.SDK_INT >= 31) {
        getColor(android.R.color.system_neutral1_800)
    } else 0xFF2B2D35.toInt()

    private fun dynamicDarkBgBottom(): Int = if (Build.VERSION.SDK_INT >= 31) {
        getColor(android.R.color.system_neutral1_1000)
    } else 0xFF0A0B0E.toInt()

    private fun dynamicDarkAccent(): Int = if (Build.VERSION.SDK_INT >= 31) {
        getColor(android.R.color.system_accent1_200)
    } else 0xFFA8C7FA.toInt()

    private fun drawDynamicDarkLogo(canvas: Canvas, rect: RectF, alpha: Int = 255) {
        val cx = rect.centerX()
        val cy = rect.centerY()
        val minDim = minOf(rect.width(), rect.height())
        val accent = dynamicDarkAccent()

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, rect.top, 0f, rect.bottom,
                dynamicDarkBgTop(), dynamicDarkBgBottom(),
                Shader.TileMode.CLAMP
            )
            this.alpha = alpha
        }
        canvas.drawRect(rect, bgPaint)

        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = minDim * 0.055f
            color = accent
            this.alpha = (alpha * 0.48f).roundToInt()
        }
        canvas.drawCircle(cx, cy, minDim * 0.165f, innerPaint)

        val outerR = minDim * 0.295f
        val arcRect = RectF(cx - outerR, cy - outerR, cx + outerR, cy + outerR)
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = minDim * 0.115f
            strokeCap = Paint.Cap.ROUND
            color = accent
            this.alpha = (alpha * 0.26f).roundToInt()
        }
        canvas.drawArc(arcRect, 90f, 292f, false, glowPaint)

        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = minDim * 0.068f
            strokeCap = Paint.Cap.ROUND
            color = accent
            this.alpha = alpha
        }
        canvas.drawArc(arcRect, 90f, 292f, false, arcPaint)
    }

    /**
     * Draws the app logo clipped cleanly to a rounded square for the floating assistant.
     * In Dark Mode, uses Material 3 Dynamic Color (Material You) on Android 12+.
     */
    private inner class ScallopLogoView : View(this@FloatingAssistantService) {
        private val clipPath = Path()
        private val strokePath = Path()
        private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.TRANSPARENT
        }
        private val dstRect = RectF()
        private val strokeRect = RectF()

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            val wf = w.toFloat()
            val hf = h.toFloat()
            val radius = minOf(wf, hf) * 0.28f
            val inset = strokePaint.strokeWidth / 2f
            dstRect.set(0f, 0f, wf, hf)
            strokeRect.set(inset, inset, wf - inset, hf - inset)
            clipPath.reset()
            clipPath.addRoundRect(dstRect, radius, radius, Path.Direction.CW)
            strokePath.reset()
            strokePath.addRoundRect(strokeRect, (radius - inset).coerceAtLeast(0f), (radius - inset).coerceAtLeast(0f), Path.Direction.CW)
        }

        override fun onDraw(canvas: Canvas) {
            val save = canvas.save()
            canvas.clipPath(clipPath)
            if (isSystemDarkMode()) {
                drawDynamicDarkLogo(canvas, dstRect, 255)
            } else {
                val bmp = getLogoBitmap()
                if (bmp != null) canvas.drawBitmap(bmp, null, dstRect, bitmapPaint)
            }
            canvas.restoreToCount(save)
            canvas.drawPath(strokePath, strokePaint)
        }
    }

    /**
     * M3 Expressive morphing container that smoothly interpolates its own
     * contour from the 8-sided Scallop bubble (morph = 0f) into the circular
     * radial menu hub (morph = 1f), while crossfading the logo into the hub fill.
     */
    private inner class MorphingHubView(
        private val palette: ThemePalette
    ) : FrameLayout(this@FloatingAssistantService) {
        private val contourPath = Path()
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat()
            color = palette.hubStroke
        }
        private val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        private val argb = ArgbEvaluator()
        private val dstRect = RectF()
        private val startLogoColor = if (isSystemDarkMode()) dynamicDarkBgTop() else 0xFF4DA8FF.toInt()

        var morphProgress: Float = 0f
            set(value) {
                field = value.coerceIn(0f, 1.15f)
                rebuildContour()
                invalidate()
            }

        init {
            setWillNotDraw(false)
        }

        private fun rebuildContour() {
            if (width <= 0 || height <= 0) return
            val t = morphProgress.coerceIn(0f, 1f)
            val wf = width.toFloat()
            val hf = height.toFloat()
            val inset = dp(1) / 2f
            val rect = RectF(inset, inset, wf - inset, hf - inset)
            // Morph smoothly from rounded square (28% radius) -> full circle (50% radius)
            val cornerRatio = 0.28f + (0.50f - 0.28f) * t
            val radius = minOf(rect.width(), rect.height()) * cornerRatio
            contourPath.reset()
            contourPath.addRoundRect(rect, radius, radius, Path.Direction.CW)
            dstRect.set(0f, 0f, wf, hf)
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
            super.onSizeChanged(w, h, oldw, oldh)
            rebuildContour()
        }

        override fun onDraw(canvas: Canvas) {
            val t = morphProgress.coerceIn(0f, 1f)
            fillPaint.color = argb.evaluate(t, startLogoColor, palette.hubBg) as Int
            canvas.drawPath(contourPath, fillPaint)

            // Crossfade logo out during the first 40% of the morph
            val logoAlpha = (1f - (t / 0.42f)).coerceIn(0f, 1f)
            if (logoAlpha > 0.01f) {
                val alphaInt = (logoAlpha * 255).roundToInt()
                val save = canvas.save()
                canvas.clipPath(contourPath)
                if (isSystemDarkMode()) {
                    drawDynamicDarkLogo(canvas, dstRect, alphaInt)
                } else {
                    val bmp = getLogoBitmap()
                    if (bmp != null) {
                        logoPaint.alpha = alphaInt
                        canvas.drawBitmap(bmp, null, dstRect, logoPaint)
                    }
                }
                canvas.restoreToCount(save)
            }
            canvas.drawPath(contourPath, strokePaint)
        }
    }

    private fun buildScallopPath(
        path: Path,
        width: Float,
        height: Float,
        lobeAmplitude: Double,
        insetPx: Float
    ) {
        path.reset()
        val maxRx = (width / 2f - insetPx).coerceAtLeast(1f)
        val maxRy = (height / 2f - insetPx).coerceAtLeast(1f)
        val baseRx = maxRx / (1.0 + lobeAmplitude)
        val baseRy = maxRy / (1.0 + lobeAmplitude)
        val cx = width / 2f
        val cy = height / 2f
        val steps = 128
        for (i in 0..steps) {
            val theta = (2.0 * Math.PI * i) / steps
            val factor = 1.0 + lobeAmplitude * cos(8.0 * theta)
            val x = (cx + baseRx * factor * cos(theta)).toFloat()
            val y = (cy + baseRy * factor * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
    }

    private fun applyBubbleConfig() {
        val view = bubble ?: return
        val params = bubbleParams ?: return
        val sizePx = dp(bubbleSizeDp())
        params.width = sizePx
        params.height = sizePx
        view.animate().cancel()
        view.alpha = baseAlpha()
        view.requestLayout()
        view.invalidate()
        view.getChildAt(0)?.invalidate()
        try {
            windowManager.updateViewLayout(view, params)
        } catch (_: Exception) {
        }
        if (snapToEdgeEnabled()) {
            snapBubbleToEdge(animated = true)
        }
        scheduleAutoDim()
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE

    private fun overlayParams(width: Int, height: Int): WindowManager.LayoutParams =
        WindowManager.LayoutParams(
            width,
            height,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).roundToInt()

    private fun showBubble() {
        if (bubble != null) return
        val size = dp(bubbleSizeDp())
        val logoView = ScallopLogoView()
        val container = FrameLayout(this).apply {
            alpha = baseAlpha()
            elevation = dp(10).toFloat()
            contentDescription = "Open Touch Assistant"
            addView(
                logoView,
                FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
                )
            )
        }
        val params = overlayParams(size, size).apply { x = dp(14); y = dp(240) }
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        container.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    mainHandler.removeCallbacks(autoDimRunnable)
                    v.animate().cancel()
                    v.animate().alpha(1f).setDuration(110L).start()
                    downX = event.rawX
                    downY = event.rawY
                    startX = params.x
                    startY = params.y
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (abs(dx) + abs(dy) > dp(5)) moved = true
                    val maxX = (resources.displayMetrics.widthPixels - params.width).coerceAtLeast(0)
                    val maxY = (resources.displayMetrics.heightPixels - params.height - dp(24)).coerceAtLeast(dp(24))
                    params.x = (startX - dx).coerceIn(0, maxX)
                    params.y = (startY + dy).coerceIn(dp(24), maxY)
                    windowManager.updateViewLayout(container, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    v.animate().alpha(baseAlpha()).setDuration(180L).start()
                    if (!moved) {
                        triggerHaptic(heavy = false)
                        togglePanel()
                    } else if (snapToEdgeEnabled()) {
                        snapBubbleToEdge(animated = true)
                    }
                    scheduleAutoDim()
                    true
                }
                else -> true
            }
        }
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            showUserToast("Display over other apps permission is required for Nimo.")
            stopSelf()
            return
        }
        bubble = container
        bubbleParams = params
        try {
            windowManager.addView(container, params)
            scheduleAutoDim()
        } catch (_: Exception) {
            bubble = null
            bubbleParams = null
            showUserToast("Unable to show floating assistant on this screen.")
            stopSelf()
        }
    }

    private fun togglePanel() {
        if (panelBackdrop != null) {
            removePanel(animated = true)
            return
        }
        isPanelDismissing = false
        mainHandler.removeCallbacks(autoDimRunnable)
        bubble?.visibility = View.INVISIBLE
        Analytics.track(this, "ring_opened")

        val palette = currentPalette()
        val hubSize = dp(260)
        val centerSize = dp(66)
        val ringBtnSize = dp(60)
        val ringRadiusPx = dp(86).toDouble()
        val hubHalf = hubSize / 2.0

        val screenW = resources.displayMetrics.widthPixels.toFloat()
        val screenH = resources.displayMetrics.heightPixels.toFloat()
        val bParams = bubbleParams
        val bubbleW = (bParams?.width ?: dp(bubbleSizeDp())).toFloat()
        val bubbleH = (bParams?.height ?: dp(bubbleSizeDp())).toFloat()
        // Gravity is TOP | END so bubble center X = screenW - x - width/2
        val bubbleCenterX = screenW - (bParams?.x ?: dp(14)).toFloat() - bubbleW / 2f
        val bubbleCenterY = (bParams?.y ?: dp(240)).toFloat() + bubbleH / 2f
        val startTx = bubbleCenterX - screenW / 2f
        val startTy = bubbleCenterY - screenH / 2f
        // Open IN PLACE right where the user tapped (clamped safely inside screen edges)
        val edgeMarginX = dp(12).toFloat()
        val edgeMarginY = dp(36).toFloat()
        val minCenterX = hubSize / 2f + edgeMarginX
        val maxCenterX = (screenW - hubSize / 2f - edgeMarginX).coerceAtLeast(minCenterX)
        val minCenterY = hubSize / 2f + edgeMarginY
        val maxCenterY = (screenH - hubSize / 2f - edgeMarginY).coerceAtLeast(minCenterY)
        val endTx = bubbleCenterX.coerceIn(minCenterX, maxCenterX) - screenW / 2f
        val endTy = bubbleCenterY.coerceIn(minCenterY, maxCenterY) - screenH / 2f
        val startScale = (bubbleW / hubSize.toFloat()).coerceIn(0.16f, 0.45f)

        val hub = MorphingHubView(palette).apply {
            elevation = dp(18).toFloat()
            isClickable = true
            translationX = startTx
            translationY = startTy
            scaleX = startScale
            scaleY = startScale
            morphProgress = 0f
        }

        val childViews = mutableListOf<View>()

        // Center M3 scallop: Home
        val centerBtn = createIconButton(
            iconRes = R.drawable.ic_ta_home,
            iconSizePx = dp(28),
            bgDrawable = rippleSquircle(palette.accentBg, COLOR_RIPPLE_DARK),
            iconTint = palette.accentIcon,
            description = "Home"
        ) {
            triggerHaptic(heavy = false)
            removePanel(animated = true)
            if (!TouchAccessibilityService.perform("home")) {
                showUserToast("Accessibility service disconnected. Re-enable Nimo in Settings.")
            }
        }.apply {
            alpha = 0f
            scaleX = 0.5f
            scaleY = 0.5f
        }
        hub.addView(
            centerBtn,
            FrameLayout.LayoutParams(centerSize, centerSize, Gravity.CENTER)
        )
        childViews.add(centerBtn)

        // 6 outer M3 scallop buttons evenly spaced every 60 degrees (reads custom config from prefs)
        val prefs = getSharedPreferences("touch_assistant_prefs", MODE_PRIVATE)
        val savedIds = prefs.getString("ring_actions", null)
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?.take(6)
            .orEmpty()
        val activeIds = if (savedIds.isNotEmpty()) savedIds else listOf(
            "lock", "back", "recents", "screenshot", "torch", "power"
        )
        val stepDeg = 360.0 / activeIds.size
        val actions = activeIds.mapIndexed { idx, id ->
            val angle = -120.0 + idx * stepDeg
            if (id.startsWith("app:")) {
                val pkg = id.removePrefix("app:")
                val label = AssistantRepo.getAppLabel(this, pkg)
                val drawable = AssistantRepo.getAppIcon(this, pkg)
                RadialAction(angle, R.drawable.ic_ta_all_apps, label, id, customDrawable = drawable)
            } else {
                when (id) {
                    "lock" -> RadialAction(angle, R.drawable.ic_ta_lock, "Lock", "lock")
                    "back" -> RadialAction(angle, R.drawable.ic_ta_back, "Back", "back")
                    "recents" -> RadialAction(angle, R.drawable.ic_ta_recents, "Recent", "recents")
                    "screenshot" -> RadialAction(angle, R.drawable.ic_ta_screenshot, "Screenshot", "screenshot")
                    "screen_off" -> RadialAction(angle, R.drawable.ic_ta_screen_off, "Blackout", "screen_off")
                    "torch" -> RadialAction(angle, R.drawable.ic_ta_flashlight, "Flashlight", "torch")
                    "power" -> RadialAction(angle, R.drawable.ic_ta_power, "Power Menu", "power")
                    "auto_brightness" -> RadialAction(angle, R.drawable.ic_ta_auto_brightness, "Auto Brightness", "auto_brightness")
                    "auto_rotate" -> RadialAction(angle, R.drawable.ic_ta_auto_rotate, "Auto Rotate", "auto_rotate")
                    "volume_up" -> RadialAction(angle, R.drawable.ic_ta_volume_up, "Volume +", "volume_up")
                    "volume_down" -> RadialAction(angle, R.drawable.ic_ta_volume_down, "Volume -", "volume_down")
                    "volume_mute" -> RadialAction(angle, R.drawable.ic_ta_volume_mute, "Mute Volume", "volume_mute")
                    else -> RadialAction(angle, R.drawable.ic_ta_back, "Back", "back")
                }
            }
        }

        actions.forEach { item ->
            val isTorchActive = item.action == "torch" && TorchController.isOn()
            val isAutoBrightnessActive = item.action == "auto_brightness" && isAutoBrightnessEnabled()
            val isAutoRotateActive = item.action == "auto_rotate" && isAutoRotateEnabled()
            val isActiveState = isTorchActive || isAutoBrightnessActive || isAutoRotateActive
            val bgColor = if (isActiveState) palette.accentBg else palette.ringBtnBg
            val tintColor = if (isActiveState) palette.accentIcon else palette.ringIcon
            val rippleColor = if (isActiveState) COLOR_RIPPLE_DARK else palette.rippleRing

            lateinit var iconView: ImageView
            val btn = FrameLayout(this).apply {
                background = rippleSquircle(bgColor, rippleColor)
                contentDescription = item.label
                isClickable = true
                isFocusable = true
                iconView = ImageView(this@FloatingAssistantService).apply {
                    if (item.customDrawable != null) {
                        setImageDrawable(item.customDrawable)
                        imageTintList = null
                    } else {
                        setImageResource(item.iconRes)
                        imageTintList = ColorStateList.valueOf(tintColor)
                    }
                    scaleType = ImageView.ScaleType.FIT_CENTER
                }
                val iconDim = if (item.customDrawable != null) dp(30) else dp(26)
                addView(iconView, FrameLayout.LayoutParams(iconDim, iconDim, Gravity.CENTER))
                attachSpringPress(this)
                setOnClickListener {
                    triggerHaptic(heavy = false)
                    Analytics.track(
                        this@FloatingAssistantService,
                        "action_used",
                        mapOf("action" to if (item.action.startsWith("app:")) "custom_app" else item.action)
                    )
                    when {
                        item.action.startsWith("app:") -> {
                            val pkg = item.action.removePrefix("app:")
                            removePanel(animated = true)
                            try {
                                val launch = packageManager.getLaunchIntentForPackage(pkg)?.apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                if (launch != null) {
                                    startActivity(launch)
                                } else {
                                    showUserToast("That app is no longer installed.")
                                }
                            } catch (_: Exception) {
                                showUserToast("Couldn't open that app.")
                            }
                        }
                        item.action == "torch" -> {
                            val ok = TorchController.toggle(this@FloatingAssistantService)
                            if (!ok) {
                                showUserToast("Flashlight is unavailable right now.")
                            } else {
                                val nowOn = TorchController.isOn()
                                background = rippleSquircle(
                                    if (nowOn) palette.accentBg else palette.ringBtnBg,
                                    if (nowOn) COLOR_RIPPLE_DARK else palette.rippleRing
                                )
                                iconView.imageTintList = ColorStateList.valueOf(
                                    if (nowOn) palette.accentIcon else palette.ringIcon
                                )
                            }
                        }
                        item.action == "auto_brightness" -> {
                            if (ensureWriteSettings()) {
                                val next = !isAutoBrightnessEnabled()
                                Settings.System.putInt(
                                    contentResolver,
                                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                                    if (next) Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
                                    else Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
                                )
                                background = rippleSquircle(
                                    if (next) palette.accentBg else palette.ringBtnBg,
                                    if (next) COLOR_RIPPLE_DARK else palette.rippleRing
                                )
                                iconView.imageTintList = ColorStateList.valueOf(
                                    if (next) palette.accentIcon else palette.ringIcon
                                )
                            }
                        }
                        item.action == "auto_rotate" -> {
                            if (ensureWriteSettings()) {
                                val next = !isAutoRotateEnabled()
                                Settings.System.putInt(
                                    contentResolver,
                                    Settings.System.ACCELEROMETER_ROTATION,
                                    if (next) 1 else 0
                                )
                                background = rippleSquircle(
                                    if (next) palette.accentBg else palette.ringBtnBg,
                                    if (next) COLOR_RIPPLE_DARK else palette.rippleRing
                                )
                                iconView.imageTintList = ColorStateList.valueOf(
                                    if (next) palette.accentIcon else palette.ringIcon
                                )
                            }
                        }
                        item.action == "volume_up" -> {
                            val am = getSystemService(AUDIO_SERVICE) as? AudioManager
                            am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
                        }
                        item.action == "volume_down" -> {
                            val am = getSystemService(AUDIO_SERVICE) as? AudioManager
                            am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
                        }
                        item.action == "volume_mute" -> {
                            val am = getSystemService(AUDIO_SERVICE) as? AudioManager
                            am?.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_TOGGLE_MUTE, AudioManager.FLAG_SHOW_UI)
                        }
                        item.action == "screenshot" -> {
                            removePanel(animated = false)
                            mainHandler.postDelayed({
                                if (!TouchAccessibilityService.perform("screenshot")) {
                                    showUserToast("Screenshot unavailable or Accessibility disconnected.")
                                }
                            }, 160L)
                        }
                        item.action == "screen_off" -> {
                            removePanel(animated = false)
                            mainHandler.postDelayed({ showBlackoutOverlay() }, 160L)
                        }
                        else -> {
                            removePanel(animated = true)
                            if (!TouchAccessibilityService.perform(item.action)) {
                                showUserToast("Accessibility service disconnected. Re-enable Nimo in Settings.")
                            }
                        }
                    }
                }
            }

            val rad = Math.toRadians(item.angleDeg)
            val cx = hubHalf + ringRadiusPx * cos(rad)
            val cy = hubHalf + ringRadiusPx * sin(rad)
            val lp = FrameLayout.LayoutParams(ringBtnSize, ringBtnSize).apply {
                leftMargin = (cx - ringBtnSize / 2.0).roundToInt()
                topMargin = (cy - ringBtnSize / 2.0).roundToInt()
            }
            btn.scaleX = 0.45f
            btn.scaleY = 0.45f
            btn.alpha = 0f
            hub.addView(btn, lp)
            childViews.add(btn)
        }

        val metricsArray = floatArrayOf(startTx, startTy, endTx, endTy, startScale)

        // Allow dragging the expanded radial menu anywhere on screen!
        var hubDownRawX = 0f
        var hubDownRawY = 0f
        var hubStartDragTx = 0f
        var hubStartDragTy = 0f
        val maxDragTx = (screenW / 2f - hubSize / 2f - edgeMarginX).coerceAtLeast(0f)
        val maxDragTy = (screenH / 2f - hubSize / 2f - edgeMarginY).coerceAtLeast(0f)
        hub.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    hubDownRawX = event.rawX
                    hubDownRawY = event.rawY
                    hubStartDragTx = v.translationX
                    hubStartDragTy = v.translationY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val newTx = (hubStartDragTx + (event.rawX - hubDownRawX)).coerceIn(-maxDragTx, maxDragTx)
                    val newTy = (hubStartDragTy + (event.rawY - hubDownRawY)).coerceIn(-maxDragTy, maxDragTy)
                    v.translationX = newTx
                    v.translationY = newTy
                    // Keep bubble & collapse target synced with the moved expanded hub
                    metricsArray[2] = newTx
                    metricsArray[3] = newTy
                    bubbleParams?.let { bp ->
                        val newCenterX = screenW / 2f + newTx
                        val newCenterY = screenH / 2f + newTy
                        val maxBx = (screenW.toInt() - bp.width).coerceAtLeast(0)
                        val maxBy = (screenH.toInt() - bp.height - dp(24)).coerceAtLeast(dp(24))
                        bp.x = (screenW - newCenterX - bp.width / 2f).roundToInt().coerceIn(0, maxBx)
                        bp.y = (newCenterY - bp.height / 2f).roundToInt().coerceIn(dp(24), maxBy)
                        bubble?.let { bView ->
                            try { windowManager.updateViewLayout(bView, bp) } catch (_: Exception) {}
                        }
                        val updatedBubbleCenterX = screenW - bp.x.toFloat() - bp.width / 2f
                        val updatedBubbleCenterY = bp.y.toFloat() + bp.height / 2f
                        metricsArray[0] = updatedBubbleCenterX - screenW / 2f
                        metricsArray[1] = updatedBubbleCenterY - screenH / 2f
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }

        val backdrop = FrameLayout(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            isClickable = true
            setOnClickListener { removePanel(animated = true) }
            addView(hub, FrameLayout.LayoutParams(hubSize, hubSize, Gravity.CENTER))
            tag = Triple(hub, childViews, metricsArray)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.CENTER }

        panelBackdrop = backdrop
        try {
            windowManager.addView(backdrop, params)
        } catch (_: Exception) {
            panelBackdrop = null
            bubble?.visibility = View.VISIBLE
            showUserToast("Couldn't open menu. Try repairing Nimo in Settings.")
            return
        }

        // M3 Expressive fluid morph: Scallop bubble -> Circular radial menu
        activeMorphAnimator?.cancel()
        activeMorphAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 380L
            interpolator = OvershootInterpolator(1.08f)
            addUpdateListener { anim ->
                val raw = anim.animatedValue as Float
                val t = raw.coerceIn(0f, 1f)
                hub.morphProgress = raw
                hub.translationX = startTx + (endTx - startTx) * raw
                hub.translationY = startTy + (endTy - startTy) * raw
                val s = startScale + (1f - startScale) * raw
                hub.scaleX = s
                hub.scaleY = s
                backdrop.setBackgroundColor(Color.argb((64 * t).roundToInt(), 0, 0, 0))

                // Reveal center & ring buttons smoothly during the second half of the morph
                val contentT = ((raw - 0.30f) / 0.70f).coerceIn(0f, 1.12f)
                val contentAlpha = contentT.coerceIn(0f, 1f)
                val contentScale = 0.48f + 0.52f * contentT
                childViews.forEach { child ->
                    child.alpha = contentAlpha
                    child.scaleX = contentScale
                    child.scaleY = contentScale
                }
            }
            start()
        }
    }

    private fun isAutoBrightnessEnabled(): Boolean = try {
        Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, 0) ==
            Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC
    } catch (_: Exception) {
        false
    }

    private fun isAutoRotateEnabled(): Boolean = try {
        Settings.System.getInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0) == 1
    } catch (_: Exception) {
        false
    }

    private fun ensureWriteSettings(): Boolean {
        if (Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(this)) return true
        removePanel(animated = false)
        showUserToast("Allow 'Modify system settings' for Nimo to use this shortcut.")
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:$packageName")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (_: Exception) {
        }
        return false
    }

    private fun createIconButton(
        iconRes: Int,
        iconSizePx: Int,
        bgDrawable: Drawable,
        iconTint: Int,
        description: String,
        onClick: (View) -> Unit
    ): FrameLayout = FrameLayout(this).apply {
        background = bgDrawable
        contentDescription = description
        isClickable = true
        isFocusable = true
        val icon = ImageView(this@FloatingAssistantService).apply {
            setImageResource(iconRes)
            imageTintList = ColorStateList.valueOf(iconTint)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        addView(icon, FrameLayout.LayoutParams(iconSizePx, iconSizePx, Gravity.CENTER))
        attachSpringPress(this)
        setOnClickListener(onClick)
    }

    private fun attachSpringPress(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    v.animate().cancel()
                    v.animate().scaleX(0.90f).scaleY(0.90f).setDuration(90L).start()
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().cancel()
                    v.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(220L)
                        .setInterpolator(OvershootInterpolator(1.6f))
                        .start()
                }
            }
            false
        }
    }

    private fun circleDrawable(color: Int, strokeColor: Int = 0, strokeWidth: Int = 0): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
            if (strokeWidth > 0) setStroke(strokeWidth, strokeColor)
        }

    private fun squircleDrawable(
        fillColor: Int,
        strokeColor: Int = 0,
        strokeWidthPx: Float = 0f
    ): Drawable {
        val fill = ShapeDrawable(M3Scallop8Shape()).apply {
            paint.color = fillColor
            paint.style = Paint.Style.FILL
            paint.isAntiAlias = true
        }
        if (strokeWidthPx <= 0f) return fill
        val stroke = ShapeDrawable(M3Scallop8Shape(insetPx = strokeWidthPx / 2f)).apply {
            paint.color = strokeColor
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = strokeWidthPx
            paint.isAntiAlias = true
        }
        return LayerDrawable(arrayOf(fill, stroke))
    }

    private fun rippleSquircle(fillColor: Int, rippleColor: Int): RippleDrawable {
        val content = squircleDrawable(fillColor)
        val mask = squircleDrawable(Color.WHITE)
        return RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask)
    }

    @Suppress("UNCHECKED_CAST")
    private fun removePanel(animated: Boolean = false) {
        val backdrop = panelBackdrop ?: return
        if (!animated) {
            activeMorphAnimator?.cancel()
            activeMorphAnimator = null
            isPanelDismissing = false
            mainHandler.removeCallbacksAndMessages(null)
            backdrop.animate().cancel()
            try {
                windowManager.removeViewImmediate(backdrop)
            } catch (_: Exception) {
                try { windowManager.removeView(backdrop) } catch (_: Exception) {}
            }
            panelBackdrop = null
            bubble?.visibility = View.VISIBLE
            scheduleAutoDim()
            return
        }

        if (isPanelDismissing) return
        isPanelDismissing = true
        val payload = backdrop.tag as? Triple<MorphingHubView, List<View>, FloatArray>
        if (payload == null) {
            removePanel(animated = false)
            return
        }
        val (hub, childViews, metrics) = payload
        val startTx = metrics[0]
        val startTy = metrics[1]
        val endTx = metrics[2]
        val endTy = metrics[3]
        val startScale = metrics[4]

        activeMorphAnimator?.cancel()
        activeMorphAnimator = ValueAnimator.ofFloat(hub.morphProgress.coerceIn(0f, 1f), 0f).apply {
            duration = 250L
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val t = (anim.animatedValue as Float).coerceIn(0f, 1f)
                hub.morphProgress = t
                hub.translationX = startTx + (endTx - startTx) * t
                hub.translationY = startTy + (endTy - startTy) * t
                val s = startScale + (1f - startScale) * t
                hub.scaleX = s
                hub.scaleY = s
                backdrop.setBackgroundColor(Color.argb((64 * t).roundToInt(), 0, 0, 0))

                val contentT = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
                val contentScale = 0.48f + 0.52f * contentT
                childViews.forEach { child ->
                    child.alpha = contentT
                    child.scaleX = contentScale
                    child.scaleY = contentScale
                }
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (panelBackdrop === backdrop) {
                        try {
                            windowManager.removeViewImmediate(backdrop)
                        } catch (_: Exception) {
                            try { windowManager.removeView(backdrop) } catch (_: Exception) {}
                        }
                        panelBackdrop = null
                    }
                    isPanelDismissing = false
                    bubble?.visibility = View.VISIBLE
                    scheduleAutoDim()
                }
            })
            start()
        }
    }

    private fun showBlackoutOverlay() {
        if (blackoutView != null) return
        Analytics.track(this, "blackout_shown")
        mainHandler.removeCallbacks(autoDimRunnable)
        bubble?.visibility = View.INVISIBLE

        val overlay = AmoledBlackoutView().apply {
            if (Build.VERSION.SDK_INT < 30) {
                @Suppress("DEPRECATION")
                systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    )
            }
            addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        v.windowInsetsController?.apply {
                            hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                            systemBarsBehavior =
                                WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        }
                    }
                }

                override fun onViewDetachedFromWindow(v: View) = Unit
            })
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS or
                @Suppress("DEPRECATION") WindowManager.LayoutParams.FLAG_FULLSCREEN,
            PixelFormat.OPAQUE
        ).apply {
            screenBrightness = 0.0f
            // Drop display refresh rate during OLED blackout to minimize display-driver power
            if (Build.VERSION.SDK_INT >= 23) {
                preferredRefreshRate = 60f
            }
            if (Build.VERSION.SDK_INT >= 30) {
                fitInsetsTypes = 0
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        blackoutView = overlay
        windowManager.addView(overlay, params)
    }

    /**
     * Full-screen pure AMOLED blackout view:
     * - Draws Android Always-On-Display style hollow stroke header typography
     * - Requires a steady 3-second single-finger hold to remove the black screen
     * - Rejects palm touches (TOOL_TYPE_PALM, large touchMajor/size, FLAG_CANCELED) and multi-touch
     */
    private inner class AmoledBlackoutView : FrameLayout(this@FloatingAssistantService) {
        private val holdDurationMs = 3000L
        private val holdDurationSec = (holdDurationMs / 1000L).toInt()
        private val organizeTypeface: Typeface = try {
            if (Build.VERSION.SDK_INT >= 26) resources.getFont(R.font.organize_variable)
            else Typeface.DEFAULT_BOLD
        } catch (_: Exception) {
            Typeface.DEFAULT_BOLD
        }

        private val strokeHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
            color = 0xE6FFFFFF.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 42f * resources.displayMetrics.scaledDensity
            typeface = organizeTypeface
            letterSpacing = 0.06f
        }

        private val strokeSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat() * 1.3f
            color = 0xB8FFFFFF.toInt()
            textAlign = Paint.Align.CENTER
            textSize = 20f * resources.displayMetrics.scaledDensity
            typeface = organizeTypeface
            letterSpacing = 0.08f
        }

        private val ringTrackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
            color = 0x33FFFFFF
        }

        private val ringProgressPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(3).toFloat()
            strokeCap = Paint.Cap.ROUND
            color = 0xF0FFFFFF.toInt()
        }

        private val ringRect = RectF()
        private var holdProgress = 0f
        private var uiAlpha = 1f
        private var holding = false
        private var rejected = false
        private var activePointerId = MotionEvent.INVALID_POINTER_ID
        private var downX = 0f
        private var downY = 0f
        private var holdAnimator: ValueAnimator? = null
        private var fadeAnimator: ValueAnimator? = null

        private val fadeOutRunnable = Runnable {
            if (!holding) animateUiAlpha(0f, 450L)
        }

        private val unlockRunnable = Runnable {
            if (holding) {
                holding = false
                triggerHaptic(heavy = true)
                cleanupAnimators()
                removeBlackoutOverlay()
            }
        }

        init {
            setBackgroundColor(Color.BLACK)
            setWillNotDraw(false)
            isClickable = true
            isFocusable = true
            contentDescription =
                "Screen blacked out. Long press for $holdDurationSec seconds to remove the black screen."
            // Show AMOLED stroke prompt initially, then fade to pure pitch-black
            mainHandler.postDelayed(fadeOutRunnable, 2200L)
        }

        private fun animateUiAlpha(target: Float, durationMs: Long) {
            fadeAnimator?.cancel()
            fadeAnimator = ValueAnimator.ofFloat(uiAlpha, target).apply {
                duration = durationMs
                addUpdateListener {
                    uiAlpha = it.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        private fun isPalmOrInvalidTouch(event: MotionEvent, index: Int): Boolean {
            if (event.pointerCount > 1) return true
            if (Build.VERSION.SDK_INT >= 33 &&
                (event.flags and MotionEvent.FLAG_CANCELED) != 0
            ) return true
            if (event.getToolType(index) != MotionEvent.TOOL_TYPE_FINGER) return true
            // Calibrated for Pixel high-DPI touchscreens: allows normal thumb, rejects flat palm
            val major = event.getTouchMajor(index)
            if (major > dp(115)) return true
            val size = event.getSize(index)
            if (size > 0.78f) return true
            return false
        }

        private fun startHold() {
            holding = true
            holdProgress = 0f
            announceForAccessibility(
                "Keep holding for $holdDurationSec seconds to remove the black screen."
            )
            mainHandler.removeCallbacks(fadeOutRunnable)
            mainHandler.removeCallbacks(unlockRunnable)
            mainHandler.postDelayed(unlockRunnable, holdDurationMs)
            animateUiAlpha(1f, 150L)
            holdAnimator?.cancel()
            holdAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = holdDurationMs
                interpolator = LinearInterpolator()
                addUpdateListener { anim ->
                    holdProgress = anim.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        private fun cancelHold(showBriefReminder: Boolean) {
            holding = false
            mainHandler.removeCallbacks(unlockRunnable)
            holdAnimator?.cancel()
            holdAnimator = null
            holdProgress = 0f
            invalidate()
            mainHandler.removeCallbacks(fadeOutRunnable)
            if (showBriefReminder) {
                animateUiAlpha(1f, 140L)
                mainHandler.postDelayed(fadeOutRunnable, 1500L)
            } else {
                animateUiAlpha(0f, 220L)
            }
        }

        fun cleanupAnimators() {
            mainHandler.removeCallbacks(fadeOutRunnable)
            mainHandler.removeCallbacks(unlockRunnable)
            holdAnimator?.cancel()
            holdAnimator = null
            fadeAnimator?.cancel()
            fadeAnimator = null
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (isPalmOrInvalidTouch(event, 0)) {
                        rejected = true
                        cancelHold(showBriefReminder = false)
                        return true
                    }
                    rejected = false
                    activePointerId = event.getPointerId(0)
                    downX = event.x
                    downY = event.y
                    startHold()
                    return true
                }
                MotionEvent.ACTION_POINTER_DOWN -> {
                    // Reject any multi-finger touch immediately
                    rejected = true
                    cancelHold(showBriefReminder = false)
                    return true
                }
                MotionEvent.ACTION_MOVE -> {
                    if (rejected || !holding) return true
                    val idx = event.findPointerIndex(activePointerId)
                    if (idx < 0 || isPalmOrInvalidTouch(event, idx)) {
                        rejected = true
                        cancelHold(showBriefReminder = false)
                        return true
                    }
                    val dx = abs(event.getX(idx) - downX)
                    val dy = abs(event.getY(idx) - downY)
                    if (dx > dp(40) || dy > dp(40)) {
                        rejected = true
                        cancelHold(showBriefReminder = true)
                    }
                    return true
                }
                MotionEvent.ACTION_UP -> {
                    val wasShortSingleTap = !rejected && holding && holdProgress < 1f
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    rejected = false
                    if (holding) {
                        cancelHold(showBriefReminder = wasShortSingleTap)
                    }
                    return true
                }
                MotionEvent.ACTION_CANCEL -> {
                    activePointerId = MotionEvent.INVALID_POINTER_ID
                    rejected = false
                    cancelHold(showBriefReminder = false)
                    return true
                }
            }
            return true
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (uiAlpha <= 0.01f) return

            val cx = width / 2f
            val cy = height / 2f

            strokeHeaderPaint.alpha = (235 * uiAlpha).roundToInt()
            strokeSubPaint.alpha = (180 * uiAlpha).roundToInt()
            ringTrackPaint.alpha = (60 * uiAlpha).roundToInt()
            ringProgressPaint.alpha = (240 * uiAlpha).roundToInt()

            if (holding) {
                val secsLeft = ((1f - holdProgress) * holdDurationSec).toInt() + 1
                val ringRadius = dp(58).toFloat()
                ringRect.set(cx - ringRadius, cy - ringRadius - dp(34), cx + ringRadius, cy + ringRadius - dp(34))
                canvas.drawOval(ringRect, ringTrackPaint)
                canvas.drawArc(ringRect, -90f, 360f * holdProgress, false, ringProgressPaint)

                val numY = ringRect.centerY() - (strokeHeaderPaint.descent() + strokeHeaderPaint.ascent()) / 2f
                canvas.drawText("${secsLeft.coerceIn(1, holdDurationSec)}S", cx, numY, strokeHeaderPaint)
                canvas.drawText("KEEP HOLDING TO REMOVE", cx, ringRect.bottom + dp(40), strokeSubPaint)
            } else {
                canvas.drawText("LONG PRESS $holdDurationSec SEC", cx, cy - dp(12), strokeHeaderPaint)
                canvas.drawText("TO REMOVE", cx, cy + dp(38), strokeHeaderPaint)
                canvas.drawText("ONE FINGER ONLY", cx, cy + dp(78), strokeSubPaint)
            }
        }
    }

    private fun removeBlackoutOverlay() {
        blackoutView?.let {
            (it as? AmoledBlackoutView)?.cleanupAnimators()
            it.animate().cancel()
            try {
                windowManager.removeViewImmediate(it)
            } catch (_: Exception) {
                try { windowManager.removeView(it) } catch (_: Exception) {}
            }
        }
        blackoutView = null
        bubble?.visibility = View.VISIBLE
        scheduleAutoDim()
    }

    override fun onDestroy() {
        if (activeInstance === this) activeInstance = null
        if (screenOffReceiverRegistered) {
            try { unregisterReceiver(screenOffReceiver) } catch (_: Exception) {}
            screenOffReceiverRegistered = false
        }
        activeMorphAnimator?.cancel()
        activeMorphAnimator = null
        mainHandler.removeCallbacksAndMessages(null)
        removeBlackoutOverlay()
        removePanel(animated = false)
        bubble?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }
        bubble = null
        logoBitmap?.recycle()
        logoBitmap = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
