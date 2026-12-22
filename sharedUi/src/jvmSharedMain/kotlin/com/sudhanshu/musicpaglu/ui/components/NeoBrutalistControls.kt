package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sudhanshu.musicpaglu.ui.haptics.Haptic
import com.sudhanshu.musicpaglu.ui.haptics.rememberHaptics
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette

/** Size tiers for Music Paglu's physical 3D Neo-Brutalist buttons. */
enum class NeoBrutalistButtonSize(
    val minHeight: Dp,
    val horizontalPadding: Dp,
    val borderWidth: Dp,
    val shadowDepth: Dp,
    val cornerRadius: Dp,
    val iconSize: Dp,
) {
    PRIMARY(minHeight = 52.dp, horizontalPadding = 22.dp, borderWidth = 2.5.dp, shadowDepth = 5.dp, cornerRadius = 10.dp, iconSize = 22.dp),
    SECONDARY(minHeight = 44.dp, horizontalPadding = 16.dp, borderWidth = 2.dp, shadowDepth = 3.5.dp, cornerRadius = 8.dp, iconSize = 20.dp),
    COMPACT(minHeight = 36.dp, horizontalPadding = 12.dp, borderWidth = 2.dp, shadowDepth = 2.5.dp, cornerRadius = 6.dp, iconSize = 18.dp),
}

/**
 * True physical 3D shadow-collapsing Neo-Brutalist surface modifier.
 *
 * When pressed, the element physically translates down-right by [shadowDepth]
 * while its hard offset shadow collapses cleanly to 0dp — creating the exact
 * feel of pressing a raised mechanical key.
 */
@Composable
fun Modifier.neoBrutalist3DPress(
    interactionSource: MutableInteractionSource,
    shadowColor: Color,
    shadowDepth: Dp = NeoBrutalistTokens.ShadowStandard,
    cornerRadius: Dp = NeoBrutalistTokens.CornerCard,
    shape: Shape = RoundedCornerShape(cornerRadius),
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (pressed) 1f else 0f,
        animationSpec = tween(durationMillis = NeoBrutalistTokens.PressMs),
        label = "nb3dPress",
    )
    return this
        .graphicsLayer {
            val shift = shadowDepth.toPx() * pressProgress
            translationX = shift
            translationY = shift
        }
        .drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val maxDepth = shadowDepth.toPx()
            onDrawBehind {
                val remaining = maxDepth * (1f - pressProgress)
                if (remaining > 0.25f) {
                    translate(left = remaining, top = remaining) {
                        drawOutline(outline = outline, color = shadowColor)
                    }
                }
            }
        }
}

/**
 * Reusable 3D tactile Neo-Brutalist button supporting primary, secondary, and compact
 * sizes plus selected (Cobalt), disabled, and loading states.
 */
@Composable
fun NeoBrutalist3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    size: NeoBrutalistButtonSize = NeoBrutalistButtonSize.SECONDARY,
    selected: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    enableHaptics: Boolean = true,
    shape: Shape = RoundedCornerShape(size.cornerRadius),
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val interaction = remember { MutableInteractionSource() }

    val bg = when {
        !enabled -> p.surfaceMuted
        containerColor != null -> containerColor
        selected -> p.accentCobalt
        else -> p.surface
    }
    val fg = when {
        !enabled -> p.inkMuted
        contentColor != null -> contentColor
        selected -> p.onAccentCobalt
        else -> p.ink
    }
    val effectiveBorder = if (selected) NeoBrutalistTokens.BorderHeavy else size.borderWidth
    val effectiveShadow = if (enabled) size.shadowDepth else 0.dp

    Row(
        modifier = modifier
            .heightIn(min = size.minHeight)
            .neoBrutalist3DPress(
                interactionSource = interaction,
                shadowColor = p.shadow,
                shadowDepth = effectiveShadow,
                shape = shape,
            )
            .clip(shape)
            .background(bg, shape)
            .border(effectiveBorder, if (enabled) p.border else p.outlineVariant, shape)
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interaction,
                indication = null,
                onClick = {
                    if (enableHaptics) haptics.play(if (selected) Haptic.ToggleOff else Haptic.Tap)
                    onClick()
                },
            )
            .padding(horizontal = size.horizontalPadding, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = fg,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(size.iconSize),
            )
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(size.iconSize),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
            color = fg,
            maxLines = 1,
        )
    }
}

/**
 * Reusable 3D tactile Neo-Brutalist icon button with shadow-collapsing press physics.
 */
@Composable
fun NeoBrutalist3DIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    boxSize: Dp = 44.dp,
    glyphSize: Dp = 22.dp,
    selected: Boolean = false,
    enabled: Boolean = true,
    loading: Boolean = false,
    containerColor: Color? = null,
    contentColor: Color? = null,
    borderWidth: Dp = NeoBrutalistTokens.BorderStandard,
    shadowDepth: Dp = NeoBrutalistTokens.ShadowStandard,
    cornerRadius: Dp = NeoBrutalistTokens.CornerCard,
    shape: Shape = RoundedCornerShape(cornerRadius),
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val interaction = remember { MutableInteractionSource() }

    val bg = when {
        !enabled -> p.surfaceMuted
        containerColor != null -> containerColor
        selected -> p.accentCobalt
        else -> p.surface
    }
    val fg = when {
        !enabled -> p.inkMuted
        contentColor != null -> contentColor
        selected -> p.onAccentCobalt
        else -> p.ink
    }

    Box(
        modifier = modifier
            .size(boxSize)
            .neoBrutalist3DPress(
                interactionSource = interaction,
                shadowColor = p.shadow,
                shadowDepth = if (enabled) shadowDepth else 0.dp,
                shape = shape,
            )
            .clip(shape)
            .background(bg, shape)
            .border(
                width = if (selected) NeoBrutalistTokens.BorderHeavy else borderWidth,
                color = if (enabled) p.border else p.outlineVariant,
                shape = shape,
            )
            .clickable(
                enabled = enabled && !loading,
                interactionSource = interaction,
                indication = null,
                onClick = {
                    haptics.play(Haptic.Tap)
                    onClick()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = fg,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(glyphSize),
            )
        } else {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = fg,
                modifier = Modifier.size(glyphSize),
            )
        }
    }
}
