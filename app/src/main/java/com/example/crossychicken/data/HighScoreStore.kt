package com.example.crossychicken.data

import android.content.Context

class HighScoreStore(context: Context) : HighScoreRepository {
    private val prefs = context.getSharedPreferences("crossy_chicken", Context.MODE_PRIVATE)

    override var best: Int
        get() = prefs.getInt("high_score", 0)
        private set(value) {
            prefs.edit().putInt("high_score", value).apply()
        }

    override fun submit(score: Int): Boolean {
        if (score <= best) return false
        best = score
        return true
    }
}
