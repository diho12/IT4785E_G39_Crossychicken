package com.example.crossychicken.data

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.example.crossychicken.R

class SoundManager(context: Context) {

    private val prefs = context.getSharedPreferences("crossy_chicken", Context.MODE_PRIVATE)

    @Volatile private var on = prefs.getBoolean("sound_on", true)

    var enabled: Boolean
        get() = on
        set(value) {
            on = value
            prefs.edit().putBoolean("sound_on", value).apply()
        }

    private val pool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val hop = pool.load(context, R.raw.hop, 1)
    private val hit = pool.load(context, R.raw.hit, 1)
    private val splash = pool.load(context, R.raw.splash, 1)

    private fun play(id: Int) {
        if (on) pool.play(id, 1f, 1f, 1, 0, 1f)
    }

    fun playHop() = play(hop)

    fun playHit() = play(hit)

    fun playSplash() = play(splash)

    fun release() = pool.release()
}
