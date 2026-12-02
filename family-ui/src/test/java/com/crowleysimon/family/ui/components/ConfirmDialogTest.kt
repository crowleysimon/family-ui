package com.crowleysimon.family.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

// Non-v2 createComposeRule + AndroidJUnit4 is required so Robolectric routes
// dialog window focus and key events into AlertDialog's onPreviewKeyEvent.
@Suppress("DEPRECATION")
@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ConfirmDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `cancel takes initial focus, global keys are swallowed, D-pad confirms, and Back dismisses`() {
        var confirms = 0
        var dismisses = 0
        var confirmFocused = false

        composeRule.setContent {
            MaterialTheme {
                ConfirmDialog(
                    title = "Delete alarm?",
                    message = "This cannot be undone.",
                    confirmLabel = "Delete",
                    cancelLabel = "Cancel",
                    onConfirm = { confirms++ },
                    onDismiss = { dismisses++ },
                    onConfirmFocusedChange = { confirmFocused = it },
                )
            }
        }

        composeRule.waitForIdle()
        val cancel = composeRule.onNodeWithText("Cancel")
        cancel.assertIsDisplayed()
        cancel.assertIsFocused()

        cancel.performKeyInput {
            pressKey(Key.Call)
            pressKey(Key.Multiply)
            pressKey(Key.Pound)
        }
        composeRule.waitForIdle()
        assertEquals("Call/*/# must never confirm", 0, confirms)
        assertEquals("Call/*/# must never dismiss", 0, dismisses)

        cancel.performKeyInput { pressKey(Key.DirectionRight) }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Delete").assertIsFocused()
        assertEquals(true, confirmFocused)

        composeRule.onNodeWithText("Delete").performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.waitForIdle()
        assertEquals(1, confirms)

        composeRule.onNodeWithText("Delete").performKeyInput { pressKey(Key.Back) }
        composeRule.waitForIdle()
        assertEquals(1, dismisses)
    }
}
