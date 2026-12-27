package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val ArtistHeartPink = Color(0xFFFF3B7F)
val ArtistHeartGlow = Color(0xFFFF85B3)

/**
 * Custom fusion icon combining a stylized Heart with an Artist silhouette
 * (head + curved shoulders) nestled inside the heart — distinct from the
 * regular song-like heart and shared across the Library Fav Artists card,
 * Artist Page Like button, and Favorite Artists circular picker grid.
 */
@Composable
fun ArtistHeartIcon(
    filled: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    innerTint: Color = Color.White,
) {
    val heartPath = remember { Path() }
    val shouldersPath = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        buildArtistHeartPath(w, h, heartPath)

        if (filled) {
            drawPath(path = heartPath, color = tint)
        } else {
            drawPath(
                path = heartPath,
                color = tint,
                style = Stroke(
                    width = w * 0.085f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Artist silhouette (head + graceful shoulders) fused cleanly inside the heart.
        val silhouetteColor = if (filled) innerTint else tint
        val headRadius = w * 0.135f
        val headCenter = Offset(w * 0.50f, h * 0.39f)
        drawCircle(
            color = silhouetteColor,
            radius = headRadius,
            center = headCenter,
        )

        shouldersPath.reset()
        shouldersPath.moveTo(w * 0.29f, h * 0.67f)
        shouldersPath.cubicTo(
            w * 0.31f, h * 0.54f,
            w * 0.40f, h * 0.53f,
            w * 0.50f, h * 0.53f,
        )
        shouldersPath.cubicTo(
            w * 0.60f, h * 0.53f,
            w * 0.69f, h * 0.54f,
            w * 0.71f, h * 0.67f,
        )
        shouldersPath.cubicTo(
            w * 0.64f, h * 0.74f,
            w * 0.56f, h * 0.79f,
            w * 0.50f, h * 0.81f,
        )
        shouldersPath.cubicTo(
            w * 0.44f, h * 0.79f,
            w * 0.36f, h * 0.74f,
            w * 0.29f, h * 0.67f,
        )
        shouldersPath.close()
        drawPath(path = shouldersPath, color = silhouetteColor)
    }
}

/**
 * Animated Artist-Heart icon with elastic spring bounce and a soft radial glow
 * + floating micro-heart burst (zero harsh lines) whenever [liked] turns true.
 */
@Composable
fun AnimatedArtistHeart(
    liked: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    innerTint: Color = Color.White,
    burstColor: Color = ArtistHeartPink,
    burstGlowColor: Color = burstColor.copy(alpha = 0.72f),
) {
    var prevLiked by remember { mutableStateOf(liked) }
    val burst = remember { Animatable(1f) }

    LaunchedEffect(liked) {
        if (liked && !prevLiked) {
            burst.snapTo(0f)
            burst.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
        }
        prevLiked = liked
    }

    val scale by animateFloatAsState(
        targetValue = if (liked) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "artistHeartScale",
    )

    val miniPath = remember { Path() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        val p = burst.value
        if (p < 0.995f) {
            Canvas(modifier = Modifier.size(size * 2.2f)) {
                drawArtistHeartBurst(p, burstColor, burstGlowColor, miniPath)
            }
        }
        ArtistHeartIcon(
            filled = liked,
            tint = tint,
            innerTint = innerTint,
            size = size,
            modifier = Modifier.graphicsLayer {
                val pop = if (p < 0.45f) {
                    val u = (p / 0.45f).coerceIn(0f, 1f)
                    1f + 0.26f * sin(u * PI.toFloat())
                } else {
                    1f
                }
                scaleX = scale * pop
                scaleY = scale * pop
            },
        )
    }
}

private fun buildArtistHeartPath(w: Float, h: Float, out: Path) {
    out.reset()
    out.moveTo(w * 0.50f, h * 0.89f)
    out.cubicTo(
        w * 0.22f, h * 0.72f,
        w * 0.06f, h * 0.53f,
        w * 0.06f, h * 0.34f,
    )
    out.cubicTo(
        w * 0.06f, h * 0.16f,
        w * 0.20f, h * 0.08f,
        w * 0.34f, h * 0.08f,
    )
    out.cubicTo(
        w * 0.42f, h * 0.08f,
        w * 0.47f, h * 0.13f,
        w * 0.50f, h * 0.19f,
    )
    out.cubicTo(
        w * 0.53f, h * 0.13f,
        w * 0.58f, h * 0.08f,
        w * 0.66f, h * 0.08f,
    )
    out.cubicTo(
        w * 0.80f, h * 0.08f,
        w * 0.94f, h * 0.16f,
        w * 0.94f, h * 0.34f,
    )
    out.cubicTo(
        w * 0.94f, h * 0.53f,
        w * 0.78f, h * 0.72f,
        w * 0.50f, h * 0.89f,
    )
    out.close()
}

private fun DrawScope.drawArtistHeartBurst(
    p: Float,
    base: Color,
    bright: Color,
    miniPath: Path,
) {
    val half = size.minDimension * 0.5f
    // Soft expanding glow ring (no lines)
    if (p < 0.65f) {
        val t = (p / 0.65f).coerceIn(0f, 1f)
        val ringAlpha = (1f - t) * 0.42f
        val ringR = half * (0.35f + 0.58f * FastOutSlowInEasing.transform(t))
        drawCircle(
            color = bright.copy(alpha = ringAlpha),
            radius = ringR,
            center = center,
            style = Stroke(width = (half * 0.09f) * (1f - t * 0.6f)),
        )
    }

    // 6 soft floating micro-hearts radiating outward
    val angles = floatArrayOf(-125f, -70f, -20f, 35f, 145f, 200f)
    for (i in angles.indices) {
        val localP = ((p - i * 0.03f) / 0.85f).coerceIn(0f, 1f)
        if (localP <= 0f || localP >= 1f) continue
        val rad = angles[i] * (PI.toFloat() / 180f)
        val dist = half * (0.32f + 0.62f * FastOutSlowInEasing.transform(localP))
        val pos = Offset(
            x = center.x + cos(rad) * dist,
            y = center.y + sin(rad) * dist - half * 0.12f * localP,
        )
        val alpha = ((localP / 0.2f).coerceIn(0f, 1f) * (1f - ((localP - 0.55f) / 0.45f).coerceIn(0f, 1f))).coerceIn(0f, 1f)
        if (alpha <= 0.01f) continue
        val s = half * (0.19f + 0.05f * (i % 2)) * (0.75f + 0.35f * (1f - localP))
        buildArtistHeartPath(s, s, miniPath)
        withTransform({
            translate(pos.x - s * 0.5f, pos.y - s * 0.5f)
            rotate((if (i % 2 == 0) 14f else -14f) * localP, pivot = Offset(s * 0.5f, s * 0.5f))
        }) {
            drawPath(
                path = miniPath,
                color = (if (i % 2 == 0) base else bright).copy(alpha = alpha),
            )
        }
    }
}
