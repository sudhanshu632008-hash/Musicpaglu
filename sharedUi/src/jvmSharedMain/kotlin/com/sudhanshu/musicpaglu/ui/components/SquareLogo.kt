package com.sudhanshu.musicpaglu.ui.components
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.onGloballyPositioned

import com.sudhanshu.musicpaglu.ui.screens.ARTIST_DIAL_PAGE_KEY
import com.sudhanshu.musicpaglu.ui.screens.SPEED_DIAL_PAGE_KEYS
import com.sudhanshu.musicpaglu.ui.theme.LocalNowPlayingTint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.Canvas
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.sudhanshu.musicpaglu.ui.haptics.Haptic
import com.sudhanshu.musicpaglu.ui.haptics.rememberHaptics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.min

/** Aspect ratio of the Music Paglu P + 5-bar waveform mark (balanced 1.08:1 horizontal mark). */
const val SQUARE_LOGO_ASPECT = 1.08f

/**
 * Exact traced coordinates of the Music Paglu P + 5-bar waveform mark (`58518.png`),
 * normalized into a tight bounding box (width = 128, height = 112, origin offset x=80, y=88).
 */
private const val MARK_MIN_X = 80f
private const val MARK_MIN_Y = 88f
private const val MARK_W = 128f
private const val MARK_H = 112f

/** Exact polygon vertices of the geometric 'P' bowl & stem from `58518.png` in 288-space. */
private val P_MARK_POINTS = floatArrayOf(
    182.85f, 92.37f,
    174.88f, 89.71f,
    167.11f, 88.49f,
    109.04f, 88.69f,
    109.24f, 107.71f,
    162.61f, 107.71f,
    170.17f, 108.73f,
    176.10f, 111.39f,
    182.24f, 116.70f,
    185.92f, 122.84f,
    187.55f, 129.79f,
    186.94f, 137.35f,
    184.49f, 143.49f,
    179.37f, 149.62f,
    175.28f, 152.49f,
    169.35f, 154.73f,
    156.06f, 155.96f,
    145.64f, 158.82f,
    139.09f, 162.71f,
    132.35f, 170.07f,
    109.24f, 170.27f,
    109.24f, 199.51f,
    135.82f, 199.51f,
    136.23f, 182.34f,
    137.66f, 177.84f,
    140.73f, 174.57f,
    145.84f, 172.73f,
    168.74f, 172.52f,
    180.40f, 170.07f,
    187.35f, 167.00f,
    191.85f, 164.14f,
    197.57f, 159.03f,
    200.84f, 154.94f,
    205.14f, 146.76f,
    207.39f, 138.99f,
    208.00f, 127.74f,
    206.57f, 119.36f,
    203.50f, 111.59f,
    197.78f, 103.21f,
    191.03f, 97.07f,
)

/** Five symmetrical waveform capsule bars: (centerX, centerY, width, restHeight) in 288-space. */
private data class WaveBarSpec(val cx: Float, val cy: Float, val w: Float, val h: Float, val revealOrder: Int)

private val WAVE_BARS = arrayOf(
    WaveBarSpec(cx = 86.75f, cy = 139.30f, w = 13.50f, h = 13.70f, revealOrder = 2),
    WaveBarSpec(cx = 105.76f, cy = 138.79f, w = 13.08f, h = 29.03f, revealOrder = 1),
    WaveBarSpec(cx = 124.78f, cy = 138.99f, w = 13.90f, h = 51.52f, revealOrder = 0),
    WaveBarSpec(cx = 143.80f, cy = 138.79f, w = 13.08f, h = 29.03f, revealOrder = 1),
    WaveBarSpec(cx = 162.81f, cy = 139.30f, w = 13.50f, h = 13.70f, revealOrder = 2),
)

private const val LOGO_STEPS = 5

/**
 * The Music Paglu brand mark: geometric 'P' + 5 symmetrical waveform bars (`58518.png`).
 *
 * Animations:
 * - On initial appearance, the 'P' glides in cleanly while the 5 waveform bars bloom
 *   symmetrically outward from the center bar with spring overshoot.
 * - While pulled down (`pullFraction`), the 5 bars progressively light up and expand like a VU meter.
 * - While [refreshing] (or when [ambientPulse] is true), the 5 waveform bars animate in a smooth
 *   continuous equalizer wave.
 */
