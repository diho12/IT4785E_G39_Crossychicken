package com.example.crossychicken

import com.example.crossychicken.game.Direction
import com.example.crossychicken.game.GameEngine
import com.example.crossychicken.game.GameEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests verifying GameEngine input responsiveness and queue handling
 * corresponding to bug/delay/touch-action-up-delay.md.
 */
class GameEngineResponsivenessTest {

    @Test
    fun queueMove_processesMoveOnImmediateNextUpdate() {
        val engine = GameEngine()
        val events = mutableListOf<GameEvent>()
        engine.onEvent = { events.add(it) }

        engine.queueMove(Direction.UP)
        engine.update(rawDt = 0.016f, visibleRows = 20)

        assertEquals(1, engine.playerRow)
        assertEquals(1, engine.bestRow)
        assertEquals(listOf(GameEvent.HOP), events)
    }

    @Test
    fun queueMove_preservesDirectionOrderInSingleTick() {
        val engine = GameEngine()
        val startX = engine.playerX

        engine.queueMove(Direction.RIGHT)
        engine.queueMove(Direction.UP)
        engine.update(rawDt = 0.016f, visibleRows = 20)

        assertEquals(startX + 1f, engine.playerX, 0.001f)
        assertEquals(1, engine.playerRow)
        assertTrue(engine.alive)
    }
}
