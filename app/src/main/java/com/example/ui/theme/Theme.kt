package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NexoraDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidBlack,
    primaryContainer = Color(0xFF0A2E42),
    onPrimaryContainer = Color(0xFFB8F1FF),
    secondary = CosmicViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF28184D),
    onSecondaryContainer = Color(0xFFE3D5FF),
    tertiary = NeonMagenta,
    onTertiary = VoidBlack,
    tertiaryContainer = Color(0xFF3E1248),
    onTertiaryContainer = Color(0xFFFAD1FF),
    background = VoidBlack,
    onBackground = InkLight,
    surface = ObsidianSurface,
    onSurface = InkLight,
    surfaceVariant = GlassCardDark,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = GlassCardDark,
    surfaceContainerHigh = GlassCardElevatedDark,
    surfaceContainerHighest = Color(0xFF271E47),
    outline = GlassStrokeDark,
    outlineVariant = Color(0x18FFFFFF),
    error = AlertCoral,
    onError = Color.White,
    errorContainer = Color(0xFF4C0D1D),
    onErrorContainer = Color(0xFFFFD8DF)
)

private val NexoraLightColorScheme = lightColorScheme(
    primary = PrimaryBlueLight,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6F1FF),
    onPrimaryContainer = Color(0xFF00263A),
    secondary = SecondaryVioletLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE4FF),
    onSecondaryContainer = Color(0xFF2B0A6B),
    tertiary = Color(0xFFA21CAF),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE7FE),
    onTertiaryContainer = Color(0xFF3E0544),
    background = CelestialBackground,
    onBackground = InkDark,
    surface = CelestialSurface,
    onSurface = InkDark,
    surfaceVariant = CelestialSurfaceVariant,
    onSurfaceVariant = InkDarkMuted,
    surfaceContainerLowest = CelestialSurface,
    surfaceContainerLow = Color(0xFFFAF8FF),
    surfaceContainer = CelestialSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE3DCF9),
    surfaceContainerHighest = Color(0xFFD8CFF5),
    outline = CelestialOutline,
    outlineVariant = Color(0xFFE4DEF7),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF540519)
)

val NexoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

enum class ThemePreference { DARK, LIGHT, SYSTEM }

@Immutable
data class NexoraExtras(
    val isDark: Boolean = true,
    val glassFillTop: Color = Color(0xE618122E),
    val glassFillBottom: Color = Color(0xCC0E0A1D),
    val glassBorder: Color = Color(0x33A78BFA),
    val neonGlow: Color = ElectricCyan,
    val success: Color = SignalEmerald,
    val warning: Color = PulseAmber,
)

val LocalNexoraExtras = staticCompositionLocalOf { NexoraExtras() }

@Composable
fun NEXORATheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val isDark = when (themePreference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val colorScheme = if (isDark) NexoraDarkColorScheme else NexoraLightColorScheme
    val extras = if (isDark) {
        NexoraExtras(
            isDark = true,
            glassFillTop = Color(0xE61A1333),
            glassFillBottom = Color(0xCC0E0A1E),
            glassBorder = Color(0x30A78BFA),
            neonGlow = ElectricCyan,
            success = SignalEmerald,
            warning = PulseAmber,
        )
    } else {
        NexoraExtras(
            isDark = false,
            glassFillTop = Color(0xF5FFFFFF),
            glassFillBottom = Color(0xEBF5F2FF),
            glassBorder = Color(0x387C3AED),
            neonGlow = PrimaryBlueLight,
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
        )
    }

    CompositionLocalProvider(LocalNexoraExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = nexoraTypography(fontScale),
            shapes = NexoraShapes,
            content = content
        )
    }
}
