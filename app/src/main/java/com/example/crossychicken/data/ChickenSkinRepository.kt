package com.example.crossychicken.data

import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.Flow

interface ChickenSkinRepository {
    val selected: Flow<ChickenSkin>

    suspend fun select(skin: ChickenSkin)
}
