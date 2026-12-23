package com.sudhanshu.musicpaglu.ui.screens

import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sudhanshu.musicpaglu.data.settings.CustomizationSettings

/**
 * Coordinates smooth, unhurried Mochy-style floating-card zoom morphing between
 * the main Settings Bento hub (`"settings"`) and any opened Settings sub-page
 * (`"settings:<CATEGORY>"`, `"account_scrobbling"`, `"sources"`,
 * `"listen_together"`, `"equalizer"`).
 *
 * Uses a continuous deceleration curve (avoiding instant-snap Bezier curves)
 * so tapping any Bento tile visibly and smoothly expands a rounded floating
 * window into the full page, and back navigation folds it gracefully back into
 * the exact Bento slot — while keeping live Vibrant / Winter / Liquid Glass
 * backgrounds 100% visible on every single frame.
 */
object SettingsMorph {
    var originKey by mutableStateOf<String?>(null)
        private set

    var originBounds by mutableStateOf<Rect?>(null)
        private set

    var originCornerDp by mutableFloatStateOf(22f)
        private set

    var originColor by mutableStateOf(Color.Unspecified)
        private set

    fun capture(
        key: String,
        bounds: Rect?,
        cornerDp: Float = 22f,
        surfaceColor: Color = Color.Unspecified,
    ) {
        if (bounds == null || bounds.width <= 1f || bounds.height <= 1f) {
            clear()
            return
        }
        originKey = key
        originBounds = bounds
        originCornerDp = cornerDp
        originColor = surfaceColor
    }

    fun matches(from: String, to: String): Boolean {
        val k = originKey ?: return false
        if (originBounds == null) return false
        return (from == "settings" && to == k) || (from == k && to == "settings")
    }

    fun isOpening(from: String, to: String): Boolean {
        val k = originKey ?: return false
        return from == "settings" && to == k && originBounds != null
    }

    fun clear() {
        originKey = null
        originBounds = null
        originColor = Color.Unspecified
    }

    // Smooth, unhurried Mochy-like continuous open & fold-back timings.
    const val OPEN_MS = 680
    const val CLOSE_MS = 580

    // Continuous smooth ease-out curve (no abrupt first-80ms snap).
    val OpenEasing = CubicBezierEasing(0.22f, 0.61f, 0.36f, 1.0f)
    val CloseEasing = CubicBezierEasing(0.25f, 0.65f, 0.35f, 1.0f)
}

/**
 * Wraps a Settings sub-page so it smoothly zooms and glides out of (and back
 * into) the tapped Bento card's position when [enabled] is true and
 * [SettingsMorph] holds a matching origin for [key].
 */
@Composable
fun SettingsMorphPage(
    key: String,
    visibility: Transition<EnterExitState>,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val active = enabled && SettingsMorph.originKey == key && SettingsMorph.originBounds != null
    if (!active) {
        Box(modifier = modifier.fillMaxSize(), content = content)
        return
    }

    val closing = visibility.targetState == EnterExitState.PostExit
    val progress by visibility.animateFloat(
        transitionSpec = {
            if (closing) {
                tween(SettingsMorph.CLOSE_MS, easing = SettingsMorph.CloseEasing)
            } else {
                tween(SettingsMorph.OPEN_MS, easing = SettingsMorph.OpenEasing)
            }
        },
        label = "settingsMorphProgress",
    ) { state ->
        if (state == EnterExitState.Visible) 1f else 0f
    }

    val ambientOn by CustomizationSettings.ambientBackground.collectAsStateWithLifecycle()
    val pagePos = remember { mutableStateOf(Offset.Zero) }
    val pageSize = remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val bgColor = MaterialTheme.colorScheme.background
    val cardColor = SettingsMorph.originColor.takeIf { it != Color.Unspecified }
        ?: MaterialTheme.colorScheme.surfaceVariant
    val maxCornerDp = maxOf(SettingsMorph.originCornerDp, 28f)
    val maxElevationPx = with(density) { 22.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onPlaced { coords ->
                pagePos.value = coords.positionInRoot()
                pageSize.value = coords.size
            }
            .graphicsLayer {
                val p = progress.coerceIn(0f, 1f)
                val origin = SettingsMorph.originBounds
                if (origin != null && p < 0.996f && size.width > 1f && size.height > 1f) {
                    val localOrigin = origin.translate(-pagePos.value)
                    val pageCenterX = size.width * 0.5f
                    val pageCenterY = size.height * 0.5f
                    val startScale = (localOrigin.width / size.width).coerceIn(0.38f, 0.74f)
                    val scale = lerp(startScale, 1f, p)
                    val dx = (localOrigin.center.x - pageCenterX) * 0.88f
                    val dy = (localOrigin.center.y - pageCenterY) * 0.88f

                    transformOrigin = TransformOrigin.Center
                    scaleX = scale
                    scaleY = scale
                    translationX = lerp(dx, 0f, p)
                    translationY = lerp(dy, 0f, p)

                    val cornerDp = lerp(maxCornerDp, 0f, p).coerceAtLeast(0f)
                    clip = cornerDp > 0.5f
                    shape = RoundedCornerShape(cornerDp.dp)
                    shadowElevation = lerp(maxElevationPx, 0f, p)

                    alpha = if (closing) {
                        (p / 0.28f).coerceIn(0f, 1f)
                    } else {
                        (p / 0.18f).coerceIn(0f, 1f)
                    }
                } else {
                    clip = false
                    shadowElevation = 0f
                    transformOrigin = TransformOrigin.Center
                    scaleX = 1f
                    scaleY = 1f
                    translationX = 0f
                    translationY = 0f
                    alpha = 1f
                }
            }
            .drawBehind {
                val p = progress.coerceIn(0f, 1f)
                if (p < 0.996f) {
                    if (ambientOn) {
                        // Never paint an opaque bgColor rectangle over live Vibrant / Winter /
                        // Liquid Glass backgrounds: dissolve only a soft translucent card sheen.
                        val sheenAlpha = (1f - p).coerceIn(0f, 1f) * 0.52f
                        if (sheenAlpha > 0.005f) {
                            drawRect(cardColor.copy(alpha = (cardColor.alpha * sheenAlpha).coerceIn(0f, 0.52f)))
                        }
                    } else {
                        val blend = (p / 0.48f).coerceIn(0f, 1f)
                        val fill = androidx.compose.ui.graphics.lerp(cardColor, bgColor, blend)
                        drawRect(fill)
                    }
                }
            },
        content = content,
    )
}
