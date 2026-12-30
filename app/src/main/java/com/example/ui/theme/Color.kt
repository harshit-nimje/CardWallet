package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Smartly Muted Satisfying Pastel Palette (Non-minty, quiet luxury fintech aesthetic)
var isDarkUi by mutableStateOf(false)
/** null = follow the system */
var darkOverride by mutableStateOf<Boolean?>(null)

val PastelSand: Color get() = if (isDarkUi) Color(0xFFCFBCFF) else Color(0xFF6B46D9)
val PastelSandDark: Color get() = if (isDarkUi) Color(0xFF4A3788) else Color(0xFFE9DDFF)

val PastelClay: Color get() = if (isDarkUi) Color(0xFFFFB1C8) else Color(0xFFB4265A)
val PastelClayDark: Color get() = if (isDarkUi) Color(0xFF7B2949) else Color(0xFFFFD9E2)

val PastelLavender: Color get() = if (isDarkUi) Color(0xFFE3B5FF) else Color(0xFF8E3FB8)
val PastelLavenderDark: Color get() = if (isDarkUi) Color(0xFF5B2A7A) else Color(0xFFF5D9FF)

val PastelSlate: Color get() = if (isDarkUi) Color(0xFFA8C8FF) else Color(0xFF1F62B8)
val PastelSlateDark: Color get() = if (isDarkUi) Color(0xFF13468A) else Color(0xFFD6E3FF)

val PastelSage: Color get() = if (isDarkUi) Color(0xFF9BD8A0) else Color(0xFF1F7A45)
val PastelSageDark: Color get() = if (isDarkUi) Color(0xFF0F5223) else Color(0xFFCDF2D6)

// Backward-compatible semantic pastel aliases (remapped to muted, elegant non-neon tones)
val PastelMint: Color get() = PastelSand
val PastelMintDark: Color get() = PastelSandDark
val PastelPeach: Color get() = PastelClay
val PastelPeachDark: Color get() = PastelClayDark
val PastelSky: Color get() = PastelSlate
val PastelSkyDark: Color get() = PastelSlateDark
val PastelRose: Color get() = if (isDarkUi) Color(0xFFFFB4AB) else Color(0xFFBA1A1A)
val PastelRoseDark: Color get() = if (isDarkUi) Color(0xFF8C1D18) else Color(0xFFFFDAD6)
val PastelLemon: Color get() = if (isDarkUi) Color(0xFFF5C24C) else Color(0xFF8A6100)
val PastelLemonDark: Color get() = if (isDarkUi) Color(0xFF5C4300) else Color(0xFFFFE7A8)

// Muted theme aliases for previous high-contrast tokens
val NeonCyan: Color get() = PastelSand
val ElectricPurple: Color get() = PastelLavender
val SunsetRose: Color get() = PastelClay

// Pure AMOLED Black & Refined Low-Glare Surfaces
val DarkBackground: Color get() = if (isDarkUi) Color(0xFF15121C) else Color(0xFFFFF8F1)
val DarkSurface: Color get() = if (isDarkUi) Color(0xFF211D2B) else Color(0xFFFFFFFF)
val DarkSurfaceVariant: Color get() = if (isDarkUi) Color(0xFF2C2738) else Color(0xFFF6ECE4)
val DarkSurfaceGlass: Color get() = if (isDarkUi) Color(0xFF1C1825) else Color(0xFFFFFBF7)
val DarkBorder: Color get() = if (isDarkUi) Color(0xFF3D374B) else Color(0xFFEADDD3)
val DarkDivider: Color get() = if (isDarkUi) Color(0xFF332E40) else Color(0xFFF0E4DA)

// Light Theme (Clean Minimal)
val LightBackground = Color(0xFFF9F9FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF0F1F5)
val LightBorder = Color(0xFFE2E4EB)

val TextPrimary: Color get() = if (isDarkUi) Color(0xFFF1ECF8) else Color(0xFF231A2E)
val TextSecondary: Color get() = if (isDarkUi) Color(0xFFCAC4D4) else Color(0xFF5C5266)
val TextMuted: Color get() = if (isDarkUi) Color(0xFF958FA1) else Color(0xFF857A8F)

// Soft Card Gradients - Tactile, Physical, Refined Materials
// Tactile Card Finishes - Rich Luxury Gradients with High-Contrast Luminous Accents
object CardGradients {
    // 1. Warm Cashmere Sandstone
    val SandstoneBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF2C241E), Color(0xFF3B3028), Color(0xFF1E1712))
    )
    // 2. Midnight Lavender / Royal Amethyst
    val LavenderMistBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF241C35), Color(0xFF382956), Color(0xFF181224))
    )
    // 3. Terracotta Rust / Obsidian Amber
    val TerracottaBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF351F18), Color(0xFF4C2A1E), Color(0xFF20120D))
    )
    // 4. Cobalt Titanium / Deep Sapphire Slate
    val SlateSteelBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF162332), Color(0xFF1F3249), Color(0xFF0F1823))
    )
    // 5. Deep Forest Emerald
    val SageStoneBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF14291B), Color(0xFF1F3D29), Color(0xFF0E1C12))
    )
    // 6. Brushed Graphite Carbon
    val BrushedGraphiteBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF1B1B20), Color(0xFF282830), Color(0xFF121216))
    )
    val VelvetObsidianBrush = BrushedGraphiteBrush

    fun getBrush(colorKey: String): Brush {
        return when (colorKey) {
            "obsidian_gold", "peach_sunset" -> TerracottaBrush
            "electric_purple", "lavender_dream" -> LavenderMistBrush
            "sunset_blaze", "rose_blossom" -> TerracottaBrush
            "emerald_matrix", "lemon_zest" -> SageStoneBrush
            "deep_stealth", "sky_aura" -> SlateSteelBrush
            else -> SandstoneBrush
        }
    }

    fun getPrimaryColor(colorKey: String): Color {
        return when (colorKey) {
            "obsidian_gold", "peach_sunset" -> Color(0xFFE2B08C)
            "electric_purple", "lavender_dream" -> Color(0xFFD6CEF2)
            "sunset_blaze", "rose_blossom" -> Color(0xFFE8BAC4)
            "emerald_matrix", "lemon_zest" -> Color(0xFFBCE3C4)
            "deep_stealth", "sky_aura" -> Color(0xFFBAD2EC)
            else -> Color(0xFFF3ECE0)
        }
    }

    fun getAccentDarkColor(colorKey: String): Color {
        return when (colorKey) {
            "obsidian_gold", "peach_sunset" -> Color(0xFF4C2A1E)
            "electric_purple", "lavender_dream" -> Color(0xFF382956)
            "sunset_blaze", "rose_blossom" -> Color(0xFF45222A)
            "emerald_matrix", "lemon_zest" -> Color(0xFF1B3D25)
            "deep_stealth", "sky_aura" -> Color(0xFF192C40)
            else -> Color(0xFF3B3028)
        }
    }
}
