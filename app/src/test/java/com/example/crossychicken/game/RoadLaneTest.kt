package com.example.crossychicken.game

import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import com.example.crossychicken.game.model.VehicleType
import kotlin.math.roundToInt
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadLaneTest {
    private val roads: List<Lane> = (0 until MAPS).flatMap { seed ->
        val engine = GameEngine(Random(seed))
        engine.update(rawDt = 0f, visibleRows = ROWS)
        engine.lanes.values.filter { it.type == LaneType.ROAD }
    }

    @Test
    fun roadLanes_Generated_EveryVehicleTypeAppears() {
        val types = roads.flatMap { it.cars }.map { it.type }.toSet()

        assertEquals(VehicleType.entries.toSet() - VehicleType.MUSCLE_CAR, types)
    }

    @Test
    fun roadLanes_Generated_ChickenFitsBetweenVehicles() {
        roads.forEach { lane ->
            lane.gaps().forEach { gap ->
                assertTrue("only $gap cells free in row ${lane.row}", gap > CHICKEN_WIDTH)
            }
        }
    }

    @Test
    fun roadLanes_Generated_GapsAreOneOneAndAHalfOrTwoTimesAsWide() {
        val factors = roads.map { lane ->
            val vehicles = lane.cars.map { it.length }.sum()
            val factor = lane.gaps().sum() / (BASE_LOOP - vehicles)
            (factor * 100).roundToInt()
        }

        assertEquals(setOf(100, 150, 200), factors.toSet())
    }

    /** Free cells behind every vehicle, including the last one before the lane repeats. */
    private fun Lane.gaps(): List<Float> {
        val sorted = cars.sortedBy { it.x }
        return sorted.indices.map { i ->
            val next = sorted.getOrNull(i + 1)?.x ?: (sorted.first().x + loop)
            next - sorted[i].x - sorted[i].length
        }
    }

    private companion object {
        const val MAPS = 50
        const val ROWS = 200
        const val CHICKEN_WIDTH = 1f

        /** Length of the loop with the narrowest gaps. */
        const val BASE_LOOP = 13f
    }
}
