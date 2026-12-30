package com.example.crossychicken.data

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import androidx.annotation.RawRes
import com.example.crossychicken.R

enum class MusicTrack(@RawRes val audioRes: Int) {
    MENU(R.raw.music_menu),
    GAME(R.raw.music_game)
}

/**
 * Loops one track at a time in the background. Short effects belong in [SoundManager].
 * Only for the main thread.
 */
class MusicPlayer(private val context: Context) {
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val players = mutableMapOf<MusicTrack, MediaPlayer>()
    private var inForeground = false

    /** Asked for the speaker; [interrupted] while a call or another app has it. */
    private var focusRequested = false
    private var interrupted = false

    /** Null pauses the music; the same track then goes on where it stopped. */
    var track: MusicTrack? = null
        set(value) {
            if (field == value) return
            field = value
            update()
        }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> interrupted = false

            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> interrupted = true

            AudioManager.AUDIOFOCUS_LOSS -> {
                interrupted = true
                focusRequested = false // taken for good: only ask again in resume()
            }
        }
        update()
    }

    fun resume() {
        inForeground = true
        if (!focusRequested) interrupted = false
        update()
    }

    fun pause() {
        inForeground = false
        update()
    }

    fun release() {
        track = null
        players.values.forEach { it.release() }
        players.clear()
    }

    private fun update() {
        val wanted = track.takeIf { inForeground }
        players.values.filter { it.isPlaying }.forEach { it.pause() }
        if (wanted == null) {
            abandonFocus()
        } else if (!interrupted && requestFocus()) {
            start(wanted)
        }
    }

    private fun start(wanted: MusicTrack) {
        val player = players[wanted] ?: createPlayer(wanted) ?: return
        players.filterKeys { it != wanted }.values.forEach { it.seekTo(0) }
        player.start()
    }

    private fun createPlayer(track: MusicTrack): MediaPlayer? {
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        return MediaPlayer.create(
            context,
            track.audioRes,
            attributes,
            audioManager.generateAudioSessionId()
        )?.apply {
            isLooping = true
            setVolume(VOLUME, VOLUME)
            players[track] = this
        }
    }

    @Suppress("DEPRECATION") // the replacement needs API 26
    private fun requestFocus(): Boolean {
        if (!focusRequested) {
            focusRequested = audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
        return focusRequested
    }

    @Suppress("DEPRECATION") // the replacement needs API 26
    private fun abandonFocus() {
        if (focusRequested) audioManager.abandonAudioFocus(focusListener)
        focusRequested = false
        interrupted = false
    }

    private companion object {
        /** Quieter than the effects, so the warning of an express lane is easy to hear. */
        const val VOLUME = 0.5f
    }
}
