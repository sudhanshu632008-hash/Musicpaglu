package com.sudhanshu.musicpaglu.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sudhanshu.musicpaglu.sharedui.resources.Res
import com.sudhanshu.musicpaglu.sharedui.resources.ic_player_next
import com.sudhanshu.musicpaglu.sharedui.resources.ic_player_previous
import com.sudhanshu.musicpaglu.sharedui.resources.pause
import com.sudhanshu.musicpaglu.sharedui.resources.play
import com.sudhanshu.musicpaglu.sharedui.resources.repeat_all
import com.sudhanshu.musicpaglu.sharedui.resources.repeat_off
import com.sudhanshu.musicpaglu.sharedui.resources.repeat_one
import com.sudhanshu.musicpaglu.sharedui.resources.shuffle_off
import com.sudhanshu.musicpaglu.sharedui.resources.shuffle_on
import com.sudhanshu.musicpaglu.sharedui.resources.widget_next
import com.sudhanshu.musicpaglu.sharedui.resources.widget_previous
import com.sudhanshu.musicpaglu.ui.components.PlayPauseGlyph
import com.sudhanshu.musicpaglu.ui.haptics.Haptic
import com.sudhanshu.musicpaglu.ui.haptics.rememberHaptics
import com.sudhanshu.musicpaglu.ui.icons.BitChordIcons
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.components.neoBrutalist3DPress
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/**
 * 1. STUDIO EDITORIAL (YT Music layout)
 * Balanced 5-button Neo-Brutalist transport:
 * - Hero Coral (#FF705F / #FF8070) Play/Pause block with 3dp border & 6dp shadow
 * - Green (#70C98B) active Shuffle / Repeat stamps, Acid Yellow (#F5D547) Repeat-One
 * - Raised paper Skip stamps with crisp 2dp outlines
 */
@Composable
internal fun NeoBrutalistYtTransport(
    compact: () -> Float,
    isPlaying: Boolean,
    isLoading: Boolean,
    hasNext: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    controlsLocked: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val repeatOn = repeatMode != RepeatModes.OFF
    val repeatOne = repeatMode == RepeatModes.ONE
    val repeatLabel = when (repeatMode) {
        RepeatModes.ALL -> stringResource(Res.string.repeat_all)
        RepeatModes.ONE -> stringResource(Res.string.repeat_one)
        else -> stringResource(Res.string.repeat_off)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NeoBrutalistVectorButton(
            icon = BitChordIcons.Shuffle,
            contentDescription = stringResource(if (shuffleEnabled) Res.string.shuffle_on else Res.string.shuffle_off),
            boxSize = 44.dp,
            glyphSize = 21.dp,
            fill = if (shuffleEnabled) p.accentCobalt else p.surface,
            tint = if (shuffleEnabled) p.onAccentCobalt else p.ink.copy(alpha = 0.85f),
            shadowOffset = NeoBrutalistTokens.ShadowCompact,
            enabled = !controlsLocked,
            modifier = Modifier.graphicsLayer { alpha = 1f - compact() },
            onClick = {
                haptics.play(if (shuffleEnabled) Haptic.ToggleOff else Haptic.ToggleOn)
                onToggleShuffle()
            },
        )

        NeoBrutalistVectorButton(
            icon = Icons.Rounded.SkipPrevious,
            contentDescription = stringResource(Res.string.widget_previous),
            boxSize = 54.dp,
            glyphSize = 30.dp,
            fill = p.surface,
            tint = p.ink,
            shadowOffset = NeoBrutalistTokens.ShadowStandard,
            enabled = !controlsLocked,
            onClick = {
                haptics.play(Haptic.SkipPrevious)
                onPrevious()
            },
        )

        val playInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(74.dp)
                .neoBrutalist3DPress(interactionSource = playInteraction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowHero, shape = NeoBrutalistTokens.ControlShape)
                .clip(NeoBrutalistTokens.ControlShape)
                .background(p.accentCoral, NeoBrutalistTokens.ControlShape)
                .border(
                    width = NeoBrutalistTokens.BorderHeavy,
                    color = p.border,
                    shape = NeoBrutalistTokens.ControlShape,
                )
                .clickable(
                    enabled = !isLoading,
                    interactionSource = playInteraction,
                    indication = null,
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        onPlayPause()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = p.onAccentCoral,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp),
                )
            } else {
                PlayPauseGlyph(
                    isPlaying = isPlaying,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = p.onAccentCoral,
                    modifier = Modifier.size(40.dp),
                )
            }
        }

        NeoBrutalistVectorButton(
            icon = Icons.Rounded.SkipNext,
            contentDescription = stringResource(Res.string.widget_next),
            boxSize = 54.dp,
            glyphSize = 30.dp,
            fill = p.surface,
            tint = p.ink,
            shadowOffset = NeoBrutalistTokens.ShadowStandard,
            enabled = !controlsLocked && hasNext,
            onClick = {
                haptics.play(Haptic.SkipNext)
                onNext()
            },
        )

        NeoBrutalistVectorButton(
            icon = BitChordIcons.Repeat,
            contentDescription = repeatLabel,
            boxSize = 44.dp,
            glyphSize = 21.dp,
            fill = when {
                repeatOne -> p.accentYellow
                repeatOn -> p.accentGreen
                else -> p.surface
            },
            tint = when {
                repeatOne -> p.onAccentYellow
                repeatOn -> p.onAccentGreen
                else -> p.ink.copy(alpha = 0.80f)
            },
            shadowOffset = NeoBrutalistTokens.ShadowCompact,
            enabled = !controlsLocked,
            modifier = Modifier.graphicsLayer { alpha = 1f - compact() },
            onClick = {
                haptics.play(if (repeatOn) Haptic.ToggleOn else Haptic.ToggleOff)
                onCycleRepeat()
            },
        )
    }
}

