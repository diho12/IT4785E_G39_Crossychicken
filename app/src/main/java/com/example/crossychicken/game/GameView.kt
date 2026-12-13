package com.example.crossychicken.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.crossychicken.data.HighScoreStore
import com.example.crossychicken.data.SoundManager
import com.example.crossychicken.game.model.LaneType
import kotlin.math.abs

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var thread: Thread? = null
    @Volatile private var running = false
    @Volatile var gamePaused = true

    private val paint = Paint()
    private val textPaint = Paint().apply {
        isAntiAlias = true
        color = Color.WHITE
        typeface = Typeface.DEFAULT_BOLD
    }

    private val engine = GameEngine()
    private val store = HighScoreStore(context)
    private val sounds = SoundManager(context)
    private var best = store.best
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

    override fun surfaceCreated(holder: SurfaceHolder) = resume()
    override fun surfaceChanged(h: SurfaceHolder, f: Int, w: Int, hgt: Int) {}
    override fun surfaceDestroyed(holder: SurfaceHolder) = pause()

    fun resume() {
        if (running) return
        running = true
        thread = Thread(this).also { it.start() }
    }

    fun pause() {
        running = false
        thread?.join()
        thread = null
    }

    fun move(dir: Direction) = engine.queueMove(dir)

    var soundEnabled: Boolean
        get() = sounds.enabled
        set(value) { sounds.enabled = value }

    fun release() = sounds.release()

    override fun run() {
        if (gamePaused) Thread.sleep(33)
        var last = System.nanoTime()
        while (running) {
            val now = System.nanoTime()
            val dt = (now - last) / 1_000_000_000f
            last = now
            update(dt)
            val canvas = holder.lockCanvas() ?: continue
            try { draw(canvas) } finally { holder.unlockCanvasAndPost(canvas) }
        }
    }

    fun startNewGame() {
        engine.requestReset()
        gamePaused = false
    }

    fun highScore(): Int = store.best

    private fun cellSize() = width / engine.cols.toFloat()

    private fun update(dt: Float) {
        if (gamePaused) return
        val visibleRows = (height / cellSize()).toInt() + 2
        engine.update(dt, visibleRows)

        if (!engine.alive && !scoreSaved) {
            newRecord = store.submit(engine.bestRow)
            best = store.best
            scoreSaved = true
        } else if (engine.alive) {
            scoreSaved = false
            newRecord = false
        }
    }

    override fun draw(canvas: Canvas) {
        val cell = cellSize()
        val visibleRows = (height / cell).toInt() + 2
        val first = engine.cameraRow.toInt() - 1

        // lanes
        for (r in first..first + visibleRows + 1) {
            val lane = engine.lanes[r] ?: continue
            val y = height - (r - engine.cameraRow + 1) * cell

            when (lane.type) {
                LaneType.GRASS -> {
                    for (c in 0 until engine.cols) {
                        paint.color = if ((r + c) % 2 == 0) Color.parseColor("#7CCB5B")
                        else Color.parseColor("#6FBF4F")
                        canvas.drawRect(c * cell, y, (c + 1) * cell, y + cell, paint)
                    }
                    for (c in lane.obstacles) {
                        paint.color = Color.parseColor("#5D4037")                       // trunk
                        canvas.drawRect(
                            c * cell + cell * 0.42f, y + cell * 0.55f,
                            c * cell + cell * 0.58f, y + cell * 0.95f, paint
                        )
                        paint.color = Color.parseColor("#1B5E20")                       // foliage
                        canvas.drawCircle(c * cell + cell * 0.5f, y + cell * 0.42f, cell * 0.36f, paint)
                    }
                }
                LaneType.ROAD -> {
                    paint.color = Color.parseColor("#555555")
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                    paint.color = Color.parseColor("#D32F2F")
                    for (car in lane.cars) {
                        canvas.drawRect(
                            car.x * cell, y + cell * 0.15f,
                            (car.x + car.length) * cell, y + cell * 0.85f, paint
                        )
                    }
                }
                LaneType.RIVER -> {
                    paint.color = Color.parseColor("#4DA6FF")
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                    paint.color = Color.parseColor("#8D5524")
                    for (log in lane.logs) {
                        canvas.drawRect(
                            log.x * cell, y + cell * 0.15f,
                            (log.x + log.length) * cell, y + cell * 0.85f, paint
                        )
                    }
                }
            }
        }

        // chicken (placeholder rectangle)
        val py = height - (engine.playerRow - engine.cameraRow + 1) * cell
        paint.color = Color.WHITE
        canvas.drawRect(
            engine.playerX * cell + 8, py + 8,
            (engine.playerX + 1) * cell - 8, py + cell - 8, paint
        )

        // score
        textPaint.textAlign = Paint.Align.LEFT
        textPaint.textSize = cell * 0.6f
        canvas.drawText(
            "Score: ${engine.bestRow}   Best: ${maxOf(best, engine.bestRow)}",
            24f, cell * 0.8f, textPaint
        )

        // game over overlay
        if (!engine.alive) {
            canvas.drawColor(Color.argb(150, 0, 0, 0))
            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = cell * 1.0f
            canvas.drawText("Game Over", width / 2f, height * 0.40f, textPaint)
            textPaint.textSize = cell * 0.55f
            canvas.drawText("Score: ${engine.bestRow}", width / 2f, height * 0.48f, textPaint)
            canvas.drawText(
                if (newRecord) "New best!" else "Best: $best",
                width / 2f, height * 0.54f, textPaint
            )
            canvas.drawText("Tap to restart", width / 2f, height * 0.62f, textPaint)
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (gamePaused) return true
        when (e.action) {
            MotionEvent.ACTION_DOWN -> { downX = e.x; downY = e.y }
            MotionEvent.ACTION_UP -> {
                val dx = e.x - downX
                val dy = e.y - downY
                val threshold = 40f
                when {
                    abs(dx) < threshold && abs(dy) < threshold -> engine.queueMove(Direction.UP)
                    abs(dx) > abs(dy) -> engine.queueMove(if (dx > 0) Direction.RIGHT else Direction.LEFT)
                    else -> engine.queueMove(if (dy < 0) Direction.UP else Direction.DOWN)
                }
            }
        }
        return true
    }
}