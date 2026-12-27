package com.example.crossychicken.fake

import com.example.crossychicken.data.CoinRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCoinRepository(total: Int = 0) : CoinRepository {
    override val total = MutableStateFlow(total)

    override suspend fun add(amount: Int) {
        total.value += amount
    }
}
