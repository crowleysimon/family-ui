package com.crowleysimon.family.ui.input

import androidx.compose.ui.input.key.Key
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyRepeatTest {
    @Test
    fun `only repeatCount 0 is an initial press`() {
        assertTrue(isInitialPress(0))
        assertFalse(isInitialPress(1))
        assertFalse(isInitialPress(5))
    }

    @Test
    fun `action keys include OK, Enter, Call, and 1-9 while directions repeat freely`() {
        assertTrue(isActionKey(Key.DirectionCenter))
        assertTrue(isActionKey(Key.Enter))
        assertTrue(isActionKey(Key.Call))
        assertTrue(isActionKey(Key.One))
        assertTrue(isActionKey(Key.Nine))

        assertFalse(isActionKey(Key.DirectionUp))
        assertFalse(isActionKey(Key.DirectionDown))
        assertFalse(isActionKey(Key.DirectionLeft))
        assertFalse(isActionKey(Key.DirectionRight))
        assertFalse(isActionKey(Key.Zero))
    }

    @Test
    fun `numberShortcut maps 1-9 and ignores zero and non-digits`() {
        val keys = listOf(
            Key.One, Key.Two, Key.Three, Key.Four, Key.Five,
            Key.Six, Key.Seven, Key.Eight, Key.Nine,
        )
        keys.forEachIndexed { index, key ->
            assertEquals(index + 1, key.numberShortcut())
        }
        assertNull(Key.Zero.numberShortcut())
        assertNull(Key.Back.numberShortcut())
    }

    @Test
    fun `literalDigit maps 0-9 and ignores non-digits`() {
        val keys = listOf(
            Key.Zero, Key.One, Key.Two, Key.Three, Key.Four,
            Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine,
        )
        keys.forEachIndexed { index, key ->
            assertEquals(('0'.code + index).toChar(), key.literalDigit())
        }
        assertNull(Key.Back.literalDigit())
    }

    @Test
    fun `numberedLabel prefixes positions 0 to 8 only`() {
        assertEquals("1 First", numberedLabel(0, "First"))
        assertEquals("9 Ninth", numberedLabel(8, "Ninth"))
        assertEquals("Tenth", numberedLabel(9, "Tenth"))
        assertEquals("Negative", numberedLabel(-1, "Negative"))
    }
}
