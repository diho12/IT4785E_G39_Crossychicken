package com.example.crossychicken.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import com.example.crossychicken.ui.theme.GrassGreen

@Composable
fun StartScreen(
    best: Int,
    soundOn: Boolean,
    onToggleSound: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().background(GrassGreen),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            stringResource(R.string.app_name),
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
        Text(stringResource(R.string.best_score, best), fontSize = 20.sp, color = Color.White)
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_extra_large)))
        Button(onClick = onPlay) { Text(stringResource(R.string.play), fontSize = 22.sp) }
        Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
        OutlinedButton(onClick = onToggleSound) {
            Text(
                stringResource(if (soundOn) R.string.sound_on else R.string.sound_off),
                color = Color.White
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    CrossyChickenTheme(darkTheme = false, dynamicColor = false) {
        StartScreen(best = 42, soundOn = true, onToggleSound = {}, onPlay = {})
    }
}
