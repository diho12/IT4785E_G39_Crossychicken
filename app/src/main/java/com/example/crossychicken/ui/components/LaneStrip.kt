package com.example.crossychicken.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import com.example.crossychicken.R
import com.example.crossychicken.game.SPRITE_HEIGHT
import com.example.crossychicken.ui.theme.GrassGreen
import com.example.crossychicken.ui.theme.GrassGreenDark
import kotlin.math.ceil

/** Something that travels along a [LaneStrip]; length in cells, at most [LONGEST_MOVER]. */
data class Mover(@DrawableRes val picture: Int, val length: Float)

private const val LONGEST_MOVER = 3f

/** One row of the game world with its traffic (or logs) passing by. Purely decorative. */
@Composable
fun LaneStrip(
    color: Color,
    movers: List<Mover>,
    secondsPerLoop: Int,
    modifier: Modifier = Modifier,
    faceLeft: Boolean = false
) {
    val painters = movers.map { painterResource(it.picture) }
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
            .background(color)
            .clipToBounds()
    ) {
        val cell = size.height
        val loop = size.width / cell + LONGEST_MOVER
        // mirror the whole strip, so movers only ever need to drive to the right
        scale(scaleX = if (faceLeft) -1f else 1f, scaleY = 1f) {
            movers.forEachIndexed { index, mover ->
                val x = (index * loop / movers.size + progress * loop) % loop - LONGEST_MOVER
                translate(left = x * cell, top = cell * (1f - SPRITE_HEIGHT) / 2f) {
                    with(painters[index]) {
                        draw(Size(mover.length * cell, cell * SPRITE_HEIGHT))
                    }
                }
            }
        }
    }
}

/** The checkered grass of the game board. */
@Composable
fun Modifier.grassTiles(): Modifier {
    val tile = dimensionResource(R.dimen.lane_height)
    return drawBehind {
        val side = tile.toPx()
        drawRect(GrassGreen)
        for (row in 0 until ceil(size.height / side).toInt()) {
            for (column in 0 until ceil(size.width / side).toInt()) {
                if ((row + column) % 2 == 1) {
                    drawRect(
                        color = GrassGreenDark,
                        topLeft = Offset(column * side, row * side),
                        size = Size(
                            width = minOf(side, size.width - column * side),
                            height = minOf(side, size.height - row * side)
                        )
                    )
                }
            }
        }
    }
}
