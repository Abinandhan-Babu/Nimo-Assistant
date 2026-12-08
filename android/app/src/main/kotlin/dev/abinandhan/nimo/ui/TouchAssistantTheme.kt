package dev.abinandhan.nimo.ui

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import dev.abinandhan.nimo.R
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalTextApi::class)
val OrganizeDisplayFamily = FontFamily(
    Font(
        resId = R.font.organize_variable,
        weight = FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(800)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
fun alloFamily(weight: Int, opsz: Float = 17f, rond: Float = 56f): FontFamily = FontFamily(
    Font(
        resId = R.font.allo_variable,
        weight = FontWeight(weight.coerceIn(100, 900)),
        variationSettings = FontVariation.Settings(
            FontVariation.weight(weight.coerceIn(100, 900)),
            FontVariation.opticalSizing(opsz.coerceIn(9f, 32f).sp),
            FontVariation.Setting("ROND", rond.coerceIn(0f, 100f))
        )
    )
)

/**
 * Apple HIG iOS typography hierarchy powered by Allo variable font +
 * Organize condensed variable font for the largest capitalized display headers.
 */
object AppText {
    private val alloHeadline = alloFamily(620, 17f, 60f)
    private val alloListRow = alloFamily(520, 17f, 52f)
    private val alloCallout = alloFamily(480, 16f, 50f)
    private val alloFootnote = alloFamily(430, 13f, 44f)
    private val alloFootnoteBold = alloFamily(600, 13f, 54f)
    private val alloSection = alloFamily(560, 13f, 46f)
    private val alloCaption = alloFamily(560, 12f, 52f)
    private val alloSymbol = alloFamily(640, 18f, 80f)

    fun largeTitle(color: Color = Color.White) = TextStyle(
        fontFamily = OrganizeDisplayFamily,
        fontSize = 48.sp,
        lineHeight = 51.sp,
        letterSpacing = 1.2.sp,
        color = color
    )

    fun sheetLargeTitle(color: Color = Color.White) = TextStyle(
        fontFamily = OrganizeDisplayFamily,
        fontSize = 30.sp,
        lineHeight = 33.sp,
        letterSpacing = 0.8.sp,
        color = color
    )

    fun headline(color: Color = Color.White) = TextStyle(
        fontFamily = alloHeadline,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.41).sp,
        color = color
    )

    /** Display header: always the Organize font. */
    fun header(color: Color = Color.White) = TextStyle(
        fontFamily = OrganizeDisplayFamily,
        fontSize = 22.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.5.sp,
        color = color
    )

    fun listRow(color: Color = Color.White) = TextStyle(
        fontFamily = alloListRow,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.41).sp,
        color = color
    )

    fun callout(color: Color = Color.White) = TextStyle(
        fontFamily = alloCallout,
        fontSize = 16.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.31).sp,
        color = color
    )

    fun sectionHeader(color: Color = Color.White.copy(alpha = 0.62f)) = TextStyle(
        fontFamily = alloSection,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.45.sp,
        fontFeatureSettings = "tnum",
        color = color
    )

    fun footnote(
        color: Color = Color.White.copy(alpha = 0.78f),
        emphasized: Boolean = false,
        tabular: Boolean = false
    ) = TextStyle(
        fontFamily = if (emphasized) alloFootnoteBold else alloFootnote,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.08).sp,
        fontFeatureSettings = if (tabular) "tnum" else null,
        color = color
    )

    fun caption1(color: Color = Color.White.copy(alpha = 0.92f)) = TextStyle(
        fontFamily = alloCaption,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = color
    )

    fun symbol(sizeSp: Float = 17f, color: Color = Color.White) = TextStyle(
        fontFamily = alloSymbol,
        fontSize = sizeSp.sp,
        lineHeight = sizeSp.sp,
        color = color
    )
}

/**
 * Material 3 Expressive 8-sided soft scallop shape matching FloatingAssistantService.
 * Uses data class equality + a shared singleton so Compose never recomputes outlines needlessly.
 */
