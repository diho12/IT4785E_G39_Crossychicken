package com.example.crossychicken.game.model

/** The chickens the player can choose from. The id is saved, so never change it; the
 * price is in coins. */
enum class ChickenSkin(val id: String, val price: Int) {
    CLASSIC("classic", price = 0),
    COCOA("cocoa", price = 50),
    MIDNIGHT("midnight", price = 75),
    BLOSSOM("blossom", price = 100),
    GOLDEN("golden", price = 400);

    companion object {
        /** Falls back to the classic chicken if nothing, or something unknown, was saved. */
        fun fromId(id: String?): ChickenSkin = entries.find { it.id == id } ?: CLASSIC
    }
}
