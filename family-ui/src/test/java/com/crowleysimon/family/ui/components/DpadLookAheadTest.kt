package com.crowleysimon.family.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DpadLookAheadTest {
    @Test
    fun `returns null when selected index is strictly inside visible range`() {
        assertNull(
            computeLookAheadScrollTarget(
                selectedIndex = 2,
                firstVisible = 0,
                lastVisible = 4,
                totalCount = 10,
            ),
        )
    }

    @Test
    fun `scrolls ahead by one row when moving onto lastVisible with more items below`() {
        assertEquals(
            1,
            computeLookAheadScrollTarget(
                selectedIndex = 4,
                firstVisible = 0,
                lastVisible = 4,
                totalCount = 10,
            ),
        )
    }

    @Test
    fun `scrolls back by one row when moving onto firstVisible with items above`() {
        assertEquals(
            2,
            computeLookAheadScrollTarget(
                selectedIndex = 3,
                firstVisible = 3,
                lastVisible = 7,
                totalCount = 10,
            ),
        )
    }

    @Test
    fun `scrolls to zero when moving to item zero with headerOffset`() {
        assertEquals(
            0,
            computeLookAheadScrollTarget(
                selectedIndex = 0,
                firstVisible = 1,
                lastVisible = 5,
                totalCount = 10,
                headerOffset = 1,
            ),
        )
    }

    @Test
    fun `handles wrap from top to lastIndex within bounds`() {
        val target = computeLookAheadScrollTarget(
            selectedIndex = 9,
            firstVisible = 0,
            lastVisible = 4,
            totalCount = 10,
            headerOffset = 1,
        )
        assertEquals(6, target)
    }

    @Test
    fun `returns null for empty, single-item, or invalid ranges`() {
        assertNull(computeLookAheadScrollTarget(0, 0, 0, 0))
        assertNull(computeLookAheadScrollTarget(0, 0, 0, 1))
        assertNull(computeLookAheadScrollTarget(-1, 0, 3, 5))
        assertNull(computeLookAheadScrollTarget(5, 0, 3, 5))
        assertNull(computeLookAheadScrollTarget(2, -1, 3, 5))
        assertNull(computeLookAheadScrollTarget(2, 4, 2, 5))
    }
}
