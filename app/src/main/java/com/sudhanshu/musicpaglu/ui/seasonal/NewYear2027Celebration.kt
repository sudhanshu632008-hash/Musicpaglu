package com.sudhanshu.musicpaglu.ui.seasonal

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Seasonal New Year 2027 celebration state:
 * - ADVANCE: Dec 28, 2026 00:00:00 -> Dec 31, 2026 23:59:59.999 (local time)
 * - NEW_YEAR_WEEK: Jan 1, 2027 00:00:00 -> Jan 7, 2027 23:59:59.999 (1 full week)
 * - NONE: Outside the window (auto-disables cleanly with zero UI or animation overhead)
 */
enum class NewYear2027Phase {
    NONE,
    ADVANCE,
    NEW_YEAR_WEEK,
}

object NewYear2027 {
    private const val PREFS = "musicpaglu_ny2027"
    private const val KEY_SEEN_ADVANCE = "seen_advance_v2"
    private const val KEY_SEEN_NEW_YEAR = "seen_new_year_v2"

    fun advanceStartMillis(): Long = localMillis(2026, Calendar.DECEMBER, 28, 0, 0, 0)
    fun midnight2027Millis(): Long = localMillis(2027, Calendar.JANUARY, 1, 0, 0, 0)
    fun weekEndMillis(): Long = localMillis(2027, Calendar.JANUARY, 8, 0, 0, 0)

    private fun localMillis(year: Int, month: Int, day: Int, hour: Int, min: Int, sec: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, min)
            set(Calendar.SECOND, sec)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun phaseAt(nowMillis: Long = System.currentTimeMillis()): NewYear2027Phase {
        val advanceStart = advanceStartMillis()
        val midnight = midnight2027Millis()
        val weekEnd = weekEndMillis()
        return when {
            nowMillis in advanceStart until midnight -> NewYear2027Phase.ADVANCE
            nowMillis in midnight until weekEnd -> NewYear2027Phase.NEW_YEAR_WEEK
            else -> NewYear2027Phase.NONE
        }
    }

    fun millisUntil2027(nowMillis: Long = System.currentTimeMillis()): Long =
        (midnight2027Millis() - nowMillis).coerceAtLeast(0L)

    /** Compact tabular countdown for the top-left 2027 pill: `03:45:12` or `2d 04h`. */
    fun formatCompactCountdown(nowMillis: Long = System.currentTimeMillis()): String {
        val remainingSec = (millisUntil2027(nowMillis) / 1000L).coerceAtLeast(0L)
        val days = remainingSec / 86_400L
        val hours = (remainingSec % 86_400L) / 3_600L
        val mins = (remainingSec % 3_600L) / 60L
        val secs = remainingSec % 60L
        return if (days > 0L) {
            String.format(Locale.US, "%dd %02dh", days, hours)
        } else {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        }
    }

    /** Full editorial countdown for the reveal overlay: `03h · 45m · 12s`. */
    fun formatFullCountdown(nowMillis: Long = System.currentTimeMillis()): String {
        val remainingSec = (millisUntil2027(nowMillis) / 1000L).coerceAtLeast(0L)
        val days = remainingSec / 86_400L
        val hours = (remainingSec % 86_400L) / 3_600L
        val mins = (remainingSec % 3_600L) / 60L
        val secs = remainingSec % 60L
        return if (days > 0L) {
            String.format(Locale.US, "%dd · %02dh · %02dm · %02ds", days, hours, mins, secs)
        } else {
            String.format(Locale.US, "%02dh · %02dm · %02ds", hours, mins, secs)
        }
    }

    fun shouldAutoShowOpenCelebration(context: Context, phase: NewYear2027Phase): Boolean {
        if (phase == NewYear2027Phase.NONE) return false
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = if (phase == NewYear2027Phase.ADVANCE) KEY_SEEN_ADVANCE else KEY_SEEN_NEW_YEAR
        return !prefs.getBoolean(key, false)
    }

    fun markOpenCelebrationShown(context: Context, phase: NewYear2027Phase) {
        if (phase == NewYear2027Phase.NONE) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = if (phase == NewYear2027Phase.ADVANCE) KEY_SEEN_ADVANCE else KEY_SEEN_NEW_YEAR
        prefs.edit().putBoolean(key, true).apply()
    }
}

