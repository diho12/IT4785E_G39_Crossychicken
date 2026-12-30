package com.example.crossychicken.ui

import com.example.crossychicken.data.MusicTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GameUiStateTest {

    @Test
    fun musicTrack_MusicOn_FollowsTheScreen() {
        val tracks = Screen.entries.associateWith { GameUiState(it, musicOn = true).musicTrack }

        val expected = mapOf(
            Screen.START to MusicTrack.MENU,
            Screen.CUSTOMIZE to MusicTrack.MENU,
            Screen.PLAYING to MusicTrack.GAME,
            Screen.PAUSED to null
        )
        assertEquals(expected, tracks)
    }

    @Test
    fun musicTrack_MusicOff_IsAlwaysSilent() {
        for (screen in Screen.entries) assertNull(GameUiState(screen, musicOn = false).musicTrack)
    }
}
