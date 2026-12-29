package com.example.crossychicken.game

import com.example.crossychicken.game.model.Car
import com.example.crossychicken.game.model.Express
import com.example.crossychicken.game.model.ExpressPhase
import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import com.example.crossychicken.game.model.LogType
import com.example.crossychicken.game.model.VehicleType
import com.example.crossychicken.game.model.WoodLog
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlin.random.Random

enum class Direction { UP, DOWN, LEFT, RIGHT }

enum class GameEvent { HOP, HIT, SPLASH, COIN, EXPRESS_WARNING }

/** Decides which animation is shown: a puff of feathers or a splash. */
enum class DeathCause { HIT, DROWNED }

/** How long the chicken takes to disappear, in seconds. */
const val DEATH_ANIMATION_SECONDS = 0.6f

/** Pass a seeded [random] to get the same map every time, for example in tests. */
class GameEngine(private val random: Random = Random.Default) {
    val cols = 9
    private val _lanes = HashMap<Int, Lane>()
    val lanes: Map<Int, Lane> get() = _lanes
    var cameraRow = 0f
        private set
    var playerRow = 0
        private set
    var playerX = (cols / 2).toFloat() // left edge in cells; fractional while on a log
        private set
    var bestRow = 0
        private set
    var facing = Direction.UP
        private set
    var alive = true
        private set
    var deathCause: DeathCause? = null
        private set

    /** Seconds since the chicken died. */
    var deadTimer = 0f
        private set
    val deathAnimationDone: Boolean
        get() = !alive && deadTimer >= DEATH_ANIMATION_SECONDS
    var onEvent: ((GameEvent) -> Unit)? = null

    private val span = cols + 4f // movers live in x range [-3, cols+1)
    private val inputQueue = ConcurrentLinkedQueue<Direction>()
    private var generatedUpTo = -1
    private var runType = LaneType.GROUND
    private var runLeft = 0
    private var prevRowHadObstacles = false

    @Volatile private var resetRequested = false
    private var started = false

    /** Called from the UI thread; consumed on the game thread in update(). */
    fun queueMove(dir: Direction) {
        inputQueue.add(dir)
    }

    fun requestReset() {
        resetRequested = true
    }

    fun reset() {
        inputQueue.clear()
        started = false
        prevRowHadObstacles = false
        _lanes.clear()
        generatedUpTo = -1
        runType = LaneType.GROUND
        runLeft = 0
        cameraRow = 0f
        playerRow = 0
        playerX = (cols / 2).toFloat()
        bestRow = 0
        facing = Direction.UP
        deadTimer = 0f
        deathCause = null
        alive = true
    }

    // ---------- lane generation ----------

    private val groundMin = 1
    private val groundMax = 5
    private val hazardMin = 1
    private val hazardMax = 3

    private fun nextType(row: Int): LaneType {
        if (row <= LAST_START_ROW) return LaneType.GROUND // safe start area

        if (runLeft <= 0) {
            runType = if (runType == LaneType.GROUND) {
                if (random.nextBoolean()) LaneType.ROAD else LaneType.RIVER
            } else {
                LaneType.GROUND
            }
            runLeft = if (runType == LaneType.GROUND) {
                random.nextInt(groundMin, groundMax + 1) // inclusive of groundMax
            } else {
                random.nextInt(hazardMin, hazardMax + 1)
            }
        }
        runLeft--
        return runType
    }

    private fun createLane(row: Int): Lane {
        val type = roadOrExpress(row, nextType(row))
        val dir = laneDirection(row, type)
        return when (type) {
            LaneType.ROAD -> {
                prevRowHadObstacles = false
                val speed = dir * (1.5f + random.nextFloat() * 2.5f)
                val count = random.nextInt(2, 4)
                // trucks and tankers only drive in lanes with room to spare
                val types = if (count == 2) ROAD_VEHICLES else SHORT_VEHICLES
                val gap = span / count
                val cars = List(count) { i ->
                    Car(LEFT_EDGE + i * gap + random.nextFloat(), types.random(random))
                }
                Lane(row, type, speed, cars = cars, loop = spreadOut(cars))
            }

            LaneType.EXPRESS -> {
                prevRowHadObstacles = false
                Lane(row, type, dir * EXPRESS_SPEED, express = Express())
            }

            LaneType.RIVER -> {
                prevRowHadObstacles = false
                val speed = dir * (1f + random.nextFloat() * 1.5f)
                val count = 3
                val length = 2f + random.nextInt(0, 2)
                val gap = span / count
                val offset = random.nextFloat() * gap
                val logs = List(count) { i ->
                    WoodLog(LEFT_EDGE + offset + i * gap, length, LogType.entries.random(random))
                }
                Lane(row, type, speed, logs = logs, loop = span)
            }

            LaneType.GROUND -> {
                var obstacles = emptySet<Int>()
                if (row > LAST_START_ROW && !prevRowHadObstacles && random.nextFloat() < 0.6f) {
                    val count = random.nextInt(1, 5) // 1..4 trees
                    obstacles = (0 until cols).shuffled(random).take(count).toSet()
                }
                prevRowHadObstacles = obstacles.isNotEmpty()
                Lane(row, type, obstacles = obstacles)
            }
        }
    }

