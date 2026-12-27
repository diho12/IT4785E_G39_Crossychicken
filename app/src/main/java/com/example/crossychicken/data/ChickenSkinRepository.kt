package com.example.crossychicken.data

import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.Flow

interface ChickenSkinRepository {
    val selected: Flow<ChickenSkin>

    /** Free chickens are always included. */
    val owned: Flow<Set<ChickenSkin>>

    /** Does nothing for a chicken that is not owned. */
    suspend fun select(skin: ChickenSkin)

    /** Pays with the saved coins and selects the chicken. Returns false if nothing was bought. */
    suspend fun buy(skin: ChickenSkin): Boolean
}
