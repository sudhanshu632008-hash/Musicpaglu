package com.sudhanshu.musicpaglu.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min

/**
 * Semantic colour tokens for Music Paglu's Neo-Brutalist (BETA) design system.
 *
 * Exact palette:
 * - Light: Background #F5F0E6, Surface #FFFDF6, Text #171717 / #55514A,
 *   Cobalt #3155E7, Acid Yellow #F5D547, Coral #FF705F, Green #70C98B, Border #171717.
 * - Dark: Background #151515, Surface #222222, Elevated #2B2B2B, Text #FFF8E9 / #C2BBAE,
 *   Cobalt #6683FF, Yellow #F5D547, Coral #FF8070, Green #70C98B, Border #F5F0E6.
 */
@Immutable
data class NeoBrutalistPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val ink: Color,
    val inkMuted: Color,
    val primary: Color,
    val onPrimary: Color,
    val accentYellow: Color,
    val onAccentYellow: Color,
    val accentCobalt: Color,
    val onAccentCobalt: Color,
    val accentLime: Color,
    val onAccentLime: Color,
    val accentCoral: Color,
    val onAccentCoral: Color,
    val accentRed: Color,
    val onAccentRed: Color,
    val border: Color,
    val outlineVariant: Color,
    val shadow: Color,
    val heroShadow: Color,
) {
    /** Semantic aliases for the green accent (#70C98B). */
    val accentGreen: Color get() = accentLime
    val onAccentGreen: Color get() = onAccentLime
    val accentMint: Color get() = accentLime
    val onAccentMint: Color get() = onAccentLime
}

private val BrutalInkDark = Color(0xFF171717)
private val BrutalInkLight = Color(0xFFFFF8E9)
private val BrutalBorderLight = Color(0xFFF5F0E6)

val NeoBrutalistLightPalette = NeoBrutalistPalette(
    isDark = false,
    canvas = Color(0xFFF5F0E6),          // Light Background
    surface = Color(0xFFFFFDF6),         // Light Surface
    surfaceMuted = Color(0xFFECE5D6),    // Sunk paper surface
    ink = BrutalInkDark,                 // Primary Text #171717
    inkMuted = Color(0xFF55514A),        // Secondary Text #55514A
    primary = Color(0xFF3155E7),         // Cobalt #3155E7
    onPrimary = Color(0xFFFFFDF6),
    accentYellow = Color(0xFFF5D547),    // Acid Yellow #F5D547
    onAccentYellow = BrutalInkDark,
    accentCobalt = Color(0xFF3155E7),    // Cobalt #3155E7
    onAccentCobalt = Color(0xFFFFFDF6),
    accentLime = Color(0xFF70C98B),      // Green #70C98B
    onAccentLime = BrutalInkDark,
    accentCoral = Color(0xFFFF705F),     // Coral #FF705F
    onAccentCoral = BrutalInkDark,
    accentRed = Color(0xFFD1213B),       // High-contrast destructive red
    onAccentRed = Color(0xFFFFFDF6),
    border = BrutalInkDark,              // Borders #171717
    outlineVariant = Color(0xFFD2C8B4),
    shadow = BrutalInkDark,
    heroShadow = BrutalInkDark,
)

val NeoBrutalistDarkPalette = NeoBrutalistPalette(
    isDark = true,
    canvas = Color(0xFF151515),          // Dark Background #151515
    surface = Color(0xFF222222),         // Dark Surface #222222
    surfaceMuted = Color(0xFF2B2B2B),    // Elevated Surface #2B2B2B
    ink = BrutalInkLight,                // Primary Text #FFF8E9
    inkMuted = Color(0xFFC2BBAE),        // Secondary Text #C2BBAE
    primary = Color(0xFF6683FF),         // Cobalt #6683FF
    onPrimary = BrutalInkDark,
    accentYellow = Color(0xFFF5D547),    // Yellow #F5D547
    onAccentYellow = BrutalInkDark,
    accentCobalt = Color(0xFF6683FF),    // Cobalt #6683FF
    onAccentCobalt = BrutalInkDark,
    accentLime = Color(0xFF70C98B),      // Green #70C98B
    onAccentLime = BrutalInkDark,
    accentCoral = Color(0xFFFF8070),     // Coral #FF8070
    onAccentCoral = BrutalInkDark,
    accentRed = Color(0xFFFF8070),       // Coral-red alert
    onAccentRed = BrutalInkDark,
    border = BrutalBorderLight,          // Borders #F5F0E6
    outlineVariant = Color(0xFF423E38),
    shadow = Color(0xFF000000),
    heroShadow = Color(0xFF6683FF),      // Crisp cobalt offset shadow in dark mode
)

