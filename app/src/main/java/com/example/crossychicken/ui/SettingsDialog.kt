package com.example.crossychicken.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.example.crossychicken.R
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.menuOutline
import com.example.crossychicken.ui.theme.CrossyChickenTheme

/** Opens from the start screen and the pause menu. Changes work and are saved right away. */
@Composable
fun SettingsDialog(
    musicOn: Boolean,
    soundOn: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.widthIn(max = dimensionResource(R.dimen.menu_card_width)),
            shape = MaterialTheme.shapes.large,
            border = menuOutline()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.spacing_large)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.spacing_medium)
                )
            ) {
                Text(
                    text = stringResource(R.string.settings),
                    style = MaterialTheme.typography.headlineMedium
                )
                GameButton(
                    text = stringResource(if (musicOn) R.string.music_on else R.string.music_off),
                    icon = if (musicOn) R.drawable.ic_music_on else R.drawable.ic_music_off,
                    onClick = onToggleMusic
                )
                GameButton(
                    text = stringResource(if (soundOn) R.string.sound_on else R.string.sound_off),
                    icon = if (soundOn) R.drawable.ic_sound_on else R.drawable.ic_sound_off,
                    onClick = onToggleSound
                )
                GameButton(
                    text = stringResource(R.string.done),
                    icon = R.drawable.ic_check,
                    onClick = onDismiss,
                    primary = true
                )
            }
        }
    }
}

@Preview
@Composable
private fun SettingsDialogPreview() {
    CrossyChickenTheme(darkTheme = false) {
        SettingsDialog(
            musicOn = true,
            soundOn = false,
            onToggleMusic = {},
            onToggleSound = {},
            onDismiss = {}
        )
    }
}
