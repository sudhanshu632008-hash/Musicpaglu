package com.sudhanshu.musicpaglu.ui.player

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.request.ImageRequest
import com.sudhanshu.musicpaglu.data.canvas.CanvasArtwork
import com.sudhanshu.musicpaglu.data.lyrics.LyricLine
import com.sudhanshu.musicpaglu.data.model.Song
import com.sudhanshu.musicpaglu.data.model.artworkAt
import com.sudhanshu.musicpaglu.playback.PlaybackPosition
import com.sudhanshu.musicpaglu.sharedui.resources.Res
import com.sudhanshu.musicpaglu.sharedui.resources.close_lyrics
import com.sudhanshu.musicpaglu.sharedui.resources.ic_player_next
import com.sudhanshu.musicpaglu.sharedui.resources.ic_player_previous
import com.sudhanshu.musicpaglu.sharedui.resources.like
import com.sudhanshu.musicpaglu.sharedui.resources.open_lyrics
import com.sudhanshu.musicpaglu.sharedui.resources.pause
import com.sudhanshu.musicpaglu.sharedui.resources.play
import com.sudhanshu.musicpaglu.sharedui.resources.remove_from_liked
import com.sudhanshu.musicpaglu.sharedui.resources.widget_next
import com.sudhanshu.musicpaglu.sharedui.resources.widget_previous
import com.sudhanshu.musicpaglu.ui.haptics.Haptic
import com.sudhanshu.musicpaglu.ui.haptics.rememberHaptics
import com.sudhanshu.musicpaglu.ui.icons.BitChordIcons
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * The lock screen card's contents, drawn with Music Paglu's own player parts so
 * the two read as one design: title and artist marquee, vibrant heart, transport
 * glyphs, scrubber, and colour-dodge blend into the artwork backdrop.
 */
@Composable
fun LockScreenNowPlaying(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    positionMs: () -> Long,
    durationMs: Long,
    liked: Boolean,
    canLike: Boolean,
    hasNext: Boolean,
    onToggleLike: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    lyricsOpen: Boolean,
    onToggleLyrics: () -> Unit,
    swipe: LockScreenTrackSwipe,
    modifier: Modifier = Modifier,
) {
    CompositionLocalProvider(LocalPlayerChrome provides true) {
        Column(modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .additiveChrome(true)
                    .graphicsLayer {
                        val offset = swipe.offsetPx.value
                        translationX = offset
                        alpha = (1f - (abs(offset) / 360f).coerceIn(0f, 0.7f))
                    },
            ) {
                LockCredits(song)
            }
            Spacer(Modifier.height(10.dp))
            LockScrubber(positionMs = positionMs, durationMs = durationMs, onSeek = onSeek)
            Spacer(Modifier.height(4.dp))
            LockTransport(
                isPlaying = isPlaying,
                isLoading = isLoading,
                liked = liked,
                canLike = canLike,
                hasNext = hasNext,
                onToggleLike = onToggleLike,
                onPrevious = onPrevious,
                onPlayPause = onPlayPause,
                onNext = onNext,
                lyricsOpen = lyricsOpen,
                onToggleLyrics = onToggleLyrics,
            )
        }
    }
}

@Composable
private fun LockCredits(song: Song) {
    var titleOverflowing by remember(song.videoId) { mutableStateOf(false) }
    val artistColor = chromeWhite(0.55f)
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MarqueeText(
            text = song.title,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = LOCK_CREDIT_SIZE),
            color = Color.White,
            leading = if (song.isExplicit == true) {
                { ExplicitBadge(color = artistColor) }
            } else {
                null
            },
            onOverflowChange = { titleOverflowing = it },
        )
        MarqueeText(
            text = song.artist,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.W500,
                fontSize = LOCK_CREDIT_SIZE,
            ),
            color = artistColor,
            startDelayMillis = if (titleOverflowing) MARQUEE_ARTIST_STAGGER_MS else 0L,
        )
    }
}

private val LOCK_CREDIT_SIZE = 18.sp

