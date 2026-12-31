package com.sudhanshu.musicpaglu.ui.components

import com.sudhanshu.musicpaglu.ui.screens.GlassMenuPanel
import com.sudhanshu.musicpaglu.ui.screens.MenuHeading
import com.sudhanshu.musicpaglu.ui.screens.destructiveRed
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sudhanshu.musicpaglu.R
import com.sudhanshu.musicpaglu.auth.GoogleAccountSession
import com.sudhanshu.musicpaglu.auth.YouTubeProfile
import com.sudhanshu.musicpaglu.data.AccountPlan
import com.sudhanshu.musicpaglu.data.AccountPlanState
import com.sudhanshu.musicpaglu.data.settings.AppSettings
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.chrisbanes.haze.HazeState

/**
 * Shared compact selector for every visible YouTube account avatar. Styled on
 * the same frosted [GlassMenuPanel] as [HomeDialMenu], with clean grouped
 * sections for Settings/Stats/Offline and Accounts.
 */
@Composable
fun AccountProfileSelector(
    visible: Boolean,
    accounts: List<GoogleAccountSession>,
    activeAccountId: String?,
    activeProfileId: String?,
    hazeState: HazeState,
    onSelect: (GoogleAccountSession, YouTubeProfile) -> Unit,
    onAddAccount: () -> Unit,
    onRemoveAccount: (GoogleAccountSession) -> Unit,
    onOpenStats: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var managing by remember(visible) { mutableStateOf(false) }
    val plans by AccountPlanState.youtubePlans.collectAsStateWithLifecycle()
    val offlineOn by AppSettings.offlineMode.collectAsStateWithLifecycle()
    val menuContext = LocalContext.current
    GlassMenuPanel(
        visible = visible,
        hazeState = hazeState,
        onDismiss = onDismiss,
    ) {
        Column(
            modifier
                .widthIn(min = MENU_MIN_WIDTH, max = MENU_MAX_WIDTH)
                .verticalScroll(rememberScrollState()),
        ) {
            MenuHeading(stringResource(R.string.settings))
            SelectorAction(
                icon = Icons.Rounded.Settings,
                label = stringResource(R.string.settings),
                trailingChevron = true,
                onClick = onOpenSettings,
            )
            SelectorAction(
                icon = Icons.Rounded.BarChart,
                label = stringResource(R.string.stats),
                trailingChevron = true,
                onClick = onOpenStats,
            )
            DialSwitch(
                label = "Offline mode",
                checked = offlineOn,
                onChange = { next ->
                    AppSettings.setOfflineMode(next)
                    DialToast.makeText(
                        menuContext,
                        if (next) "Offline Mode ON — Downloaded & local songs only" else "Online Mode — Streaming enabled",
                        android.widget.Toast.LENGTH_SHORT,
                        if (next) ToastGlyph.WARNING else ToastGlyph.DONE,
                    ).show()
                },
            )

            val segmented = LocalSegmentGroups.current != null
            if (segmented) GroupBreak()
            MenuHeading(stringResource(R.string.switch_account))
            accounts.forEachIndexed { index, account ->
                if (segmented && index > 0) GroupBreak()
                Text(
                    text = account.email.ifBlank { account.name.ifBlank { stringResource(R.string.accounts) } },
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalContentColor.current.copy(alpha = 0.65f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                )
                account.profiles.forEach { profile ->
                    ProfileRow(
                        profile = profile,
                        selected = account.accountId == activeAccountId && profile.profileId == activeProfileId,
                        managing = managing,
                        onClick = { onSelect(account, profile); onDismiss() },
                        onRemove = { onRemoveAccount(account) },
                        plan = plans["${account.accountId}:${profile.profileId}"],
                    )
                }
            }
            if (segmented) GroupBreak()
            SelectorAction(Icons.Rounded.Add, stringResource(R.string.add_account), onClick = onAddAccount)
            SelectorAction(Icons.Rounded.ManageAccounts, stringResource(R.string.manage_accounts)) { managing = !managing }
        }
    }
}

/** The air between two groups of containers: see [IosMenuSeparator]. */
@Composable private fun GroupBreak() {
    androidx.compose.foundation.layout.Box(
        Modifier
            .fillMaxWidth()
            .height(SEGMENT_GROUP_GAP - SEGMENT_ROW_GAP)
            .menuSegmentBreak(),
    )
}

/** The menu's width: matching [HomeDialMenu]. */
private val MENU_MIN_WIDTH = 280.dp
private val MENU_MAX_WIDTH = 340.dp

@Composable private fun ProfileRow(
    profile: YouTubeProfile,
    selected: Boolean,
    managing: Boolean,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    plan: AccountPlan? = null,
) {
    val description = stringResource(if (selected) R.string.selected_account else R.string.switch_account)
    Row(
        Modifier
            .fillMaxWidth()
            .groupedRow()
            .heightIn(min = 54.dp)
            .clickable(role = Role.RadioButton, onClick = if (managing) onRemove else onClick)
            .semantics { contentDescription = description }
            .padding(horizontal = 20.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier
                .size(42.dp)
                .then(if (selected) Modifier.border(2.dp, LocalContentColor.current.copy(alpha = 0.9f), CircleShape) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            if (profile.avatar != null) {
                AsyncImage(
                    profile.avatar,
                    null,
                    Modifier.size(34.dp).clip(CircleShape),
                    contentScale = com.sudhanshu.musicpaglu.ui.components.thumbnailContentScale(),
                )
            } else {
                Icon(Icons.Rounded.Person, null, Modifier.size(34.dp), tint = LocalContentColor.current.copy(alpha = 0.7f))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(profile.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                profile.handle.ifBlank { stringResource(if (profile.isBrandAccount) R.string.brand_account else R.string.personal) },
                style = MaterialTheme.typography.bodySmall,
                color = LocalContentColor.current.copy(alpha = 0.65f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (managing) {
            Text(stringResource(R.string.sign_out), color = destructiveRed(), modifier = Modifier.padding(start = 16.dp))
        } else if (plan != null && plan != AccountPlan.UNKNOWN) {
            PlanBadge(plan, Modifier.padding(start = 16.dp))
        }
    }
}

@Composable private fun SelectorAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    trailingChevron: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .groupedRow()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = label }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(14.dp))
        Text(label, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (trailingChevron) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = LocalContentColor.current.copy(alpha = 0.45f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
