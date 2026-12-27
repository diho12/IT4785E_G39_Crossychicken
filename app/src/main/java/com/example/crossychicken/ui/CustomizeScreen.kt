package com.example.crossychicken.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.crossychicken.R
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.ui.components.ChickenPortrait
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.ScoreBadge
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

/** Choose the chicken to play with, or unlock a new one. The golden one gets its own row. */
@Composable
fun CustomizeScreen(
    selected: ChickenSkin,
    owned: Set<ChickenSkin>,
    coins: Int,
    onSelect: (ChickenSkin) -> Unit,
    onBuy: (ChickenSkin) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = dimensionResource(R.dimen.spacing_medium)
    var skinToUnlock by rememberSaveable { mutableStateOf<ChickenSkin?>(null) }

    Box(modifier.fillMaxSize().grassTiles(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(spacing)
                .widthIn(max = dimensionResource(R.dimen.customize_width)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Header(coins)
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
                    val isOwned = skin in owned
                    SkinCard(
                        skin = skin,
                        selected = skin == selected,
                        owned = isOwned,
                        onClick = { if (isOwned) onSelect(skin) else skinToUnlock = skin }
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

    skinToUnlock?.let { skin ->
        UnlockDialog(
            skin = skin,
            coins = coins,
            onUnlock = {
                onBuy(skin)
                skinToUnlock = null
            },
            onDismiss = { skinToUnlock = null }
        )
    }
}

@Composable
private fun Header(coins: Int, modifier: Modifier = Modifier) {
    val titleStyle = MaterialTheme.typography.titleMedium
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        Surface(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = MaterialTheme.shapes.medium,
            border = outline()
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = stringResource(R.string.choose_chicken),
                    modifier = Modifier.padding(dimensionResource(R.dimen.spacing_small)),
                    textAlign = TextAlign.Center,
                    style = titleStyle
                )
            }
        }
        ScoreBadge(
            text = coins.toString(),
            picture = R.drawable.coin_1,
            contentDescription = stringResource(R.string.coins)
        )
    }
}

@Composable
private fun SkinCard(
    skin: ChickenSkin,
    selected: Boolean,
    owned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val action = if (owned) {
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    } else {
        Modifier.clickable(
            role = Role.Button,
            onClickLabel = stringResource(R.string.unlock),
            onClick = onClick
        )
    }
    Surface(
        modifier = modifier.clip(MaterialTheme.shapes.medium).then(action),
        shape = MaterialTheme.shapes.medium,
        color = if (selected) colors.secondaryContainer else colors.surfaceVariant,
        contentColor = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        border = outline()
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
                    modifier = if (owned) Modifier else Modifier.alpha(LOCKED_ALPHA),
                    height = dimensionResource(R.dimen.skin_card_chicken_height)
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                CardText(stringResource(skin.nameRes))
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Row(
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.price_coin_size)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (owned) {
                        CardText(stringResource(R.string.owned))
                    } else {
                        Image(
                            painter = pixelPainterResource(R.drawable.coin_1),
                            contentDescription = stringResource(R.string.coins),
                            modifier = Modifier.size(dimensionResource(R.dimen.price_coin_size))
                        )
                        CardText(skin.price.toString())
                    }
                }
            }
            if (selected || !owned) {
                Icon(
                    painter = pixelPainterResource(
                        if (owned) R.drawable.ic_check else R.drawable.ic_lock
                    ),
                    // being selected is already read out
                    contentDescription = if (owned) null else stringResource(R.string.locked),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(dimensionResource(R.dimen.spacing_small))
                        .size(dimensionResource(R.dimen.button_icon_size))
                )
            }
        }
    }
}

/** One line of text that shrinks to fit, also with a large system font. */
@Composable
private fun CardText(text: String) {
    val style = MaterialTheme.typography.labelLarge
    Text(
        text = text,
        autoSize = TextAutoSize.StepBased(minFontSize = 6.sp, maxFontSize = style.fontSize),
        maxLines = 1,
        style = style
    )
}

/** Asks before spending coins, or tells how many are missing. */
@Composable
private fun UnlockDialog(
    skin: ChickenSkin,
    coins: Int,
    onUnlock: () -> Unit,
    onDismiss: () -> Unit
) {
    val missing = skin.price - coins
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.widthIn(max = dimensionResource(R.dimen.menu_card_width)),
            shape = MaterialTheme.shapes.large,
            border = outline()
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.spacing_large)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    dimensionResource(R.dimen.spacing_medium)
                )
            ) {
                ChickenPortrait(skin)
                Text(
                    text = if (missing > 0) {
                        pluralStringResource(R.plurals.coins_missing, missing, missing)
                    } else {
                        stringResource(R.string.unlock_question, skin.price)
                    },
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium
                )
                if (missing > 0) {
                    GameButton(
                        text = stringResource(R.string.ok),
                        icon = R.drawable.ic_check,
                        onClick = onDismiss,
                        primary = true
                    )
                } else {
                    GameButton(
                        text = stringResource(R.string.unlock),
                        icon = R.drawable.ic_check,
                        onClick = onUnlock,
                        primary = true
                    )
                    GameButton(
                        text = stringResource(R.string.cancel),
                        icon = R.drawable.ic_close,
                        onClick = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun outline() =
    BorderStroke(dimensionResource(R.dimen.outline_width), MaterialTheme.colorScheme.outline)

private const val LOCKED_ALPHA = 0.5f

@Preview
@Composable
private fun CustomizeScreenPreview() {
    CrossyChickenTheme(darkTheme = false) {
        CustomizeScreen(
            selected = ChickenSkin.COCOA,
            owned = setOf(ChickenSkin.CLASSIC, ChickenSkin.COCOA),
            coins = 128,
            onSelect = {},
            onBuy = {},
            onDone = {}
        )
    }
}

@Preview
@Composable
private fun CustomizeScreenDarkPreview() {
    CrossyChickenTheme(darkTheme = true) {
        CustomizeScreen(
            selected = ChickenSkin.GOLDEN,
            owned = ChickenSkin.entries.toSet(),
            coins = 5,
            onSelect = {},
            onBuy = {},
            onDone = {}
        )
    }
}

@Preview
@Composable
private fun UnlockDialogPreview() {
    CrossyChickenTheme(darkTheme = false) {
        UnlockDialog(ChickenSkin.GOLDEN, coins = 400, onUnlock = {}, onDismiss = {})
    }
}
