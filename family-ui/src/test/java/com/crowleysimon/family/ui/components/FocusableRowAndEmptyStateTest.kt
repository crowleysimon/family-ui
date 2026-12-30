package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.crowleysimon.family.ui.icons.FamilyIcons
import com.crowleysimon.family.ui.input.numberedSemantics
import com.crowleysimon.family.ui.input.shortcutNumberFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FocusableRowAndEmptyStateTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `shortcutNumber renders left badge while numberedSemantics preserves text and layout`() {
        var clicked = 0
        composeRule.setContent {
            MaterialTheme {
                Column {
                    FocusableRow(
                        focused = true,
                        shortcutNumber = shortcutNumberFor(0),
                        hideShortcutSemantics = true,
                        onClick = { clicked++ },
                    ) {
                        Text(
                            text = "Alpha",
                            modifier = Modifier.numberedSemantics(0, "Alpha"),
                        )
                    }
                    FocusableRow(
                        focused = false,
                        shortcutNumber = shortcutNumberFor(1),
                    ) {
                        Text(text = "Beta")
                    }
                    FocusableRow(
                        focused = false,
                        shortcutNumber = shortcutNumberFor(9),
                        hideShortcutSemantics = true,
                        onClick = {},
                    ) {
                        Text(
                            text = "Tenth",
                            modifier = Modifier.numberedSemantics(9, "Tenth"),
                        )
                    }
                }
            }
        }

        val rowNode = composeRule.onNodeWithText("1 Alpha")
        rowNode.assertIsDisplayed()
        rowNode.assertIsSelected()
        rowNode.performClick()
        assertEquals(1, clicked)

        val layouts = mutableListOf<TextLayoutResult>()
        rowNode.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
        assertTrue("GetTextLayoutResult must remain available", layouts.isNotEmpty())

        composeRule.onNodeWithText("2").assertIsDisplayed()
        composeRule.onNodeWithText("Tenth").assertIsDisplayed()
        composeRule.onNodeWithText("10 Tenth").assertDoesNotExist()
    }

    @Test
    fun `flush FocusableRow spans full parent width and shows chevron only when focused`() {
        composeRule.setContent {
            MaterialTheme {
                Box(modifier = Modifier.width(270.dp)) {
                    Column {
                        FocusableRow(
                            focused = true,
                            showChevron = true,
                            modifier = Modifier.testTag("focused-row"),
                        ) {
                            Text("Hourly")
                        }
                        FocusableRow(
                            focused = false,
                            showChevron = true,
                            modifier = Modifier.testTag("unfocused-row"),
                        ) {
                            Text("7-day")
                        }
                    }
                }
            }
        }

        composeRule.onNodeWithTag("focused-row").assertWidthIsEqualTo(270.dp)
        composeRule.onNodeWithTag("unfocused-row").assertWidthIsEqualTo(270.dp)
        assertEquals(
            1,
            composeRule.onAllNodes(androidx.compose.ui.test.hasTestTag("row-chevron"), useUnmergedTree = true)
                .fetchSemanticsNodes().size,
        )
    }

    @Test
    fun `EmptyState renders title, optional subtitle, and optional icon`() {
        composeRule.setContent {
            MaterialTheme {
                Column(modifier = Modifier.fillMaxSize()) {
                    EmptyState(
                        title = "No timers running",
                        subtitle = "Press Call to set one",
                        icon = FamilyIcons.Search,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        composeRule.onNodeWithText("No timers running").assertIsDisplayed()
        composeRule.onNodeWithText("Press Call to set one").assertIsDisplayed()
        composeRule.onNodeWithTag("empty-state-icon", useUnmergedTree = true).assertExists()
    }
}
