package com.example.crossychicken.game.model

enum class LogType { BARK, MOSSY }

/** x = left edge in grid cells (can be fractional), length in cells. */
data class WoodLog(var x: Float, val length: Float, val type: LogType)
