package com.example.crossychicken.data

import com.example.crossychicken.game.model.GameMap
import kotlinx.coroutines.flow.Flow

interface GameMapRepository {
    val selected: Flow<GameMap>

    suspend fun select(map: GameMap)
}
