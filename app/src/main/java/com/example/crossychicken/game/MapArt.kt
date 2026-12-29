package com.example.crossychicken.game

import android.graphics.Color
import androidx.annotation.DrawableRes
import com.example.crossychicken.R
import com.example.crossychicken.game.model.GameMap

/** Everything that looks different from map to map. To add a map, add its art here. */
class MapArt(
    val groundColor: Int,
    /** Tiles that are listed more than once come up more often. */
    val groundTiles: List<Int>,
    @DrawableRes val water: Int,
    @DrawableRes val bankTop: Int,
    @DrawableRes val bankBottom: Int,
    @DrawableRes val obstacle: Int,
    @DrawableRes val rareObstacle: Int
)

val GameMap.art: MapArt
    get() = when (this) {
        GameMap.MEADOW -> meadow
        GameMap.DESERT -> desert
        GameMap.SNOW -> snow
    }

private val meadow = MapArt(
    groundColor = Color.parseColor("#74A333"),
    groundTiles = mostlyPlain(
        R.drawable.grass_1,
        R.drawable.grass_2,
        R.drawable.grass_3,
        R.drawable.grass_4,
        R.drawable.grass_5
    ),
    water = R.drawable.water,
    bankTop = R.drawable.bank_top,
    bankBottom = R.drawable.bank_bottom,
    obstacle = R.drawable.tree_oak,
    rareObstacle = R.drawable.tree_pine
)

private val desert = MapArt(
    groundColor = Color.parseColor("#F6C98A"),
    groundTiles = mostlyPlain(
        R.drawable.sand_1,
        R.drawable.sand_2,
        R.drawable.sand_3,
        R.drawable.sand_4,
        R.drawable.sand_5
    ),
    water = R.drawable.water,
    bankTop = R.drawable.bank_top_desert,
    bankBottom = R.drawable.bank_bottom_desert,
    obstacle = R.drawable.tree_cactus,
    rareObstacle = R.drawable.rock_desert
)

private val snow = MapArt(
    groundColor = Color.parseColor("#E3ECF5"),
    groundTiles = mostlyPlain(
        R.drawable.snow_1,
        R.drawable.snow_2,
        R.drawable.snow_3,
        R.drawable.snow_4,
        R.drawable.snow_5
    ),
    water = R.drawable.water_snow,
    bankTop = R.drawable.bank_top_snow,
    bankBottom = R.drawable.bank_bottom_snow,
    obstacle = R.drawable.tree_snowy,
    rareObstacle = R.drawable.pine_snowy
)

/** The first and the last tile are the calmest ones. */
private fun mostlyPlain(vararg tiles: Int): List<Int> =
    tiles.toList() + tiles.first() + tiles.first() + tiles.last()
