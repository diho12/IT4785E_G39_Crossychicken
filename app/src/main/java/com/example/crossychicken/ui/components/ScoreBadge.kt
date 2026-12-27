package com.example.crossychicken.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import com.example.crossychicken.R

/** A framed number with a picture, such as the best score or the coins. */
@Composable
fun ScoreBadge(
    text: String,
    @DrawableRes picture: Int,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    contentDescription: String? = null
) {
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
                horizontal = dimensionResource(R.dimen.spacing_medium),
                vertical = dimensionResource(R.dimen.spacing_small)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = pixelPainterResource(picture),
                contentDescription = contentDescription,
                modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size)),
                tint = tint
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
            Text(text = text, style = MaterialTheme.typography.titleMedium)
        }
    }
}
