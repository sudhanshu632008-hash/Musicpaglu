package com.sudhanshu.musicpaglu.ui.components

import android.widget.ImageView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sudhanshu.musicpaglu.AppIcon
import com.sudhanshu.musicpaglu.AppIconColor
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalist3DInteractive
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme

private data class ColorSwatch(
    val iconColor: AppIconColor,
    val previewColor: Color,
)

/**
 * 12-color Mochi-inspired palette (2 rows x 6 circles).
 * Every single swatch maps 1-to-1 to a real bright + dark Android launcher alias,
 * so the preview is 100% WYSIWYG with the home screen and opening animation.
 */
private val REAL_COLOR_SWATCHES = listOf(
    // Row 1 (6)
    ColorSwatch(AppIconColor.Red, Color(0xFFFF3B4E)),
    ColorSwatch(AppIconColor.Orange, Color(0xFFFF6B1A)),
    ColorSwatch(AppIconColor.Yellow, Color(0xFFFFC400)),
    ColorSwatch(AppIconColor.Green, Color(0xFF16A34A)),
    ColorSwatch(AppIconColor.Teal, Color(0xFF00B894)),
    ColorSwatch(AppIconColor.Cyan, Color(0xFF06D6F2)),
    // Row 2 (6)
    ColorSwatch(AppIconColor.Blue, Color(0xFF2563EB)),
    ColorSwatch(AppIconColor.Indigo, Color(0xFF4F6BF6)),
    ColorSwatch(AppIconColor.Purple, Color(0xFF9353D3)),
    ColorSwatch(AppIconColor.Pink, Color(0xFFEC267A)),
    ColorSwatch(AppIconColor.Charcoal, Color(0xFF333842)),
    ColorSwatch(AppIconColor.Cream, Color(0xFFF5E6CC)),
)

private val SWATCH_COLORS_SET = REAL_COLOR_SWATCHES.map { it.iconColor }.toSet()

private data class PickerSlot(
    val label: String,
    val icon: AppIcon,
    val isCustomize: Boolean = false,
)

/**
 * Mochi Music (`realidkroo`) inspired App Icon Picker:
 * - 100% WYSIWYG: every tile renders the exact Android adaptive launcher drawable (`icon.iconRes`)
 *   that gets applied to the home screen and opening animation.
 * - Clean 3 sections: Music Paglu, Dark Glyph, and Apple Liquid Glass (no Neo-Brutalist icons).
 * - 12 real color swatches (2x6) that immediately update and apply the real Customize launcher icon.
 */
