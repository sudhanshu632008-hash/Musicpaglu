package com.sudhanshu.musicpaglu.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudhanshu.musicpaglu.R
import com.sudhanshu.musicpaglu.data.settings.QuickTheme
import com.sudhanshu.musicpaglu.data.settings.QuickThemes
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistDarkPalette
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistLightPalette
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistShadow
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistSurface
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTactilePress
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme

private val StandardQuickThemes = listOf(
    QuickTheme.DEFAULT,
    QuickTheme.APPLE,
    QuickTheme.GOOGLE,
)

/**
 * Quick Themes, at the top of Appearance: Default, Apple and Google in the
 * tabs, each setting the look of the whole app in one tap (see [QuickThemes]);
 * below them the Neo Brutalist (BETA) preview card, and under that Custom, the
 * listener's own, with Save to its right. Custom is picked whenever no preset is
 * (picked, or one of a preset's settings changed), and the tabs then show none;
 * Save keeps the settings as they are as the Custom theme, which picking Custom
 * again brings back.
 */
@Composable
internal fun QuickThemesRow(title: String) {
    val active = activeQuickTheme()
    val isNeoBrutalist = neoBrutalistTheme()
    val context = LocalContext.current
    val savedText = stringResource(R.string.saved_as_custom_theme)
    Column {
        SettingsRow(
            icon = Icons.Rounded.Palette,
            title = title,
            subtitle = stringResource(R.string.quick_themes_subtitle),
        )
        SegmentedControl(
            options = listOf(
                stringResource(R.string.player_theme_default),
                stringResource(R.string.quick_theme_apple),
                stringResource(R.string.quick_theme_google),
            ),
            selectedIndex = active?.let { StandardQuickThemes.indexOf(it) } ?: -1,
            onSelect = { QuickThemes.select(StandardQuickThemes[it]) },
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 10.dp),
        )
        NeoBrutalistQuickThemeCard(
            selected = active == QuickTheme.NEO_BRUTALIST,
            onSelect = { QuickThemes.select(QuickTheme.NEO_BRUTALIST) },
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 10.dp),
        )
        Row(
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // The same control as the tabs above, with one option: its track,
            // its thumb when Custom is the theme, its words.
            SegmentedControl(
                options = listOf(stringResource(R.string.eq_preset_custom)),
                selectedIndex = if (active == null) 0 else -1,
                onSelect = { QuickThemes.selectCustom() },
                modifier = Modifier.weight(1f),
            )
            // Saves the look as it is now as Custom, from any theme (a preset's own settings
            // included), and picks Custom. In the Google theme, its second accent (as its mini
            // player wears it); in every other theme, monochrome: a neutral fill in the page's ink.
            val google = active == QuickTheme.GOOGLE
            val scheme = MaterialTheme.colorScheme
            val googleFill = if (google) com.sudhanshu.musicpaglu.ui.player.rememberSecondaryAccentTone().copy(alpha = 1f) else null
            val (fill, ink) = remember(googleFill, scheme.onSurface) {
                quickThemeSaveColors(googleFill, scheme.onSurface)
            }
            val nbPalette = if (isNeoBrutalist) neoBrutalistPalette() else null
            val saveFill = nbPalette?.accentYellow ?: fill
            val saveInk = nbPalette?.onAccentYellow ?: ink
            val saveModifier = if (nbPalette != null) {
                Modifier
                    .neoBrutalistShadow(
                        offset = NeoBrutalistTokens.ShadowCompact,
                        color = nbPalette.shadow,
                        cornerRadius = NeoBrutalistTokens.CornerCard,
                    )
                    .border(
                        width = NeoBrutalistTokens.BorderStandard,
                        color = nbPalette.border,
                        shape = NeoBrutalistTokens.ControlShape,
                    )
            } else {
                Modifier
            }
            FilledTonalButton(
                modifier = saveModifier,
                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = saveFill,
                    contentColor = saveInk,
                    disabledContainerColor = saveFill.copy(alpha = 0.32f),
                    disabledContentColor = saveInk.copy(alpha = 0.6f),
                ),
                onClick = {
                    QuickThemes.saveAsCustom()
                    com.sudhanshu.musicpaglu.ui.components.DialToast.makeText(context, savedText, Toast.LENGTH_SHORT, com.sudhanshu.musicpaglu.ui.components.ToastGlyph.DONE).show()
                },
                enabled = true,
                shape = if (isNeoBrutalist) NeoBrutalistTokens.ControlShape else RoundedCornerShape(50),
            ) {
                Text(
                    text = stringResource(R.string.save),
                    fontWeight = if (isNeoBrutalist) FontWeight.ExtraBold else FontWeight.Medium,
                )
            }
        }
    }
}

