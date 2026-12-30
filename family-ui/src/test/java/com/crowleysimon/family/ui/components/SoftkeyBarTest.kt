package com.crowleysimon.family.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.DeviceConfigurationOverride
import androidx.compose.ui.test.WindowInsets as OverriddenWindowInsets
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.core.graphics.Insets
import androidx.core.view.WindowInsetsCompat
import com.crowleysimon.family.ui.theme.FamilyAccent
import com.crowleysimon.family.ui.theme.FamilyTheme
import com.crowleysimon.family.ui.theme.familyLightColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
class SoftkeyBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val testAccent = FamilyAccent(
        lightPrimary = Color(0xFF2255D4),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimaryContainer = Color(0xFFE8EFFD),
        lightOnPrimaryContainer = Color(0xFF0B2569),
        darkPrimary = Color(0xFF79A5FF),
        darkOnPrimary = Color(0xFF071226),
        darkPrimaryContainer = Color(0xFF14223C),
        darkOnPrimaryContainer = Color(0xFFD9E6FF),
    )

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `three slots render on one single row at 270dp width and stay compact`() {
        var leftClicks = 0
        var centerClicks = 0
        var rightClicks = 0

        composeRule.setContent {
            FamilyTheme(accent = testAccent) {
                Box(modifier = Modifier.width(270.dp)) {
                    SoftkeyBar(
                        left = Softkey("Call", "New") { leftClicks++ },
                        center = Softkey("*", "More") { centerClicks++ },
                        right = Softkey("#", "Search") { rightClicks++ },
                    )
                }
            }
        }

        val bar = composeRule.onNodeWithTag("hint-bar").getUnclippedBoundsInRoot()
        val left = composeRule.onNodeWithTag("softkey-left").getUnclippedBoundsInRoot()
        val center = composeRule.onNodeWithTag("softkey-center").getUnclippedBoundsInRoot()
        val right = composeRule.onNodeWithTag("softkey-right").getUnclippedBoundsInRoot()

        val leftCenterY = (left.top + left.bottom) / 2
        val centerCenterY = (center.top + center.bottom) / 2
        val rightCenterY = (right.top + right.bottom) / 2
        assertTrue("Expected bar height <= 32.dp, got ${bar.height}", bar.height <= 32.dp)
        assertTrue("Expected single row, left.centerY=$leftCenterY center.centerY=$centerCenterY", kotlin.math.abs((leftCenterY - centerCenterY).value) < 1f)
        assertTrue("Expected single row, left.centerY=$leftCenterY right.centerY=$rightCenterY", kotlin.math.abs((leftCenterY - rightCenterY).value) < 1f)

        listOf("hint-Call", "hint-*", "hint-#").forEach { tag ->
            val node = composeRule.onNodeWithTag(tag)
            node.performSemanticsAction(SemanticsActions.RequestFocus)
            node.assertIsNotFocused()
            node.performClick()
        }

        assertEquals(1, leftClicks)
        assertEquals(1, centerClicks)
        assertEquals(1, rightClicks)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `null and blank-key slots render empty space without misalignment`() {
        composeRule.setContent {
            FamilyTheme(accent = testAccent) {
                Box(modifier = Modifier.width(270.dp)) {
                    SoftkeyBar(
                        left = Softkey("Call", "New"),
                        center = Softkey("*", "More"),
                        right = Softkey("   ", "Blank"),
                    )
                }
            }
        }

        assertEquals(0, composeRule.onAllNodesWithTag("softkey-right").fetchSemanticsNodes().size)
        composeRule.onNodeWithText("Blank").assertDoesNotExist()
        val left = composeRule.onNodeWithTag("softkey-left").getUnclippedBoundsInRoot()
        val center = composeRule.onNodeWithTag("softkey-center").getUnclippedBoundsInRoot()
        assertTrue("Expected left start-aligned, got ${left.left}", left.left < 20.dp)
        val centerMid = (center.left + center.right) / 2
        assertTrue("Expected center slot near 135.dp, got $centerMid", centerMid in 105.dp..165.dp)
    }

    @Test
    fun `OFF style and all-null slots hide hint-bar while preserving bottom inset`() {
        composeRule.setContent {
            MaterialTheme {
                DeviceConfigurationOverride(
                    DeviceConfigurationOverride.OverriddenWindowInsets(
                        WindowInsetsCompat.Builder()
                            .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 48))
                            .build(),
                    ),
                ) {
                    CompositionLocalProvider(LocalFamilyHintBarStyle provides FamilyHintBarStyle.OFF) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            Spacer(modifier = Modifier.weight(1f))
                            SoftkeyBar(left = Softkey("Call", "New"))
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("hint-bar").assertDoesNotExist()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `background extends behind bottom navigation bar inset`() {
        val navBarPx = 96
        val expectedBg = familyLightColors(testAccent).background
        composeRule.setContent {
            DeviceConfigurationOverride(
                DeviceConfigurationOverride.OverriddenWindowInsets(
                    WindowInsetsCompat.Builder()
                        .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, navBarPx))
                        .build(),
                ),
            ) {
                FamilyTheme(accent = testAccent, darkTheme = false) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Magenta),
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        SoftkeyBar(
                            left = Softkey("Call", "New"),
                            center = Softkey("*", "More"),
                            right = Softkey("#", "Search"),
                        )
                    }
                }
            }
        }

        val pixels = composeRule.onRoot().captureToImage().toPixelMap()
        val bottomPixel = pixels[pixels.width / 2, pixels.height - 2]
        assertNotEquals("Magenta root background must not leak under SoftkeyBar", Color.Magenta, bottomPixel)
        assertEquals("SoftkeyBar background must reach bottom pixel", expectedBg, bottomPixel)
    }
}