    /**
     * Some roads start with an express lane. It looks like any other road until the warning,
     * and it always comes after safe ground, so the chicken has a safe place to wait.
     */
    private fun roadOrExpress(row: Int, type: LaneType): LaneType {
        val afterGround = lanes[row - 1]?.type == LaneType.GROUND
        val isExpress = type == LaneType.ROAD && afterGround && random.nextFloat() < EXPRESS_CHANCE
        return if (isExpress) LaneType.EXPRESS else type
    }

    /**
     * Makes the gaps between the vehicles of a lane 1, 1.5 or 2 times as wide, so some lanes
     * are busier than others. Returns the length of the loop the vehicles then drive in.
     */
    private fun spreadOut(cars: List<Car>): Float {
        val factor = GAP_FACTORS.random(random)
        val gaps = cars.indices.map { i ->
            val next = if (i == cars.lastIndex) cars.first().x + span else cars[i + 1].x
            (next - cars[i].x - cars[i].length) * factor
        }
        val loop = (cars.map { it.length } + gaps).sum()
        var position = random.nextFloat() * loop
        cars.forEachIndexed { i, car ->
            car.x = LEFT_EDGE + position % loop
            position += car.length + gaps[i]
        }
        return loop
    }

    /**
     * Spreads coins over the empty blocks of the ground section that ends at [lastRow].
     * Sections are at most as long as the rows generated ahead of the screen, so the
     * coins are always in place before the player can see them.
     */
    private fun placeCoins(lastRow: Int) {
        val section = generateSequence(lastRow) { it - 1 }
            .map { lanes[it] }
            .takeWhile { it?.type == LaneType.GROUND }
            .filterNotNull()
            .toList()
        val emptyBlocks = section.flatMap { lane ->
            (0 until cols).filter { it !in lane.obstacles }.map { column -> lane to column }
        }
        val amount = 1 + section.last().row / POINTS_PER_EXTRA_COIN
        emptyBlocks.shuffled(random).take(amount).forEach { (lane, column) ->
            lane.coins += column
        }
    }

    /**
     * Neighbouring river rows flow in opposite directions. With similar speeds in the same
     * direction their logs could stay out of reach of each other, leaving no way across.
     */
    private fun laneDirection(row: Int, type: LaneType): Float {
        val previous = lanes[row - 1]
        return when {
            type == LaneType.RIVER && previous?.type == LaneType.RIVER -> -sign(previous.speed)
            random.nextBoolean() -> 1f
            else -> -1f
        }
    }

    private fun ensureLanes(untilRow: Int) {
        while (generatedUpTo < untilRow) {
            generatedUpTo++
            _lanes[generatedUpTo] = createLane(generatedUpTo)
            val sectionEnds = runType == LaneType.GROUND && runLeft == 0
            if (generatedUpTo > LAST_START_ROW && sectionEnds) placeCoins(generatedUpTo)
        }
    }

    // ---------- gameplay ----------

    private fun isBlocked(row: Int, col: Int): Boolean =
        lanes[row]?.obstacles?.contains(col) == true

    private fun applyMove(dir: Direction) {
        val rowBefore = playerRow
        val xBefore = playerX
        val col = playerX.roundToInt()
        facing = dir // the chicken turns even when a tree is in the way

        when (dir) {
            Direction.UP -> if (!isBlocked(playerRow + 1, col)) playerRow++

            Direction.DOWN -> if (playerRow > 0 && !isBlocked(playerRow - 1, col)) playerRow--

            Direction.LEFT -> {
                val nx = (playerX - 1f).coerceIn(0f, cols - 1f)
                if (!isBlocked(playerRow, nx.roundToInt())) playerX = nx
            }

            Direction.RIGHT -> {
                val nx = (playerX + 1f).coerceIn(0f, cols - 1f)
                if (!isBlocked(playerRow, nx.roundToInt())) playerX = nx
            }
        }

        if (playerRow != rowBefore || playerX != xBefore) onEvent?.invoke(GameEvent.HOP)

        // on land the chicken snaps back to the grid; on rivers it stays where the log put it
        if (lanes[playerRow]?.type != LaneType.RIVER) {
            playerX = playerX.roundToInt().coerceIn(0, cols - 1).toFloat()
        }
        collectCoin()
        bestRow = max(bestRow, playerRow)
        // auto-scroll starts on the first real step forward
        if (playerRow > rowBefore) started = true
    }

