package com.example.crossychicken.game.model

/** Only changes how the game looks. The id is saved, so never change it. */
enum class GameMap(val id: String) {
    MEADOW("meadow"),
    DESERT("desert"),
    SNOW("snow");

    companion object {
        /** Falls back to the meadow if nothing, or something unknown, was saved. */
        fun fromId(id: String?): GameMap = entries.find { it.id == id } ?: MEADOW
    }
}
