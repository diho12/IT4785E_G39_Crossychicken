package com.example.crossychicken.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R

/** A chunky button that sinks onto its base while pressed. */
@Composable
fun GameButton(
    text: String,
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    @DrawableRes secondIcon: Int? = null
) {
    val colors = MaterialTheme.colorScheme
    val depth = dimensionResource(R.dimen.button_depth)
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) depth else 0.dp, label = "buttonSink")

    Box(modifier) {
        Surface(
            modifier = Modifier.matchParentSize().padding(top = depth),
            shape = MaterialTheme.shapes.medium,
            color = colors.outline,
            content = {}
        )
        Button(
            onClick = onClick,
            modifier = Modifier
                .padding(bottom = depth)
                .offset { IntOffset(x = 0, y = sink.roundToPx()) }
                .fillMaxWidth()
                .heightIn(min = dimensionResource(R.dimen.button_min_height)),
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (primary) colors.primary else colors.surfaceVariant,
                contentColor = if (primary) colors.onPrimary else colors.onSurfaceVariant
            ),
            border = BorderStroke(dimensionResource(R.dimen.outline_width), colors.outline),
            interactionSource = interactionSource
        ) {
            ButtonIcon(icon)
            if (secondIcon != null) {
                Spacer(Modifier.width(dimensionResource(R.dimen.spacing_small)))
                ButtonIcon(secondIcon)
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.spacing_medium)))
            val style = with(MaterialTheme.typography) { if (primary) titleLarge else titleMedium }
            Text(
                text = text,
                // stays on one line, also with a large system font
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 8.sp,
                    maxFontSize = style.fontSize
                ),
                maxLines = 1,
                style = style
            )
        }
    }
}

/** Only decoration: the text of the button already says what it does. */
@Composable
private fun ButtonIcon(@DrawableRes icon: Int, modifier: Modifier = Modifier) {
    Icon(
        painter = pixelPainterResource(icon),
        contentDescription = null,
        modifier = modifier.size(dimensionResource(R.dimen.button_icon_size))
    )
}

@Composable
fun SoundButton(soundOn: Boolean, onToggleSound: () -> Unit, modifier: Modifier = Modifier) {
    GameButton(
        text = stringResource(if (soundOn) R.string.sound_on else R.string.sound_off),
        icon = if (soundOn) R.drawable.ic_sound_on else R.drawable.ic_sound_off,
        onClick = onToggleSound,
        modifier = modifier
    )
}
