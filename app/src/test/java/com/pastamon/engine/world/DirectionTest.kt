package com.pastamon.engine.world

import com.pastamon.domain.model.world.Direction
import org.junit.Assert.*
import org.junit.Test

/**
 * Tests for the Direction enum and its deltaX/deltaY extension functions.
 * These are critical for all movement calculations in the game.
 */
class DirectionTest {

    // =====================================================
    // Direct delta value tests
    // =====================================================

    @Test
    fun `UP deltaX returns 0`() {
        assertEquals(0, Direction.UP.deltaX())
    }

    @Test
    fun `UP deltaY returns -1 (moving up decreases Y)`() {
        assertEquals(-1, Direction.UP.deltaY())
    }

    @Test
    fun `DOWN deltaX returns 0`() {
        assertEquals(0, Direction.DOWN.deltaX())
    }

    @Test
    fun `DOWN deltaY returns 1 (moving down increases Y)`() {
        assertEquals(1, Direction.DOWN.deltaY())
    }

    @Test
    fun `LEFT deltaX returns -1`() {
        assertEquals(-1, Direction.LEFT.deltaX())
    }

    @Test
    fun `LEFT deltaY returns 0`() {
        assertEquals(0, Direction.LEFT.deltaY())
    }

    @Test
    fun `RIGHT deltaX returns 1`() {
        assertEquals(1, Direction.RIGHT.deltaX())
    }

    @Test
    fun `RIGHT deltaY returns 0`() {
        assertEquals(0, Direction.RIGHT.deltaY())
    }

    // =====================================================
    // Applied movement tests from a starting position
    // =====================================================

    @Test
    fun `moving UP from (5,5) gives (5,4)`() {
        val startX = 5
        val startY = 5
        val newX = startX + Direction.UP.deltaX()
        val newY = startY + Direction.UP.deltaY()

        assertEquals(5, newX)
        assertEquals(4, newY)
    }

    @Test
    fun `moving DOWN from (5,5) gives (5,6)`() {
        val startX = 5
        val startY = 5
        val newX = startX + Direction.DOWN.deltaX()
        val newY = startY + Direction.DOWN.deltaY()

        assertEquals(5, newX)
        assertEquals(6, newY)
    }

    @Test
    fun `moving LEFT from (5,5) gives (4,5)`() {
        val startX = 5
        val startY = 5
        val newX = startX + Direction.LEFT.deltaX()
        val newY = startY + Direction.LEFT.deltaY()

        assertEquals(4, newX)
        assertEquals(5, newY)
    }

    @Test
    fun `moving RIGHT from (5,5) gives (6,5)`() {
        val startX = 5
        val startY = 5
        val newX = startX + Direction.RIGHT.deltaX()
        val newY = startY + Direction.RIGHT.deltaY()

        assertEquals(6, newX)
        assertEquals(5, newY)
    }

    // =====================================================
    // Edge case tests - movement from origin and boundaries
    // =====================================================

    @Test
    fun `moving UP from origin (0,0) gives (0,-1)`() {
        val newX = 0 + Direction.UP.deltaX()
        val newY = 0 + Direction.UP.deltaY()

        assertEquals(0, newX)
        assertEquals(-1, newY)
    }

    @Test
    fun `moving LEFT from origin (0,0) gives (-1,0)`() {
        val newX = 0 + Direction.LEFT.deltaX()
        val newY = 0 + Direction.LEFT.deltaY()

        assertEquals(-1, newX)
        assertEquals(0, newY)
    }

    // =====================================================
    // Verify all directions have orthogonal movement
    // =====================================================

    @Test
    fun `vertical directions have zero deltaX`() {
        assertEquals(0, Direction.UP.deltaX())
        assertEquals(0, Direction.DOWN.deltaX())
    }

    @Test
    fun `horizontal directions have zero deltaY`() {
        assertEquals(0, Direction.LEFT.deltaY())
        assertEquals(0, Direction.RIGHT.deltaY())
    }

    @Test
    fun `all directions produce single-tile movement`() {
        for (direction in Direction.values()) {
            val totalMovement = kotlin.math.abs(direction.deltaX()) + kotlin.math.abs(direction.deltaY())
            assertEquals(
                "Direction $direction should move exactly 1 tile",
                1, totalMovement
            )
        }
    }

    // =====================================================
    // Verify opposite directions cancel out
    // =====================================================

    @Test
    fun `UP and DOWN deltas cancel out`() {
        val combinedDeltaX = Direction.UP.deltaX() + Direction.DOWN.deltaX()
        val combinedDeltaY = Direction.UP.deltaY() + Direction.DOWN.deltaY()

        assertEquals(0, combinedDeltaX)
        assertEquals(0, combinedDeltaY)
    }

    @Test
    fun `LEFT and RIGHT deltas cancel out`() {
        val combinedDeltaX = Direction.LEFT.deltaX() + Direction.RIGHT.deltaX()
        val combinedDeltaY = Direction.LEFT.deltaY() + Direction.RIGHT.deltaY()

        assertEquals(0, combinedDeltaX)
        assertEquals(0, combinedDeltaY)
    }

    @Test
    fun `moving UP then DOWN returns to original position`() {
        val startX = 10
        val startY = 10

        // Move UP
        var x = startX + Direction.UP.deltaX()
        var y = startY + Direction.UP.deltaY()

        // Move DOWN
        x += Direction.DOWN.deltaX()
        y += Direction.DOWN.deltaY()

        assertEquals(startX, x)
        assertEquals(startY, y)
    }

    @Test
    fun `moving LEFT then RIGHT returns to original position`() {
        val startX = 10
        val startY = 10

        // Move LEFT
        var x = startX + Direction.LEFT.deltaX()
        var y = startY + Direction.LEFT.deltaY()

        // Move RIGHT
        x += Direction.RIGHT.deltaX()
        y += Direction.RIGHT.deltaY()

        assertEquals(startX, x)
        assertEquals(startY, y)
    }
}
