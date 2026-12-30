package com.crowleysimon.family.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crowleysimon.family.ui.R

/**
 * Per-app light and dark primary accent pair layered onto the shared
 * cool-neutral family canvas (`#F6F7F9` light / `#0D0F13` dark).
 */
@Immutable
data class FamilyAccent(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimaryContainer: Color,
    val lightOnPrimaryContainer: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimaryContainer: Color,
    val darkOnPrimaryContainer: Color,
)

/** Bundled Inter static weights (SIL OFL 1.1) for crisp pocket-screen legibility. */
val InterFontFamily: FontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

fun familyLightColorScheme(accent: FamilyAccent): ColorScheme {
    val tokens = familyLightColors(accent)
    return lightColorScheme(
        background = tokens.background,
        surface = tokens.surfaceElevated,
        surfaceContainerLowest = tokens.surfaceElevated,
        surfaceContainerLow = tokens.surfaceSubtle,
        surfaceContainer = tokens.surfaceMuted,
        surfaceContainerHigh = tokens.focusFill,
        surfaceContainerHighest = tokens.keycapFill,
        primary = accent.lightPrimary,
        onPrimary = accent.lightOnPrimary,
        primaryContainer = accent.lightPrimaryContainer,
        onPrimaryContainer = accent.lightOnPrimaryContainer,
        secondary = tokens.textSecondary,
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = tokens.surfaceMuted,
        onSecondaryContainer = tokens.textPrimary,
        tertiary = Color(0xFF4A5568),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = tokens.surfaceSubtle,
        onTertiaryContainer = tokens.textPrimary,
        onBackground = tokens.textPrimary,
        onSurface = tokens.textPrimary,
        onSurfaceVariant = tokens.textSecondary,
        outline = Color(0xFFC9CFD8),
        outlineVariant = tokens.divider,
        error = tokens.danger,
        onError = Color(0xFFFFFFFF),
        errorContainer = tokens.dangerContainer,
        onErrorContainer = Color(0xFF7A271A),
    )
}

fun familyDarkColorScheme(accent: FamilyAccent): ColorScheme {
    val tokens = familyDarkColors(accent)
    return darkColorScheme(
        background = tokens.background,
        surface = tokens.surfaceSubtle,
        surfaceContainerLowest = Color(0xFF080A0D),
        surfaceContainerLow = tokens.surfaceSubtle,
        surfaceContainer = tokens.focusFill,
        surfaceContainerHigh = tokens.surfaceMuted,
        surfaceContainerHighest = tokens.surfaceElevated,
        primary = accent.darkPrimary,
        onPrimary = accent.darkOnPrimary,
        primaryContainer = accent.darkPrimaryContainer,
        onPrimaryContainer = accent.darkOnPrimaryContainer,
        secondary = tokens.textSecondary,
        onSecondary = Color(0xFF0D0F13),
        secondaryContainer = tokens.surfaceMuted,
        onSecondaryContainer = tokens.textPrimary,
        tertiary = tokens.textSecondaryFocused,
        onTertiary = Color(0xFF0D0F13),
        tertiaryContainer = tokens.surfaceElevated,
        onTertiaryContainer = tokens.textPrimary,
        onBackground = tokens.textPrimary,
        onSurface = tokens.textPrimary,
        onSurfaceVariant = tokens.textSecondary,
        outline = Color(0xFF313946),
        outlineVariant = tokens.divider,
        error = tokens.danger,
        onError = Color(0xFF2B0A08),
        errorContainer = tokens.dangerContainer,
        onErrorContainer = Color(0xFFFECDCA),
    )
}

val FamilyShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

val FamilyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum",
    ),
    displayMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 38.sp,
        letterSpacing = (-1.2).sp,
        fontFeatureSettings = "tnum",
    ),
    displaySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.8).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.6).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 23.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
    ),
    titleLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.4).sp,
        fontFeatureSettings = "tnum",
    ),
    titleMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum",
    ),
    titleSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp,
        fontFeatureSettings = "tnum",
    ),
    bodySmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    labelLarge = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
fun FamilyTheme(
    accent: FamilyAccent,
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSchemeOverride: (ColorScheme) -> ColorScheme = { it },
    content: @Composable () -> Unit,
) {
    val familyColors = if (darkTheme) {
        familyDarkColors(accent)
    } else {
        familyLightColors(accent)
    }
    val baseScheme = if (darkTheme) {
        familyDarkColorScheme(accent)
    } else {
        familyLightColorScheme(accent)
    }
    @OptIn(ExperimentalComposeUiApi::class)
    CompositionLocalProvider(LocalFamilyColors provides familyColors) {
        MaterialTheme(
            colorScheme = colorSchemeOverride(baseScheme),
            shapes = FamilyShapes,
            typography = FamilyTypography,
        ) {
            Box(
                modifier = Modifier.semantics { testTagsAsResourceId = true },
                propagateMinConstraints = true,
            ) {
                content()
            }
        }
    }
}
