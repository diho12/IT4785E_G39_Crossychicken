package com.example.crossychicken.game

import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.example.crossychicken.R
import com.example.crossychicken.game.model.LogType
import com.example.crossychicken.game.model.VehicleType
import kotlin.math.roundToInt

/** Height of vehicles and logs, as a part of the row height. */
const val SPRITE_HEIGHT = 0.72f

/** Width and height of the chicken, in cells. */
const val CHICKEN_SIZE = 0.9f

/** Top-down pictures; vehicles face right. */
@get:DrawableRes
val VehicleType.drawableRes: Int
    get() = when (this) {
        VehicleType.RED_CAR -> R.drawable.vehicle_car_red
        VehicleType.BLUE_CAR -> R.drawable.vehicle_car_blue
        VehicleType.SUV -> R.drawable.vehicle_suv
        VehicleType.TRUCK -> R.drawable.vehicle_truck
        VehicleType.TANKER -> R.drawable.vehicle_tanker
    }

@get:DrawableRes
val LogType.drawableRes: Int
    get() = when (this) {
        LogType.BARK -> R.drawable.log_bark
        LogType.MOSSY -> R.drawable.log_mossy
    }

/** Clockwise turn for a picture that looks up. */
val Direction.degrees: Float
    get() = when (this) {
        Direction.UP -> 0f
        Direction.RIGHT -> 90f
        Direction.DOWN -> 180f
        Direction.LEFT -> 270f
    }

/** Vector drawables are slow to draw every frame, so they are turned into bitmaps once. */
class GameSprites(private val context: Context) {
    private var preparedCell = 0f
    private var vehicles: Map<VehicleType, Bitmap> = emptyMap()
    private var logs: Map<LogType, Bitmap> = emptyMap()

    /** Looks up; only valid after [prepare]. */
    lateinit var chicken: Bitmap
        private set

    /** Cheap to call every frame: only does work when the cell size changes. */
    fun prepare(cell: Float) {
        if (cell == preparedCell || cell <= 0f) return
        vehicles = VehicleType.entries.associateWith { render(it.drawableRes, it.length, cell) }
        logs = LogType.entries.associateWith { render(it.drawableRes, LONGEST_LOG, cell) }
        chicken = render(R.drawable.chicken_top, CHICKEN_SIZE, cell, height = CHICKEN_SIZE)
        preparedCell = cell
    }

    fun vehicle(type: VehicleType): Bitmap = vehicles.getValue(type)

    fun log(type: LogType): Bitmap = logs.getValue(type)

    private fun render(
        @DrawableRes id: Int,
        length: Float,
        cell: Float,
        height: Float = SPRITE_HEIGHT
    ): Bitmap {
        val drawable = checkNotNull(ContextCompat.getDrawable(context, id))
        return drawable.toBitmap(
            width = (length * cell).roundToInt().coerceAtLeast(1),
            height = (height * cell).roundToInt().coerceAtLeast(1)
        )
    }

    private companion object {
        const val LONGEST_LOG = 3f
    }
}
