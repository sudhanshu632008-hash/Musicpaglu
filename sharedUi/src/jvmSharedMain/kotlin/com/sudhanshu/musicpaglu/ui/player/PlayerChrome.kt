package com.sudhanshu.musicpaglu.ui.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSupported
import androidx.compose.ui.graphics.layer.drawLayer

/**
 * Whether the player's glyphs and secondary text are blended into the backdrop
 * rather than laid over it. Off wherever it isn't provided, and while a music
 * video fills the landscape player: the video is free to go bright under the controls.
 */
internal val LocalPlayerChrome = compositionLocalOf { false }

/**
 * Whether the boosted chrome (the bottom row, the bars, the timestamps) is
 * dodged a touch less: over the mesh backdrops, which are already lit with
 * the cover's own colours, the full boost read as too bright. The blurred
 * cover and a Spotify Canvas, darker under the controls, keep it whole.
 */
internal val LocalChromeSoftened = compositionLocalOf { false }

/**
 * How strong a control's "full" white is while the blend is on. Solid white comes
 * out of [additiveChrome] as solid white, with none of the backdrop in it.
 */
internal const val CHROME_FULL_ALPHA = 0.73f

/** How far below its plain strength blended content is drawn, so more of the backdrop comes through. */
private const val CHROME_ALPHA_DROP = 0.15f

/** White at [alpha], or that less [CHROME_ALPHA_DROP] while the blend is on. */
@Composable
@ReadOnlyComposable
internal fun chromeWhite(alpha: Float): Color =
    Color.White.copy(alpha = if (LocalPlayerChrome.current) alpha - CHROME_ALPHA_DROP else alpha)

/**
 * What [vibrantChrome] content is drawn in: a neutral ink, so the hue is all the backdrop's.
 * Its grey sets the dodge's gain, 1 / (1 - grey): 0x99 is about 2.5x. At 0xB4 (3.4x) an
 * already bright or saturated patch of artwork clipped to a flat, loud colour.
 */
val VibrantChromeInk = Color(0xFF999999).copy(alpha = 1f - CHROME_ALPHA_DROP)

/** Stronger dodge ink for timestamps and lock-screen scrubber/action rows. */
internal val BrightChromeInk = Color(0xFFB4B4B4)

/** [BrightChromeInk] a touch down, about 2.75x, for [LocalChromeSoftened]. */
private val SoftenedChromeInk = Color(0xFFA2A2A2)

/**
 * Dodge multiplies, and nothing times black is still black. Laid under the dodge
 * so a glyph on a pure black backdrop is lifted with it rather than vanishing.
 */
private const val VIBRANT_CHROME_FLOOR = 0.12f

@Composable
@ReadOnlyComposable
internal fun brightRowInk(): Color = when {
    LocalChromeSoftened.current -> SoftenedChromeInk
    else -> BrightChromeInk
}

internal fun Modifier.brightRowChrome(chrome: Boolean): Modifier = vibrantChrome(chrome)

private const val SLIDER_TRACK_ALPHA = 0.6f

internal data class SliderInk(val active: Color, val inactive: Color, val marker: Color)

@Composable
@ReadOnlyComposable
internal fun sliderInk(): SliderInk? =
    if (LocalPlayerChrome.current) {
        val ink = brightRowInk()
        SliderInk(
            active = ink,
            inactive = ink.copy(alpha = SLIDER_TRACK_ALPHA),
            marker = ink.copy(alpha = 0.45f),
        )
    } else {
        null
    }

/**
 * Adds the content onto the backdrop, so the artwork's colour comes through the
 * glyph as a tinted white instead of the glyph covering it.
 */
fun Modifier.additiveChrome(enabled: Boolean): Modifier =
    if (!enabled) {
        this
    } else {
        drawWithCache {
            val layer = obtainGraphicsLayer().apply { blendMode = BlendMode.Plus }
            onDrawWithContent {
                layer.record { this@onDrawWithContent.drawContent() }
                drawLayer(layer)
            }
        }
    }

/**
 * Colour-dodges content drawn in [VibrantChromeInk], about 2.5x the backdrop, so
 * the artwork's colour comes back brighter and more saturated rather than paler.
 * Where the platform has no dodge the ink is added instead, as [additiveChrome].
 */
fun Modifier.vibrantChrome(enabled: Boolean): Modifier =
    if (!enabled || !BlendMode.ColorDodge.isSupported()) {
        additiveChrome(enabled)
    } else {
        drawWithCache {
            val floor = obtainGraphicsLayer().apply {
                blendMode = BlendMode.Plus
                alpha = VIBRANT_CHROME_FLOOR
            }
            val dodge = obtainGraphicsLayer().apply { blendMode = BlendMode.ColorDodge }
            onDrawWithContent {
                floor.record { this@onDrawWithContent.drawContent() }
                dodge.record { this@onDrawWithContent.drawContent() }
                drawLayer(floor)
                drawLayer(dodge)
            }
        }
    }
