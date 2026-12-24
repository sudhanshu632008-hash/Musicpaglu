package com.sudhanshu.musicpaglu

import androidx.compose.ui.graphics.Color
import com.sudhanshu.musicpaglu.data.settings.AppFont
import com.sudhanshu.musicpaglu.data.settings.AppStyle
import com.sudhanshu.musicpaglu.data.settings.DialSettings
import com.sudhanshu.musicpaglu.data.settings.DialTileStyle
import com.sudhanshu.musicpaglu.data.settings.MiniPlayerShape
import com.sudhanshu.musicpaglu.data.settings.PlayerLayout
import com.sudhanshu.musicpaglu.data.settings.PlayerStyle
import com.sudhanshu.musicpaglu.data.settings.PlayerTheme
import com.sudhanshu.musicpaglu.data.settings.ProgressBarStyle
import com.sudhanshu.musicpaglu.data.settings.QuickTheme
import com.sudhanshu.musicpaglu.data.settings.QuickThemes
import com.sudhanshu.musicpaglu.data.settings.ThemeMode
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistDarkPalette
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistLightPalette
import com.sudhanshu.musicpaglu.ui.theme.brutalContentOn
import com.sudhanshu.musicpaglu.ui.theme.brutalContrastRatio
import com.sudhanshu.musicpaglu.ui.theme.brutalReadablePage
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistColorScheme
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPaletteFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Verifies the Neo-Brutalist (BETA) Quick Theme preset, exact user-specified
 * light/dark palette tokens, unlocked Player Style & Layout options,
 * WCAG 7:1 album-art-adaptive backgrounds, and non-interference with existing themes.
 */
class NeoBrutalistThemeTest {

    @Test
    fun neoBrutalistIsSeparateBetaQuickThemeAndNotDefault() {
        val entries = QuickTheme.entries
        assertTrue(QuickTheme.NEO_BRUTALIST in entries)
        assertEquals(QuickTheme.DEFAULT, entries.first())
        assertNotEquals(QuickThemes.values(QuickTheme.DEFAULT), QuickThemes.values(QuickTheme.NEO_BRUTALIST))
        assertNotEquals(QuickThemes.values(QuickTheme.APPLE), QuickThemes.values(QuickTheme.NEO_BRUTALIST))
        assertNotEquals(QuickThemes.values(QuickTheme.GOOGLE), QuickThemes.values(QuickTheme.NEO_BRUTALIST))
    }

    @Test
    fun neoBrutalistPresetMatchesItselfAndUsesFastStaticFont() {
        val values = QuickThemes.values(QuickTheme.NEO_BRUTALIST)
        assertEquals(QuickTheme.NEO_BRUTALIST, QuickThemes.matching(values))
        assertEquals(ThemeMode.SYSTEM, values.themeMode)
        assertEquals(AppFont.CLASSIC, values.appFont)
        assertEquals(AppStyle.SOLID, values.appStyle)
        assertEquals(PlayerStyle.SOLID, values.playerStyle)
        assertEquals(ProgressBarStyle.PLAIN, values.progressBar)
        assertEquals(MiniPlayerShape.SQUARED, values.miniPlayerShape)
        assertEquals(DialTileStyle.EDGE, values.dialTileStyle)
        assertEquals(PlayerLayout.YT_MUSIC, values.playerLayout)
        assertEquals(PlayerTheme.COLOR, values.playerTheme)
        assertFalse(values.ambientBackground)
        assertTrue(values.ambientFollowsArtwork)
    }

