package com.example.crossychicken.game

import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class Direction { UP, DOWN, LEFT, RIGHT }

class GameEngine {
    val cols = 9
    val lanes = HashMap<Int, Lane>()           // row -> lane
    var cameraRow = 0f
    var playerRow = 0
    var playerCol = cols / 2
    var bestRow = 0                             // score = furthest row reached

    private val inputQueue = ConcurrentLinkedQueue<Direction>()
    private var generatedUpTo = -1
    private var runType = LaneType.GRASS
    private var runLeft = 0

    /** Called from the UI thread; the game thread consumes it in update(). */
    fun queueMove(dir: Direction) { inputQueue.add(dir) }

    private fun nextType(row: Int): LaneType {
        if (row <= 2) return LaneType.GRASS     // safe start area
        if (runLeft <= 0) {
            runType = LaneType.values().random()
            runLeft = Random.nextInt(1, 4)      // 1-3 lanes of the same type
        }
        runLeft--
        return runType
    }

    private fun ensureLanes(untilRow: Int) {
        while (generatedUpTo < untilRow) {
            generatedUpTo++
            lanes[generatedUpTo] = Lane(generatedUpTo, nextType(generatedUpTo))
        }
    }

    private fun applyMove(dir: Direction) {
        when (dir) {
            Direction.UP -> playerRow++
            Direction.DOWN -> playerRow = max(0, playerRow - 1)
            Direction.LEFT -> playerCol = max(0, playerCol - 1)
            Direction.RIGHT -> playerCol = min(cols - 1, playerCol + 1)
        }
        bestRow = max(bestRow, playerRow)
    }

    fun update(dt: Float, visibleRows: Int) {
        while (true) applyMove(inputQueue.poll() ?: break)

        ensureLanes(cameraRow.toInt() + visibleRows + 5)

        // camera eases toward (furthest row - 3)
        val target = (bestRow - 3).toFloat()
        if (target > cameraRow) cameraRow += (target - cameraRow) * min(1f, 8f * dt)

        // drop lanes far behind the camera
        lanes.keys.removeAll { it < cameraRow.toInt() - 5 }
    }
}