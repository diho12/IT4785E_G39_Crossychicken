package com.example.crossychicken.fake

import com.example.crossychicken.data.ChickenSkinRepository
import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.MutableStateFlow

class FakeChickenSkinRepository(selected: ChickenSkin = ChickenSkin.CLASSIC) :
    ChickenSkinRepository {
    override val selected = MutableStateFlow(selected)
    override val owned = MutableStateFlow(setOf(ChickenSkin.CLASSIC, selected))

    /** Whether there are enough coins for the next purchase. */
    var canAfford = true

    override suspend fun select(skin: ChickenSkin) {
        if (skin in owned.value) selected.value = skin
    }

    override suspend fun buy(skin: ChickenSkin): Boolean {
        if (!canAfford || skin in owned.value) return false
        owned.value += skin
        selected.value = skin
        return true
    }
}