data class M3Scallop8Shape(private val lobeAmplitude: Double = 0.062) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseRx = (size.width / 2f) / (1.0 + lobeAmplitude)
        val baseRy = (size.height / 2f) / (1.0 + lobeAmplitude)
        val steps = 96
        for (i in 0..steps) {
            val theta = (2.0 * Math.PI * i) / steps
            val factor = 1.0 + lobeAmplitude * cos(8.0 * theta)
            val x = (cx + baseRx * factor * cos(theta)).toFloat()
            val y = (cy + baseRy * factor * sin(theta)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return Outline.Generic(path)
    }
}

val Scallop8Shape: Shape = M3Scallop8Shape()

@Immutable
data class TouchUiPalette(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val ribbonColor: Color,
    val topGlowColor: Color,
    val headerTint: Color,
    val primaryBtnBg: Color,
    val primaryBtnText: Color,
    val secondaryBtnBg: Color,
    val secondaryBtnContent: Color,
    val permRowRest: Color,
    val permRowPressed: Color,
    val sheetBg: Color,
    val sheetRowRest: Color,
    val sheetRowSelected: Color,
    val sheetRowPressed: Color,
    val sheetOnSurface: Color,
    val sheetOnSurfaceVariant: Color,
    val sheetBtnBg: Color,
    val sheetBtnText: Color,
    val sheetSecondaryBg: Color,
    val sheetSecondaryText: Color,
    val dialogBg: Color,
    val toastBg: Color,
    val toastContent: Color,
    val accent: Color,
    val onAccent: Color,
    val logoRes: Int
)

private val LightUiPalette = TouchUiPalette(
    isDark = false,
    bgTop = Color(0xFF0F92FF),
    bgMid = Color(0xFF0A74FF),
    bgBottom = Color(0xFF0055E6),
    ribbonColor = Color.White.copy(alpha = 0.075f),
    topGlowColor = Color.White.copy(alpha = 0.16f),
    headerTint = Color(0xFF0E8CFF),
    primaryBtnBg = Color.White,
    primaryBtnText = Color(0xFF1D36A8),
    secondaryBtnBg = Color.White.copy(alpha = 0.22f),
    secondaryBtnContent = Color.White,
    permRowRest = Color.White.copy(alpha = 0.16f),
    permRowPressed = Color.White.copy(alpha = 0.25f),
    sheetBg = Color.White,
    sheetRowRest = Color(0xFFF3F5F9),
    sheetRowSelected = Color(0xFFE3EEFF),
    sheetRowPressed = Color(0xFFD6E4FA),
    sheetOnSurface = Color(0xFF111827),
    sheetOnSurfaceVariant = Color(0xFF526074),
    sheetBtnBg = Color(0xFF0A74FF),
    sheetBtnText = Color.White,
    sheetSecondaryBg = Color(0xFFE8EEF7),
    sheetSecondaryText = Color(0xFF1E293B),
    dialogBg = Color.White,
    toastBg = Color(0xFF101929),
    toastContent = Color.White,
    accent = Color(0xFF0A74FF),
    onAccent = Color.White,
    logoRes = R.drawable.ic_launcher_light
)

/**
 * Builds a true Material 3 themed Dark Mode palette directly from the active
 * M3 ColorScheme (Dynamic Color / Material You on Android 12+ Pixel devices,
 * or M3 tonal dark fallback on older Android versions).
 */
