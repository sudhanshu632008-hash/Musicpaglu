package com.sudhanshu.musicpaglu.data

import android.content.Context
import com.sudhanshu.musicpaglu.data.model.Song
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class FavoriteArtist(
    val browseId: String,
    val name: String,
    val thumbnailUrl: String? = null,
)

/**
 * Persistent store for the listener's Favorite Artists picker.
 *
 * Activated from the Queue's style chips ("Favorite Artists", id [AUTOPLAY_STYLE_ID]),
 * so [com.sudhanshu.musicpaglu.playback.loadAutoplayTracks] plays songs from the
 * selected artists only when that chip is chosen.
 */
object FavoriteArtistsStore {
    const val AUTOPLAY_STYLE_ID = "favorite_artists"
    const val AUTOPLAY_STYLE_LABEL = "Favorite Artists"

    private const val PREFS = "favorite_artists_prefs"
    private const val KEY_ARTISTS = "artists_json"

    @Volatile
    private var loaded = false

    private val _artists = MutableStateFlow<List<FavoriteArtist>>(emptyList())
    val artists: StateFlow<List<FavoriteArtist>> = _artists.asStateFlow()

    @Synchronized
    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_ARTISTS, null)
        if (!raw.isNullOrBlank()) {
            _artists.value = runCatching {
                val arr = JSONArray(raw)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val id = o.optString("id").takeIf { it.isNotBlank() } ?: continue
                        val name = o.optString("name").takeIf { it.isNotBlank() } ?: continue
                        val thumb = o.optString("thumb").takeIf { it.isNotBlank() }
                        add(FavoriteArtist(browseId = id, name = name, thumbnailUrl = thumb))
                    }
                }
            }.getOrDefault(emptyList())
        }
    }

    fun isSelected(browseId: String): Boolean = _artists.value.any { it.browseId == browseId }

    fun toggle(context: Context, artist: FavoriteArtist) {
        ensureLoaded(context)
        val current = _artists.value
        val next = if (current.any { it.browseId == artist.browseId }) {
            current.filterNot { it.browseId == artist.browseId }
        } else {
            current + artist
        }
        _artists.value = next
        persistArtists(context, next)
    }

    fun remove(context: Context, browseId: String) {
        ensureLoaded(context)
        val next = _artists.value.filterNot { it.browseId == browseId }
        _artists.value = next
        persistArtists(context, next)
    }

    fun matchesSong(song: Song): Boolean {
        val selected = _artists.value
        if (selected.isEmpty()) return false
        val songArtist = song.artist.lowercase()
        val songTitle = song.title.lowercase()
        return selected.any { artist ->
            val needle = artist.name.trim().lowercase()
            needle.length >= 2 && (songArtist.contains(needle) || songTitle.contains(needle))
        }
    }

    private fun persistArtists(context: Context, list: List<FavoriteArtist>) {
        val arr = JSONArray()
        for (a in list) {
            arr.put(
                JSONObject().apply {
                    put("id", a.browseId)
                    put("name", a.name)
                    if (!a.thumbnailUrl.isNullOrBlank()) put("thumb", a.thumbnailUrl)
                },
            )
        }
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ARTISTS, arr.toString())
            .apply()
    }
}
