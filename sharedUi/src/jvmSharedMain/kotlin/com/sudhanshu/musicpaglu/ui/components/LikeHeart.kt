package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sudhanshu.musicpaglu.ui.icons.BitChordIcons
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

private val LikeRed = Color(0xFFFF2D55)
private val LikeRedBright = Color(0xFFFF7A93)
private val LikePastelPink = Color(0xFFFFB8C6)
private val GlitterGold = Color(0xFFFFE082)
private val GlitterRose = Color(0xFFFF9EBB)
private const val LIKE_ANIMATION_MS = 1100
private const val MOCHY_BIG_HEART_MS = 1850

private data class FloatingMiniHeart(
    val angleRad: Float,
    val distanceFactor: Float,
    val scaleFactor: Float,
    val tiltDeg: Float,
    val startAt: Float,
)

// Enlarged floating hearts around the like button itself.
private val FLOATING_HEARTS = listOf(
    FloatingMiniHeart(angleRad = -1.57f, distanceFactor = 2.05f, scaleFactor = 0.62f, tiltDeg = -10f, startAt = 0.04f),
    FloatingMiniHeart(angleRad = -1.05f, distanceFactor = 1.90f, scaleFactor = 0.54f, tiltDeg = 16f, startAt = 0.08f),
    FloatingMiniHeart(angleRad = -2.09f, distanceFactor = 1.92f, scaleFactor = 0.54f, tiltDeg = -18f, startAt = 0.10f),
    FloatingMiniHeart(angleRad = -0.62f, distanceFactor = 1.72f, scaleFactor = 0.46f, tiltDeg = 24f, startAt = 0.14f),
    FloatingMiniHeart(angleRad = -2.52f, distanceFactor = 1.75f, scaleFactor = 0.46f, tiltDeg = -22f, startAt = 0.16f),
    FloatingMiniHeart(angleRad = -1.32f, distanceFactor = 2.20f, scaleFactor = 0.44f, tiltDeg = 11f, startAt = 0.20f),
)

private data class GlitterHeartParticle(
    val angleDeg: Float,
    val radiusDp: Float,
    val sizeDp: Float,
    val tiltDeg: Float,
    val startAt: Float,
    val endAt: Float,
    val color: Color,
    val swayPhase: Float,
)

private data class GlitterSparkParticle(
    val angleDeg: Float,
    val radiusDp: Float,
    val sizeDp: Float,
    val startAt: Float,
    val endAt: Float,
    val color: Color,
    val twinkleFreq: Float,
)

private val BIG_GLITTER_HEARTS = listOf(
    GlitterHeartParticle(-90f, 128f, 24f, -12f, 0.34f, 0.95f, LikeRed, 0.0f),
    GlitterHeartParticle(-122f, 118f, 21f, -20f, 0.36f, 0.93f, LikePastelPink, 1.1f),
    GlitterHeartParticle(-58f, 118f, 21f, 20f, 0.36f, 0.93f, Color.White, 2.2f),
    GlitterHeartParticle(-148f, 108f, 18f, -28f, 0.39f, 0.92f, LikeRedBright, 0.7f),
    GlitterHeartParticle(-32f, 108f, 18f, 28f, 0.39f, 0.92f, LikeRed, 1.9f),
    GlitterHeartParticle(-106f, 148f, 17f, -14f, 0.42f, 0.96f, Color.White, 2.8f),
    GlitterHeartParticle(-74f, 148f, 17f, 14f, 0.42f, 0.96f, GlitterRose, 0.4f),
    GlitterHeartParticle(-168f, 92f, 16f, -32f, 0.44f, 0.90f, LikePastelPink, 1.5f),
    GlitterHeartParticle(-12f, 92f, 16f, 32f, 0.44f, 0.90f, LikeRedBright, 2.5f),
    GlitterHeartParticle(-90f, 162f, 15f, 8f, 0.46f, 0.97f, GlitterGold, 3.1f),
)