private val GeometricPlayShape = RoundedCornerShape(18.dp)
private val GeometricSkipShape = RoundedCornerShape(14.dp)

/**
 * 2. GEOMETRIC BLOCK (Material You layout)
 * Bold, chunky asymmetric Neo-Brutalist color-block transport:
 * - Oversized Cobalt (#3155E7 / #6683FF) wide Play/Pause block (88x68dp, 3dp border, 6dp shadow)
 * - Acid Yellow (#F5D547) rounded-block Skip buttons (58x54dp, 2.5dp border, 4dp shadow)
 * - Circular Green (#70C98B) / Paper Shuffle & Repeat badge stamps (42dp)
 */
@Composable
internal fun NeoBrutalistMaterialYouTransport(
    compact: () -> Float,
    isPlaying: Boolean,
    isLoading: Boolean,
    hasNext: Boolean,
    repeatMode: Int,
    shuffleEnabled: Boolean,
    controlsLocked: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val repeatOn = repeatMode != RepeatModes.OFF
    val repeatOne = repeatMode == RepeatModes.ONE
    val repeatLabel = when (repeatMode) {
        RepeatModes.ALL -> stringResource(Res.string.repeat_all)
        RepeatModes.ONE -> stringResource(Res.string.repeat_one)
        else -> stringResource(Res.string.repeat_off)
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NeoBrutalistVectorButton(
            icon = BitChordIcons.Shuffle,
            contentDescription = stringResource(if (shuffleEnabled) Res.string.shuffle_on else Res.string.shuffle_off),
            boxSize = 42.dp,
            glyphSize = 20.dp,
            fill = if (shuffleEnabled) p.accentCobalt else p.surfaceMuted,
            tint = if (shuffleEnabled) p.onAccentCobalt else p.ink,
            shadowOffset = NeoBrutalistTokens.ShadowCompact,
            borderWidth = NeoBrutalistTokens.BorderStandard,
            shape = CircleShape,
            cornerRadius = 21.dp,
            enabled = !controlsLocked,
            modifier = Modifier.graphicsLayer { alpha = 1f - compact() },
            onClick = {
                haptics.play(if (shuffleEnabled) Haptic.ToggleOff else Haptic.ToggleOn)
                onToggleShuffle()
            },
        )

        val prevInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(54.dp)
                .graphicsLayer { alpha = if (!controlsLocked) 1f else 0.42f }
                .neoBrutalist3DPress(interactionSource = prevInteraction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowStandard, shape = GeometricSkipShape)
                .clip(GeometricSkipShape)
                .background(p.accentYellow, GeometricSkipShape)
                .border(2.5.dp, p.border, GeometricSkipShape)
                .clickable(
                    enabled = !controlsLocked,
                    interactionSource = prevInteraction,
                    indication = null,
                    onClick = {
                        haptics.play(Haptic.SkipPrevious)
                        onPrevious()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = stringResource(Res.string.widget_previous),
                tint = p.onAccentYellow,
                modifier = Modifier.size(28.dp),
            )
        }

        val playInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .width(88.dp)
                .height(68.dp)
                .neoBrutalist3DPress(interactionSource = playInteraction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowHero, shape = GeometricPlayShape)
                .clip(GeometricPlayShape)
                .background(p.accentCoral, GeometricPlayShape)
                .border(NeoBrutalistTokens.BorderHeavy, p.border, GeometricPlayShape)
                .clickable(
                    enabled = !isLoading,
                    interactionSource = playInteraction,
                    indication = null,
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        onPlayPause()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = p.onAccentCoral,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(30.dp),
                )
            } else {
                PlayPauseGlyph(
                    isPlaying = isPlaying,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = p.onAccentCoral,
                    modifier = Modifier.size(40.dp),
                )
            }
        }

        val nextInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(54.dp)
                .graphicsLayer { alpha = if (!controlsLocked && hasNext) 1f else 0.42f }
                .neoBrutalist3DPress(interactionSource = nextInteraction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowStandard, shape = GeometricSkipShape)
                .clip(GeometricSkipShape)
                .background(p.accentYellow, GeometricSkipShape)
                .border(2.5.dp, p.border, GeometricSkipShape)
                .clickable(
                    enabled = !controlsLocked && hasNext,
                    interactionSource = nextInteraction,
                    indication = null,
                    onClick = {
                        haptics.play(Haptic.SkipNext)
                        onNext()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = stringResource(Res.string.widget_next),
                tint = p.onAccentYellow,
                modifier = Modifier.size(28.dp),
            )
        }

        NeoBrutalistVectorButton(
            icon = BitChordIcons.Repeat,
            contentDescription = repeatLabel,
            boxSize = 42.dp,
            glyphSize = 20.dp,
            fill = when {
                repeatOne -> p.accentCoral
                repeatOn -> p.accentGreen
                else -> p.surfaceMuted
            },
            tint = when {
                repeatOne -> p.onAccentCoral
                repeatOn -> p.onAccentGreen
                else -> p.ink
            },
            shadowOffset = NeoBrutalistTokens.ShadowCompact,
            borderWidth = NeoBrutalistTokens.BorderStandard,
            shape = CircleShape,
            cornerRadius = 21.dp,
            enabled = !controlsLocked,
            modifier = Modifier.graphicsLayer { alpha = 1f - compact() },
            onClick = {
                haptics.play(if (repeatOn) Haptic.ToggleOn else Haptic.ToggleOff)
                onCycleRepeat()
            },
        )
    }
}