/**
 * Structural tokens for crisp Neo-Brutalist geometry.
 * All shapes are pre-allocated singletons to avoid allocations during scroll/recomposition.
 */
object NeoBrutalistTokens {
    val CornerSharp: Dp = 10.dp
    val CornerCard: Dp = 16.dp
    val CornerLarge: Dp = 20.dp
    val CornerSheet: Dp = 22.dp

    val BorderThin: Dp = 1.5.dp
    val BorderStandard: Dp = 2.dp
    val BorderHeavy: Dp = 2.5.dp

    val ShadowCompact: Dp = 2.5.dp
    val ShadowStandard: Dp = 4.dp
    val ShadowHero: Dp = 5.5.dp

    /** Fast, snappy mechanical press duration (matches physical key depression). */
    const val PressMs: Int = 55

    val ChipShape: RoundedCornerShape = RoundedCornerShape(percent = 50)
    val PillShape: RoundedCornerShape = RoundedCornerShape(percent = 50)
    val ArtShape: RoundedCornerShape = RoundedCornerShape(12.dp)
    val CardShape: RoundedCornerShape = RoundedCornerShape(CornerCard)
    val ControlShape: RoundedCornerShape = RoundedCornerShape(CornerCard)
    val LargeShape: RoundedCornerShape = RoundedCornerShape(CornerLarge)
    val SheetShape: RoundedCornerShape = RoundedCornerShape(topStart = CornerSheet, topEnd = CornerSheet)

    /** Resolves a cached [RoundedCornerShape] for common radii to avoid per-frame allocations. */
    fun shapeFor(cornerRadius: Dp): RoundedCornerShape = when (cornerRadius) {
        CornerSharp -> RoundedCornerShape(CornerSharp)
        CornerCard -> CardShape
        CornerLarge -> LargeShape
        else -> RoundedCornerShape(cornerRadius)
    }
}

/** WCAG contrast ratio between two opaque colours (1f..21f). */
fun brutalContrastRatio(a: Color, b: Color): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
}

/** Picks deep ink or warm paper ink for maximum legibility on [fill]. */
fun brutalContentOn(fill: Color): Color {
    val onDark = brutalContrastRatio(fill, BrutalInkDark)
    val onLight = brutalContrastRatio(fill, BrutalInkLight)
    return if (onDark >= onLight) BrutalInkDark else BrutalInkLight
}

/**
 * Album-art-adaptive Neo-Brutalist page background.
 *
 * Softens an extracted album [accent] toward the paper ground (Light) or night
 * ground (Dark) until WCAG 7:1 contrast against the mode's ink colour is guaranteed.
 */
fun brutalReadablePage(accent: Color, dark: Boolean, minContrast: Float = 7f): Color {
    val p = neoBrutalistPaletteFor(dark)
    val solid = accent.copy(alpha = 1f)
    var candidate = lerp(p.canvas, solid, if (dark) 0.24f else 0.22f)
    val pole = if (dark) Color(0xFF0E0E0E) else Color(0xFFFFFDF6)
    var step = 0
    while (brutalContrastRatio(candidate, p.ink) < minContrast && step < 24) {
        candidate = lerp(candidate, pole, 0.14f)
        step++
    }
    return candidate
}

/** Palette for [dark] mode. Pure, for unit tests and non-composable helpers. */
fun neoBrutalistPaletteFor(dark: Boolean): NeoBrutalistPalette =
    if (dark) NeoBrutalistDarkPalette else NeoBrutalistLightPalette

