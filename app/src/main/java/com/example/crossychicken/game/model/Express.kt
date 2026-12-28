package com.example.crossychicken.game.model

enum class ExpressPhase { EMPTY, WARNING, PASSING }

/** The fast car of an express lane. It stays away until the chicken comes close. */
class Express {
    val car = Car(0f, VehicleType.MUSCLE_CAR)
    var phase = ExpressPhase.EMPTY

    /** Seconds until the next phase can start. */
    var timer = 0f
}
