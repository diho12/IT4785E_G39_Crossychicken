package com.example.crossychicken.game

import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertTrue
import org.junit.Test

class RiverLaneTest {

    @Test
    fun riverRows_NextToEachOther_FlowInOppositeDirections() {
        val pairs = neighbouringRivers()

        assertTrue("the maps should contain neighbouring rivers", pairs.size > MIN_PAIRS)
        pairs.forEach { (lower, upper) ->
            assertTrue(
                "rows ${lower.row} and ${upper.row} flow the same way",
                lower.speed * upper.speed < 0
            )
        }
    }

    @Test
    fun riverRows_NextToEachOther_LogsMeetWithinTwoSeconds() {
        neighbouringRivers().forEach { (lower, upper) ->
            // time for the widest gap in the upper row to pass a point on a log below
            val widestGap = LOG_SPACING - upper.logs.minOf { it.length }
            val wait = widestGap / abs(upper.speed - lower.speed)
            assertTrue("rows ${lower.row} and ${upper.row} wait $wait s", wait < 2f)
        }
    }

    private fun neighbouringRivers(): List<Pair<Lane, Lane>> = (0 until MAPS).flatMap { seed ->
        val engine = GameEngine(Random(seed))
        engine.update(rawDt = 0f, visibleRows = ROWS)
        (0 until ROWS).mapNotNull { row ->
            val lower = engine.lanes.getValue(row)
            val upper = engine.lanes.getValue(row + 1)
            (lower to upper).takeIf { lower.type == LaneType.RIVER && upper.type == LaneType.RIVER }
        }
    }

    private companion object {
        const val MAPS = 50
        const val ROWS = 200
        const val MIN_PAIRS = 100
        const val LOG_SPACING = 13f / 3
    }
}