/** Complete Material 3 [ColorScheme] backed by [NeoBrutalistPalette]. */
fun neoBrutalistColorScheme(dark: Boolean): ColorScheme {
    val p = neoBrutalistPaletteFor(dark)
    return if (dark) {
        darkColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.accentYellow,
            onPrimaryContainer = p.onAccentYellow,
            secondary = p.accentLime,
            onSecondary = p.onAccentLime,
            secondaryContainer = p.accentLime,
            onSecondaryContainer = p.onAccentLime,
            tertiary = p.accentCoral,
            onTertiary = p.onAccentCoral,
            tertiaryContainer = p.accentCoral,
            onTertiaryContainer = p.onAccentCoral,
            background = p.canvas,
            onBackground = p.ink,
            surface = p.surface,
            onSurface = p.ink,
            surfaceVariant = p.surfaceMuted,
            onSurfaceVariant = p.inkMuted,
            surfaceContainerLowest = p.canvas,
            surfaceContainerLow = p.surface,
            surfaceContainer = p.surface,
            surfaceContainerHigh = p.surfaceMuted,
            surfaceContainerHighest = Color(0xFF353535),
            outline = p.border,
            outlineVariant = p.outlineVariant,
            error = p.accentRed,
            onError = p.onAccentRed,
        )
    } else {
        lightColorScheme(
            primary = p.primary,
            onPrimary = p.onPrimary,
            primaryContainer = p.accentYellow,
            onPrimaryContainer = p.onAccentYellow,
            secondary = p.accentLime,
            onSecondary = p.onAccentLime,
            secondaryContainer = p.accentLime,
            onSecondaryContainer = p.onAccentLime,
            tertiary = p.accentCoral,
            onTertiary = p.onAccentCoral,
            tertiaryContainer = p.accentCoral,
            onTertiaryContainer = p.onAccentCoral,
            background = p.canvas,
            onBackground = p.ink,
            surface = p.surface,
            onSurface = p.ink,
            surfaceVariant = p.surfaceMuted,
            onSurfaceVariant = p.inkMuted,
            surfaceContainerLowest = p.surface,
            surfaceContainerLow = p.canvas,
            surfaceContainer = p.surface,
            surfaceContainerHigh = p.surfaceMuted,
            surfaceContainerHighest = Color(0xFFE5DEC9),
            outline = p.border,
            outlineVariant = p.outlineVariant,
            error = p.accentRed,
            onError = p.onAccentRed,
        )
    }
}

/** Bold, editorial Neo-Brutalist type hierarchy layered over the app's base typography. */
fun neoBrutalistTypography(base: Typography): Typography = base.copy(
    displayLarge = base.displayLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.9).sp),
    headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.Black, letterSpacing = (-0.7).sp),
    headlineMedium = base.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.4).sp),
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.25).sp),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.1).sp),
    bodyLarge = base.bodyLarge.copy(fontWeight = FontWeight.Medium),
    bodyMedium = base.bodyMedium.copy(fontWeight = FontWeight.Medium),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.25.sp),
    labelMedium = base.labelMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp),
    labelSmall = base.labelSmall.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 0.45.sp),
)

/**
 * Active [NeoBrutalistPalette] provided ONCE at root [BitChordTheme] (and [ChromeTheme]).
 * Null whenever Neo-Brutalist Beta is not active.
 */
val LocalNeoBrutalistPalette = staticCompositionLocalOf<NeoBrutalistPalette?> { null }

/** Whether the Neo-Brutalist (BETA) quick theme is active. Zero-overhead read-only lookup. */
@Composable
@ReadOnlyComposable
fun neoBrutalistTheme(): Boolean = LocalNeoBrutalistPalette.current != null

/** Current Neo-Brutalist palette, falling back to luminance-matched palette if read outside root provider. */
@Composable
@ReadOnlyComposable
fun neoBrutalistPalette(): NeoBrutalistPalette =
    LocalNeoBrutalistPalette.current
        ?: neoBrutalistPaletteFor(MaterialTheme.colorScheme.background.luminance() < 0.5f)

/**
 * Draws a crisp, zero-blur hard offset shadow behind ANY [Shape] (circle, pill, rounded card)
 * without forcing boxy corners.
 */
fun Modifier.neoBrutalistShadow(
    offset: Dp = NeoBrutalistTokens.ShadowStandard,
    color: Color,
    cornerRadius: Dp = NeoBrutalistTokens.CornerCard,
    shape: Shape = NeoBrutalistTokens.shapeFor(cornerRadius),
): Modifier = drawWithCache {
    val shift = offset.toPx()
    val outline = if (shift > 0.1f) shape.createOutline(size, layoutDirection, this) else null
    onDrawBehind {
        if (outline != null) {
            translate(left = shift, top = shift) {
                drawOutline(outline = outline, color = color)
            }
        }
    }
}

/**
 * Complete Neo-Brutalist surface preserving the exact [shape] (circle, pill, or rounded card):
 * hard offset shadow, 100% opaque high-contrast fill, and crisp thick ink outline.
 */
