package com.music.bitchord.ui.components

import androidx.compose.ui.graphics.Color
import com.music.bitchord.ui.PlaylistAddNotice
import com.music.bitchord.ui.playlistAddGlyph
import org.junit.Assert.assertEquals
import org.junit.Test

/** The marks toasts lead with: the green check for an add, the red trash can for a removal. */
class ToastGlyphTest {
    @Test
    fun greenAndRedEachInTheShadeForTheirGround() {
        assertEquals(Color(0xFF34C759), toastGlyphColor(ToastGlyph.ADDED, lightContainer = true))
        assertEquals(Color(0xFF30D158), toastGlyphColor(ToastGlyph.ADDED, lightContainer = false))
        assertEquals(Color(0xFFFF3B30), toastGlyphColor(ToastGlyph.REMOVED, lightContainer = true))
        assertEquals(Color(0xFFFF453A), toastGlyphColor(ToastGlyph.REMOVED, lightContainer = false))
    }

    @Test
    fun theCheckOnlyWhereSomethingWentIn() {
        assertEquals(ToastGlyph.ADDED, playlistAddGlyph(PlaylistAddNotice.ADDED_ONE))
        assertEquals(ToastGlyph.ADDED, playlistAddGlyph(PlaylistAddNotice.ADDED_MANY))
        assertEquals(ToastGlyph.NONE, playlistAddGlyph(PlaylistAddNotice.ALREADY_THERE))
        assertEquals(ToastGlyph.NONE, playlistAddGlyph(PlaylistAddNotice.FAILED))
    }

    @Test
    fun aToastHasNoMarkUnlessGivenOne() {
        assertEquals(ToastGlyph.NONE, replaceToast(null, 1, "Added to queue", ToastKind.CONFIRMATION, null, null, false).glyph)
    }
}