/**
 * 3. FRAMED POSTER (Apple Music / Classic layout)
 * Clean 3-button hero Neo-Brutalist transport:
 * - Outlined Previous / Next paper blocks with 2dp ink borders and 4dp hard shadows
 * - Hero Cobalt (#3155E7 / #6683FF) Play/Pause block with 3dp ink border and 6dp hard shadow
 */
@Composable
internal fun NeoBrutalistTransportRow(
    isPlaying: Boolean,
    isLoading: Boolean,
    previousEnabled: Boolean,
    nextEnabled: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    compact: Boolean = false,
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val playBox = if (compact) 62.dp else 78.dp
    val playGlyph = if (compact) 34.dp else 44.dp
    val skipBox = if (compact) 46.dp else 56.dp
    val skipGlyph = if (compact) 24.dp else 30.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NeoBrutalistSkipButton(
            icon = Res.drawable.ic_player_previous,
            contentDescription = stringResource(Res.string.widget_previous),
            boxSize = skipBox,
            glyphSize = skipGlyph,
            enabled = previousEnabled,
            onClick = {
                haptics.play(Haptic.SkipPrevious)
                onPrevious()
            },
        )

        val playInteraction = remember { MutableInteractionSource() }
        Box(
            modifier = Modifier
                .size(playBox)
                .neoBrutalist3DPress(interactionSource = playInteraction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowHero, shape = NeoBrutalistTokens.ChipShape)
                .clip(NeoBrutalistTokens.ChipShape)
                .background(p.accentCoral, NeoBrutalistTokens.ChipShape)
                .border(
                    width = NeoBrutalistTokens.BorderHeavy,
                    color = p.border,
                    shape = NeoBrutalistTokens.ChipShape,
                )
                .clickable(
                    enabled = !isLoading,
                    interactionSource = playInteraction,
                    indication = null,
                    onClick = {
                        haptics.play(if (isPlaying) Haptic.Pause else Haptic.Resume)
                        onPlayPause()
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = p.onAccentCoral,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(if (compact) 26.dp else 32.dp),
                )
            } else {
                PlayPauseGlyph(
                    isPlaying = isPlaying,
                    contentDescription = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
                    tint = p.onAccentCoral,
                    modifier = Modifier.size(playGlyph),
                )
            }
        }

        NeoBrutalistSkipButton(
            icon = Res.drawable.ic_player_next,
            contentDescription = stringResource(Res.string.widget_next),
            boxSize = skipBox,
            glyphSize = skipGlyph,
            enabled = nextEnabled,
            onClick = {
                haptics.play(Haptic.SkipNext)
                onNext()
            },
        )
    }
}

