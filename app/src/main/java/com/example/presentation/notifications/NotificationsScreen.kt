package com.example.presentation.notifications

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAlert
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.NotificationEntity
import com.example.services.NotificationHelper
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraEmptyState
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.PulseAmber
import com.example.ui.theme.SignalEmerald
import com.example.utils.Formatters

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    onCreateReminder: (String, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(NotificationHelper.hasNotificationPermission(context)) }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            onCreateReminder("Notifications Enabled", "NEXORA can now deliver task reminders and timer alerts.", true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(
            title = "Notifications",
            subtitle = "${notifications.count { !it.read }} unread alerts",
            onBack = onBack,
            actions = {
                if (notifications.isNotEmpty()) {
                    IconButton(
                        onClick = onMarkAllRead,
                        modifier = Modifier.testTag("notif_mark_all_read")
                    ) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = "Mark all read", tint = ElectricCyan)
                    }
                    TextButton(onClick = onClearAll, modifier = Modifier.testTag("notif_clear_all")) {
                        Text("Clear")
                    }
                }
            }
        )

        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            NexoraGlassCard(
                borderColor = PulseAmber.copy(alpha = 0.45f),
                onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = PulseAmber)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable System Alerts", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Tap to grant notification permission for timer & task reminders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            NexoraEmptyState(
                icon = Icons.Rounded.NotificationsNone,
                title = "All caught up",
                description = "No notifications right now. Reminders and updates will appear here.",
                actionText = "Send Test Reminder",
                onAction = {
                    onCreateReminder(
                        "Focus Reminder",
                        "Take a 5-minute reset or review your pinned tasks inside NEXORA.",
                        hasPermission
                    )
                }
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { n ->
                    val (icon, color) = when (n.type) {
                        "WELCOME" -> Icons.Rounded.WavingHand to SignalEmerald
                        "REMINDER" -> Icons.Rounded.AddAlert to PulseAmber
                        "ALERT" -> Icons.Rounded.Campaign to NeonMagenta
                        else -> Icons.Rounded.NotificationsActive to ElectricCyan
                    }
                    NexoraGlassCard(
                        onClick = { onMarkRead(n.id) },
                        borderColor = if (n.read) null else color.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = n.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!n.read) {
                                        NeonStatusBadge("NEW", color)
                                    } else {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = "Read", tint = CosmicViolet, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = n.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        Formatters.formatRelativeTime(n.createdAtMillis),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    IconButton(onClick = { onDelete(n.id) }) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete notification",
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
