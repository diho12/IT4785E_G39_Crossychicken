package com.example.crossychicken.fake

import com.example.crossychicken.data.HighScoreRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeHighScoreRepository(best: Int = 0) : HighScoreRepository {
    override val best = MutableStateFlow(best)

    override suspend fun submit(score: Int) {
        if (score > best.value) best.value = score
    }
}
