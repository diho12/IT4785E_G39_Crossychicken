package com.example.crossychicken.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import com.example.crossychicken.ui.theme.PauseScrim

@Composable
fun PauseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.pause)
    Box(modifier.fillMaxSize()) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(dimensionResource(R.dimen.spacing_small))
                .semantics { contentDescription = description }
        ) { Text(stringResource(R.string.pause_symbol), fontWeight = FontWeight.Bold) }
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
    val buttonModifier = Modifier.width(dimensionResource(R.dimen.menu_button_width))
    val buttonSpacing = Modifier.height(dimensionResource(R.dimen.spacing_medium))
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PauseScrim)
            .clickable(onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                stringResource(R.string.paused),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_large)))
            Button(onClick = onResume, modifier = buttonModifier) {
                Text(stringResource(R.string.resume))
            }
            Spacer(buttonSpacing)
            Button(onClick = onRestart, modifier = buttonModifier) {
                Text(stringResource(R.string.restart))
            }
            Spacer(buttonSpacing)
            OutlinedButton(onClick = onToggleSound, modifier = buttonModifier) {
                Text(
                    stringResource(if (soundOn) R.string.sound_on else R.string.sound_off),
                    color = Color.White
                )
            }
            Spacer(buttonSpacing)
            OutlinedButton(onClick = onMainMenu, modifier = buttonModifier) {
                Text(stringResource(R.string.main_menu), color = Color.White)
            }
        }
    }
}

@Preview
@Composable
private fun PauseButtonPreview() {
    CrossyChickenTheme(darkTheme = false, dynamicColor = false) {
        PauseButton(onClick = {})
    }
}

@Preview
@Composable
private fun PauseMenuPreview() {
    CrossyChickenTheme(darkTheme = false, dynamicColor = false) {
        PauseMenu(
            soundOn = true,
            onToggleSound = {},
            onResume = {},
            onRestart = {},
            onMainMenu = {}
        )
    }
}
