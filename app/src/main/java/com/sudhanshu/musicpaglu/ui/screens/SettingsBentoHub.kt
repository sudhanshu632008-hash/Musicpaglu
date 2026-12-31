package com.sudhanshu.musicpaglu.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudhanshu.musicpaglu.R
import com.sudhanshu.musicpaglu.data.listentogether.ListenTogether
import com.sudhanshu.musicpaglu.ui.components.frostedSurfaceColor
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens
import com.sudhanshu.musicpaglu.ui.theme.brutalContentOn
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalist3DInteractive
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme

private const val SETTINGS_KEY_PREFIX = "settings:"

/**
 * Full Mochy-inspired Bento-card categorized Settings hub — starting from the
 * very top right under `Search settings` with zero legacy vertical list blocks.
 *
 * Groups all settings into 5 clear sections using a rhythm of 2-column Bento
 * tiles and full-width featured hero cards with subtle translucent vector
 * artwork, spring tactile press feedback, full 5-theme adaptation (Dark, Light,
 * Vibrant/Winter, Liquid Glass, Neo-Brutalist), and card-origin bounds capture
 * for [SettingsMorph] floating-card zoom transitions.
 */
@Composable
internal fun SettingsBentoHub(
    onOpen: (SettingsCategory) -> Unit,
    selected: SettingsCategory? = null,
    party: ListenTogether.State,
    onListenTogether: () -> Unit,
    accountSubtitle: String,
    onAccountScrobbling: () -> Unit,
    onSources: () -> Unit,
    audioQualitySubtitle: String,
) {
    // 1. ACCOUNT & AUDIO (right at the top under Search settings!)
    BentoSectionHeader("Account & Audio", topSpacing = 14.dp)
    BentoTwoColumnCustomRow(
        left = BentoCustomTileSpec(
            title = stringResource(R.string.account_integrations),
            subtitle = accountSubtitle,
            icon = Icons.Rounded.Person,
            accent = Color(0xFF4F8CFF),
            motif = BentoMotif.ORBIT,
            morphKey = "account_scrobbling",
            nbCategory = SettingsCategory.YOUR_DATA,
            selected = false,
            onClick = onAccountScrobbling,
        ),
        right = BentoCustomTileSpec(
            title = stringResource(R.string.cloud_sync_title),
            subtitle = "Backup, sync & restore",
            icon = Icons.Rounded.CloudSync,
            accent = Color(0xFF0EA5E9),
            motif = BentoMotif.RIPPLES,
            morphKey = SETTINGS_KEY_PREFIX + SettingsCategory.YOUR_DATA.name,
            nbCategory = SettingsCategory.YOUR_DATA,
            selected = selected == SettingsCategory.YOUR_DATA,
            onClick = { onOpen(SettingsCategory.YOUR_DATA) },
        ),
    )
    Spacer(Modifier.height(10.dp))
    BentoTwoColumnCustomRow(
        left = BentoCustomTileSpec(
            title = stringResource(R.string.source),
            subtitle = "Audio sources & order",
            icon = Icons.Rounded.Extension,
            accent = Color(0xFF9B6BFF),
            motif = BentoMotif.CIRCUIT,
            morphKey = "sources",
            nbCategory = SettingsCategory.WIDGET,
            selected = false,
            onClick = onSources,
        ),
        right = BentoCustomTileSpec(
            title = stringResource(R.string.audio_quality),
            subtitle = audioQualitySubtitle,
            icon = Icons.Rounded.GraphicEq,
            accent = bentoAccent(SettingsCategory.AUDIO_QUALITY),
            motif = BentoMotif.WAVEFORM,
            morphKey = SETTINGS_KEY_PREFIX + SettingsCategory.AUDIO_QUALITY.name,
            nbCategory = SettingsCategory.AUDIO_QUALITY,
            selected = selected == SettingsCategory.AUDIO_QUALITY,
            onClick = { onOpen(SettingsCategory.AUDIO_QUALITY) },
        ),
    )

    // 2. LOOK & INTERFACE
    BentoSectionHeader("Look & Interface")
    BentoHeroCard(
        category = SettingsCategory.APPEARANCE,
        title = stringResource(SettingsCategory.APPEARANCE.title),
        subtitle = "Quick themes, colors, fonts & app icon",
        icon = SettingsCategory.APPEARANCE.icon,
        accent = bentoAccent(SettingsCategory.APPEARANCE),
        selected = selected == SettingsCategory.APPEARANCE,
        morphKey = SETTINGS_KEY_PREFIX + SettingsCategory.APPEARANCE.name,
        motif = BentoMotif.RINGS,
        onClick = { onOpen(SettingsCategory.APPEARANCE) },
    )
    Spacer(Modifier.height(10.dp))
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.PLAYER,
            title = stringResource(SettingsCategory.PLAYER.title),
            subtitle = "Layouts, lyrics & controls",
            icon = SettingsCategory.PLAYER.icon,
            accent = bentoAccent(SettingsCategory.PLAYER),
            motif = BentoMotif.EQUALIZER,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.LAYOUT,
            title = stringResource(SettingsCategory.LAYOUT.title),
            subtitle = "Nav bar & home shelves",
            icon = SettingsCategory.LAYOUT.icon,
            accent = bentoAccent(SettingsCategory.LAYOUT),
            motif = BentoMotif.GRID,
        ),
        selected = selected,
        onOpen = onOpen,
    )
    Spacer(Modifier.height(10.dp))
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.LOCK_SCREEN,
            title = stringResource(SettingsCategory.LOCK_SCREEN.title),
            subtitle = "Full-screen lock screen player",
            icon = SettingsCategory.LOCK_SCREEN.icon,
            accent = bentoAccent(SettingsCategory.LOCK_SCREEN),
            motif = BentoMotif.RIPPLES,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.WIDGET,
            title = stringResource(SettingsCategory.WIDGET.title),
            subtitle = "Home screen widget & style",
            icon = SettingsCategory.WIDGET.icon,
            accent = bentoAccent(SettingsCategory.WIDGET),
            motif = BentoMotif.WIDGET_FRAME,
        ),
        selected = selected,
        onOpen = onOpen,
    )

    // 3. LISTENING & PLAYBACK
    BentoSectionHeader("Listening & Playback")
    BentoHeroCard(
        category = SettingsCategory.PLAYBACK,
        title = stringResource(SettingsCategory.PLAYBACK.title),
        subtitle = "Gapless, crossfade, speed & audio focus",
        icon = SettingsCategory.PLAYBACK.icon,
        accent = bentoAccent(SettingsCategory.PLAYBACK),
        selected = selected == SettingsCategory.PLAYBACK,
        morphKey = SETTINGS_KEY_PREFIX + SettingsCategory.PLAYBACK.name,
        motif = BentoMotif.WAVEFORM,
        onClick = { onOpen(SettingsCategory.PLAYBACK) },
    )
    Spacer(Modifier.height(10.dp))
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.DOWNLOADS,
            title = stringResource(SettingsCategory.DOWNLOADS.title),
            subtitle = "Offline quality & paths",
            icon = SettingsCategory.DOWNLOADS.icon,
            accent = bentoAccent(SettingsCategory.DOWNLOADS),
            motif = BentoMotif.ORBIT,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.SPONSORBLOCK,
            title = stringResource(SettingsCategory.SPONSORBLOCK.title),
            subtitle = "Auto-skip segments",
            icon = SettingsCategory.SPONSORBLOCK.icon,
            accent = bentoAccent(SettingsCategory.SPONSORBLOCK),
            motif = BentoMotif.TIMELINE,
        ),
        selected = selected,
        onOpen = onOpen,
    )
    Spacer(Modifier.height(10.dp))
    val listenSubtitle = party.code?.let {
        stringResource(R.string.listen_together_in_party, it)
    } ?: "Sync playback live with friends"
    val partyBadge = party.members.size.takeIf { party.inParty && it > 1 }?.toString()
    BentoHeroCard(
        category = SettingsCategory.YOUR_DATA,
        title = stringResource(R.string.listen_together),
        subtitle = listenSubtitle,
        icon = Icons.Rounded.Groups,
        accent = bentoAccent(SettingsCategory.YOUR_DATA),
        selected = false,
        morphKey = "listen_together",
        motif = BentoMotif.RIPPLES,
        badge = partyBadge,
        compact = true,
        onClick = onListenTogether,
    )

    // 4. LIBRARY & STORAGE
    BentoSectionHeader("Library & Storage")
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.LOCAL_MUSIC,
            title = stringResource(SettingsCategory.LOCAL_MUSIC.title),
            subtitle = "Device folders & scans",
            icon = SettingsCategory.LOCAL_MUSIC.icon,
            accent = bentoAccent(SettingsCategory.LOCAL_MUSIC),
            motif = BentoMotif.VINYL,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.STORAGE,
            title = stringResource(SettingsCategory.STORAGE.title),
            subtitle = "Audio & artwork cache",
            icon = SettingsCategory.STORAGE.icon,
            accent = bentoAccent(SettingsCategory.STORAGE),
            motif = BentoMotif.GAUGE,
        ),
        selected = selected,
        onOpen = onOpen,
    )

    // 5. APP & SYSTEM
    BentoSectionHeader("App & System")
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.PERFORMANCE,
            title = stringResource(SettingsCategory.PERFORMANCE.title),
            subtitle = "Smoothness & blur",
            icon = SettingsCategory.PERFORMANCE.icon,
            accent = bentoAccent(SettingsCategory.PERFORMANCE),
            motif = BentoMotif.SPEED,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.LANGUAGE,
            title = stringResource(SettingsCategory.LANGUAGE.title),
            subtitle = "Language & region",
            icon = SettingsCategory.LANGUAGE.icon,
            accent = bentoAccent(SettingsCategory.LANGUAGE),
            motif = BentoMotif.GLOBE,
        ),
        selected = selected,
        onOpen = onOpen,
    )
    Spacer(Modifier.height(10.dp))
    BentoTwoColumnRow(
        left = BentoTileSpec(
            category = SettingsCategory.MISCELLANEOUS,
            title = stringResource(SettingsCategory.MISCELLANEOUS.title),
            subtitle = "Shortcuts & extras",
            icon = SettingsCategory.MISCELLANEOUS.icon,
            accent = bentoAccent(SettingsCategory.MISCELLANEOUS),
            motif = BentoMotif.SPARKS,
        ),
        right = BentoTileSpec(
            category = SettingsCategory.ADVANCED,
            title = stringResource(SettingsCategory.ADVANCED.title),
            subtitle = "Diagnostics & flags",
            icon = SettingsCategory.ADVANCED.icon,
            accent = bentoAccent(SettingsCategory.ADVANCED),
            motif = BentoMotif.CIRCUIT,
        ),
        selected = selected,
        onOpen = onOpen,
    )
}

