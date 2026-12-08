package dev.abinandhan.nimo.ui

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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Splitscreen
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.asImageBitmap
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import dev.abinandhan.nimo.AssistantRepo
import dev.abinandhan.nimo.AssistantSettings
import dev.abinandhan.nimo.Analytics
import dev.abinandhan.nimo.CrashRecovery
import dev.abinandhan.nimo.InstalledApp
import dev.abinandhan.nimo.R
import dev.abinandhan.nimo.Suggestion
import dev.abinandhan.nimo.SuggestionsRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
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

/**
 * Spacing hierarchy used across every sheet:
 * 3dp between rows of the same group, 8dp between a header/footnote and its content,
 * 24dp between separate sections.
 */
private val SectionGap = 24.dp

private val allShortcuts = listOf(
    ShortcutDef("lock", "Lock", "Put your phone to sleep instantly", Icons.Rounded.Lock, null, Color(0xFFDDD8F8), Color(0xFF2A2256), Color(0xFFC084FC)),
    ShortcutDef("back", "Back", "Navigate back in any app", null, "←", Color(0xFFF2DFD3), Color(0xFF462818), Color(0xFFFF9F0A)),
    ShortcutDef("recents", "Recent", "Open the app switcher", Icons.Rounded.Apps, null, Color(0xFFD4E6FA), Color(0xFF153359), Color(0xFF2DD4BF)),
    ShortcutDef("screenshot", "Screenshot", "Capture screen without overlay", Icons.Rounded.ScreenshotMonitor, null, Color(0xFFF0D9E8), Color(0xFF462238), Color(0xFFFF4D9E)),
    ShortcutDef("screen_off", "Screen Blackout", "Black out the screen, hold 3s to remove", Icons.Rounded.DarkMode, null, Color(0xFFD6E4FA), Color(0xFF132D54), Color(0xFF818CF8)),
    ShortcutDef("torch", "Flashlight", "Toggle camera torch on or off", Icons.Rounded.FlashlightOn, null, Color(0xFFF3ECD2), Color(0xFF3D3418), Color(0xFFFFD60A)),
    ShortcutDef("power", "Power Menu", "Open Android system power controls", Icons.Rounded.PowerSettingsNew, null, Color(0xFFD2EAF8), Color(0xFF12364C), Color(0xFFFF5C5C)),
    ShortcutDef("auto_brightness", "Auto Brightness", "Toggle adaptive screen brightness", Icons.Rounded.BrightnessAuto, null, Color(0xFFF5EDD4), Color(0xFF3F3412), Color(0xFFFBBF24)),
    ShortcutDef("auto_rotate", "Auto Rotate", "Toggle screen auto-rotation", Icons.Rounded.ScreenRotation, null, Color(0xFFD2EEF2), Color(0xFF0E3B42), Color(0xFF22D3EE)),
    ShortcutDef("volume_up", "Volume +", "Increase media volume", Icons.Rounded.VolumeUp, null, Color(0xFFD5EDE2), Color(0xFF173B2E), Color(0xFF34D399)),
    ShortcutDef("volume_down", "Volume -", "Decrease media volume", Icons.Rounded.VolumeDown, null, Color(0xFFE7DBF5), Color(0xFF331F4C), Color(0xFF38BDF8)),
    ShortcutDef("volume_mute", "Mute Volume", "Mute or unmute media audio", Icons.Rounded.VolumeOff, null, Color(0xFFE6DCF6), Color(0xFF311E50), Color(0xFF818CF8))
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
    var accessibilityConnected by remember { mutableStateOf(AssistantRepo.isAccessibilityConnected()) }
    var overlayGranted by remember { mutableStateOf(AssistantRepo.hasOverlayPermission(context)) }
    var assistantRunning by remember { mutableStateOf(AssistantRepo.isOverlayRunning()) }
    var pendingStartAfterPermission by remember { mutableStateOf(false) }
    var awaitingAccessibilityReturn by remember { mutableStateOf(false) }

    var ringActions by remember { mutableStateOf(AssistantRepo.getRingActions(context)) }
    var assistantSettings by remember { mutableStateOf(AssistantRepo.getSettings(context)) }

    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showAssistantSheet by remember { mutableStateOf(false) }
    var showDisclosureDialog by remember { mutableStateOf(false) }
    var showAccessibilityHelpDialog by remember { mutableStateOf(false) }
    var showAnalyticsConsent by remember { mutableStateOf(!Analytics.consentAsked(context)) }
    var lastCrashSummary by remember { mutableStateOf<String?>(null) }
    var appResumed by remember { mutableStateOf(true) }

    var toastText by remember { mutableStateOf<String?>(null) }
    var lastToastText by remember { mutableStateOf("") }
    var toastSuccess by remember { mutableStateOf(false) }
    var toastError by remember { mutableStateOf(false) }

    fun showToast(message: String, isSuccess: Boolean = false, isError: Boolean = false) {
        lastToastText = message
        toastText = message
        toastSuccess = isSuccess
        toastError = isError
    }

    LaunchedEffect(Unit) {
        val crashNote = CrashRecovery.consumeLastCrash(context)
        if (crashNote != null) {
            showToast(
                "Nimo recovered from an issue. Use Settings → Restart & reset if needed.",
                isError = true
            )
        }
        AssistantRepo.trackAppVersion(context)?.let { (previous, current) ->
            showToast("Nimo updated from v$previous to v$current.", isSuccess = true)
        }
    }

    LaunchedEffect(toastText) {
        if (toastText != null) {
            delay(if (toastError) 3600L else 2200L)
            toastText = null
        }
    }

    fun refreshStatus() {
        val prevAcc = accessibilityEnabled
        val prevOv = overlayGranted
        val acc = AssistantRepo.isAccessibilityEnabled(context)
        val accConn = AssistantRepo.isAccessibilityConnected()
        val ov = AssistantRepo.hasOverlayPermission(context)
        var running = AssistantRepo.isOverlayRunning()
        var autoStarted = false

        if (!prevAcc && acc) {
            Analytics.track(context, "permission_granted", mapOf("permission" to "accessibility"))
        }
        if (!prevOv && ov) {
            Analytics.track(context, "permission_granted", mapOf("permission" to "overlay"))
        }

        if (awaitingAccessibilityReturn) {
            awaitingAccessibilityReturn = false
            if (!acc) {
                Analytics.track(context, "permission_denied", mapOf("permission" to "accessibility"))
                showToast(
                    "Accessibility wasn’t enabled. Allow Restricted settings in App Info if greyed out.",
                    isError = true
                )
            }
        }

        if (pendingStartAfterPermission) {
            if (acc && ov && !running) {
                pendingStartAfterPermission = false
                running = AssistantRepo.startOverlay(context)
                autoStarted = running
                if (!running) {
                    showToast(
                        "Couldn’t start Nimo on this phone. Try Restart & reset in Settings.",
                        isError = true
                    )
                }
            } else if (!acc && !ov) {
                pendingStartAfterPermission = false
            }
        }
        accessibilityEnabled = acc
        accessibilityConnected = accConn
        overlayGranted = ov
        assistantRunning = running && acc && ov
        if (autoStarted) {
            showToast("Floating assistant is running.", isSuccess = true)
        } else if (acc && !accConn && !awaitingAccessibilityReturn) {
            showToast(
                "Accessibility stopped by Android. Toggle Nimo off & on in Settings.",
                isError = true
            )
        }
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
                .fillMaxHeight()
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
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
                                            Analytics.track(context, "permission_denied", mapOf("permission" to "overlay"))
                                            AssistantRepo.openOverlaySettings(context)
                                        } else if (!accessibilityEnabled) {
                                            pendingStartAfterPermission = true
                                            Analytics.track(context, "permission_denied", mapOf("permission" to "accessibility"))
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
                    subtitle = if (accessibilityEnabled && !accessibilityConnected)
                        "Service disconnected by Android — tap to toggle off & back on"
                    else
                        "Screenshot, lock, Home, Back & system actions",
                    granted = accessibilityEnabled && accessibilityConnected,
                    warning = accessibilityEnabled && !accessibilityConnected,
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
                MorphingTopBarLogo(
                    palette = palette,
                    active = appResumed && !showCustomizeSheet && !showAssistantSheet && !showDisclosureDialog
                )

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

        // M3 Expressive Floating Pill Toast (Success / Info / Error states)
        PlateLiftToast(
            visible = toastText != null,
            text = lastToastText,
            isSuccess = toastSuccess,
            isError = toastError,
            containerColor = if (toastError) MaterialTheme.colorScheme.errorContainer else palette.toastBg,
            contentColor = if (toastError) MaterialTheme.colorScheme.onErrorContainer else palette.toastContent,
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
                Analytics.track(context, "shortcut_customized", mapOf("count" to updated.size))
                ringActions = updated
                showCustomizeSheet = false
                showToast("Assistant shortcuts updated (${updated.size} actions).", isSuccess = true)
            }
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
                val changed = buildList {
                    if (updated.themeMode != assistantSettings.themeMode) add("theme")
                    if (updated.bubbleSize != assistantSettings.bubbleSize) add("bubble_size")
                    if (updated.idleOpacity != assistantSettings.idleOpacity) add("idle_opacity")
                    if (updated.hubTheme != assistantSettings.hubTheme) add("hub_theme")
                    if (updated.snapToEdge != assistantSettings.snapToEdge) add("snap_to_edge")
                    if (updated.haptics != assistantSettings.haptics) add("haptics")
                    if (updated.autoDim != assistantSettings.autoDim) add("auto_dim")
                    if (updated.analyticsEnabled != assistantSettings.analyticsEnabled) add("analytics")
                }
                if (changed.isNotEmpty() && updated.analyticsEnabled) {
                    Analytics.track(context, "settings_changed", mapOf("changed" to changed.joinToString(",")))
                }
                AssistantRepo.setSettings(context, updated)
                assistantSettings = updated
                onThemeModeChanged(updated.themeMode)
                showAssistantSheet = false
                showToast("Assistant settings saved.", isSuccess = true)
            },
            onRepairAssistant = {
                val repaired = AssistantRepo.repairOverlay(context)
                refreshStatus()
                showAssistantSheet = false
                showToast(
                    if (repaired) "Assistant restarted and position reset."
                    else "Enable Display over other apps first.",
                    isSuccess = repaired
                )
            },
            onOpenRestrictedHelp = {
                showAssistantSheet = false
                showAccessibilityHelpDialog = true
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
                awaitingAccessibilityReturn = true
                if (!AssistantRepo.openAccessibilitySettings(context)) {
                    awaitingAccessibilityReturn = false
                    showToast("Couldn’t open Accessibility Settings on this phone.", isError = true)
                }
            }
        )
    }

    // Sad-path #1: Accessibility Restricted Settings / Troubleshooter Dialog
    if (showAccessibilityHelpDialog) {
        AccessibilityTroubleDialog(
            onOpenAppInfo = {
                showAccessibilityHelpDialog = false
                if (!AssistantRepo.openAppInfo(context)) {
                    showToast("Open System Settings → Apps → Nimo manually.")
                }
            },
            onTryAccessibilityAgain = {
                showAccessibilityHelpDialog = false
                AssistantRepo.openAccessibilitySettings(context)
            },
            onDismiss = { showAccessibilityHelpDialog = false }
        )
    }

    // Sad-path #2: Crash Recovery Dialog after an unexpected OEM/device bug
    val crashNote = lastCrashSummary
    if (crashNote != null) {
        CrashRecoveryDialog(
            crashSummary = crashNote,
            onReport = {
                val log = CrashRecovery.readCrashLog(context)
                val body = buildString {
                    appendLine("Nimo crash diagnostic")
                    appendLine("App version: v${AssistantRepo.getAppVersion(context)}")
                    appendLine()
                    appendLine("Summary: $crashNote")
                    appendLine()
                    if (log.isNotBlank()) {
                        appendLine("Crash log (last entries):")
                        appendLine(log.takeLast(8000))
                    }
                    appendLine()
                    appendLine("What I was doing:")
                }
                val uri = Uri.parse(
                    "mailto:abinandhan.babu@gmail.com?subject=${Uri.encode("Nimo — Crash Report v${AssistantRepo.getAppVersion(context)}")}&body=${Uri.encode(body)}"
                )
                try { context.startActivity(Intent(Intent.ACTION_SENDTO, uri)) } catch (_: Exception) {}
                lastCrashSummary = null
            },
            onDismiss = { lastCrashSummary = null }
        )
    }

    // First-run analytics consent (opt-in)
    if (showAnalyticsConsent) {
        AnalyticsConsentDialog(
            onAllow = {
                Analytics.recordConsent(context, true)
                assistantSettings = assistantSettings.copy(analyticsEnabled = true)
                showAnalyticsConsent = false
            },
            onDecline = {
                Analytics.recordConsent(context, false)
                assistantSettings = assistantSettings.copy(analyticsEnabled = false)
                showAnalyticsConsent = false
            }
        )
    }
}

