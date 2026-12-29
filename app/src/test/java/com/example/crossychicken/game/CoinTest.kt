package com.example.crossychicken.game

import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import kotlin.math.roundToInt
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CoinTest {

    @Test
    fun groundSections_Generated_CoinsGrowByOneEveryFiftyPoints() {
        val amounts = mutableSetOf<Int>()
        repeat(MAPS) { seed ->
            groundSections(engine(seed)).forEach { section ->
                val expected = 1 + section.first().row / 50
                assertEquals(
                    "row ${section.first().row}",
                    expected,
                    section.sumOf { it.coins.size }
                )
                amounts += expected
            }
        }
        assertEquals(setOf(1, 2, 3, 4), amounts)
    }

    @Test
    fun coins_Generated_NeverOnTreesOrOutsideGround() {
        repeat(MAPS) { seed ->
            val engine = engine(seed)
            engine.lanes.values.filter { it.coins.isNotEmpty() }.forEach { lane ->
                assertEquals(LaneType.GROUND, lane.type)
                assertTrue(lane.coins.none { it in lane.obstacles })
                assertTrue(lane.coins.all { it in 0 until engine.cols })
            }
        }
    }

    @Test
    fun startArea_Generated_HasNoCoins() {
        repeat(MAPS) { seed ->
            val engine = engine(seed)
            assertTrue((0..2).all { engine.lanes.getValue(it).coins.isEmpty() })
        }
    }

    @Test
    fun coin_ChickenStepsOnIt_CollectedOnce() {
        val (engine, lane, column) = mapWithFreePathToCoin()
        val events = mutableListOf<GameEvent>()
        engine.onEvent = { events += it }

        // all moves in one update, so there is no traffic to dodge on the way
        val sideways = column - engine.playerX.roundToInt()
        repeat(sideways) { engine.queueMove(Direction.RIGHT) }
        repeat(-sideways) { engine.queueMove(Direction.LEFT) }
        repeat(lane.row) { engine.queueMove(Direction.UP) }
        engine.queueMove(Direction.DOWN)
        engine.queueMove(Direction.UP)
        engine.update(rawDt = 0f, visibleRows = ROWS)

        assertEquals(lane.row, engine.playerRow)
        assertEquals(1, events.count { it == GameEvent.COIN })
        assertFalse(column in lane.coins)
    }

    private fun engine(seed: Int) = GameEngine(Random(seed)).apply {
        update(rawDt = 0f, visibleRows = ROWS)
    }

    /** Stretches of ground with a road or river on both sides. */
    private fun groundSections(engine: GameEngine): List<List<Lane>> {
        val sections = mutableListOf<MutableList<Lane>>()
        val lanes = engine.lanes.values.sortedBy { it.row }
        lanes.zipWithNext { below, lane ->
            if (lane.type == LaneType.GROUND) {
                if (below.type != LaneType.GROUND) sections += mutableListOf<Lane>()
                sections.lastOrNull()?.add(lane)
            }
        }
        // the last section may continue beyond the generated rows
        return if (lanes.last().type == LaneType.GROUND) sections.dropLast(1) else sections
    }

    private fun mapWithFreePathToCoin(): Triple<GameEngine, Lane, Int> {
        for (seed in 0 until 1000) {
            val engine = engine(seed)
            val lane = engine.lanes.values.sortedBy { it.row }.first { it.coins.isNotEmpty() }
            val column = lane.coins.first()
            val path = (0..lane.row).map { engine.lanes.getValue(it) }
            if (path.none { column in it.obstacles }) return Triple(engine, lane, column)
        }
        error("no suitable map")
    }

    private companion object {
        const val MAPS = 50
        const val ROWS = 190
    }
}
