package com.sudhanshu.musicpaglu.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sudhanshu.musicpaglu.data.settings.AppSettings
import com.sudhanshu.musicpaglu.ui.haptics.Haptic
import com.sudhanshu.musicpaglu.ui.haptics.rememberHaptics
import com.sudhanshu.musicpaglu.ui.theme.NeoBrutalistTokens
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistShadow
import kotlin.math.abs
import kotlin.math.roundToInt

private val DockPillShape = RoundedCornerShape(percent = 50)
private val DockTabGap = 4.dp

/**
 * Neo-Brutalist (BETA) slidable floating pill navigation dock:
 * - Preserves the app's natural capsule/pill dock silhouette with a crisp 2dp ink border
 *   and 4dp hard offset pill shadow on raised cream/dark paper.
 * - Supports smooth horizontal drag-to-slide across tabs with a single sliding Cobalt
 *   3D pill indicator, haptic ticks on tab crossings, and zero-recomposition motion.
 */
@Composable
fun NeoBrutalistNavigationBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    compact: () -> Boolean = { false },
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val density = LocalDensity.current
    val reduceAnimation by AppSettings.reduceAnimation.collectAsStateWithLifecycle()
    val small by animateFloatAsState(
        targetValue = if (compact()) 1f else 0f,
        animationSpec = if (reduceAnimation) snap() else tween(160),
        label = "nbBarSmall",
    )

    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)
    var dragOffset by remember { mutableFloatStateOf(0f) }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }

    val gapPx = with(density) { DockTabGap.toPx() }
    val n = tabs.size
    val tabWidthPx = if (rowSize.width > 0 && n > 0) (rowSize.width - gapPx * (n - 1)) / n else 0f
    val tabStepPx = if (rowSize.width > 0 && n > 0) (rowSize.width + gapPx) / n else 0f
    val safeIndex = selectedIndex.coerceIn(0, (n - 1).coerceAtLeast(0))
    val maxOffsetPx = if (n > 1) (n - 1) * tabStepPx else 0f
    val pillTargetPx = if (tabStepPx > 0f) {
        (safeIndex * tabStepPx + dragOffset).coerceIn(0f, maxOffsetPx)
    } else {
        0f
    }

    val animatedPillOffset by animateFloatAsState(
        targetValue = pillTargetPx,
        animationSpec = if (reduceAnimation) snap() else spring(
            dampingRatio = 0.78f,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "nbPillSlide",
    )

    val activeSlideIndex = if (tabStepPx > 0f && abs(dragOffset) > 1f) {
        (pillTargetPx / tabStepPx).roundToInt().coerceIn(0, (n - 1).coerceAtLeast(0))
    } else {
        safeIndex
    }

    LaunchedEffect(selectedIndex) {
        dragOffset = 0f
        lastHapticTab = selectedIndex
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .height(lerp(NB_BAR_HEIGHT, NB_BAR_HEIGHT_COMPACT, small))
                .neoBrutalistShadow(
                    offset = NeoBrutalistTokens.ShadowStandard,
                    color = p.shadow,
                    shape = DockPillShape,
                )
                .clip(DockPillShape)
                .background(p.surface, DockPillShape)
                .border(
                    width = NeoBrutalistTokens.BorderStandard,
                    color = p.border,
                    shape = DockPillShape,
                )
                .padding(horizontal = 7.dp, vertical = 5.dp),
        ) {
            // Sliding Cobalt Neo-Brutalist active pill indicator
            if (tabWidthPx > 0f && rowSize.height > 0 && selectedIndex in tabs.indices) {
                Box(
                    modifier = Modifier
                        .width(with(density) { tabWidthPx.toDp() })
                        .height(with(density) { rowSize.height.toDp() })
                        .graphicsLayer { translationX = animatedPillOffset }
                        .neoBrutalistShadow(
                            offset = 2.dp,
                            color = p.shadow,
                            shape = DockPillShape,
                        )
                        .clip(DockPillShape)
                        .background(p.accentCobalt, DockPillShape)
                        .border(
                            width = NeoBrutalistTokens.BorderStandard,
                            color = p.border,
                            shape = DockPillShape,
                        ),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { rowSize = it }
                    .pointerInput(n, tabStepPx) {
                        if (n <= 1 || tabStepPx <= 0f) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragStart = {
                                dragOffset = 0f
                                lastHapticTab = currentSelectedIndex
                            },
                            onDragCancel = { dragOffset = 0f },
                            onDragEnd = {
                                val target = ((currentSelectedIndex * tabStepPx + dragOffset) / tabStepPx)
                                    .roundToInt()
                                    .coerceIn(0, n - 1)
                                dragOffset = 0f
                                if (target != currentSelectedIndex) {
                                    currentOnTabSelected(target)
                                }
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val minDrag = -currentSelectedIndex * tabStepPx
                                val maxDrag = (n - 1 - currentSelectedIndex) * tabStepPx
                                dragOffset = (dragOffset + dragAmount).coerceIn(minDrag, maxDrag)
                                val hovered = ((currentSelectedIndex * tabStepPx + dragOffset) / tabStepPx)
                                    .roundToInt()
                                    .coerceIn(0, n - 1)
                                if (hovered != lastHapticTab) {
                                    lastHapticTab = hovered
                                    haptics.play(Haptic.Select)
                                }
                            },
                        )
                    },
                horizontalArrangement = Arrangement.spacedBy(DockTabGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                tabs.forEachIndexed { index, tab ->
                    NeoBrutalistNavItem(
                        tab = tab,
                        selected = index == activeSlideIndex,
                        labelShown = 1f - small,
                        onClick = { onTabSelected(index) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun NeoBrutalistNavItem(
    tab: BottomTab,
    selected: Boolean,
    labelShown: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = neoBrutalistPalette()
    val haptics = rememberHaptics()
    val press = remember { MutableInteractionSource() }
    val iconTint = if (selected) p.onAccentCobalt else p.ink.copy(alpha = 0.85f)
    val labelTint = if (selected) p.onAccentCobalt else p.inkMuted

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(DockPillShape)
            .navTabClickable(tab, press, indication = null, role = Role.Tab) {
                if (!selected) haptics.play(Haptic.Select)
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = iconTint,
            modifier = Modifier.size(if (selected) 22.dp else 21.dp),
        )
        if (labelShown > 0.05f) {
            Spacer(Modifier.height(1.5.dp))
            Text(
                text = tab.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    letterSpacing = 0.1.sp,
                ),
                color = labelTint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.graphicsLayer { alpha = labelShown },
            )
        }
    }
}

private val NB_BAR_HEIGHT = 64.dp
private val NB_BAR_HEIGHT_COMPACT = 52.dp
