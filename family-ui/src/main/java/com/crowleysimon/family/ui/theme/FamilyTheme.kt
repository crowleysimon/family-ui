package com.crowleysimon.family.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Per-app light and dark primary accent pair layered onto the shared neutral
 * family canvas (`#F7F7F5` light / `#101418` dark).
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

fun familyLightColorScheme(accent: FamilyAccent): ColorScheme = lightColorScheme(
    background = Color(0xFFF7F7F5),
    surface = Color(0xFFFFFFFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFEFED),
    surfaceContainer = Color(0xFFE8E8E5),
    surfaceContainerHigh = Color(0xFFE1E1DD),
    surfaceContainerHighest = Color(0xFFD7D7D2),
    primary = accent.lightPrimary,
    onPrimary = accent.lightOnPrimary,
    primaryContainer = accent.lightPrimaryContainer,
    onPrimaryContainer = accent.lightOnPrimaryContainer,
    secondary = Color(0xFF5C6066),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E6E2),
    onSecondaryContainer = Color(0xFF222428),
    tertiary = Color(0xFF4A5568),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE2E6EC),
    onTertiaryContainer = Color(0xFF1C2128),
    onBackground = Color(0xFF18191B),
    onSurface = Color(0xFF18191B),
    onSurfaceVariant = Color(0xFF5C6066),
    outline = Color(0xFFC4C5C0),
    outlineVariant = Color(0xFFD8D8D4),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

fun familyDarkColorScheme(accent: FamilyAccent): ColorScheme = darkColorScheme(
    background = Color(0xFF101418),
    surface = Color(0xFF161B21),
    surfaceContainerLowest = Color(0xFF0C1014),
    surfaceContainerLow = Color(0xFF1A2027),
    surfaceContainer = Color(0xFF1E252D),
    surfaceContainerHigh = Color(0xFF252D37),
    surfaceContainerHighest = Color(0xFF2D3642),
    primary = accent.darkPrimary,
    onPrimary = accent.darkOnPrimary,
    primaryContainer = accent.darkPrimaryContainer,
    onPrimaryContainer = accent.darkOnPrimaryContainer,
    secondary = Color(0xFF9DA6B0),
    onSecondary = Color(0xFF12161B),
    secondaryContainer = Color(0xFF2A323C),
    onSecondaryContainer = Color(0xFFD8DEE6),
    tertiary = Color(0xFFA7B7C8),
    onTertiary = Color(0xFF101B24),
    tertiaryContainer = Color(0xFF233240),
    onTertiaryContainer = Color(0xFFD5E1EC),
    onBackground = Color(0xFFECEEEF),
    onSurface = Color(0xFFECEEEF),
    onSurfaceVariant = Color(0xFF9DA6B0),
    outline = Color(0xFF3D4652),
    outlineVariant = Color(0xFF2B323B),
    error = Color(0xFFFF6B6B),
    onError = Color(0xFF3B0000),
    errorContainer = Color(0xFF5C1515),
    onErrorContainer = Color(0xFFFFDAD6),
)

val FamilyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val FamilyTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 50.sp,
        lineHeight = 56.sp,
        letterSpacing = (-0.5).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.4).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 21.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 15.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
    ),
)

@Composable
fun FamilyTheme(
    accent: FamilyAccent,
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorSchemeOverride: (ColorScheme) -> ColorScheme = { it },
    content: @Composable () -> Unit,
) {
    val baseScheme = if (darkTheme) {
        familyDarkColorScheme(accent)
    } else {
        familyLightColorScheme(accent)
    }
    @OptIn(ExperimentalComposeUiApi::class)
    MaterialExpressiveTheme(
        colorScheme = colorSchemeOverride(baseScheme),
        motionScheme = MotionScheme.expressive(),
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
