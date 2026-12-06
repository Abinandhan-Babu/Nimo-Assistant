package com.example.touch_assistant.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.touch_assistant.AssistantRepo
import com.example.touch_assistant.AssistantSettings
import com.example.touch_assistant.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Bypasses Compose's 100ms TapIndicationDelay inside scrollable containers by
 * observing PointerEventPass.Initial (before Button/clickable consumes events).
 * Emits PressInteraction.Press on frame 0 and holds a 115ms minimum dwell on taps
 * so even quick taps visibly complete their expressive spring morph & neighbor-push
 * smoothly at both 60fps and 120fps. Cancels immediately if the user starts scrolling.
 */
private fun Modifier.instantPress(
    interactionSource: MutableInteractionSource,
    onPressedChanged: ((Boolean) -> Unit)? = null
): Modifier = this.pointerInput(interactionSource) {
    val touchSlopSq = viewConfiguration.touchSlop * viewConfiguration.touchSlop
    coroutineScope {
        awaitEachGesture {
            val down = awaitFirstDown(
                requireUnconsumed = false,
                pass = PointerEventPass.Initial
            )
            val downPos = down.position
            val downTimeMs = System.nanoTime() / 1_000_000L
            val press = PressInteraction.Press(downPos)
            interactionSource.tryEmit(press)
            onPressedChanged?.invoke(true)

            var draggedPastSlop = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val primary = event.changes.firstOrNull { it.id == down.id }
                if (primary != null) {
                    val dx = primary.position.x - downPos.x
                    val dy = primary.position.y - downPos.y
                    if (dx * dx + dy * dy > touchSlopSq) {
                        draggedPastSlop = true
                        break
                    }
                }
                if (event.changes.none { it.pressed }) {
                    break
                }
            }

            if (draggedPastSlop) {
                interactionSource.tryEmit(PressInteraction.Cancel(press))
                onPressedChanged?.invoke(false)
            } else {
                val elapsedMs = (System.nanoTime() / 1_000_000L) - downTimeMs
                launch {
                    if (elapsedMs < 115L) {
                        delay(115L - elapsedMs)
                    }
                    interactionSource.tryEmit(PressInteraction.Release(press))
                    onPressedChanged?.invoke(false)
                }
            }
        }
    }
}

private val ExpressiveFluidSpring = spring<Float>(dampingRatio = 0.56f, stiffness = 380f)

/**
 * Zero-recomposition, zero-relayout expressive row press morph.
 * Drives corner morphing and surface highlight purely in drawWithCache (no scale-in)
 * so 60fps and 120fps both stay completely butter-smooth with no text re-measure jitter.
 */
private fun Modifier.expressiveRowSurface(
    pressProgress: androidx.compose.runtime.State<Float>,
    restTopRadius: Dp,
    restBottomRadius: Dp,
    restColor: Color,
    pressedColor: Color
): Modifier = this
    .drawWithCache {
        val path = Path()
        val rect = Rect(0f, 0f, size.width, size.height)
        val restTopPx = restTopRadius.toPx()
        val restBotPx = restBottomRadius.toPx()
        val pressedPx = 12.dp.toPx()
        onDrawBehind {
            val p = pressProgress.value.coerceIn(-0.25f, 1.25f)
            val topPx = (restTopPx + (pressedPx - restTopPx) * p).coerceAtLeast(0f)
            val botPx = (restBotPx + (pressedPx - restBotPx) * p).coerceAtLeast(0f)
            path.reset()
            path.addRoundRect(
                RoundRect(
                    rect = rect,
                    topLeft = CornerRadius(topPx, topPx),
                    topRight = CornerRadius(topPx, topPx),
                    bottomRight = CornerRadius(botPx, botPx),
                    bottomLeft = CornerRadius(botPx, botPx)
                )
            )
            drawPath(path = path, color = lerpColor(restColor, pressedColor, p.coerceIn(0f, 1f)))
        }
    }

private data class ShortcutDef(
    val id: String,
    val label: String,
    val subtitle: String,
    val icon: ImageVector? = null,
    val alloSymbol: String? = null,
    val tonedBg: Color,
    val tonedFg: Color,
    val brightColor: Color
)

