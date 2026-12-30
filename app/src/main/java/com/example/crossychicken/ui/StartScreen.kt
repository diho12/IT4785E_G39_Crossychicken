package com.example.crossychicken.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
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
import com.example.crossychicken.game.art
import com.example.crossychicken.game.drawableRes
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.game.model.LogType
import com.example.crossychicken.game.model.VehicleType
import com.example.crossychicken.ui.components.ChickenPortrait
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.LaneStrip
import com.example.crossychicken.ui.components.Mover
import com.example.crossychicken.ui.components.ScoreBadge
import com.example.crossychicken.ui.components.groundTiles
import com.example.crossychicken.ui.theme.Cream
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import com.example.crossychicken.ui.theme.Ink

private val firstRoad = listOf(VehicleType.TANKER, VehicleType.RED_CAR).map(::mover)
private val GameMap.riverMovers
    get() = listOf(
        Mover(art.log(LogType.BARK).long, 3f),
        Mover(art.log(LogType.MOSSY).short, 2f)
    )
private val secondRoad =
    listOf(VehicleType.BLUE_CAR, VehicleType.TRUCK, VehicleType.SUV).map(::mover)

private fun mover(type: VehicleType) = Mover(type.drawableRes, type.length)

/** The menu is a slice of the game world, with the chicken waiting to cross. */
@Composable
fun StartScreen(
    best: Int,
    coins: Int,
    skin: ChickenSkin,
    map: GameMap,
    onPlay: () -> Unit,
    onCustomize: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .groundTiles(map)
                .statusBarsPadding()
                .padding(dimensionResource(R.dimen.spacing_small)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            GameTitle(Modifier.weight(1f, fill = false))
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            // side by side, or below each other when the system font is very large
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.spacing_small),
                    Alignment.CenterHorizontally
                ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
            ) {
                ScoreBadge(
                    text = stringResource(R.string.best_score, best),
                    picture = R.drawable.ic_trophy,
                    tint = MaterialTheme.colorScheme.primary
                )
                ScoreBadge(
                    text = coins.toString(),
                    picture = R.drawable.coin_1,
                    contentDescription = stringResource(R.string.coins)
                )
            }
        }

        LaneStrip(R.drawable.road_1, firstRoad, secondsPerLoop = 9, edgeLines = true)
        LaneStrip(map.art.water, map.riverMovers, secondsPerLoop = 14, faceLeft = true)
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
                .groundTiles(map)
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
                icon = R.drawable.ic_chicken,
                secondIcon = R.drawable.ic_map,
                onClick = onCustomize,
                modifier = buttonModifier
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            GameButton(
                text = stringResource(R.string.settings),
                icon = R.drawable.ic_settings,
                onClick = onSettings,
                modifier = buttonModifier
            )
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

@Preview(showBackground = true)
@Composable
private fun StartScreenPreview() {
    CrossyChickenTheme(darkTheme = false) {
        StartScreen(
            best = 42,
            coins = 17,
            skin = ChickenSkin.CLASSIC,
            map = GameMap.MEADOW,
            onPlay = {},
            onCustomize = {},
            onSettings = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun StartScreenDarkPreview() {
    CrossyChickenTheme(darkTheme = true) {
        StartScreen(
            best = 42,
            coins = 17,
            skin = ChickenSkin.GOLDEN,
            map = GameMap.SNOW,
            onPlay = {},
            onCustomize = {},
            onSettings = {}
        )
    }
}
