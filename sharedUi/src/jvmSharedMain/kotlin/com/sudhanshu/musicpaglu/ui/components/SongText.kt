package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sudhanshu.musicpaglu.data.model.Song

@Composable
fun Modifier.thumbnailBorder(shape: Shape): Modifier =
    if (com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme()) {
        val p = com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette()
        this.border(
            width = com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens.BorderStandard,
            color = p.border,
            shape = shape,
        )
    } else {
        this.border(
            width = THUMBNAIL_BORDER_WIDTH,
            color = thumbnailBorderColor(),
            shape = shape,
        )
    }

/** The hairline [thumbnailBorder] draws, for a cover that draws its own. */
val THUMBNAIL_BORDER_WIDTH = 1.dp

/** The colour of [thumbnailBorder]'s hairline. */
@Composable
fun thumbnailBorderColor(): Color =
    if (com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme()) {
        com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette().border
    } else if (isSystemInDarkTheme()) {
        Color.White.copy(alpha = 0.15f)
    } else {
        Color.Black.copy(alpha = 0.15f)
    }

/** A song title with the catalogue-standard outlined E for explicit audio. */
@Composable
fun ExplicitSongTitle(
    song: Song,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (song.isExplicit == true) {
            val nb = com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme()
            val nbP = if (nb) com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette() else null
            Text(
                text = "E",
                style = MaterialTheme.typography.labelSmall,
                color = nbP?.onAccentYellow ?: color,
                modifier = Modifier
                    .then(
                        if (nbP != null) {
                            Modifier
                                .border(1.5.dp, nbP.border, RoundedCornerShape(2.dp))
                        } else {
                            Modifier.border(1.dp, color.copy(alpha = 0.72f), RoundedCornerShape(2.dp))
                        },
                    )
                    .then(
                        if (nbP != null) {
                            Modifier.background(nbP.accentYellow, RoundedCornerShape(2.dp))
                        } else {
                            Modifier
                        },
                    )
                    .padding(horizontal = 4.dp),
            )
            Spacer(Modifier.width(6.dp))
        }
        Text(
            text = song.title,
            style = style,
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
}
