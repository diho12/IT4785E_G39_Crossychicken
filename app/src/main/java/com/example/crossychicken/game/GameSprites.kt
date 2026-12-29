package com.example.crossychicken.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Rect
import androidx.annotation.DrawableRes
import com.example.crossychicken.R
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.game.model.LogType
import com.example.crossychicken.game.model.VehicleType
import kotlin.math.ceil
import kotlin.math.roundToInt
import kotlin.random.Random

/** All pixel art is drawn on a grid of 16 pixels per cell. */
const val PIXELS_PER_CELL = 16

/** Height of vehicles and logs, as a part of the row height. */
const val SPRITE_HEIGHT = 0.75f

/** Top-down pictures; vehicles face right. */
@get:DrawableRes
val VehicleType.drawableRes: Int
    get() = when (this) {
        VehicleType.RED_CAR -> R.drawable.vehicle_car_red
        VehicleType.BLUE_CAR -> R.drawable.vehicle_car_blue
        VehicleType.SUV -> R.drawable.vehicle_suv
        VehicleType.TRUCK -> R.drawable.vehicle_truck
        VehicleType.TANKER -> R.drawable.vehicle_tanker
        VehicleType.MUSCLE_CAR -> R.drawable.vehicle_muscle_car
    }

/** Logs are two or three cells long; each length has its own picture, so pixels stay square. */
@DrawableRes
fun LogType.drawableRes(length: Float): Int = when (this) {
    LogType.BARK -> if (length > 2f) R.drawable.log_bark_long else R.drawable.log_bark_short
    LogType.MOSSY -> if (length > 2f) R.drawable.log_mossy_long else R.drawable.log_mossy_short
}

@get:DrawableRes
val ChickenSkin.topDrawableRes: Int
    get() = when (this) {
        ChickenSkin.CLASSIC -> R.drawable.chicken_top_classic
        ChickenSkin.COCOA -> R.drawable.chicken_top_cocoa
        ChickenSkin.MIDNIGHT -> R.drawable.chicken_top_midnight
        ChickenSkin.BLOSSOM -> R.drawable.chicken_top_blossom
        ChickenSkin.GOLDEN -> R.drawable.chicken_top_golden
    }

/** Feathers are drawn in white and multiplied with this color. */
val ChickenSkin.featherColor: Int
    get() = when (this) {
        ChickenSkin.CLASSIC -> Color.WHITE
        ChickenSkin.COCOA -> Color.parseColor("#C98A5A")
        ChickenSkin.MIDNIGHT -> Color.parseColor("#77778F")
        ChickenSkin.BLOSSOM -> Color.parseColor("#F9BFCB")
        ChickenSkin.GOLDEN -> Color.parseColor("#FFCD46")
    }

/** Loads the pixel art and enlarges it once per cell size and map, with hard pixel edges. */
class GameSprites(private val context: Context) {
    private var preparedCell = 0f
    private var preparedColumns = 0
    private var preparedMap: GameMap? = null

    private lateinit var vehiclesRight: Map<VehicleType, Bitmap>
    private lateinit var vehiclesLeft: Map<VehicleType, Bitmap>
    private lateinit var shortLogs: Map<LogType, Bitmap>
    private lateinit var longLogs: Map<LogType, Bitmap>
    private lateinit var chickens: Map<ChickenSkin, Map<Direction, Bitmap>>
    private lateinit var coins: List<Bitmap>
    private lateinit var obstacle: Bitmap
    private lateinit var rareObstacle: Bitmap

    /** The frames of the death animations; one and a half cells wide and high. */
    lateinit var feathers: List<Bitmap>
        private set
    lateinit var splash: List<Bitmap>
        private set
    private lateinit var groundRows: List<Bitmap>
    private lateinit var roadRows: List<Bitmap>

    private lateinit var warningLeft: Bitmap
    private lateinit var warningRight: Bitmap

    /** One cell wider than the screen, so it can slide sideways. */
    lateinit var waterRow: Bitmap
        private set

    /** Earth and foam where the ground meets the water at the top and bottom of a river. */
    lateinit var bankTop: Bitmap
        private set
    lateinit var bankBottom: Bitmap
        private set

    /** Cheap to call every frame: only does work when the cell size or the map changes. */
    fun prepare(cell: Float, columns: Int, map: GameMap) {
        if (cell <= 0f) return
        val resized = cell != preparedCell || columns != preparedColumns
        if (!resized && map == preparedMap) return
        preparedCell = cell
        preparedColumns = columns
        preparedMap = map
        if (resized) prepareObjects(columns)
        prepareMap(map.art, columns)
    }

