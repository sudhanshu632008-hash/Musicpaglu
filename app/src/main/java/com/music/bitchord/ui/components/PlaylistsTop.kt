package com.music.bitchord.ui.components

import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.data.settings.AppSettings
import com.music.bitchord.data.settings.CustomizationSettings
import com.music.bitchord.data.settings.GridSize
import com.music.bitchord.data.settings.rememberPlaylistsGridSize
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.spotify_logo
import com.music.bitchord.ui.icons.BitChordIcons

/**
 * The Playlists page's top right, where the ⋯ goes on the other pages: the
 * grid's thumbnail size, one tap switching between small (three across on a
 * phone) and large (two across); the glyph shows the layout a tap gives. With
 * Spotify signed in, Spotify's own page of the account's playlists is here too.
 */

/** Whether Spotify is signed in: its web player cookie is there. */
@Composable
fun spotifySignedIn(): Boolean = AppSettings.spotifySpdcToken.collectAsStateWithLifecycle().value.isNotBlank()

/** The buttons themselves: Spotify (signed in only) left of the columns toggle. */
@Composable
fun PlaylistsTopActions(onSpotify: () -> Unit) {
    val ink = MaterialTheme.colorScheme.onSurface
    val haptics = com.music.bitchord.ui.haptics.rememberHaptics()
    if (spotifySignedIn()) {
        IconButton(onClick = onSpotify) {
            Icon(
                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.spotify_logo),
                contentDescription = stringResource(R.string.spotify),
                tint = ink,
                modifier = Modifier.size(22.dp),
            )
        }
    }
    val next = rememberPlaylistsGridSize().other
    IconButton(onClick = {
        haptics.play(com.music.bitchord.ui.haptics.Haptic.Select)
        CustomizationSettings.setPlaylistsGridColumns(next.columns)
    }) {
        // The layout a tap gives: four big squares for large, nine small ones for small.
        androidx.compose.animation.Crossfade(targetState = next, label = "gridSize") { target ->
            Icon(
                if (target == GridSize.LARGE) BitChordIcons.GridView else androidx.compose.material.icons.Icons.Rounded.Apps,
                contentDescription = stringResource(
                    if (target == GridSize.LARGE) R.string.grid_show_large else R.string.grid_show_small,
                ),
                tint = ink,
            )
        }
    }
}
