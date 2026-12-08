package dev.abinandhan.nimo.ui

import android.content.pm.ApplicationInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import dev.abinandhan.nimo.Suggestion
import dev.abinandhan.nimo.SuggestionsRepo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

private enum class BoardFilter(val label: String) {
    TOP("Top"),
    NEWEST("Newest"),
    TRENDING("Trending"),
    PLANNED("Roadmap"),
    UNDER_REVIEW("Under review"),
    RELEASED("Released")
}

private fun formatRelativeTime(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Recently"
    val diff = max(0L, System.currentTimeMillis() - timestampMs)
    val mins = diff / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "Just now"
        mins < 60 -> "${mins}m ago"
        hours < 24 -> "${hours}h ago"
        days == 1L -> "1 day ago"
        days < 30 -> "$days days ago"
        else -> "${days / 30}mo ago"
    }
}

private val DUPLICATE_STOP_WORDS = setOf(
    "the", "and", "for", "with", "that", "this", "would", "like", "please",
    "could", "should", "make", "want", "need", "add", "more", "app", "nimo",
    "feature", "option", "support", "ability", "allow", "users", "user", "when",
    "have", "from", "into", "your", "can", "you", "get", "use", "using", "also",
    "just", "some", "very", "really", "button", "screen", "there", "their", "about"
)

private fun findSimilarSuggestion(query: String, all: List<Suggestion>): Suggestion? {
    val words = query.lowercase()
        .split(Regex("[^a-z0-9]+"))
        .filter { it.length >= 3 && it !in DUPLICATE_STOP_WORDS }
        .toSet()
    if (words.size < 2) return null
    return all
        .map { item ->
            val targetWords = (item.subject + " " + item.description)
                .lowercase()
                .split(Regex("[^a-z0-9]+"))
                .filter { it.length >= 3 && it !in DUPLICATE_STOP_WORDS }
                .toSet()
            val overlap = words.intersect(targetWords).size
            val coverage = overlap.toDouble() / words.size.toDouble()
            Triple(item, overlap, coverage)
        }
        .filter { (_, overlap, coverage) -> overlap >= 2 && coverage >= 0.5 }
        .maxByOrNull { (_, overlap, coverage) -> overlap * 10 + coverage }
        ?.first
}

@Composable
private fun boardFieldColors(
    palette: TouchUiPalette,
    cs: ColorScheme
) = TextFieldDefaults.colors(
    focusedTextColor = cs.onSurface,
    unfocusedTextColor = cs.onSurface,
    focusedContainerColor = if (palette.isDark) cs.surfaceContainerHigh else palette.sheetRowSelected,
    unfocusedContainerColor = if (palette.isDark) cs.surfaceContainer else palette.sheetRowRest,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    disabledIndicatorColor = Color.Transparent,
    cursorColor = palette.accent
)

