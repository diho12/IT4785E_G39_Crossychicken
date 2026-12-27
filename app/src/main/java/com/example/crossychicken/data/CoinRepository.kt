package com.example.crossychicken.data

import kotlinx.coroutines.flow.Flow

interface CoinRepository {
    /** All coins collected so far, over every run. */
    val total: Flow<Int>

    suspend fun add(amount: Int)
}
