package com.playandlearn.kids

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.random.Random

class ConfettiView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val PARTICLE_COUNT = 60
    }

    private val particles = mutableListOf<Particle>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var isRunning = false

    private val animationRunnable: Runnable = object : Runnable {
        override fun run() {
            if (!isRunning) return
            particles.forEach { p ->
                p.x += p.speedX
                p.y += p.speedY
                p.rotation += p.rotationSpeed
                p.speedY += 0.08f
                if (p.y > height + p.size) {
                    p.y = -p.size
                    p.x = Random.nextFloat() * width
                    p.speedY = Random.nextFloat() * 2f + 1f
                }
            }
            invalidate()
            postDelayed(this, 16L)
        }
    }
    private val colors = intArrayOf(
        Color.parseColor("#FF6584"),
        Color.parseColor("#FFD166"),
        Color.parseColor("#06D6A0"),
        Color.parseColor("#43B1F2"),
        Color.parseColor("#6C63FF"),
        Color.parseColor("#FF9F1C")
    )

    private data class Particle(
        var x: Float,
        var y: Float,
        var size: Float,
        var color: Int,
        var speedX: Float,
        var speedY: Float,
        var rotation: Float,
        var rotationSpeed: Float,
        var alpha: Int = 255,
        val isRect: Boolean = Random.nextBoolean()
    )

    fun start() {
        isRunning = true
        particles.clear()
        post { initParticles() }
    }

    fun stop() {
        isRunning = false
        removeCallbacks(animationRunnable)
        particles.clear()
        invalidate()
    }

    private fun initParticles() {
        if (width == 0 || height == 0) return
        repeat(PARTICLE_COUNT) {
            particles.add(
                Particle(
                    x = Random.nextFloat() * width,
                    y = Random.nextFloat() * height * 0.3f - height * 0.1f,
                    size = Random.nextFloat() * 16f + 8f,
                    color = colors[Random.nextInt(colors.size)],
                    speedX = (Random.nextFloat() - 0.5f) * 4f,
                    speedY = Random.nextFloat() * 3f + 1f,
                    rotation = Random.nextFloat() * 360f,
                    rotationSpeed = (Random.nextFloat() - 0.5f) * 8f
                )
            )
        }
        postDelayed(animationRunnable, 16L)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        particles.forEach { p ->
            paint.color = p.color
            paint.alpha = p.alpha
            canvas.save()
            canvas.translate(p.x, p.y)
            canvas.rotate(p.rotation)
            if (p.isRect) {
                canvas.drawRect(-p.size / 2, -p.size / 4, p.size / 2, p.size / 4, paint)
            } else {
                canvas.drawCircle(0f, 0f, p.size / 2, paint)
            }
            canvas.restore()
        }
    }
}
