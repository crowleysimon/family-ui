package com.crowleysimon.family.ui.theme

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
        lightPrimary = Color(0xFFD94F18),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFFDE3D7),
        lightOnPrimaryContainer = Color(0xFF5A1D04),
        darkPrimary = Color(0xFFFF8243),
        darkOnPrimary = Color(0xFF2B0D00),
        darkPrimaryContainer = Color(0xFF4A210D),
        darkOnPrimaryContainer = Color(0xFFFFD6C2),
    )

    @Test
    fun `light and dark schemes apply neutral canvas and explicit non-default M3 roles`() {
        val light = familyLightColorScheme(testAccent)
        assertEquals(Color(0xFFF7F7F5), light.background)
        assertEquals(testAccent.lightPrimary, light.primary)
        assertEquals(Color(0xFF5C6066), light.secondary)
        assertEquals(Color(0xFF4A5568), light.tertiary)
        assertEquals(Color(0xFFF9DEDC), light.errorContainer)
        assertEquals(Color(0xFF410E0B), light.onErrorContainer)

        val dark = familyDarkColorScheme(testAccent)
        assertEquals(Color(0xFF101418), dark.background)
        assertEquals(testAccent.darkPrimary, dark.primary)
        assertEquals(Color(0xFF9DA6B0), dark.secondary)
        assertEquals(Color(0xFFA7B7C8), dark.tertiary)
        assertEquals(Color(0xFF5C1515), dark.errorContainer)
        assertEquals(Color(0xFFFFDAD6), dark.onErrorContainer)
    }

    @Test
    fun `FamilyTheme applies colorSchemeOverride and 16sp bodyLarge typography`() {
        var scheme: ColorScheme? = null
        var typography: Typography? = null
        val rainTint = Color(0xFFFFB74D)

        composeRule.setContent {
            FamilyTheme(
                accent = testAccent,
                darkTheme = true,
                colorSchemeOverride = { it.copy(tertiary = rainTint) },
            ) {
                scheme = MaterialTheme.colorScheme
                typography = MaterialTheme.typography
            }
        }

        composeRule.runOnIdle {
            assertEquals(rainTint, scheme?.tertiary)
            assertEquals(testAccent.darkPrimary, scheme?.primary)
            assertEquals(16.sp, typography?.bodyLarge?.fontSize)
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
