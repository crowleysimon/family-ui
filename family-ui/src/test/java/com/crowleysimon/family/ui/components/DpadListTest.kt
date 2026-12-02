package com.crowleysimon.family.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DpadListTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `listPositionAt splits contiguous selectable runs around non-selectable section headers`() {
        // [Header, RowA, RowB, Header, RowC, Header, RowD, RowE, RowF]
        val items = listOf("H1", "A", "B", "H2", "C", "H3", "D", "E", "F")
        val isSelectable: (String) -> Boolean = { !it.startsWith("H") }

        assertEquals(ListPosition.First, listPositionAt(items, 1, isSelectable))
        assertEquals(ListPosition.Last, listPositionAt(items, 2, isSelectable))
        assertEquals(ListPosition.Single, listPositionAt(items, 4, isSelectable))
        assertEquals(ListPosition.First, listPositionAt(items, 6, isSelectable))
        assertEquals(ListPosition.Middle, listPositionAt(items, 7, isSelectable))
        assertEquals(ListPosition.Last, listPositionAt(items, 8, isSelectable))
    }

    @Test
    fun `DpadList skips non-selectable headers, wraps, supports header slot and selectionVisible`() {
        val items = listOf("H1", "Alpha", "Beta")
        var selected by mutableIntStateOf(1)
        var confirmed: String? = null
        val focusStates = mutableMapOf<String, Boolean>()
        val positions = mutableMapOf<String, ListPosition>()

        composeRule.setContent {
            MaterialTheme {
                DpadList(
                    items = items,
                    keyOf = { it },
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    onConfirm = { confirmed = it },
                    isSelectable = { !it.startsWith("H") },
                    selectionVisible = true,
                    header = { Text("Hero Header") },
                ) { item, focused ->
                    focusStates[item] = focused
                    positions[item] = LocalListPosition.current
                    if (item.startsWith("H")) {
                        SectionHeader(item)
                    } else {
                        FocusableRow(focused = focused) { Text(item) }
                    }
                }
            }
        }

        composeRule.onNodeWithText("Hero Header").assertIsDisplayed()
        composeRule.runOnIdle {
            assertEquals(ListPosition.First, positions["Alpha"])
            assertEquals(ListPosition.Last, positions["Beta"])
            assertTrue(focusStates["Alpha"] == true)
            assertFalse(focusStates["Beta"] == true)
        }

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.runOnIdle { assertEquals(2, selected) }

        // Wrapping Down skips H1 and lands on Alpha
        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        composeRule.runOnIdle { assertEquals(1, selected) }

        composeRule.onRoot().performKeyInput { pressKey(Key.DirectionCenter) }
        composeRule.runOnIdle { assertEquals("Alpha", confirmed) }
    }

    @Test
    fun `selectionVisible false hides focused flag even when list owns focus`() {
        var sawFocused = false
        composeRule.setContent {
            MaterialTheme {
                DpadList(
                    items = listOf("Only"),
                    keyOf = { it },
                    selectedIndex = 0,
                    onSelectedIndexChange = {},
                    onConfirm = {},
                    selectionVisible = false,
                ) { item, focused ->
                    sawFocused = focused
                    FocusableRow(focused = focused) { Text(item) }
                }
            }
        }

        composeRule.runOnIdle { assertFalse(sawFocused) }
    }
}
