package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
class ScreenHeaderTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `subtitle renders exact text right-aligned without leading spaces`() {
        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(270.dp)) {
                    ScreenHeader(title = "Alarms", subtitle = "Next 07:30")
                }
            }
        }

        val subtitle = composeRule.onNodeWithText("Next 07:30")
        subtitle.assertIsDisplayed()
        val bounds = subtitle.getUnclippedBoundsInRoot()
        assertTrue("Expected subtitle right-aligned past 200.dp, got ${bounds.right}", bounds.right > 200.dp)
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun `short title lets long subtitle expand into surplus width`() {
        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(360.dp)) {
                    ScreenHeader(
                        title = "Actions",
                        subtitle = "https://example.com/feeds/a-very-long-feed-url-that-would-wrap-onto-multiple-lines",
                    )
                }
            }
        }

        val bounds = composeRule
            .onNodeWithText("https://example.com/feeds/a-very-long-feed-url-that-would-wrap-onto-multiple-lines")
            .getUnclippedBoundsInRoot()
        assertTrue("subtitle stayed capped at ${bounds.width}", bounds.width > 200.dp)
    }

    @Test
    fun `loading true renders 2dp progress indicator and false hides it`() {
        composeRule.setContent {
            MaterialTheme {
                ScreenHeader(title = "Weather", loading = true)
            }
        }

        composeRule.onNodeWithTag("screen-header-loading")
            .assertExists()
            .assertHeightIsEqualTo(2.dp)
    }

    @Test
    fun `loading false omits progress indicator`() {
        composeRule.setContent {
            MaterialTheme {
                ScreenHeader(title = "Weather", loading = false)
            }
        }

        composeRule.onNodeWithTag("screen-header-loading").assertDoesNotExist()
    }

    @Test
    fun `SectionHeader preserves sentence case`() {
        composeRule.setContent {
            MaterialTheme {
                SectionHeader("Today · Fri 25 Dec")
            }
        }

        composeRule.onNodeWithText("Today · Fri 25 Dec").assertIsDisplayed()
        composeRule.onNodeWithText("TODAY · FRI 25 DEC").assertDoesNotExist()
    }
}
