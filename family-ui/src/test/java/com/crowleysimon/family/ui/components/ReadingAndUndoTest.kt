package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReadingAndUndoTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `UndoStrip renders message, keycap, undo label, rejects focus, and handles click`() {
        var undos = 0
        composeRule.setContent {
            MaterialTheme {
                UndoStrip(
                    message = "Archived",
                    undoLabel = "Undo",
                    onUndo = { undos++ },
                )
            }
        }

        val strip = composeRule.onNodeWithTag("undo-strip")
        strip.assertIsDisplayed()
        composeRule.onNodeWithText("Archived", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("0", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithText("Undo", useUnmergedTree = true).assertIsDisplayed()

        strip.performSemanticsAction(SemanticsActions.RequestFocus)
        strip.assertIsNotFocused()
        strip.performClick()
        assertEquals(1, undos)
    }

    @Test
    fun `ReadingScaffold scrolls on D-pad Up and Down and shows ScrollRail when scrollable`() {
        val scrollState = androidx.compose.foundation.ScrollState(initial = 0)
        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(270.dp).height(200.dp)) {
                    ReadingScaffold(scrollState = scrollState) {
                        repeat(40) { index ->
                            Text("Paragraph $index with enough vertical height to overflow the viewport.")
                        }
                    }
                }
            }
        }

        composeRule.waitForIdle()
        assertTrue("Expected scrollable content, maxValue=${scrollState.maxValue}", scrollState.maxValue > 0)
        composeRule.onNodeWithTag("scroll-rail").assertExists()

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.waitForIdle()
        val afterDown = scrollState.value
        assertTrue("Expected scrollState.value > 0 after DirectionDown, got $afterDown", afterDown > 0)

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionUp) }
        composeRule.waitForIdle()
        assertTrue("Expected scrollState.value < $afterDown after DirectionUp, got ${scrollState.value}", scrollState.value < afterDown)
    }

    @Test
    fun `ReadingScaffold omits ScrollRail when content fits viewport`() {
        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(270.dp).height(360.dp)) {
                    ReadingScaffold(scrollState = rememberScrollState()) {
                        Text("Short note.")
                    }
                }
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("scroll-rail").assertDoesNotExist()
    }
}
