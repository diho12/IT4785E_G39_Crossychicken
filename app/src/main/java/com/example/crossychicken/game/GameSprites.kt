package com.example.crossychicken.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import androidx.annotation.DrawableRes
import com.example.crossychicken.R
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
    }

/** Logs are two or three cells long; each length has its own picture, so pixels stay square. */
@DrawableRes
fun LogType.drawableRes(length: Float): Int = when (this) {
    LogType.BARK -> if (length > 2f) R.drawable.log_bark_long else R.drawable.log_bark_short
    LogType.MOSSY -> if (length > 2f) R.drawable.log_mossy_long else R.drawable.log_mossy_short
}

/** Plain grass comes up more often than flowers. */
val GRASS_TILES = listOf(
    R.drawable.grass_1,
    R.drawable.grass_2,
    R.drawable.grass_1,
    R.drawable.grass_2,
    R.drawable.grass_1,
    R.drawable.grass_4,
    R.drawable.grass_2,
    R.drawable.grass_3,
    R.drawable.grass_5,
    R.drawable.grass_6
)

/** Loads the pixel art and enlarges it once per cell size, with hard pixel edges. */
class GameSprites(private val context: Context) {
    private var preparedCell = 0f
    private var preparedColumns = 0

    private lateinit var vehiclesRight: Map<VehicleType, Bitmap>
    private lateinit var vehiclesLeft: Map<VehicleType, Bitmap>
    private lateinit var shortLogs: Map<LogType, Bitmap>
    private lateinit var longLogs: Map<LogType, Bitmap>
    private lateinit var chickens: Map<Direction, Bitmap>
    private lateinit var oakTree: Bitmap
    private lateinit var appleTree: Bitmap
    private lateinit var grassRows: List<Bitmap>
    private lateinit var roadRows: List<Bitmap>

    /** One cell wider than the screen, so it can slide sideways. */
    lateinit var waterRow: Bitmap
        private set

    /** Blades that hang over the row above or below a strip of grass. */
    lateinit var grassEdgeUp: Bitmap
        private set
    lateinit var grassEdgeDown: Bitmap
        private set

    /** Cheap to call every frame: only does work when the cell size changes. */
    fun prepare(cell: Float, columns: Int) {
        if (cell <= 0f || (cell == preparedCell && columns == preparedColumns)) return
        preparedCell = cell
        preparedColumns = columns

        vehiclesRight = VehicleType.entries.associateWith { enlarge(load(it.drawableRes)) }
        vehiclesLeft = vehiclesRight.mapValues { (_, bitmap) ->
            bitmap.transformed { preScale(-1f, 1f) }
        }
        shortLogs = LogType.entries.associateWith { enlarge(load(it.drawableRes(2f))) }
        longLogs = LogType.entries.associateWith { enlarge(load(it.drawableRes(3f))) }
        val chicken = enlarge(load(R.drawable.chicken_top))
        chickens = Direction.entries.associateWith { direction ->
            chicken.transformed { preRotate(direction.degrees) }
        }
        oakTree = enlarge(load(R.drawable.tree_oak))
        appleTree = enlarge(load(R.drawable.tree_apple))

        val grass = GRASS_TILES.map(::load)
        grassRows = List(GRASS_ROWS) { row ->
            val random = Random(row)
            tileRow(columns) { grass.random(random) }
        }
        val road = load(R.drawable.road_1)
        val crackedRoad = load(R.drawable.road_2)
        roadRows = List(ROAD_ROWS) { row ->
            tileRow(columns) { column -> if (column == row * 3 + 1) crackedRoad else road }
        }
        val water = load(R.drawable.water)
        waterRow = tileRow(columns + 1) { water }
        val edgeUp = load(R.drawable.grass_edge_up)
        val edgeDown = load(R.drawable.grass_edge_down)
        grassEdgeUp = tileRow(columns, opaque = false) { edgeUp }
        grassEdgeDown = tileRow(columns, opaque = false) { edgeDown }
    }

    fun vehicle(type: VehicleType, faceLeft: Boolean): Bitmap =
        (if (faceLeft) vehiclesLeft else vehiclesRight).getValue(type)

    fun log(type: LogType, length: Float): Bitmap =
        (if (length > 2f) longLogs else shortLogs).getValue(type)

    fun chicken(facing: Direction): Bitmap = chickens.getValue(facing)

    /** Every third tree has apples. */
    fun tree(row: Int, column: Int): Bitmap =
        if ((row * 7 + column * 5).mod(3) == 0) appleTree else oakTree

    fun grassRow(row: Int): Bitmap = grassRows[row.mod(GRASS_ROWS)]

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
        const val GRASS_ROWS = 7
        const val ROAD_ROWS = 3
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
