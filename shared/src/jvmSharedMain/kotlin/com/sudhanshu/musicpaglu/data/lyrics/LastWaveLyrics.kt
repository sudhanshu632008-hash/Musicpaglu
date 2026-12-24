package com.sudhanshu.musicpaglu.data.lyrics

import com.sudhanshu.musicpaglu.data.Http
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.Request
import kotlin.math.abs

/**
 * LastWave Lyrics Engine (Clash Projects).
 * Queries the open-source LastWave / Clashgram lyrics API with strict title,
 * artist, and duration verification via [SongMatch] so mismatched tracks are rejected.
 */
object LastWaveLyrics {

    private const val BASE = "https://clashgram.org/api"
    private const val AGENT = "MusicPaglu/3.2 (https://github.com/sudhanshu632008-hash/MusicpagluNew)"
    private val json = Json { ignoreUnknownKeys = true }

    private val LINE_RE = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")

    suspend fun lyrics(title: String, artist: String, durationMs: Long): List<LyricLine>? =
        withContext(Dispatchers.IO) {
            if (title.isBlank()) return@withContext null
            val seconds = (durationMs / 1000L).toInt().coerceAtLeast(0)
            val raw = runCatching { fetchExact(title, artist, durationMs, seconds) }.getOrNull()
                ?: runCatching { fetchSearch(title, artist, durationMs, seconds) }.getOrNull()
                ?: return@withContext null
            EnhancedLrc.parse(raw).ifEmpty { parseSimpleLrc(raw) }.takeIf { it.isNotEmpty() }
        }

    private fun hitMatches(obj: JsonObject, title: String, artist: String, durationMs: Long): Boolean {
        val hitTitle = obj["trackName"]?.jsonPrimitive?.contentOrNull
            ?: obj["name"]?.jsonPrimitive?.contentOrNull
        val hitArtist = obj["artistName"]?.jsonPrimitive?.contentOrNull
            ?: obj["artist"]?.jsonPrimitive?.contentOrNull
        val hitDurMs = obj["duration"]?.jsonPrimitive?.doubleOrNull?.let { (it * 1000.0).toLong() }
        if (hitTitle.isNullOrBlank()) {
            if (durationMs > 0L && hitDurMs != null && hitDurMs > 0L &&
                abs(hitDurMs - durationMs) > SongMatch.DEFAULT_TOLERANCE_MS
            ) return false
            return true
        }
        return SongMatch.matches(
            wantedTitle = title,
            wantedArtist = artist,
            wantedDurationMs = durationMs,
            title = hitTitle,
            artist = hitArtist,
            durationMs = hitDurMs,
        )
    }

    private fun fetchExact(title: String, artist: String, durationMs: Long, seconds: Int): String? {
        val url = "$BASE/get".toHttpUrl().newBuilder()
            .addQueryParameter("track_name", title)
            .addQueryParameter("artist_name", artist)
            .apply { if (seconds > 0) addQueryParameter("duration", seconds.toString()) }
            .build()
        val body = get(url.toString()) ?: return null
        val obj = json.parseToJsonElement(body) as? JsonObject ?: return null
        if (!hitMatches(obj, title, artist, durationMs)) return null
        return obj["syncedLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            ?: obj["plainLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
    }

    private fun fetchSearch(title: String, artist: String, durationMs: Long, seconds: Int): String? {
        val url = "$BASE/search".toHttpUrl().newBuilder()
            .addQueryParameter("track_name", title)
            .addQueryParameter("artist_name", artist)
            .build()
        val body = get(url.toString()) ?: return null
        val arr = json.parseToJsonElement(body) as? JsonArray ?: return null
        val valid = arr.mapNotNull { it as? JsonObject }
            .filter { hitMatches(it, title, artist, durationMs) }
        if (valid.isEmpty()) return null
        val synced = valid
            .filter { it["syncedLyrics"]?.jsonPrimitive?.contentOrNull?.isNotBlank() == true }
            .minByOrNull { hit ->
                val d = hit["duration"]?.jsonPrimitive?.doubleOrNull
                if (d != null && seconds > 0) abs(d - seconds) else 1000.0
            }
            ?.get("syncedLyrics")?.jsonPrimitive?.contentOrNull
        if (!synced.isNullOrBlank()) return synced
        return valid.firstNotNullOfOrNull {
            it["plainLyrics"]?.jsonPrimitive?.contentOrNull?.takeIf { s -> s.isNotBlank() }
        }
    }

    private fun get(url: String): String? {
        val req = Request.Builder().url(url).header("User-Agent", AGENT).build()
        return Http.client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) null else resp.body.string()
        }
    }

    private fun parseSimpleLrc(lrc: String): List<LyricLine> {
        val out = mutableListOf<LyricLine>()
        for (rawLine in lrc.lineSequence()) {
            val matches = LINE_RE.findAll(rawLine).toList()
            if (matches.isEmpty()) {
                val plain = rawLine.trim()
                if (plain.isNotEmpty()) out.add(LyricLine(timeMs = 0L, text = plain))
                continue
            }
            val text = rawLine.substring(matches.last().range.last + 1).trim()
            for (m in matches) {
                val min = m.groupValues[1].toLongOrNull() ?: 0L
                val sec = m.groupValues[2].toLongOrNull() ?: 0L
                val fracStr = m.groupValues[3]
                val ms = when (fracStr.length) {
                    1 -> (fracStr.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracStr.toLongOrNull() ?: 0L) * 10L
                    3 -> fracStr.toLongOrNull() ?: 0L
                    else -> 0L
                }
                out.add(LyricLine(timeMs = min * 60_000L + sec * 1_000L + ms, text = text))
            }
        }
        return out.sortedBy { it.timeMs }
    }
}