@Composable
private fun LockScrubber(positionMs: () -> Long, durationMs: Long, onSeek: (Long) -> Unit) {
    var scrub by remember { mutableStateOf<Float?>(null) }
    val duration = durationMs.coerceAtLeast(0L)
    val played = scrub?.let { (it * duration).toLong() } ?: positionMs().coerceIn(0L, duration)
    val fraction = scrub ?: if (duration > 0) played.toFloat() / duration else 0f
    val timeStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp)
    val timeColor = brightRowInk()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = lockTime(played),
            style = timeStyle,
            color = timeColor,
            modifier = Modifier.widthIn(min = 36.dp).brightRowChrome(true),
        )
        ThinSlider(
            value = fraction.coerceIn(0f, 1f),
            onValueChange = { scrub = it },
            onValueChangeFinished = {
                val target = scrub
                scrub = null
                if (target != null && duration > 0L) onSeek((target * duration).toLong())
            },
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .brightRowChrome(true),
        )
        Text(
            text = if (duration > 0L) "-${lockTime((duration - played).coerceAtLeast(0L))}" else "-0:00",
            style = timeStyle,
            color = timeColor,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(min = 40.dp).brightRowChrome(true),
        )
    }
}

private fun lockTime(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    val hours = total / 3600L
    val minutes = (total % 3600L) / 60L
    val seconds = total % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}

@Composable
private fun LockTransport(
    isPlaying: Boolean,
    isLoading: Boolean,
    liked: Boolean,
    canLike: Boolean,
    hasNext: Boolean,
    onToggleLike: () -> Unit,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    lyricsOpen: Boolean,
    onToggleLyrics: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (canLike) {
            BottomGlyph(
                icon = if (liked) BitChordIcons.HeartFilled else BitChordIcons.Heart,
                contentDescription = stringResource(if (liked) Res.string.remove_from_liked else Res.string.like),
                onClick = onToggleLike,
                highlighted = liked,
                haptic = if (liked) Haptic.ToggleOff else Haptic.ToggleOn,
                iconSize = 25.dp,
                vibrant = true,
            )
        } else {
            Spacer(Modifier.size(34.dp))
        }
        TransportGlyph(
            icon = Res.drawable.ic_player_previous,
            contentDescription = stringResource(Res.string.widget_previous),
            size = LOCK_SKIP_SIZE,
            touchSize = LOCK_TOUCH_SIZE,
            heightScale = PLAYER_SKIP_HEIGHT_SCALE,
            onClick = onPrevious,
            haptic = Haptic.SkipPrevious,
        )
        if (isLoading && !isPlaying) {
            Box(Modifier.size(LOCK_TOUCH_SIZE), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(26.dp),
                )
            }
        } else {
            TransportGlyph(
                icon = null,
                contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                size = LOCK_PLAY_SIZE,
                touchSize = LOCK_TOUCH_SIZE,
                onClick = onPlayPause,
                haptic = if (isPlaying) Haptic.Pause else Haptic.Resume,
                playing = isPlaying,
            )
        }
        TransportGlyph(
            icon = Res.drawable.ic_player_next,
            contentDescription = stringResource(Res.string.widget_next),
            size = LOCK_SKIP_SIZE,
            touchSize = LOCK_TOUCH_SIZE,
            heightScale = PLAYER_SKIP_HEIGHT_SCALE,
            onClick = onNext,
            enabled = hasNext,
            haptic = Haptic.SkipNext,
        )
        BottomGlyph(
            icon = BitChordIcons.LyricsQuote,
            contentDescription = stringResource(if (lyricsOpen) Res.string.close_lyrics else Res.string.open_lyrics),
            onClick = onToggleLyrics,
            highlighted = lyricsOpen,
            vibrant = true,
        )
    }
}

/**
 * Sideways skip gesture state for the lock screen: credits slide with the finger
 * and spring back or animate in on track change.
 */
@Stable
class LockScreenTrackSwipe internal constructor(private val scope: CoroutineScope) {
    internal val offsetPx = Animatable(0f)

