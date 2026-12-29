package com.example.crossychicken.game

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.core.content.res.ResourcesCompat
import com.example.crossychicken.R
import com.example.crossychicken.data.SoundManager
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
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

    @Volatile var coins = 0

    /** Called on the game thread for every coin the chicken picks up. */
    @Volatile var onCoinCollected: (() -> Unit)? = null

    /** Called on the game thread with the final score when a run ends. */
    @Volatile var onGameOver: ((Int) -> Unit)? = null

    private val renderer = GameRenderer(context, engine)
    private val textPaint = Paint().apply {
        isAntiAlias = true
        typeface = ResourcesCompat.getFont(context, R.font.press_start_2p)
    }

    private val coinIcon = BitmapFactory.decodeResource(
        resources,
        R.drawable.coin_1,
        BitmapFactory.Options().apply { inScaled = false }
    )
    private val coinBounds = RectF()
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

                GameEvent.EXPRESS_WARNING -> sounds.playRev()

                GameEvent.COIN -> {
                    sounds.playCoin()
                    onCoinCollected?.invoke()
                }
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

    var skin: ChickenSkin
        get() = renderer.skin
        set(value) {
            renderer.skin = value
        }

    var map: GameMap
        get() = renderer.map
        set(value) {
            renderer.map = value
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
        renderer.draw(canvas, width, height)
        val cell = cellSize()
        drawHud(canvas, cell)
        if (engine.deathAnimationDone) drawGameOver(canvas, cell)
    }

    /** Score, best score and coins in one line, shrunk if needed to stay clear of the pause button. */
    private fun drawHud(canvas: Canvas, cell: Float) {
        val score = resources.getString(
            R.string.hud_score,
            engine.bestRow,
            maxOf(bestScore, engine.bestRow)
        )
        val coinText = coins.toString()
        val left = cell * 0.2f
        val room = width - left - resources.getDimension(R.dimen.pause_button_size) -
            2 * resources.getDimension(R.dimen.spacing_small)
        // the font is monospaced: letters are as wide as the text size
        val letters = score.length + coinText.length + COIN_LETTERS
        val size = minOf(cell * 0.3f, room / letters)

        textPaint.textAlign = Paint.Align.LEFT
        val baseline = cell * 0.8f
        drawLabel(canvas, score, left, baseline, size)
        val coinLeft = left + (score.length + 1) * size
        val coinSize = size * COIN_ICON_SCALE
        val coinTop = baseline - size / 2f - coinSize / 2f
        coinBounds.set(coinLeft, coinTop, coinLeft + coinSize, coinTop + coinSize)
        canvas.drawBitmap(coinIcon, null, coinBounds, null)
        drawLabel(canvas, coinText, coinLeft + coinSize, baseline, size)
    }

    private fun drawGameOver(canvas: Canvas, cell: Float) {
        canvas.drawColor(COLOR_GAME_OVER_DIM)
        textPaint.textAlign = Paint.Align.CENTER
        val center = width / 2f
        val best = if (newRecord) {
            resources.getString(R.string.new_best)
        } else {
            resources.getString(R.string.best_score, bestScore)
        }
        val score = resources.getString(R.string.final_score, engine.bestRow)
        val restart = resources.getString(R.string.tap_to_restart)
        drawLabel(
            canvas,
            resources.getString(R.string.game_over),
            center,
            height * 0.40f,
            cell * 0.8f
        )
        drawLabel(canvas, score, center, height * 0.48f, cell * 0.45f)
        drawLabel(canvas, best, center, height * 0.54f, cell * 0.45f)
        drawLabel(canvas, restart, center, height * 0.62f, cell * 0.45f)
    }

    /** Pixel text with an outline one letter pixel wide, so it is readable even on snow. */
    private fun drawLabel(canvas: Canvas, text: String, x: Float, y: Float, size: Float) {
        textPaint.textSize = size
        textPaint.style = Paint.Style.STROKE
        textPaint.strokeWidth = 2 * size / GLYPH_PIXELS
        textPaint.color = COLOR_TEXT_OUTLINE
        canvas.drawText(text, x, y, textPaint)
        textPaint.style = Paint.Style.FILL
        textPaint.color = Color.WHITE
        canvas.drawText(text, x, y, textPaint)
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

    private companion object {
        val COLOR_GAME_OVER_DIM = Color.argb(150, 0, 0, 0)
        val COLOR_TEXT_OUTLINE = Color.parseColor("#1F1A2B")

        /** Letters in the font are drawn on an 8 x 8 grid. */
        const val GLYPH_PIXELS = 8

        /** The coin picture is twice as large as a letter, with one letter of space before it. */
        const val COIN_ICON_SCALE = 2f
        const val COIN_LETTERS = 3
    }
}
