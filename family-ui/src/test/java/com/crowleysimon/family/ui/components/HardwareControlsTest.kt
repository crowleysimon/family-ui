package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class HardwareControlsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `HardwareSwitch measures 30x16dp, exposes ToggleableState, and toggles on click`() {
        var nextState: Boolean? = null
        composeRule.setContent {
            MaterialTheme {
                Column {
                    HardwareSwitch(
                        checked = true,
                        onCheckedChange = { nextState = it },
                    )
                    HardwareSwitch(
                        checked = false,
                        onCheckedChange = null,
                    )
                }
            }
        }

        val switches = composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ToggleableState),
        )
        switches[0]
            .assertWidthIsEqualTo(30.dp)
            .assertHeightIsEqualTo(16.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.On))
            .performClick()
        assertEquals(false, nextState)

        switches[1]
            .assertWidthIsEqualTo(30.dp)
            .assertHeightIsEqualTo(16.dp)
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Off))
    }

    @Test
    fun `HardwareSlider and HardwareProgressBar clamp out-of-range values and keep compact heights`() {
        composeRule.setContent {
            MaterialTheme {
                Column {
                    HardwareSlider(value = -0.2f)
                    HardwareSlider(value = 1.5f)
                    HardwareProgressBar(progress = -0.5f)
                    HardwareProgressBar(progress = 2.0f)
                }
            }
        }

        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        )[0].assertHeightIsEqualTo(5.dp)
        composeRule.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsProperties.ProgressBarRangeInfo),
        )[2].assertHeightIsEqualTo(4.dp)
    }

    @Test
    fun `InlineSegmentedControl exposes selection semantics and handles clicks`() {
        var selected = -1
        composeRule.setContent {
            MaterialTheme {
                InlineSegmentedControl(
                    options = listOf("Ring", "Vibrate", "Silent"),
                    selectedIndex = 0,
                    onSelect = { selected = it },
                )
            }
        }

        composeRule.onNodeWithText("Ring").assertIsSelected()
        composeRule.onNodeWithText("Vibrate").assertIsNotSelected()
        composeRule.onNodeWithText("Silent").assertIsNotSelected().performClick()
        assertEquals(2, selected)
    }

    @Test
    fun `FilterStrip renders key-value pills and invokes onSelect`() {
        var selected = -1
        composeRule.setContent {
            MaterialTheme {
                FilterStrip(
                    items = listOf("State" to "Unread", "Feed" to "All"),
                    focusedIndex = 0,
                    onSelect = { selected = it },
                )
            }
        }

        composeRule.onNodeWithText("State: Unread").assertExists()
        composeRule.onNodeWithTag("filter-strip-focused").assertExists()
        composeRule.onNodeWithText("Feed: All").performClick()
        assertEquals(1, selected)
    }
}
