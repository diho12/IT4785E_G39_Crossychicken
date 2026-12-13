package com.example.crossychicken.game

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.SurfaceHolder
import android.view.SurfaceView

class GameView(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Runnable {

    private var thread: Thread? = null
    @Volatile private var running = false
    private val paint = Paint()
    private var x = 0f                       // temporary test square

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

    private fun update(dt: Float) {
        x += 200f * dt
        if (x > width) x = 0f
    }

    override fun draw(canvas: Canvas) {
        canvas.drawColor(Color.parseColor("#7CCB5B"))
        paint.color = Color.WHITE
        canvas.drawRect(x, 400f, x + 100f, 500f, paint)
    }
}