@Composable
private fun statusBadgeColors(status: String, isDark: Boolean, cs: ColorScheme): Pair<Color, Color> = when (status) {
    "planned" -> if (isDark) cs.primaryContainer to cs.onPrimaryContainer else Color(0xFFE0ECFF) to Color(0xFF1D4ED8)
    "in_progress" -> if (isDark) cs.tertiaryContainer to cs.onTertiaryContainer else Color(0xFFFEF3C7) to Color(0xFFB45309)
    "released" -> if (isDark) Color(0xFF14532D) to Color(0xFFBBF7D0) else Color(0xFFDCFCE7) to Color(0xFF15803D)
    "not_planned" -> if (isDark) cs.errorContainer to cs.onErrorContainer else Color(0xFFFFE4E6) to Color(0xFFB91C1C)
    else -> if (isDark) Color(0xFF312E81) to Color(0xFFC7D2FE) else Color(0xFFEDE9FE) to Color(0xFF5B21B6)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun FeatureBoardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val palette = LocalTouchPalette.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current

    val isDebugBuild = remember(context) {
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }
    val listState = rememberLazyListState()
    var suggestions by remember { mutableStateOf<List<Suggestion>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }
    var olderSuggestions by remember { mutableStateOf<List<Suggestion>>(emptyList()) }
    var loadingMore by remember { mutableStateOf(false) }
    var reachedEnd by remember { mutableStateOf(false) }
    LaunchedEffect(suggestions) {
        if (olderSuggestions.isEmpty() && suggestions.size < 50) reachedEnd = true
    }
    var activeFilter by remember { mutableStateOf(BoardFilter.TOP) }
    var composerOpen by remember { mutableStateOf(false) }
    var devMode by remember { mutableStateOf(false) }
    var bannerMessage by remember { mutableStateOf<String?>(null) }
    var bannerIsError by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<Suggestion?>(null) }
    var editingDevSuggestion by remember { mutableStateOf<Suggestion?>(null) }

    LaunchedEffect(bannerMessage) {
        if (bannerMessage != null) {
            delay(3200L)
            bannerMessage = null
        }
    }

    // Composer state
    var subjectInput by remember { mutableStateOf("") }
    var descriptionInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("Other") }
    var submitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf(false) }

    val trayBg = if (palette.isDark) cs.surfaceContainerLowest else palette.sheetBg
    // The composer is always a dark "chat canvas", even in dark theme.
    val canvasBg = if (palette.isDark) cs.surfaceContainerLow else cs.inverseSurface
    val canvasFg = if (palette.isDark) cs.onSurface else cs.inverseOnSurface
    val canvasAccent = if (palette.isDark) cs.primary else cs.inversePrimary
    val canvasError = if (palette.isDark) cs.error else Color(0xFFFFB4AB)
    val onPagePrimary = cs.onSurface
    val onPageSecondary = cs.onSurfaceVariant
    val onPageMuted = cs.onSurfaceVariant.copy(alpha = 0.76f)

    LaunchedEffect(Unit) {
        SuggestionsRepo.ensureAuth(context)
    }

    DisposableEffect(Unit) {
        val registration = SuggestionsRepo.listen { list ->
            suggestions = list
            loaded = true
            val statusUpdate = SuggestionsRepo.checkOwnedStatusChanges(context, list)
            if (statusUpdate != null) {
                bannerIsError = false
                bannerMessage = "Update on your idea: \"${statusUpdate.first}\" is now ${statusUpdate.second}!"
            }
        }
        onDispose { registration?.remove() }
    }

    val displayedSuggestions = remember(suggestions, activeFilter) {
        val now = System.currentTimeMillis()
        when (activeFilter) {
            BoardFilter.TOP -> suggestions.sortedWith(
                compareByDescending<Suggestion> { it.effectiveLikes }.thenByDescending { it.createdAt }
            )
            BoardFilter.NEWEST -> suggestions.sortedByDescending { it.createdAt }
            BoardFilter.TRENDING -> suggestions.sortedByDescending { s ->
                val ageHours = max(1.0, (now - s.createdAt) / 3_600_000.0)
                (s.effectiveLikes + 1.0) / Math.pow(ageHours + 2.0, 1.2)
            }
            BoardFilter.PLANNED -> suggestions
                .filter { it.status == "planned" || it.status == "in_progress" }
                .sortedByDescending { it.effectiveLikes }
            BoardFilter.UNDER_REVIEW -> suggestions
                .filter { it.status.isBlank() || it.status == "under_review" }
                .sortedByDescending { it.effectiveLikes }
            BoardFilter.RELEASED -> suggestions
                .filter { it.status == "released" }
                .sortedByDescending { max(it.devUpdatedAt, it.createdAt) }
        }
    }

    val latestDevHighlight = remember(suggestions) {
        suggestions
            .filter { it.devNote.isNotBlank() || it.status in listOf("planned", "in_progress", "released") }
            .maxByOrNull { max(it.devUpdatedAt, it.createdAt) }
    }

    val duplicateMatch = remember(subjectInput, descriptionInput, suggestions, submitting) {
        if (!submitting && subjectInput.trim().length >= 6) {
            findSimilarSuggestion("$subjectInput $descriptionInput", suggestions)
        } else {
            null
        }
    }

    Dialog(
        onDismissRequest = {
            when {
                editingDevSuggestion != null -> editingDevSuggestion = null
                pendingDelete != null -> pendingDelete = null
                composerOpen -> composerOpen = false
                else -> onBack()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (composerOpen) canvasBg else trayBg)
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Main Feature Board sheet on a clean editorial surface
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(cs.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    // Header with progressive blur
                    ProgressiveBlurHeader(
                        progressProvider = {
                            val scrolled = if (listState.firstVisibleItemIndex > 0) 1f
                            else (listState.firstVisibleItemScrollOffset / 120f).coerceIn(0f, 1f)
                            // Always keep a soft white wash behind the bar.
                            0.7f + 0.3f * scrolled
                        },
                        tintColor = cs.surface
                    ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = onBack,
                            shapes = IconButtonDefaults.shapes(),
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = cs.surfaceContainerHigh,
                                contentColor = cs.onSurface
                            ),
                            modifier = Modifier.size(IconButtonDefaults.mediumContainerSize())
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                modifier = Modifier.size(IconButtonDefaults.mediumIconSize)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Suggest a feature", style = AppText.header(onPagePrimary))
                            Text(
                                "Help shape what comes next.",
                                style = AppText.footnote(onPageSecondary)
                            )
                        }
                        if (isDebugBuild) {
                            FilledTonalIconButton(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    devMode = !devMode
                                    bannerIsError = false
                                    bannerMessage = if (devMode) "Developer controls enabled." else null
                                },
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = if (devMode) palette.sheetBtnBg else palette.sheetSecondaryBg,
                                    contentColor = if (devMode) palette.sheetBtnText else palette.sheetSecondaryText
                                ),
                                modifier = Modifier.size(IconButtonDefaults.mediumContainerSize())
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Developer controls",
                                    modifier = Modifier.size(IconButtonDefaults.mediumIconSize)
                                )
                            }
                        }
                    }
                    }

                    // Status / confirmation banner
                    if (bannerMessage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (bannerIsError) cs.errorContainer
                                    else if (palette.isDark) cs.primaryContainer
                                    else Color.White
                                )
                                .clickable { bannerMessage = null }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = bannerMessage ?: "",
                                style = AppText.footnote(
                                    if (bannerIsError) cs.onErrorContainer
                                    else if (palette.isDark) cs.onPrimaryContainer
                                    else palette.primaryBtnText,
                                    emphasized = true
                                )
                            )
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = PaddingValues(
                            top = 2.dp,
                            bottom = 24.dp
                        )
                    ) {
                        // Exact AllTrails editorial layout: grouped by status with elevated squircle tiles & hairline dividers
                        item(key = "roadmap_list") {
                            RoadmapList(
                                suggestions = remember(suggestions, olderSuggestions) {
                                    (suggestions + olderSuggestions).distinctBy { it.id }
                                },
                                loaded = loaded,
                                devMode = devMode,
                                titleColor = cs.onSurface,
                                bodyColor = cs.onSurfaceVariant,
                                onRequestDelete = { pendingDelete = it },
                                onOpenDevControls = { editingDevSuggestion = it }
                            )
                        }
                        if (!reachedEnd) item(key = "load_more") {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            ) {
                                Text(
                                    text = if (loadingMore) "Loading…" else "Load more",
                                    style = AppText.footnote(cs.primary, emphasized = true),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable(enabled = !loadingMore) {
                                            val oldest = (suggestions + olderSuggestions)
                                                .minOfOrNull { it.createdAt } ?: return@clickable
                                            loadingMore = true
                                            SuggestionsRepo.loadMore(oldest) { more ->
                                                loadingMore = false
                                                if (more.size < 50) reachedEnd = true
                                                olderSuggestions = (olderSuggestions + more).distinctBy { it.id }
                                            }
                                        }
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Bottom bar on the main sheet: drag handle when open, or Suggest a feature button when closed
                    if (composerOpen) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { composerOpen = false }
                                .padding(vertical = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.dp)
                                    .clip(CircleShape)
                                    .background(onPageMuted)
                            )
                        }
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            Button(
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    bannerMessage = null
                                    submitError = false
                                    composerOpen = true
                                },
                                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.sheetBtnBg,
                                    contentColor = palette.sheetBtnText
                                ),
                                contentPadding = ButtonDefaults.contentPaddingFor(ButtonDefaults.MediumContainerHeight),
                                modifier = Modifier.height(ButtonDefaults.MediumContainerHeight)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                                )
                                Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
                                Text(
                                    "Suggest a feature",
                                    style = AppText.listRow(palette.sheetBtnText)
                                )
                            }
                        }
                    }
                }
                // Black scrim over the page while the composer sheet is up
                if (composerOpen) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.6f))
                            .clickable { composerOpen = false }
                    )
                }
            }

            // Slide-up expressive chat composer canvas (Image 1 style)
            AnimatedVisibility(
                modifier = Modifier.align(Alignment.BottomCenter),
                visible = composerOpen,
                enter = slideInVertically(
                    animationSpec = spring(dampingRatio = 1f, stiffness = 420f),
                    initialOffsetY = { it }
                ) + fadeIn(tween(180)),
                exit = slideOutVertically(
                    animationSpec = spring(dampingRatio = 1f, stiffness = 480f),
                    targetOffsetY = { it }
                ) + fadeOut(tween(140))
            ) {
                val canSubmit = subjectInput.isNotBlank() && !submitting
                val submitSuggestion: () -> Unit = {
                    val trimmed = subjectInput.trim()
                    if (!submitting && trimmed.isNotEmpty()) {
                        if (!SuggestionsRepo.canPostNow(context)) {
                            bannerIsError = true
                            bannerMessage = "You're posting too quickly. Please wait a few minutes and try again."
                        } else {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            submitting = true
                            submitError = false
                            SuggestionsRepo.submitWithId(
                                context = context,
                                subject = trimmed,
                                description = descriptionInput.trim(),
                                category = categoryInput
                            ) { createdId ->
                                submitting = false
                                if (createdId != null) {
                                    subjectInput = ""
                                    descriptionInput = ""
                                    categoryInput = "Other"
                                    composerOpen = false
                                    bannerIsError = false
                                    bannerMessage = "Your idea is live. Thanks for contributing!"
                                } else {
                                    submitError = true
                                }
                            }
                        }
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(canvasBg)
                ) {
                    // Big rounded composer card with large expressive typography & bottom-right circular check button
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(canvasBg)
                            .padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 14.dp)
                        ) {
                            // Subject container
                            BasicTextField(
                                value = subjectInput,
                                onValueChange = {
                                    if (it.length <= SuggestionsRepo.MAX_SUBJECT) {
                                        subjectInput = it
                                        submitError = false
                                    }
                                },
                                textStyle = TextStyle(
                                    color = canvasFg,
                                    fontSize = 22.sp,
                                    lineHeight = 30.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(canvasAccent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (subjectInput.isEmpty()) {
                                        Text(
                                            text = "Subject",
                                            style = TextStyle(
                                                color = canvasFg.copy(alpha = 0.6f),
                                                fontSize = 22.sp,
                                                lineHeight = 30.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                        )
                                    }
                                    inner()
                                }
                            )
                            if (subjectInput.length >= SuggestionsRepo.MAX_SUBJECT - 20) {
                                Text(
                                    text = "${subjectInput.length}/${SuggestionsRepo.MAX_SUBJECT}",
                                    style = TextStyle(
                                        color = canvasFg.copy(alpha = 0.55f),
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            // Description container
                            BasicTextField(
                                value = descriptionInput,
                                onValueChange = {
                                    if (it.length <= SuggestionsRepo.MAX_DESCRIPTION) {
                                        descriptionInput = it
                                        submitError = false
                                    }
                                },
                                textStyle = TextStyle(
                                    color = canvasFg,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp
                                ),
                                cursorBrush = SolidColor(canvasAccent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = { submitSuggestion() }),
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { inner ->
                                    if (descriptionInput.isEmpty()) {
                                        Text(
                                            text = "I would like this feature...",
                                            style = TextStyle(
                                                color = canvasFg.copy(alpha = 0.6f),
                                                fontSize = 16.sp
                                            )
                                        )
                                    }
                                    inner()
                                }
                            )
                            if (descriptionInput.length >= SuggestionsRepo.MAX_DESCRIPTION - 40) {
                                Text(
                                    text = "${descriptionInput.length}/${SuggestionsRepo.MAX_DESCRIPTION}",
                                    style = TextStyle(
                                        color = canvasFg.copy(alpha = 0.55f),
                                        fontSize = 11.sp,
                                        lineHeight = 14.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .padding(top = 4.dp)
                                )
                            }
                        }

                        // Category chips
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 14.dp)
                        ) {
                            SuggestionsRepo.CATEGORIES.forEach { category ->
                                val selected = categoryInput == category
                                val (icon, _, _) = categoryVisual(category)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(
                                            if (selected) canvasAccent
                                            else canvasFg.copy(alpha = 0.10f)
                                        )
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            categoryInput = category
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) canvasBg else canvasFg.copy(alpha = 0.78f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = category,
                                        style = AppText.footnote(
                                            if (selected) canvasBg else canvasFg.copy(alpha = 0.78f),
                                            emphasized = selected
                                        )
                                    )
                                }
                            }
                        }

                        // Live duplicate detection banner inside the composer if a match is found
                        if (duplicateMatch != null) {
                            val dupVoted = remember(duplicateMatch.id, duplicateMatch.voters) {
                                mutableStateOf(SuggestionsRepo.isUpvoted(context, duplicateMatch))
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (palette.isDark) cs.secondaryContainer else palette.sheetRowSelected)
                                    .padding(horizontal = 12.dp, vertical = 9.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "Similar idea already posted:",
                                        style = AppText.footnote(cs.onSurfaceVariant)
                                    )
                                    Text(
                                        duplicateMatch.subject,
                                        style = AppText.footnote(cs.onSurface, emphasized = true),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        SuggestionsRepo.vote(context, duplicateMatch) { nowUpvoted ->
                                            dupVoted.value = nowUpvoted
                                        }
                                    },
                                    shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.primaryBtnBg,
                                        contentColor = palette.primaryBtnText
                                    ),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(
                                        if (dupVoted.value) "Voted" else "Upvote",
                                        style = AppText.footnote(palette.primaryBtnText, emphasized = true)
                                    )
                                }
                            }
                        }

                        if (submitError) {
                            Text(
                                "Couldn't submit right now. Check your connection and try again.",
                                style = AppText.footnote(canvasError),
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                        }

                        // Bottom-right circular checkmark submit button inside the composer card
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            FilledTonalIconButton(
                                onClick = submitSuggestion,
                                enabled = canSubmit,
                                shapes = IconButtonDefaults.shapes(),
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = palette.sheetBtnBg,
                                    contentColor = palette.sheetBtnText,
                                    disabledContainerColor = palette.sheetSecondaryBg,
                                    disabledContentColor = palette.sheetOnSurfaceVariant.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.size(IconButtonDefaults.mediumContainerSize())
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Submit suggestion",
                                    modifier = Modifier.size(IconButtonDefaults.mediumIconSize)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Delete confirmation dialog — ALWAYS closes immediately on tap so it can never get stuck
        val targetToDelete = pendingDelete
        if (targetToDelete != null) {
            Dialog(onDismissRequest = { pendingDelete = null }) {
                Surface(
                    color = palette.dialogBg,
                    shape = RoundedCornerShape(28.dp),
                    tonalElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text("Delete suggestion?", style = AppText.header(cs.onSurface))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Are you sure you want to delete \"${targetToDelete.subject}\"?",
                            style = AppText.footnote(cs.onSurfaceVariant)
                        )
                        Spacer(Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { pendingDelete = null },
                                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.sheetSecondaryBg,
                                    contentColor = palette.sheetSecondaryText
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(ButtonDefaults.MediumContainerHeight)
                            ) {
                                Text("Cancel", style = AppText.listRow(palette.sheetSecondaryText))
                            }
                            Button(
                                onClick = {
                                    val deleteId = targetToDelete.id
                                    pendingDelete = null
                                    SuggestionsRepo.delete(context, deleteId) { ok ->
                                        if (ok) {
                                            bannerIsError = false
                                            bannerMessage = "Suggestion deleted."
                                        } else {
                                            bannerIsError = true
                                            bannerMessage = "Couldn't delete right now. Please try again."
                                        }
                                    }
                                },
                                shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.errorContainer,
                                    contentColor = cs.onErrorContainer
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(ButtonDefaults.MediumContainerHeight)
                            ) {
                                Text("Delete", style = AppText.listRow(cs.onErrorContainer))
                            }
                        }
                    }
                }
            }
        }

        // Developer controls dialog (update status + official developer note)
        val devTarget = editingDevSuggestion
        if (devTarget != null) {
            DeveloperControlsDialog(
                suggestion = devTarget,
                onDismiss = { editingDevSuggestion = null },
                onPublish = { newStatus, newNote ->
                    val targetId = devTarget.id
                    editingDevSuggestion = null
                    SuggestionsRepo.updateDeveloperStatus(targetId, newStatus, newNote) { ok ->
                        if (ok) {
                            bannerIsError = false
                            bannerMessage = "Developer update published."
                        } else {
                            bannerIsError = true
                            bannerMessage = "Couldn't publish update right now. Please try again."
                        }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FeatureBoardCard(
    suggestion: Suggestion,
    devMode: Boolean,
    onRequestDelete: () -> Unit,
    onOpenDevControls: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTouchPalette.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var upvoted by remember(suggestion.id, suggestion.voters) {
        mutableStateOf(SuggestionsRepo.isUpvoted(context, suggestion))
    }
    val displayLikes = suggestion.effectiveLikes
    var reported by remember(suggestion.id) {
        mutableStateOf(SuggestionsRepo.hasReported(context, suggestion.id))
    }
    val canDelete = devMode || SuggestionsRepo.isOwnedByMe(context, suggestion.id)
    val revealWidthPx = with(density) { 132.dp.toPx() }
    val offsetX = remember(suggestion.id) { Animatable(0f) }
    val revealFraction = if (canDelete) (-offsetX.value / revealWidthPx).coerceIn(0f, 1f) else 0f

    val onCardPrimary = if (palette.isDark) cs.onSurface else Color.White
    val onCardSecondary = if (palette.isDark) cs.onSurfaceVariant else Color.White.copy(alpha = 0.86f)
    val onCardMeta = if (palette.isDark) cs.onSurfaceVariant.copy(alpha = 0.76f) else Color.White.copy(alpha = 0.72f)
    val (statusBg, statusFg) = statusBadgeColors(suggestion.status, palette.isDark, cs)
    val deleteBg = if (palette.isDark) cs.errorContainer else Color(0xFFFFE4E6)
    val deleteFg = if (palette.isDark) cs.onErrorContainer else Color(0xFFB91C1C)

    Box(modifier = Modifier.fillMaxWidth()) {
        // Swipe-left revealed Delete button
        if (revealFraction > 0.02f) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = 4.dp)
            ) {
                FilledTonalIconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            offsetX.animateTo(0f, spring(dampingRatio = 1f, stiffness = 420f))
                        }
                        onRequestDelete()
                    },
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = deleteBg,
                        contentColor = deleteFg
                    ),
                    modifier = Modifier
                        .size(IconButtonDefaults.mediumContainerSize())
                        .graphicsLayer {
                            alpha = revealFraction
                            val s = 0.72f + 0.28f * revealFraction
                            scaleX = s
                            scaleY = s
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = "Delete suggestion",
                        modifier = Modifier.size(IconButtonDefaults.mediumIconSize)
                    )
                }
            }
        }

        // Split container layout: left vote container + 4.dp gap + right suggestion container
        val dotColor = if (!devMode && upvoted) palette.primaryBtnBg
        else if (palette.isDark) cs.surfaceContainerHighest
        else Color.White.copy(alpha = 0.24f)
        val dotTextColor = if (!devMode && upvoted) palette.primaryBtnText else onCardPrimary
        val burstColor = if (palette.isDark) cs.primary.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.70f)

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .then(
                    if (canDelete) {
                        Modifier.draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { delta ->
                                scope.launch {
                                    val next = (offsetX.value + delta).coerceIn(-revealWidthPx, 0f)
                                    offsetX.snapTo(next)
                                }
                            },
                            onDragStopped = { velocity ->
                                scope.launch {
                                    val shouldOpen = velocity < -300f || offsetX.value < -revealWidthPx * 0.4f
                                    val target = if (shouldOpen) -revealWidthPx else 0f
                                    offsetX.animateTo(target, spring(dampingRatio = 1f, stiffness = 420f))
                                }
                            }
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            // Left split container: Vote circle (number inside + burst ring) & "votes" subtext
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxHeight()
                    .width(72.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 22.dp,
                            bottomStart = 22.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp
                        )
                    )
                    .background(palette.permRowRest)
                    .then(
                        if (!devMode) {
                            Modifier.clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                SuggestionsRepo.vote(context, suggestion) { nowUpvoted ->
                                    upvoted = nowUpvoted
                                }
                            }
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(44.dp)
                ) {
                    if (!devMode && upvoted) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val radius = size.minDimension * 0.45f
                            val dotRadius = 1.4.dp.toPx()
                            val count = 12
                            for (i in 0 until count) {
                                val angle = (2.0 * PI * i / count)
                                val dx = (center.x + radius * cos(angle)).toFloat()
                                val dy = (center.y + radius * sin(angle)).toFloat()
                                drawCircle(
                                    color = burstColor,
                                    radius = dotRadius,
                                    center = Offset(dx, dy)
                                )
                            }
                        }
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    ) {
                        Text(
                            text = "$displayLikes",
                            style = AppText.footnote(dotTextColor, emphasized = true, tabular = true)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (displayLikes == 1L) "vote" else "votes",
                        style = AppText.footnote(onCardMeta)
                    )
                    if (!devMode) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowUpward,
                            contentDescription = "Upvote",
                            tint = if (upvoted) onCardPrimary else onCardMeta,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    if (!devMode && !canDelete && !reported) {
                        IconButton(
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                SuggestionsRepo.report(context, suggestion.id)
                                reported = true
                            },
                            modifier = Modifier.size(22.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Flag,
                                contentDescription = "Report suggestion",
                                tint = onCardMeta,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            // Right split container: Suggestion text + top-right corner status ribbon
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(
                        RoundedCornerShape(
                            topStart = 8.dp,
                            bottomStart = 8.dp,
                            topEnd = 22.dp,
                            bottomEnd = 22.dp
                        )
                    )
                    .background(palette.permRowRest)
                    .clickable(enabled = offsetX.value < -1f) {
                        scope.launch {
                            offsetX.animateTo(0f, spring(dampingRatio = 1f, stiffness = 420f))
                        }
                    }
            ) {
                // Diagonal 45° corner sash ribbon across the top-right corner
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .width(126.dp)
                        .graphicsLayer {
                            translationX = 34.dp.toPx()
                            translationY = 18.dp.toPx()
                            rotationZ = 45f
                        }
                        .background(statusBg)
                        .padding(vertical = 3.dp)
                ) {
                    Text(
                        text = SuggestionsRepo.statusLabel(suggestion.status),
                        style = TextStyle(
                            color = statusFg,
                            fontSize = 10.sp,
                            lineHeight = 12.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Clip
                    )
                }

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 54.dp, top = 14.dp, bottom = 14.dp)
                ) {
                    Text(
                        text = suggestion.subject,
                        style = TextStyle(
                            color = onCardPrimary,
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (suggestion.description.isNotBlank()) {
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = suggestion.description,
                            style = AppText.footnote(onCardSecondary),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatRelativeTime(suggestion.createdAt),
                            style = AppText.footnote(onCardMeta)
                        )
                        if (devMode) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.primaryBtnBg)
                                    .clickable { onOpenDevControls() }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = "Update status",
                                        tint = palette.primaryBtnText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Update",
                                        style = AppText.footnote(palette.primaryBtnText, emphasized = true)
                                    )
                                }
                            }
                        }
                    }

                    // Official Developer Update block
                    if (suggestion.devNote.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (palette.isDark) cs.surfaceContainerHigh else Color.White.copy(alpha = 0.14f))
                                .padding(10.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Developer update",
                                    style = AppText.footnote(onCardPrimary, emphasized = true)
                                )
                                if (suggestion.devUpdatedAt > 0L) {
                                    Text(
                                        formatRelativeTime(suggestion.devUpdatedAt),
                                        style = AppText.footnote(onCardMeta)
                                    )
                                }
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                suggestion.devNote,
                                style = AppText.footnote(onCardSecondary)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun DeveloperControlsDialog(
    suggestion: Suggestion,
    onDismiss: () -> Unit,
    onPublish: (status: String, devNote: String) -> Unit
) {
    val palette = LocalTouchPalette.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    var selectedStatus by remember(suggestion.id) {
        mutableStateOf(suggestion.status.ifBlank { "under_review" })
    }
    var note by remember(suggestion.id) { mutableStateOf(suggestion.devNote) }
    val statusDescriptions = remember {
        mapOf(
            "under_review" to "We're looking into it.",
            "planned" to "It's on our roadmap!",
            "in_progress" to "We're working on it.",
            "released" to "It's here in the app!",
            "not_planned" to "Not on our roadmap right now."
        )
    }
    val quickNotes = remember {
        listOf(
            "We're evaluating this idea. Thanks for suggesting it!",
            "This is on our roadmap for an upcoming update.",
            "We're actively working on this now!",
            "Shipped in the latest version of Nimo!"
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.50f))
                .clickable(onClick = onDismiss)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Surface(
                color = palette.sheetBg,
                shape = RoundedCornerShape(32.dp),
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .heightIn(max = 680.dp)
                    .clickable(enabled = false) {}
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp)
                ) {
                    // Drag handle pill (matches Nimo's SheetLargeHeader)
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .size(36.dp, 4.dp)
                            .clip(CircleShape)
                            .background(cs.onSurfaceVariant.copy(alpha = 0.35f))
                    )
                    Spacer(Modifier.height(14.dp))

                    // Editorial sheet header
                    Text("Development Status", style = AppText.sheetLargeTitle(palette.sheetOnSurface))
                    Spacer(Modifier.height(2.dp))
                    Text(
                        suggestion.subject,
                        style = AppText.footnote(palette.sheetOnSurfaceVariant),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(14.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            "ROADMAP STATUS",
                            style = AppText.sectionHeader(cs.onSurfaceVariant),
                            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                        )

                        // Grouped M3 Expressive status rows (matches AssistantSettingsSheet)
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            SuggestionsRepo.STATUSES.forEachIndexed { index, (code, label) ->
                                val selected = selectedStatus == code
                                val isFirst = index == 0
                                val isLast = index == SuggestionsRepo.STATUSES.lastIndex
                                val topR = if (isFirst) 22.dp else 6.dp
                                val botR = if (isLast) 22.dp else 6.dp
                                val (badgeBg, badgeFg) = statusBadgeColors(code, palette.isDark, cs)

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(
                                            RoundedCornerShape(
                                                topStart = topR,
                                                topEnd = topR,
                                                bottomStart = botR,
                                                bottomEnd = botR
                                            )
                                        )
                                        .background(if (selected) palette.sheetRowSelected else palette.sheetRowRest)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedStatus = code
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    // Color-coded squircle swatch
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(badgeBg)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(badgeFg)
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(label, style = AppText.listRow(cs.onSurface))
                                        Text(
                                            statusDescriptions[code] ?: "",
                                            style = AppText.footnote(cs.onSurfaceVariant)
                                        )
                                    }

                                    if (selected) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(palette.sheetBtnBg)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = "Selected",
                                                tint = palette.sheetBtnText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(18.dp))
                        Text(
                            "OFFICIAL NOTE",
                            style = AppText.sectionHeader(cs.onSurfaceVariant),
                            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                        )

                        // Quick reply chips for 1-tap developer notes
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(bottom = 10.dp)
                        ) {
                            quickNotes.forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(palette.sheetRowRest)
                                        .clickable {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            note = preset
                                        }
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Text(
                                        text = preset,
                                        style = AppText.footnote(cs.onSurfaceVariant),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // Spacious filled borderless note box (zero strokes)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 160.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (palette.isDark) cs.surfaceContainer else palette.sheetRowRest)
                                .padding(horizontal = 18.dp, vertical = 20.dp)
                        ) {
                            if (note.isEmpty()) {
                                Text(
                                    "Share an official update with users…",
                                    style = TextStyle(
                                        color = cs.inverseOnSurface.copy(alpha = 0.6f),
                                        fontSize = 16.sp,
                                        lineHeight = 22.sp
                                    )
                                )
                            }
                            BasicTextField(
                                value = note,
                                onValueChange = { if (it.length <= SuggestionsRepo.MAX_DEV_NOTE) note = it },
                                textStyle = TextStyle(
                                    color = cs.inverseOnSurface,
                                    fontSize = 16.sp,
                                    lineHeight = 22.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                cursorBrush = SolidColor(cs.inversePrimary),
                                minLines = 6,
                                maxLines = 10,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onDismiss,
                            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.sheetSecondaryBg,
                                contentColor = palette.sheetSecondaryText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(ButtonDefaults.MediumContainerHeight)
                        ) {
                            Text("Cancel", style = AppText.listRow(palette.sheetSecondaryText))
                        }
                        Button(
                            onClick = { onPublish(selectedStatus, note) },
                            shapes = ButtonDefaults.shapesFor(ButtonDefaults.MediumContainerHeight),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.sheetBtnBg,
                                contentColor = palette.sheetBtnText
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(ButtonDefaults.MediumContainerHeight)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                            )
                            Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
                            Text("Publish", style = AppText.listRow(palette.sheetBtnText))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun categoryVisual(category: String): Triple<ImageVector, Color, Color> {
    val cs = MaterialTheme.colorScheme
    return when (category) {
        "Floating assistant" -> Triple(Icons.Rounded.TouchApp, cs.primaryContainer, cs.onPrimaryContainer)
        "Shortcuts" -> Triple(Icons.Rounded.Bolt, cs.tertiaryContainer, cs.onTertiaryContainer)
        "Customization" -> Triple(Icons.Rounded.Palette, cs.secondaryContainer, cs.onSecondaryContainer)
        "Accessibility" -> Triple(Icons.Rounded.AccessibilityNew, cs.errorContainer, cs.onErrorContainer)
        else -> Triple(Icons.Rounded.Lightbulb, cs.surfaceContainerHighest, cs.onSurfaceVariant)
    }
}

/**
 * Clean editorial roadmap list matching the AllTrails reference UI:
 * section headers, elevated squircle thumbnails with subtle vote pill,
 * crisp title + 2-line description, swipe-left delete, and hairline dividers.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RoadmapList(
    suggestions: List<Suggestion>,
    loaded: Boolean,
    devMode: Boolean,
    titleColor: Color,
    bodyColor: Color,
    onRequestDelete: (Suggestion) -> Unit,
    onOpenDevControls: (Suggestion) -> Unit
) {
    val groups = remember(suggestions, devMode) {
        // Heavily reported ideas are hidden from regular users, not from the developer.
        val visible = if (devMode) suggestions else suggestions.filter { it.reports < 3 }
        buildList {
            if (devMode) {
                val flagged = visible.filter { it.reports > 0 }.sortedByDescending { it.reports }
                if (flagged.isNotEmpty()) add("Reported" to flagged)
            }
            addAll(listOf(
                "under_review" to "Under Review",
                "planned" to "Planned",
                "in_progress" to "In Progress",
                "not_planned" to "Not Planned",
                "released" to "Released"
            ).mapNotNull { (code, label) ->
            val items = visible
                .filter { (it.status.ifBlank { "under_review" }) == code }
                .let { list ->
                    when (code) {
                        // Freshly posted ideas surface at the top.
                        "under_review" -> list.sortedByDescending { it.createdAt }
                        // Implemented ideas sink to the bottom, latest shipped first.
                        "released" -> list.sortedByDescending { max(it.devUpdatedAt, it.createdAt) }
                        else -> list.sortedByDescending { it.effectiveLikes }
                    }
                }
            if (items.isEmpty()) null else label to items
            })
        }
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (groups.isEmpty()) {
            Text(
                text = if (loaded) "No ideas yet. Be the first to suggest one!" else "Loading ideas…",
                style = AppText.footnote(bodyColor),
                modifier = Modifier.padding(20.dp)
            )
        }
        groups.forEachIndexed { groupIndex, (label, items) ->
            // Freshly posted ideas stay headerless at the top.
            if (label != "Under Review") {
                RoadmapSectionHeader(label = label, color = bodyColor, isFirst = groupIndex == 0)
            }
            items.forEachIndexed { index, item ->
                RoadmapRow(
                    suggestion = item,
                    devMode = devMode,
                    titleColor = titleColor,
                    bodyColor = bodyColor,
                    showDivider = index < items.lastIndex,
                    onRequestDelete = { onRequestDelete(item) },
                    onOpenDevControls = { onOpenDevControls(item) }
                )
            }
        }
    }
}

@Composable
private fun RoadmapSectionHeader(label: String, color: Color, isFirst: Boolean) {
    Text(
        text = label,
        style = TextStyle(
            color = color,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium
        ),
        modifier = Modifier.padding(
            start = 24.dp,
            end = 24.dp,
            top = if (isFirst) 8.dp else 16.dp,
            bottom = 4.dp
        )
    )
}

private fun statusTileGradient(status: String): Pair<Color, Color> = when (status) {
    "planned" -> Color(0xFF3B82F6) to Color(0xFF1D4ED8)
    "in_progress" -> Color(0xFFF59E0B) to Color(0xFFD97706)
    "released" -> Color(0xFF10B981) to Color(0xFF047857)
    "not_planned" -> Color(0xFFF43F5E) to Color(0xFFBE123C)
    else -> Color(0xFF6366F1) to Color(0xFF4338CA)
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RoadmapRow(
    suggestion: Suggestion,
    devMode: Boolean,
    titleColor: Color,
    bodyColor: Color,
    showDivider: Boolean,
    onRequestDelete: () -> Unit,
    onOpenDevControls: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalTouchPalette.current
    val cs = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    var upvoted by remember(suggestion.id, suggestion.voters) {
        mutableStateOf(SuggestionsRepo.isUpvoted(context, suggestion))
    }
    val displayLikes = suggestion.effectiveLikes
    val canDelete = devMode || SuggestionsRepo.isOwnedByMe(context, suggestion.id)
    val revealWidthPx = with(density) { 132.dp.toPx() }
    val offsetX = remember(suggestion.id) { Animatable(0f) }
    val revealFraction = if (canDelete) (-offsetX.value / revealWidthPx).coerceIn(0f, 1f) else 0f

    val normalizedStatus = suggestion.status.ifBlank { "under_review" }
    val (icon, _, _) = categoryVisual(suggestion.category)
    val (gradStart, gradEnd) = statusTileGradient(normalizedStatus)
    val (chipBg, chipFg) = statusBadgeColors(normalizedStatus, palette.isDark, cs)
    val dividerColor = if (palette.isDark) cs.outlineVariant.copy(alpha = 0.28f) else Color(0xFFEAECEF)
    val outerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(13.dp)
    val frameColor = if (palette.isDark) cs.surfaceContainerHigh else Color.White

    Box(modifier = Modifier.fillMaxWidth()) {
        if (revealFraction > 0.02f) {
            Box(
                contentAlignment = Alignment.CenterEnd,
                modifier = Modifier
                    .matchParentSize()
                    .padding(end = 12.dp)
            ) {
                Button(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        scope.launch {
                            offsetX.animateTo(0f, spring(dampingRatio = 1f, stiffness = 420f))
                        }
                        onRequestDelete()
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = cs.errorContainer,
                        contentColor = cs.onErrorContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    modifier = Modifier
                        .height(ButtonDefaults.MediumContainerHeight)
                        .graphicsLayer {
                            alpha = revealFraction
                            val s = 0.72f + 0.28f * revealFraction
                            scaleX = s
                            scaleY = s
                        }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.MediumIconSize)
                    )
                    Spacer(Modifier.width(ButtonDefaults.MediumIconSpacing))
                    Text(
                        "Delete",
                        style = AppText.footnote(cs.onErrorContainer, emphasized = true)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .background(cs.surface)
                .then(
                    if (canDelete) {
                        Modifier.draggable(
                            orientation = Orientation.Horizontal,
                            state = rememberDraggableState { delta ->
                                scope.launch {
                                    val next = (offsetX.value + delta).coerceIn(-revealWidthPx, 0f)
                                    offsetX.snapTo(next)
                                }
                            },
                            onDragStopped = { velocity ->
                                scope.launch {
                                    val shouldOpen = velocity < -300f || offsetX.value < -revealWidthPx * 0.4f
                                    val target = if (shouldOpen) -revealWidthPx else 0f
                                    offsetX.animateTo(target, spring(dampingRatio = 1f, stiffness = 420f))
                                }
                            }
                        )
                    } else {
                        Modifier
                    }
                )
                .clickable(enabled = devMode || offsetX.value < -1f) {
                    if (offsetX.value < -1f) {
                        scope.launch {
                            offsetX.animateTo(0f, spring(dampingRatio = 1f, stiffness = 420f))
                        }
                    } else if (devMode) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onOpenDevControls()
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Framed, elevated square tile matching AllTrails reference
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .shadow(
                            elevation = if (palette.isDark) 6.dp else 12.dp,
                            shape = outerShape,
                            ambientColor = Color.Black.copy(alpha = 0.16f),
                            spotColor = Color.Black.copy(alpha = 0.22f)
                        )
                        .clip(outerShape)
                        .background(frameColor)
                        .padding(3.dp)
                        .clip(innerShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(gradStart, gradEnd),
                                start = Offset(0f, 0f),
                                end = Offset(220f, 220f)
                            )
                        )
                        .then(
                            if (!devMode) {
                                Modifier.clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    SuggestionsRepo.vote(context, suggestion) { nowUpvoted ->
                                        upvoted = nowUpvoted
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    // Subtle illustrative concentric rings inside the tile
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.14f),
                            radius = size.minDimension * 0.56f,
                            center = Offset(size.width * 0.82f, size.height * 0.18f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.10f),
                            radius = size.minDimension * 0.42f,
                            center = Offset(size.width * 0.15f, size.height * 0.85f)
                        )
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-8).dp)
                            .size(28.dp)
                    )

                    // Compact vote pill docked at the bottom of the tile
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 7.dp)
                            .clip(CircleShape)
                            .background(
                                if (!devMode && upvoted) Color.White
                                else Color.Black.copy(alpha = 0.34f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        if (!devMode) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = if (upvoted) "Remove upvote" else "Upvote",
                                tint = if (upvoted) gradEnd else Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        Text(
                            text = "$displayLikes",
                            style = TextStyle(
                                color = if (!devMode && upvoted) gradEnd else Color.White,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(Modifier.width(20.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = suggestion.subject.ifBlank { "Untitled idea" },
                        style = TextStyle(
                            color = titleColor,
                            fontSize = 17.sp,
                            lineHeight = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (suggestion.description.isNotBlank() || devMode) {
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = suggestion.description.ifBlank { "Tap to update status" },
                            style = TextStyle(
                                color = bodyColor,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.Normal
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (suggestion.devNote.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Developer update · ${suggestion.devNote}",
                            style = AppText.footnote(palette.accent, emphasized = true),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = formatRelativeTime(suggestion.createdAt),
                            style = AppText.footnote(bodyColor)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(chipBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(chipFg)
                            )
                            Text(
                                text = SuggestionsRepo.statusLabel(normalizedStatus),
                                style = AppText.footnote(chipFg, emphasized = true)
                            )
                        }
                    }
                }
            }

            if (showDivider) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .height(1.dp)
                        .background(dividerColor)
                )
            }
        }
    }
}
