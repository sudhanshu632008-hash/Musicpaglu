package com.music.bitchord.data.sources

import android.util.Base64
import com.music.bitchord.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Built-in Tidal and Qobuz source implementation for Music Paglu, adapted from Laya's
 * lossless provider search & stream resolution pipeline.
 */
class LayaLosslessSource(
    override val config: SourceConfig,
) : MusicSource, SourceRegistry.ConfigBacked {

    override val configId: String get() = config.id
    override val kind: SourceKind get() = config.kind
    override val displayName: String get() = config.label.ifBlank { kind.label }

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun health(): SourceHealth = withContext(Dispatchers.IO) {
        runCatching {
            val probeUrl = when (kind) {
                SourceKind.QOBUZ -> "https://www.qobuz.com/api.json/0.2/track/search?query=test&limit=1"
                else -> "https://tidal.com/v1/search/tracks?query=test&limit=1&countryCode=US"
            }
            val reqBuilder = Request.Builder()
                .url(probeUrl)
                .header("User-Agent", "MusicPaglu/2.1.0 (Android)")
                .header("Accept", "application/json")
            if (kind == SourceKind.QOBUZ) {
                reqBuilder.header("X-App-Id", QOBUZ_WIDGET_APP_ID)
            } else {
                reqBuilder.header("x-tidal-token", TIDAL_CLIENT_ID)
            }
            client.newCall(reqBuilder.build()).execute().use { resp ->
                if (resp.code in 200..499) SourceHealth.Ok("${kind.label} ready")
                else SourceHealth.Rejected("HTTP ${resp.code}")
            }
        }.getOrElse { err ->
            SourceHealth.Rejected(err.message ?: "${kind.label} unreachable")
        }
    }

    override suspend fun search(
        query: String,
        limit: Int,
        waitForAll: Boolean,
        request: StreamRequest?,
    ): List<Song> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return@withContext emptyList()
        when (kind) {
            SourceKind.QOBUZ -> searchQobuz(cleanQuery, limit)
            else -> searchTidal(cleanQuery, limit)
        }
    }

    private fun searchTidal(query: String, limit: Int): List<Song> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://tidal.com/v1/search/tracks?query=$encoded&limit=${limit.coerceIn(1, 50)}&countryCode=US"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MusicPaglu/2.1.0 (Android)")
            .header("Accept", "application/json")
            .header("x-tidal-token", TIDAL_CLIENT_ID)
            .build()
        val raw = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            resp.body?.string().orEmpty()
        }
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return emptyList()
        val items = root["items"]?.jsonArray ?: return emptyList()
        return items.mapNotNull { el ->
            val obj = el.jsonObject
            val id = obj.str("id").ifBlank { return@mapNotNull null }
            val title = obj.str("title").ifBlank { return@mapNotNull null }
            val version = obj.str("version")
            val artist = obj["artists"]?.jsonArray
                ?.joinToString(", ") { it.jsonObject.str("name") }
                ?.ifBlank { null }
                ?: obj["artist"]?.jsonObject?.str("name")?.ifBlank { null }
                ?: "Unknown Artist"
            val album = obj["album"]?.jsonObject?.str("title")?.ifBlank { null }
            val cover = obj["album"]?.jsonObject?.str("cover")?.takeIf { it.isNotBlank() }
                ?.let { "https://resources.tidal.com/images/${it.replace('-', '/')}/640x640.jpg" }
            val durSec = obj["duration"]?.jsonPrimitive?.intOrNull
            Song(
                videoId = SourceRegistry.trackKey(config.id, id),
                title = if (version.isNotBlank()) "$title ($version)" else title,
                artist = artist,
                albumName = album,
                thumbnailUrl = cover,
                durationText = durSec?.let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" },
                sourceQuality = "FLAC",
                isExplicit = obj["explicit"]?.jsonPrimitive?.contentOrNull == "true",
            )
        }
    }

    private fun searchQobuz(query: String, limit: Int): List<Song> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://www.qobuz.com/api.json/0.2/track/search?query=$encoded&limit=${limit.coerceIn(1, 50)}&offset=0"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MusicPaglu/2.1.0 (Android)")
            .header("Accept", "application/json")
            .header("X-App-Id", QOBUZ_WIDGET_APP_ID)
            .build()
        val raw = client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            resp.body?.string().orEmpty()
        }
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return emptyList()
        val items = root["tracks"]?.jsonObject?.get("items")?.jsonArray ?: return emptyList()
        return items.mapNotNull { el ->
            val track = el.jsonObject
            if (track["streamable"]?.jsonPrimitive?.contentOrNull == "false") return@mapNotNull null
            val id = track.str("id").ifBlank { return@mapNotNull null }
            val title = track.str("title").ifBlank { return@mapNotNull null }
            val version = track.str("version")
            val album = track["album"] as? JsonObject
            val artist = (track["performer"] as? JsonObject)?.str("name")?.ifBlank { null }
                ?: (album?.get("artist") as? JsonObject)?.str("name")?.ifBlank { null }
                ?: "Unknown Artist"
            val cover = (album?.get("image") as? JsonObject)?.str("large")?.ifBlank { null }
            val durSec = track["duration"]?.jsonPrimitive?.intOrNull
            Song(
                videoId = SourceRegistry.trackKey(config.id, id),
                title = if (version.isNotBlank()) "$title ($version)" else title,
                artist = artist,
                albumName = album?.str("title")?.ifBlank { null },
                thumbnailUrl = cover,
                durationText = durSec?.let { "${it / 60}:${(it % 60).toString().padStart(2, '0')}" },
                sourceQuality = "HI-RES FLAC",
                isExplicit = track["parental_warning"]?.jsonPrimitive?.contentOrNull == "true",
            )
        }
    }

    override suspend fun stream(trackId: String, request: StreamRequest): SourceStream? = withContext(Dispatchers.IO) {
        // If a custom addon server URL is configured on this row, query standard `/stream` endpoint
        val base = config.baseUrl.trim().trimEnd('/')
        if (base.isNotBlank()) {
            val encodedId = URLEncoder.encode(trackId, "UTF-8")
            val req = Request.Builder()
                .url("$base/stream?trackId=$encodedId&provider=${kind.name.lowercase()}")
                .header("Accept", "application/json")
                .build()
            val bodyStr = runCatching {
                client.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) resp.body?.string() else null
                }
            }.getOrNull()
            if (!bodyStr.isNullOrBlank()) {
                val obj = runCatching { json.parseToJsonElement(bodyStr).jsonObject }.getOrNull()
                val directUrl = obj?.str("url")?.takeIf { it.isNotBlank() }
                    ?: obj?.str("download_url")?.takeIf { it.isNotBlank() }
                if (directUrl != null) {
                    return@withContext SourceStream(
                        url = directUrl,
                        format = StreamFormat(codec = "flac", label = "${kind.label} FLAC"),
                    )
                }
                val manifestB64 = obj?.get("data")?.let { it as? JsonObject }?.str("manifest").orEmpty()
                if (manifestB64.isNotBlank()) {
                    val decoded = runCatching { String(Base64.decode(manifestB64, Base64.DEFAULT)) }.getOrNull().orEmpty()
                    val mObj = runCatching { json.parseToJsonElement(decoded).jsonObject }.getOrNull()
                    val mUrl = mObj?.get("urls")?.jsonArray?.firstOrNull()?.jsonPrimitive?.contentOrNull
                    if (!mUrl.isNullOrBlank()) {
                        return@withContext SourceStream(
                            url = mUrl,
                            format = StreamFormat(codec = "flac", label = "${kind.label} FLAC"),
                        )
                    }
                }
            }
        }
        null
    }

    private fun JsonObject.str(key: String): String =
        (this[key] as? kotlinx.serialization.json.JsonPrimitive)?.contentOrNull.orEmpty()

    companion object {
        private const val TIDAL_CLIENT_ID = "txNoH4kkV41MfH25"
        private const val QOBUZ_WIDGET_APP_ID = "735532640"
    }
}