@Composable
internal fun VibrantBackdrop() {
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

private class M3MorphShape(
    private val morph: Morph,
    private val progressProvider: () -> Float,
    private val rotationProvider: () -> Float
) : Shape {
    private val androidPath = android.graphics.Path()
    private val gMatrix = android.graphics.Matrix()

    override fun createOutline(
        size: androidx.compose.ui.geometry.Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        androidPath.rewind()
        morph.toPath(progressProvider().coerceIn(0f, 1f), androidPath)
        gMatrix.reset()
        gMatrix.postScale(size.width, size.height)
        val rot = rotationProvider()
        if (rot != 0f) {
            gMatrix.postRotate(rot, size.width / 2f, size.height / 2f)
        }
        androidPath.transform(gMatrix)
        return Outline.Generic(androidPath.asComposePath())
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun MorphingTopBarLogo(
    palette: TouchUiPalette,
    active: Boolean
) {
    val haptics = LocalHapticFeedback.current
    val shapes = remember {
        listOf(
            MaterialShapes.Circle,
            MaterialShapes.Cookie9Sided,
            MaterialShapes.Clover4Leaf,
            MaterialShapes.SoftBurst,
            MaterialShapes.Sunny,
            MaterialShapes.Square
        )
    }
    var fromIdx by remember { mutableStateOf(0) }
    var toIdx by remember { mutableStateOf(1) }
    var baseRotation by remember { mutableStateOf(0f) }
    var boostNext by remember { mutableStateOf(false) }
    val morphProgress = remember { Animatable(0f) }

    val currentMorph = remember(fromIdx, toIdx) {
        Morph(shapes[fromIdx], shapes[toIdx])
    }

    // Continuous fluid M3 Expressive morph — reads progress in graphicsLayer (zero per-frame recomposition)
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        while (true) {
            val next = (toIdx + 1) % shapes.size
            val duration = if (boostNext) 320 else 580
            boostNext = false
            morphProgress.snapTo(0f)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = duration,
                    easing = androidx.compose.animation.core.EaseInOutCubic
                )
            )
            fromIdx = toIdx
            toIdx = next
            baseRotation = (baseRotation + 45f) % 360f
            morphProgress.snapTo(0f)
        }
    }

    val morphShape = remember(currentMorph, baseRotation) {
        M3MorphShape(
            morph = currentMorph,
            progressProvider = { morphProgress.value },
            rotationProvider = { baseRotation + morphProgress.value.coerceIn(0f, 1f) * 45f }
        )
    }

    Box(
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer {
                val p = morphProgress.value.coerceIn(0f, 1f)
                val s = 1f + 0.04f * sin(p * Math.PI).toFloat()
                scaleX = s
                scaleY = s
                shape = morphShape
                clip = true
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                boostNext = true
            }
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
                drawCircle(
                    color = cs.primary.copy(alpha = 0.48f),
                    radius = innerR,
                    center = Offset(cx, cy),
                    style = Stroke(width = minDim * 0.055f)
                )
                drawArc(
                    color = cs.primary.copy(alpha = 0.28f),
                    startAngle = 90f,
                    sweepAngle = 292f,
                    useCenter = false,
                    topLeft = Offset(cx - outerR, cy - outerR),
                    size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = minDim * 0.12f, cap = StrokeCap.Round)
                )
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
}

