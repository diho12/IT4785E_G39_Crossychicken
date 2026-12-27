package com.example.crossychicken.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R
import com.example.crossychicken.game.drawableRes
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.LogType
import com.example.crossychicken.game.model.VehicleType
import com.example.crossychicken.ui.components.ChickenPortrait
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.LaneStrip
import com.example.crossychicken.ui.components.Mover
import com.example.crossychicken.ui.components.SoundButton
import com.example.crossychicken.ui.components.grassTiles
import com.example.crossychicken.ui.components.pixelPainterResource
import com.example.crossychicken.ui.theme.Cream
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import com.example.crossychicken.ui.theme.Ink

private val firstRoad = listOf(VehicleType.TANKER, VehicleType.RED_CAR).map(::mover)
private val river =
    listOf(Mover(LogType.BARK.drawableRes(3f), 3f), Mover(LogType.MOSSY.drawableRes(2f), 2f))
private val secondRoad =
    listOf(VehicleType.BLUE_CAR, VehicleType.TRUCK, VehicleType.SUV).map(::mover)

private fun mover(type: VehicleType) = Mover(type.drawableRes, type.length)

/** The menu is a slice of the game world, with the chicken waiting to cross. */
@Composable
fun StartScreen(
    best: Int,
    soundOn: Boolean,
    skin: ChickenSkin,
    onToggleSound: () -> Unit,
    onPlay: () -> Unit,
    onCustomize: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .grassTiles()
                .statusBarsPadding()
                .padding(dimensionResource(R.dimen.spacing_small)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GameTitle(Modifier.weight(1f, fill = false))
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            BestScore(best)
        }

        LaneStrip(R.drawable.road_1, firstRoad, secondsPerLoop = 9, edgeLines = true)
        LaneStrip(R.drawable.water, river, secondsPerLoop = 14, faceLeft = true)
        LaneStrip(
            R.drawable.road_1,
            secondRoad,
            secondsPerLoop = 12,
            faceLeft = true,
            edgeLines = true
        )

        Column(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxWidth()
                .grassTiles()
                .navigationBarsPadding()
                .padding(dimensionResource(R.dimen.spacing_medium)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val buttonModifier = Modifier
                .widthIn(max = dimensionResource(R.dimen.menu_button_width))
                .fillMaxWidth()
            // gives way to the buttons when the screen is short
            ChickenPortrait(skin, Modifier.weight(1f, fill = false))
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            GameButton(
                text = stringResource(R.string.play),
                icon = R.drawable.ic_play,
                onClick = onPlay,
                modifier = buttonModifier,
                primary = true
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            GameButton(
                text = stringResource(R.string.customize),
                icon = R.drawable.ic_customize,
                onClick = onCustomize,
                modifier = buttonModifier
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            SoundButton(soundOn, onToggleSound, buttonModifier)
        }
    }
}

@Composable
private fun GameTitle(modifier: Modifier = Modifier) {
    val title = stringResource(R.string.app_name)
    val style = MaterialTheme.typography.displayMedium.copy(textAlign = TextAlign.Center)
    // shrinks to fit when the screen is short or the system font is large
    val autoSize = TextAutoSize.StepBased(minFontSize = 20.sp, maxFontSize = style.fontSize)
    val outline = with(LocalDensity.current) { dimensionResource(R.dimen.title_outline).toPx() }
    Box(modifier) {
        Text(
            text = title,
            modifier = Modifier.clearAndSetSemantics {}, // only the text on top is read out
            color = Ink,
            autoSize = autoSize,
            maxLines = 1,
            style = style.copy(drawStyle = Stroke(width = outline, join = StrokeJoin.Miter))
        )
        Text(text = title, color = Cream, autoSize = autoSize, maxLines = 1, style = style)
    }
}

@Composable
private fun BestScore(best: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            dimensionResource(R.dimen.outline_width),
            MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.spacing_large),
                vertical = dimensionResource(R.dimen.spacing_small)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = pixelPainterResource(R.drawable.ic_trophy),
                contentDescription = null,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size)),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text(
                text = stringResource(R.string.best_score, best),
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    CrossyChickenTheme(darkTheme = false) {
        StartScreen(
            best = 42,
            soundOn = true,
            skin = ChickenSkin.CLASSIC,
            onToggleSound = {},
            onPlay = {},
            onCustomize = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenDarkPreview() {
    CrossyChickenTheme(darkTheme = true) {
        StartScreen(
            best = 42,
            soundOn = false,
            skin = ChickenSkin.GOLDEN,
            onToggleSound = {},
            onPlay = {},
            onCustomize = {}
        )
    }
}