    private fun collectCoin() {
        val lane = lanes[playerRow] ?: return
        val column = playerX.roundToInt()
        if (column !in lane.coins) return
        lane.coins -= column
        onEvent?.invoke(GameEvent.COIN)
    }

    private fun moveObjects(dt: Float) {
        for (lane in lanes.values) {
            when (lane.type) {
                LaneType.ROAD -> for (car in lane.cars) {
                    car.x = wrap(car.x + lane.speed * dt, lane)
                }

                LaneType.RIVER -> for (log in lane.logs) {
                    log.x = wrap(log.x + lane.speed * dt, lane)
                }

                LaneType.EXPRESS -> lane.express?.let { moveExpress(it, lane, dt) }

                LaneType.GROUND -> {}
            }
        }
    }

    /** Empty until the chicken is on the row before it, then a warning, then the car. */
    private fun moveExpress(express: Express, lane: Lane, dt: Float) {
        express.timer -= dt
        val car = express.car
        when (express.phase) {
            ExpressPhase.EMPTY -> if (playerRow in lane.row - 1..lane.row && express.timer <= 0f) {
                express.phase = ExpressPhase.WARNING
                express.timer = EXPRESS_WARNING_SECONDS
                onEvent?.invoke(GameEvent.EXPRESS_WARNING)
            }

            ExpressPhase.WARNING -> if (express.timer <= 0f) {
                express.phase = ExpressPhase.PASSING
                car.x = if (lane.speed > 0) -car.length else cols.toFloat()
            }

            ExpressPhase.PASSING -> {
                car.x += lane.speed * dt
                if (car.x < -car.length || car.x > cols) {
                    express.phase = ExpressPhase.EMPTY
                    express.timer = 1f + random.nextFloat() * 1.5f
                }
            }
        }
    }

    private fun wrap(x: Float, lane: Lane): Float = when {
        lane.speed > 0 && x >= LEFT_EDGE + lane.loop -> x - lane.loop
        lane.speed < 0 && x < LEFT_EDGE -> x + lane.loop
        else -> x
    }

    private fun hitByCar(): Boolean {
        val lane = lanes[playerRow] ?: return false
        val margin = 0.1f
        return lane.vehicles.any { car ->
            car.x + margin < playerX + 1 && car.x + car.length - margin > playerX
        }
    }

    /** Carries the chicken on its log. Returns true if it drowned or was carried off-screen. */
    private fun riverKills(dt: Float): Boolean {
        val lane = lanes[playerRow] ?: return false
        if (lane.type != LaneType.RIVER) return false
        val center = playerX + 0.5f
        lane.logs.firstOrNull { center >= it.x && center <= it.x + it.length } ?: return true
        playerX += lane.speed * dt
        return playerX < -0.5f || playerX > cols - 0.5f
    }

    private fun die(cause: DeathCause) {
        alive = false
        deathCause = cause
        onEvent?.invoke(if (cause == DeathCause.HIT) GameEvent.HIT else GameEvent.SPLASH)
    }

    fun update(rawDt: Float, visibleRows: Int) {
        if (resetRequested) {
            resetRequested = false
            reset()
        }
        val dt = min(rawDt, 0.05f)

        if (!alive) {
            deadTimer += dt
            var tapped = false
            while (inputQueue.poll() != null) tapped = true
            if (tapped && deathAnimationDone) reset()
            return
        }

        while (true) applyMove(inputQueue.poll() ?: break)

        ensureLanes(cameraRow.toInt() + visibleRows + 5)
        moveObjects(dt)

        when {
            hitByCar() -> die(DeathCause.HIT)
            riverKills(dt) -> die(DeathCause.DROWNED)
            playerRow < cameraRow - 0.9f -> die(DeathCause.HIT) // fell behind the camera
        }

        if (started) cameraRow += min(1.2f, 0.4f + bestRow * 0.005f) * dt // rows/second
        val target = (bestRow - 3).toFloat()
        if (target > cameraRow) cameraRow += (target - cameraRow) * min(1f, 8f * dt)

        _lanes.keys.removeAll { it < cameraRow.toInt() - 5 }
    }

    private companion object {
        const val LAST_START_ROW = 2

        /** Cars and logs leave and enter the lane here, out of sight. */
        const val LEFT_EDGE = -3f
        val GAP_FACTORS = listOf(1f, 1.5f, 2f)
        const val POINTS_PER_EXTRA_COIN = 50
        const val EXPRESS_CHANCE = 0.35f
        const val EXPRESS_SPEED = 18f
        const val EXPRESS_WARNING_SECONDS = 1f
        val ROAD_VEHICLES = VehicleType.entries - VehicleType.MUSCLE_CAR
        val SHORT_VEHICLES = listOf(VehicleType.RED_CAR, VehicleType.BLUE_CAR, VehicleType.SUV)
    }
}
