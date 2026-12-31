package com.sudhanshu.musicpaglu.data

import com.sudhanshu.musicpaglu.data.lyrics.LyricLine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

enum class BestPartSource {
    HEATMAP,
    CHORUS,
    ESTIMATED,
}

data class BestPart(
    val startMs: Long,
    val source: BestPartSource,
)

/**
 * Finds the most replayed / best section of a song (BitChord-style).
 *
 * Priority order:
 * 1. YouTube "Most Replayed" heatmap peak via lightweight InnerTube `/youtubei/v1/next` JSON
 *    (`macroMarkersListEntity` / `heatMarkerRenderer`), delayed briefly so audio stream startup
 *    gets 100% network priority with zero playback latency impact.
 * 2. Synced lyrics chorus detection (explicit chorus/hook markers or repeated stanza).
 * 3. Guaranteed smart musical drop fallback (~28% of duration, snapped to nearest lyric line)
 *    so every song >= 30s has an accurate, usable Best Part jump.
 */
object BestPartFinder {
    private val heatmapCache = ConcurrentHashMap<String, Long>()
    private val heatmapMissed = ConcurrentHashMap.newKeySet<String>()

    private val fastClient by lazy {
        Http.client.newBuilder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .callTimeout(5, TimeUnit.SECONDS)
            .build()
    }

    private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

    // Modern YouTube InnerTube `/next` format: macroMarkersListEntity -> markers
    private val MACRO_MARKER_REGEX = Regex(
        """"startMillis"\s*:\s*"?(\d+)"?[^{}]{0,220}?"intensityScoreNormalized"\s*:\s*([0-9.]+)""",
    )
    private val MACRO_MARKER_REV_REGEX = Regex(
        """"intensityScoreNormalized"\s*:\s*([0-9.]+)[^{}]{0,220}?"startMillis"\s*:\s*"?(\d+)"?""",
    )

    // Legacy YouTube format: heatMarkerRenderer
    private val HEAT_MARKER_REGEX = Regex(
        """"timeRangeStartMillis"\s*:\s*"?(\d+)"?[^{}]{0,220}?"heatMarkerIntensityScoreNormalized"\s*:\s*([0-9.]+)""",
    )
    private val HEAT_MARKER_REV_REGEX = Regex(
        """"heatMarkerIntensityScoreNormalized"\s*:\s*([0-9.]+)[^{}]{0,220}?"timeRangeStartMillis"\s*:\s*"?(\d+)"?""",
    )

    private val SECTION_TAG_REGEX = Regex(
        """^\s*[\[(]?\s*(chorus|hook|drop|refrain|pre-chorus)\b""",
        RegexOption.IGNORE_CASE,
    )

    suspend fun find(
        videoId: String?,
        durationMs: Long,
        lyrics: List<LyricLine>,
        offline: Boolean,
    ): BestPart? {
        if (durationMs in 1L..29_999L) return null

        val cleanId = videoId?.takeIf { it.length == 11 && it.all { c -> c.isLetterOrDigit() || c == '_' || c == '-' } }

        // 1. YouTube "Most Replayed" heatmap peak (cached instantly, or fetched after brief delay so playback starts first)
        if (cleanId != null) {
            heatmapCache[cleanId]?.let { cachedMs ->
                if (durationMs <= 0L || cachedMs in 8_000L..(durationMs - 8_000L)) {
                    return BestPart(snapToLyricStart(cachedMs, lyrics), BestPartSource.HEATMAP)
                }
            }
            if (!offline && cleanId !in heatmapMissed) {
                // Let ExoPlayer / InnerTubeX resolve and start buffering the audio stream first.
                delay(500L)
                val peak = fetchHeatmapPeakMs(cleanId, durationMs)
                if (peak != null) {
                    heatmapCache[cleanId] = peak
                    return BestPart(snapToLyricStart(peak, lyrics), BestPartSource.HEATMAP)
                } else {
                    heatmapMissed.add(cleanId)
                }
            }
        }

        // 2. Synced lyrics chorus detection
        findChorusFromLyrics(lyrics, durationMs)?.let { chorusMs ->
            return BestPart(chorusMs, BestPartSource.CHORUS)
        }

        // 3. Guaranteed smart musical drop fallback (~28% of duration, clamped to 18s..68s)
        if (durationMs >= 30_000L) {
            val maxSafe = (durationMs - 12_000L).coerceAtLeast(15_000L)
            val rawTarget = (durationMs * 0.28).toLong().coerceIn(18_000L.coerceAtMost(maxSafe), 68_000L.coerceAtMost(maxSafe))
            return BestPart(snapToLyricStart(rawTarget, lyrics), BestPartSource.ESTIMATED)
        }
        return null
    }

