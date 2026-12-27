package com.example.crossychicken.fake

import com.example.crossychicken.data.HighScoreRepository

class FakeHighScoreRepository(override var best: Int = 0) : HighScoreRepository {
    override fun submit(score: Int): Boolean {
        if (score <= best) return false
        best = score
        return true
    }
}