/** True during the Christmas holiday week (Dec 20–31) for a subtle seasonal touch. */
internal fun isChristmasSeason(): Boolean {
    val cal = java.util.Calendar.getInstance()
    return cal.get(java.util.Calendar.MONTH) == java.util.Calendar.DECEMBER &&
        cal.get(java.util.Calendar.DAY_OF_MONTH) in 20..31
}

@Composable
fun SquareLogo(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground,
    refreshing: Boolean = false,
    pullFraction: () -> Float = { 0f },
    ambientPulse: Boolean = false,
    isPlaying: Boolean = false,
) {
    val pReveal = remember { Animatable(0f) }
    val barReveals = remember { Array(WAVE_BARS.size) { Animatable(0f) } }
    var wavePhase by remember { mutableFloatStateOf(0f) }
    var activeWave by remember { mutableStateOf(false) }

    // Smooth startup/mount entrance animation: P + center-out symmetrical waveform bloom.
    LaunchedEffect(Unit) {
        launch {
            pReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
            )
        }
        WAVE_BARS.forEachIndexed { idx, spec ->
            launch {
                kotlinx.coroutines.delay(70L + spec.revealOrder * 65L)
                barReveals[idx].animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    val playingStrength = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPlaying && !refreshing) 1f else 0f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "logoPlayingStrength",
    )
    val festive = remember { isChristmasSeason() }
    val nbMode = com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme()
    val nbOutline = if (nbMode) com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette().border else Color(0xFF171717)

    // Continuous smooth equalizer dance while refreshing, playing music, or ambient-pulsing.
    LaunchedEffect(refreshing, isPlaying, ambientPulse) {
        activeWave = refreshing || isPlaying || ambientPulse
        if (!activeWave) return@LaunchedEffect
        val speed = when {
            refreshing -> 4.8f
            isPlaying -> 3.9f
            else -> 1.8f
        }
        var last = androidx.compose.runtime.withFrameNanos { it }
        while (true) {
            val now = androidx.compose.runtime.withFrameNanos { it }
            val dt = ((now - last) / 1_000_000_000f).coerceIn(0f, 0.05f)
            wavePhase = (wavePhase + dt * speed) % (2f * PI.toFloat())
            last = now
        }
    }

    val reusablePath = remember { Path() }
    val hatPath = remember { Path() }

    Canvas(modifier = modifier.aspectRatio(SQUARE_LOGO_ASPECT)) {
        val scale = min(size.width / MARK_W, size.height / MARK_H)
        val ox = (size.width - MARK_W * scale) / 2f
        val oy = (size.height - MARK_H * scale) / 2f

        fun tx(x: Float): Float = ox + (x - MARK_MIN_X) * scale
        fun ty(y: Float): Float = oy + (y - MARK_MIN_Y) * scale

        val pull = pullFraction().coerceIn(0f, 1f)
        val pAlpha = (pReveal.value * color.alpha).coerceIn(0f, 1f)
        val pShiftX = (1f - pReveal.value) * (6f * scale)

        // Draw the exact geometric 'P' mark
        reusablePath.reset()
        reusablePath.moveTo(tx(P_MARK_POINTS[0]) + pShiftX, ty(P_MARK_POINTS[1]))
        var i = 2
        while (i < P_MARK_POINTS.size) {
            reusablePath.lineTo(tx(P_MARK_POINTS[i]) + pShiftX, ty(P_MARK_POINTS[i + 1]))
            i += 2
        }
        reusablePath.close()
        drawPath(path = reusablePath, color = color.copy(alpha = pAlpha))

        // Draw the 5 symmetrical waveform capsule bars with entrance, pull, and equalizer animation
        WAVE_BARS.forEachIndexed { idx, spec ->
            val reveal = barReveals[idx].value.coerceAtLeast(0f)
            val pullBoost = if (pull > 0.01f) {
                val barProgress = (pull * LOGO_STEPS - idx).coerceIn(0f, 1f)
                0.75f + 0.55f * barProgress
            } else {
                1f
            }
            val playAmt = playingStrength.value
            val waveScale = when {
                refreshing -> {
                    val s = sin(wavePhase + idx * 0.95f)
                    0.58f + 0.62f * ((s + 1f) * 0.5f)
                }
                playAmt > 0.01f -> {
                    // Organic dual-harmonic equalizer bounce when a song is playing
                    val s1 = sin(wavePhase + idx * 1.15f)
                    val s2 = sin(wavePhase * 1.65f - idx * 0.72f)
                    val target = 0.52f + 0.68f * (((s1 * 0.65f + s2 * 0.35f) + 1f) * 0.5f)
                    1f + (target - 1f) * playAmt
                }
                ambientPulse -> {
                    val s = sin(wavePhase + idx * 0.8f)
                    0.86f + 0.24f * ((s + 1f) * 0.5f)
                }
                else -> 1f
            }
            val barW = spec.w * scale
            val barH = (spec.h * scale * reveal * pullBoost * waveScale).coerceAtLeast(barW * 0.55f)
            val left = tx(spec.cx) - barW / 2f
            val top = ty(spec.cy) - barH / 2f
            val barAlpha = (reveal.coerceIn(0f, 1f) * color.alpha).coerceIn(0f, 1f)
            drawRoundRect(
                color = color.copy(alpha = barAlpha),
                topLeft = Offset(left, top),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
            )
        }

        // Subtle, crisp vector Santa Hat perched on the top-right curve of the P mark during Christmas week
        if (festive && pAlpha > 0.1f) {
            val hatStroke = androidx.compose.ui.graphics.drawscope.Stroke(width = (1.3f * scale).coerceAtLeast(1.2f))
            hatPath.reset()
            hatPath.moveTo(tx(148f) + pShiftX, ty(94f))
            hatPath.cubicTo(
                tx(168f) + pShiftX, ty(64f),
                tx(198f) + pShiftX, ty(68f),
                tx(212f) + pShiftX, ty(95f),
            )
            hatPath.lineTo(tx(197f) + pShiftX, ty(105f))
            hatPath.close()
            drawPath(path = hatPath, color = Color(0xFFDC2626).copy(alpha = pAlpha))
            if (nbMode) {
                drawPath(path = hatPath, color = nbOutline.copy(alpha = pAlpha), style = hatStroke)
            }
            // Crisp snow-white fur brim along the P's top-right edge
            val brimW = 48f * scale
            val brimH = 11f * scale
            val brimLeft = tx(148f) + pShiftX
            val brimTop = ty(87f)
            drawRoundRect(
                color = Color(0xFFFFFDF6).copy(alpha = pAlpha),
                topLeft = Offset(brimLeft, brimTop),
                size = Size(brimW, brimH),
                cornerRadius = CornerRadius(brimH / 2f, brimH / 2f),
            )
            if (nbMode) {
                drawRoundRect(
                    color = nbOutline.copy(alpha = pAlpha),
                    topLeft = Offset(brimLeft, brimTop),
                    size = Size(brimW, brimH),
                    cornerRadius = CornerRadius(brimH / 2f, brimH / 2f),
                    style = hatStroke,
                )
            }
            // Fluffy white pom-pom at the drooping tip
            val pomCenter = Offset(tx(212f) + pShiftX, ty(97f))
            val pomR = 7.5f * scale
            drawCircle(color = Color(0xFFFFFDF6).copy(alpha = pAlpha), radius = pomR, center = pomCenter)
            if (nbMode) {
                drawCircle(color = nbOutline.copy(alpha = pAlpha), radius = pomR, center = pomCenter, style = hatStroke)
            }
        }
    }
}

