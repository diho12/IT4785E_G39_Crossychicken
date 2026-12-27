package com.example.crossychicken.data

import kotlinx.coroutines.flow.Flow

interface HighScoreRepository {
    val best: Flow<Int>

    /** Saves the score if it beats the record. */
    suspend fun submit(score: Int)
}