    private suspend fun fetchHeatmapPeakMs(videoId: String, durationMs: Long): Long? = withContext(Dispatchers.IO) {
        runCatching {
            val payload = """{"context":{"client":{"clientName":"WEB","clientVersion":"2.20250101.00.00","hl":"en","gl":"US"}},"videoId":"$videoId"}"""
            val req = Request.Builder()
                .url("https://www.youtube.com/youtubei/v1/next?prettyPrint=false")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36")
                .header("Origin", "https://www.youtube.com")
                .header("X-YouTube-Client-Name", "1")
                .header("X-YouTube-Client-Version", "2.20250101.00.00")
                .post(payload.toRequestBody(JSON_MEDIA))
                .build()

            val body = fastClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                resp.body?.string()
            } ?: return@runCatching null

            val markers = parseMarkers(body)
            if (markers.size < 4) return@runCatching null

            val sorted = markers.sortedBy { it.first }
            val inferredDuration = if (durationMs > 0L) durationMs else (sorted.last().first + 5_000L)
            val minMs = maxOf(10_000L, (inferredDuration * 0.10).toLong())
            val maxMs = (inferredDuration - maxOf(12_000L, (inferredDuration * 0.12).toLong())).coerceAtLeast(minMs + 5_000L)

            var bestIdx = -1
            var bestScore = -1.0
            for (i in sorted.indices) {
                val (ms, score) = sorted[i]
                if (ms in minMs..maxMs && score > bestScore) {
                    bestScore = score
                    bestIdx = i
                }
            }
            if (bestIdx < 0 || bestScore < 0.40) return@runCatching null

            // Walk slightly backward (up to 2 buckets) to the rising edge of the peak so it
            // starts cleanly at the beginning of the chorus/drop rather than mid-phrase.
            var startIdx = bestIdx
            val threshold = bestScore * 0.72
            var steps = 0
            while (startIdx > 0 && steps < 2) {
                val prev = sorted[startIdx - 1]
                if (prev.first >= minMs && prev.second >= threshold) {
                    startIdx--
                    steps++
                } else {
                    break
                }
            }
            sorted[startIdx].first
        }.getOrNull()
    }

    private fun parseMarkers(json: String): List<Pair<Long, Double>> {
        val out = ArrayList<Pair<Long, Double>>(100)
        fun collect(regex: Regex, msGroup: Int, scoreGroup: Int) {
            if (out.isNotEmpty()) return
            for (m in regex.findAll(json)) {
                val ms = m.groupValues[msGroup].toLongOrNull() ?: continue
                val score = m.groupValues[scoreGroup].toDoubleOrNull() ?: continue
                out += ms to score
            }
        }
        collect(MACRO_MARKER_REGEX, 1, 2)
        collect(MACRO_MARKER_REV_REGEX, 2, 1)
        collect(HEAT_MARKER_REGEX, 1, 2)
        collect(HEAT_MARKER_REV_REGEX, 2, 1)
        return out
    }

    private fun snapToLyricStart(targetMs: Long, lyrics: List<LyricLine>): Long {
        if (lyrics.isEmpty()) return targetMs
        // Prefer a lyric line starting just before (up to 3.5s) or slightly after (up to 1.5s) the peak.
        val nearest = lyrics
            .filter { it.text.isNotBlank() && it.timeMs >= 8_000L && (it.timeMs - targetMs) in -3_500L..1_500L }
            .minByOrNull { abs(it.timeMs - targetMs) }
        return nearest?.timeMs ?: targetMs
    }

    private fun findChorusFromLyrics(lyrics: List<LyricLine>, durationMs: Long): Long? {
        if (lyrics.size < 4) return null
        val minStart = if (durationMs > 40_000L) maxOf(10_000L, (durationMs * 0.12).toLong()) else 8_000L
        val maxStart = if (durationMs > 30_000L) durationMs - 14_000L else Long.MAX_VALUE

        // 1. Explicit [Chorus] / [Hook] / [Drop] markers
        for (i in lyrics.indices) {
            val line = lyrics[i]
            if (line.timeMs in minStart..maxStart && SECTION_TAG_REGEX.containsMatchIn(line.text)) {
                val next = lyrics.getOrNull(i + 1)
                return if (next != null && next.timeMs in minStart..maxStart && next.text.isNotBlank()) {
                    next.timeMs
                } else {
                    line.timeMs
                }
            }
        }

        // 2. Repeated 2-line hook (much stronger chorus signal than a single ad-lib line)
        val normLines = lyrics.map { line ->
            val norm = line.text.lowercase()
                .replace(Regex("[^\\p{L}\\p{N}\\s]"), "")
                .replace(Regex("\\s+"), " ")
                .trim()
            line.timeMs to norm
        }
        val bigramCounts = HashMap<String, MutableList<Long>>()
        for (i in 0 until normLines.size - 1) {
            val (ms, a) = normLines[i]
            val (_, b) = normLines[i + 1]
            if (ms < minStart || ms > maxStart) continue
            if (a.length < 6 || b.length < 6) continue
            bigramCounts.getOrPut("$a|$b") { mutableListOf() }.add(ms)
        }
        val bestBigram = bigramCounts.entries
            .filter { it.value.size >= 2 }
            .maxWithOrNull(compareBy<Map.Entry<String, MutableList<Long>>> { it.value.size }.thenBy { -it.value.first() })
        if (bestBigram != null) return bestBigram.value.first()

        // 3. Fallback to most-repeated meaningful single line
        val counts = HashMap<String, MutableList<Long>>()
        for ((ms, norm) in normLines) {
            if (ms < minStart || ms > maxStart) continue
            if (norm.length < 10) continue
            counts.getOrPut(norm) { mutableListOf() }.add(ms)
        }
        val bestHook = counts.entries
            .filter { it.value.size >= 2 }
            .maxWithOrNull(compareBy<Map.Entry<String, MutableList<Long>>> { it.value.size }.thenBy { -it.value.first() })
        return bestHook?.value?.firstOrNull()
    }
}