fun Modifier.neoBrutalistSurface(
    fill: Color,
    borderColor: Color,
    shadowColor: Color,
    borderWidth: Dp = NeoBrutalistTokens.BorderStandard,
    shadowOffset: Dp = NeoBrutalistTokens.ShadowStandard,
    cornerRadius: Dp = NeoBrutalistTokens.CornerCard,
    shape: Shape = NeoBrutalistTokens.shapeFor(cornerRadius),
): Modifier = this
    .then(if (shadowOffset > 0.dp) Modifier.neoBrutalistShadow(shadowOffset, shadowColor, cornerRadius, shape) else Modifier)
    .clip(shape)
    .background(fill, shape)
    .border(borderWidth, borderColor, shape)

/**
 * Universal, zero-recomposition 3D physical press surface for ANY interactive Neo-Brutalist
 * button, pill, circle, chip, or tile.
 *
 * Uses [PointerEventPass.Initial] without consuming events so nested `clickable`, `IconButton`,
 * `combinedClickable`, and `navTabClickable` handlers fire normally while the button physically
 * translates down-right by [shadowOffset] and collapses its hard offset shadow to 0dp on touch,
 * then springs cleanly back to raised 3D height on release.
 */
@Composable
fun Modifier.neoBrutalist3DInteractive(
    fill: Color,
    borderColor: Color,
    shadowColor: Color,
    shape: Shape,
    borderWidth: Dp = NeoBrutalistTokens.BorderStandard,
    shadowOffset: Dp = NeoBrutalistTokens.ShadowCompact,
    enabled: Boolean = true,
): Modifier {
    val pressProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    return this
        .pointerInput(enabled) {
            if (!enabled) return@pointerInput
            awaitPointerEventScope {
                while (true) {
                    val down = awaitPointerEvent(PointerEventPass.Initial)
                    if (down.changes.any { it.pressed }) {
                        scope.launch {
                            pressProgress.animateTo(1f, tween(NeoBrutalistTokens.PressMs))
                        }
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.none { it.pressed }) {
                                scope.launch {
                                    pressProgress.animateTo(
                                        0f,
                                        spring(
                                            dampingRatio = 0.72f,
                                            stiffness = Spring.StiffnessHigh,
                                        ),
                                    )
                                }
                                break
                            }
                        }
                    }
                }
            }
        }
        .graphicsLayer {
            val p = pressProgress.value
            val delta = if (p > 0.001f) shadowOffset.toPx() * p else 0f
            translationX = delta
            translationY = delta
            clip = false
        }
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val maxShift = shadowOffset.toPx()
            onDrawBehind {
                val remaining = maxShift * (1f - pressProgress.value)
                if (remaining > 0.25f) {
                    translate(left = remaining, top = remaining) {
                        drawOutline(outline = outline, color = shadowColor)
                    }
                }
            }
        }
        .clip(shape)
        .background(fill, shape)
        .border(borderWidth, borderColor, shape)
}

/**
 * Legacy helper retained for binary/source compatibility; shifts down-right on press.
 */
@Composable
fun Modifier.neoBrutalistTactilePress(
    interactionSource: InteractionSource,
    pressShift: Dp = 2.dp,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val progress by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = NeoBrutalistTokens.PressMs),
        label = "neoBrutalistPress",
    )
    return this.graphicsLayer {
        val delta = pressShift.toPx() * progress
        translationX = delta
        translationY = delta
    }
}

/**
 * Neo-Brutalist frame for album covers, track thumbnails, and artist sleeves.
 */
@Composable
@ReadOnlyComposable
fun Modifier.neoBrutalistArtwork(
    cornerRadius: Dp = NeoBrutalistTokens.CornerSharp,
    borderWidth: Dp = NeoBrutalistTokens.BorderStandard,
    shadowOffset: Dp = NeoBrutalistTokens.ShadowStandard,
    heroShadow: Boolean = false,
): Modifier {
    val p = neoBrutalistPalette()
    val shape = NeoBrutalistTokens.shapeFor(cornerRadius)
    val shadow = if (heroShadow) p.heroShadow else p.shadow
    return this
        .then(if (shadowOffset > 0.dp) Modifier.neoBrutalistShadow(shadowOffset, shadow, cornerRadius, shape) else Modifier)
        .clip(shape)
        .border(borderWidth, p.border, shape)
}
