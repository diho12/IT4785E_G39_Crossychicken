package com.example.crossychicken.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.crossychicken.R
import com.example.crossychicken.game.model.ChickenSkin
import kotlin.math.roundToInt

/** Like painterResource, but enlarged pixels stay sharp instead of getting blurred. */
@Composable
fun pixelPainterResource(@DrawableRes id: Int): Painter {
    val image = ImageBitmap.imageResource(id)
    return remember(image) { BitmapPainter(image, filterQuality = FilterQuality.None) }
}

@get:DrawableRes
private val ChickenSkin.portraitRes: Int
    get() = when (this) {
        ChickenSkin.CLASSIC -> R.drawable.chicken_classic
        ChickenSkin.COCOA -> R.drawable.chicken_cocoa
        ChickenSkin.MIDNIGHT -> R.drawable.chicken_midnight
        ChickenSkin.BLOSSOM -> R.drawable.chicken_blossom
        ChickenSkin.GOLDEN -> R.drawable.chicken_golden
    }

/** The chicken from the front, as tall as [height] or less if there is no room. */
@Composable
fun ChickenPortrait(
    skin: ChickenSkin,
    modifier: Modifier = Modifier,
    height: Dp = dimensionResource(R.dimen.chicken_height)
) {
    val image = ImageBitmap.imageResource(skin.portraitRes)
    Image(
        painter = pixelPainterResource(skin.portraitRes),
        contentDescription = null,
        modifier = modifier
            .height(height)
            .aspectRatio(
                ratio = image.width / image.height.toFloat(),
                matchHeightConstraintsFirst = true
            )
    )
}

/** Draws pixel art with [pixel] screen pixels for every pixel in the picture. */
internal fun DrawScope.drawPixelArt(image: ImageBitmap, x: Float, y: Float, pixel: Float) {
    val left = x.roundToInt()
    val top = y.roundToInt()
    drawImage(
        image = image,
        dstOffset = IntOffset(left, top),
        // measured from the rounded edges, so neighbouring tiles never leave a gap
        dstSize = IntSize(
            width = (x + image.width * pixel).roundToInt() - left,
            height = (y + image.height * pixel).roundToInt() - top
        ),
        filterQuality = FilterQuality.None
    )
}
