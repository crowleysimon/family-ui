package com.crowleysimon.family.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic cool-neutral and accent color tokens for the `family-ui` v2
 * "Flush Tonal Rail" design language.
 */
@Immutable
data class FamilyColors(
    val background: Color,
    val surfaceSubtle: Color,
    val surfaceMuted: Color,
    val surfaceElevated: Color,
    val focusFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textSecondaryFocused: Color,
    val divider: Color,
    val keycapFill: Color,
    val toggleOffKnob: Color,
    val scrim: Color,
    val danger: Color,
    val dangerContainer: Color,
    val accent: Color,
    val onAccent: Color,
    val accentSoft: Color,
    val isDark: Boolean,
)

fun familyLightColors(accent: FamilyAccent): FamilyColors = FamilyColors(
    background = Color(0xFFF6F7F9),
    surfaceSubtle = Color(0xFFECEFF4),
    surfaceMuted = Color(0xFFE2E6ED),
    surfaceElevated = Color(0xFFFFFFFF),
    focusFill = Color(0xFFEAEFF5),
    textPrimary = Color(0xFF101318),
    textSecondary = Color(0xFF646D7A),
    textSecondaryFocused = Color(0xFF4A5362),
    divider = Color(0xFFE3E7EE),
    keycapFill = Color(0xFFE7EBF0),
    toggleOffKnob = Color(0xFFFFFFFF),
    scrim = Color(0x6B101318),
    danger = Color(0xFFD92D20),
    dangerContainer = Color(0xFFFEE4E2),
    accent = accent.lightPrimary,
    onAccent = accent.lightOnPrimary,
    accentSoft = accent.lightPrimaryContainer,
    isDark = false,
)

fun familyDarkColors(accent: FamilyAccent): FamilyColors = FamilyColors(
    background = Color(0xFF0D0F13),
    surfaceSubtle = Color(0xFF141820),
    surfaceMuted = Color(0xFF1E242E),
    surfaceElevated = Color(0xFF202733),
    focusFill = Color(0xFF181D26),
    textPrimary = Color(0xFFEEF1F6),
    textSecondary = Color(0xFF828C9C),
    textSecondaryFocused = Color(0xFFA3AEC0),
    divider = Color(0xFF1B2029),
    keycapFill = Color(0xFF1B212B),
    toggleOffKnob = Color(0xFF8A94A6),
    scrim = Color(0xAD04060A),
    danger = Color(0xFFF97066),
    dangerContainer = Color(0xFF3A1517),
    accent = accent.darkPrimary,
    onAccent = accent.darkOnPrimary,
    accentSoft = accent.darkPrimaryContainer,
    isDark = true,
)

private val DefaultFamilyAccent = FamilyAccent(
    lightPrimary = Color(0xFF2255D4),
    lightOnPrimary = Color(0xFFFFFFFF),
    lightPrimaryContainer = Color(0xFFE8EFFD),
    lightOnPrimaryContainer = Color(0xFF0B2569),
    darkPrimary = Color(0xFF79A5FF),
    darkOnPrimary = Color(0xFF071226),
    darkPrimaryContainer = Color(0xFF14223C),
    darkOnPrimaryContainer = Color(0xFFD9E6FF),
)

val LocalFamilyColors = staticCompositionLocalOf {
    familyLightColors(DefaultFamilyAccent)
}

/**
 * Convenience accessor mirroring [androidx.compose.material3.MaterialTheme]
 * for reading [FamilyColors] inside a [FamilyTheme] tree.
 */
object FamilyTheme {
    val colors: FamilyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFamilyColors.current
}

/**
 * Alias accessor for [LocalFamilyColors] matching the v2 implementation plan.
 */
object FamilyThemeTokens {
    val colors: FamilyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalFamilyColors.current
}
