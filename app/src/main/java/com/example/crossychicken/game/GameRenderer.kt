package com.example.crossychicken.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.ExpressPhase
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.game.model.Lane
import com.example.crossychicken.game.model.LaneType
import com.example.crossychicken.game.model.LogType
import kotlin.math.roundToInt

/** Draws the game world in layers: ground, road markings and river banks, then everything on it. */
class GameRenderer(context: Context, private val engine: GameEngine) {
    private val sprites = GameSprites(context)
    private val linePaint = Paint()
    private val featherPaint = Paint()
    private val sinkingBounds = RectF()

    @Volatile var skin = ChickenSkin.CLASSIC

    @Volatile var map = GameMap.MEADOW
    private var width = 0
    private var height = 0
    private var cell = 0f

    fun draw(canvas: Canvas, width: Int, height: Int) {
        this.width = width
        this.height = height
        cell = width / engine.cols.toFloat()
        val map = map // the same one for the whole frame
        canvas.drawColor(map.art.groundColor)
        if (cell <= 0f) return
        sprites.prepare(cell, engine.cols, map)

        val first = engine.cameraRow.toInt() - 1
        val rows = first..first + (height / cell).toInt() + 3
        for (row in rows) engine.lanes[row]?.let { drawGround(canvas, it) }
        for (row in rows) {
            val lower = engine.lanes[row] ?: continue
            engine.lanes[row + 1]?.let { upper -> drawBorder(canvas, lower, upper) }
        }
        for (row in rows) engine.lanes[row]?.let { drawObjects(canvas, it) }
        val chickenTop = rowTop(engine.playerRow)
        when (engine.deathCause) {
            null -> drawSprite(
                canvas,
                sprites.chicken(skin, engine.facing),
                engine.playerX,
                chickenTop
            )

            // a chicken that fell behind is below the screen, so its feathers show at the edge
            DeathCause.HIT -> drawFeathers(
                canvas,
                centerY = chickenTop.coerceAtMost(height - cell.roundToInt()) + cell / 2f
            )

            DeathCause.DROWNED -> drawSplash(canvas, centerY = chickenTop + cell / 2f)
        }
        for (row in rows) engine.lanes[row]?.let { drawWarning(canvas, it) }
    }

    /** A blinking bubble on the side where the express car is about to appear. */
    private fun drawWarning(canvas: Canvas, lane: Lane) {
        val express = lane.express ?: return
        if (express.phase != ExpressPhase.WARNING ||
            express.timer % BLINK_SECONDS < BLINK_OFF
        ) {
            return
        }
        val fromLeft = lane.speed > 0
        val column = if (fromLeft) 0 else engine.cols - 1
        drawSprite(canvas, sprites.warning(fromLeft), column.toFloat(), rowTop(lane.row))
    }

    /** The chicken bursts into feathers in its own color. */
    private fun drawFeathers(canvas: Canvas, centerY: Float) {
        val frame = (deathProgress() * sprites.feathers.size).toInt()
        val bitmap = sprites.feathers.getOrNull(frame) ?: return // all gone
        featherPaint.colorFilter = LightingColorFilter(skin.featherColor, 0)
        drawCentered(canvas, bitmap, centerY, featherPaint)
    }

    /** The chicken gets smaller as it sinks, then the splash spreads out. */
    private fun drawSplash(canvas: Canvas, centerY: Float) {
        val steps = sprites.splash.size + 1
        val step = (deathProgress() * steps).toInt()
        SINKING_SIZES.getOrNull(step)?.let { size ->
            val half = cell * size / 2f
            val centerX = chickenCenterX()
            sinkingBounds.set(centerX - half, centerY - half, centerX + half, centerY + half)
            canvas.drawBitmap(sprites.chicken(skin, engine.facing), null, sinkingBounds, null)
        }
        sprites.splash.getOrNull(step - 1)?.let { drawCentered(canvas, it, centerY, null) }
    }

    /** From 0 at the moment the chicken dies to 1 when it has disappeared. */
    private fun deathProgress() = engine.deadTimer / DEATH_ANIMATION_SECONDS

    private fun chickenCenterX() = (engine.playerX + 0.5f) * cell

    private fun drawCentered(canvas: Canvas, bitmap: Bitmap, centerY: Float, paint: Paint?) {
        val left = (chickenCenterX() - bitmap.width / 2f).roundToInt()
        val top = (centerY - bitmap.height / 2f).roundToInt()
        canvas.drawBitmap(bitmap, left.toFloat(), top.toFloat(), paint)
    }