@Composable
fun CategorizedAppIconPicker(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeIcon by remember { mutableStateOf(AppIcon.current(context)) }
    var expanded by remember { mutableStateOf(false) }
    var customColor by remember {
        mutableStateOf(
            activeIcon.color.takeIf { it in SWATCH_COLORS_SET && it != AppIconColor.Teal }
                ?: AppIconColor.Red,
        )
    }

    val nb = neoBrutalistTheme()
    val nbP = if (nb) neoBrutalistPalette() else null
    val cardShape = RoundedCornerShape(22.dp)

    val applyIcon: (AppIcon) -> Unit = { target ->
        if (target != activeIcon) {
            activeIcon = target
            AppIcon.apply(context, target)
        }
    }

    val categoryOf: (AppIcon) -> String = { icon ->
        when (icon.color) {
            AppIconColor.Glass -> "Apple Liquid Glass"
            AppIconColor.Mono -> if (icon.dark) "Music Paglu" else "Dark Glyph"
            AppIconColor.Adaptive -> if (icon.dark) "Dark Glyph" else "Music Paglu"
            else -> if (icon.dark) "Dark Glyph" else "Music Paglu"
        }
    }

    val solidRow = listOf(
        PickerSlot("Black", AppIcon.MonoDark),
        PickerSlot("Material U", AppIcon.Adaptive),
        PickerSlot("Teal", AppIcon.Teal),
        PickerSlot("Customize", AppIcon.of(customColor, dark = false), isCustomize = true),
    )
    val darkGlyphRow = listOf(
        PickerSlot("White", AppIcon.Mono),
        PickerSlot("Material U", AppIcon.AdaptiveDark),
        PickerSlot("Teal Dark", AppIcon.TealDark),
        PickerSlot("Customize", AppIcon.of(customColor, dark = true), isCustomize = true),
    )
    val glassRow = listOf(
        PickerSlot("Glass Dark", AppIcon.GlassDark),
        PickerSlot("Glass Light", AppIcon.Glass),
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(
                if (nbP != null) {
                    Modifier.neoBrutalist3DInteractive(
                        fill = nbP.surface,
                        borderColor = nbP.border,
                        shadowColor = nbP.shadow,
                        shape = cardShape,
                        borderWidth = 2.dp,
                        shadowOffset = 3.dp,
                    )
                } else {
                    Modifier
                        .clip(cardShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), cardShape)
                },
            )
            .padding(16.dp),
    ) {
        // Collapsible top preview header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RealLauncherIconPreview(
                iconRes = activeIcon.iconRes,
                size = 56.dp,
                selected = true,
                nbP = nbP,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(activeIcon.color.labelRes),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = nbP?.ink ?: MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = categoryOf(activeIcon),
                    style = MaterialTheme.typography.bodySmall,
                    color = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(nbP?.surfaceMuted ?: MaterialTheme.colorScheme.surfaceContainerHigh)
                    .then(
                        if (nbP != null) Modifier.border(1.5.dp, nbP.border, CircleShape) else Modifier,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = nbP?.ink ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column(modifier = Modifier.padding(top = 18.dp)) {
                IconRowSection(
                    title = "Music Paglu",
                    slots = solidRow,
                    activeIcon = activeIcon,
                    onPick = applyIcon,
                    nbP = nbP,
                )
                Spacer(Modifier.height(16.dp))

                IconRowSection(
                    title = "Dark Glyph",
                    slots = darkGlyphRow,
                    activeIcon = activeIcon,
                    onPick = applyIcon,
                    nbP = nbP,
                )
                Spacer(Modifier.height(16.dp))

                IconRowSection(
                    title = "Apple Liquid Glass",
                    slots = glassRow,
                    activeIcon = activeIcon,
                    onPick = applyIcon,
                    nbP = nbP,
                    fillFourColumns = true,
                )

                Spacer(Modifier.height(20.dp))

                // 12-color Mochi swatch grid (2 rows x 6 circles)
                val row1 = remember { REAL_COLOR_SWATCHES.take(6) }
                val row2 = remember { REAL_COLOR_SWATCHES.drop(6) }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf(row1, row2).forEach { swatches ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            swatches.forEach { swatch ->
                                val isSelectedColor = activeIcon.color == swatch.iconColor
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatch.previewColor)
                                        .border(
                                            width = if (isSelectedColor) 3.dp else if (nbP != null) 1.5.dp else 1.dp,
                                            color = when {
                                                isSelectedColor && nbP != null -> nbP.border
                                                isSelectedColor -> MaterialTheme.colorScheme.onSurface
                                                nbP != null -> nbP.border.copy(alpha = 0.7f)
                                                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                            },
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            customColor = swatch.iconColor
                                            val useDark = activeIcon.dark && activeIcon.color !in listOf(
                                                AppIconColor.Mono,
                                                AppIconColor.Glass,
                                            )
                                            applyIcon(AppIcon.of(swatch.iconColor, dark = useDark))
                                        },
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Your home screen can take a few seconds to show the new icon. Opening Music Paglu starts from that icon and color too.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
                    color = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IconRowSection(
    title: String,
    slots: List<PickerSlot>,
    activeIcon: AppIcon,
    onPick: (AppIcon) -> Unit,
    nbP: com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistPalette?,
    fillFourColumns: Boolean = false,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            slots.forEach { slot ->
                val isSelected = slot.icon == activeIcon
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onPick(slot.icon) }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    RealLauncherIconPreview(
                        iconRes = slot.icon.iconRes,
                        size = 56.dp,
                        selected = isSelected,
                        nbP = nbP,
                    )
                    Spacer(Modifier.height(7.dp))
                    if (slot.isCustomize) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    when {
                                        isSelected && nbP != null -> nbP.accentYellow
                                        isSelected -> MaterialTheme.colorScheme.onSurface
                                        nbP != null -> nbP.surfaceMuted
                                        else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                    },
                                )
                                .then(
                                    if (nbP != null) Modifier.border(1.5.dp, nbP.border, RoundedCornerShape(50))
                                    else Modifier,
                                )
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = slot.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.2).sp,
                                ),
                                color = when {
                                    isSelected && nbP != null -> nbP.ink
                                    isSelected -> MaterialTheme.colorScheme.surface
                                    nbP != null -> nbP.ink
                                    else -> MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    } else {
                        Text(
                            text = slot.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            ),
                            color = when {
                                isSelected && nbP != null -> nbP.ink
                                isSelected -> MaterialTheme.colorScheme.primary
                                nbP != null -> nbP.inkMuted
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (fillFourColumns && slots.size < 4) {
                repeat(4 - slots.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun RealLauncherIconPreview(
    iconRes: Int,
    size: Dp,
    selected: Boolean,
    nbP: com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistPalette?,
) {
    val shape = RoundedCornerShape(15.dp)
    val ringColor = when {
        selected && nbP != null -> nbP.border
        selected -> MaterialTheme.colorScheme.onSurface
        nbP != null -> nbP.border.copy(alpha = 0.28f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    }
    val ringWidth = if (selected) 2.5.dp else 1.dp

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .border(ringWidth, ringColor, shape),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { ctx ->
                ImageView(ctx).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                }
            },
            update = { iv ->
                iv.setImageResource(iconRes)
            },
            modifier = Modifier.fillMaxSize(),
        )
    }
}
