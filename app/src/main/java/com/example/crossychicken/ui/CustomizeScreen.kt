package com.example.crossychicken.ui

import androidx.annotation.StringRes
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import com.example.crossychicken.R
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.ui.components.ChickenPortrait
import com.example.crossychicken.ui.components.GameButton
import com.example.crossychicken.ui.components.MapPreview
import com.example.crossychicken.ui.components.MenuCard
import com.example.crossychicken.ui.components.OneLineText
import com.example.crossychicken.ui.components.ScoreBadge
import com.example.crossychicken.ui.components.groundTiles
import com.example.crossychicken.ui.components.menuOutline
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

@get:StringRes
private val GameMap.nameRes: Int
    get() = when (this) {
        GameMap.MEADOW -> R.string.map_meadow
        GameMap.DESERT -> R.string.map_desert
        GameMap.SNOW -> R.string.map_snow
    }

private enum class CustomizeTab(@StringRes val title: Int) {
    CHICKEN(R.string.tab_chicken),
    MAP(R.string.tab_map)
}

/** Choose or unlock the chicken to play with, and choose the map to play on. */
@Composable
fun CustomizeScreen(
    selected: ChickenSkin,
    owned: Set<ChickenSkin>,
    coins: Int,
    map: GameMap,
    onSelect: (ChickenSkin) -> Unit,
    onBuy: (ChickenSkin) -> Unit,
    onSelectMap: (GameMap) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = dimensionResource(R.dimen.spacing_medium)
    var tab by rememberSaveable { mutableStateOf(CustomizeTab.CHICKEN) }
    var skinToUnlock by rememberSaveable { mutableStateOf<ChickenSkin?>(null) }

    Box(modifier.fillMaxSize().groundTiles(map), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(spacing)
                .widthIn(max = dimensionResource(R.dimen.customize_width)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing)
        ) {
            Header(tab, onSelectTab = { tab = it }, coins = coins)
            // always the same height, so the tabs stay in place when switching
            val listModifier = Modifier.weight(1f)
            when (tab) {
                CustomizeTab.CHICKEN -> ChickenGrid(
                    selected = selected,
                    owned = owned,
                    onSelect = onSelect,
                    onUnlock = { skinToUnlock = it },
                    modifier = listModifier
                )

                CustomizeTab.MAP -> MapList(map, onSelectMap, listModifier)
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
private fun Header(
    selectedTab: CustomizeTab,
    onSelectTab: (CustomizeTab) -> Unit,
    coins: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
    ) {
        Row(
            modifier = Modifier.weight(1f).fillMaxHeight().selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            CustomizeTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                MenuCard(
                    selected = selected,
                    action = Modifier.selectable(selected, role = Role.Tab) { onSelectTab(tab) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        OneLineText(
                            text = stringResource(tab.title),
                            modifier = Modifier.padding(dimensionResource(R.dimen.spacing_small)),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
        ScoreBadge(
            text = coins.toString(),
            picture = R.drawable.coin_1,
            contentDescription = stringResource(R.string.coins)
        )
    }
}

/** Two chickens next to each other; the golden one gets its own row. */
@Composable
private fun ChickenGrid(
    selected: ChickenSkin,
    owned: Set<ChickenSkin>,
    onSelect: (ChickenSkin) -> Unit,
    onUnlock: (ChickenSkin) -> Unit,
    modifier: Modifier = Modifier
) {
    val spacing = dimensionResource(R.dimen.spacing_medium)
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier.selectableGroup(),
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
                onClick = { if (isOwned) onSelect(skin) else onUnlock(skin) }
            )
        }
    }
}

@Composable
private fun MapList(selected: GameMap, onSelect: (GameMap) -> Unit, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
    ) {
        items(GameMap.entries, key = { it.id }) { map ->
            MapCard(map, selected = map == selected, onClick = { onSelect(map) })
        }
    }
}

@Composable
private fun MapCard(
    map: GameMap,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    MenuCard(
        selected = selected,
        action = Modifier.selectable(selected, role = Role.RadioButton, onClick = onClick),
        modifier = modifier
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.spacing_medium))) {
            MapPreview(map, Modifier.fillMaxWidth())
            Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
            Row(
                modifier = Modifier.heightIn(min = dimensionResource(R.dimen.button_icon_size)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OneLineText(
                    text = stringResource(map.nameRes),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium
                )
                if (selected) {
                    Icon(
                        painter = pixelPainterResource(R.drawable.ic_check),
                        contentDescription = null, // being selected is already read out
                        modifier = Modifier.size(dimensionResource(R.dimen.button_icon_size))
                    )
                }
            }
        }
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
    val action = if (owned) {
        Modifier.selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
    } else {
        Modifier.clickable(
            role = Role.Button,
            onClickLabel = stringResource(R.string.unlock),
            onClick = onClick
        )
    }
    MenuCard(selected = selected, action = action, modifier = modifier) {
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
                OneLineText(stringResource(skin.nameRes))
                Spacer(Modifier.height(dimensionResource(R.dimen.spacing_small)))
                Row(
                    modifier = Modifier.heightIn(min = dimensionResource(R.dimen.price_coin_size)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (owned) {
                        OneLineText(stringResource(R.string.owned))
                    } else {
                        Image(
                            painter = pixelPainterResource(R.drawable.coin_1),
                            contentDescription = stringResource(R.string.coins),
                            modifier = Modifier.size(dimensionResource(R.dimen.price_coin_size))
                        )
                        OneLineText(skin.price.toString())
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
            border = menuOutline()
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

private const val LOCKED_ALPHA = 0.5f

@Preview
@Composable
private fun CustomizeScreenPreview() {
    CrossyChickenTheme(darkTheme = false) {
        CustomizeScreen(
            selected = ChickenSkin.COCOA,
            owned = setOf(ChickenSkin.CLASSIC, ChickenSkin.COCOA),
            coins = 128,
            map = GameMap.MEADOW,
            onSelect = {},
            onBuy = {},
            onSelectMap = {},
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
            map = GameMap.DESERT,
            onSelect = {},
            onBuy = {},
            onSelectMap = {},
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

@Preview
@Composable
private fun MapListPreview() {
    CrossyChickenTheme(darkTheme = false) {
        MapList(selected = GameMap.DESERT, onSelect = {})
    }
}
