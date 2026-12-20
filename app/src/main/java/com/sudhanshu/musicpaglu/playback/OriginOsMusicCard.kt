package com.sudhanshu.musicpaglu.playback

import android.os.Build
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.sudhanshu.musicpaglu.data.lyrics.LyricLine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * OriginOS (vivo / iQOO) music card & Origin Island protocol (`com.vivo.musicwidgetmix`).
 *
 * Exposes capability flags, loop mode, heart rating, browse lists, and whole-song
 * LRC session extras so Origin Island and the lock-screen music card render rich
 * controls and live synced lyrics natively.
 */
internal object OriginOsMusicCard {
    const val PACKAGE = "com.vivo.musicwidgetmix"
    const val SERVICE_ACTION = "com.vivo.musicwidgetmix.support.service"

    /** Bit mask of what the OriginOS card may display and control. */
    const val KEY_SUPPORT_EVENT = "vivomusicmix.media.metadata.support_event"
    private const val EVENT_PLAY_CONTROL = 1L
    private const val EVENT_MUSIC_INFO = 1L shl 1
    private const val EVENT_MUSIC_IMAGE = 1L shl 2
    private const val EVENT_LYRICS = 1L shl 3
    private const val EVENT_SEEK_POSITION = 1L shl 4
    private const val EVENT_FAVORITE = 1L shl 6
    private const val EVENT_LOOP_MODE = 1L shl 7
    private const val EVENT_LIST_CURRENT = 1L shl 8
    private const val EVENT_LIST_FAVORITE = 1L shl 9
    private const val EVENT_LIST_LOCAL = 1L shl 10

    /** Everything except custom colours (bit 5): the card keeps its own palette. */
    const val SUPPORTED_EVENTS = EVENT_PLAY_CONTROL or EVENT_MUSIC_INFO or EVENT_MUSIC_IMAGE or
        EVENT_LYRICS or EVENT_SEEK_POSITION or EVENT_FAVORITE or EVENT_LOOP_MODE or
        EVENT_LIST_CURRENT or EVENT_LIST_FAVORITE or EVENT_LIST_LOCAL

    // Exact OriginOS keys (the spellings "meida" / "meidia" are required by com.vivo.musicwidgetmix).
    const val EXTRA_KEY_ACTION = "vivomusicmix.meida.extra.key.action"
    const val ACTION_LRC_CHANGE = "vivomusicmix.extra.lrc_change"
    const val EXTRA_KEY_LYRIC = "vivomusicmix.extra.key.lyric"
    const val EXTRA_KEY_MEDIA_ID = "vivomusicmix.extra.key.meidia_id"

    /** Resend interval: Origin Island / lockscreen discard LRC on collapse or lock. */
    const val LYRICS_RESEND_INTERVAL_MS = 4_000L

    /** Wait briefly for provider selection in the player screen to settle. */
    const val PLAYER_LYRICS_SETTLE_MS = 1_500L

    const val KEY_LOOP_MODE = "vivomusicmix.media.metadata.LOOP_MODE"
    const val LOOP_MODE_LIST = 1
    const val LOOP_MODE_SINGLE = 2
    const val LOOP_MODE_RANDOM = 3

    /** Custom command sent by the OriginOS card when cycling loop/shuffle mode. */
    const val ACTION_PLAY_MODE = "vivomusicmix.media.action.PLAY_MODE"

    /** Media browser parent IDs requested by OriginOS for queue, favorites, and local lists. */
    const val LIST_CURRENT = "vivomusicmix_current_list"
    const val LIST_FAVORITE = "vivomusicmix_favorite_list"
    const val LIST_LOCAL = "vivomusicmix_local_list"

    const val KEY_PAGE = "vivomusicmix_key_media_page"
    private const val KEY_HAS_MORE = "vivomusicmix_key_has_more"
    const val EMPTY_LIST_MEDIA_ID = "vivomusicmix:empty"

    data class PlayerLyrics(val trackKey: String, val lines: List<LyricLine>)

    private val _playerLyrics = MutableStateFlow<PlayerLyrics?>(null)
    val playerLyrics: StateFlow<PlayerLyrics?> = _playerLyrics.asStateFlow()

