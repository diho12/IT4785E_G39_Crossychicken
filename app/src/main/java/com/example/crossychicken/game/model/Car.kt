package com.example.crossychicken.game.model

/** x = left edge in grid cells (can be fractional), length in cells. */
data class Car(var x: Float, val type: VehicleType) {
    val length: Float get() = type.length
}
