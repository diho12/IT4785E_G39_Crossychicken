package com.example.crossychicken.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/** A rectangle with a square notch out of each corner, like the corners in 8-bit games. */
class PixelCornerShape(
    topStart: CornerSize,
    topEnd: CornerSize = topStart,
    bottomEnd: CornerSize = topStart,
    bottomStart: CornerSize = topStart
) : CornerBasedShape(topStart, topEnd, bottomEnd, bottomStart) {

    override fun copy(
        topStart: CornerSize,
        topEnd: CornerSize,
        bottomEnd: CornerSize,
        bottomStart: CornerSize
    ) = PixelCornerShape(topStart, topEnd, bottomEnd, bottomStart)

    // every corner gets the same notch, so the layout direction makes no difference
    override fun createOutline(
        size: Size,
        topStart: Float,
        topEnd: Float,
        bottomEnd: Float,
        bottomStart: Float,
        layoutDirection: LayoutDirection
    ): Outline {
        val (width, height) = size
        val notch = topStart
        val path = Path().apply {
            moveTo(notch, 0f)
            lineTo(width - notch, 0f)
            lineTo(width - notch, notch)
            lineTo(width, notch)
            lineTo(width, height - notch)
            lineTo(width - notch, height - notch)
            lineTo(width - notch, height)
            lineTo(notch, height)
            lineTo(notch, height - notch)
            lineTo(0f, height - notch)
            lineTo(0f, notch)
            lineTo(notch, notch)
            close()
        }
        return Outline.Generic(path)
    }
}

private val pixelCorners = PixelCornerShape(CornerSize(4.dp))

val Shapes = Shapes(small = pixelCorners, medium = pixelCorners, large = pixelCorners)
