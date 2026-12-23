package com.sudhanshu.musicpaglu.data.lyrics

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl

/**
 * Word-timed lyrics from BetterLyrics — the backend behind the YouTube Music
 * browser extension of the same name.
 *
 * One key-less call keyed on title, artist and duration, answering with Apple
 * Music's own TTML. That combination is why it leads the chain: no track-id
 * lookup, no token to scrape, no login, and the timing is per-syllable.
 *
 * Note this is the extension's original host. The project's newer Cloudflare
 * API puts the same endpoint behind a Turnstile challenge, which a native
 * client has no way to answer.
 */
object BetterLyrics {

    private const val BASE = "https://lyrics-api.boidu.dev/getLyrics"
    private const val PORTATO = "https://lyrics-api.boidu.dev/qq/getLyrics"

    suspend fun lyrics(
        title: String,
        artist: String,
        durationMs: Long,
        album: String? = null,
    ): List<LyricLine>? = fetch(BASE, title, artist, durationMs, album)

    /** QQ Music's karaoke timings through BetterLyrics' Portato endpoint. */
    suspend fun portato(
        title: String,
        artist: String,
        durationMs: Long,
        album: String? = null,
    ): List<LyricLine>? = fetch(PORTATO, title, artist, durationMs, album)

    private suspend fun fetch(
        endpoint: String,
        title: String,
        artist: String,
        durationMs: Long,
        album: String?,
    ): List<LyricLine>? = withContext(Dispatchers.IO) {
        val url = endpoint.toHttpUrl().newBuilder()
            .addQueryParameter("s", title)
            .addQueryParameter("a", artist)
            .apply {
                val seconds = durationMs / 1000
                if (seconds > 0) addQueryParameter("d", seconds.toString())
                if (!album.isNullOrBlank()) addQueryParameter("al", album)
            }
            .build()

        val body = lyricsGet(url.toString()) ?: return@withContext null
        if (!matchesReturnedMetadata(body, title, artist, durationMs)) return@withContext null
        ProviderLyrics.parse(body)
    }

    private fun matchesReturnedMetadata(
        raw: String,
        wantedTitle: String,
        wantedArtist: String,
        wantedDurationMs: Long,
    ): Boolean {
        val obj = runCatching { lyricsJson.parseToJsonElement(raw) }.getOrNull()
            as? kotlinx.serialization.json.JsonObject ?: return true
        val meta = (obj["metadata"] as? kotlinx.serialization.json.JsonObject) ?: obj
        fun str(vararg keys: String): String? = keys.firstNotNullOfOrNull { k ->
            (meta[k] as? kotlinx.serialization.json.JsonPrimitive)?.takeIf { it.isString }?.content?.takeIf { it.isNotBlank() }
        }
        val returnedTitle = str("title", "trackName", "track_name", "song", "name") ?: return true
        val returnedArtist = str("artist", "artistName", "artist_name")
        val returnedDurSec = listOf("duration", "durationSec", "duration_sec").firstNotNullOfOrNull { k ->
            (meta[k] as? kotlinx.serialization.json.JsonPrimitive)?.content?.toDoubleOrNull()
        }
        val returnedDurMs = returnedDurSec?.let { d -> if (d > 10_000.0) d.toLong() else (d * 1000.0).toLong() }
        return SongMatch.matches(
            wantedTitle = wantedTitle,
            wantedArtist = wantedArtist,
            wantedDurationMs = wantedDurationMs,
            title = returnedTitle,
            artist = returnedArtist,
            durationMs = returnedDurMs,
        )
    }
}
