package com.example.crossychicken.game.model

enum class LaneType { GROUND, ROAD, RIVER, EXPRESS }

/** speed is in cells/second; negative = moving left. Road lanes have cars, river lanes have logs, ground lanes can have obstacles (blocked columns). */
class Lane(
    val row: Int,
    val type: LaneType,
    val speed: Float = 0f,
    val cars: List<Car> = emptyList<Car>(),
    val logs: List<WoodLog> = emptyList<WoodLog>(),
    val obstacles: Set<Int> = emptySet<Int>(),
    /** Cars and logs come back after this many cells. */
    val loop: Float = 0f,
    /** Only for express lanes. */
    val express: Express? = null
) {
    /** Everything that can hit the chicken at this moment. */
    val vehicles: List<Car>
        get() = if (express?.phase == ExpressPhase.PASSING) listOf(express.car) else cars

    /** Columns with a coin; only on the ground, and never on an obstacle. */
    var coins: Set<Int> = emptySet()
        internal set
}
