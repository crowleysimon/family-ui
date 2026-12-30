package com.crowleysimon.family.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HomeTabsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `selected tab reports Tab semantics and click invokes onSelect`() {
        var picked = -1
        composeRule.setContent {
            MaterialTheme {
                HomeTabs(
                    labels = listOf("Timers", "Alarms", "Stopwatch"),
                    selectedIndex = 1,
                    onSelect = { picked = it },
                )
            }
        }

        composeRule.onNodeWithText("Timers")
            .assertIsNotSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        composeRule.onNodeWithText("Alarms")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        composeRule.onNodeWithText("Stopwatch")
            .assertIsNotSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))

        composeRule.onNodeWithTag("home-tabs-focused").assertDoesNotExist()
        composeRule.onNodeWithText("Stopwatch").performClick()
        assertEquals(2, picked)
    }

    @Test
    fun `focused true tags the active segment for 2D grid tab handoff`() {
        composeRule.setContent {
            MaterialTheme {
                HomeTabs(
                    labels = listOf("Photos", "Albums"),
                    selectedIndex = 0,
                    onSelect = {},
                    focused = true,
                )
            }
        }

        composeRule.onNodeWithTag("home-tabs-focused", useUnmergedTree = true).assertExists()
    }
}