    fun publishPlayerLyrics(trackKey: String, lines: List<LyricLine>?) {
        if (trackKey.isBlank() || lines.isNullOrEmpty()) return
        _playerLyrics.value = PlayerLyrics(trackKey, lines)
    }

    fun isSupportedDevice(manufacturer: String = Build.MANUFACTURER): Boolean {
        val m = manufacturer.lowercase(Locale.ROOT)
        return m.contains("vivo") || m.contains("iqoo")
    }

    fun isList(parentId: String): Boolean =
        parentId == LIST_CURRENT || parentId == LIST_FAVORITE || parentId == LIST_LOCAL

    /** Synced lines encoded as whole-song LRC (`[mm:ss.xx]text`), or null if untimed. */
    fun lrcOf(lines: List<LyricLine>): String? {
        val timed = lines.filter { !it.isGap && it.text.isNotBlank() && it.timeMs >= 0L }
        if (timed.isEmpty() || timed.all { it.timeMs == 0L }) return null
        return timed.joinToString("\n") { line ->
            val totalCs = line.timeMs / 10L
            val minutes = totalCs / 6000L
            val seconds = (totalCs / 100L) % 60L
            val centis = totalCs % 100L
            val clean = line.text.replace('\n', ' ').trim()
            "[%02d:%02d.%02d]%s".format(Locale.ROOT, minutes, seconds, centis, clean)
        }
    }

    fun parseDurationTextMs(durationText: String?): Long? {
        val parts = durationText?.trim()?.split(':')?.mapNotNull { it.toLongOrNull() } ?: return null
        return when (parts.size) {
            2 -> (parts[0] * 60L + parts[1]) * 1_000L
            3 -> (parts[0] * 3600L + parts[1] * 60L + parts[2]) * 1_000L
            else -> null
        }?.takeIf { it > 0L }
    }

    fun lyricsExtras(mediaId: String, lrc: String): Bundle = Bundle().apply {
        putString(EXTRA_KEY_ACTION, ACTION_LRC_CHANGE)
        putString(EXTRA_KEY_LYRIC, lrc)
        putString(EXTRA_KEY_MEDIA_ID, mediaId)
    }

    fun loopModeOf(shuffleEnabled: Boolean, repeatMode: Int): Int = when {
        shuffleEnabled -> LOOP_MODE_RANDOM
        repeatMode == Player.REPEAT_MODE_ONE -> LOOP_MODE_SINGLE
        else -> LOOP_MODE_LIST
    }

    /** Returns Pair(shuffleEnabled, repeatMode) for an OriginOS loop mode, or null if unknown. */
    fun playModesOf(loopMode: Int): Pair<Boolean, Int>? = when (loopMode) {
        LOOP_MODE_LIST -> false to Player.REPEAT_MODE_ALL
        LOOP_MODE_SINGLE -> false to Player.REPEAT_MODE_ONE
        LOOP_MODE_RANDOM -> true to Player.REPEAT_MODE_ALL
        else -> null
    }

    /**
     * Wraps Media3 items as a single OriginOS browse page so the card stops paginating
     * cleanly and never reports a network error on empty lists.
     */
    fun singlePage(
        items: List<MediaItem>,
        emptyTitle: String,
        emptySubtitle: String,
    ): List<MediaItem> {
        val entries = items.ifEmpty {
            listOf(
                MediaItem.Builder()
                    .setMediaId(EMPTY_LIST_MEDIA_ID)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(emptyTitle)
                            .setSubtitle(emptySubtitle)
                            .setIsPlayable(true)
                            .setIsBrowsable(false)
                            .build(),
                    )
                    .build(),
            )
        }
        return entries.mapIndexed { index, item ->
            val meta = item.mediaMetadata
            val extras = Bundle(meta.extras ?: Bundle()).apply {
                if (index == entries.lastIndex) {
                    putBoolean(KEY_HAS_MORE, false)
                    putInt(KEY_PAGE, 1)
                }
            }
            val updatedMeta = meta.buildUpon()
                .setSubtitle(meta.subtitle ?: meta.artist ?: "")
                .setIsPlayable(true)
                .setIsBrowsable(false)
                .setExtras(extras)
                .build()
            item.buildUpon()
                .setMediaMetadata(updatedMeta)
                .build()
        }
    }
}
