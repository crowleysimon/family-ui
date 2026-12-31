package com.crowleysimon.family.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertiesAndroid
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.crowleysimon.family.ui.components.ScreenHeader
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FamilyThemeTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val testAccent = FamilyAccent(
        lightPrimary = Color(0xFFD04E1A),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFCEEE7),
        lightOnPrimaryContainer = Color(0xFF5A1D04),
        darkPrimary = Color(0xFFFF8547),
        darkOnPrimary = Color(0xFF140903),
        darkPrimaryContainer = Color(0xFF2A1910),
        darkOnPrimaryContainer = Color(0xFFFFD6C2),
    )

    @Test
    fun `light and dark FamilyColors match v2 cool-neutral tokens`() {
        val light = familyLightColors(testAccent)
        assertEquals(Color(0xFFF6F7F9), light.background)
        assertEquals(Color(0xFFECEFF4), light.surfaceSubtle)
        assertEquals(Color(0xFFE2E6ED), light.surfaceMuted)
        assertEquals(Color(0xFFFFFFFF), light.surfaceElevated)
        assertEquals(Color(0xFFEAEFF5), light.focusFill)
        assertEquals(Color(0xFF101318), light.textPrimary)
        assertEquals(Color(0xFF646D7A), light.textSecondary)
        assertEquals(Color(0xFF4A5362), light.textSecondaryFocused)
        assertEquals(Color(0xFFE3E7EE), light.divider)
        assertEquals(Color(0xFFE7EBF0), light.keycapFill)
        assertEquals(Color(0xFFFFFFFF), light.toggleOffKnob)
        assertEquals(Color(0x6B101318), light.scrim)
        assertEquals(Color(0xFFD92D20), light.danger)
        assertEquals(Color(0xFFFEE4E2), light.dangerContainer)
        assertEquals(testAccent.lightPrimary, light.accent)
        assertEquals(testAccent.lightOnPrimary, light.onAccent)
        assertEquals(testAccent.lightPrimaryContainer, light.accentSoft)
        assertFalse(light.isDark)

        val dark = familyDarkColors(testAccent)
        assertEquals(Color(0xFF0D0F13), dark.background)
        assertEquals(Color(0xFF141820), dark.surfaceSubtle)
        assertEquals(Color(0xFF1E242E), dark.surfaceMuted)
        assertEquals(Color(0xFF202733), dark.surfaceElevated)
        assertEquals(Color(0xFF181D26), dark.focusFill)
        assertEquals(Color(0xFFEEF1F6), dark.textPrimary)
        assertEquals(Color(0xFF828C9C), dark.textSecondary)
        assertEquals(Color(0xFFA3AEC0), dark.textSecondaryFocused)
        assertEquals(Color(0xFF1B2029), dark.divider)
        assertEquals(Color(0xFF1B212B), dark.keycapFill)
        assertEquals(Color(0xFF8A94A6), dark.toggleOffKnob)
        assertEquals(Color(0xAD04060A), dark.scrim)
        assertEquals(Color(0xFFF97066), dark.danger)
        assertEquals(Color(0xFF3A1517), dark.dangerContainer)
        assertEquals(testAccent.darkPrimary, dark.accent)
        assertEquals(testAccent.darkOnPrimary, dark.onAccent)
        assertEquals(testAccent.darkPrimaryContainer, dark.accentSoft)
        assertTrue(dark.isDark)
    }

    @Test
    fun `light and dark color schemes map v2 cool-neutral tokens and accents`() {
        val light = familyLightColorScheme(testAccent)
        assertEquals(Color(0xFFF6F7F9), light.background)
        assertEquals(Color(0xFF101318), light.onBackground)
        assertEquals(Color(0xFF646D7A), light.onSurfaceVariant)
        assertEquals(testAccent.lightPrimary, light.primary)
        assertEquals(Color(0xFFD92D20), light.error)
        assertEquals(Color(0xFFFEE4E2), light.errorContainer)

        val dark = familyDarkColorScheme(testAccent)
        assertEquals(Color(0xFF0D0F13), dark.background)
        assertEquals(Color(0xFFEEF1F6), dark.onBackground)
        assertEquals(Color(0xFF828C9C), dark.onSurfaceVariant)
        assertEquals(testAccent.darkPrimary, dark.primary)
        assertEquals(Color(0xFFF97066), dark.error)
        assertEquals(Color(0xFF3A1517), dark.errorContainer)
    }

    @Test
    fun `typography uses Inter with tabular numerals across all roles`() {
        listOf(
            FamilyTypography.displayLarge,
            FamilyTypography.displayMedium,
            FamilyTypography.displaySmall,
            FamilyTypography.headlineLarge,
            FamilyTypography.headlineMedium,
            FamilyTypography.headlineSmall,
            FamilyTypography.titleLarge,
            FamilyTypography.titleMedium,
            FamilyTypography.titleSmall,
            FamilyTypography.bodyLarge,
            FamilyTypography.bodyMedium,
            FamilyTypography.bodySmall,
            FamilyTypography.labelLarge,
            FamilyTypography.labelMedium,
            FamilyTypography.labelSmall,
        ).forEach { style ->
            assertEquals(InterFontFamily, style.fontFamily)
            assertEquals("tnum", style.fontFeatureSettings)
        }
    }

    @Test
    fun `FamilyShapes uses v2 compact radius scale`() {
        assertEquals(RoundedCornerShape(4.dp), FamilyShapes.extraSmall)
        assertEquals(RoundedCornerShape(6.dp), FamilyShapes.small)
        assertEquals(RoundedCornerShape(8.dp), FamilyShapes.medium)
        assertEquals(RoundedCornerShape(10.dp), FamilyShapes.large)
        assertEquals(RoundedCornerShape(12.dp), FamilyShapes.extraLarge)
    }

    @Test
    fun `FamilyTheme provides FamilyColors, applies colorSchemeOverride, and uses 15sp bodyLarge`() {
        var scheme: ColorScheme? = null
        var typography: Typography? = null
        var providedFromObject: FamilyColors? = null
        var providedFromLocal: FamilyColors? = null
        val rainTint = Color(0xFFFFB74D)

        composeRule.setContent {
            FamilyTheme(
                accent = testAccent,
                darkTheme = true,
                colorSchemeOverride = { it.copy(tertiary = rainTint) },
            ) {
                scheme = MaterialTheme.colorScheme
                typography = MaterialTheme.typography
                providedFromObject = FamilyTheme.colors
                providedFromLocal = LocalFamilyColors.current
            }
        }

        composeRule.runOnIdle {
            assertEquals(rainTint, scheme?.tertiary)
            assertEquals(testAccent.darkPrimary, scheme?.primary)
            assertEquals(15.sp, typography?.bodyLarge?.fontSize)
            assertTrue(providedFromObject?.isDark == true)
            assertEquals(providedFromObject, providedFromLocal)
        }
    }

    @OptIn(ExperimentalComposeUiApi::class)
    @Test
    fun `FamilyTheme enables testTagsAsResourceId, propagates min constraints, and ScreenHeader exposes screen-header tag`() {
        composeRule.setContent {
            Box(modifier = Modifier.size(270.dp, 360.dp), propagateMinConstraints = true) {
                FamilyTheme(accent = testAccent) {
                    Box(modifier = Modifier.testTag("root-child")) {
                        ScreenHeader(title = "Alarms")
                    }
                }
            }
        }

        composeRule.onNodeWithTag("screen-header").assertExists()
        composeRule.onNodeWithTag("root-child")
            .assertWidthIsEqualTo(270.dp)
            .assertHeightIsEqualTo(360.dp)
        val resourceIdNodes = composeRule.onAllNodes(
            SemanticsMatcher.expectValue(SemanticsPropertiesAndroid.TestTagsAsResourceId, true),
            useUnmergedTree = true,
        ).fetchSemanticsNodes()
        assertTrue("Expected FamilyTheme root to set testTagsAsResourceId=true", resourceIdNodes.isNotEmpty())
    }
}
