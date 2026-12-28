package com.example.art

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import com.example.art.ArtHelpers.argb
import com.example.art.ArtHelpers.rgb
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal object CosmosArtPainter {

    private val cosmicPalettes = listOf(
        Triple(0xFF0A0E2A, 0xFF4F2D8C, 0xFF00D4FF),
        Triple(0xFF140B24, 0xFFA21CAF, 0xFFFFB703),
        Triple(0xFF051923, 0xFF006494, 0xFF56F2C2),
        Triple(0xFF1F0A1B, 0xFFD90429, 0xFFFF9F1C),
        Triple(0xFF0D1B2A, 0xFF3A506B, 0xFFFFD166),
    )

    fun draw(canvas: Canvas, w: Float, h: Float, variant: Int, seed: Long) {
        val rng = Random(seed)
        val (bg, mid, accent) = cosmicPalettes[variant % cosmicPalettes.size]
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(bg), rgb(mid), rgb(bg)))

        // Nebula cloud glows
        repeat(5) { i ->
            val nx = w * (0.15f + rng.nextFloat() * 0.7f)
            val ny = h * (0.15f + rng.nextFloat() * 0.7f)
            ArtHelpers.drawRadialGlow(
                canvas, nx, ny, w * (0.28f + rng.nextFloat() * 0.2f),
                argb(95, if (i % 2 == 0) accent else mid),
            )
        }
        ArtHelpers.drawStars(canvas, w, h, rng, 110, 1.0f)

        when (variant % 5) {
            0 -> drawRingedPlanet(canvas, w, h, accent, mid, rng)
            1 -> drawSpiralGalaxy(canvas, w, h, accent, mid, rng)
            2 -> drawSolarEclipse(canvas, w, h, accent, bg)
            3 -> drawMeteorHorizon(canvas, w, h, accent, mid, bg, rng)
            else -> drawBinarySuns(canvas, w, h, accent, mid, bg, rng)
        }
        ArtHelpers.drawSoftVignette(canvas, w, h, 48)
    }

    private fun drawRingedPlanet(canvas: Canvas, w: Float, h: Float, accent: Long, mid: Long, rng: Random) {
        val cx = w * 0.50f
        val cy = h * 0.46f
        val pr = w * 0.23f

        // Back ring
        canvas.save()
        canvas.rotate(-22f, cx, cy)
        val ringBack = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.048f; color = argb(165, accent) }
        canvas.drawArc(RectF(cx - w * 0.44f, cy - h * 0.11f, cx + w * 0.44f, cy + h * 0.11f), 180f, 180f, false, ringBack)
        canvas.restore()

        // Planet sphere with diagonal atmosphere glow
        val planetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - pr, cy - pr, cx + pr, cy + pr, rgb(accent), rgb(mid), Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, pr, planetPaint)
        // Subtle cloud stripes clipped inside planet
        canvas.save()
        val clip = Path().apply { addCircle(cx, cy, pr, Path.Direction.CW) }
        canvas.clipPath(clip)
        for (i in -3..3) {
            canvas.drawOval(
                cx - pr * 1.2f, cy + i * pr * 0.26f - pr * 0.08f,
                cx + pr * 1.2f, cy + i * pr * 0.26f + pr * 0.08f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(55, if (i % 2 == 0) 0xFFFFFF else 0x110022) }
            )
        }
        canvas.restore()

        // Front ring overlay
        canvas.save()
        canvas.rotate(-22f, cx, cy)
        val ringFront = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.045f; color = argb(230, 0xFFF3C4) }
        canvas.drawArc(RectF(cx - w * 0.44f, cy - h * 0.11f, cx + w * 0.44f, cy + h * 0.11f), 0f, 180f, false, ringFront)
        ringFront.strokeWidth = w * 0.015f
        ringFront.color = argb(190, accent)
        canvas.drawArc(RectF(cx - w * 0.36f, cy - h * 0.08f, cx + w * 0.36f, cy + h * 0.08f), 0f, 180f, false, ringFront)
        canvas.restore()

        // Orbiting moons
        repeat(2) { i ->
            val mx = if (i == 0) w * 0.19f else w * 0.80f
            val my = if (i == 0) h * 0.23f else h * 0.72f
            val mr = w * (if (i == 0) 0.045f else 0.06f)
            canvas.drawCircle(mx, my, mr, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(mx - mr, my - mr, mx + mr, my + mr, Color.WHITE, rgb(mid), Shader.TileMode.CLAMP)
            })
        }
        // Drifting asteroids
        repeat(8) {
            val ax = rng.nextFloat() * w
            val ay = h * (0.72f + rng.nextFloat() * 0.24f)
            canvas.drawCircle(ax, ay, w * (0.012f + rng.nextFloat() * 0.02f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = argb(200, 0x5C5368)
            })
        }
    }

    private fun drawSpiralGalaxy(canvas: Canvas, w: Float, h: Float, accent: Long, mid: Long, rng: Random) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        ArtHelpers.drawRadialGlow(canvas, cx, cy, w * 0.42f, argb(220, 0xFFF7D1), argb(0, mid))
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val arms = 4
        for (arm in 0 until arms) {
            val baseAngle = arm * (2 * Math.PI / arms)
            for (s in 0..90) {
                val t = s / 90f
                val r = t * w * 0.46f
                val angle = baseAngle + t * 4.4 + (rng.nextFloat() - 0.5) * 0.28
                val x = cx + (r * cos(angle)).toFloat()
                val y = cy + (r * sin(angle) * 0.74).toFloat()
                dotPaint.color = argb((210 * (1f - t * 0.55f)).toInt(), if (s % 3 == 0) 0xFFFFFF else if (s % 2 == 0) accent else mid)
                canvas.drawCircle(x, y, w * (0.004f + (1f - t) * 0.016f), dotPaint)
            }
        }
        canvas.drawCircle(cx, cy, w * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFFDF0) })
    }

    private fun drawSolarEclipse(canvas: Canvas, w: Float, h: Float, accent: Long, bg: Long) {
        val cx = w * 0.5f
        val cy = h * 0.48f
        ArtHelpers.drawRadialGlow(canvas, cx, cy, w * 0.46f, argb(235, accent))
        // Corona rays
        val rayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = w * 0.012f; strokeCap = Paint.Cap.ROUND }
        for (i in 0..23) {
            val a = Math.toRadians(i * 15.0)
            val len = w * (if (i % 2 == 0) 0.42f else 0.31f)
            rayPaint.color = argb(175, if (i % 3 == 0) 0xFFF4C2 else accent)
            canvas.drawLine(cx, cy, ArtHelpers.polarX(cx, len, a), ArtHelpers.polarY(cy, len, a), rayPaint)
        }
        // Bright outer halo ring + black eclipse disk
        canvas.drawCircle(cx, cy, w * 0.21f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        canvas.drawCircle(cx, cy, w * 0.195f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(bg) })
        // Diamond ring sparkle
        ArtHelpers.drawRadialGlow(canvas, cx + w * 0.15f, cy - h * 0.12f, w * 0.14f, Color.WHITE)
        ArtHelpers.drawStarPolygon(canvas, cx + w * 0.15f, cy - h * 0.12f, w * 0.07f, w * 0.015f, 4, Color.WHITE, 0f)
    }

    private fun drawMeteorHorizon(canvas: Canvas, w: Float, h: Float, accent: Long, mid: Long, bg: Long, rng: Random) {
        // Glowing shooting stars
        repeat(6) { i ->
            val sx = w * (0.2f + rng.nextFloat() * 0.7f)
            val sy = h * (0.08f + rng.nextFloat() * 0.42f)
            val ex = sx - w * (0.18f + rng.nextFloat() * 0.15f)
            val ey = sy + h * (0.10f + rng.nextFloat() * 0.10f)
            val tailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(ex, ey, sx, sy, Color.WHITE, Color.TRANSPARENT, Shader.TileMode.CLAMP)
                strokeWidth = w * (0.010f + (i % 2) * 0.008f)
                strokeCap = Paint.Cap.ROUND
            }
            canvas.drawLine(sx, sy, ex, ey, tailPaint)
            canvas.drawCircle(ex, ey, w * 0.014f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
        }
        // Alien jagged horizon
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.74f, h * 0.24f, 9, rgb(mid), rgb(bg), rng, argb(180, accent))
        // Glowing astronaut/rover beacon crystal
        val bx = w * 0.50f
        val by = h * 0.79f
        ArtHelpers.drawRadialGlow(canvas, bx, by, w * 0.20f, argb(160, accent))
        val crystal = Path().apply {
            moveTo(bx, by - h * 0.13f)
            lineTo(bx + w * 0.06f, by)
            lineTo(bx, by + h * 0.05f)
            lineTo(bx - w * 0.06f, by)
            close()
        }
        canvas.drawPath(crystal, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
    }

    private fun drawBinarySuns(canvas: Canvas, w: Float, h: Float, accent: Long, mid: Long, bg: Long, rng: Random) {
        // Large cyan/gold sun + smaller warm sun
        ArtHelpers.drawRadialGlow(canvas, w * 0.36f, h * 0.36f, w * 0.36f, argb(200, accent))
        canvas.drawCircle(w * 0.36f, h * 0.36f, w * 0.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF3C4) })

        ArtHelpers.drawRadialGlow(canvas, w * 0.68f, h * 0.44f, w * 0.22f, argb(190, 0xFF7B54))
        canvas.drawCircle(w * 0.68f, h * 0.44f, w * 0.085f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF9F1C) })

        // Alien canyon + reflective sea
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.66f, h * 0.18f, 7, rgb(mid), rgb(bg), rng)
        canvas.drawRect(0f, h * 0.65f, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.65f, 0f, h, rgb(mid), rgb(bg), Shader.TileMode.CLAMP)
        })
        repeat(18) { i ->
            val ry = h * (0.68f + i * 0.017f)
            canvas.drawRoundRect(w * 0.22f, ry, w * 0.78f, ry + h * 0.008f, 6f, 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = argb(120 - i * 4, if (i % 2 == 0) accent else 0xFF9F1C)
            })
        }
    }
}
