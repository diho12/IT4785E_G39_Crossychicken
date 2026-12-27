package com.example.crossychicken.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import com.example.crossychicken.R
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.ui.components.ChickenPortrait
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.grassTiles
import com.example.crossychicken.ui.components.pixelPainterResource
import com.example.crossychicken.ui.theme.CrossyChickenTheme

@get:StringRes
private val ChickenSkin.nameRes: Int
    get() = when (this) {
        ChickenSkin.CLASSIC -> R.string.skin_classic
        ChickenSkin.COCOA -> R.string.skin_cocoa
        ChickenSkin.MIDNIGHT -> R.string.skin_midnight
        ChickenSkin.BLOSSOM -> R.string.skin_blossom
        ChickenSkin.GOLDEN -> R.string.skin_golden
    }

/** Choose the chicken to play with. The golden one gets a row of its own. */
@Composable
fun CustomizeScreen(
    selected: ChickenSkin,
    onSelect: (ChickenSkin) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = dimensionResource(R.dimen.spacing_medium)
    Box(modifier.fillMaxSize().grassTiles(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(spacing)
                .widthIn(max = dimensionResource(R.dimen.customize_width)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    dimensionResource(R.dimen.outline_width),
                    MaterialTheme.colorScheme.outline
                )
            ) {
                Text(
                    text = stringResource(R.string.choose_chicken),
                    modifier = Modifier.padding(spacing),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f, fill = false).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                items(
                    items = ChickenSkin.entries,
                    key = { it.id },
                    span = { GridItemSpan(if (it == ChickenSkin.GOLDEN) maxLineSpan else 1) }
                ) { skin ->
                    SkinCard(
                        skin = skin,
                        selected = skin == selected,
                        onClick = { onSelect(skin) }
                    )
                }
            }
            GameButton(
                text = stringResource(R.string.done),
                icon = R.drawable.ic_check,
                onClick = onDone,
                modifier = Modifier.fillMaxWidth(),
                primary = true
            )
        }
    }
}

@Composable
private fun SkinCard(
    skin: ChickenSkin,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.secondaryContainer else colors.surfaceVariant,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        border = BorderStroke(dimensionResource(R.dimen.outline_width), colors.outline)
    ) {
        Box {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimensionResource(R.dimen.spacing_medium)),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ChickenPortrait(
                    skin = skin,
                    height = dimensionResource(R.dimen.skin_card_chicken_height)
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                val nameStyle = MaterialTheme.typography.labelLarge
                Text(
                    text = stringResource(skin.nameRes),
                    // stays on one line, also with a large system font
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 6.sp,
                        maxFontSize = nameStyle.fontSize
                    ),
                    maxLines = 1,
                    style = nameStyle
                )
            }
            if (selected) {
                Icon(
                    painter = pixelPainterResource(R.drawable.ic_check),
                    contentDescription = null, // being selected is already read out
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(dimensionResource(R.dimen.spacing_small))
                        .size(dimensionResource(R.dimen.button_icon_size))
                )
            }
        }
    }
}

@Preview
@Composable
private fun CustomizeScreenPreview() {
    CrossyChickenTheme(darkTheme = false) {
        CustomizeScreen(selected = ChickenSkin.GOLDEN, onSelect = {}, onDone = {})
    }
}

@Preview
@Composable
private fun CustomizeScreenDarkPreview() {
    CrossyChickenTheme(darkTheme = true) {
        CustomizeScreen(selected = ChickenSkin.COCOA, onSelect = {}, onDone = {})
    }
}