    @Test
    fun allPlayerLayoutsAndStylesRemainSelectableInsideNeoBrutalist() {
        val base = QuickThemes.values(QuickTheme.NEO_BRUTALIST)
        assertTrue(QuickThemes.freePlayerLayout(QuickTheme.NEO_BRUTALIST))
        assertTrue(QuickThemes.freePlayerStyle(QuickTheme.NEO_BRUTALIST))
        assertTrue(QuickThemes.freeProgressBar(QuickTheme.NEO_BRUTALIST))
        assertTrue(QuickThemes.freeThemeMode(QuickTheme.NEO_BRUTALIST))
        assertTrue(QuickThemes.freeDynamicAccent(QuickTheme.NEO_BRUTALIST))
        assertFalse(QuickThemes.heldMiniShape(QuickTheme.NEO_BRUTALIST))

        for (layout in PlayerLayout.entries) {
            assertEquals(
                "Layout $layout should stay in Neo-Brutalist",
                QuickTheme.NEO_BRUTALIST,
                QuickThemes.active(QuickTheme.NEO_BRUTALIST.name, base.copy(playerLayout = layout)),
            )
        }
        for (style in PlayerStyle.entries) {
            assertEquals(
                "PlayerStyle $style should stay in Neo-Brutalist",
                QuickTheme.NEO_BRUTALIST,
                QuickThemes.active(QuickTheme.NEO_BRUTALIST.name, base.copy(playerStyle = style)),
            )
        }
        for (bar in ProgressBarStyle.entries) {
            assertEquals(
                "ProgressBarStyle $bar should stay in Neo-Brutalist",
                QuickTheme.NEO_BRUTALIST,
                QuickThemes.active(QuickTheme.NEO_BRUTALIST.name, base.copy(progressBar = bar)),
            )
        }
    }

    @Test
    fun modifyingAppStyleExitsNeoBrutalistWithoutBreakingOtherThemes() {
        val base = QuickThemes.values(QuickTheme.NEO_BRUTALIST)
        val mutated = base.copy(appStyle = AppStyle.GLASS)
        assertNull(QuickThemes.matching(mutated))
        assertEquals(QuickTheme.DEFAULT, QuickThemes.matching(QuickThemes.values(QuickTheme.DEFAULT)))
        assertEquals(QuickTheme.APPLE, QuickThemes.matching(QuickThemes.values(QuickTheme.APPLE)))
        assertEquals(QuickTheme.GOOGLE, QuickThemes.matching(QuickThemes.values(QuickTheme.GOOGLE)))
    }

    @Test
    fun exactUserSpecifiedLightAndDarkHexPalettes() {
        val light = neoBrutalistPaletteFor(dark = false)
        assertEquals(Color(0xFFF5F0E6), light.canvas)
        assertEquals(Color(0xFFFFFDF6), light.surface)
        assertEquals(Color(0xFF171717), light.ink)
        assertEquals(Color(0xFF55514A), light.inkMuted)
        assertEquals(Color(0xFF3155E7), light.accentCobalt)
        assertEquals(Color(0xFFF5D547), light.accentYellow)
        assertEquals(Color(0xFFFF705F), light.accentCoral)
        assertEquals(Color(0xFF70C98B), light.accentGreen)
        assertEquals(Color(0xFF171717), light.border)

        val dark = neoBrutalistPaletteFor(dark = true)
        assertEquals(Color(0xFF151515), dark.canvas)
        assertEquals(Color(0xFF222222), dark.surface)
        assertEquals(Color(0xFF2B2B2B), dark.surfaceMuted)
        assertEquals(Color(0xFFFFF8E9), dark.ink)
        assertEquals(Color(0xFFC2BBAE), dark.inkMuted)
        assertEquals(Color(0xFF6683FF), dark.accentCobalt)
        assertEquals(Color(0xFFF5D547), dark.accentYellow)
        assertEquals(Color(0xFFFF8070), dark.accentCoral)
        assertEquals(Color(0xFFF5F0E6), dark.border)
    }

