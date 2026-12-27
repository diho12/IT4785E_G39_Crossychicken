package com.example.crossychicken.data

interface HighScoreRepository {
    val best: Int

    /** Saves the score if it beats the record. Returns true on a new record. */
    fun submit(score: Int): Boolean
}