private val GLITTER_SPARKS = listOf(
    GlitterSparkParticle(-135f, 96f, 10f, 0.35f, 0.84f, Color.White, 2.4f),
    GlitterSparkParticle(-45f, 96f, 10f, 0.35f, 0.84f, GlitterGold, 2.8f),
    GlitterSparkParticle(-110f, 134f, 8.5f, 0.38f, 0.88f, GlitterRose, 3.1f),
    GlitterSparkParticle(-70f, 134f, 8.5f, 0.38f, 0.88f, Color.White, 2.6f),
    GlitterSparkParticle(-160f, 86f, 9f, 0.40f, 0.86f, GlitterGold, 3.0f),
    GlitterSparkParticle(-20f, 86f, 9f, 0.40f, 0.86f, Color.White, 2.5f),
    GlitterSparkParticle(155f, 76f, 7.5f, 0.42f, 0.85f, LikePastelPink, 2.9f),
    GlitterSparkParticle(25f, 76f, 7.5f, 0.42f, 0.85f, GlitterGold, 2.7f),
    GlitterSparkParticle(-90f, 112f, 11f, 0.37f, 0.82f, Color.White, 3.3f),
    GlitterSparkParticle(-128f, 150f, 7.5f, 0.44f, 0.93f, GlitterGold, 2.6f),
    GlitterSparkParticle(-52f, 150f, 7.5f, 0.44f, 0.93f, LikePastelPink, 3.0f),
    GlitterSparkParticle(-15f, 122f, 8f, 0.43f, 0.91f, Color.White, 2.8f),
    GlitterSparkParticle(-165f, 122f, 8f, 0.43f, 0.91f, GlitterRose, 2.4f),
    GlitterSparkParticle(90f, 72f, 7f, 0.41f, 0.84f, Color.White, 3.2f),
)

/**
 * Coordinates the full-screen Mochy-style big heart + glittering floating hearts
 * celebration on the Now Playing screen when the user likes a track.
 * Zero composition or draw overhead when idle.
 */
object MochyLikeBurst {
    // replay = 0 guarantees a Like burst ONLY fires at the exact moment the user taps Like,
    // and can NEVER replay when switching songs, reopening the player, or recomposing.
    private val _events = MutableSharedFlow<Offset>(
        replay = 0,
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    internal val events = _events.asSharedFlow()

    fun trigger(origin: Offset = Offset.Unspecified) {
        _events.tryEmit(origin)
    }
}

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

/**
 * Exact Material Rounded / Mochy plump heart path (24x24 viewport centered at (0, 0)),
 * matching Icons.Rounded.Favorite with wide circular top lobes and a softly rounded tip.
 */
private fun buildCenteredHeartPath(sizePx: Float, outPath: Path): Path {
    outPath.reset()
    val s = sizePx / 24f
    fun x(vx: Float) = (vx - 12f) * s
    fun y(vy: Float) = (vy - 12.15f) * s
    outPath.moveTo(x(13.35f), y(20.13f))
    outPath.cubicTo(x(12.60f), y(20.81f), x(11.40f), y(20.81f), x(10.65f), y(20.13f))
    outPath.lineTo(x(10.55f), y(20.03f))
    outPath.cubicTo(x(5.40f), y(15.36f), x(2.0f), y(12.28f), x(2.0f), y(8.5f))
    outPath.cubicTo(x(2.0f), y(5.42f), x(4.42f), y(3.0f), x(7.5f), y(3.0f))
    outPath.cubicTo(x(9.24f), y(3.0f), x(10.91f), y(3.81f), x(12.0f), y(5.09f))
    outPath.cubicTo(x(13.09f), y(3.81f), x(14.76f), y(3.0f), x(16.5f), y(3.0f))
    outPath.cubicTo(x(19.58f), y(3.0f), x(22.0f), y(5.42f), x(22.0f), y(8.5f))
    outPath.cubicTo(x(22.0f), y(12.28f), x(18.60f), y(15.36f), x(13.45f), y(20.04f))
    outPath.lineTo(x(13.35f), y(20.13f))
    outPath.close()
    return outPath
}

private fun buildSparklePath(radiusPx: Float, outPath: Path): Path {
    outPath.reset()
    val inner = radiusPx * 0.24f
    outPath.moveTo(0f, -radiusPx)
    outPath.quadraticTo(inner, -inner, radiusPx, 0f)
    outPath.quadraticTo(inner, inner, 0f, radiusPx)
    outPath.quadraticTo(-inner, inner, -radiusPx, 0f)
    outPath.quadraticTo(-inner, -inner, 0f, -radiusPx)
    outPath.close()
    return outPath
}

private fun easeOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    val inv = 1f - x
    return 1f - inv * inv * inv
}

private fun easeInOutCubic(t: Float): Float {
    val x = t.coerceIn(0f, 1f)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).pow(3) / 2f
}

/**
 * Full-screen overlay mounted above the Now Playing sheet.
 *
 * Replicates Mochy's signature Like Heart animation:
 * 1. Launches from the tapped heart button up-left to center-artwork as a big pure white heart.
 * 2. Blooms into a vibrant glowing crimson-red heart with a soft radial red halo + heartbeat pulse.
 * 3. Simultaneously launches bigger glittering floating hearts + twinkling 4-point star sparkles.
 * 4. Transitions smoothly from crimson -> pastel pink -> pure white and fades out cleanly.
 */
