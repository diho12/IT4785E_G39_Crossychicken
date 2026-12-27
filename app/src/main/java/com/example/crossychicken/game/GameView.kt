package com.example.crossychicken.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.graphics.withRotation
import androidx.core.graphics.withScale
import com.example.crossychicken.R
import com.example.crossychicken.data.SoundManager
import com.example.crossychicken.game.model.LaneType
import kotlin.math.abs

class GameView(context: Context, private val engine: GameEngine = GameEngine()) :
    SurfaceView(context),
    SurfaceHolder.Callback,
    Runnable {

    private var thread: Thread? = null

    @Volatile private var running = false

    @Volatile private var surfaceReady = false

    @Volatile private var drewPausedFrame = false

    @Volatile var isPaused = true

    @Volatile var bestScore = 0

    /** Called on the game thread with the final score when a run ends. */
    @Volatile var onGameOver: ((Int) -> Unit)? = null

    private val paint = Paint()
    private val sprites = GameSprites(context)
    private val spritePaint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val spriteBounds = RectF()
    private val textPaint = Paint().apply {
        isAntiAlias = true
        color = Color.WHITE
        typeface = Typeface.DEFAULT_BOLD
    }

    private val sounds = SoundManager(context)
    private var newRecord = false
    private var scoreSaved = false

    private var downX = 0f
    private var downY = 0f

    init {
        holder.addCallback(this)
        engine.onEvent = { event ->
            when (event) {
                GameEvent.HOP -> sounds.playHop()
                GameEvent.HIT -> sounds.playHit()
                GameEvent.SPLASH -> sounds.playSplash()
            }
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        surfaceReady = true
        drewPausedFrame = false
        resume()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        drewPausedFrame = false
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        surfaceReady = false
        pause()
    }

    fun resume() {
        if (running || !surfaceReady) return
        running = true
        drewPausedFrame = false
        thread = Thread(this, "GameThread").also { it.start() }
    }

    fun pause() {
        running = false
        val t = thread
        thread = null
        t?.interrupt()
        try {
            t?.join(500)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    fun move(dir: Direction) = engine.queueMove(dir)

    var soundOn: Boolean
        get() = sounds.enabled
        set(value) {
            sounds.enabled = value
        }

    fun release() {
        engine.onEvent = null // the engine can outlive this view
        sounds.release()
    }

    override fun run() {
        var last = System.nanoTime()
        while (running) {
            val frameStart = System.nanoTime()
            if (isPaused) {
                if (!drewPausedFrame && surfaceReady && width > 0 && height > 0) {
                    renderFrame()
                    drewPausedFrame = true
                }
                last = System.nanoTime()
                try {
                    Thread.sleep(33)
                } catch (_: InterruptedException) {
                    // Interrupted by pause()
                }
                continue
            }

            drewPausedFrame = false
            val now = System.nanoTime()
            val dt = (now - last) / 1_000_000_000f
            last = now

            if (width > 0 && height > 0) {
                update(dt)
                renderFrame()
            }

            val elapsedMs = (System.nanoTime() - frameStart) / 1_000_000L
            val sleepMs = 16L - elapsedMs
            if (sleepMs > 0) {
                try {
                    Thread.sleep(sleepMs)
                } catch (_: InterruptedException) {
                    // Interrupted by pause()
                }
            }
        }
    }

    private fun renderFrame() {
        if (!surfaceReady || !holder.surface.isValid) return
        val canvas = try {
            holder.lockCanvas()
        } catch (_: IllegalStateException) {
            null
        } ?: return
        try {
            drawScene(canvas)
        } finally {
            try {
                holder.unlockCanvasAndPost(canvas)
            } catch (_: IllegalStateException) {
                // Surface was released concurrently
            }
        }
    }

    fun startNewGame() {
        engine.requestReset()
        drewPausedFrame = false
        isPaused = false
    }

    private fun cellSize() = width / engine.cols.toFloat()

    private fun update(dt: Float) {
        if (isPaused) return
        val visibleRows = (height / cellSize()).toInt() + 2
        engine.update(dt, visibleRows)

        if (!engine.alive && !scoreSaved) {
            newRecord = engine.bestRow > bestScore
            onGameOver?.invoke(engine.bestRow)
            scoreSaved = true
        } else if (engine.alive) {
            scoreSaved = false
            newRecord = false
        }
    }

    internal fun drawScene(canvas: Canvas) {
        canvas.drawColor(COLOR_GRASS_LIGHT)
        val cell = cellSize()
        sprites.prepare(cell)
        val visibleRows = (height / cell).toInt() + 2
        val first = engine.cameraRow.toInt() - 1

        // lanes
        for (r in first..first + visibleRows + 1) {
            val lane = engine.lanes[r] ?: continue
            val y = height - (r - engine.cameraRow + 1) * cell

            when (lane.type) {
                LaneType.GRASS -> {
                    for (c in 0 until engine.cols) {
                        paint.color = if ((r + c) % 2 == 0) COLOR_GRASS_LIGHT else COLOR_GRASS_DARK
                        canvas.drawRect(c * cell, y, (c + 1) * cell, y + cell, paint)
                    }
                    for (c in lane.obstacles) {
                        paint.color = COLOR_TRUNK // trunk
                        canvas.drawRect(
                            c * cell + cell * 0.42f,
                            y + cell * 0.55f,
                            c * cell + cell * 0.58f,
                            y + cell * 0.95f,
                            paint
                        )
                        paint.color = COLOR_FOLIAGE // foliage
                        canvas.drawCircle(
                            c * cell + cell * 0.5f,
                            y + cell * 0.42f,
                            cell * 0.36f,
                            paint
                        )
                    }
                }

                LaneType.ROAD -> {
                    paint.color = COLOR_ROAD
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                    for (car in lane.cars) {
                        val bitmap = sprites.vehicle(car.type)
                        drawSprite(canvas, bitmap, car.x, car.length, y, faceLeft = lane.speed < 0)
                    }
                }

                LaneType.RIVER -> {
                    paint.color = COLOR_RIVER
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                    for (log in lane.logs) {
                        drawSprite(canvas, sprites.log(log.type), log.x, log.length, y)
                    }
                }
            }
        }

        drawChicken(canvas)

        // score
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = cell * 0.6f
        canvas.drawText(
            resources.getString(
                R.string.hud_score,
                engine.bestRow,
                maxOf(bestScore, engine.bestRow)
            ),
            24f,
            cell * 0.8f,
            textPaint
        )

        // game over overlay
        if (!engine.alive) {
            canvas.drawColor(COLOR_GAME_OVER_DIM)
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = cell * 1.0f
            canvas.drawText(
                resources.getString(R.string.game_over),
                width / 2f,
                height * 0.40f,
                textPaint
            )
            textPaint.textSize = cell * 0.55f
            canvas.drawText(
                resources.getString(R.string.final_score, engine.bestRow),
                width / 2f,
                height * 0.48f,
                textPaint
            )
            canvas.drawText(
                if (newRecord) {
                    resources.getString(R.string.new_best)
                } else {
                    resources.getString(R.string.best_score, bestScore)
                },
                width / 2f,
                height * 0.54f,
                textPaint
            )
            canvas.drawText(
                resources.getString(R.string.tap_to_restart),
                width / 2f,
                height * 0.62f,
                textPaint
            )
        }
    }

    private fun drawChicken(canvas: Canvas) {
        val cell = cellSize()
        val margin = cell * (1f - CHICKEN_SIZE) / 2f
        val left = engine.playerX * cell + margin
        val top = height - (engine.playerRow - engine.cameraRow + 1) * cell + margin
        val size = cell * CHICKEN_SIZE
        spriteBounds.set(left, top, left + size, top + size)
        canvas.withRotation(
            engine.facing.degrees,
            spriteBounds.centerX(),
            spriteBounds.centerY()
        ) {
            drawBitmap(sprites.chicken, null, spriteBounds, spritePaint)
        }
    }

    /** x and length in cells, rowTop in pixels. */
    private fun drawSprite(
        canvas: Canvas,
        bitmap: Bitmap,
        x: Float,
        length: Float,
        rowTop: Float,
        faceLeft: Boolean = false
    ) {
        val cell = cellSize()
        val top = rowTop + cell * (1f - SPRITE_HEIGHT) / 2f
        spriteBounds.set(x * cell, top, (x + length) * cell, top + cell * SPRITE_HEIGHT)
        canvas.withScale(if (faceLeft) -1f else 1f, 1f, spriteBounds.centerX(), 0f) {
            drawBitmap(bitmap, null, spriteBounds, spritePaint)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (isPaused) return true
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
            }

            MotionEvent.ACTION_UP -> {
                val dx = event.x - downX
                val dy = event.y - downY
                val threshold = 40f
                when {
                    abs(dx) < threshold && abs(dy) < threshold -> engine.queueMove(Direction.UP)

                    abs(dx) > abs(dy) -> engine.queueMove(
                        if (dx > 0) Direction.RIGHT else Direction.LEFT
                    )

                    else -> engine.queueMove(if (dy < 0) Direction.UP else Direction.DOWN)
                }
            }
        }
        return true
    }

    companion object {
        private val COLOR_GRASS_LIGHT = Color.parseColor("#7CCB5B")
        private val COLOR_GRASS_DARK = Color.parseColor("#6FBF4F")
        private val COLOR_TRUNK = Color.parseColor("#5D4037")
        private val COLOR_FOLIAGE = Color.parseColor("#1B5E20")
        private val COLOR_ROAD = Color.parseColor("#555555")
        private val COLOR_RIVER = Color.parseColor("#4DA6FF")
        private val COLOR_GAME_OVER_DIM = Color.argb(150, 0, 0, 0)
    }
}
