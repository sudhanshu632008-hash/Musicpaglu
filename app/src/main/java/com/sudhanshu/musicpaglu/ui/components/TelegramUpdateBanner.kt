package com.sudhanshu.musicpaglu.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalist3DInteractive
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistPalette
import com.sudhanshu.musicpaglu.ui.theme.neoBrutalistTheme

const val OFFICIAL_TELEGRAM_URL = "https://t.me/officialMusicpaglu"

/**
 * Animated community banner shown once per app version update right after launch.
 * Works cleanly across every theme (Neo-Brutalist, Light, Dark, AMOLED, Material You).
 */
@Composable
fun TelegramUpdateBanner(
    visible: Boolean,
    versionName: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val nb = neoBrutalistTheme()
    val nbP = if (nb) neoBrutalistPalette() else null
    val cardShape = RoundedCornerShape(20.dp)
    val btnShape = RoundedCornerShape(12.dp)

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow,
                ),
                initialOffsetY = { it / 2 },
            ),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 }),
        modifier = modifier,
    ) {
        val containerFill = nbP?.surface ?: MaterialTheme.colorScheme.surfaceContainerHigh
        val borderColor = nbP?.border ?: MaterialTheme.colorScheme.outlineVariant
        val accentFill = nbP?.accentCobalt ?: MaterialTheme.colorScheme.primary
        val accentText = nbP?.onAccentCobalt ?: MaterialTheme.colorScheme.onPrimary
        val titleColor = nbP?.ink ?: MaterialTheme.colorScheme.onSurface
        val bodyColor = nbP?.inkMuted ?: MaterialTheme.colorScheme.onSurfaceVariant

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .then(
                    if (nbP != null) {
                        Modifier.neoBrutalist3DInteractive(
                            fill = containerFill,
                            borderColor = nbP.border,
                            shadowColor = nbP.shadow,
                            shape = cardShape,
                            borderWidth = 2.5.dp,
                            shadowOffset = 5.dp,
                        )
                    } else {
                        Modifier
                            .clip(cardShape)
                            .background(containerFill)
                            .border(1.dp, borderColor.copy(alpha = 0.6f), cardShape)
                    }
                )
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentFill)
                        .then(
                            if (nbP != null) Modifier.border(2.dp, nbP.border, CircleShape)
                            else Modifier
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = null,
                        tint = accentText,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Join on Telegram",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(nbP?.accentYellow ?: MaterialTheme.colorScheme.primaryContainer)
                                .then(
                                    if (nbP != null) Modifier.border(1.5.dp, nbP.border, RoundedCornerShape(6.dp))
                                    else Modifier
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "v$versionName",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                color = nbP?.onAccentYellow ?: MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Get new updates, share feedback & suggest features.",
                        style = MaterialTheme.typography.bodySmall,
                        color = bodyColor,
                        maxLines = 2,
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Left side: Don't show (until next update)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (nbP != null) {
                                Modifier.neoBrutalist3DInteractive(
                                    fill = nbP.surfaceMuted,
                                    borderColor = nbP.border,
                                    shadowColor = nbP.shadow,
                                    shape = btnShape,
                                    borderWidth = 2.dp,
                                    shadowOffset = 2.dp,
                                )
                            } else {
                                Modifier
                                    .clip(btnShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            }
                        )
                        .clickable { onDismiss() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Don't show",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = titleColor,
                        maxLines = 1,
                    )
                }

                // Right side: Join Telegram
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .then(
                            if (nbP != null) {
                                Modifier.neoBrutalist3DInteractive(
                                    fill = accentFill,
                                    borderColor = nbP.border,
                                    shadowColor = nbP.shadow,
                                    shape = btnShape,
                                    borderWidth = 2.dp,
                                    shadowOffset = 3.dp,
                                )
                            } else {
                                Modifier
                                    .clip(btnShape)
                                    .background(accentFill)
                            }
                        )
                        .clickable {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, Uri.parse(OFFICIAL_TELEGRAM_URL))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                )
                            }
                            onDismiss()
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Join Telegram",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = if (nbP != null) accentText else Color.White,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