@Composable
fun MochyLikeHeartOverlay(modifier: Modifier = Modifier) {
    val progress = remember { Animatable(1f) }
    var active by remember { mutableStateOf(false) }
    var burstOrigin by remember { mutableStateOf(Offset.Unspecified) }
    var overlayOrigin by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(Unit) {
        MochyLikeBurst.events.collectLatest { origin ->
            burstOrigin = origin
            active = true
            progress.snapTo(0f)
            progress.animateTo(1f, tween(MOCHY_BIG_HEART_MS, easing = LinearEasing))
            active = false
        }
    }

    if (!active) return

    val heartPath = remember { Path() }
    val sparkPath = remember { Path() }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .onPlaced { overlayOrigin = it.positionInRoot() },
    ) {
        val p = progress.value
        if (p <= 0f || p >= 1f) return@Canvas

        val w = size.width
        val h = size.height
        val targetCenter = Offset(w * 0.5f, h * 0.48f)
        val rawStart = burstOrigin
        val startCenter = if (rawStart != Offset.Unspecified) {
            rawStart - overlayOrigin
        } else {
            Offset(w * 0.78f, h * 0.57f)
        }

        // Phase 1 (0.00 -> 0.18): Launch from like button up-left to center-artwork along a smooth arc.
        // Phase 2-6 (0.18 -> 0.82): Hold & bloom at center-artwork with gentle breathing float.
        // Phase 7 (0.82 -> 1.00): Return flight — shrinks and glides back down-right into the like button.
        val launchT = easeOutCubic(segment(p, 0f, 0.18f))
        val returnT = easeInOutCubic(segment(p, 0.82f, 1f))
        val launchCtrl = Offset(
            x = (startCenter.x + targetCenter.x) * 0.5f + 20.dp.toPx(),
            y = minOf(startCenter.y, targetCenter.y) - 16.dp.toPx(),
        )
        val returnCtrl = Offset(
            x = (targetCenter.x + startCenter.x) * 0.5f - 10.dp.toPx(),
            y = (targetCenter.y + startCenter.y) * 0.5f + 22.dp.toPx(),
        )
        val basePos = when {
            p < 0.18f -> {
                val invL = 1f - launchT
                Offset(
                    x = invL * invL * startCenter.x + 2f * invL * launchT * launchCtrl.x + launchT * launchT * targetCenter.x,
                    y = invL * invL * startCenter.y + 2f * invL * launchT * launchCtrl.y + launchT * launchT * targetCenter.y,
                )
            }
            p < 0.82f -> {
                val floatUp = sin(segment(p, 0.18f, 0.82f) * PI.toFloat()) * 6.dp.toPx()
                Offset(targetCenter.x, targetCenter.y - floatUp)
            }
            else -> {
                val invR = 1f - returnT
                Offset(
                    x = invR * invR * targetCenter.x + 2f * invR * returnT * returnCtrl.x + returnT * returnT * startCenter.x,
                    y = invR * invR * targetCenter.y + 2f * invR * returnT * returnCtrl.y + returnT * returnT * startCenter.y,
                )
            }
        }

        // Scale choreography matching Mochy 58975.mp4:
        // Grows 24dp -> 118dp, dips slightly before crimson bloom, heartbeat pulses to 1.18x,
        // settles cleanly, then shrinks back to 22dp as it flies into the Like button.
        val maxHeartPx = 118.dp.toPx()
        val startHeartPx = 24.dp.toPx()
        val endHeartPx = 22.dp.toPx()
        val baseSizePx = when {
            p < 0.18f -> startHeartPx + (maxHeartPx - startHeartPx) * launchT
            p < 0.82f -> maxHeartPx
            else -> maxHeartPx + (endHeartPx - maxHeartPx) * returnT
        }
        val pulseMultiplier = when {
            p < 0.18f -> 1f
            p < 0.30f -> 1f - 0.06f * easeInOutCubic(segment(p, 0.18f, 0.30f))
            p < 0.42f -> 0.94f + 0.24f * easeOutCubic(segment(p, 0.30f, 0.42f))
            p < 0.52f -> 1.18f - 0.22f * easeInOutCubic(segment(p, 0.42f, 0.52f))
            p < 0.62f -> 0.96f + 0.07f * easeInOutCubic(segment(p, 0.52f, 0.62f))
            p < 0.82f -> 1.03f - 0.03f * segment(p, 0.62f, 0.82f)
            else -> 1f
        }
        val finalHeartPx = baseSizePx * pulseMultiplier

        // Exact Mochy 58975.mp4 color progression:
        // Pure White (0.00-0.30) -> Vibrant Crimson Red #FF2D55 (0.38-0.56)
        // -> Soft Pastel Pink #FFC8D6 (0.68) -> Pure White (0.80-1.00 return flight)
        val heroColor = when {
            p < 0.30f -> Color.White
            p < 0.39f -> lerp(Color.White, LikeRed, easeOutCubic(segment(p, 0.30f, 0.39f)))
            p < 0.56f -> LikeRed
            p < 0.69f -> lerp(LikeRed, LikePastelPink, easeInOutCubic(segment(p, 0.56f, 0.69f)))
            p < 0.80f -> lerp(LikePastelPink, Color.White, easeInOutCubic(segment(p, 0.69f, 0.80f)))
            else -> Color.White
        }

        val heroAlpha = when {
            p < 0.05f -> segment(p, 0f, 0.05f)
            p > 0.93f -> (1f - easeInOutCubic(segment(p, 0.93f, 1f))).coerceIn(0f, 1f)
            else -> 1f
        }

        // Soft glowing crimson halo behind the heart during its bloom (0.30 -> 0.72).
        val glowStrength = when {
            p < 0.30f || p > 0.74f -> 0f
            p < 0.41f -> easeOutCubic(segment(p, 0.30f, 0.41f))
            else -> (1f - easeInOutCubic(segment(p, 0.41f, 0.74f))).coerceIn(0f, 1f)
        }
        if (glowStrength > 0.01f) {
            val glowRadius = finalHeartPx * (1.28f + 0.25f * glowStrength)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        LikeRed.copy(alpha = 0.48f * glowStrength),
                        LikeRedBright.copy(alpha = 0.22f * glowStrength),
                        Color.Transparent,
                    ),
                    center = basePos,
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = basePos,
            )
        }

        // Bigger glittering floating hearts rising & swaying around the big Mochy heart.
        for (particle in BIG_GLITTER_HEARTS) {
            val lp = segment(p, particle.startAt, particle.endAt)
            if (lp <= 0f || lp >= 1f) continue
            val eased = easeOutCubic(lp)
            val rad = particle.angleDeg * (PI / 180.0).toFloat()
            val travel = particle.radiusDp.dp.toPx() * eased
            val sway = sin(lp * PI.toFloat() * 2.2f + particle.swayPhase) * 10.dp.toPx()
            val pos = Offset(
                x = targetCenter.x + cos(rad) * travel + sway,
                y = targetCenter.y + sin(rad) * travel - 14.dp.toPx() * eased,
            )
            val fadeIn = segment(lp, 0f, 0.16f)
            val fadeOut = 1f - easeInOutCubic(segment(lp, 0.58f, 1f))
            val shimmer = 0.82f + 0.18f * sin(lp * PI.toFloat() * 5f + particle.swayPhase)
            val alpha = (fadeIn * fadeOut * shimmer).coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue

            val sizePx = particle.sizeDp.dp.toPx() * (0.65f + 0.45f * fadeIn) * (1f - 0.18f * segment(lp, 0.7f, 1f))
            buildCenteredHeartPath(sizePx, heartPath)
            withTransform({
                translate(pos.x, pos.y)
                rotate(particle.tiltDeg * eased, pivot = Offset.Zero)
            }) {
                drawPath(
                    path = heartPath,
                    color = particle.color.copy(alpha = alpha),
                )
            }
        }

        // Twinkling 4-point star glitter sparkles around the big heart.
        for (spark in GLITTER_SPARKS) {
            val lp = segment(p, spark.startAt, spark.endAt)
            if (lp <= 0f || lp >= 1f) continue
            val eased = easeOutCubic(lp)
            val rad = spark.angleDeg * (PI / 180.0).toFloat()
            val travel = spark.radiusDp.dp.toPx() * (0.38f + 0.62f * eased)
            val pos = Offset(
                x = targetCenter.x + cos(rad) * travel,
                y = targetCenter.y + sin(rad) * travel,
            )
            val fadeIn = segment(lp, 0f, 0.18f)
            val fadeOut = 1f - segment(lp, 0.55f, 1f)
            val twinkle = 0.45f + 0.55f * (0.5f + 0.5f * sin(lp * PI.toFloat() * 2f * spark.twinkleFreq))
            val alpha = (fadeIn * fadeOut * twinkle).coerceIn(0f, 1f)
            if (alpha <= 0.01f) continue

            val rPx = spark.sizeDp.dp.toPx() * (0.6f + 0.55f * twinkle)
            buildSparklePath(rPx, sparkPath)
            withTransform({
                translate(pos.x, pos.y)
                rotate(lp * 75f, pivot = Offset.Zero)
            }) {
                drawPath(sparkPath, color = spark.color.copy(alpha = alpha))
            }
        }

        // Draw the hero Mochy big rounded heart on top using pure GPU vector Path (zero bitmap-cache corruption).
        if (heroAlpha > 0.01f) {
            buildCenteredHeartPath(finalHeartPx, heartPath)
            withTransform({
                translate(basePos.x, basePos.y)
            }) {
                drawPath(
                    path = heartPath,
                    color = heroColor.copy(alpha = heroAlpha),
                )
            }
        }
    }
}

