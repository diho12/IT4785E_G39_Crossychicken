package com.example.crossychicken.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.crossychicken.R
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.SoundButton
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import com.example.crossychicken.ui.theme.PauseScrim

@Composable
fun PauseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(dimensionResource(R.dimen.spacing_small))
                .size(dimensionResource(R.dimen.pause_button_size)),
            shape = MaterialTheme.shapes.small,
            border = outline()
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_pause),
                contentDescription = stringResource(R.string.pause),
                modifier = Modifier.padding(dimensionResource(R.dimen.spacing_medium))
            )
        }
    }
}

@Composable
fun PauseMenu(
    soundOn: Boolean,
    onToggleSound: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PauseScrim)
            .clickable(interactionSource = null, indication = null, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.spacing_large)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // the chicken peeks over the top edge of the card
            Image(
                painter = painterResource(R.drawable.chicken),
                contentDescription = null,
                modifier = Modifier
                    .height(dimensionResource(R.dimen.chicken_height))
                    .offset(y = dimensionResource(R.dimen.chicken_hidden))
            )
            Surface(
                modifier = Modifier.widthIn(max = dimensionResource(R.dimen.menu_card_width)),
                shape = MaterialTheme.shapes.large,
                border = outline()
            ) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_large)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.spacing_medium)
                    )
                ) {
                    val fullWidth = Modifier.fillMaxWidth()
                    Text(
                        text = stringResource(R.string.paused),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    GameButton(
                        text = stringResource(R.string.resume),
                        icon = R.drawable.ic_play,
                        onClick = onResume,
                        modifier = fullWidth,
                        primary = true
                    )
                    GameButton(
                        text = stringResource(R.string.restart),
                        icon = R.drawable.ic_restart,
                        onClick = onRestart,
                        modifier = fullWidth
                    )
                    SoundButton(soundOn, onToggleSound, fullWidth)
                    GameButton(
                        text = stringResource(R.string.main_menu),
                        icon = R.drawable.ic_home,
                        onClick = onMainMenu,
                        modifier = fullWidth
                    )
                }
            }
        }
    }
}

@Composable
private fun outline() =
    BorderStroke(dimensionResource(R.dimen.outline_width), MaterialTheme.colorScheme.outline)

@Preview
@Composable
private fun PauseButtonPreview() {
    CrossyChickenTheme {
        PauseButton(onClick = {})
    }
}

@Preview
@Composable
private fun PauseMenuPreview() {
    CrossyChickenTheme(darkTheme = false) {
        PauseMenu(
            soundOn = true,
            onToggleSound = {},
            onResume = {},
            onRestart = {},
            onMainMenu = {}
        )
    }
}

@Preview
@Composable
private fun PauseMenuDarkPreview() {
    CrossyChickenTheme(darkTheme = true) {
        PauseMenu(
            soundOn = false,
            onToggleSound = {},
            onResume = {},
            onRestart = {},
            onMainMenu = {}
        )
    }
}
