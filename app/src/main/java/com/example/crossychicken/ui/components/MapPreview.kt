package com.example.crossychicken.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.imageResource
import com.example.crossychicken.R
import com.example.crossychicken.game.PIXELS_PER_CELL
import com.example.crossychicken.game.SPRITE_HEIGHT
import com.example.crossychicken.game.art
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.game.model.LogType
import kotlin.math.ceil
import kotlin.random.Random

/** A small piece of a map: a row of ground with obstacles above a row of water with both kinds of logs. */
@Composable
fun MapPreview(map: GameMap, modifier: Modifier = Modifier) {
    val art = map.art
    val ground = art.groundTiles.map { ImageBitmap.imageResource(it) }
    val water = ImageBitmap.imageResource(art.water)
    val bank = ImageBitmap.imageResource(art.bankTop)
    val obstacle = ImageBitmap.imageResource(art.obstacle)
    val rareObstacle = ImageBitmap.imageResource(art.rareObstacle)
    val logs = LogType.entries.map { ImageBitmap.imageResource(art.log(it).short) }

    Canvas(
        modifier
            .height(dimensionResource(R.dimen.map_preview_height))
            .clipToBounds()
    ) {
        val cell = size.height / 2
        val pixel = cell / PIXELS_PER_CELL
        val columns = ceil(size.width / cell).toInt()
        val random = Random(map.ordinal)
        for (column in 0 until columns) {
            drawPixelArt(ground.random(random), column * cell, 0f, pixel)
            drawPixelArt(water, column * cell, cell, pixel)
        }
        for (column in 0 until columns) {
            drawPixelArt(bank, column * cell, cell - 2 * pixel, pixel)
            if (column % 3 == 1) {
                val picture = if (column % 2 == 0) rareObstacle else obstacle
                drawPixelArt(picture, column * cell, 0f, pixel)
            }
            if (column % 4 == 1) {
                val top = cell + cell * (1f - SPRITE_HEIGHT) / 2f
                drawPixelArt(logs[column / 4 % logs.size], column * cell, top, pixel)
            }
        }
    }
}