    /** Everything that is the same on every map. */
    private fun prepareObjects(columns: Int) {
        vehiclesRight = VehicleType.entries.associateWith { enlarge(load(it.drawableRes)) }
        vehiclesLeft = vehiclesRight.mapValues { (_, bitmap) ->
            bitmap.transformed { preScale(-1f, 1f) }
        }
        shortLogs = LogType.entries.associateWith { enlarge(load(it.drawableRes(2f))) }
        longLogs = LogType.entries.associateWith { enlarge(load(it.drawableRes(3f))) }
        chickens = ChickenSkin.entries.associateWith { skin ->
            val chicken = enlarge(load(skin.topDrawableRes))
            Direction.entries.associateWith { direction ->
                chicken.transformed { preRotate(direction.degrees) }
            }
        }
        coins = COIN_FRAMES.map { enlarge(load(it)) }
        feathers = FEATHER_FRAMES.map { enlarge(load(it)) }
        splash = SPLASH_FRAMES.map { enlarge(load(it)) }
        val road = load(R.drawable.road_1)
        val crackedRoad = load(R.drawable.road_2)
        roadRows = List(ROAD_ROWS) { row ->
            tileRow(columns) { column -> if (column == row * 3 + 1) crackedRoad else road }
        }
        warningLeft = enlarge(load(R.drawable.warning))
        warningRight = warningLeft.transformed { preScale(-1f, 1f) }
    }

    private fun prepareMap(art: MapArt, columns: Int) {
        obstacle = enlarge(load(art.obstacle))
        rareObstacle = enlarge(load(art.rareObstacle))
        val ground = art.groundTiles.map(::load)
        groundRows = List(GROUND_ROWS) { row ->
            val random = Random(row)
            tileRow(columns) { ground.random(random) }
        }
        val water = load(art.water)
        waterRow = tileRow(columns + 1) { water }
        val top = load(art.bankTop)
        val bottom = load(art.bankBottom)
        bankTop = tileRow(columns) { top }
        bankBottom = tileRow(columns) { bottom }
    }

    fun vehicle(type: VehicleType, faceLeft: Boolean): Bitmap =
        (if (faceLeft) vehiclesLeft else vehiclesRight).getValue(type)

    /** A bubble that points to the left or right side of the screen. */
    fun warning(left: Boolean): Bitmap = if (left) warningLeft else warningRight

    fun log(type: LogType, length: Float): Bitmap =
        (if (length > 2f) longLogs else shortLogs).getValue(type)

    fun chicken(skin: ChickenSkin, facing: Direction): Bitmap =
        chickens.getValue(skin).getValue(facing)

    /** The spinning coin at this moment. */
    fun coin(timeMs: Long): Bitmap = coins[(timeMs / COIN_FRAME_MS).mod(coins.size)]

    /** For example a tree or a cactus; every third one is of the rarer kind. */
    fun obstacle(row: Int, column: Int): Bitmap =
        if ((row * 7 + column * 5).mod(3) == 0) rareObstacle else obstacle

    fun groundRow(row: Int): Bitmap = groundRows[row.mod(GROUND_ROWS)]

    fun roadRow(row: Int): Bitmap = roadRows[row.mod(ROAD_ROWS)]

    private fun load(@DrawableRes id: Int): Bitmap {
        val options = BitmapFactory.Options().apply { inScaled = false }
        return checkNotNull(BitmapFactory.decodeResource(context.resources, id, options))
    }

    private fun enlarge(bitmap: Bitmap): Bitmap = Bitmap.createScaledBitmap(
        bitmap,
        toScreen(bitmap.width).coerceAtLeast(1),
        toScreen(bitmap.height).coerceAtLeast(1),
        false
    )

    /** Rows are rounded up in height, so there is never a gap between two of them. */
    private fun tileRow(columns: Int, opaque: Boolean = true, tile: (Int) -> Bitmap): Bitmap {
        val tiles = List(columns, tile)
        val height = ceil(tiles.first().height * preparedCell / PIXELS_PER_CELL).toInt()
        val row = Bitmap.createBitmap(
            toScreen(columns * PIXELS_PER_CELL).coerceAtLeast(1),
            height.coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(row)
        tiles.forEachIndexed { column, bitmap ->
            val left = toScreen(column * PIXELS_PER_CELL)
            val right = toScreen((column + 1) * PIXELS_PER_CELL)
            canvas.drawBitmap(bitmap, null, Rect(left, 0, right, height), null)
        }
        row.setHasAlpha(!opaque) // opaque rows are faster to draw
        return row
    }

    private fun toScreen(pixels: Int) = (pixels * preparedCell / PIXELS_PER_CELL).roundToInt()

    private fun Bitmap.transformed(change: Matrix.() -> Unit): Bitmap =
        Bitmap.createBitmap(this, 0, 0, width, height, Matrix().apply(change), false)

    private companion object {
        const val GROUND_ROWS = 7
        const val ROAD_ROWS = 3
        const val COIN_FRAME_MS = 140L
        val FEATHER_FRAMES =
            listOf(R.drawable.puff_1, R.drawable.puff_2, R.drawable.puff_3, R.drawable.puff_4)
        val SPLASH_FRAMES = listOf(
            R.drawable.splash_1,
            R.drawable.splash_2,
            R.drawable.splash_3,
            R.drawable.splash_4
        )
        val COIN_FRAMES = listOf(
            R.drawable.coin_1,
            R.drawable.coin_1,
            R.drawable.coin_2,
            R.drawable.coin_3,
            R.drawable.coin_2
        )
    }
}

/** Clockwise turn for a picture that looks up. */
private val Direction.degrees: Float
    get() = when (this) {
        Direction.UP -> 0f
        Direction.RIGHT -> 90f
        Direction.DOWN -> 180f
        Direction.LEFT -> 270f
    }
