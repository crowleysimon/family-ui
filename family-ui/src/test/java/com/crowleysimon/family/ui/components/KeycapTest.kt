package com.crowleysimon.family.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class KeycapTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `vector directional and star keycaps preserve text semantics`() {
        val labels = listOf(
            "←", "→", "↑", "↓", "Left", "Right", "Up", "Down",
            "◀▶", "←→", "▲▼", "↑↓", "*", "✱", "OK",
        )
        composeRule.setContent {
            MaterialTheme {
                Column {
                    labels.forEach { label ->
                        Keycap(label = label, tonal = true)
                    }
                }
            }
        }

        labels.forEach { label ->
            composeRule.onNodeWithText(label).assertIsDisplayed()
        }
    }
}
