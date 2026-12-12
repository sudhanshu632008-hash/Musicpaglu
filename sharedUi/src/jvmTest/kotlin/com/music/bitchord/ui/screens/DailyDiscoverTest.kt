package com.music.bitchord.ui.screens

import com.music.bitchord.data.model.HomeShelf
import com.music.bitchord.data.model.ShelfItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** "Your daily discover": which shelf it is, and the grey line on its cards. */
class DailyDiscoverTest {
    private val song = ShelfItem("Salve In The Mist", "Song • MYRNE • 220K plays", null, "abc", null)

    @Test fun theShelfIsKnownByItsTitleAndItsSongs() {
        assertTrue(HomeShelf("Your daily discover", listOf(song)).isDailyDiscover())
        assertFalse(HomeShelf("Your daily discover", listOf(song.copy(videoId = null, browseId = "VL1"))).isDailyDiscover())
        assertFalse(HomeShelf("Quick picks", listOf(song)).isDailyDiscover())
    }

    @Test fun theCardLineIsTheArtistAndThePlays() {
        assertEquals("MYRNE • 220K plays", discoverSubtitle("Song • MYRNE • 220K plays"))
        assertEquals("MYRNE & Shallou • 303K views", discoverSubtitle("Video • MYRNE & Shallou • 303K views"))
        assertEquals("Chris Christodoulou • 3.1M plays", discoverSubtitle("Chris Christodoulou • 3.1M plays"))
    }
}