/**
 * Tactile preview card for the experimental Neo Brutalist (BETA) Quick Theme.
 * Renders a miniature architectural swatch of the palette (warm cream / studio
 * charcoal, deep ink border, Cobalt Blue & Acid Yellow blocks, hard offset shadow)
 * so the user sees its exact visual identity before selecting it.
 */
@Composable
private fun NeoBrutalistQuickThemeCard(
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val darkSurface = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val preview = if (darkSurface) NeoBrutalistDarkPalette else NeoBrutalistLightPalette
    val interaction = remember { MutableInteractionSource() }
    val cardFill = if (selected) preview.surface else preview.canvas
    val shadowOffset = if (selected) NeoBrutalistTokens.ShadowStandard else NeoBrutalistTokens.ShadowCompact

    Row(
        modifier = modifier
            .fillMaxWidth()
            .neoBrutalistTactilePress(interaction, pressShift = 2.dp)
            .neoBrutalistSurface(
                fill = cardFill,
                borderColor = preview.border,
                shadowColor = if (selected) preview.heroShadow else preview.shadow,
                borderWidth = if (selected) NeoBrutalistTokens.BorderHeavy else NeoBrutalistTokens.BorderStandard,
                shadowOffset = shadowOffset,
                cornerRadius = NeoBrutalistTokens.CornerCard,
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Miniature Neo-Brutalist UI preview swatch
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 38.dp)
                .neoBrutalistSurface(
                    fill = preview.canvas,
                    borderColor = preview.border,
                    shadowColor = preview.shadow,
                    borderWidth = 1.5.dp,
                    shadowOffset = 2.dp,
                    cornerRadius = 2.dp,
                )
                .padding(4.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(preview.accentCobalt, RoundedCornerShape(1.dp))
                            .border(1.dp, preview.border, RoundedCornerShape(1.dp)),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(4.dp)
                                .background(preview.ink),
                        )
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(3.dp)
                                .background(preview.accentCoral),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(preview.accentYellow, RoundedCornerShape(1.dp))
                        .border(1.dp, preview.border, RoundedCornerShape(1.dp)),
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = stringResource(R.string.quick_theme_neo_brutalist),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = (-0.2).sp,
                    ),
                    color = preview.ink,
                )
                // Always draw the Neo-Brutalist BETA tag cleanly on the card
                Text(
                    text = stringResource(R.string.beta).uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 0.8.sp,
                    ),
                    color = preview.onAccentYellow,
                    modifier = Modifier
                        .clip(NeoBrutalistTokens.ChipShape)
                        .background(preview.accentYellow)
                        .border(1.5.dp, preview.border, NeoBrutalistTokens.ChipShape)
                        .padding(horizontal = 5.dp, vertical = 1.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = "Hard shadows, bold borders, sharp geometry",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = preview.inkMuted,
                maxLines = 1,
            )
        }

        // Tactile selection stamp
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(NeoBrutalistTokens.ChipShape)
                .background(if (selected) preview.accentYellow else preview.surfaceMuted)
                .border(
                    width = NeoBrutalistTokens.BorderThin,
                    color = preview.border,
                    shape = NeoBrutalistTokens.ChipShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = preview.onAccentYellow,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * The Save button's fill and ink: in the Google theme its second accent
 * ([googleFill]) with the ink that reads on it; otherwise ([googleFill] null)
 * monochrome, a light wash of the page's ink ([onSurface], as a pure grey) with that ink on it,
 * so no accent shows in fill, words or ripple. Pure, for the tests.
 */
internal fun quickThemeSaveColors(
    googleFill: Color?,
    onSurface: Color,
): Pair<Color, Color> =
    if (googleFill != null) {
        googleFill to com.sudhanshu.musicpaglu.ui.player.tonalInk(googleFill)
    } else {
        // The page's ink as a pure grey (a Vibrant theme's ink carries a tint of its accent).
        val grey = if (onSurface.luminance() > 0.5f) Color.White else MONO_DARK_INK
        grey.copy(alpha = SAVE_MONO_FILL_ALPHA) to grey
    }

/** The monochrome ink on a light page. */
private val MONO_DARK_INK = Color(0xFF1C1C1C)

/** How strong the monochrome Save's wash of the page's ink is. */
internal const val SAVE_MONO_FILL_ALPHA = 0.12f