/** The mark's height at rest, in the list's first row. */
val HOME_LOGO_LARGE = 54.dp

/** The mark's width at rest: [HOME_LOGO_LARGE] high, in the logo's aspect ratio. */
val HOME_LOGO_WIDTH = HOME_LOGO_LARGE * SQUARE_LOGO_ASPECT

/** Space the list reserves at its top for the mark, so the first section clears it. */
val HOME_LOGO_RESERVE = 72.dp

/**
 * One tactile bump for each waveform bar that fills as the page is pulled down.
 */
@Composable
fun LogoPullHaptics(refreshing: Boolean, pullFraction: () -> Float) {
    val haptics = rememberHaptics()
    val latestRefreshing by rememberUpdatedState(refreshing)
    val latestPullFraction by rememberUpdatedState(pullFraction)
    LaunchedEffect(Unit) {
        var filled = 0
        snapshotFlow { (latestPullFraction().coerceIn(0f, 1f) * LOGO_STEPS).toInt() }
            .collect { now ->
                if (now > filled && !latestRefreshing) haptics.play(Haptic.Bump)
                filled = now
            }
    }
}

/**
 * The Dial mark's colour where the app's own colour is picked by hand (the
 * app does not match the playing song): null to wear the song's colour.
 */
val LocalLogoTint = androidx.compose.runtime.compositionLocalOf<Color?> { null }

