package com.example.crossychicken.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R

@Composable
fun menuOutline() =
    BorderStroke(dimensionResource(R.dimen.outline_width), MaterialTheme.colorScheme.outline)

/** A framed card that is colored while it is selected; [action] makes it react to taps. */
@Composable
fun MenuCard(
    selected: Boolean,
    action: Modifier,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.clip(MaterialTheme.shapes.medium).then(action),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.secondaryContainer else colors.surfaceVariant,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        border = menuOutline(),
        content = content
    )
}

/** One line of text that shrinks to fit, also with a large system font. */
@Composable
fun OneLineText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge
) {
    Text(
        text = text,
        modifier = modifier,
        autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = style.fontSize),
        maxLines = 1,
        style = style
    )
}
