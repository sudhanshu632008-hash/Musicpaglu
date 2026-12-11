package com.music.bitchord.ui

import com.music.bitchord.data.playcount.PlayCountSource
import com.music.bitchord.ui.screens.PLAY_GLYPH
import com.music.bitchord.ui.screens.fullCount
import com.music.bitchord.ui.screens.playCountShown
import com.music.bitchord.ui.screens.playCountSubtitle
import org.junit.Assert.assertEquals
import org.junit.Test

/** A row's play count: the play glyph and the number, after the artist for YouTube's; the artist only where there is none. */
class PlayCountShownTest {
    @Test
    fun theWordPlaysIsLeftOff() {
        assertEquals("${PLAY_GLYPH}4.1M", playCountShown("4.1M plays"))
        assertEquals("${PLAY_GLYPH}262K", playCountShown("262K"))
        assertEquals("${PLAY_GLYPH}1,234", playCountShown("1,234 plays"))
    }

    @Test
    fun aCountInAnotherLanguageIsShownWhole() {
        assertEquals("${PLAY_GLYPH}4,8 Mio. Wiedergaben", playCountShown("4,8 Mio. Wiedergaben"))
    }

    @Test
    fun youTubeCountsComeAfterTheArtist() {
        assertEquals(
            "Porter Robinson · ${PLAY_GLYPH}4.1M",
            playCountSubtitle("${PLAY_GLYPH}4.1M", "Porter Robinson", PlayCountSource.YOUTUBE),
        )
        // Several artists stay as the row names them.
        assertEquals(
            "Porter Robinson, Madeon · ${PLAY_GLYPH}23M",
            playCountSubtitle("${PLAY_GLYPH}23M", "Porter Robinson, Madeon", PlayCountSource.YOUTUBE),
        )
        // No artist to name: the count alone.
        assertEquals("${PLAY_GLYPH}4.1M", playCountSubtitle("${PLAY_GLYPH}4.1M", "", PlayCountSource.YOUTUBE))
    }

    @Test
    fun spotifyCountsStandAlone() {
        assertEquals("${PLAY_GLYPH}4,123,456", playCountSubtitle("${PLAY_GLYPH}4,123,456", "Porter Robinson", PlayCountSource.SPOTIFY))
    }

    @Test
    fun theArtistOnlyWhereThereIsNoCount() {
        assertEquals("Andrew Prahlow", playCountSubtitle(null, "Andrew Prahlow", PlayCountSource.YOUTUBE))
        assertEquals("Andrew Prahlow", playCountSubtitle(null, "Andrew Prahlow", PlayCountSource.SPOTIFY))
        assertEquals("Andrew Prahlow", playCountSubtitle(null, "Andrew Prahlow", PlayCountSource.OFF))
    }

    @Test
    fun theRowSplitsTheArtistFromTheCount() {
        val line = playCountSubtitle("${PLAY_GLYPH}4.1M", "Porter Robinson", PlayCountSource.YOUTUBE)
        assertEquals("Porter Robinson · " to "4.1M", com.music.bitchord.ui.components.playCountAfterWords(line))
        assertEquals(null, com.music.bitchord.ui.components.playCountAfterWords("${PLAY_GLYPH}4.1M"))
        assertEquals(null, com.music.bitchord.ui.components.playCountAfterWords("Porter Robinson"))
    }

    @Test
    fun aSpotifyCountIsShownInFullInThePhonesGrouping() {
        assertEquals("4,123,456", fullCount(4_123_456L, java.util.Locale.US))
        assertEquals("4.123.456", fullCount(4_123_456L, java.util.Locale.GERMANY))
        assertEquals("238", fullCount(238L, java.util.Locale.US))
    }
}
