package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemePreference
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexoraDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexora_settings")

data class UserSettings(
    val themePreference: ThemePreference = ThemePreference.DARK,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val fontScale: Float = 1.0f,
    val language: String = "English",
    val onboardingCompleted: Boolean = false,
    val guestMode: Boolean = false,
    val localDisplayName: String = "Explorer",
    val localBio: String = "Exploring the NEXORA digital universe.",
    val notificationsSeeded: Boolean = false,
    val lastBackupMillis: Long = 0L
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val SOUND = booleanPreferencesKey("sound_enabled")
        val HAPTICS = booleanPreferencesKey("haptics_enabled")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LANGUAGE = stringPreferencesKey("language")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val GUEST_MODE = booleanPreferencesKey("guest_mode")
        val LOCAL_NAME = stringPreferencesKey("local_display_name")
        val LOCAL_BIO = stringPreferencesKey("local_bio")
        val NOTIFICATIONS_SEEDED = booleanPreferencesKey("notifications_seeded")
        val LAST_BACKUP = stringPreferencesKey("last_backup_millis")
    }

    val settingsFlow: Flow<UserSettings> = context.nexoraDataStore.data.map { prefs ->
        val rawTheme = prefs[Keys.THEME] ?: ThemePreference.DARK.name
        val theme = ThemePreference.entries.firstOrNull { it.name == rawTheme } ?: ThemePreference.DARK
        UserSettings(
            themePreference = theme,
            soundEnabled = prefs[Keys.SOUND] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS] ?: true,
            fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            language = prefs[Keys.LANGUAGE] ?: "English",
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            guestMode = prefs[Keys.GUEST_MODE] ?: false,
            localDisplayName = prefs[Keys.LOCAL_NAME] ?: "Explorer",
            localBio = prefs[Keys.LOCAL_BIO] ?: "Exploring the NEXORA digital universe.",
            notificationsSeeded = prefs[Keys.NOTIFICATIONS_SEEDED] ?: false,
            lastBackupMillis = prefs[Keys.LAST_BACKUP]?.toLongOrNull() ?: 0L
        )
    }

    suspend fun setTheme(theme: ThemePreference) {
        context.nexoraDataStore.edit { it[Keys.THEME] = theme.name }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.nexoraDataStore.edit { it[Keys.SOUND] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.nexoraDataStore.edit { it[Keys.HAPTICS] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.nexoraDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setLanguage(language: String) {
        context.nexoraDataStore.edit { it[Keys.LANGUAGE] = language }
    }

    suspend fun setOnboardingCompleted(done: Boolean) {
        context.nexoraDataStore.edit { it[Keys.ONBOARDING_DONE] = done }
    }

    suspend fun setGuestMode(guest: Boolean) {
        context.nexoraDataStore.edit { it[Keys.GUEST_MODE] = guest }
    }

    suspend fun setLocalProfile(name: String, bio: String) {
        context.nexoraDataStore.edit {
            it[Keys.LOCAL_NAME] = name.trim().ifBlank { "Explorer" }
            it[Keys.LOCAL_BIO] = bio.trim()
        }
    }

    suspend fun markNotificationsSeeded() {
        context.nexoraDataStore.edit { it[Keys.NOTIFICATIONS_SEEDED] = true }
    }

    suspend fun setLastBackupMillis(millis: Long) {
        context.nexoraDataStore.edit { it[Keys.LAST_BACKUP] = millis.toString() }
    }
}
