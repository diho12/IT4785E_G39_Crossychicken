package com.example.crossychicken.game.model

enum class LaneType { GRASS, ROAD, RIVER }

/** speed is in cells/second; negative = moving left. Road lanes have cars, river lanes have logs. */
class Lane(
    val row: Int,
    val type: LaneType,
    val speed: Float = 0f,
    val cars: List<Car> = emptyList<Car>(),
    val logs: List<`WoodLog`> = emptyList<`WoodLog`>()
)