package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import com.example.data.AtmosphereType
import com.example.data.ClickEffectType
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class AmbientFlake(
    var xNorm: Float,
    var yNorm: Float,
    var radiusDp: Float,
    var speedY: Float,
    var driftPhase: Float,
    var driftAmp: Float,
    var alpha: Int,
    var rotation: Float
)

data class BurstParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var life: Float,
    var maxLife: Float,
    var color: Int,
    var rotation: Float,
    var spin: Float,
    val effectType: ClickEffectType
)

data class RingWave(
    val x: Float,
    val y: Float,
    var radius: Float,
    val maxRadius: Float,
    var life: Float,
    val maxLife: Float,
    val color: Int
)

class InteractiveParticleSystem(seed: Int = 42) {
    private val rng = Random(seed)
    private val flakes = MutableList(125) { createFlake(randomY = true) }
    private val particles = mutableListOf<BurstParticle>()
    private val rings = mutableListOf<RingWave>()

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
    }

    private fun createFlake(randomY: Boolean): AmbientFlake {
        return AmbientFlake(
            xNorm = rng.nextFloat(),
            yNorm = if (randomY) rng.nextFloat() else -0.04f,
            radiusDp = 1.6f + rng.nextFloat() * 3.6f,
            // Brisk natural snowfall (3x faster than before)
            speedY = 0.19f + rng.nextFloat() * 0.25f,
            driftPhase = rng.nextFloat() * (2f * PI.toFloat()),
            driftAmp = 0.012f + rng.nextFloat() * 0.024f,
            alpha = 160 + rng.nextInt(95),
            rotation = rng.nextFloat() * 360f
        )
    }

    fun spawnClickAnimation(
        x: Float,
        y: Float,
        effect: ClickEffectType,
        accentColor: Int,
        density: Float
    ) {
        val maxRadius = (80f + rng.nextFloat() * 45f) * density
        when (effect) {
            ClickEffectType.RIPPLE_WAVE -> {
                rings.add(RingWave(x, y, 6f * density, maxRadius, 0f, 0.7f, Color.WHITE))
                rings.add(RingWave(x, y, 2f * density, maxRadius * 0.62f, 0f, 0.5f, 0xFFE0F2FE.toInt()))
            }
            ClickEffectType.SUNLIGHT_DUST -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.65f, 0f, 0.5f, 0xFFFDE68A.toInt()))
                spawnSparks(x, y, 18, 0xFFFEF08A.toInt(), density, effect, 170f)
            }
            ClickEffectType.RAIN_DROPLETS -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.85f, 0f, 0.55f, 0xFFBAE6FD.toInt()))
                spawnSparks(x, y, 16, 0xFFE0F2FE.toInt(), density, effect, 220f)
            }
            ClickEffectType.LEAVES_PETALS -> {
                spawnSparks(x, y, 16, 0xFFFDBA74.toInt(), density, effect, 165f)
            }
            ClickEffectType.STARLIGHT -> {
                rings.add(RingWave(x, y, 4f * density, maxRadius * 0.6f, 0f, 0.45f, accentColor))
                spawnSparks(x, y, 18, Color.WHITE, density, effect, 230f)
            }
        }
        if (particles.size > 220) {
            particles.subList(0, particles.size - 220).clear()
        }
        if (rings.size > 24) {
            rings.subList(0, rings.size - 24).clear()
        }
    }

    private fun spawnSparks(
        x: Float,
        y: Float,
        count: Int,
        baseColor: Int,
        density: Float,
        effect: ClickEffectType,
        baseSpeed: Float
    ) {
        for (i in 0 until count) {
            val angle = (2f * PI.toFloat() * i / count) + (rng.nextFloat() - 0.5f) * 0.5f
            val speed = (baseSpeed * (0.45f + rng.nextFloat() * 0.75f)) * density
            val pColor = if (i % 3 == 0) Color.WHITE else baseColor
            particles.add(
                BurstParticle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    size = (2.8f + rng.nextFloat() * 4.0f) * density,
                    life = 0f,
                    maxLife = 0.5f + rng.nextFloat() * 0.45f,
                    color = pColor,
                    rotation = rng.nextFloat() * 360f,
                    spin = (rng.nextFloat() - 0.5f) * 240f,
                    effectType = effect
                )
            )
        }
    }

    fun step(
        dtSec: Float,
        atmosphere: AtmosphereType,
        snowIntensity: Float,
        snowSpeed: Float
    ) {
        val dt = dtSec.coerceIn(0.001f, 0.05f)
        val activeCount = (flakes.size * snowIntensity.coerceIn(0.25f, 1.0f)).toInt()
        val speedFactor = when (atmosphere) {
            AtmosphereType.RAIN -> snowSpeed * 2.1f
            AtmosphereType.MIST -> snowSpeed * 0.45f
            else -> snowSpeed
        }

        for (i in 0 until activeCount) {
            val f = flakes[i]
            f.yNorm += f.speedY * dt * speedFactor
            f.driftPhase += dt * 2.2f
            if (atmosphere == AtmosphereType.RAIN) {
                f.xNorm -= 0.04f * dt * speedFactor
            } else {
                f.xNorm += sin(f.driftPhase) * f.driftAmp * dt * 7f
            }
            f.rotation += 45f * dt
            if (f.yNorm > 1.04f) {
                f.yNorm = -0.04f
                f.xNorm = rng.nextFloat()
            }
            if (f.xNorm < -0.02f) f.xNorm = 1.02f
            if (f.xNorm > 1.02f) f.xNorm = -0.02f
        }

        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val p = pIter.next()
            p.life += dt
            if (p.life >= p.maxLife) {
                pIter.remove()
                continue
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= 0.95f
            p.vy *= 0.95f
            p.vy += 110f * dt
            p.rotation += p.spin * dt
        }

        val rIter = rings.iterator()
        while (rIter.hasNext()) {
            val r = rIter.next()
            r.life += dt
            if (r.life >= r.maxLife) {
                rIter.remove()
                continue
            }
            val t = r.life / r.maxLife
            r.radius = r.maxRadius * (1f - (1f - t) * (1f - t))
        }
    }

    fun drawAtmosphereLayer(
        canvas: Canvas,
        width: Float,
        height: Float,
        density: Float,
        atmosphere: AtmosphereType,
        snowIntensity: Float,
        timeSec: Float
    ) {
        val activeCount = (flakes.size * snowIntensity.coerceIn(0.25f, 1.0f)).toInt()

        when (atmosphere) {
            AtmosphereType.SNOW -> {
                paint.style = Paint.Style.FILL
                for (i in 0 until activeCount) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height
                    val r = f.radiusDp * density
                    paint.color = Color.argb(f.alpha / 3, 215, 238, 255)
                    canvas.drawCircle(px, py, r * 1.75f, paint)
                    paint.color = Color.argb(f.alpha, 255, 255, 255)
                    canvas.drawCircle(px, py, r, paint)
                }
            }
            AtmosphereType.RAIN -> {
                strokePaint.strokeWidth = 1.4f * density
                for (i in 0 until activeCount) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height
                    strokePaint.color = Color.argb((f.alpha * 0.55f).toInt(), 215, 235, 255)
                    canvas.drawLine(px, py, px - 4f * density, py + 15f * density, strokePaint)
                }
            }
            AtmosphereType.LEAVES -> {
                paint.style = Paint.Style.FILL
                for (i in 0 until activeCount step 2) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height
                    val r = f.radiusDp * density * 1.5f
                    paint.color = if (i % 4 == 0) Color.argb(190, 234, 145, 52) else Color.argb(190, 200, 88, 38)
                    canvas.save()
                    canvas.translate(px, py)
                    canvas.rotate(f.rotation)
                    canvas.drawOval(-r * 1.2f, -r * 0.65f, r * 1.2f, r * 0.65f, paint)
                    canvas.restore()
                }
            }
            AtmosphereType.PETALS -> {
                paint.style = Paint.Style.FILL
                for (i in 0 until activeCount step 2) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height
                    val r = f.radiusDp * density * 1.3f
                    paint.color = Color.argb(200, 255, 214, 228)
                    canvas.save()
                    canvas.translate(px, py)
                    canvas.rotate(f.rotation)
                    canvas.drawOval(-r * 1.15f, -r * 0.6f, r * 1.15f, r * 0.6f, paint)
                    canvas.restore()
                }
            }
            AtmosphereType.STARS -> {
                paint.style = Paint.Style.FILL
                for (i in 0 until 40) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height * 0.68f
                    val twinkle = 0.25f + 0.75f * abs(sin(timeSec * 1.9f + i * 1.3f))
                    paint.color = Color.argb((215 * twinkle).toInt().coerceIn(20, 230), 255, 252, 235)
                    canvas.drawCircle(px, py, (1.1f + (i % 2) * 0.8f) * density, paint)
                }
            }
            AtmosphereType.MIST -> {
                paint.style = Paint.Style.FILL
                for (i in 0 until 28) {
                    val f = flakes[i]
                    val px = f.xNorm * width
                    val py = f.yNorm * height
                    val r = f.radiusDp * density * 2.2f
                    paint.color = Color.argb(42, 255, 255, 255)
                    canvas.drawCircle(px, py, r, paint)
                }
            }
        }
    }

    fun drawClickBursts(canvas: Canvas, density: Float) {
        for (r in rings) {
            val alpha = ((1f - r.life / r.maxLife) * 205).toInt().coerceIn(0, 255)
            strokePaint.color = Color.argb(
                alpha,
                Color.red(r.color),
                Color.green(r.color),
                Color.blue(r.color)
            )
            strokePaint.strokeWidth = (2.0f * density) * (1f - r.life / r.maxLife * 0.4f)
            canvas.drawCircle(r.x, r.y, r.radius, strokePaint)
        }

        paint.style = Paint.Style.FILL
        for (p in particles) {
            val progress = p.life / p.maxLife
            val alpha = ((1f - progress) * 240).toInt().coerceIn(0, 255)
            paint.color = Color.argb(
                alpha,
                Color.red(p.color),
                Color.green(p.color),
                Color.blue(p.color)
            )
            val s = p.size * (1f - progress * 0.45f)
            when (p.effectType) {
                ClickEffectType.LEAVES_PETALS -> {
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.rotation)
                    canvas.drawOval(-s * 1.3f, -s * 0.7f, s * 1.3f, s * 0.7f, paint)
                    canvas.restore()
                }
                ClickEffectType.STARLIGHT -> {
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.rotation)
                    val path = Path().apply {
                        moveTo(0f, -s * 1.4f)
                        lineTo(s * 0.6f, 0f)
                        lineTo(0f, s * 1.4f)
                        lineTo(-s * 0.6f, 0f)
                        close()
                    }
                    canvas.drawPath(path, paint)
                    canvas.restore()
                }
                else -> {
                    canvas.drawCircle(p.x, p.y, s, paint)
                }
            }
        }
    }
}
