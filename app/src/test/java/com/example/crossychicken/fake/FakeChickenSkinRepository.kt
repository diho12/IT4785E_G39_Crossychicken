package com.example.crossychicken.fake

import com.example.crossychicken.data.ChickenSkinRepository
import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.MutableStateFlow

class FakeChickenSkinRepository(selected: ChickenSkin = ChickenSkin.CLASSIC) :
    ChickenSkinRepository {
    override val selected = MutableStateFlow(selected)

    override suspend fun select(skin: ChickenSkin) {
        selected.value = skin
    }
}