    @Test
    fun lightAndDarkPalettesMaintainStrongFourAccentContrast() {
        val light = neoBrutalistPaletteFor(dark = false)
        val dark = neoBrutalistPaletteFor(dark = true)
        assertEquals(NeoBrutalistLightPalette, light)
        assertEquals(NeoBrutalistDarkPalette, dark)

        assertTrue(brutalContrastRatio(light.canvas, light.ink) >= 12f)
        assertTrue(brutalContrastRatio(dark.canvas, dark.ink) >= 12f)
        assertTrue(brutalContrastRatio(light.accentYellow, light.onAccentYellow) >= 10f)
        assertTrue(brutalContrastRatio(light.accentGreen, light.onAccentGreen) >= 7.5f)
        assertTrue(brutalContrastRatio(light.accentCoral, light.onAccentCoral) >= 5.5f)
        assertTrue(brutalContrastRatio(light.accentCobalt, light.onAccentCobalt) >= 5f)

        val lightScheme = neoBrutalistColorScheme(dark = false)
        val darkScheme = neoBrutalistColorScheme(dark = true)
        assertEquals(light.canvas, lightScheme.background)
        assertEquals(dark.canvas, darkScheme.background)
        assertEquals(light.accentYellow, lightScheme.primaryContainer)
        assertEquals(light.accentGreen, lightScheme.secondaryContainer)
        assertEquals(light.accentCoral, lightScheme.tertiaryContainer)
        assertEquals(dark.accentYellow, darkScheme.primaryContainer)
        assertEquals(dark.accentGreen, darkScheme.secondaryContainer)
    }

    @Test
    fun albumAdaptiveReadablePageGuaranteesWcagSevenToOneContrast() {
        val sampleAlbumCovers = listOf(
            Color.Black,
            Color.White,
            Color(0xFFFF0000),
            Color(0xFF00FF00),
            Color(0xFF0000FF),
            Color(0xFFFFFF00),
            Color(0xFF8B1E3F),
            Color(0xFF1A936F),
        )
        for (dark in listOf(false, true)) {
            val ink = neoBrutalistPaletteFor(dark).ink
            for (cover in sampleAlbumCovers) {
                val page = brutalReadablePage(cover, dark)
                val ratio = brutalContrastRatio(page, ink)
                assertTrue("Expected >= 7.0 contrast for cover=$cover dark=$dark, got $ratio", ratio >= 7f)
            }
        }
        assertEquals(NeoBrutalistLightPalette.ink, brutalContentOn(NeoBrutalistLightPalette.accentYellow))
        assertEquals(NeoBrutalistDarkPalette.ink, brutalContentOn(Color(0xFF171717)))
    }

    @Test
    fun defaultNeoBrutalistFlagStartsDisabled() {
        assertFalse(DialSettings.neoBrutalistTheme.value)
        assertNotEquals(QuickTheme.NEO_BRUTALIST, QuickThemes.matching(QuickThemes.values(QuickTheme.DEFAULT)))
    }

    @Test
    fun lightAndDarkSurfacesDrawersPopupsAndAccentsGuaranteeWcagContrast() {
        for (dark in listOf(false, true)) {
            val p = neoBrutalistPaletteFor(dark)
            // Main canvas, popup/drawer cards, and muted surfaces (prevents white-on-cream/white-on-white regressions)
            assertTrue("canvas/ink contrast (dark=$dark)", brutalContrastRatio(p.canvas, p.ink) >= 12f)
            assertTrue("surface/ink contrast (dark=$dark)", brutalContrastRatio(p.surface, p.ink) >= 12f)
            assertTrue("surface/inkMuted contrast (dark=$dark)", brutalContrastRatio(p.surface, p.inkMuted) >= 5.5f)
            assertTrue("surfaceMuted/ink contrast (dark=$dark)", brutalContrastRatio(p.surfaceMuted, p.ink) >= 10f)
            // Accent buttons, lifted Acid Yellow queue card, and drawer active rows/badges
            assertTrue("accentYellow/onAccentYellow contrast (dark=$dark)", brutalContrastRatio(p.accentYellow, p.onAccentYellow) >= 10f)
            assertTrue("accentCobalt/onAccentCobalt contrast (dark=$dark)", brutalContrastRatio(p.accentCobalt, p.onAccentCobalt) >= 4.5f)
            assertTrue("accentCoral/onAccentCoral contrast (dark=$dark)", brutalContrastRatio(p.accentCoral, p.onAccentCoral) >= 4.5f)
            assertTrue("accentMint/onAccentMint contrast (dark=$dark)", brutalContrastRatio(p.accentMint, p.onAccentMint) >= 7.0f)
        }
    }
}
