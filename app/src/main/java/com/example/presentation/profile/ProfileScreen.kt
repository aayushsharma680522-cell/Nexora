package com.example.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.data.local.UserSettings
import com.example.services.onGoogleSignInClicked
import com.example.services.performSignOut
import com.example.ui.components.NeonStatusBadge
import com.example.ui.components.NexoraGlassCard
import com.example.ui.components.NexoraGradientButton
import com.example.ui.theme.AlertCoral
import com.example.ui.theme.CosmicViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.ThemePreference

@Composable
fun ProfileScreen(
    displayName: String,
    email: String?,
    photoUrl: String?,
    isSignedIn: Boolean,
    settings: UserSettings,
    onUpdateProfile: (String, String) -> Unit,
    onSetTheme: (ThemePreference) -> Unit,
    onSetLanguage: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onSignedOut: () -> Unit,
    onGoogleSignedIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var showEditDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var authError by remember { mutableStateOf<String?>(null) }

    val languages = listOf("English", "Hindi", "Spanish", "French", "German", "Japanese")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Profile",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // User Header Card
        item {
            NexoraGlassCard(
                borderColor = ElectricCyan.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(ElectricCyan, CosmicViolet)))
                            .border(2.dp, ElectricCyan.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Profile photo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().clip(CircleShape)
                            )
                        } else {
                            Text(
                                text = displayName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(displayName, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = email ?: "Local Guest Account",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        NeonStatusBadge(
                            label = if (isSignedIn) "Google Verified" else "Guest Mode",
                            color = if (isSignedIn) SignalEmerald else CosmicViolet
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = settings.localBio,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                if (!isSignedIn) {
                    NexoraGradientButton(
                        text = "Sign in with Google to Sync",
                        icon = Icons.Rounded.AccountCircle,
                        onClick = {
                            authError = null
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = onGoogleSignedIn,
                                onAuthError = { authError = it },
                                scope = scope
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "profile_google_signin"
                    )
                    if (authError != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(authError.orEmpty(), color = AlertCoral, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    Button(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Profile")
                    }
                }
            }
        }

        // Settings Menu Group
        item {
            NexoraGlassCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                ProfileMenuItem(Icons.Rounded.Edit, "Edit Profile", displayName) { showEditDialog = true }
                ProfileMenuItem(Icons.Rounded.Settings, "Account & App Settings", "Theme, backup, sound, haptics") { onOpenSettings() }
                ProfileMenuItem(Icons.Rounded.DarkMode, "Theme Mode", settings.themePreference.name.lowercase().replaceFirstChar { it.uppercase() }) { showThemeDialog = true }
                ProfileMenuItem(Icons.Rounded.Language, "Language", settings.language) { showLanguageDialog = true }
                ProfileMenuItem(Icons.Rounded.Lock, "Privacy & Data", "Zero-trust isolation & offline control") {
                    infoDialog = "Privacy & Security" to
                        "Your notes, tasks, and chat sessions are stored locally inside Room on your device. When you sign in with Google, cloud backups are isolated under your private user path in Cloud Firestore."
                }
                ProfileMenuItem(Icons.Rounded.Info, "About NEXORA", "v1.0.0 · Your Digital Universe") {
                    infoDialog = "About NEXORA" to
                        "NEXORA — One App. Endless Possibilities.\n\nA unified Android suite featuring 15 offline-first smart tools, a Discover hub, persistent notes & task manager, and a streaming Gemini AI Assistant."
                }
                ProfileMenuItem(Icons.AutoMirrored.Rounded.HelpOutline, "Help & Support", "Tips & troubleshooting") {
                    infoDialog = "Help & Support" to
                        "• Offline tools work without internet.\n• AI Assistant requires an active connection.\n• Sign in with Google to back up and restore your notes & tasks across sessions.\n• Grant Camera & Mic permissions only when opening QR Scanner or Speech-to-Text."
                }
            }
        }

        // Logout / Exit Guest
        item {
            NexoraGlassCard(
                onClick = {
                    if (isSignedIn) {
                        performSignOut(credentialManager, scope, onSignedOut)
                    } else {
                        onSignedOut()
                    }
                },
                borderColor = AlertCoral.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth().testTag("profile_logout_button")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = AlertCoral)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isSignedIn) "Log Out" else "Exit Guest Mode",
                        style = MaterialTheme.typography.titleSmall,
                        color = AlertCoral,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showEditDialog) {
        var nameInput by remember { mutableStateOf(displayName) }
        var bioInput by remember { mutableStateOf(settings.localBio) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = bioInput,
                        onValueChange = { bioInput = it },
                        label = { Text("Bio") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(nameInput, bioInput)
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showThemeDialog) {
        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Choose Theme") },
            text = {
                Column {
                    ThemePreference.entries.forEach { pref ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetTheme(pref)
                                    showThemeDialog = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.themePreference == pref, onClick = {
                                onSetTheme(pref)
                                showThemeDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(
                                when (pref) {
                                    ThemePreference.DARK -> "Dark Mode (Default)"
                                    ThemePreference.LIGHT -> "Light Mode"
                                    ThemePreference.SYSTEM -> "System Default"
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showThemeDialog = false }) { Text("Close") } }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language") },
            text = {
                Column {
                    languages.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSetLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = settings.language == lang, onClick = {
                                onSetLanguage(lang)
                                showLanguageDialog = false
                            })
                            Spacer(Modifier.width(8.dp))
                            Text(lang)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }

    val dialogPair = infoDialog
    if (dialogPair != null) {
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(dialogPair.first) },
            text = { Text(dialogPair.second) },
            confirmButton = { TextButton(onClick = { infoDialog = null }) { Text("Got it") } }
        )
    }
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
