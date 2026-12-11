package com.music.bitchord

import com.music.bitchord.data.likedSet
import com.music.bitchord.data.model.LikeStatus
import org.junit.Assert.assertEquals
import org.junit.Test

/** Which songs a row marks as liked. */
class LikedSetTest {
    @Test
    fun everySourcesSongsAreLiked() {
        assertEquals(setOf("a", "b", "c"), likedSet(listOf(setOf("a", "b"), setOf("b", "c")), emptyMap()))
    }

    @Test
    fun thisSessionsRatingsWin() {
        val overrides = mapOf(
            "a" to LikeStatus.INDIFFERENT,
            "b" to LikeStatus.DISLIKE,
            "d" to LikeStatus.LIKE,
        )
        // Un-liked and disliked songs lose the mark; a song liked now gets it.
        assertEquals(setOf("c", "d"), likedSet(listOf(setOf("a", "b", "c")), overrides))
    }

    @Test
    fun withNothingKnownNothingIsLiked() {
        assertEquals(emptySet<String>(), likedSet(emptyList(), emptyMap()))
    }
}
