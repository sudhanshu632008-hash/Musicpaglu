package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Exact normalized silhouette of the custom Music Paglu P mark. */
private val P_MARK_POINTS: List<Pair<Float, Float>> = listOf(
    0.7489f to 0.1692f,
    0.6978f to 0.1522f,
    0.6480f to 0.1444f,
    0.2760f to 0.1457f,
    0.2773f to 0.2675f,
    0.6192f to 0.2675f,
    0.6677f to 0.2740f,
    0.7057f to 0.2911f,
    0.7450f to 0.3251f,
    0.7685f to 0.3644f,
    0.7790f to 0.4090f,
    0.7751f to 0.4574f,
    0.7594f to 0.4967f,
    0.7266f to 0.5360f,
    0.7004f to 0.5544f,
    0.6624f to 0.5688f,
    0.5773f to 0.5766f,
    0.5105f to 0.5950f,
    0.4686f to 0.6199f,
    0.4253f to 0.6670f,
    0.2773f to 0.6683f,
    0.2773f to 0.8556f,
    0.4476f to 0.8556f,
    0.4502f to 0.7456f,
    0.4594f to 0.7168f,
    0.4790f to 0.6958f,
    0.5118f to 0.6840f,
    0.6585f to 0.6827f,
    0.7332f to 0.6670f,
    0.7777f to 0.6474f,
    0.8065f to 0.6290f,
    0.8432f to 0.5963f,
    0.8642f to 0.5701f,
    0.8917f to 0.5177f,
    0.9061f to 0.4679f,
    0.9100f to 0.3959f,
    0.9008f to 0.3422f,
    0.8812f to 0.2924f,
    0.8445f to 0.2387f,
    0.8013f to 0.1994f
)

/** Exact normalized bounds (left, top, right, bottom) of the 5 symmetrical waveform bars. */
private val WAVE_BARS: List<FloatArray> = listOf(
    floatArrayOf(0.0900f, 0.4260f, 0.1765f, 0.5138f),
    floatArrayOf(0.2131f, 0.3736f, 0.2970f, 0.5596f),
    floatArrayOf(0.3323f, 0.3029f, 0.4214f, 0.6330f),
    floatArrayOf(0.4568f, 0.3736f, 0.5406f, 0.5596f),
    floatArrayOf(0.5773f, 0.4260f, 0.6637f, 0.5138f)
)

/**
 * Reusable, vector-sharp Music Paglu P + 5-bar waveform brand mark.
 *
 * - Plays a smooth, one-shot entrance reveal on mount (P mark settles in while
 *   the 5 equalizer bars ripple smoothly left-to-right).
 * - Optionally pulses the 5 waveform bars softly when [animateWave] is true.
 * - Zero bitmap decoding, zero allocations on steady frames.
 */
@Composable
fun MusicPagluBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tint: Color = LocalContentColor.current,
    animateReveal: Boolean = true,
    animateWave: Boolean = false,
) {
    val pAlpha = remember { Animatable(if (animateReveal) 0f else 1f) }
    val barAlphas = remember { List(WAVE_BARS.size) { Animatable(if (animateReveal) 0f else 1f) } }

    LaunchedEffect(animateReveal) {
        if (!animateReveal) {
            pAlpha.snapTo(1f)
            barAlphas.forEach { it.snapTo(1f) }
            return@LaunchedEffect
        }
        pAlpha.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing))
        barAlphas.forEachIndexed { index, anim ->
            delay(if (index == 0) 0L else 45L)
            anim.animateTo(1f, tween(durationMillis = 180, easing = FastOutSlowInEasing))
        }
    }

    val waveScales = if (animateWave) {
        val transition = rememberInfiniteTransition(label = "brandWave")
        List(WAVE_BARS.size) { index ->
            transition.animateFloat(
                initialValue = 0.62f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 520,
                        delayMillis = index * 90,
                        easing = FastOutSlowInEasing,
                    ),
                    repeatMode = RepeatMode.Reverse,
                ),
                label = "brandWaveBar$index",
            )
        }
    } else {
        null
    }

    val pPath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        pPath.reset()
        P_MARK_POINTS.forEachIndexed { i, (nx, ny) ->
            val x = nx * w
            val y = ny * h
            if (i == 0) pPath.moveTo(x, y) else pPath.lineTo(x, y)
        }
        pPath.close()

        val pA = pAlpha.value.coerceIn(0f, 1f)
        if (pA > 0f) {
            drawPath(path = pPath, color = tint.copy(alpha = tint.alpha * pA))
        }

        WAVE_BARS.forEachIndexed { index, rect ->
            val alpha = barAlphas[index].value.coerceIn(0f, 1f)
            if (alpha <= 0f) return@forEachIndexed
            val left = rect[0] * w
            val top = rect[1] * h
            val barW = (rect[2] - rect[0]) * w
            val fullH = (rect[3] - rect[1]) * h
            val scaleY = waveScales?.get(index)?.value ?: 1f
            val curH = fullH * scaleY
            val curTop = top + (fullH - curH) / 2f
            val radius = minOf(barW, curH) / 2f
            drawRoundRect(
                color = tint.copy(alpha = tint.alpha * alpha),
                topLeft = Offset(left, curTop),
                size = Size(barW, curH),
                cornerRadius = CornerRadius(radius, radius),
            )
        }
    }
}