internal fun DrawScope.drawLikeBurst(p: Float, base: Color, bright: Color, reusablePath: Path? = null) {
    if (p >= 1f) return
    val t = segment(p, 0.05f, 0.55f)
    if (t > 0f && t < 1f) {
        val grow = FastOutSlowInEasing.transform(t)
        val alpha = (if (t < 0.35f) t / 0.35f else 1f - (t - 0.35f) / 0.65f).coerceIn(0f, 1f)
        val half = size.minDimension / 2f
        val ringR = half * (0.55f + 0.85f * grow)
        val ringColor = lerp(base, bright, 0.55f).copy(alpha = alpha * 0.45f)
        drawCircle(
            color = ringColor,
            radius = ringR,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = (size.minDimension * 0.075f) * (1f - grow * 0.65f),
            ),
        )
        // Soft glowing micro-dots instead of harsh radial lines.
        val dotColor = lerp(base, bright, 0.7f).copy(alpha = alpha * 0.85f)
        for (i in 0 until 6) {
            val angle = (i * 60f + 15f) * (PI / 180f).toFloat()
            val reach = half * (0.72f + 0.72f * grow) * (if (i % 2 == 0) 1f else 0.84f)
            val dotR = size.minDimension * (if (i % 2 == 0) 0.065f else 0.048f) * (1f - grow * 0.45f)
            drawCircle(
                color = dotColor,
                radius = dotR.coerceAtLeast(0.5f),
                center = center + Offset(cos(angle) * reach, sin(angle) * reach),
            )
        }
    }

    val baseRadius = size.minDimension * 0.58f
    val heartPath = reusablePath ?: Path()
    for (spec in FLOATING_HEARTS) {
        val localP = segment(p, spec.startAt, 1f)
        if (localP <= 0f || localP >= 1f) continue
        val eased = FastOutSlowInEasing.transform(localP)
        val travel = baseRadius * spec.distanceFactor * eased
        val swayX = sin(eased * PI.toFloat() * 1.5f + spec.angleRad) * (size.minDimension * 0.11f)
        val pos = center + Offset(cos(spec.angleRad) * travel + swayX, sin(spec.angleRad) * travel)
        val fadeIn = (localP / 0.18f).coerceIn(0f, 1f)
        val fadeOut = (1f - ((localP - 0.55f) / 0.45f).coerceIn(0f, 1f))
        val shimmer = 0.80f + 0.20f * sin(localP * PI.toFloat() * 6f + spec.angleRad)
        val alpha = (fadeIn * fadeOut * shimmer).coerceIn(0f, 1f)
        if (alpha <= 0f) continue
        val hSize = size.minDimension * spec.scaleFactor * (0.78f + 0.38f * fadeIn)
        val hColor = lerp(base, bright, 0.40f * (1f - eased)).copy(alpha = alpha)
        buildCenteredHeartPath(hSize, heartPath)
        withTransform({
            translate(pos.x, pos.y)
            rotate(spec.tiltDeg * eased, pivot = Offset.Zero)
        }) {
            drawPath(path = heartPath, color = hColor)
        }
    }
}

internal fun likePopScale(q: Float): Float = when {
    q >= 1f -> 1f
    q < 0.20f -> 1.38f * FastOutSlowInEasing.transform(segment(q, 0f, 0.20f))
    q < 0.40f -> 1.38f - 0.54f * FastOutSlowInEasing.transform(segment(q, 0.20f, 0.40f))
    q < 0.64f -> 0.84f + 0.32f * FastOutSlowInEasing.transform(segment(q, 0.40f, 0.64f))
    else -> 1.16f - 0.16f * FastOutSlowInEasing.transform(segment(q, 0.64f, 1f))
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
    val burstPath = remember { Path() }
    Box(
        modifier = modifier
            .size(size)
            .drawBehind { drawLikeBurst(animation.progress.value, flash, flashBright, burstPath) },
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
