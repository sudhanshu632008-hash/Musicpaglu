package com.sudhanshu.musicpaglu.data.lyrics

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SongMatchTest {

    @Test
    fun exactAndBracketedMatchesPass() {
        assertTrue(
            SongMatch.matches(
                wantedTitle = "Tum Hi Ho (From \"Aashiqui 2\")",
                wantedArtist = "Arijit Singh",
                wantedDurationMs = 262_000L,
                title = "Tum Hi Ho",
                artist = "Arijit Singh, Mithoon",
                durationMs = 261_000L,
            ),
        )
    }

    @Test
    fun rejectsDifferentVersionEdits() {
        assertFalse(
            SongMatch.matches(
                wantedTitle = "Kesariya",
                wantedArtist = "Arijit Singh",
                wantedDurationMs = 268_000L,
                title = "Kesariya (Slowed + Reverb)",
                artist = "Arijit Singh",
                durationMs = 268_000L,
            ),
        )
        assertFalse(
            SongMatch.matches(
                wantedTitle = "Blinding Lights",
                wantedArtist = "The Weeknd",
                wantedDurationMs = 200_000L,
                title = "Blinding Lights (Acoustic Cover)",
                artist = "The Weeknd",
                durationMs = 200_000L,
            ),
        )
    }

    @Test
    fun rejectsShortTitleFalseContainment() {
        assertFalse(
            SongMatch.matches(
                wantedTitle = "Love",
                wantedArtist = "Kendrick Lamar",
                wantedDurationMs = 213_000L,
                title = "Love Story In The Rain Tonight",
                artist = "Kendrick Lamar",
                durationMs = 213_000L,
            ),
        )
    }

    @Test
    fun rejectsShortArtistTokenFalsePositive() {
        assertFalse(
            SongMatch.sharesArtist("AR Rahman", "A"),
        )
        assertFalse(
            SongMatch.sharesArtist("Pritam", "P"),
        )
        assertTrue(
            SongMatch.sharesArtist("Arijit Singh, Pritam", "Arijit Singh"),
        )
    }

    @Test
    fun rejectsDurationOutsideTolerance() {
        assertFalse(
            SongMatch.matches(
                wantedTitle = "Apna Bana Le",
                wantedArtist = "Arijit Singh",
                wantedDurationMs = 261_000L,
                title = "Apna Bana Le",
                artist = "Arijit Singh",
                durationMs = 275_000L,
            ),
        )
    }
}