    internal fun dragBy(deltaPx: Float) {
        scope.launch {
            offsetPx.snapTo((offsetPx.value + deltaPx).coerceIn(-180f, 180f))
        }
    }

    internal fun settle(enterFromPx: Float = 0f) {
        scope.launch {
            if (enterFromPx != 0f) {
                offsetPx.snapTo(enterFromPx)
            }
            offsetPx.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
            )
        }
    }
}

@Composable
fun rememberLockScreenTrackSwipe(song: Song): LockScreenTrackSwipe {
    val scope = rememberCoroutineScope()
    val swipe = remember(scope) { LockScreenTrackSwipe(scope) }
    LaunchedEffect(song.videoId) {
        if (swipe.offsetPx.value != 0f) {
            swipe.settle()
        }
    }
    return swipe
}

@Composable
fun Modifier.lockScreenTrackSwipe(
    swipe: LockScreenTrackSwipe,
    hasNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val thresholdPx = with(LocalDensity.current) { 72.dp.toPx() }
    val haptics = rememberHaptics()
    val latestHasNext by rememberUpdatedState(hasNext)
    val latestPrev by rememberUpdatedState(onPrevious)
    val latestNext by rememberUpdatedState(onNext)
    return pointerInput(swipe) {
        var total = 0f
        detectHorizontalDragGestures(
            onDragStart = { total = 0f },
            onHorizontalDrag = { _, dragAmount ->
                total += dragAmount
                val dampened = if (total < 0f && !latestHasNext) dragAmount * 0.25f else dragAmount * 0.55f
                swipe.dragBy(dampened)
            },
            onDragEnd = {
                when {
                    total <= -thresholdPx && latestHasNext -> {
                        haptics.play(Haptic.SkipNext)
                        latestNext()
                        swipe.settle(enterFromPx = 90f)
                    }
                    total >= thresholdPx -> {
                        haptics.play(Haptic.SkipPrevious)
                        latestPrev()
                        swipe.settle(enterFromPx = -90f)
                    }
                    else -> swipe.settle()
                }
            },
            onDragCancel = { swipe.settle() },
        )
    }
}

/**
 * Picks the portrait rendition where available when the player fills the window,
 * reusing the cached Canvas file from the main player.
 */
fun CanvasArtwork.lockScreenRendition(windowWidth: Dp): CanvasArtwork {
    val tall = portraitUrl
    return if (playerFillsWindow(windowWidth) && tall != null) {
        copy(url = tall, fallbackUrl = url, portraitUrl = null)
    } else {
        this
    }
}

/**
 * Reuses the main player's cover decode request (`ART_PX`) so Coil hits memory cache directly.
 */
fun lockScreenCoverRequest(context: Context, artworkUrl: String?): ImageRequest.Builder =
    ImageRequest.Builder(context)
        .data(artworkUrl.artworkAt(ART_PX))
        .size(ART_PX)

/**
 * Music Paglu's own synced lyrics engine on the lock screen: identical lines,
 * halo/sweep glow, and offset timing, sitting below the top fade.
 */
@Composable
fun LockScreenLyrics(
    lines: List<LyricLine>?,
    trackKey: String,
    looking: Boolean,
    position: PlaybackPosition,
    isPlaying: Boolean,
    onSeek: (Long) -> Unit,
    focusTop: Dp,
    modifier: Modifier = Modifier,
) {
    val playhead = rememberLyricPlayhead(position)
    val offsetMs by PlayerSettings.lyricsOffsetMs.collectAsStateWithLifecycle()
    LyricsPanel(
        lines = lines.orEmpty(),
        trackKey = trackKey,
        playhead = playhead,
        looking = looking,
        isPlaying = isPlaying && position.advancing,
        onSeekToLine = { onSeek(adjustedLyricsSeekTarget(it, offsetMs)) },
        controlsOpen = true,
        onRevealControls = {},
        onHideControls = {},
        focusTop = focusTop,
        modifier = modifier,
    )
}

private val LOCK_SKIP_SIZE = 37.dp
private val LOCK_PLAY_SIZE = 52.dp
private val LOCK_TOUCH_SIZE = 56.dp