private fun m3DarkUiPalette(cs: ColorScheme): TouchUiPalette = TouchUiPalette(
    isDark = true,
    bgTop = cs.surfaceContainerLow,
    bgMid = cs.surface,
    bgBottom = cs.surfaceContainerLowest,
    ribbonColor = cs.primaryContainer.copy(alpha = 0.18f),
    topGlowColor = cs.primary.copy(alpha = 0.14f),
    headerTint = cs.surfaceContainer,
    primaryBtnBg = cs.primary,
    primaryBtnText = cs.onPrimary,
    secondaryBtnBg = cs.secondaryContainer,
    secondaryBtnContent = cs.onSecondaryContainer,
    permRowRest = cs.surfaceContainerHigh,
    permRowPressed = cs.surfaceContainerHighest,
    sheetBg = cs.surfaceContainerLow,
    sheetRowRest = cs.surfaceContainer,
    sheetRowSelected = cs.secondaryContainer.copy(alpha = 0.65f),
    sheetRowPressed = cs.surfaceContainerHighest,
    sheetOnSurface = cs.onSurface,
    sheetOnSurfaceVariant = cs.onSurfaceVariant,
    sheetBtnBg = cs.primary,
    sheetBtnText = cs.onPrimary,
    sheetSecondaryBg = cs.secondaryContainer,
    sheetSecondaryText = cs.onSecondaryContainer,
    dialogBg = cs.surfaceContainerHigh,
    toastBg = cs.inverseSurface,
    toastContent = cs.inverseOnSurface,
    accent = cs.primary,
    onAccent = cs.onPrimary,
    logoRes = R.drawable.ic_launcher_dark
)

val LocalTouchPalette = staticCompositionLocalOf { LightUiPalette }

private val TouchLightColorScheme = lightColorScheme(
    primary = Color(0xFF0A74FF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E8FF),
    onPrimaryContainer = Color(0xFF0D3068),
    secondary = Color(0xFF4F46E5),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE8EEF7),
    onSecondaryContainer = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    onSurfaceVariant = Color(0xFF526074),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFF3F5F9),
    surfaceContainerHigh = Color(0xFFEAEFF6),
    surfaceContainerHighest = Color(0xFFDDE5F0),
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFFB91C1C)
)

private val TouchDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    secondary = Color(0xFFC2E7FF),
    onSecondary = Color(0xFF003355),
    secondaryContainer = Color(0xFF394457),
    onSecondaryContainer = Color(0xFFD7E3F7),
    surface = Color(0xFF111318),
    onSurface = Color(0xFFE2E2E9),
    onSurfaceVariant = Color(0xFFC4C6D0),
    surfaceContainerLowest = Color(0xFF0C0E13),
    surfaceContainerLow = Color(0xFF191C20),
    surfaceContainer = Color(0xFF1D2024),
    surfaceContainerHigh = Color(0xFF282A2F),
    surfaceContainerHighest = Color(0xFF33353A)
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TouchAssistantExpressiveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = if (darkTheme) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            dynamicDarkColorScheme(context)
        } else {
            TouchDarkColorScheme
        }
    } else {
        TouchLightColorScheme
    }
    val palette = if (darkTheme) m3DarkUiPalette(colorScheme) else LightUiPalette

    CompositionLocalProvider(LocalTouchPalette provides palette) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = NimoTypography,
            content = content
        )
    }
}

/** App-wide M3 typography: every default-styled component uses the NIMO font. */
private fun Typography.withFontFamily(family: FontFamily): Typography = Typography(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family),
    titleLarge = titleLarge.copy(fontFamily = family),
    titleMedium = titleMedium.copy(fontFamily = family),
    titleSmall = titleSmall.copy(fontFamily = family),
    bodyLarge = bodyLarge.copy(fontFamily = family),
    bodyMedium = bodyMedium.copy(fontFamily = family),
    bodySmall = bodySmall.copy(fontFamily = family),
    labelLarge = labelLarge.copy(fontFamily = family),
    labelMedium = labelMedium.copy(fontFamily = family),
    labelSmall = labelSmall.copy(fontFamily = family)
)

val NimoTypography: Typography = Typography()
    .withFontFamily(alloFamily(480, 16f, 50f))
    .withHeaderFamily(OrganizeDisplayFamily)

/** Display + headline styles are headers: they always use the Organize font. */
private fun Typography.withHeaderFamily(family: FontFamily): Typography = copy(
    displayLarge = displayLarge.copy(fontFamily = family),
    displayMedium = displayMedium.copy(fontFamily = family),
    displaySmall = displaySmall.copy(fontFamily = family),
    headlineLarge = headlineLarge.copy(fontFamily = family),
    headlineMedium = headlineMedium.copy(fontFamily = family),
    headlineSmall = headlineSmall.copy(fontFamily = family)
)
