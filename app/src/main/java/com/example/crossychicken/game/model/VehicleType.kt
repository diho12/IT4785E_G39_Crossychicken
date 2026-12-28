package com.example.crossychicken.game.model

/** length in cells; it is both the drawn size and the hitbox. */
enum class VehicleType(val length: Float) {
    RED_CAR(1.5f),
    BLUE_CAR(1.5f),
    SUV(1.75f),
    TRUCK(2.5f),
    TANKER(3f),

    /** Only drives in express lanes. */
    MUSCLE_CAR(2f)
}