private val allShortcuts = listOf(
    ShortcutDef("torch", "Flashlight", "Toggle camera torch on or off", Icons.Rounded.FlashlightOn, null, Color(0xFFF3ECD2), Color(0xFF3D3418), Color(0xFFFFD60A)),
    ShortcutDef("screen_off", "Screen blackout", "Tap to black out OLED, long press 5s to wake", Icons.Rounded.DarkMode, null, Color(0xFFD6E4FA), Color(0xFF132D54), Color(0xFF818CF8)),
    ShortcutDef("screenshot", "Screenshot", "Capture screen without overlay", Icons.Rounded.ScreenshotMonitor, null, Color(0xFFF0D9E8), Color(0xFF462238), Color(0xFFFF4D9E)),
    ShortcutDef("lock", "Lock screen", "Put your phone to sleep instantly", Icons.Rounded.Lock, null, Color(0xFFDDD8F8), Color(0xFF2A2256), Color(0xFFC084FC)),
    ShortcutDef("power", "Power menu", "Open Android system power controls", Icons.Rounded.PowerSettingsNew, null, Color(0xFFD2EAF8), Color(0xFF12364C), Color(0xFFFF5C5C)),
    ShortcutDef("notifications", "Notifications", "Pull down the notification shade", Icons.Rounded.Notifications, null, Color(0xFFD5EDE2), Color(0xFF173B2E), Color(0xFF84CC16)),
    ShortcutDef("back", "Back", "Navigate back in any app", null, "←", Color(0xFFF2DFD3), Color(0xFF462818), Color(0xFFFF9F0A)),
    ShortcutDef("quick_settings", "Quick settings", "Expand Android quick controls", Icons.Rounded.Tune, null, Color(0xFFE7DBF5), Color(0xFF331F4C), Color(0xFF38BDF8)),
    ShortcutDef("recents", "Recent apps", "Open the app switcher", Icons.Rounded.Apps, null, Color(0xFFD4E6FA), Color(0xFF153359), Color(0xFF2DD4BF)),
    ShortcutDef("split_screen", "Split screen", "Toggle split-screen multitasking", Icons.Rounded.Splitscreen, null, Color(0xFFD2EEF2), Color(0xFF0E3B42), Color(0xFF22D3EE)),
    ShortcutDef("all_apps", "App drawer", "Open all installed apps", Icons.Rounded.GridView, null, Color(0xFFF5EDD4), Color(0xFF3F3412), Color(0xFFFBBF24)),
    ShortcutDef("accessibility_menu", "Accessibility menu", "Trigger Android accessibility shortcut", Icons.Rounded.AccessibilityNew, null, Color(0xFFE6DCF6), Color(0xFF311E50), Color(0xFF60A5FA)),
    ShortcutDef("dismiss_shade", "Close shade", "Collapse notifications or quick settings", Icons.Rounded.ExpandLess, null, Color(0xFFD8EFE5), Color(0xFF153A2B), Color(0xFF34D399))
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TouchAssistantApp(
    activity: Activity,
    onThemeModeChanged: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val palette = LocalTouchPalette.current

    var accessibilityEnabled by remember { mutableStateOf(AssistantRepo.isAccessibilityEnabled(context)) }
    var overlayGranted by remember { mutableStateOf(AssistantRepo.hasOverlayPermission(context)) }
    var assistantRunning by remember { mutableStateOf(AssistantRepo.isOverlayRunning()) }
    var pendingStartAfterPermission by remember { mutableStateOf(false) }

    var ringActions by remember { mutableStateOf(AssistantRepo.getRingActions(context)) }
    var assistantSettings by remember { mutableStateOf(AssistantRepo.getSettings(context)) }

    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showAssistantSheet by remember { mutableStateOf(false) }
    var showDisclosureDialog by remember { mutableStateOf(false) }
    var appResumed by remember { mutableStateOf(true) }

    var toastText by remember { mutableStateOf<String?>(null) }
    var lastToastText by remember { mutableStateOf("") }
    var toastSuccess by remember { mutableStateOf(false) }

    fun showToast(message: String, isSuccess: Boolean = false) {
        lastToastText = message
        toastText = message
        toastSuccess = isSuccess
    }

    LaunchedEffect(toastText) {
        if (toastText != null) {
            delay(2200)
            toastText = null
        }
    }

    fun refreshStatus() {
        val acc = AssistantRepo.isAccessibilityEnabled(context)
        val ov = AssistantRepo.hasOverlayPermission(context)
        var running = AssistantRepo.isOverlayRunning()
        var autoStarted = false

        if (pendingStartAfterPermission) {
            if (acc && ov && !running) {
                pendingStartAfterPermission = false
                running = AssistantRepo.startOverlay(context)
                autoStarted = running
            } else if (!acc && !ov) {
                pendingStartAfterPermission = false
            }
        }
        accessibilityEnabled = acc
        overlayGranted = ov
        assistantRunning = running && acc && ov
        if (autoStarted) showToast("Floating assistant is running.", isSuccess = true)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        appResumed = true
        refreshStatus()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        appResumed = false
    }

    val scrollState = rememberScrollState()
    val marqueeActive by remember {
        derivedStateOf {
            appResumed && !showCustomizeSheet && !showAssistantSheet && !showDisclosureDialog && scrollState.value < 550
        }
    }

    val sheetCornerDp = remember { AssistantRepo.getConcentricSheetRadiusDp(activity).dp }
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed vibrant electric-blue canvas with sweeping translucent ribbon
        VibrantBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = statusBarTop + 78.dp, bottom = navBarBottom + 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Battery-optimized Radial Arc Auto-Scrolling Showcase (no tap actions)
            RadialArcIconMarquee(
                items = allShortcuts,
                active = marqueeActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp)
            )

            // Centered editorial header directly on open canvas (Organize capitalized display header)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NIMO",
                    style = AppText.largeTitle(Color.White),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Quick access to the things you use most, from anywhere on your phone.",
                    style = AppText.callout(Color.White.copy(alpha = 0.86f)),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 276.dp)
                )
                Spacer(Modifier.height(26.dp))

                // Official Material 3 Expressive ButtonGroup:
                // Only Start Assistant initially; once active, Feature Shortcuts pops in beside Stop Assistant
                // with automatic native M3 Expressive neighbor-pushing & spatial spring overshoot!
                val startInteraction = remember { MutableInteractionSource() }
                val tuneInteraction = remember { MutableInteractionSource() }
                var tunePressed by remember { mutableStateOf(false) }

                val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
                val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

                ButtonGroup(
                    overflowIndicator = {},
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio
                ) {
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (assistantRunning) {
                                        pendingStartAfterPermission = false
                                        AssistantRepo.stopOverlay(context)
                                        assistantRunning = false
                                    } else {
                                        if (!overlayGranted) {
                                            pendingStartAfterPermission = true
                                            AssistantRepo.openOverlaySettings(context)
                                        } else if (!accessibilityEnabled) {
                                            pendingStartAfterPermission = true
                                            showDisclosureDialog = true
                                        } else {
                                            pendingStartAfterPermission = false
                                            val started = AssistantRepo.startOverlay(context)
                                            assistantRunning = started
                                            showToast(
                                                if (started) "Floating assistant is running." else "Could not start the assistant.",
                                                isSuccess = started
                                            )
                                        }
                                    }
                                },
                                interactionSource = startInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryBtnBg,
                                    contentColor = palette.primaryBtnText
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier
                                    .widthIn(min = 128.dp)
                                    .height(56.dp)
                                    .animateWidth(startInteraction)
                                    .instantPress(startInteraction)
                            ) {
                                AnimatedContent(
                                    targetState = assistantRunning,
                                    transitionSpec = {
                                        (fadeIn(fastEffects) + scaleIn(fastSpatial, initialScale = 0.88f))
                                            .togetherWith(fadeOut(fastEffects) + scaleOut(fastSpatial, targetScale = 0.88f))
                                    },
                                    label = "ctaContent"
                                ) { running ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        AnimatedVisibility(
                                            visible = !tunePressed,
                                            enter = expandHorizontally(
                                                animationSpec = spring(dampingRatio = 0.54f, stiffness = 400f),
                                                expandFrom = Alignment.Start
                                            ) + scaleIn(
                                                animationSpec = spring(dampingRatio = 0.52f, stiffness = 400f),
                                                initialScale = 0.2f
                                            ) + fadeIn(fastEffects),
                                            exit = shrinkHorizontally(
                                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 480f),
                                                shrinkTowards = Alignment.Start
                                            ) + scaleOut(
                                                animationSpec = spring(dampingRatio = 0.75f, stiffness = 480f),
                                                targetScale = 0.2f
                                            ) + fadeOut(fastEffects)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = if (running) "■" else "▶",
                                                    style = AppText.symbol(17f, palette.primaryBtnText)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                            }
                                        }
                                        Text(
                                            text = if (running) "Stop" else "Start",
                                            style = AppText.headline(palette.primaryBtnText),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        },
                        menuContent = {}
                    )

                    if (assistantRunning) {
                        customItem(
                            buttonGroupContent = {
                                FilledTonalIconButton(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        showCustomizeSheet = true
                                    },
                                    interactionSource = tuneInteraction,
                                    shapes = IconButtonDefaults.shapes(),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = palette.secondaryBtnBg,
                                        contentColor = palette.secondaryBtnContent
                                    ),
                                    modifier = Modifier
                                        .size(56.dp)
                                        .animateWidth(tuneInteraction)
                                        .instantPress(tuneInteraction) { tunePressed = it }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = "Customize shortcuts",
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            },
                            menuContent = {}
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Connected M3 PERMISSIONS section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Text(
                    text = "PERMISSIONS",
                    style = AppText.sectionHeader(Color.White.copy(alpha = 0.74f)),
                    modifier = Modifier.padding(start = 14.dp, bottom = 8.dp)
                )
                PermissionRow(
                    icon = Icons.Rounded.AccessibilityNew,
                    badgeBg = Color(0xFFF3ECD2),
                    badgeFg = Color(0xFF3D3418),
                    title = "Accessibility access",
                    subtitle = "Screenshot, lock, Home, Back & system actions",
                    granted = accessibilityEnabled,
                    isFirst = true,
                    isLast = false,
                    onClick = { showDisclosureDialog = true }
                )
                Spacer(Modifier.height(3.dp))
                PermissionRow(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    badgeBg = Color(0xFFD5EDE2),
                    badgeFg = Color(0xFF173B2E),
                    title = "Display over other apps",
                    subtitle = "Keeps your floating assistant visible above other apps.",
                    granted = overlayGranted,
                    isFirst = false,
                    isLast = true,
                    onClick = { AssistantRepo.openOverlaySettings(context) }
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "You can change these permissions anytime in System Settings.",
                    style = AppText.footnote(Color.White.copy(alpha = 0.72f)),
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }

        // Pinned Top App Bar with progressive scrim (draw-phase only -> zero scroll recomposition!)
        ProgressiveBlurHeader(
            progressProvider = { (scrollState.value / 120f).coerceIn(0f, 1f) },
            tintColor = palette.headerTint,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = statusBarTop + 8.dp, start = 16.dp, end = 16.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                ) {
                    if (palette.isDark) {
                        val cs = MaterialTheme.colorScheme
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(cs.surfaceContainerHighest, cs.surfaceContainerLowest)
                                )
                            )
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val minDim = size.minDimension
                            val innerR = minDim * 0.165f
                            val outerR = minDim * 0.295f
                            // Inner concentric ring
                            drawCircle(
                                color = cs.primary.copy(alpha = 0.48f),
                                radius = innerR,
                                center = Offset(cx, cy),
                                style = Stroke(width = minDim * 0.055f)
                            )
                            // Soft glow behind outer open arc
                            drawArc(
                                color = cs.primary.copy(alpha = 0.28f),
                                startAngle = 90f,
                                sweepAngle = 292f,
                                useCenter = false,
                                topLeft = Offset(cx - outerR, cy - outerR),
                                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                                style = Stroke(width = minDim * 0.12f, cap = StrokeCap.Round)
                            )
                            // Crisp outer open arc
                            drawArc(
                                color = cs.primary,
                                startAngle = 90f,
                                sweepAngle = 292f,
                                useCenter = false,
                                topLeft = Offset(cx - outerR, cy - outerR),
                                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                                style = Stroke(width = minDim * 0.068f, cap = StrokeCap.Round)
                            )
                        }
                    } else {
                        Image(
                            painter = painterResource(palette.logoRes),
                            contentDescription = "Nimo logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                val settingsInteraction = remember { MutableInteractionSource() }
                FilledTonalIconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        showAssistantSheet = true
                    },
                    interactionSource = settingsInteraction,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (palette.isDark) palette.secondaryBtnBg else Color.White.copy(alpha = 0.18f),
                        contentColor = palette.secondaryBtnContent
                    ),
                    modifier = Modifier
                        .size(56.dp)
                        .instantPress(settingsInteraction)
                ) {
                    Text(text = "⌘", style = AppText.symbol(22f, palette.secondaryBtnContent))
                }
            }
        }

        // M3 Expressive Floating Pill Toast — "placing a plate from under the table onto the top"
        PlateLiftToast(
            visible = toastText != null,
            text = lastToastText,
            isSuccess = toastSuccess,
            containerColor = palette.toastBg,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = navBarBottom + 18.dp, start = 16.dp, end = 16.dp)
        )
    }

    // Customize Shortcuts floating sheet
    if (showCustomizeSheet) {
        CustomizeShortcutsSheet(
            initialSelection = ringActions,
            cornerRadius = sheetCornerDp,
            onDismiss = { showCustomizeSheet = false },
            onSave = { updated ->
                AssistantRepo.setRingActions(context, updated)
                ringActions = updated
                showCustomizeSheet = false
                showToast("Assistant shortcuts updated (${updated.size} actions).", isSuccess = true)
            },
            onOpenAccessibility = { AssistantRepo.openAccessibilitySettings(context) },
            onOpenOverlay = { AssistantRepo.openOverlaySettings(context) },
            onOpenSystemSettings = { target -> AssistantRepo.openSystemSettings(context, target) }
        )
    }

    // Assistant Settings floating sheet (with live preview & Cancel rollback)
    if (showAssistantSheet) {
        AssistantSettingsSheet(
            initialSettings = assistantSettings,
            cornerRadius = sheetCornerDp,
            onLivePreview = { preview ->
                AssistantRepo.setSettings(context, preview)
                onThemeModeChanged(preview.themeMode)
            },
            onDismiss = {
                AssistantRepo.setSettings(context, assistantSettings)
                onThemeModeChanged(assistantSettings.themeMode)
                showAssistantSheet = false
            },
            onSave = { updated ->
                AssistantRepo.setSettings(context, updated)
                assistantSettings = updated
                onThemeModeChanged(updated.themeMode)
                showAssistantSheet = false
                showToast("Assistant settings saved.", isSuccess = true)
            }
        )
    }

    // Accessibility Disclosure Dialog
    if (showDisclosureDialog) {
        AccessibilityDisclosureDialog(
            onDismiss = {
                pendingStartAfterPermission = false
                showDisclosureDialog = false
            },
            onAgree = {
                showDisclosureDialog = false
                AssistantRepo.openAccessibilitySettings(context)
            }
        )
    }
}

