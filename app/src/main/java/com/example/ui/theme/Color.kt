package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// NEXORA Signature Palette — Obsidian, Deep Purple, Electric Blue & Neon Gradients
val VoidBlack = Color(0xFF05030B)
val ObsidianSurface = Color(0xFF0C0818)
val GlassCardDark = Color(0xFF140F26)
val GlassCardElevatedDark = Color(0xFF1D1536)
val GlassStrokeDark = Color(0x28A78BFA)

val ElectricCyan = Color(0xFF00D4FF)
val ElectricBlue = Color(0xFF3B82F6)
val CosmicViolet = Color(0xFF8B5CF6)
val DeepPurple = Color(0xFF5B21B6)
val NeonMagenta = Color(0xFFD946EF)
val NeonIndigo = Color(0xFF6366F1)

val SignalEmerald = Color(0xFF10B981)
val PulseAmber = Color(0xFFF59E0B)
val AlertCoral = Color(0xFFF43F5E)

val InkLight = Color(0xFFF5F3FF)
val InkMuted = Color(0xFFA7A1C4)
val InkSubtle = Color(0xFF6F6891)

// Light Theme Companion — Celestial Mist
val CelestialBackground = Color(0xFFF4F2FC)
val CelestialSurface = Color(0xFFFFFFFF)
val CelestialSurfaceVariant = Color(0xFFECE8FB)
val CelestialOutline = Color(0xFFD5CDF2)
val InkDark = Color(0xFF110A29)
val InkDarkMuted = Color(0xFF564D78)
val PrimaryBlueLight = Color(0xFF0284C7)
val SecondaryVioletLight = Color(0xFF7C3AED)

// Reusable Brand Gradients
val NexoraPrimaryGradient = Brush.linearGradient(
    colors = listOf(ElectricCyan, NeonIndigo, CosmicViolet)
)

val NexoraButtonGradient = Brush.horizontalGradient(
    colors = listOf(ElectricCyan, ElectricBlue, CosmicViolet)
)

val NexoraAiGradient = Brush.linearGradient(
    colors = listOf(CosmicViolet, NeonMagenta, ElectricCyan)
)

val NexoraDarkBackdrop = Brush.verticalGradient(
    colors = listOf(VoidBlack, ObsidianSurface, Color(0xFF080514))
)

val NexoraLightBackdrop = Brush.verticalGradient(
    colors = listOf(Color(0xFFF7F5FF), CelestialBackground, Color(0xFFEEE9FF))
)
