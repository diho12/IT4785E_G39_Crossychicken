package com.example.crossychicken.game

import com.example.crossychicken.game.model.LaneType
import kotlin.math.roundToInt
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DeathTest {

    @Test
    fun chicken_JumpsIntoWater_Drowns() {
        val engine = engineWithFirstHazard(LaneType.RIVER) { engine ->
            val center = engine.playerX + 0.5f
            engine.lanes.getValue(FIRST_HAZARD).logs.none { center in it.x..it.x + it.length }
        }

        engine.walkUp(FIRST_HAZARD)

        assertFalse(engine.alive)
        assertEquals(DeathCause.DROWNED, engine.deathCause)
    }

    @Test
    fun chicken_WalksIntoVehicle_IsHit() {
        val engine = engineWithFirstHazard(LaneType.ROAD) { engine ->
            val center = engine.playerX + 0.5f
            engine.lanes.getValue(FIRST_HAZARD).cars.any { center in it.x..it.x + it.length }
        }

        engine.walkUp(FIRST_HAZARD)

        assertEquals(DeathCause.HIT, engine.deathCause)
    }

    @Test
    fun chicken_LeftBehindByCamera_IsHit() {
        val engine = GameEngine(Random(1))
        engine.walkUp(1)

        repeat(200) { engine.tick() }

        assertEquals(DeathCause.HIT, engine.deathCause)
    }

    @Test
    fun deadChicken_TappedDuringAnimation_RestartsOnlyAfterwards() {
        val engine = GameEngine(Random(1))
        engine.walkUp(1)
        while (engine.alive) engine.tick()

        engine.queueMove(Direction.UP)
        engine.tick()
        assertFalse(engine.alive)
        assertFalse(engine.deathAnimationDone)

        repeat((DEATH_ANIMATION_SECONDS / TICK).roundToInt()) { engine.tick() }
        assertTrue(engine.deathAnimationDone)
        engine.queueMove(Direction.UP)
        engine.tick()

        assertTrue(engine.alive)
        assertNull(engine.deathCause)
    }

    private fun GameEngine.tick() = update(rawDt = TICK, visibleRows = 20)

    /** All steps in one update that takes no time, so nothing moves meanwhile. */
    private fun GameEngine.walkUp(rows: Int) {
        repeat(rows) { queueMove(Direction.UP) }
        update(rawDt = 0f, visibleRows = 20)
    }

    private fun engineWithFirstHazard(
        type: LaneType,
        suitable: (GameEngine) -> Boolean
    ): GameEngine = (0 until 500).asSequence()
        .map { seed -> GameEngine(Random(seed)).apply { update(rawDt = 0f, visibleRows = 20) } }
        .first { it.lanes.getValue(FIRST_HAZARD).type == type && suitable(it) }

    private companion object {
        const val FIRST_HAZARD = 3
        const val TICK = 0.05f
    }
}
