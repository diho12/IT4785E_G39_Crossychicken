package com.example.crossychicken.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.imageResource
import com.example.crossychicken.R
import com.example.crossychicken.game.GRASS_TILES
import com.example.crossychicken.game.PIXELS_PER_CELL
import com.example.crossychicken.game.SPRITE_HEIGHT
import com.example.crossychicken.ui.theme.RoadLine
import kotlin.math.ceil
import kotlin.random.Random

/** Something that travels along a [LaneStrip]; length in cells, at most [LONGEST_MOVER]. */
data class Mover(@DrawableRes val picture: Int, val length: Float)

private const val LONGEST_MOVER = 3f

/** One row of the game world with its traffic (or logs) passing by. Purely decorative. */
@Composable
fun LaneStrip(
    @DrawableRes tile: Int,
    movers: List<Mover>,
    secondsPerLoop: Int,
    modifier: Modifier = Modifier,
    faceLeft: Boolean = false,
    edgeLines: Boolean = false
) {
    val ground = ImageBitmap.imageResource(tile)
    val pictures = movers.map { ImageBitmap.imageResource(it.picture) }
    val progress by rememberInfiniteTransition(label = "lane").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(secondsPerLoop * 1000, easing = LinearEasing)),
        label = "laneProgress"
    )

    Canvas(
        modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.lane_height))
            .clipToBounds()
    ) {
        val cell = size.height
        val pixel = cell / PIXELS_PER_CELL
        for (column in 0 until ceil(size.width / cell).toInt()) {
            drawPixelArt(ground, column * cell, 0f, pixel)
        }
        if (edgeLines) {
            val line = Size(size.width, pixel)
            drawRect(RoadLine, Offset(0f, pixel * 2), line)
            drawRect(RoadLine, Offset(0f, size.height - pixel * 3), line)
        }

        val loop = size.width / cell + LONGEST_MOVER
        // mirror the whole strip, so movers only ever need to travel to the right
        scale(scaleX = if (faceLeft) -1f else 1f, scaleY = 1f) {
            pictures.forEachIndexed { index, picture ->
                val x = (index * loop / movers.size + progress * loop) % loop - LONGEST_MOVER
                drawPixelArt(picture, x * cell, cell * (1f - SPRITE_HEIGHT) / 2f, pixel)
            }
        }
    }
}

/** The grass of the game world, with blades hanging over the rows above and below. */
@Composable
fun Modifier.grassTiles(edgeAbove: Boolean = false, edgeBelow: Boolean = false): Modifier {
    val cell = dimensionResource(R.dimen.lane_height)
    val tiles = GRASS_TILES.map { ImageBitmap.imageResource(it) }
    val bladesAbove = ImageBitmap.imageResource(R.drawable.grass_edge_up)
    val bladesBelow = ImageBitmap.imageResource(R.drawable.grass_edge_down)
    return drawBehind {
        val side = cell.toPx()
        val pixel = side / PIXELS_PER_CELL
        val columns = ceil(size.width / side).toInt()
        val random = Random(GRASS_SEED) // the same meadow every time it is drawn
        clipRect {
            for (row in 0 until ceil(size.height / side).toInt()) {
                for (column in 0 until columns) {
                    drawPixelArt(tiles.random(random), column * side, row * side, pixel)
                }
            }
        }
        for (column in 0 until columns) {
            if (edgeAbove) {
                drawPixelArt(bladesAbove, column * side, -bladesAbove.height * pixel, pixel)
            }
            if (edgeBelow) drawPixelArt(bladesBelow, column * side, size.height, pixel)
        }
    }
}

private const val GRASS_SEED = 4
