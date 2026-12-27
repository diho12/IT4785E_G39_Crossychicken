package com.example.crossychicken.game

import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import com.example.crossychicken.game.model.VehicleType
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

        assertEquals(VehicleType.entries.toSet(), types)
    }

    @Test
    fun roadLanes_Generated_ChickenFitsBetweenVehicles() {
        roads.forEach { lane ->
            lane.cars.zipWithNext { car, next ->
                val space = next.x - (car.x + car.length)
                assertTrue("only $space cells free in row ${lane.row}", space > CHICKEN_WIDTH)
            }
        }
    }

    private companion object {
        const val MAPS = 50
        const val ROWS = 200
        const val CHICKEN_WIDTH = 1f
    }
}