@Composable
private fun NeoBrutalistVectorButton(
    icon: ImageVector,
    contentDescription: String,
    boxSize: Dp,
    glyphSize: Dp,
    fill: Color,
    tint: Color,
    shadowOffset: Dp,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    borderWidth: Dp = NeoBrutalistTokens.BorderStandard,
    shape: Shape = NeoBrutalistTokens.ControlShape,
    cornerRadius: Dp = NeoBrutalistTokens.CornerCard,
    onClick: () -> Unit,
) {
    val p = neoBrutalistPalette()
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(boxSize)
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .neoBrutalist3DPress(interactionSource = interaction, shadowColor = p.shadow, shadowDepth = shadowOffset, shape = shape)
            .clip(shape)
            .background(fill, shape)
            .border(
                width = borderWidth,
                color = p.border,
                shape = shape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(glyphSize),
        )
    }
}

@Composable
private fun NeoBrutalistSkipButton(
    icon: DrawableResource,
    contentDescription: String,
    boxSize: Dp,
    glyphSize: Dp,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val p = neoBrutalistPalette()
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .size(boxSize)
            .graphicsLayer { alpha = if (enabled) 1f else 0.42f }
            .neoBrutalist3DPress(interactionSource = interaction, shadowColor = p.shadow, shadowDepth = NeoBrutalistTokens.ShadowStandard, shape = NeoBrutalistTokens.ChipShape)
            .clip(NeoBrutalistTokens.ChipShape)
            .background(p.surface, NeoBrutalistTokens.ChipShape)
            .border(
                width = NeoBrutalistTokens.BorderStandard,
                color = p.border,
                shape = NeoBrutalistTokens.ChipShape,
            )
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            tint = p.ink,
            modifier = Modifier.size(glyphSize),
        )
    }
}