@Composable
private fun VibrantBackdrop() {
    val palette = LocalTouchPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .drawWithCache {
                val bgBrush = Brush.linearGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.9f, size.height)
                )
                val ribbonPath = Path().apply {
                    moveTo(-size.width * 0.12f, size.height * 0.50f)
                    lineTo(size.width * 0.14f, size.height * 0.30f)
                    lineTo(size.width * 0.36f, size.height * 0.54f)
                    lineTo(size.width * 0.62f, size.height * 0.34f)
                    lineTo(size.width * 0.86f, size.height * 0.56f)
                    lineTo(size.width * 1.12f, size.height * 0.38f)
                }
                val ribbonStroke = Stroke(
                    width = size.width * 0.24f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
                val topGlow = Brush.radialGradient(
                    colors = listOf(palette.topGlowColor, Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.12f),
                    radius = size.width * 0.9f
                )
                onDrawBehind {
                    drawRect(brush = bgBrush)
                    drawPath(
                        path = ribbonPath,
                        color = palette.ribbonColor,
                        style = ribbonStroke
                    )
                    drawRect(brush = topGlow)
                }
            }
    )
}

@Composable
private fun PlateLiftToast(
    visible: Boolean,
    text: String,
    isSuccess: Boolean,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    // Fluid M3 Expressive morph (rounded square -> full pill) + scaled-out (1.18x) -> scaled-in (1.0x)
    val progress = remember { Animatable(0f) }
    val alphaAnim = remember { Animatable(0f) }
    var keepComposed by remember { mutableStateOf(false) }

    LaunchedEffect(visible) {
        if (visible) {
            keepComposed = true
            progress.snapTo(0f)
            alphaAnim.snapTo(0f)
            launch {
                alphaAnim.animateTo(1f, animationSpec = tween(durationMillis = 200))
            }
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.58f, stiffness = 260f)
            )
        } else if (keepComposed) {
            launch {
                alphaAnim.animateTo(0f, animationSpec = tween(durationMillis = 200))
            }
            progress.animateTo(
                targetValue = 0f,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 360f)
            )
            keepComposed = false
        }
    }

    if (!keepComposed || text.isEmpty()) return

    val density = LocalDensity.current
    val slideOffsetPx = with(density) { 36.dp.toPx() }
    val borderColor = Color.White.copy(alpha = 0.14f)

    Box(
        modifier = modifier
            .graphicsLayer {
                val t = progress.value
                translationY = (1f - t) * slideOffsetPx
                val s = 1.18f - 0.18f * t
                scaleX = s
                scaleY = s
                alpha = alphaAnim.value
                shadowElevation = (12.dp.toPx() * alphaAnim.value).coerceAtLeast(0f)
            }
            .drawWithCache {
                val path = Path()
                val rect = Rect(0f, 0f, size.width, size.height)
                val startRadiusPx = 12.dp.toPx()
                val endRadiusPx = size.height / 2f
                val strokeStyle = Stroke(width = 1.dp.toPx())
                onDrawBehind {
                    val t = progress.value.coerceIn(0f, 1.15f)
                    val r = (startRadiusPx + (endRadiusPx - startRadiusPx) * t).coerceIn(0f, endRadiusPx)
                    path.reset()
                    path.addRoundRect(
                        RoundRect(
                            rect = rect,
                            cornerRadius = CornerRadius(r, r)
                        )
                    )
                    drawPath(path = path, color = containerColor)
                    drawPath(path = path, color = borderColor, style = strokeStyle)
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(Scallop8Shape)
                    .background(if (isSuccess) Color(0xFFD5EDE2) else Color(0xFFD2EAF8)),
                contentAlignment = Alignment.Center
            ) {
                if (isSuccess) {
                    Text("✓", style = AppText.symbol(13f, Color(0xFF173B2E)))
                } else {
                    Icon(
                        Icons.Rounded.Info,
                        contentDescription = null,
                        tint = Color(0xFF12364C),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = text,
                style = AppText.footnote(Color.White, emphasized = true)
            )
        }
    }
}

@Composable
private fun ProgressiveBlurHeader(
    progressProvider: () -> Float,
    tintColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.drawBehind {
            val clamped = progressProvider().coerceIn(0f, 1f)
            if (clamped > 0.005f) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0f to tintColor.copy(alpha = 0.86f * clamped),
                        0.68f to tintColor.copy(alpha = 0.48f * clamped),
                        1f to Color.Transparent
                    )
                )
            }
        }
    ) {
        content()
    }
}

