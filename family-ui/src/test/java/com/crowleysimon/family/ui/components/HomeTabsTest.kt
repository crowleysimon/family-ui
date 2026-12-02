package com.crowleysimon.family.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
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

        composeRule.onNodeWithText("Timers").assertIsNotSelected()
        composeRule.onNodeWithText("Alarms").assertIsSelected()
        composeRule.onNodeWithText("Stopwatch").assertIsNotSelected()

        composeRule.onNodeWithText("Stopwatch").performClick()
        assertEquals(2, picked)
    }
}
