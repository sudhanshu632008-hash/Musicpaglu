package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import com.sudhanshu.musicpaglu.ui.icons.BitChordIcons
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val LikeRed = Color(0xFFFF2D55)
private val LikeRedBright = Color(0xFFFF7A93)
private const val LIKE_ANIMATION_MS = 900

@Stable
class LikeAnimation internal constructor(private val scope: CoroutineScope) {
    internal val progress = Animatable(1f)
    private var job: Job? = null

    fun onToggle(wasLiked: Boolean) {
        job?.cancel()
        job = scope.launch {
            if (wasLiked) {
                progress.snapTo(1f)
            } else {
                progress.snapTo(0f)
                progress.animateTo(1f, tween(LIKE_ANIMATION_MS, easing = LinearEasing))
            }
        }
    }
}

@Composable
fun rememberLikeAnimation(): LikeAnimation {
    val scope = rememberCoroutineScope()
    return remember(scope) { LikeAnimation(scope) }
}

internal fun segment(p: Float, from: Float, to: Float): Float =
    ((p - from) / (to - from)).coerceIn(0f, 1f)

internal fun DrawScope.drawLikeBurst(p: Float, base: Color, bright: Color) {
    if (p >= 1f) return
    val t = segment(p, 0.06f, 0.55f)
    if (t <= 0f || t >= 1f) return
    val grow = FastOutSlowInEasing.transform(t)
    val alpha = if (t < 0.45f) 1f else 1f - (t - 0.45f) / 0.55f
    val half = size.minDimension / 2f
    val outer = half * (0.75f + 0.68f * grow)
    val length = half * 0.34f * (1f - grow * 0.55f)
    val stroke = size.minDimension * 0.085f
    val color = lerp(base, bright, alpha * 0.5f).copy(alpha = alpha.coerceIn(0f, 1f))
    for (i in 0 until 8) {
        val angle = (i * 45f + 22.5f) * (PI / 180f).toFloat()
        val reach = if (i % 2 == 0) outer else outer * 0.86f
        val dir = Offset(cos(angle), sin(angle))
        drawLine(
            color = color,
            start = center + dir * (reach - length),
            end = center + dir * reach,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

/** Bouncy pop curve: 0 -> 1.32 -> 0.88 -> 1.12 -> 1.0 */
internal fun likePopScale(q: Float): Float = when {
    q >= 1f -> 1f
    q < 0.22f -> 1.32f * FastOutSlowInEasing.transform(segment(q, 0f, 0.22f))
    q < 0.42f -> 1.32f - 0.44f * FastOutSlowInEasing.transform(segment(q, 0.22f, 0.42f))
    q < 0.65f -> 0.88f + 0.24f * FastOutSlowInEasing.transform(segment(q, 0.42f, 0.65f))
    else -> 1.12f - 0.12f * FastOutSlowInEasing.transform(segment(q, 0.65f, 1f))
}

@Composable
fun LikeHeart(
    liked: Boolean,
    animation: LikeAnimation,
    tint: Color,
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    filledIcon: ImageVector = BitChordIcons.HeartFilled,
    outlineIcon: ImageVector = BitChordIcons.Heart,
    flash: Color = LikeRed,
    flashBright: Color = LikeRedBright,
) {
    Box(
        modifier = modifier
            .size(size)
            .drawBehind { drawLikeBurst(animation.progress.value, flash, flashBright) },
        contentAlignment = Alignment.Center,
    ) {
        val p = animation.progress.value
        val playing = p < 1f
        val filled = liked || playing
        val color = if (!playing) {
            tint
        } else {
            val bright = if (p < 0.45f) segment(p, 0.12f, 0.45f) else 1f - segment(p, 0.45f, 0.65f)
            val red = lerp(flash, flashBright, bright * 0.65f)
            lerp(red, tint, FastOutSlowInEasing.transform(segment(p, 0.58f, 1f)))
        }
        Icon(
            imageVector = if (filled) filledIcon else outlineIcon,
            contentDescription = contentDescription,
            tint = color,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val s = likePopScale(animation.progress.value)
                    scaleX = s
                    scaleY = s
                },
        )
    }
}

val FavoriteYellow = Color(0xFFFFCC00)
val FavoriteYellowBright = Color(0xFFFFE680)
