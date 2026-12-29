package com.example.crossychicken.fake

import com.example.crossychicken.data.GameMapRepository
import com.example.crossychicken.game.model.GameMap
import kotlinx.coroutines.flow.MutableStateFlow

class FakeGameMapRepository(selected: GameMap = GameMap.MEADOW) : GameMapRepository {
    override val selected = MutableStateFlow(selected)

    override suspend fun select(map: GameMap) {
        selected.value = map
    }
}