@Composable
private fun RadialArcIconMarquee(
    items: List<ShortcutDef>,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var phase by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf(false) }

    // Respect Android system "Remove animations" setting
    val animationsDisabled = remember(active) {
        try {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        } catch (_: Exception) {
            false
        }
    }

    LaunchedEffect(active, animationsDisabled) {
        if (!active || animationsDisabled) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L && !dragging) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    if (dt in 0f..0.15f) {
                        phase += 0.18f * dt
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    val stepRad = 0.38
    val totalArc = items.size * stepRad
    val visibleHalfAngle = 1.05
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .height(208.dp)
            .clipToBounds()
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragStart = { dragging = true },
                    onDragEnd = { dragging = false },
                    onDragCancel = { dragging = false },
                    onHorizontalDrag = { _, dragAmount ->
                        val r = size.width * 0.92f
                        if (r > 1f) phase += dragAmount / r
                    }
                )
            }
    ) {
        val widthPx = with(density) { maxWidth.toPx() }
        val radiusPx = widthPx * 0.92
        val cx = widthPx / 2.0
        val cy = radiusPx + with(density) { 68.dp.toPx() }
        val itemW = with(density) { 116.dp.toPx() }
        val itemH = with(density) { 136.dp.toPx() }

        // Read `phase` ONLY inside graphicsLayer (GPU draw phase) -> ZERO recompositions per frame!
        items.forEachIndexed { i, item ->
            Column(
                modifier = Modifier
                    .size(116.dp, 136.dp)
                    .graphicsLayer {
                        val raw = ((i * stepRad + phase) % totalArc + totalArc) % totalArc
                        val theta = raw - totalArc / 2.0
                        val absTheta = abs(theta)
                        if (absTheta > visibleHalfAngle) {
                            alpha = 0f
                            translationX = -10000f
                            return@graphicsLayer
                        }
                        val x = cx + radiusPx * sin(theta)
                        val y = cy - radiusPx * cos(theta)
                        val norm = (absTheta / visibleHalfAngle).coerceIn(0.0, 1.0)
                        val s = (1.06 - norm * norm * 0.26).toFloat()
                        val edgeFade = (1.0 - norm.pow(2.2)).coerceIn(0.0, 1.0).toFloat()

                        translationX = (x - itemW / 2.0).toFloat()
                        translationY = (y - itemH / 2.0).toFloat()
                        scaleX = s
                        scaleY = s
                        rotationZ = Math.toDegrees(theta * 0.42).toFloat()
                        alpha = edgeFade
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(Scallop8Shape)
                        .background(item.tonedBg),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.alloSymbol != null) {
                        Text(item.alloSymbol, style = AppText.symbol(38f, item.tonedFg))
                    } else if (item.icon != null) {
                        Icon(item.icon, contentDescription = item.label, tint = item.tonedFg, modifier = Modifier.size(38.dp))
                    }
                }
                Spacer(Modifier.height(9.dp))
                Text(
                    text = item.label,
                    style = AppText.footnote(Color.White.copy(alpha = 0.92f)),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PermissionRow(
    icon: ImageVector,
    badgeBg: Color,
    badgeFg: Color,
    title: String,
    subtitle: String,
    granted: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    var pressed by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    var textHeightDp by remember { mutableStateOf(52.dp) }
    val palette = LocalTouchPalette.current

    val effectsFloat = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val pressProgress = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = ExpressiveFluidSpring,
        label = "permPress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .instantPress(interactionSource) { pressed = it }
            .expressiveRowSurface(
                pressProgress = pressProgress,
                restTopRadius = if (isFirst) 24.dp else 6.dp,
                restBottomRadius = if (isLast) 24.dp else 6.dp,
                restColor = palette.permRowRest,
                pressedColor = palette.permRowPressed
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Symmetrical 1:1 M3 8-sided Scallop matching exact text column height
        Box(
            modifier = Modifier
                .size(textHeightDp.coerceIn(42.dp, 72.dp))
                .clip(Scallop8Shape)
                .background(badgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = badgeFg, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .onSizeChanged { textHeightDp = with(density) { it.height.toDp() } }
        ) {
            Text(title, style = AppText.listRow(Color.White))
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = AppText.footnote(Color.White.copy(alpha = 0.76f)))
        }
        Spacer(Modifier.width(8.dp))
        AnimatedContent(
            targetState = granted,
            transitionSpec = {
                (scaleIn(ExpressiveFluidSpring, initialScale = 0.5f) + fadeIn(effectsFloat))
                    .togetherWith(scaleOut(ExpressiveFluidSpring, targetScale = 0.5f) + fadeOut(effectsFloat))
            },
            label = "permCheck"
        ) { isGranted ->
            Text(
                text = if (isGranted) "✓" else "›",
                style = AppText.symbol(17f, if (isGranted) Color(0xFFD5EDE2) else Color.White.copy(alpha = 0.85f))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomizeShortcutsSheet(
    initialSelection: List<String>,
    cornerRadius: Dp,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onOpenSystemSettings: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val draft = remember { mutableStateListOf<String>().apply { addAll(initialSelection) } }
    val listState = rememberLazyListState()
    val blurProgress by remember {
        derivedStateOf {
            if (listState.firstVisibleItemIndex > 0) 1f
            else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
        }
    }
    val haptics = LocalHapticFeedback.current
    val palette = LocalTouchPalette.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.50f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Surface(
            color = palette.sheetBg,
            shape = RoundedCornerShape(cornerRadius),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                .height(640.dp)
        ) {
            Box(Modifier.fillMaxSize()) {
                val activeItems = draft.mapNotNull { id -> allShortcuts.firstOrNull { it.id == id } }
                val inactiveItems = allShortcuts.filter { fn -> fn.id !in draft }

                val itemPlacementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val itemFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 118.dp, start = 20.dp, end = 20.dp, bottom = 28.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(key = "hdr_active") {
                        Row(
                            modifier = Modifier
                                .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ACTIVE", style = AppText.sectionHeader())
                            Text("${activeItems.size}/6", style = AppText.sectionHeader())
                        }
                    }
                    items(activeItems.size, key = { activeItems[it].id }) { idx ->
                        val fn = activeItems[idx]
                        Column(
                            modifier = Modifier.animateItem(
                                fadeInSpec = itemFadeSpec,
                                placementSpec = itemPlacementSpec,
                                fadeOutSpec = itemFadeSpec
                            )
                        ) {
                            if (idx > 0) Spacer(Modifier.height(3.dp))
                            SheetShortcutRow(
                                fn = fn,
                                selected = true,
                                isFirst = idx == 0,
                                isLast = idx == activeItems.lastIndex,
                                onClick = {
                                    if (draft.size > 1) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        draft.remove(fn.id)
                                    }
                                }
                            )
                        }
                    }
                    item(key = "ftr_active") {
                        Text(
                            text = "Home stays pinned in the center of the radial assistant.",
                            style = AppText.footnote(Color.White.copy(alpha = 0.56f)),
                            modifier = Modifier
                                .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                .padding(start = 14.dp, end = 14.dp, top = 8.dp)
                        )
                    }

                    if (inactiveItems.isNotEmpty()) {
                        item(key = "hdr_inactive") {
                            Text(
                                text = "NOT ACTIVE",
                                style = AppText.sectionHeader(),
                                modifier = Modifier
                                    .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                    .padding(start = 14.dp, top = 24.dp, bottom = 8.dp)
                            )
                        }
                        items(inactiveItems.size, key = { inactiveItems[it].id }) { idx ->
                            val fn = inactiveItems[idx]
                            Column(
                                modifier = Modifier.animateItem(
                                    fadeInSpec = itemFadeSpec,
                                    placementSpec = itemPlacementSpec,
                                    fadeOutSpec = itemFadeSpec
                                )
                            ) {
                                if (idx > 0) Spacer(Modifier.height(3.dp))
                                SheetShortcutRow(
                                    fn = fn,
                                    selected = false,
                                    isFirst = idx == 0,
                                    isLast = idx == inactiveItems.lastIndex,
                                    onClick = {
                                        if (draft.size < 6) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            draft.add(fn.id)
                                        } else {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "ACCESSIBILITY SETTINGS",
                            style = AppText.sectionHeader(),
                            modifier = Modifier.padding(start = 14.dp, top = 24.dp, bottom = 8.dp)
                        )
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            SheetSystemSettingRow(Icons.Rounded.AccessibilityNew, Color(0xFFFFD60A), "Android Accessibility", "Services, timing, and interaction controls", true, false, onOpenAccessibility)
                            SheetSystemSettingRow(Icons.Rounded.ClosedCaption, Color(0xFFC084FC), "Captions & audio", "Live captions and subtitle preferences", false, false) { onOpenSystemSettings("captions") }
                            SheetSystemSettingRow(Icons.Rounded.TextFields, Color(0xFF38BDF8), "Display & text size", "Font scaling, brightness, and screen options", false, false) { onOpenSystemSettings("display") }
                            SheetSystemSettingRow(Icons.Rounded.VolumeUp, Color(0xFFFF4D9E), "Sound & vibration", "Haptics, ring, and media audio levels", false, false) { onOpenSystemSettings("sound") }
                            SheetSystemSettingRow(Icons.Rounded.PictureInPictureAlt, Color(0xFF34D399), "Display over other apps", "Floating overlay permission for Nimo", false, true, onOpenOverlay)
                        }
                        Text(
                            text = "Opens Android system settings for accessibility, captions, display, and audio controls.",
                            style = AppText.footnote(Color.White.copy(alpha = 0.56f)),
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp)
                        )
                    }
                }

                // Pinned iOS Large App Bar + official M3 Expressive ButtonGroup for Save & Cancel
                SheetLargeHeader(
                    title = "CUSTOMIZE",
                    subtitle = "${draft.size}/6 active shortcuts",
                    blurProgressProvider = {
                        if (listState.firstVisibleItemIndex > 0) 1f
                        else (listState.firstVisibleItemScrollOffset / 90f).coerceIn(0f, 1f)
                    },
                    onSave = { onSave(draft.toList()) },
                    onCancel = onDismiss,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SheetShortcutRow(
    fn: ShortcutDef,
    selected: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    var pressed by remember { mutableStateOf(false) }
    val palette = LocalTouchPalette.current
    val effectsFloat = MaterialTheme.motionScheme.fastEffectsSpec<Float>()
    val pressProgress = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = ExpressiveFluidSpring,
        label = "scPress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .instantPress(interaction) { pressed = it }
            .expressiveRowSurface(
                pressProgress = pressProgress,
                restTopRadius = if (isFirst) 24.dp else 6.dp,
                restBottomRadius = if (isLast) 24.dp else 6.dp,
                restColor = if (selected) palette.sheetRowSelected else palette.sheetRowRest,
                pressedColor = palette.sheetRowPressed
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
            if (fn.alloSymbol != null) {
                Text(fn.alloSymbol, style = AppText.symbol(17f, fn.brightColor))
            } else if (fn.icon != null) {
                Icon(fn.icon, contentDescription = null, tint = fn.brightColor, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(fn.label, style = AppText.listRow(Color.White))
            Text(fn.subtitle, style = AppText.footnote(Color.White.copy(alpha = 0.62f)))
        }
        Spacer(Modifier.width(8.dp))
        AnimatedContent(
            targetState = selected,
            transitionSpec = {
                (scaleIn(ExpressiveFluidSpring, initialScale = 0.5f) + fadeIn(effectsFloat))
                    .togetherWith(scaleOut(ExpressiveFluidSpring, targetScale = 0.5f) + fadeOut(effectsFloat))
            },
            label = "scSym"
        ) { isSel ->
            Text(
                text = if (isSel) "✓" else "+",
                style = AppText.symbol(17f, if (isSel) Color(0xFFD5EDE2) else Color.White.copy(alpha = 0.55f))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SheetSystemSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    var pressed by remember { mutableStateOf(false) }
    val palette = LocalTouchPalette.current
    val pressProgress = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = ExpressiveFluidSpring,
        label = "sysPress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .instantPress(interaction) { pressed = it }
            .expressiveRowSurface(
                pressProgress = pressProgress,
                restTopRadius = if (isFirst) 24.dp else 6.dp,
                restBottomRadius = if (isLast) 24.dp else 6.dp,
                restColor = palette.sheetRowRest,
                pressedColor = palette.sheetRowPressed
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.width(24.dp), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = AppText.listRow(Color.White))
            if (subtitle.isNotEmpty()) {
                Text(subtitle, style = AppText.footnote(Color.White.copy(alpha = 0.62f)))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text("›", style = AppText.symbol(17f, Color.White.copy(alpha = 0.60f)))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SheetLargeHeader(
    title: String,
    subtitle: String,
    blurProgressProvider: () -> Float,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val saveInteraction = remember { MutableInteractionSource() }
    val cancelInteraction = remember { MutableInteractionSource() }
    val palette = LocalTouchPalette.current

    ProgressiveBlurHeader(
        progressProvider = blurProgressProvider,
        tintColor = palette.sheetBg,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp, 4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.28f))
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = AppText.sheetLargeTitle(Color.White),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = AppText.footnote(Color.White.copy(alpha = 0.62f), tabular = true),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(10.dp))
                // Official M3 Expressive ButtonGroup for Save + Cancel with automatic neighbor morphing!
                ButtonGroup(
                    overflowIndicator = {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio
                ) {
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onSave,
                                interactionSource = saveInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primaryBtnBg,
                                    contentColor = palette.primaryBtnText
                                ),
                                contentPadding = PaddingValues(horizontal = 22.dp),
                                modifier = Modifier
                                    .height(56.dp)
                                    .animateWidth(saveInteraction)
                                    .instantPress(saveInteraction)
                            ) {
                                Text("Save", style = AppText.headline(palette.primaryBtnText))
                            }
                        },
                        menuContent = {}
                    )
                    customItem(
                        buttonGroupContent = {
                            FilledTonalIconButton(
                                onClick = onCancel,
                                interactionSource = cancelInteraction,
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (palette.isDark) palette.secondaryBtnBg else Color.White.copy(alpha = 0.14f),
                                    contentColor = palette.secondaryBtnContent
                                ),
                                modifier = Modifier
                                    .size(56.dp)
                                    .animateWidth(cancelInteraction)
                                    .instantPress(cancelInteraction)
                            ) {
                                Text("✕", style = AppText.symbol(19f, palette.secondaryBtnContent))
                            }
                        },
                        menuContent = {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AssistantSettingsSheet(
    initialSettings: AssistantSettings,
    cornerRadius: Dp,
    onLivePreview: (AssistantSettings) -> Unit,
    onDismiss: () -> Unit,
    onSave: (AssistantSettings) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf(initialSettings) }
    val scrollState = rememberScrollState()
    val blurProgress by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }
    val palette = LocalTouchPalette.current

    fun updateDraft(next: AssistantSettings) {
        draft = next
        onLivePreview(next)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = 0.50f),
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) }
    ) {
        Surface(
            color = palette.sheetBg,
            shape = RoundedCornerShape(cornerRadius),
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                .height(630.dp)
        ) {
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(top = 118.dp, start = 20.dp, end = 20.dp, bottom = 28.dp)
                ) {
                    Text(
                        text = "APPEARANCE",
                        style = AppText.sectionHeader(),
                        modifier = Modifier.padding(start = 14.dp, top = 4.dp, bottom = 8.dp)
                    )
                    ThemeModeOptionRow(
                        selected = draft.themeMode,
                        isFirst = true,
                        isLast = false,
                        onSelect = { updateDraft(draft.copy(themeMode = it)) }
                    )
                    Spacer(Modifier.height(3.dp))
                    SegmentOptionCard(
                        icon = Icons.Rounded.TouchApp,
                        iconTint = Color(0xFFF3ECD2),
                        title = "Bubble size",
                        subtitle = "Floating button diameter on screen",
                        options = listOf("small" to "Small", "medium" to "Medium", "large" to "Large"),
                        selected = draft.bubbleSize,
                        isFirst = false,
                        isLast = false,
                        onSelect = { updateDraft(draft.copy(bubbleSize = it)) }
                    )
                    Spacer(Modifier.height(3.dp))
                    SegmentOptionCard(
                        icon = Icons.Rounded.Palette,
                        iconTint = Color(0xFFDDD8F8),
                        title = "Radial hub theme",
                        subtitle = "Surface style for the floating overlay",
                        options = listOf("dark" to "Dark", "blue" to "Blue", "light" to "Light"),
                        selected = draft.hubTheme,
                        isFirst = false,
                        isLast = false,
                        onSelect = { updateDraft(draft.copy(hubTheme = it)) }
                    )
                    Spacer(Modifier.height(3.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp, 6.dp, 24.dp, 24.dp))
                            .background(palette.sheetRowRest)
                            .padding(start = 16.dp, end = 16.dp, top = 13.dp, bottom = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Opacity, contentDescription = null, tint = Color(0xFFD2EAF8), modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Bubble opacity", style = AppText.listRow(Color.White), modifier = Modifier.weight(1f))
                            Text("${(draft.idleOpacity * 100).roundToInt()}%", style = AppText.footnote(Color.White.copy(alpha = 0.68f), tabular = true))
                        }
                        Slider(
                            value = draft.idleOpacity,
                            onValueChange = { updateDraft(draft.copy(idleOpacity = it)) },
                            valueRange = 0.4f..1.0f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                            )
                        )
                    }

                    Text(
                        text = "BEHAVIOR",
                        style = AppText.sectionHeader(),
                        modifier = Modifier.padding(start = 14.dp, top = 24.dp, bottom = 8.dp)
                    )
                    ToggleOptionRow(
                        icon = Icons.Rounded.Dock,
                        iconTint = Color(0xFFD5EDE2),
                        title = "Snap to edge",
                        subtitle = "Dock the bubble to the nearest screen side",
                        checked = draft.snapToEdge,
                        isFirst = true,
                        isLast = false,
                        onToggle = { updateDraft(draft.copy(snapToEdge = it)) }
                    )
                    Spacer(Modifier.height(3.dp))
                    ToggleOptionRow(
                        icon = Icons.Rounded.Vibration,
                        iconTint = Color(0xFFF0D9E8),
                        title = "Haptic feedback",
                        subtitle = "Subtle vibration when tapping shortcuts",
                        checked = draft.haptics,
                        isFirst = false,
                        isLast = false,
                        onToggle = { updateDraft(draft.copy(haptics = it)) }
                    )
                    Spacer(Modifier.height(3.dp))
                    ToggleOptionRow(
                        icon = Icons.Rounded.Brightness4,
                        iconTint = Color(0xFFF2DFD3),
                        title = "Auto-dim when idle",
                        subtitle = "Fade the floating bubble when unused",
                        checked = draft.autoDim,
                        isFirst = false,
                        isLast = true,
                        onToggle = { updateDraft(draft.copy(autoDim = it)) }
                    )
                    Text(
                        text = "Changes preview live on your running floating assistant.",
                        style = AppText.footnote(Color.White.copy(alpha = 0.56f)),
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp)
                    )

                    val sheetContext = LocalContext.current
                    var legalDialogType by remember { mutableStateOf<String?>(null) }
                    val appVersion = remember {
                        try {
                            val pkg = sheetContext.packageManager.getPackageInfo(sheetContext.packageName, 0)
                            pkg.versionName ?: "1.0.0"
                        } catch (_: Exception) {
                            "1.0.0"
                        }
                    }

                    fun openEmail(subject: String, body: String) {
                        val uri = Uri.parse(
                            "mailto:support@nimoapp.dev?subject=${Uri.encode(subject)}&body=${Uri.encode(body)}"
                        )
                        try {
                            sheetContext.startActivity(Intent(Intent.ACTION_SENDTO, uri))
                        } catch (_: Exception) {
                        }
                    }

                    Text(
                        text = "FEEDBACK",
                        style = AppText.sectionHeader(),
                        modifier = Modifier.padding(start = 14.dp, top = 24.dp, bottom = 8.dp)
                    )
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.Lightbulb,
                        iconTint = Color(0xFFFFD60A),
                        title = "Suggest a feature",
                        subtitle = "",
                        isFirst = true,
                        isLast = false
                    ) {
                        openEmail(
                            subject = "Nimo — Feature Suggestion",
                            body = "Hi Nimo team,\n\nI'd love to suggest a feature:\n\n"
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.BugReport,
                        iconTint = Color(0xFFFF5C5C),
                        title = "Report an issue",
                        subtitle = "",
                        isFirst = false,
                        isLast = true
                    ) {
                        openEmail(
                            subject = "Nimo — Issue Report",
                            body = "Device: ${Build.MODEL}\nAndroid: ${Build.VERSION.RELEASE}\nApp: Nimo v$appVersion\n\nWhat happened:\n"
                        )
                    }

                    Text(
                        text = "LEGAL",
                        style = AppText.sectionHeader(),
                        modifier = Modifier.padding(start = 14.dp, top = 24.dp, bottom = 8.dp)
                    )
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.Description,
                        iconTint = Color(0xFF38BDF8),
                        title = "Terms of service",
                        subtitle = "",
                        isFirst = true,
                        isLast = false
                    ) { legalDialogType = "terms" }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.PrivacyTip,
                        iconTint = Color(0xFF34D399),
                        title = "Privacy policy",
                        subtitle = "",
                        isFirst = false,
                        isLast = true
                    ) { legalDialogType = "privacy" }

                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Nimo v$appVersion",
                        style = AppText.footnote(Color.White.copy(alpha = 0.45f), tabular = true),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (legalDialogType != null) {
                        val isPrivacy = legalDialogType == "privacy"
                        Dialog(onDismissRequest = { legalDialogType = null }) {
                            Surface(
                                color = palette.dialogBg,
                                shape = RoundedCornerShape(28.dp),
                                tonalElevation = 8.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (isPrivacy) "Privacy Policy" else "Terms of Service",
                                        style = AppText.headline(Color.White),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        text = if (isPrivacy) {
                                            "Nimo runs 100% locally on your device. It does not collect, store, or transmit personal data, screen content, or accessibility events. Accessibility access is used strictly to perform system actions when you tap a shortcut."
                                        } else {
                                            "Nimo is provided as-is to offer quick floating shortcuts to standard Android system actions. You can enable, customize, or disable Nimo and its permissions at any time in Android System Settings."
                                        },
                                        style = AppText.footnote(Color.White.copy(alpha = 0.78f)),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(20.dp))
                                    val closeInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = { legalDialogType = null },
                                        interactionSource = closeInteraction,
                                        shapes = ButtonDefaults.shapes(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.primaryBtnBg,
                                            contentColor = palette.primaryBtnText
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .instantPress(closeInteraction)
                                    ) {
                                        Text("Done", style = AppText.footnote(palette.primaryBtnText, emphasized = true))
                                    }
                                }
                            }
                        }
                    }
                }

                SheetLargeHeader(
                    title = "ASSISTANT",
                    subtitle = "Overlay & behavior",
                    blurProgressProvider = { (scrollState.value / 90f).coerceIn(0f, 1f) },
                    onSave = { onSave(draft) },
                    onCancel = onDismiss,
                    modifier = Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ThemeModeOptionRow(
    selected: String,
    isFirst: Boolean,
    isLast: Boolean,
    onSelect: (String) -> Unit
) {
    val palette = LocalTouchPalette.current
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 24.dp else 6.dp,
        topEnd = if (isFirst) 24.dp else 6.dp,
        bottomStart = if (isLast) 24.dp else 6.dp,
        bottomEnd = if (isLast) 24.dp else 6.dp
    )
    val options = remember {
        listOf(
            Triple("light", Icons.Rounded.LightMode, "Light mode"),
            Triple("dark", Icons.Rounded.DarkMode, "Dark mode"),
            Triple("system", Icons.Rounded.BrightnessAuto, "System theme")
        )
    }
    val interactions = remember { List(3) { MutableInteractionSource() } }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.sheetRowRest)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Contrast,
            contentDescription = null,
            tint = Color(0xFFD6E4FA),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "App theme",
            style = AppText.listRow(Color.White),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.width(10.dp))

        // Single-row icon-only M3 Expressive connected ButtonGroup (Light / Dark / System)
        ButtonGroup(
            overflowIndicator = {},
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            expandedRatio = ButtonGroupDefaults.ExpandedRatio
        ) {
            options.forEachIndexed { idx, (value, icon, desc) ->
                val isChecked = selected == value
                val interaction = interactions[idx]
                customItem(
                    buttonGroupContent = {
                        ToggleButton(
                            checked = isChecked,
                            onCheckedChange = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelect(value)
                            },
                            interactionSource = interaction,
                            shapes = when (idx) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            colors = ToggleButtonDefaults.colors(
                                containerColor = if (palette.isDark) palette.sheetRowPressed else Color.White.copy(alpha = 0.10f),
                                contentColor = Color.White.copy(alpha = 0.85f),
                                checkedContainerColor = palette.primaryBtnBg,
                                checkedContentColor = palette.primaryBtnText
                            ),
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier
                                .width(44.dp)
                                .height(40.dp)
                                .animateWidth(interaction)
                                .instantPress(interaction)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = desc,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    },
                    menuContent = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SegmentOptionCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    options: List<Pair<String, String>>,
    selected: String,
    isFirst: Boolean,
    isLast: Boolean,
    onSelect: (String) -> Unit
) {
    val palette = LocalTouchPalette.current
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 24.dp else 6.dp,
        topEnd = if (isFirst) 24.dp else 6.dp,
        bottomStart = if (isLast) 24.dp else 6.dp,
        bottomEnd = if (isLast) 24.dp else 6.dp
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(palette.sheetRowRest)
            .padding(horizontal = 16.dp, vertical = 13.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title, style = AppText.listRow(Color.White))
        }
        Spacer(Modifier.height(2.dp))
        Text(subtitle, style = AppText.footnote(Color.White.copy(alpha = 0.62f)))
        Spacer(Modifier.height(12.dp))

        // Official Material 3 Expressive connected ButtonGroup with native neighbor-pushing!
        val interactions = remember(options.size) { List(options.size) { MutableInteractionSource() } }
        ButtonGroup(
            overflowIndicator = {},
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            expandedRatio = ButtonGroupDefaults.ExpandedRatio,
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEachIndexed { idx, (value, label) ->
                val isChecked = selected == value
                val interaction = interactions[idx]
                customItem(
                    buttonGroupContent = {
                        ToggleButton(
                            checked = isChecked,
                            onCheckedChange = { onSelect(value) },
                            interactionSource = interaction,
                            shapes = when (idx) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                options.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            },
                            colors = ToggleButtonDefaults.colors(
                                containerColor = if (palette.isDark) palette.sheetRowPressed else Color.White.copy(alpha = 0.10f),
                                contentColor = Color.White.copy(alpha = 0.85f),
                                checkedContainerColor = palette.primaryBtnBg,
                                checkedContentColor = palette.primaryBtnText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .animateWidth(interaction)
                                .instantPress(interaction)
                        ) {
                            Text(
                                text = label,
                                style = AppText.footnote(
                                    color = if (isChecked) palette.primaryBtnText else Color.White.copy(alpha = 0.88f),
                                    emphasized = true
                                ),
                                maxLines = 1
                            )
                        }
                    },
                    menuContent = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ToggleOptionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    var pressed by remember { mutableStateOf(false) }
    val palette = LocalTouchPalette.current
    val pressProgress = animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = ExpressiveFluidSpring,
        label = "tgPress"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .instantPress(interaction) { pressed = it }
            .expressiveRowSurface(
                pressProgress = pressProgress,
                restTopRadius = if (isFirst) 24.dp else 6.dp,
                restBottomRadius = if (isLast) 24.dp else 6.dp,
                restColor = if (checked) palette.sheetRowSelected else palette.sheetRowRest,
                pressedColor = palette.sheetRowPressed
            )
            .clickable(interactionSource = interaction, indication = null) { onToggle(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(10.dp))
                Text(title, style = AppText.listRow(Color.White))
            }
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = AppText.footnote(Color.White.copy(alpha = 0.62f)))
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = Color.White.copy(alpha = 0.78f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.14f)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccessibilityDisclosureDialog(
    onDismiss: () -> Unit,
    onAgree: () -> Unit
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val dialogScale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.86f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "dlgScale"
    )
    val dialogAlpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "dlgAlpha"
    )

    val palette = LocalTouchPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
    ) {
        Surface(
            color = palette.dialogBg,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp,
            modifier = Modifier.graphicsLayer {
                scaleX = dialogScale
                scaleY = dialogScale
                alpha = dialogAlpha
            }
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(Scallop8Shape)
                        .background(Color(0xFFF3ECD2)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AccessibilityNew,
                        contentDescription = null,
                        tint = Color(0xFF3D3418),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Why Nimo needs Accessibility access",
                    style = AppText.headline(Color.White),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Nimo uses Android Accessibility actions only when you tap a shortcut. This lets it perform actions such as Home, Back, screenshot, lock screen, notifications and opening the power menu. The service does not read screen content, inspect app text, record accessibility events or send this information anywhere. You can turn the service off at any time in Android Settings.",
                    style = AppText.footnote(Color.White.copy(alpha = 0.78f)),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(22.dp))

                val noInteraction = remember { MutableInteractionSource() }
                val yesInteraction = remember { MutableInteractionSource() }

                ButtonGroup(
                    overflowIndicator = {},
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onDismiss,
                                interactionSource = noInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.12f),
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .animateWidth(noInteraction)
                                    .instantPress(noInteraction)
                            ) {
                                Text("Not now", style = AppText.footnote(Color.White, emphasized = true))
                            }
                        },
                        menuContent = {}
                    )
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onAgree,
                                interactionSource = yesInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .animateWidth(yesInteraction)
                                    .instantPress(yesInteraction)
                            ) {
                                Text(
                                    "Agree",
                                    style = AppText.footnote(palette.onAccent, emphasized = true)
                                )
                            }
                        },
                        menuContent = {}
                    )
                }
            }
        }
    }
}