/**
 * How far Home's mark has risen from its place at rest to its pinned place in
 * the top bar, 0 to 1, for what is laid out beside it (the category chips).
 */
fun homeMarkRise(listState: LazyListState, travelPx: Float, restPx: Float, lift: Float = 0f): Float {
    if (travelPx <= 0f) return lift.coerceIn(0f, 1f)
    val scrolled = homeMarkScrolled(listState, travelPx, restPx)
    return maxOf(scrolled / travelPx, lift).coerceIn(0f, 1f)
}

internal fun homeMarkScrolled(listState: LazyListState, travelPx: Float, restPx: Float): Float {
    val visible = listState.layoutInfo.visibleItemsInfo
    val first = visible.firstOrNull { it.index <= 2 && it.key in SPEED_DIAL_PAGE_KEYS }
        ?: visible.firstOrNull { it.index <= 1 && it.key == ARTIST_DIAL_PAGE_KEY }
    return when {
        first != null -> restPx - first.offset
        listState.firstVisibleItemIndex == 0 -> listState.firstVisibleItemScrollOffset.toFloat()
        else -> travelPx
    }
}

/**
 * Shared window-coordinate anchor for [HomeStickyLogo] so the app's launch
 * splash icon can morph directly into the top-left Home logo slot and hand off
 * seamlessly without double-logo ghosting.
 */
object HomeLogoAnchor {
    @Volatile
    var windowRect: androidx.compose.ui.geometry.Rect? = null

    var revealAlpha by androidx.compose.runtime.mutableFloatStateOf(1f)
}

@Composable
fun HomeStickyLogo(
    listState: LazyListState,
    topPadding: Dp,
    refreshing: Boolean,
    pullFraction: () -> Float,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    onLogoClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    lift: () -> Float = { 0f },
) {
    val pullIndicator = MarkPull.indicator
    val handsOff = pullIndicator != null
    if (!handsOff) LogoPullHaptics(refreshing = refreshing, pullFraction = pullFraction)
    val restTop = topPadding - 20.dp
    val pinnedTop = topPadding - 12.dp - 26.dp - HOME_LOGO_LARGE / 2
    val isNb = com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme()
    val nbPalette = if (isNb) com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette() else null
    val logoColor = when {
        nbPalette != null -> nbPalette.ink
        else -> com.sudhanshu.musicpaglu.ui.player.googleSongColors()?.primary
            ?: LocalLogoTint.current
            ?: LocalNowPlayingTint.current
            ?: MaterialTheme.colorScheme.onBackground
    }
    Box(modifier.fillMaxWidth().height(restTop + HOME_LOGO_LARGE)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .offset {
                    val travel = (restTop - pinnedTop).toPx()
                    val rest = HOME_LOGO_RESERVE.toPx()
                    val scrolled = homeMarkScrolled(listState, travel, rest)
                    val held = maxOf(scrolled.coerceIn(0f, travel), travel * lift().coerceIn(0f, 1f))
                    IntOffset(0, (restTop.toPx() - held).roundToInt())
                }
                .padding(start = PAGE_GUTTER, end = 84.dp)
                .height(HOME_LOGO_LARGE),
        ) {
            SquareLogo(
                color = logoColor,
                refreshing = refreshing && !handsOff,
                pullFraction = if (handsOff) ({ 0f }) else pullFraction,
                ambientPulse = false,
                isPlaying = isPlaying,
                modifier = Modifier
                    .fillMaxHeight()
                    .onGloballyPositioned { coords ->
                        val pos = coords.positionInWindow()
                        val w = coords.size.width.toFloat()
                        val h = coords.size.height.toFloat()
                        if (w > 1f && h > 1f) {
                            HomeLogoAnchor.windowRect = androidx.compose.ui.geometry.Rect(
                                left = pos.x,
                                top = pos.y,
                                right = pos.x + w,
                                bottom = pos.y + h,
                            )
                        }
                    }
                    .graphicsLayer { alpha = HomeLogoAnchor.revealAlpha }
                    .then(
                        if (onLogoClick != null) {
                            Modifier.clickable(
                                interactionSource = null,
                                indication = null,
                                onClick = onLogoClick,
                            )
                        } else {
                            Modifier
                        },
                    ),
            )
            trailing()
        }
        pullIndicator?.invoke(refreshing, pullFraction, restTop + HOME_LOGO_LARGE, Modifier.align(Alignment.TopCenter))
    }
}
