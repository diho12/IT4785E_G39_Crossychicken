package com.example.crossychicken.game.model

enum class LaneType { GRASS, ROAD, RIVER }

data class Lane(val row: Int, val type: LaneType)