@Composable
private fun BentoSectionHeader(
    title: String,
    topSpacing: androidx.compose.ui.unit.Dp = 22.dp,
) {
    val nb = neoBrutalistTheme()
    val nbP = if (nb) neoBrutalistPalette() else null
    Spacer(Modifier.height(topSpacing))
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = if (nb) FontWeight.Black else FontWeight.Bold,
            letterSpacing = 1.15.sp,
        ),
        color = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
        modifier = Modifier.padding(start = GROUP_INSET + 4.dp, end = GROUP_INSET, bottom = 10.dp),
    )
}

private data class BentoTileSpec(
    val category: SettingsCategory,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val motif: BentoMotif,
)

private data class BentoCustomTileSpec(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val motif: BentoMotif,
    val morphKey: String,
    val nbCategory: SettingsCategory,
    val selected: Boolean,
    val onClick: () -> Unit,
)

@Composable
private fun BentoTwoColumnRow(
    left: BentoTileSpec,
    right: BentoTileSpec,
    selected: SettingsCategory?,
    onOpen: (SettingsCategory) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BentoSquareCard(
            title = left.title,
            subtitle = left.subtitle,
            icon = left.icon,
            accent = left.accent,
            motif = left.motif,
            morphKey = SETTINGS_KEY_PREFIX + left.category.name,
            nbCategory = left.category,
            selected = selected == left.category,
            onClick = { onOpen(left.category) },
            modifier = Modifier.weight(1f),
        )
        BentoSquareCard(
            title = right.title,
            subtitle = right.subtitle,
            icon = right.icon,
            accent = right.accent,
            motif = right.motif,
            morphKey = SETTINGS_KEY_PREFIX + right.category.name,
            nbCategory = right.category,
            selected = selected == right.category,
            onClick = { onOpen(right.category) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BentoTwoColumnCustomRow(
    left: BentoCustomTileSpec,
    right: BentoCustomTileSpec,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        BentoSquareCard(
            title = left.title,
            subtitle = left.subtitle,
            icon = left.icon,
            accent = left.accent,
            motif = left.motif,
            morphKey = left.morphKey,
            nbCategory = left.nbCategory,
            selected = left.selected,
            onClick = left.onClick,
            modifier = Modifier.weight(1f),
        )
        BentoSquareCard(
            title = right.title,
            subtitle = right.subtitle,
            icon = right.icon,
            accent = right.accent,
            motif = right.motif,
            morphKey = right.morphKey,
            nbCategory = right.nbCategory,
            selected = right.selected,
            onClick = right.onClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BentoHeroCard(
    category: SettingsCategory,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    selected: Boolean,
    morphKey: String,
    motif: BentoMotif,
    badge: String? = null,
    compact: Boolean = false,
    onClick: () -> Unit,
) {
    val nb = neoBrutalistTheme()
    val nbP = if (nb) neoBrutalistPalette() else null
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cornerDp = if (nb) 14f else 22f
    val shape = RoundedCornerShape(cornerDp.dp)
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.968f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "bentoHeroPressScale",
    )

    val baseSurface = frostedSurfaceColor(MaterialTheme.colorScheme.surfaceVariant)
    val cardFill by animateColorAsState(
        targetValue = when {
            nbP != null -> nbCardFill(category, nbP, selected)
            selected -> accent.copy(alpha = if (isDark) 0.24f else 0.16f)
            else -> baseSurface
        },
        label = "bentoHeroFill",
    )
    val titleColor = if (nbP != null) brutalContentOn(cardFill) else MaterialTheme.colorScheme.onSurface
    val subColor = if (nbP != null) titleColor.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
    val borderBrush = if (nbP == null) {
        Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.16f else 0.55f),
                accent.copy(alpha = if (isDark) 0.22f else 0.18f),
            ),
        )
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET)
            .height(if (compact) 78.dp else 90.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .onGloballyPositioned { cardBounds = it.boundsInRoot() }
            .then(
                if (nbP != null) {
                    Modifier.neoBrutalist3DInteractive(
                        fill = cardFill,
                        borderColor = nbP.border,
                        shadowColor = nbP.shadow,
                        shape = shape,
                        borderWidth = NeoBrutalistTokens.BorderStandard,
                        shadowOffset = 3.5.dp,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(cardFill)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    accent.copy(alpha = if (isDark) 0.14f else 0.09f),
                                    accent.copy(alpha = if (isDark) 0.04f else 0.03f),
                                ),
                            ),
                        )
                        .border(1.dp, borderBrush!!, shape)
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                SettingsMorph.capture(
                    key = morphKey,
                    bounds = cardBounds,
                    cornerDp = cornerDp,
                    surfaceColor = cardFill,
                )
                onClick()
            },
    ) {
        // Subtle decorative background artwork (zero bitmap overhead)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBentoMotif(
                motif = motif,
                color = if (nbP != null) titleColor.copy(alpha = 0.12f) else accent.copy(alpha = if (isDark) 0.18f else 0.14f),
            )
        }
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BentoIconBadge(icon = icon, accent = accent, nbP = nbP, isDark = isDark)
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (nb) FontWeight.Black else FontWeight.Bold,
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (nbP != null) nbP.surface else accent.copy(alpha = 0.22f))
                        .padding(horizontal = 9.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (nbP != null) nbP.ink else accent,
                    )
                }
                Spacer(Modifier.width(6.dp))
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = subColor.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun BentoSquareCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    motif: BentoMotif,
    morphKey: String,
    nbCategory: SettingsCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val nb = neoBrutalistTheme()
    val nbP = if (nb) neoBrutalistPalette() else null
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val cornerDp = if (nb) 14f else 22f
    val shape = RoundedCornerShape(cornerDp.dp)
    var cardBounds by remember { mutableStateOf<Rect?>(null) }

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.962f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "bentoTilePressScale",
    )

    val baseSurface = frostedSurfaceColor(MaterialTheme.colorScheme.surfaceVariant)
    val cardFill by animateColorAsState(
        targetValue = when {
            nbP != null -> nbCardFill(nbCategory, nbP, selected)
            selected -> accent.copy(alpha = if (isDark) 0.24f else 0.16f)
            else -> baseSurface
        },
        label = "bentoTileFill",
    )
    val titleColor = if (nbP != null) brutalContentOn(cardFill) else MaterialTheme.colorScheme.onSurface
    val subColor = if (nbP != null) titleColor.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
    val borderBrush = if (nbP == null) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.15f else 0.55f),
                accent.copy(alpha = if (isDark) 0.20f else 0.16f),
            ),
        )
    } else null

    Box(
        modifier = modifier
            .height(114.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .onGloballyPositioned { cardBounds = it.boundsInRoot() }
            .then(
                if (nbP != null) {
                    Modifier.neoBrutalist3DInteractive(
                        fill = cardFill,
                        borderColor = nbP.border,
                        shadowColor = nbP.shadow,
                        shape = shape,
                        borderWidth = NeoBrutalistTokens.BorderStandard,
                        shadowOffset = 3.5.dp,
                    )
                } else {
                    Modifier
                        .clip(shape)
                        .background(cardFill)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    accent.copy(alpha = if (isDark) 0.13f else 0.08f),
                                    Color.Transparent,
                                ),
                            ),
                        )
                        .border(1.dp, borderBrush!!, shape)
                },
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
            ) {
                SettingsMorph.capture(
                    key = morphKey,
                    bounds = cardBounds,
                    cornerDp = cornerDp,
                    surfaceColor = cardFill,
                )
                onClick()
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawBentoMotif(
                motif = motif,
                color = if (nbP != null) titleColor.copy(alpha = 0.12f) else accent.copy(alpha = if (isDark) 0.18f else 0.13f),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            BentoIconBadge(icon = icon, accent = accent, nbP = nbP, isDark = isDark, size = 36.dp)
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = if (nb) FontWeight.Black else FontWeight.Bold,
                    ),
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun BentoIconBadge(
    icon: ImageVector,
    accent: Color,
    nbP: com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistPalette?,
    isDark: Boolean,
    size: androidx.compose.ui.unit.Dp = 42.dp,
) {
    val badgeShape = RoundedCornerShape(if (nbP != null) 10.dp else 13.dp)
    Box(
        modifier = Modifier
            .size(size)
            .clip(badgeShape)
            .background(
                if (nbP != null) nbP.surface
                else accent.copy(alpha = if (isDark) 0.22f else 0.15f),
            )
            .then(
                if (nbP != null) {
                    Modifier.border(1.5.dp, nbP.border, badgeShape)
                } else {
                    Modifier.border(0.75.dp, accent.copy(alpha = 0.28f), badgeShape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (nbP != null) nbP.ink else accent,
            modifier = Modifier.size(if (size >= 40.dp) 22.dp else 19.dp),
        )
    }
}

private fun nbCardFill(
    category: SettingsCategory,
    nbP: com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistPalette,
    selected: Boolean,
): Color {
    if (selected) return nbP.accentYellow
    return when (category) {
        SettingsCategory.AUDIO_QUALITY -> nbP.accentGreen
        SettingsCategory.APPEARANCE -> nbP.accentCobalt
        SettingsCategory.PLAYBACK -> nbP.accentGreen
        SettingsCategory.PLAYER -> nbP.accentCoral
        SettingsCategory.LAYOUT -> nbP.accentYellow
        SettingsCategory.YOUR_DATA -> nbP.accentCobalt
        else -> nbP.surface
    }
}

private fun bentoAccent(category: SettingsCategory): Color = when (category) {
    SettingsCategory.AUDIO_QUALITY -> Color(0xFF28C76F)
    SettingsCategory.APPEARANCE -> Color(0xFF4F6EF7)
    SettingsCategory.PLAYER -> Color(0xFFFF6B57)
    SettingsCategory.LOCK_SCREEN -> Color(0xFF06B6D4)
    SettingsCategory.LAYOUT -> Color(0xFFF5A623)
    SettingsCategory.WIDGET -> Color(0xFF9B6BFF)
    SettingsCategory.PLAYBACK -> Color(0xFF10B981)
    SettingsCategory.DOWNLOADS -> Color(0xFF0EA5E9)
    SettingsCategory.SPONSORBLOCK -> Color(0xFFEF4444)
    SettingsCategory.LOCAL_MUSIC -> Color(0xFFEC4899)
    SettingsCategory.STORAGE -> Color(0xFF14B8A6)
    SettingsCategory.PERFORMANCE -> Color(0xFFF97316)
    SettingsCategory.LANGUAGE -> Color(0xFF6366F1)
    SettingsCategory.MISCELLANEOUS -> Color(0xFF8B9BB4)
    SettingsCategory.ADVANCED -> Color(0xFF64748B)
    SettingsCategory.YOUR_DATA -> Color(0xFF3B82F6)
}

private enum class BentoMotif {
    RINGS, EQUALIZER, GRID, WIDGET_FRAME, WAVEFORM, ORBIT,
    TIMELINE, RIPPLES, VINYL, GAUGE, SPEED, GLOBE, SPARKS, CIRCUIT,
}

private fun DrawScope.drawBentoMotif(motif: BentoMotif, color: Color) {
    val stroke = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
    val cx = size.width * 0.88f
    val cy = size.height * 0.30f
    when (motif) {
        BentoMotif.RINGS -> {
            listOf(24.dp, 42.dp, 62.dp).forEach { r ->
                drawCircle(color, radius = r.toPx(), center = Offset(cx, size.height * 0.5f), style = stroke)
            }
        }
        BentoMotif.EQUALIZER -> {
            val heights = listOf(0.28f, 0.52f, 0.38f, 0.62f)
            val barW = 5.dp.toPx()
            val gap = 9.dp.toPx()
            val startX = size.width - 14.dp.toPx() - heights.size * gap
            heights.forEachIndexed { i, f ->
                val h = size.height * f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(startX + i * gap, size.height * 0.16f + (size.height * 0.48f - h) / 2f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f),
                )
            }
        }
        BentoMotif.GRID -> {
            val box = 14.dp.toPx()
            val step = 19.dp.toPx()
            val ox = size.width - 46.dp.toPx()
            val oy = 14.dp.toPx()
            for (r in 0..1) {
                for (c in 0..1) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(ox + c * step, oy + r * step),
                        size = Size(box, box),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = if (r == 0 && c == 1) Stroke(1.8.dp.toPx()) else androidx.compose.ui.graphics.drawscope.Fill,
                    )
                }
            }
        }
        BentoMotif.WIDGET_FRAME -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width - 76.dp.toPx(), size.height * 0.22f),
                size = Size(54.dp.toPx(), 42.dp.toPx()),
                cornerRadius = CornerRadius(10.dp.toPx()),
                style = stroke,
            )
            drawCircle(color, radius = 8.dp.toPx(), center = Offset(size.width - 58.dp.toPx(), size.height * 0.50f))
        }
        BentoMotif.WAVEFORM -> {
            val bars = listOf(0.20f, 0.45f, 0.72f, 0.50f, 0.80f, 0.36f, 0.58f)
            val barW = 4.dp.toPx()
            val gap = 8.dp.toPx()
            val startX = size.width - 28.dp.toPx() - bars.size * gap
            bars.forEachIndexed { i, f ->
                val h = size.height * f * 0.65f
                drawRoundRect(
                    color = color,
                    topLeft = Offset(startX + i * gap, (size.height - h) / 2f),
                    size = Size(barW, h),
                    cornerRadius = CornerRadius(barW / 2f),
                )
            }
        }
        BentoMotif.ORBIT -> {
            drawArc(
                color = color,
                startAngle = 150f,
                sweepAngle = 220f,
                useCenter = false,
                topLeft = Offset(cx - 28.dp.toPx(), cy - 18.dp.toPx()),
                size = Size(56.dp.toPx(), 56.dp.toPx()),
                style = stroke,
            )
            drawCircle(color, radius = 5.dp.toPx(), center = Offset(cx, cy + 10.dp.toPx()))
        }
        BentoMotif.TIMELINE -> {
            val y = 26.dp.toPx()
            drawLine(color, Offset(size.width * 0.48f, y), Offset(size.width - 14.dp.toPx(), y), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(color, radius = 5.dp.toPx(), center = Offset(size.width * 0.68f, y))
            drawLine(color, Offset(size.width * 0.56f, y + 12.dp.toPx()), Offset(size.width - 14.dp.toPx(), y + 12.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
        }
        BentoMotif.RIPPLES -> {
            listOf(16.dp, 30.dp, 46.dp).forEach { r ->
                drawCircle(color, radius = r.toPx(), center = Offset(size.width - 42.dp.toPx(), size.height * 0.5f), style = stroke)
            }
        }
        BentoMotif.VINYL -> {
            val center = Offset(size.width - 18.dp.toPx(), 24.dp.toPx())
            drawCircle(color, radius = 26.dp.toPx(), center = center, style = stroke)
            drawCircle(color, radius = 14.dp.toPx(), center = center, style = stroke)
            drawCircle(color, radius = 4.dp.toPx(), center = center)
        }
        BentoMotif.GAUGE -> {
            drawArc(
                color = color,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = Offset(size.width - 54.dp.toPx(), 12.dp.toPx()),
                size = Size(40.dp.toPx(), 40.dp.toPx()),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        BentoMotif.SPEED -> {
            drawArc(
                color = color,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(size.width - 56.dp.toPx(), 16.dp.toPx()),
                size = Size(44.dp.toPx(), 44.dp.toPx()),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
            )
            drawLine(
                color = color,
                start = Offset(size.width - 34.dp.toPx(), 38.dp.toPx()),
                end = Offset(size.width - 20.dp.toPx(), 24.dp.toPx()),
                strokeWidth = 2.5.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
        BentoMotif.GLOBE -> {
            val center = Offset(size.width - 28.dp.toPx(), 28.dp.toPx())
            val r = 20.dp.toPx()
            drawCircle(color, radius = r, center = center, style = stroke)
            drawOval(
                color = color,
                topLeft = Offset(center.x - r * 0.48f, center.y - r),
                size = Size(r * 0.96f, r * 2f),
                style = stroke,
            )
        }
        BentoMotif.SPARKS -> {
            drawCircle(color, radius = 5.dp.toPx(), center = Offset(size.width - 24.dp.toPx(), 22.dp.toPx()))
            drawCircle(color, radius = 3.dp.toPx(), center = Offset(size.width - 42.dp.toPx(), 34.dp.toPx()))
            drawCircle(color, radius = 4.dp.toPx(), center = Offset(size.width - 20.dp.toPx(), 42.dp.toPx()))
        }
        BentoMotif.CIRCUIT -> {
            val ox = size.width - 46.dp.toPx()
            val oy = 18.dp.toPx()
            drawCircle(color, radius = 4.dp.toPx(), center = Offset(ox, oy))
            drawLine(color, Offset(ox + 4.dp.toPx(), oy), Offset(ox + 20.dp.toPx(), oy), strokeWidth = 2.dp.toPx())
            drawLine(color, Offset(ox + 20.dp.toPx(), oy), Offset(ox + 20.dp.toPx(), oy + 18.dp.toPx()), strokeWidth = 2.dp.toPx())
            drawCircle(color, radius = 4.dp.toPx(), center = Offset(ox + 20.dp.toPx(), oy + 18.dp.toPx()))
        }
    }
}
