package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.MediaType
import com.example.domain.NotificationItem
import com.example.domain.Profile
import com.example.ui.theme.GiiCardElevated
import com.example.ui.theme.GiiCardSurface
import com.example.ui.theme.GiiCoral
import com.example.ui.theme.GiiGold
import com.example.ui.theme.GiiInkSolid
import com.example.ui.theme.GiiPeriwinkle
import com.example.ui.theme.GiiPillSurface
import com.example.ui.theme.GiiStrokeStrong
import com.example.ui.theme.GiiStrokeSubtle
import com.example.ui.theme.GiiTextMuted
import com.example.ui.theme.GiiTextPrimary
import com.example.ui.theme.GiiTextSecondary
import com.example.ui.tvFocusable
import java.util.Calendar

@Composable
fun GiiTopBar(
    profile: Profile,
    isDemoMode: Boolean,
    isCompact: Boolean,
    notifications: List<NotificationItem>,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationTargetClick: (MediaType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNotifications by remember { mutableStateOf(false) }

    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.greeting_morning
            in 12..17 -> R.string.greeting_afternoon
            else -> R.string.greeting_evening
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (isCompact) 14.dp else 22.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isCompact) {
            GiiBrandMark(compact = true)
            Spacer(modifier = Modifier.weight(1f))
            if (isDemoMode) {
                DemoChip()
            }
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .tvFocusable(
                        shape = CircleShape,
                        scaleOnFocus = 1.08f,
                        ringWidth = 2.dp,
                        onClick = onSearchClick
                    )
                    .background(GiiPillSurface)
                    .testTag("top_search_icon"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = stringResource(R.string.nav_search),
                    tint = GiiTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        } else {
            // Search pill (D-pad stop 1)
            Row(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .width(290.dp)
                    .height(48.dp)
                    .tvFocusable(
                        shape = RoundedCornerShape(24.dp),
                        scaleOnFocus = 1.04f,
                        ringWidth = 2.dp,
                        unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                        onClick = onSearchClick
                    )
                    .background(GiiPillSurface.copy(alpha = 0.85f))
                    .padding(horizontal = 16.dp)
                    .testTag("top_search_pill"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = GiiPeriwinkle,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = GiiTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            if (isDemoMode) {
                DemoChip()
            }

            // Greeting (D-pad stop 2)
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = stringResource(greetingRes, profile.name),
                    style = MaterialTheme.typography.titleSmall,
                    color = GiiTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Notifications bell (D-pad stop 3)
        Box(
            modifier = Modifier
                .size(48.dp)
                .tvFocusable(
                    shape = CircleShape,
                    scaleOnFocus = 1.08f,
                    ringWidth = 2.dp,
                    unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                    onClick = { showNotifications = true }
                )
                .background(GiiPillSurface.copy(alpha = 0.85f))
                .testTag("top_bell_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Notifications,
                contentDescription = stringResource(R.string.notifications_cd),
                tint = GiiTextPrimary,
                modifier = Modifier.size(21.dp)
            )
            if (notifications.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(GiiCoral)
                )
            }
        }

        // Profile avatar (D-pad stop 4)
        Box(
            modifier = Modifier
                .size(48.dp)
                .tvFocusable(
                    shape = CircleShape,
                    scaleOnFocus = 1.08f,
                    ringWidth = 2.dp,
                    onClick = onProfileClick
                )
                .testTag("top_avatar_button"),
            contentAlignment = Alignment.Center
        ) {
            ProfileAvatar(profile = profile, sizeDp = 38)
        }
    }

    if (showNotifications) {
        NotificationsDialog(
            notifications = notifications,
            onDismiss = { showNotifications = false },
            onSelect = { item ->
                showNotifications = false
                onNotificationTargetClick(item.mediaType, item.mediaId)
            }
        )
    }
}

@Composable
fun DemoChip(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(GiiGold.copy(alpha = 0.16f))
            .border(1.dp, GiiGold.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(GiiGold)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.demo_data_chip),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = GiiGold
        )
    }
}

@Composable
private fun NotificationsDialog(
    notifications: List<NotificationItem>,
    onDismiss: () -> Unit,
    onSelect: (NotificationItem) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = GiiInkSolid,
            border = BorderStroke(1.dp, GiiStrokeStrong),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.notifications_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = GiiTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("notifications_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = GiiTextSecondary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    notifications.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tvFocusable(
                                    shape = RoundedCornerShape(14.dp),
                                    scaleOnFocus = 1.03f,
                                    ringWidth = 2.dp,
                                    unfocusedBorder = BorderStroke(1.dp, GiiStrokeSubtle),
                                    onClick = { onSelect(item) }
                                )
                                .background(GiiCardSurface)
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GiiTextPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GiiTextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GiiPeriwinkle.copy(alpha = 0.2f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.badge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GiiPeriwinkle
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .tvFocusable(
                            shape = RoundedCornerShape(14.dp),
                            scaleOnFocus = 1.03f,
                            ringWidth = 2.dp,
                            onClick = onDismiss
                        )
                        .background(GiiCardElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.action_close),
                        style = MaterialTheme.typography.labelLarge,
                        color = GiiTextPrimary
                    )
                }
            }
        }
    }
}