    private fun drawGround(canvas: Canvas, lane: Lane) {
        val top = rowTop(lane.row).toFloat()
        when (lane.type) {
            LaneType.GROUND -> canvas.drawBitmap(sprites.groundRow(lane.row), 0f, top, null)

            LaneType.ROAD, LaneType.EXPRESS ->
                canvas.drawBitmap(sprites.roadRow(lane.row), 0f, top, null)

            LaneType.RIVER -> {
                // the waves drift along with the logs
                val drift = (lane.logs.firstOrNull()?.x ?: 0f).mod(1f)
                val left = ((drift - 1f) * cell).roundToInt().toFloat()
                canvas.drawBitmap(sprites.waterRow, left, top, null)
            }
        }
    }

    /** What belongs on the line between a row and the one above it. */
    private fun drawBorder(canvas: Canvas, lower: Lane, upper: Lane) {
        val y = rowTop(lower.row)
        val lowerIsRoad = lower.type.isRoad()
        val upperIsRoad = upper.type.isRoad()
        when {
            lowerIsRoad && upperIsRoad -> {
                val sameWay = lower.speed * upper.speed > 0
                drawDashes(canvas, y, if (sameWay) LINE_WHITE else LINE_YELLOW)
            }

            lowerIsRoad -> drawEdgeLine(canvas, y + pixels(1))

            upperIsRoad -> drawEdgeLine(canvas, y - pixels(2))

            // the banks reach two pixels into the ground on both sides
            lower.type == LaneType.RIVER && upper.type == LaneType.GROUND ->
                canvas.drawBitmap(sprites.bankTop, 0f, (y - pixels(2)).toFloat(), null)

            lower.type == LaneType.GROUND && upper.type == LaneType.RIVER ->
                canvas.drawBitmap(sprites.bankBottom, 0f, (y - pixels(3)).toFloat(), null)
        }
    }

    private fun LaneType.isRoad() = this == LaneType.ROAD || this == LaneType.EXPRESS

    private fun drawEdgeLine(canvas: Canvas, top: Int) {
        linePaint.color = LINE_WHITE
        canvas.drawRect(0f, top.toFloat(), width.toFloat(), (top + pixels(1)).toFloat(), linePaint)
    }

    private fun drawDashes(canvas: Canvas, y: Int, color: Int) {
        linePaint.color = color
        for (column in 0 until engine.cols) {
            val left = (column * cell).roundToInt() + pixels(4)
            canvas.drawRect(
                left.toFloat(),
                (y - pixels(1)).toFloat(),
                (left + pixels(8)).toFloat(),
                (y + pixels(1)).toFloat(),
                linePaint
            )
        }
    }

    private fun drawObjects(canvas: Canvas, lane: Lane) {
        val top = rowTop(lane.row)
        val middle = top + (cell * (1f - SPRITE_HEIGHT) / 2f).roundToInt()
        when (lane.type) {
            LaneType.GROUND -> {
                for (column in lane.obstacles) {
                    drawSprite(canvas, sprites.obstacle(lane.row, column), column.toFloat(), top)
                }
                val coin = sprites.coin(SystemClock.uptimeMillis())
                for (column in lane.coins) drawSprite(canvas, coin, column.toFloat(), top)
            }

            LaneType.ROAD, LaneType.EXPRESS -> for (car in lane.vehicles) {
                drawSprite(canvas, sprites.vehicle(car.type, lane.speed < 0), car.x, middle)
            }

            LaneType.RIVER -> for (log in lane.logs) {
                drawSprite(canvas, sprites.log(log.type, log.length), log.x, middle)
                val floating = sprites.floating
                if (floating != null && log.type == LogType.BARK) {
                    // in the gap after the log, and out of sight when it starts over
                    val x = (log.x + log.length + FLOATING_GAP + 1f).mod(lane.loop) - 1f
                    drawSprite(canvas, floating, x, top)
                }
            }
        }
    }

    /** Whole screen pixels only: anything in between would smear the pixel art. */
    private fun drawSprite(canvas: Canvas, bitmap: Bitmap, x: Float, top: Int) {
        canvas.drawBitmap(bitmap, (x * cell).roundToInt().toFloat(), top.toFloat(), null)
    }

    private fun rowTop(row: Int) = (height - (row - engine.cameraRow + 1) * cell).roundToInt()

    /** The size of a number of art pixels on the screen. */
    private fun pixels(count: Int) = (count * cell / PIXELS_PER_CELL).roundToInt().coerceAtLeast(1)

    private companion object {
        const val BLINK_SECONDS = 0.25f
        const val BLINK_OFF = 0.07f

        /** Between a log and what floats behind it, in cells; the narrowest gap is 1.3 cells. */
        const val FLOATING_GAP = 0.15f

        /** Size of the sinking chicken in the first steps of the splash, in cells. */
        val SINKING_SIZES = listOf(1f, 0.8f, 0.55f)
        val LINE_WHITE = Color.parseColor("#F0E8DC")
        val LINE_YELLOW = Color.parseColor("#FFDE82")
    }
}
