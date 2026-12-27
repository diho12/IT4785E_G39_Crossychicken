package com.example.crossychicken.game

import org.junit.Assert.assertEquals
import org.junit.Test

class ChickenFacingTest {
    private val engine = GameEngine()

    @Test
    fun chicken_Moved_FacesTheWayItWent() {
        Direction.entries.forEach { direction ->
            engine.queueMove(direction)
            engine.update(rawDt = 0f, visibleRows = ROWS)

            assertEquals(direction, engine.facing)
        }
    }

    @Test
    fun chicken_GameReset_FacesUpAgain() {
        engine.queueMove(Direction.LEFT)
        engine.update(rawDt = 0f, visibleRows = ROWS)

        engine.reset()

        assertEquals(Direction.UP, engine.facing)
    }

    private companion object {
        const val ROWS = 20
    }
}
