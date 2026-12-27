package com.example.crossychicken.data

import android.content.Context

interface SoundSettingsRepository {
    var enabled: Boolean
}

class SoundSettingsStore(context: Context) : SoundSettingsRepository {
    private val prefs = context.getSharedPreferences("crossy_chicken", Context.MODE_PRIVATE)

    // cached because the game thread reads it before every sound
    @Volatile private var on = prefs.getBoolean("sound_on", true)

    override var enabled: Boolean
        get() = on
        set(value) {
            on = value
            prefs.edit().putBoolean("sound_on", value).apply()
        }
}