@Composable
private fun PlateLiftToast(
    visible: Boolean,
    text: String,
    isSuccess: Boolean,
    isError: Boolean = false,
    containerColor: Color,
    contentColor: Color = Color.White,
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
    val borderColor = contentColor.copy(alpha = 0.14f)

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
                    .background(
                        when {
                            isError -> Color(0xFFFFB4AB)
                            isSuccess -> Color(0xFFD5EDE2)
                            else -> Color(0xFFD2EAF8)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isError -> Text("!", style = AppText.symbol(14f, Color(0xFF690005)))
                    isSuccess -> Text("✓", style = AppText.symbol(13f, Color(0xFF173B2E)))
                    else -> Icon(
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
                style = AppText.footnote(contentColor, emphasized = true)
            )
        }
    }
}

@Composable
internal fun ProgressiveBlurHeader(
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
    warning: Boolean = false,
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
            targetState = if (warning) "!" else if (granted) "✓" else "›",
            transitionSpec = {
                (scaleIn(ExpressiveFluidSpring, initialScale = 0.5f) + fadeIn(effectsFloat))
                    .togetherWith(scaleOut(ExpressiveFluidSpring, targetScale = 0.5f) + fadeOut(effectsFloat))
            },
            label = "permCheck"
        ) { sym ->
            Text(
                text = sym,
                style = AppText.symbol(
                    17f,
                    when (sym) {
                        "✓" -> Color(0xFFD5EDE2)
                        "!" -> Color(0xFFFFD60A)
                        else -> Color.White.copy(alpha = 0.85f)
                    }
                )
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
    onSave: (List<String>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    val context = LocalContext.current
    val allowedIds = remember { allShortcuts.map { it.id }.toSet() }
    val draft = remember {
        mutableStateListOf<String>().apply {
            val cleaned = initialSelection.filter { it in allowedIds || it.startsWith("app:") }
            addAll(if (cleaned.isNotEmpty()) cleaned else AssistantRepo.defaultRingActions)
        }
    }
    var showAppPicker by remember { mutableStateOf(false) }
    var sheetToastText by remember { mutableStateOf<String?>(null) }
    var lastSheetToastText by remember { mutableStateOf("") }
    LaunchedEffect(sheetToastText) {
        if (sheetToastText != null) {
            delay(2200)
            sheetToastText = null
        }
    }
    fun showSheetToast(msg: String) {
        lastSheetToastText = msg
        sheetToastText = msg
    }
    val listState = rememberLazyListState()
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
            shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxHeight(0.92f)
        ) {
            Box(Modifier.fillMaxSize()) {
                val activeItems = draft.mapNotNull { id ->
                    if (id.startsWith("app:")) {
                        val pkg = id.removePrefix("app:")
                        ShortcutDef(
                            id = id,
                            label = AssistantRepo.getAppLabel(context, pkg),
                            subtitle = "Custom app",
                            icon = Icons.Rounded.Apps,
                            alloSymbol = null,
                            tonedBg = Color(0xFFD4E6FA),
                            tonedFg = Color(0xFF153359),
                            brightColor = Color(0xFF60A5FA)
                        )
                    } else {
                        allShortcuts.firstOrNull { it.id == id }
                    }
                }
                val inactiveItems = allShortcuts.filter { fn -> fn.id !in draft }

                val itemPlacementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
                val itemFadeSpec = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

                LazyColumn(
                    state = listState,
                    contentPadding = PaddingValues(top = 118.dp, start = 20.dp, end = 20.dp, bottom = 28.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(key = "hdr_arrange") {
                        Text(
                            text = "ARRANGE MENU",
                            style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                            modifier = Modifier.padding(start = 14.dp, bottom = 8.dp)
                        )
                    }
                    item(key = "card_arrange_hub") {
                        RadialHubArrangeCard(
                            activeItems = activeItems,
                            onSwap = { fromIdx, toIdx ->
                                if (fromIdx in draft.indices && toIdx in draft.indices && fromIdx != toIdx) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val tmp = draft[fromIdx]
                                    draft[fromIdx] = draft[toIdx]
                                    draft[toIdx] = tmp
                                }
                            }
                        )
                        Spacer(Modifier.height(SectionGap))
                    }

                    item(key = "hdr_active") {
                        Row(
                            modifier = Modifier
                                .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("ACTIVE", style = AppText.sectionHeader(palette.sheetOnSurfaceVariant))
                            Text("${activeItems.size}/6", style = AppText.sectionHeader(palette.sheetOnSurfaceVariant))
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
                            style = AppText.footnote(palette.sheetOnSurfaceVariant),
                            modifier = Modifier
                                .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                .padding(start = 14.dp, end = 14.dp, top = 8.dp)
                        )
                    }

                    if (inactiveItems.isNotEmpty()) {
                        item(key = "hdr_inactive") {
                            Text(
                                text = "NOT ACTIVE",
                                style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                                modifier = Modifier
                                    .animateItem(fadeInSpec = itemFadeSpec, placementSpec = itemPlacementSpec, fadeOutSpec = itemFadeSpec)
                                    .padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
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
                                            showSheetToast("All 6 slots are full. Remove one to add another.")
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item(key = "hdr_custom_apps") {
                        Text(
                            text = "CUSTOM APPS",
                            style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                            modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                        )
                    }
                    item(key = "row_assign_app") {
                        SheetSystemSettingRow(
                            icon = Icons.Rounded.Apps,
                            iconTint = if (palette.isDark) Color(0xFF60A5FA) else Color(0xFF0A74FF),
                            title = "Assign custom app",
                            subtitle = "Launch any installed app from Nimo",
                            isFirst = true,
                            isLast = true
                        ) { showAppPicker = true }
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

                PlateLiftToast(
                    visible = sheetToastText != null,
                    text = lastSheetToastText,
                    isSuccess = false,
                    containerColor = palette.toastBg,
                    contentColor = palette.toastContent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                )
            }
        }
    }

    if (showAppPicker) {
        CustomAppPickerDialog(
            selectedIds = draft,
            onToggleApp = { pkg ->
                val key = "app:$pkg"
                if (key in draft) {
                    if (draft.size > 1) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        draft.remove(key)
                    }
                    true
                } else if (draft.size < 6) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    draft.add(key)
                    true
                } else {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    false
                }
            },
            onDismiss = { showAppPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomAppPickerDialog(
    selectedIds: List<String>,
    onToggleApp: (String) -> Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTouchPalette.current
    val appListState = rememberLazyListState()
    var apps by remember { mutableStateOf<List<InstalledApp>?>(null) }
    var pickerToastText by remember { mutableStateOf<String?>(null) }
    var lastPickerToastText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { AssistantRepo.getInstalledApps(context) }
    }
    LaunchedEffect(pickerToastText) {
        if (pickerToastText != null) {
            delay(2200)
            pickerToastText = null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.dialogBg,
            shape = RoundedCornerShape(30.dp),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .fillMaxHeight(0.9f)
                .heightIn(max = 620.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val list = apps
                if (list == null) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Loading apps…", style = AppText.footnote(palette.sheetOnSurfaceVariant))
                    }
                } else {
                    LazyColumn(
                        state = appListState,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        contentPadding = PaddingValues(top = 80.dp, bottom = 86.dp, start = 16.dp, end = 16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(list.size, key = { list[it].packageName }) { idx ->
                            val app = list[idx]
                            val isSelected = "app:${app.packageName}" in selectedIds
                            val isFirst = idx == 0
                            val isLast = idx == list.lastIndex
                            val interaction = remember { MutableInteractionSource() }
                            var pressed by remember { mutableStateOf(false) }
                            val pressProgress = animateFloatAsState(
                                targetValue = if (pressed) 1f else 0f,
                                animationSpec = ExpressiveFluidSpring,
                                label = "appPickPress"
                            )
                            val bmp = remember(app.packageName) {
                                try { app.icon?.toBitmap(72, 72)?.asImageBitmap() } catch (_: Exception) { null }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .instantPress(interaction) { pressed = it }
                                    .expressiveRowSurface(
                                        pressProgress = pressProgress,
                                        restTopRadius = if (isFirst) 20.dp else 6.dp,
                                        restBottomRadius = if (isLast) 20.dp else 6.dp,
                                        restColor = if (isSelected) palette.sheetRowSelected else palette.sheetRowRest,
                                        pressedColor = palette.sheetRowPressed
                                    )
                                    .clickable(interactionSource = interaction, indication = null) {
                                        val ok = onToggleApp(app.packageName)
                                        if (!ok) {
                                            lastPickerToastText = "All 6 slots are full. Remove one to add another."
                                            pickerToastText = lastPickerToastText
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = app.label,
                                        modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp))
                                    )
                                } else {
                                    Icon(
                                        Icons.Rounded.Apps,
                                        contentDescription = null,
                                        tint = if (palette.isDark) Color(0xFF60A5FA) else Color(0xFF0A74FF),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = app.label,
                                    style = AppText.listRow(palette.sheetOnSurface),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isSelected) "✓" else "+",
                                    style = AppText.symbol(17f, if (isSelected) palette.accent else palette.sheetOnSurfaceVariant)
                                )
                            }
                        }
                    }
                }

                // Pinned Top App Bar with Progressive Blur, compact header & matching close button
                ProgressiveBlurHeader(
                    progressProvider = {
                        if (appListState.firstVisibleItemIndex > 0) 1f
                        else (appListState.firstVisibleItemScrollOffset / 60f).coerceIn(0.35f, 1f)
                    },
                    tintColor = palette.dialogBg,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                ) {
                    val closeInteraction = remember { MutableInteractionSource() }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CUSTOM APPS",
                                style = AppText.sheetLargeTitle(palette.sheetOnSurface).copy(
                                    fontSize = androidx.compose.ui.unit.TextUnit(22f, androidx.compose.ui.unit.TextUnitType.Sp),
                                    lineHeight = androidx.compose.ui.unit.TextUnit(25f, androidx.compose.ui.unit.TextUnitType.Sp)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(1.dp))
                            Text(
                                text = "${selectedIds.size}/6 active slots used",
                                style = AppText.footnote(palette.sheetOnSurfaceVariant, tabular = true),
                                maxLines = 1
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        FilledTonalIconButton(
                            onClick = onDismiss,
                            interactionSource = closeInteraction,
                            shapes = IconButtonDefaults.shapes(),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = if (palette.isDark) palette.secondaryBtnBg else palette.sheetOnSurface.copy(alpha = 0.12f),
                                contentColor = if (palette.isDark) palette.secondaryBtnContent else palette.sheetOnSurface
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .instantPress(closeInteraction)
                        ) {
                            Text("✕", style = AppText.symbol(16f, if (palette.isDark) palette.secondaryBtnContent else palette.sheetOnSurface))
                        }
                    }
                }

                // Pinned Bottom Done Button with Progressive Blur Scrim
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .drawBehind {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.Transparent,
                                    0.32f to palette.dialogBg.copy(alpha = 0.82f),
                                    1f to palette.dialogBg
                                )
                            )
                        }
                        .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 18.dp)
                ) {
                    val doneInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onDismiss,
                        interactionSource = doneInteraction,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.sheetBtnBg,
                            contentColor = palette.sheetBtnText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .instantPress(doneInteraction)
                    ) {
                        Text(
                            "Done",
                            style = AppText.footnote(palette.sheetBtnText, emphasized = true),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // Full-slot toast at the bottom (same position as homepage & sheet toast)
                PlateLiftToast(
                    visible = pickerToastText != null,
                    text = lastPickerToastText,
                    isSuccess = false,
                    containerColor = palette.toastBg,
                    contentColor = palette.toastContent,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp, start = 14.dp, end = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun RadialHubArrangeCard(
    activeItems: List<ShortcutDef>,
    onSwap: (Int, Int) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTouchPalette.current
    val density = LocalDensity.current
    var selectedIdx by remember { mutableStateOf<Int?>(null) }
    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    val hubSizeDp = 248.dp
    val ringRadiusDp = 82.dp
    val btnSizeDp = 56.dp
    val centerSizeDp = 62.dp

    val hubPx = with(density) { hubSizeDp.toPx() }
    val ringRadiusPx = with(density) { ringRadiusDp.toPx() }
    val btnSizePx = with(density) { btnSizeDp.toPx() }
    val hubHalf = hubPx / 2f

    val count = activeItems.size.coerceAtLeast(1)
    val stepDeg = 360.0 / count
    val slotCenters = remember(count, hubHalf, ringRadiusPx) {
        List(count) { idx ->
            val rad = Math.toRadians(-120.0 + idx * stepDeg)
            Offset(
                x = (hubHalf + ringRadiusPx * cos(rad)).toFloat(),
                y = (hubHalf + ringRadiusPx * sin(rad)).toFloat()
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(palette.sheetRowRest)
            .padding(vertical = 18.dp, horizontal = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Live interactive replica of Nimo's circular radial hub (matches sheet color visual)
        Box(
            modifier = Modifier
                .size(hubSizeDp)
                .clip(CircleShape)
                .background(palette.sheetBg)
                .border(1.dp, palette.sheetOnSurface.copy(alpha = 0.14f), CircleShape)
        ) {
            // Center pinned Home scallop
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(centerSizeDp)
                    .clip(Scallop8Shape)
                    .background(palette.sheetBtnBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Home,
                    contentDescription = "Home",
                    tint = palette.sheetBtnText,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Outer active shortcut slots positioned at exact FloatingAssistantService angles
            activeItems.forEachIndexed { idx, fn ->
                key(fn.id) {
                    val targetCenter = slotCenters.getOrElse(idx) { Offset(hubHalf, hubHalf) }
                val isDragging = draggingId == fn.id
                val isSelected = selectedIdx == idx

                val animX by animateFloatAsState(
                    targetValue = targetCenter.x - btnSizePx / 2f,
                    animationSpec = ExpressiveFluidSpring,
                    label = "hubX_${fn.id}"
                )
                val animY by animateFloatAsState(
                    targetValue = targetCenter.y - btnSizePx / 2f,
                    animationSpec = ExpressiveFluidSpring,
                    label = "hubY_${fn.id}"
                )
                val animScale by animateFloatAsState(
                    targetValue = when {
                        isDragging -> 1.16f
                        isSelected -> 1.12f
                        else -> 1f
                    },
                    animationSpec = ExpressiveFluidSpring,
                    label = "hubS_${fn.id}"
                )

                val appBmp = remember(fn.id) {
                    if (fn.id.startsWith("app:")) {
                        try {
                            AssistantRepo.getAppIcon(context, fn.id.removePrefix("app:"))
                                ?.toBitmap(72, 72)?.asImageBitmap()
                        } catch (_: Exception) {
                            null
                        }
                    } else null
                }

                Box(
                    modifier = Modifier
                        .zIndex(if (isDragging) 10f else if (isSelected) 5f else 1f)
                        .offset {
                            val dx = if (isDragging) dragOffset.x else 0f
                            val dy = if (isDragging) dragOffset.y else 0f
                            IntOffset((animX + dx).roundToInt(), (animY + dy).roundToInt())
                        }
                        .size(btnSizeDp)
                        .graphicsLayer {
                            scaleX = animScale
                            scaleY = animScale
                        }
                        .clip(Scallop8Shape)
                        .background(
                            if (isSelected || isDragging) palette.accent
                            else if (palette.isDark) Color(0xFF45505C) else Color(0xFFDDE5F0)
                        )
                        .pointerInput(fn.id, activeItems.size) {
                            detectDragGestures(
                                onDragStart = {
                                    draggingId = fn.id
                                    dragOffset = Offset.Zero
                                    selectedIdx = null
                                },
                                onDragEnd = {
                                    val currentIdx = activeItems.indexOfFirst { it.id == fn.id }
                                    if (currentIdx >= 0) {
                                        val dropCenter = Offset(
                                            targetCenter.x + dragOffset.x,
                                            targetCenter.y + dragOffset.y
                                        )
                                        var bestIdx = currentIdx
                                        var bestDist = Float.MAX_VALUE
                                        slotCenters.forEachIndexed { sIdx, sc ->
                                            val d = hypot(dropCenter.x - sc.x, dropCenter.y - sc.y)
                                            if (d < bestDist) {
                                                bestDist = d
                                                bestIdx = sIdx
                                            }
                                        }
                                        if (bestIdx != currentIdx) {
                                            onSwap(currentIdx, bestIdx)
                                        }
                                    }
                                    draggingId = null
                                    dragOffset = Offset.Zero
                                },
                                onDragCancel = {
                                    draggingId = null
                                    dragOffset = Offset.Zero
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset += dragAmount
                                }
                            )
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            val prev = selectedIdx
                            if (prev == null) {
                                selectedIdx = idx
                            } else if (prev == idx) {
                                selectedIdx = null
                            } else {
                                onSwap(prev, idx)
                                selectedIdx = null
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val iconTint = if (isSelected || isDragging) palette.onAccent else if (palette.isDark) Color(0xFFE8F0FE) else palette.sheetOnSurface
                    if (appBmp != null) {
                        Image(
                            bitmap = appBmp,
                            contentDescription = fn.label,
                            modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp))
                        )
                    } else if (fn.alloSymbol != null) {
                        Text(fn.alloSymbol, style = AppText.symbol(20f, iconTint))
                    } else if (fn.icon != null) {
                        Icon(
                            imageVector = fn.icon,
                            contentDescription = fn.label,
                            tint = iconTint,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(
            text = if (selectedIdx != null)
                "Tap another slot on the ring to swap"
            else
                "Drag or tap two icons to rearrange your radial menu",
            style = AppText.footnote(palette.sheetOnSurfaceVariant),
            textAlign = TextAlign.Center
        )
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
            Text(fn.label, style = AppText.listRow(palette.sheetOnSurface))
            Text(fn.subtitle, style = AppText.footnote(palette.sheetOnSurfaceVariant))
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
                style = AppText.symbol(17f, if (isSel) palette.accent else palette.sheetOnSurfaceVariant)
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
            Text(title, style = AppText.listRow(palette.sheetOnSurface))
            if (subtitle.isNotEmpty()) {
                Text(subtitle, style = AppText.footnote(palette.sheetOnSurfaceVariant))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text("›", style = AppText.symbol(17f, palette.sheetOnSurfaceVariant))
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
                    .background(palette.sheetOnSurface.copy(alpha = 0.22f))
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = AppText.sheetLargeTitle(palette.sheetOnSurface),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = AppText.footnote(palette.sheetOnSurfaceVariant, tabular = true),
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
                                    containerColor = palette.sheetBtnBg,
                                    contentColor = palette.sheetBtnText
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                modifier = Modifier
                                    .widthIn(min = 92.dp)
                                    .height(56.dp)
                                    .animateWidth(saveInteraction)
                                    .instantPress(saveInteraction)
                            ) {
                                Text(
                                    text = "Save",
                                    style = AppText.headline(palette.sheetBtnText),
                                    maxLines = 1,
                                    softWrap = false
                                )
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
                                    containerColor = if (palette.isDark) palette.secondaryBtnBg else palette.sheetOnSurface.copy(alpha = 0.12f),
                                    contentColor = if (palette.isDark) palette.secondaryBtnContent else palette.sheetOnSurface
                                ),
                                modifier = Modifier
                                    .size(56.dp)
                                    .animateWidth(cancelInteraction)
                                    .instantPress(cancelInteraction)
                            ) {
                                Text("✕", style = AppText.symbol(19f, if (palette.isDark) palette.secondaryBtnContent else palette.sheetOnSurface))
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
    onSave: (AssistantSettings) -> Unit,
    onRepairAssistant: () -> Unit,
    onOpenRestrictedHelp: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false)
    var draft by remember { mutableStateOf(initialSettings) }
    val scrollState = rememberScrollState()
    val blurProgress by remember {
        derivedStateOf { (scrollState.value / 90f).coerceIn(0f, 1f) }
    }
    val palette = LocalTouchPalette.current
    val sheetContext = LocalContext.current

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
            shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .fillMaxHeight(0.92f)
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
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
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
                        iconTint = if (palette.isDark) Color(0xFFF3ECD2) else Color(0xFFB45309),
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
                        iconTint = if (palette.isDark) Color(0xFFDDD8F8) else Color(0xFF6D28D9),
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
                            Icon(Icons.Rounded.Opacity, contentDescription = null, tint = if (palette.isDark) Color(0xFFD2EAF8) else Color(0xFF0369A1), modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Bubble opacity", style = AppText.listRow(palette.sheetOnSurface), modifier = Modifier.weight(1f))
                            Text("${(draft.idleOpacity * 100).roundToInt()}%", style = AppText.footnote(palette.sheetOnSurfaceVariant, tabular = true))
                        }
                        Slider(
                            value = draft.idleOpacity,
                            onValueChange = { updateDraft(draft.copy(idleOpacity = it)) },
                            valueRange = 0.4f..1.0f,
                            steps = 11,
                            colors = SliderDefaults.colors(
                                thumbColor = palette.sheetBtnBg,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = palette.sheetOnSurface.copy(alpha = 0.16f)
                            )
                        )
                    }

                    Text(
                        text = "BEHAVIOR",
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                    )
                    ToggleOptionRow(
                        icon = Icons.Rounded.Dock,
                        iconTint = if (palette.isDark) Color(0xFFD5EDE2) else Color(0xFF047857),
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
                        iconTint = if (palette.isDark) Color(0xFFF0D9E8) else Color(0xFFBE185D),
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
                        iconTint = if (palette.isDark) Color(0xFFF2DFD3) else Color(0xFFC2410C),
                        title = "Auto-dim when idle",
                        subtitle = "Fade the floating bubble when unused",
                        checked = draft.autoDim,
                        isFirst = false,
                        isLast = true,
                        onToggle = { updateDraft(draft.copy(autoDim = it)) }
                    )
                    Text(
                        text = "Changes preview live on your running floating assistant.",
                        style = AppText.footnote(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp)
                    )

                    Text(
                        text = "PRIVACY",
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                    )
                    ToggleOptionRow(
                        icon = Icons.Rounded.PrivacyTip,
                        iconTint = if (palette.isDark) Color(0xFF34D399) else Color(0xFF047857),
                        title = "Usage analytics",
                        subtitle = "",
                        checked = draft.analyticsEnabled,
                        isFirst = true,
                        isLast = true,
                        onToggle = { updateDraft(draft.copy(analyticsEnabled = it)) }
                    )
                    Text(
                        text = "Help us improve by sharing how you use features. No personal data is collected",
                        style = AppText.footnote(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 8.dp)
                    )

                    var legalDialogType by remember { mutableStateOf<String?>(null) }
                    var showCrashLogDialog by remember { mutableStateOf(false) }
                    var crashLogContent by remember { mutableStateOf("") }
                    var showSuggestScreen by remember { mutableStateOf(false) }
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
                        text = "TROUBLESHOOTING",
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                    )
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.RestartAlt,
                        iconTint = if (palette.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                        title = "Restart & reset assistant",
                        subtitle = "",
                        isFirst = true,
                        isLast = false,
                        onClick = onRepairAssistant
                    )
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.BugReport,
                        iconTint = if (palette.isDark) Color(0xFFFF9F0A) else Color(0xFFD97706),
                        title = "Crash reports",
                        subtitle = "Stored only on this device",
                        isFirst = false,
                        isLast = false
                    ) {
                        crashLogContent = CrashRecovery.readCrashLog(sheetContext)
                        showCrashLogDialog = true
                    }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.BatterySaver,
                        iconTint = if (palette.isDark) Color(0xFF84CC16) else Color(0xFF4D7C0F),
                        title = "Battery optimization",
                        subtitle = "Keep Nimo alive on aggressive phones",
                        isFirst = false,
                        isLast = false
                    ) {
                        try {
                            sheetContext.startActivity(
                                Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                            )
                        } catch (_: Exception) {
                            AssistantRepo.openAppInfo(sheetContext)
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.AccessibilityNew,
                        iconTint = if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
                        title = "Restricted settings help",
                        subtitle = "",
                        isFirst = false,
                        isLast = true,
                        onClick = onOpenRestrictedHelp
                    )

                    Text(
                        text = "FEEDBACK",
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                    )
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.Lightbulb,
                        iconTint = if (palette.isDark) Color(0xFFFFD60A) else Color(0xFFD97706),
                        title = "Suggest a feature",
                        subtitle = "Suggest & vote on upcoming features",
                        isFirst = true,
                        isLast = false
                    ) { showSuggestScreen = true }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.BugReport,
                        iconTint = if (palette.isDark) Color(0xFFFF5C5C) else Color(0xFFDC2626),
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
                        style = AppText.sectionHeader(palette.sheetOnSurfaceVariant),
                        modifier = Modifier.padding(start = 14.dp, top = SectionGap, bottom = 8.dp)
                    )
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.Description,
                        iconTint = if (palette.isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
                        title = "Terms of service",
                        subtitle = "",
                        isFirst = true,
                        isLast = false
                    ) { legalDialogType = "terms" }
                    Spacer(Modifier.height(3.dp))
                    SheetSystemSettingRow(
                        icon = Icons.Rounded.PrivacyTip,
                        iconTint = if (palette.isDark) Color(0xFF34D399) else Color(0xFF047857),
                        title = "Privacy policy",
                        subtitle = "",
                        isFirst = false,
                        isLast = true
                    ) { legalDialogType = "privacy" }

                    Spacer(Modifier.height(SectionGap))
                    Text(
                        text = "Nimo v$appVersion",
                        style = AppText.footnote(palette.sheetOnSurfaceVariant, tabular = true),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (legalDialogType != null) {
                        val isPrivacy = legalDialogType == "privacy"
                        val privacyAccent = if (palette.isDark) Color(0xFF34D399) else Color(0xFF059669)
                        val termsAccent = if (palette.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB)
                        Dialog(onDismissRequest = { legalDialogType = null }) {
                            Surface(
                                color = palette.dialogBg,
                                shape = RoundedCornerShape(28.dp),
                                tonalElevation = 8.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background((if (isPrivacy) privacyAccent else termsAccent).copy(alpha = 0.14f))
                                    ) {
                                        Icon(
                                            imageVector = if (isPrivacy) Icons.Rounded.PrivacyTip else Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = if (isPrivacy) privacyAccent else termsAccent,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = if (isPrivacy) "Privacy Policy" else "Terms of Service",
                                        style = AppText.header(palette.sheetOnSurface),
                                        textAlign = TextAlign.Center
                                    )
                                    if (isPrivacy) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Simple, honest, and private.",
                                            style = AppText.footnote(palette.sheetOnSurfaceVariant),
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        val privacyItems = listOf(
                                            Triple(
                                                Icons.Rounded.Lock,
                                                if (palette.isDark) Color(0xFF34D399) else Color(0xFF059669),
                                                "Your info stays private" to "Nimo never reads your screen or collects personal details like your name, email, or files."
                                            ),
                                            Triple(
                                                Icons.Rounded.Tune,
                                                if (palette.isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                                                "Optional usage stats" to "Only if you turn it on: basic info like which shortcuts you use, app version, and phone model to help improve Nimo. Change anytime in Settings → Privacy."
                                            ),
                                            Triple(
                                                Icons.Rounded.Lightbulb,
                                                if (palette.isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488),
                                                "Feature suggestions" to "Ideas and upvotes you share are saved online with no account or personal details."
                                            ),
                                            Triple(
                                                Icons.Rounded.BugReport,
                                                if (palette.isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                                                "Crash logs stay on your phone" to "Saved only on your device and removed if you uninstall Nimo."
                                            ),
                                            Triple(
                                                Icons.Rounded.AccessibilityNew,
                                                if (palette.isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
                                                "Why Accessibility is needed" to "Used only to run actions like Home, Back, or Screenshot when you tap a shortcut."
                                            )
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = 360.dp)
                                                .verticalScroll(rememberScrollState()),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            privacyItems.forEachIndexed { index, (itemIcon, itemTint, copy) ->
                                                val topR = if (index == 0) 18.dp else 6.dp
                                                val bottomR = if (index == privacyItems.lastIndex) 18.dp else 6.dp
                                                Row(
                                                    verticalAlignment = Alignment.Top,
                                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(
                                                            RoundedCornerShape(
                                                                topStart = topR,
                                                                topEnd = topR,
                                                                bottomStart = bottomR,
                                                                bottomEnd = bottomR
                                                            )
                                                        )
                                                        .background(palette.permRowRest)
                                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(30.dp)
                                                            .clip(CircleShape)
                                                            .background(itemTint.copy(alpha = 0.14f))
                                                    ) {
                                                        Icon(
                                                            imageVector = itemIcon,
                                                            contentDescription = null,
                                                            tint = itemTint,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = copy.first,
                                                            style = AppText.footnote(palette.sheetOnSurface, emphasized = true)
                                                        )
                                                        Spacer(Modifier.height(2.dp))
                                                        Text(
                                                            text = copy.second,
                                                            style = AppText.caption1(palette.sheetOnSurfaceVariant)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            text = "Nimo is provided as-is to offer quick floating shortcuts to standard Android system actions. You can enable, customize, or disable Nimo and its permissions at any time in Android System Settings.",
                                            style = AppText.footnote(palette.sheetOnSurfaceVariant),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    val closeInteraction = remember { MutableInteractionSource() }
                                    Button(
                                        onClick = { legalDialogType = null },
                                        interactionSource = closeInteraction,
                                        shapes = ButtonDefaults.shapes(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = palette.sheetBtnBg,
                                            contentColor = palette.sheetBtnText
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .instantPress(closeInteraction)
                                    ) {
                                        Text("Done", style = AppText.footnote(palette.sheetBtnText, emphasized = true))
                                    }
                                }
                            }
                        }
                    }

                    if (showCrashLogDialog) {
                        Dialog(onDismissRequest = { showCrashLogDialog = false }) {
                            Surface(
                                color = palette.dialogBg,
                                shape = RoundedCornerShape(28.dp),
                                tonalElevation = 8.dp
                            ) {
                                Column(modifier = Modifier.padding(24.dp)) {
                                    Text(
                                        text = "Crash reports",
                                        style = AppText.header(palette.sheetOnSurface)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "Stored privately on this device only. Nothing is uploaded.",
                                        style = AppText.footnote(palette.sheetOnSurfaceVariant)
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 300.dp)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        Text(
                                            text = crashLogContent.ifBlank { "No crash reports stored." },
                                            style = AppText.caption1(palette.sheetOnSurfaceVariant)
                                        )
                                    }
                                    Spacer(Modifier.height(18.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                CrashRecovery.clearCrashLog(sheetContext)
                                                crashLogContent = ""
                                            },
                                            shapes = ButtonDefaults.shapes(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.sheetOnSurface.copy(alpha = 0.10f),
                                                contentColor = palette.sheetOnSurface
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Clear", style = AppText.footnote(palette.sheetOnSurface, emphasized = true))
                                        }
                                        Button(
                                            onClick = {
                                                val body = buildString {
                                                    appendLine("Nimo crash report")
                                                    appendLine("App version: v${AssistantRepo.getAppVersion(sheetContext)}")
                                                    appendLine()
                                                    appendLine(crashLogContent.takeLast(8000).ifBlank { "No crash log stored." })
                                                }
                                                val uri = Uri.parse(
                                                    "mailto:abinandhan.babu@gmail.com?subject=${Uri.encode("Nimo — Crash Report v${AssistantRepo.getAppVersion(sheetContext)}")}&body=${Uri.encode(body)}"
                                                )
                                                try { sheetContext.startActivity(Intent(Intent.ACTION_SENDTO, uri)) } catch (_: Exception) {}
                                            },
                                            shapes = ButtonDefaults.shapes(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.sheetOnSurface.copy(alpha = 0.10f),
                                                contentColor = palette.sheetOnSurface
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Send", style = AppText.footnote(palette.sheetOnSurface, emphasized = true))
                                        }
                                        Button(
                                            onClick = { showCrashLogDialog = false },
                                            shapes = ButtonDefaults.shapes(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = palette.sheetBtnBg,
                                                contentColor = palette.sheetBtnText
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Close", style = AppText.footnote(palette.sheetBtnText, emphasized = true))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showSuggestScreen) {
                        FeatureBoardScreen(onBack = { showSuggestScreen = false })
                    }
                }

                SheetLargeHeader(
                    title = "Settings",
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
            tint = if (palette.isDark) Color(0xFFD6E4FA) else palette.accent,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(10.dp))
        Text(
            text = "App theme",
            style = AppText.listRow(palette.sheetOnSurface),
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
                                containerColor = if (palette.isDark) palette.sheetRowPressed else palette.sheetOnSurface.copy(alpha = 0.10f),
                                contentColor = palette.sheetOnSurface,
                                checkedContainerColor = palette.sheetBtnBg,
                                checkedContentColor = palette.sheetBtnText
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
            Text(title, style = AppText.listRow(palette.sheetOnSurface))
        }
        Spacer(Modifier.height(2.dp))
        Text(
            subtitle,
            style = AppText.footnote(palette.sheetOnSurfaceVariant),
            modifier = Modifier.padding(start = 32.dp)
        )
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
                                containerColor = if (palette.isDark) palette.sheetRowPressed else palette.sheetOnSurface.copy(alpha = 0.10f),
                                contentColor = palette.sheetOnSurface,
                                checkedContainerColor = palette.sheetBtnBg,
                                checkedContentColor = palette.sheetBtnText
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .animateWidth(interaction)
                                .instantPress(interaction)
                        ) {
                            Text(
                                text = label,
                                style = AppText.footnote(
                                    color = if (isChecked) palette.sheetBtnText else palette.sheetOnSurface,
                                    emphasized = true
                                ),
                                maxLines = 1,
                                softWrap = false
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
                Text(title, style = AppText.listRow(palette.sheetOnSurface))
            }
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    subtitle,
                    style = AppText.footnote(palette.sheetOnSurfaceVariant),
                    modifier = Modifier.padding(start = 32.dp)
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = palette.accent,
                uncheckedThumbColor = palette.sheetOnSurfaceVariant,
                uncheckedTrackColor = palette.sheetOnSurface.copy(alpha = 0.12f)
            )
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AccessibilityTroubleDialog(
    onOpenAppInfo: () -> Unit,
    onTryAccessibilityAgain: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTouchPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = palette.dialogBg,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(Scallop8Shape)
                        .background(Color(0xFFF5EDD4)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.AccessibilityNew,
                        contentDescription = null,
                        tint = Color(0xFF3F3412),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Trouble enabling Accessibility?",
                    style = AppText.header(palette.sheetOnSurface),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "If Android shows “Restricted setting” or greys out Nimo:\n\n1. Tap Open App Info below\n2. Tap ⋮ (top-right) → Allow restricted settings\n3. Return to Accessibility Settings and enable Nimo",
                    style = AppText.footnote(palette.sheetOnSurfaceVariant),
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(20.dp))
                val appInfoInteraction = remember { MutableInteractionSource() }
                val retryInteraction = remember { MutableInteractionSource() }
                ButtonGroup(
                    overflowIndicator = {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onTryAccessibilityAgain,
                                interactionSource = retryInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.sheetOnSurface.copy(alpha = 0.10f),
                                    contentColor = palette.sheetOnSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .animateWidth(retryInteraction)
                                    .instantPress(retryInteraction)
                            ) {
                                Text("Try again", style = AppText.footnote(palette.sheetOnSurface, emphasized = true), maxLines = 1, softWrap = false)
                            }
                        },
                        menuContent = {}
                    )
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onOpenAppInfo,
                                interactionSource = appInfoInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onAccent
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .animateWidth(appInfoInteraction)
                                    .instantPress(appInfoInteraction)
                            ) {
                                Text("Open App Info", style = AppText.footnote(palette.onAccent, emphasized = true), maxLines = 1, softWrap = false)
                            }
                        },
                        menuContent = {}
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CrashRecoveryDialog(
    crashSummary: String,
    onReport: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalTouchPalette.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = palette.dialogBg,
            shape = RoundedCornerShape(28.dp),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(Scallop8Shape)
                        .background(Color(0xFFF0D9E8)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = Color(0xFF462238),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Nimo recovered from an issue",
                    style = AppText.header(palette.sheetOnSurface),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "An unexpected device error occurred during your last session. You can continue normally or send us the diagnostic note so we can fix it for your phone.",
                    style = AppText.footnote(palette.sheetOnSurfaceVariant),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = crashSummary,
                    style = AppText.caption1(palette.sheetOnSurfaceVariant),
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(20.dp))
                val dismissInteraction = remember { MutableInteractionSource() }
                val reportInteraction = remember { MutableInteractionSource() }
                ButtonGroup(
                    overflowIndicator = {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    expandedRatio = ButtonGroupDefaults.ExpandedRatio,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onDismiss,
                                interactionSource = dismissInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.sheetOnSurface.copy(alpha = 0.10f),
                                    contentColor = palette.sheetOnSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .animateWidth(dismissInteraction)
                                    .instantPress(dismissInteraction)
                            ) {
                                Text("Dismiss", style = AppText.footnote(palette.sheetOnSurface, emphasized = true), maxLines = 1, softWrap = false)
                            }
                        },
                        menuContent = {}
                    )
                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = onReport,
                                interactionSource = reportInteraction,
                                shapes = ButtonDefaults.shapes(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accent,
                                    contentColor = palette.onAccent
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .animateWidth(reportInteraction)
                                    .instantPress(reportInteraction)
                            ) {
                                Text("Report issue", style = AppText.footnote(palette.onAccent, emphasized = true), maxLines = 1, softWrap = false)
                            }
                        },
                        menuContent = {}
                    )
                }
            }
        }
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
                    style = AppText.header(palette.sheetOnSurface),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Nimo uses Android Accessibility actions only when you tap a shortcut. This lets it perform actions such as Home, Back, screenshot, lock screen, notifications and opening the power menu. The service does not read screen content, inspect app text, record accessibility events or send this information anywhere. You can turn the service off at any time in Android Settings.",
                    style = AppText.footnote(palette.sheetOnSurfaceVariant),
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
                                    containerColor = palette.sheetOnSurface.copy(alpha = 0.10f),
                                    contentColor = palette.sheetOnSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .animateWidth(noInteraction)
                                    .instantPress(noInteraction)
                            ) {
                                Text(
                                    "Not now",
                                    style = AppText.footnote(palette.sheetOnSurface, emphasized = true),
                                    maxLines = 1,
                                    softWrap = false
                                )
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
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .animateWidth(yesInteraction)
                                    .instantPress(yesInteraction)
                            ) {
                                Text(
                                    "Agree",
                                    style = AppText.footnote(palette.onAccent, emphasized = true),
                                    maxLines = 1,
                                    softWrap = false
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


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AnalyticsConsentDialog(onAllow: () -> Unit, onDecline: () -> Unit) {
    val palette = LocalTouchPalette.current
    Dialog(onDismissRequest = onDecline) {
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
                    "Help improve Nimo?",
                    style = AppText.header(palette.sheetOnSurface),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Share anonymous usage data - which features are used, app version and device model. No personal data, screen content or keystrokes are ever collected. You can change this anytime in Settings → Privacy.",
                    style = AppText.footnote(palette.sheetOnSurfaceVariant),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onDecline,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.sheetSecondaryBg,
                            contentColor = palette.sheetSecondaryText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("No thanks", style = AppText.footnote(palette.sheetSecondaryText, emphasized = true))
                    }
                    Button(
                        onClick = onAllow,
                        shapes = ButtonDefaults.shapes(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.sheetBtnBg,
                            contentColor = palette.sheetBtnText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Allow", style = AppText.footnote(palette.sheetBtnText, emphasized = true))
                    }
                }
            }
        }
    }
}
