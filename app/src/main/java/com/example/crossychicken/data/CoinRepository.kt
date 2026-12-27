package com.example.crossychicken.data

import kotlinx.coroutines.flow.Flow

interface CoinRepository {
    /** The coins the player has: collected over every run, minus what was spent. */
    val total: Flow<Int>

    suspend fun add(amount: Int)
}
