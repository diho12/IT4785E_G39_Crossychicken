package com.example.crossychicken.game

import com.example.crossychicken.game.model.ExpressPhase
import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressLaneTest {

    @Test
    fun expressLanes_Generated_AlwaysComeAfterGround() {
        val engines = (0 until MAPS).map { seed -> engine(seed, rows = 200) }
        val expressLanes = engines.flatMap { engine ->
            engine.lanes.values.filter { it.type == LaneType.EXPRESS }.map { engine to it }
        }

        assertTrue(expressLanes.isNotEmpty())
        expressLanes.forEach { (engine, lane) ->
            assertEquals(LaneType.GROUND, engine.lanes.getValue(lane.row - 1).type)
        }
    }

    @Test
    fun expressLane_ChickenNotClose_StaysEmpty() {
        val (engine, lane) = mapWithExpressLane()
        engine.walkUp(EXPRESS_ROW - 2)

        repeat(60) {
            engine.tick()
            assertEquals(ExpressPhase.EMPTY, lane.phase())
            assertTrue(lane.vehicles.isEmpty())
        }
    }

    @Test
    fun expressLane_ChickenOnRowBefore_WarnsBeforeCarPasses() {
        val (engine, lane) = mapWithExpressLane()
        val events = mutableListOf<GameEvent>()
        engine.onEvent = { events += it }

        engine.walkUp(EXPRESS_ROW - 1)

        assertEquals(ExpressPhase.WARNING, lane.phase())
        assertTrue(lane.vehicles.isEmpty())
        var warned = 0f
        while (lane.phase() == ExpressPhase.WARNING) {
            engine.tick()
            warned += TICK
        }
        assertEquals(1f, warned, 2 * TICK)
        assertEquals(ExpressPhase.PASSING, lane.phase())

        // it comes in on the side where the warning was
        val car = lane.vehicles.single()
        val middle = engine.cols / 2f
        assertTrue(if (lane.speed > 0) car.x < middle else car.x > middle)
        while (lane.phase() == ExpressPhase.PASSING) engine.tick()
        assertEquals(1, events.count { it == GameEvent.EXPRESS_WARNING })
        assertTrue(engine.alive)
        assertTrue(lane.vehicles.isEmpty())
    }

    @Test
    fun expressLane_ChickenStaysOnIt_IsHit() {
        val (engine, _) = mapWithExpressLane()
        engine.walkUp(EXPRESS_ROW)

        repeat(40) { engine.tick() }

        assertEquals(DeathCause.HIT, engine.deathCause)
    }

    @Test
    fun expressLane_ChickenWaitsOnRowBefore_CarComesAgain() {
        val (engine, lane) = mapWithExpressLane()
        engine.walkUp(EXPRESS_ROW - 1)
        while (lane.phase() != ExpressPhase.EMPTY) engine.tick()

        var ticks = 0
        while (lane.phase() == ExpressPhase.EMPTY && ticks < 100) {
            engine.tick()
            ticks++
        }

        assertEquals(ExpressPhase.WARNING, lane.phase())
    }

    private fun Lane.phase() = checkNotNull(express).phase

    private fun engine(seed: Int, rows: Int = 20) = GameEngine(Random(seed)).apply {
        update(rawDt = 0f, visibleRows = rows)
    }

    private fun mapWithExpressLane(): Pair<GameEngine, Lane> = (0 until 1000).asSequence()
        .map { seed -> engine(seed) }
        .map { it to it.lanes.getValue(EXPRESS_ROW) }
        .first { (_, lane) -> lane.type == LaneType.EXPRESS }

    private fun GameEngine.tick() = update(rawDt = TICK, visibleRows = 20)

    /** All steps in one update that takes no time. */
    private fun GameEngine.walkUp(rows: Int) {
        repeat(rows) { queueMove(Direction.UP) }
        update(rawDt = 0f, visibleRows = 20)
    }

    private companion object {
        const val MAPS = 50
        const val EXPRESS_ROW = 3
        const val TICK = 0.05f
    }
}
