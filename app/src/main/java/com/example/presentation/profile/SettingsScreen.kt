package com.example.presentation.profile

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.local.UserSettings
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraTopBar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ThemePreference
import com.example.utils.Formatters

@Composable
fun SettingsScreen(
    settings: UserSettings,
    isSignedIn: Boolean,
    isSyncing: Boolean,
    syncMessage: String?,
    onSetTheme: (ThemePreference) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetFontScale: (Float) -> Unit,
    onBackup: () -> Unit,
    onRestore: () -> Unit,
    onClearSyncMessage: () -> Unit,
    onBack: () -> Unit
) {
    var legalDialog by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        NexoraTopBar(title = "Settings", subtitle = "Customize your NEXORA universe", onBack = onBack)

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance
            item {
                NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemePreference.entries.forEach { pref ->
                            FilterChip(
                                selected = settings.themePreference == pref,
                                onClick = { onSetTheme(pref) },
                                label = {
                                    Text(
                                        when (pref) {
                                            ThemePreference.DARK -> "Dark"
                                            ThemePreference.LIGHT -> "Light"
                                            ThemePreference.SYSTEM -> "System"
                                        }
                                    )
                                },
                                modifier = Modifier.testTag("settings_theme_${pref.name.lowercase()}")
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.TextFields, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(10.dp))
                        Text("Font Size: ${(settings.fontScale * 100).toInt()}%", style = MaterialTheme.typography.titleSmall)
                    }
                    Slider(
                        value = settings.fontScale,
                        onValueChange = onSetFontScale,
                        valueRange = 0.85f..1.25f,
                        steps = 7,
                        modifier = Modifier.testTag("settings_font_slider")
                    )
                    Text(
                        "Preview: One App. Endless Possibilities.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Interaction & Feedback
            item {
                NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Interaction & Feedback", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sound Effects", style = MaterialTheme.typography.titleSmall)
                            Text("Button clicks & timer alerts", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.soundEnabled,
                            onCheckedChange = onSetSound,
                            modifier = Modifier.testTag("settings_sound_switch")
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Vibration, contentDescription = null, tint = ElectricCyan)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Haptic Feedback", style = MaterialTheme.typography.titleSmall)
                            Text("Subtle vibration on key actions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = onSetHaptics,
                            modifier = Modifier.testTag("settings_haptics_switch")
                        )
                    }
                }
            }

            // Cloud Backup & Restore
            item {
                NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Data Backup & Sync", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isSignedIn) {
                            val last = if (settings.lastBackupMillis > 0) Formatters.formatRelativeTime(settings.lastBackupMillis) else "Never"
                            "Connected to Cloud Firestore · Last backup: $last"
                        } else {
                            "Sign in with Google on the Profile tab to back up and restore your notes & tasks."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    if (isSyncing) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(10.dp))
                            Text("Syncing with cloud…")
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onBackup,
                                enabled = isSignedIn,
                                modifier = Modifier.weight(1f).testTag("settings_backup_button")
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Back Up")
                            }
                            OutlinedButton(
                                onClick = onRestore,
                                enabled = isSignedIn,
                                modifier = Modifier.weight(1f).testTag("settings_restore_button")
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Restore")
                            }
                        }
                    }
                    if (!syncMessage.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = onClearSyncMessage) {
                            Text(syncMessage, color = ElectricCyan)
                        }
                    }
                }
            }

            // Legal & Version
            item {
                NexoraGlassCard(modifier = Modifier.fillMaxWidth()) {
                    TextButton(
                        onClick = {
                            legalDialog = "Privacy Policy" to
                                "NEXORA stores personal notes, tasks, and preferences locally on your device using Android Room and DataStore. Cloud sync via Firebase Firestore is strictly scoped to your authenticated Google UID. Camera and microphone permissions are requested only when launching QR Scanner or Speech-to-Text."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Description, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text("Privacy Policy", modifier = Modifier.weight(1f))
                    }
                    TextButton(
                        onClick = {
                            legalDialog = "Terms & Conditions" to
                                "NEXORA is provided for personal productivity, learning, and utility use. AI Assistant responses are generated by Gemini models via Firebase AI Logic and should be verified for critical decisions."
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Gavel, contentDescription = null)
                        Spacer(Modifier.width(10.dp))
                        Text("Terms & Conditions", modifier = Modifier.weight(1f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(10.dp))
                        Text("App Version", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricCyan
                        )
                    }
                }
            }
        }
    }

    val legal = legalDialog
    if (legal != null) {
        AlertDialog(
            onDismissRequest = { legalDialog = null },
            title = { Text(legal.first) },
            text = { Text(legal.second) },
            confirmButton = { TextButton(onClick = { legalDialog = null }) { Text("Close") } }
        )
    }
}
