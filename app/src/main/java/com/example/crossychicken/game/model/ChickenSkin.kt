package com.example.crossychicken.game.model

/** The chickens the player can choose from. The id is saved, so never change it. */
enum class ChickenSkin(val id: String) {
    CLASSIC("classic"),
    COCOA("cocoa"),
    MIDNIGHT("midnight"),
    BLOSSOM("blossom"),
    GOLDEN("golden");

    companion object {
        /** Falls back to the classic chicken if nothing, or something unknown, was saved. */
        fun fromId(id: String?): ChickenSkin = entries.find { it.id == id } ?: CLASSIC
    }
}
