package com.example.crossychicken.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.crossychicken.game.model.LaneType
import kotlin.math.abs

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var thread: Thread? = null
    @Volatile private var running = false
    private val paint = Paint()
    private val engine = GameEngine()

    private var downX = 0f
    private var downY = 0f

    init { holder.addCallback(this) }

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

    override fun run() {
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

    private fun cellSize() = width / engine.cols.toFloat()

    private fun update(dt: Float) {
        val visibleRows = (height / cellSize()).toInt() + 2
        engine.update(dt, visibleRows)
    }

    override fun draw(canvas: Canvas) {
        val cell = cellSize()
        val visibleRows = (height / cell).toInt() + 2
        val first = engine.cameraRow.toInt() - 1

        for (r in first..first + visibleRows + 1) {
            val lane = engine.lanes[r] ?: continue
            val y = height - (r - engine.cameraRow + 1) * cell

            when (lane.type) {
                LaneType.GRASS -> for (c in 0 until engine.cols) {      // light checker pattern
                    paint.color = if ((r + c) % 2 == 0) Color.parseColor("#7CCB5B")
                    else Color.parseColor("#6FBF4F")
                    canvas.drawRect(c * cell, y, (c + 1) * cell, y + cell, paint)
                }
                LaneType.ROAD -> {
                    paint.color = Color.parseColor("#555555")
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                }
                LaneType.RIVER -> {
                    paint.color = Color.parseColor("#4DA6FF")
                    canvas.drawRect(0f, y, width.toFloat(), y + cell, paint)
                }
            }
        }

        // chicken (placeholder rectangle)
        val py = height - (engine.playerRow - engine.cameraRow + 1) * cell
        paint.color = Color.WHITE
        canvas.drawRect(
            engine.playerCol * cell + 8, py + 8,
            (engine.playerCol + 1) * cell - 8, py + cell - 8, paint
        )
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.action) {
            MotionEvent.ACTION_DOWN -> { downX = e.x; downY = e.y }
            MotionEvent.ACTION_UP -> {
                val dx = e.x - downX
                val dy = e.y - downY
                val threshold = 40f
                when {
                    abs(dx) < threshold && abs(dy) < threshold -> engine.queueMove(Direction.UP)  // tap
                    abs(dx) > abs(dy) -> engine.queueMove(if (dx > 0) Direction.RIGHT else Direction.LEFT)
                    else -> engine.queueMove(if (dy < 0) Direction.UP else Direction.DOWN)
                }
            }
        }
        return true
    }
}