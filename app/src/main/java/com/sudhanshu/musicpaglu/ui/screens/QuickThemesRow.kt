package com.sudhanshu.musicpaglu.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sudhanshu.musicpaglu.R
import com.sudhanshu.musicpaglu.data.settings.QuickTheme
import com.sudhanshu.musicpaglu.data.settings.QuickThemes
import com.sudhanshu.musicpaglu.ui.components.ObsidianTokens

/**
 * Quick Themes, at the top of Appearance: Default, Apple, Google, and
 * Obsidian Ripple (Beta) — each reshaping the entire app in one tap
 * (see [QuickThemes]); under them Custom, with Save to its right.
 */
@Composable
internal fun QuickThemesRow(title: String) {
    val active = activeQuickTheme()
    val context = LocalContext.current
    val savedText = stringResource(R.string.saved_as_custom_theme)
    val topThemes = listOf(QuickTheme.DEFAULT, QuickTheme.APPLE, QuickTheme.GOOGLE)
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
            selectedIndex = active?.let { topThemes.indexOf(it) } ?: -1,
            onSelect = { QuickThemes.select(topThemes[it]) },
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 10.dp),
        )

        // Signature 4th Full-App UI Style: Obsidian Ripple (Beta)
        val obsidianSelected = active == QuickTheme.OBSIDIAN
        val pressSource = remember { MutableInteractionSource() }
        val pressed by pressSource.collectIsPressedAsState()
        val cardScale by animateFloatAsState(
            targetValue = when {
                pressed -> 0.97f
                obsidianSelected -> 1.01f
                else -> 1f
            },
            animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
            label = "obsidianCardScale",
        )
        val cardBg by animateColorAsState(
            targetValue = if (obsidianSelected) ObsidianTokens.SurfaceElevated else ObsidianTokens.Surface,
            label = "obsidianCardBg",
        )
        val cardBorder by animateColorAsState(
            targetValue = if (obsidianSelected) ObsidianTokens.Amber else ObsidianTokens.Rim,
            label = "obsidianCardBorder",
        )
        val obsidianAppliedText = stringResource(R.string.quick_theme_obsidian_applied)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = ROW_INSET, end = ROW_INSET, bottom = 10.dp)
                .graphicsLayer {
                    scaleX = cardScale
                    scaleY = cardScale
                }
                .clip(RoundedCornerShape(16.dp))
                .background(cardBg)
                .border(
                    width = if (obsidianSelected) 1.5.dp else 0.75.dp,
                    color = cardBorder,
                    shape = RoundedCornerShape(16.dp),
                )
                .clickable(
                    interactionSource = pressSource,
                    indication = null,
                ) {
                    QuickThemes.select(QuickTheme.OBSIDIAN)
                    com.sudhanshu.musicpaglu.ui.components.DialToast.makeText(
                        context,
                        obsidianAppliedText,
                        Toast.LENGTH_SHORT,
                        com.sudhanshu.musicpaglu.ui.components.ToastGlyph.DONE,
                    ).show()
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ObsidianTokens.AmberDim)
                    .border(0.75.dp, ObsidianTokens.SpecularRim, CircleShape),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = ObsidianTokens.Amber,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.quick_theme_obsidian),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = ObsidianTokens.InkPrimary,
                )
                Text(
                    text = stringResource(R.string.quick_theme_obsidian_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = ObsidianTokens.InkSecondary,
                )
            }
            if (obsidianSelected) {
                Spacer(Modifier.width(8.dp))
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(ObsidianTokens.Amber),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = stringResource(R.string.selected),
                        tint = ObsidianTokens.Void,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SegmentedControl(
                options = listOf(stringResource(R.string.eq_preset_custom)),
                selectedIndex = if (active == null) 0 else -1,
                onSelect = { QuickThemes.selectCustom() },
                modifier = Modifier.weight(1f),
            )
            val google = active == QuickTheme.GOOGLE
            val scheme = androidx.compose.material3.MaterialTheme.colorScheme
            val googleFill = if (google) com.sudhanshu.musicpaglu.ui.player.rememberSecondaryAccentTone().copy(alpha = 1f) else null
            val (fill, ink) = androidx.compose.runtime.remember(googleFill, scheme.onSurface) {
                quickThemeSaveColors(googleFill, scheme.onSurface)
            }
            FilledTonalButton(
                colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                    containerColor = fill,
                    contentColor = ink,
                    disabledContainerColor = fill.copy(alpha = 0.32f),
                    disabledContentColor = ink.copy(alpha = 0.6f),
                ),
                onClick = {
                    QuickThemes.saveAsCustom()
                    com.sudhanshu.musicpaglu.ui.components.DialToast.makeText(context, savedText, Toast.LENGTH_SHORT, com.sudhanshu.musicpaglu.ui.components.ToastGlyph.DONE).show()
                },
                enabled = true,
                shape = RoundedCornerShape(50),
            ) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

internal fun quickThemeSaveColors(
    googleFill: androidx.compose.ui.graphics.Color?,
    onSurface: androidx.compose.ui.graphics.Color,
): Pair<androidx.compose.ui.graphics.Color, androidx.compose.ui.graphics.Color> =
    if (googleFill != null) {
        googleFill to com.sudhanshu.musicpaglu.ui.player.tonalInk(googleFill)
    } else {
        val grey = if (onSurface.luminance() > 0.5f) Color.White else MONO_DARK_INK
        grey.copy(alpha = SAVE_MONO_FILL_ALPHA) to grey
    }

private val MONO_DARK_INK = Color(0xFF1C1C1C)
internal const val SAVE_MONO_FILL_ALPHA = 0.12f