/**
 * Minimal, Apple-style frosted-glass `✦ 2027` badge placed neatly beside the Home logo.
 * Before Jan 1, 2027 12:00 AM it includes a live ticking tabular countdown; during New Year week
 * it displays a clean `✦ 2027` mark. Tapping replays the full-screen kinetic reveal.
 */
@Composable
fun NewYear2027LogoBadge(
    phase: NewYear2027Phase,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (phase == NewYear2027Phase.NONE) return

    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(phase) {
        if (phase != NewYear2027Phase.ADVANCE) return@LaunchedEffect
        while (true) {
            nowMs = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f
    val pillBg = if (isLight) Color.White.copy(alpha = 0.66f) else Color.White.copy(alpha = 0.11f)
    val borderBrush = Brush.linearGradient(
        colors = if (isLight) {
            listOf(Color(0xFFC89B3C).copy(alpha = 0.55f), Color(0xFFD88894).copy(alpha = 0.35f))
        } else {
            listOf(Color(0xFFF5D076).copy(alpha = 0.45f), Color(0xFFF0A6B2).copy(alpha = 0.25f))
        },
    )
    val goldAccent = if (isLight) Color(0xFF9E6E14) else Color(0xFFF5D076)
    val textInk = MaterialTheme.colorScheme.onBackground

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(CircleShape)
            .background(pillBg)
            .border(width = 0.85.dp, brush = borderBrush, shape = CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        // Custom minimal 8-ray mini-firework emblem (no 4-point star)
        Canvas(modifier = Modifier.size(12.dp)) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val rInner = size.minDimension * 0.22f
            val rOuterLong = size.minDimension * 0.48f
            val rOuterShort = size.minDimension * 0.36f
            drawCircle(color = goldAccent, radius = size.minDimension * 0.11f, center = c)
            for (i in 0 until 8) {
                val angle = (i * 45.0) * PI / 180.0
                val outer = if (i % 2 == 0) rOuterLong else rOuterShort
                val sx = c.x + (cos(angle) * rInner).toFloat()
                val sy = c.y + (sin(angle) * rInner).toFloat()
                val ex = c.x + (cos(angle) * outer).toFloat()
                val ey = c.y + (sin(angle) * outer).toFloat()
                drawLine(
                    color = goldAccent.copy(alpha = if (i % 2 == 0) 0.95f else 0.65f),
                    start = Offset(sx, sy),
                    end = Offset(ex, ey),
                    strokeWidth = if (i % 2 == 0) 1.5f else 1.1f,
                    cap = StrokeCap.Round,
                )
            }
        }
        Text(
            text = "2027",
            color = goldAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
        )
        if (phase == NewYear2027Phase.ADVANCE) {
            Box(
                Modifier
                    .width(1.dp)
                    .height(10.dp)
                    .background(textInk.copy(alpha = 0.20f)),
            )
            Text(
                text = NewYear2027.formatCompactCountdown(nowMs),
                color = textInk.copy(alpha = 0.80f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(fontFeatureSettings = "tnum"),
                letterSpacing = 0.2.sp,
                maxLines = 1,
            )
        }
    }
}

private data class StarSpark(
    val angleRad: Float,
    val speed: Float,
    val length: Float,
    val delayFrac: Float,
    val warmGold: Boolean,
    val originX: Float,
    val originY: Float,
)

/**
 * Full-screen kinetic New Year 2027 open animation:
 * - No boxy dialog card, no generic buttons, no cluttered rainbow confetti.
 * - Theme-adaptive translucent frosted veil + rolling `2026 -> 2027` odometer numeral flip
 *   + delicate champagne-gold starburst light trails + live ticking countdown before midnight.
 * - Auto-dismisses gracefully after ~4.8s or on any tap.
 */
@Composable
fun NewYear2027Overlay(
    visible: Boolean,
    phase: NewYear2027Phase,
    reduceAnimation: Boolean,
    liteMode: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (phase == NewYear2027Phase.NONE) return

    val isLight = MaterialTheme.colorScheme.background.luminance() > 0.5f

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(380, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(320, easing = FastOutSlowInEasing)),
        modifier = modifier.fillMaxSize(),
    ) {
        val digitRoll = remember { Animatable(0f) }
        val copyAlpha = remember { Animatable(0f) }
        val burstProgress = remember { Animatable(0f) }
        val autoProgress = remember { Animatable(0f) }
        var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

        LaunchedEffect(visible, phase) {
            if (!visible) return@LaunchedEffect
            digitRoll.snapTo(if (reduceAnimation) 1f else 0f)
            copyAlpha.snapTo(if (reduceAnimation) 1f else 0f)
            burstProgress.snapTo(0f)
            autoProgress.snapTo(0f)

            if (!reduceAnimation) {
                launch {
                    // Hold "2026" briefly, then roll 6 -> 7 slowly and smoothly
                    delay(650L)
                    digitRoll.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(
                            durationMillis = 1400,
                            easing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f),
                        ),
                    )
                }
                launch {
                    // Refined little fireworks bloom right as 7 settles into 2027
                    delay(1450L)
                    burstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
                    )
                }
                launch {
                    delay(1150L)
                    copyAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
                    )
                }
            }

            launch {
                autoProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 5800, easing = LinearEasing),
                )
                onDismiss()
            }

            if (phase == NewYear2027Phase.ADVANCE) {
                while (true) {
                    nowMs = System.currentTimeMillis()
                    delay(1_000L)
                }
            }
        }

        val shimmerPhase by if (!reduceAnimation && !liteMode) {
            rememberInfiniteTransition(label = "ny2027Shimmer").animateFloat(
                initialValue = -0.4f,
                targetValue = 1.4f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "shimmerX",
            )
        } else {
            remember { androidx.compose.runtime.mutableFloatStateOf(0.5f) }
        }

        val sparks = remember(liteMode) {
            val count = if (liteMode) 18 else 34
            val origins = listOf(0.50f to 0.44f, 0.24f to 0.34f, 0.78f to 0.36f)
            List(count) { i ->
                val o = origins[i % origins.size]
                val baseAngle = (i.toFloat() / count) * (2f * PI.toFloat()) + ((i * 19) % 11) * 0.08f
                StarSpark(
                    angleRad = baseAngle,
                    speed = 0.14f + ((i * 29) % 100) / 380f,
                    length = 14f + ((i * 13) % 18),
                    delayFrac = (i % 3) * 0.12f,
                    warmGold = i % 3 != 0,
                    originX = o.first,
                    originY = o.second,
                )
            }
        }

        val veilColor = if (isLight) Color(0xFFFAF5F2).copy(alpha = 0.93f) else Color(0xFF09090D).copy(alpha = 0.90f)
        val haloColor = if (isLight) Color(0xFFE7B85A).copy(alpha = 0.20f) else Color(0xFFF5D076).copy(alpha = 0.16f)
        val primaryInk = if (isLight) Color(0xFF1A1614) else Color(0xFFF7F4EE)
        val mutedInk = primaryInk.copy(alpha = 0.56f)
        val goldDeep = if (isLight) Color(0xFF9E6E14) else Color(0xFFD8A844)
        val goldBright = if (isLight) Color(0xFFD89D2B) else Color(0xFFFFE59E)
        val roseGold = if (isLight) Color(0xFFC46C7A) else Color(0xFFF2A7B5)

        val yearBrush = Brush.linearGradient(
            colors = listOf(goldDeep, goldBright, roseGold, goldBright, goldDeep),
            start = Offset(shimmerPhase * 420f - 220f, 0f),
            end = Offset(shimmerPhase * 420f + 220f, 180f),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(veilColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Refined ambient radial glow + champagne starburst light trails
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width * 0.5f
                val cy = size.height * 0.45f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(haloColor, Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.62f,
                    ),
                    radius = size.minDimension * 0.62f,
                    center = Offset(cx, cy),
                )

                if (!reduceAnimation && burstProgress.value > 0.01f) {
                    val p = burstProgress.value
                    for (sp in sparks) {
                        val local = ((p - sp.delayFrac) / (1f - sp.delayFrac)).coerceIn(0f, 1f)
                        if (local <= 0f || local >= 1f) continue
                        val eased = 1f - (1f - local) * (1f - local) * (1f - local)
                        val dist = eased * size.minDimension * sp.speed * 1.45f
                        val ox = size.width * sp.originX
                        val oy = size.height * sp.originY
                        val gravity = local * local * 42f
                        val tipX = ox + cos(sp.angleRad) * dist
                        val tipY = oy + sin(sp.angleRad) * dist + gravity
                        val tailDist = (dist - sp.length * (1f - local * 0.65f)).coerceAtLeast(0f)
                        val tailX = ox + cos(sp.angleRad) * tailDist
                        val tailY = oy + sin(sp.angleRad) * tailDist + gravity * 0.85f
                        val alpha = (sin(local * PI.toFloat()) * 0.85f).coerceIn(0f, 1f)
                        val color = if (sp.warmGold) goldBright else roseGold
                        drawLine(
                            color = color.copy(alpha = alpha),
                            start = Offset(tailX, tailY),
                            end = Offset(tipX, tipY),
                            strokeWidth = (2.4f * (1f - local * 0.4f)).coerceAtLeast(0.8f),
                            cap = StrokeCap.Round,
                        )
                        drawCircle(
                            color = color.copy(alpha = alpha * 0.55f),
                            radius = 2.6f * (1f - local * 0.5f),
                            center = Offset(tipX, tipY),
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 32.dp),
            ) {
                Text(
                    text = if (phase == NewYear2027Phase.ADVANCE) "IN ADVANCE" else "WELCOME",
                    color = goldDeep,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.2.sp,
                    modifier = Modifier.graphicsLayer { alpha = copyAlpha.value },
                )

                Spacer(Modifier.height(10.dp))

                // Kinetic rolling odometer: "202" anchored + "6" rolling smoothly into "7"
                val numeralStyle = TextStyle(
                    brush = yearBrush,
                    fontSize = 84.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-3).sp,
                    lineHeight = 88.sp,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "202", style = numeralStyle)
                    Box(
                        modifier = Modifier
                            .height(88.dp)
                            .clipToBounds(),
                        contentAlignment = Alignment.Center,
                    ) {
                        val t = digitRoll.value
                        Text(
                            text = "6",
                            style = numeralStyle,
                            modifier = Modifier.graphicsLayer {
                                translationY = -t * 140f
                                alpha = (1f - t * 1.45f).coerceIn(0f, 1f)
                            },
                        )
                        Text(
                            text = "7",
                            style = numeralStyle,
                            modifier = Modifier.graphicsLayer {
                                translationY = (1f - t) * 140f
                                alpha = (t * 1.25f).coerceIn(0f, 1f)
                            },
                        )
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Happy New Year",
                    color = primaryInk,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.graphicsLayer {
                        alpha = copyAlpha.value
                        translationY = (1f - copyAlpha.value) * 14f
                    },
                )

                Spacer(Modifier.height(12.dp))

                if (phase == NewYear2027Phase.ADVANCE) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer { alpha = copyAlpha.value }
                            .clip(CircleShape)
                            .background(primaryInk.copy(alpha = if (isLight) 0.06f else 0.09f))
                            .border(0.75.dp, goldDeep.copy(alpha = 0.28f), CircleShape)
                            .padding(horizontal = 16.dp, vertical = 7.dp),
                    ) {
                        Text(
                            text = NewYear2027.formatFullCountdown(nowMs),
                            color = primaryInk.copy(alpha = 0.85f),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Medium,
                            style = TextStyle(fontFeatureSettings = "tnum"),
                            letterSpacing = 0.6.sp,
                        )
                    }
                } else {
                    Text(
                        text = "Here's to another year of great music",
                        color = mutedInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.graphicsLayer { alpha = copyAlpha.value },
                    )
                }
            }

            // Minimal bottom auto-dismiss hairline & quiet tap hint
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 44.dp)
                    .graphicsLayer { alpha = copyAlpha.value * 0.72f },
            ) {
                Text(
                    text = "Tap anywhere to continue",
                    color = mutedInk,
                    fontSize = 11.5.sp,
                    letterSpacing = 0.3.sp,
                )
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(primaryInk.copy(alpha = 0.14f)),
                ) {
                    Box(
                        modifier = Modifier
                            .width((72f * autoProgress.value).dp)
                            .height(2.dp)
                            .background(goldDeep.copy(alpha = 0.75f)),
                    )
                }
            }
        }
    }
}
