package com.example.art

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal object ArtHelpers {
    fun skyGradient(canvas: Canvas, w: Float, h: Float, colors: IntArray) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h, colors, null, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    fun drawRadialGlow(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        innerColor: Int,
        outerColor: Int = Color.TRANSPARENT,
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(cx, cy, radius.coerceAtLeast(1f), innerColor, outerColor, Shader.TileMode.CLAMP)
        }
        canvas.drawCircle(cx, cy, radius, paint)
    }

    fun drawStars(canvas: Canvas, w: Float, h: Float, rng: Random, count: Int, maxYFraction: Float = 0.65f) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(count) {
            val sx = rng.nextFloat() * w
            val sy = rng.nextFloat() * h * maxYFraction
            val r = (0.002f + rng.nextFloat() * 0.006f) * w
            val alpha = 120 + rng.nextInt(135)
            paint.color = Color.argb(alpha, 255, 250, 232)
            canvas.drawCircle(sx, sy, r, paint)
            if (r > w * 0.0055f) {
                paint.strokeWidth = w * 0.002f
                canvas.drawLine(sx - r * 2.2f, sy, sx + r * 2.2f, sy, paint)
                canvas.drawLine(sx, sy - r * 2.2f, sx, sy + r * 2.2f, paint)
            }
        }
    }

    fun drawMountainRange(
        canvas: Canvas,
        w: Float,
        h: Float,
        baseY: Float,
        peakHeight: Float,
        segments: Int,
        colorTop: Int,
        colorBottom: Int,
        rng: Random,
        snowCapColor: Int? = null,
    ) {
        val path = Path()
        val pts = ArrayList<Pair<Float, Float>>()
        path.moveTo(0f, h)
        path.lineTo(0f, baseY)
        val step = w / segments
        for (i in 0..segments) {
            val x = i * step
            val noise = if (i == 0 || i == segments) 0.15f else (0.28f + rng.nextFloat() * 0.72f)
            val y = baseY - peakHeight * noise * (0.65f + 0.35f * sin(i * 1.3f))
            pts.add(x to y)
            path.lineTo(x, y)
        }
        path.lineTo(w, h)
        path.close()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, baseY - peakHeight, 0f, baseY + peakHeight * 0.4f, colorTop, colorBottom, Shader.TileMode.CLAMP)
        }
        canvas.drawPath(path, paint)

        if (snowCapColor != null) {
            val snowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = snowCapColor }
            for (i in 1 until pts.size - 1) {
                val (px, py) = pts[i]
                val (lx, ly) = pts[i - 1]
                val (rx, ry) = pts[i + 1]
                if (py < ly && py < ry) {
                    val cap = Path().apply {
                        moveTo(px, py)
                        lineTo(px + (lx - px) * 0.32f, py + (ly - py) * 0.32f)
                        lineTo(px - w * 0.015f, py + peakHeight * 0.16f)
                        lineTo(px + w * 0.015f, py + peakHeight * 0.13f)
                        lineTo(px + (rx - px) * 0.32f, py + (ry - py) * 0.32f)
                        close()
                    }
                    canvas.drawPath(cap, snowPaint)
                }
            }
        }
    }

    fun drawFluffyCloud(canvas: Canvas, cx: Float, cy: Float, width: Float, color: Int, shadowColor: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val r = width * 0.18f
        paint.color = shadowColor
        canvas.drawOval(cx - width * 0.48f, cy - r * 0.1f, cx + width * 0.48f, cy + r * 0.9f, paint)
        paint.color = color
        canvas.drawCircle(cx - width * 0.28f, cy + r * 0.1f, r * 0.85f, paint)
        canvas.drawCircle(cx - width * 0.08f, cy - r * 0.25f, r * 1.15f, paint)
        canvas.drawCircle(cx + width * 0.18f, cy - r * 0.05f, r * 0.95f, paint)
        canvas.drawCircle(cx + width * 0.33f, cy + r * 0.2f, r * 0.72f, paint)
    }

    fun drawPineTree(canvas: Canvas, cx: Float, baseY: Float, height: Float, color: Int, highlight: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val layers = 4
        for (i in 0 until layers) {
            val t = i.toFloat() / layers
            val topY = baseY - height * (0.45f + t * 0.55f)
            val botY = baseY - height * (t * 0.5f)
            val halfW = height * (0.32f - t * 0.055f)
            val tri = Path().apply {
                moveTo(cx, topY)
                lineTo(cx - halfW, botY)
                lineTo(cx + halfW, botY)
                close()
            }
            paint.color = if (i % 2 == 0) color else highlight
            canvas.drawPath(tri, paint)
        }
    }

    fun drawHeart(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val path = Path().apply {
            moveTo(cx, cy + size * 0.4f)
            cubicTo(cx - size * 0.9f, cy - size * 0.1f, cx - size * 0.5f, cy - size * 0.85f, cx, cy - size * 0.3f)
            cubicTo(cx + size * 0.5f, cy - size * 0.85f, cx + size * 0.9f, cy - size * 0.1f, cx, cy + size * 0.4f)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    fun drawSoftVignette(canvas: Canvas, w: Float, h: Float, strength: Int = 55) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.5f, h * 0.48f, w * 0.78f,
                intArrayOf(Color.TRANSPARENT, Color.TRANSPARENT, Color.argb(strength, 14, 18, 30)),
                floatArrayOf(0f, 0.62f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    fun polarX(cx: Float, radius: Float, angleRad: Double): Float = cx + (radius * cos(angleRad)).toFloat()
    fun polarY(cy: Float, radius: Float, angleRad: Double): Float = cy + (radius * sin(angleRad)).toFloat()

    fun drawStarPolygon(canvas: Canvas, cx: Float, cy: Float, outerR: Float, innerR: Float, points: Int, color: Int, rotationDeg: Float = -90f) {
        val path = Path()
        val rot = rotationDeg * PI / 180.0
        for (i in 0 until points * 2) {
            val r = if (i % 2 == 0) outerR else innerR
            val angle = rot + i * PI / points
            val x = polarX(cx, r, angle)
            val y = polarY(cy, r, angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    fun argb(a: Int, hex: Int): Int =
        Color.argb(a, (hex shr 16) and 0xFF, (hex shr 8) and 0xFF, hex and 0xFF)

    fun argb(a: Int, hex: Long): Int = argb(a, hex.toInt())

    fun rgb(hex: Int): Int =
        Color.rgb((hex shr 16) and 0xFF, (hex shr 8) and 0xFF, hex and 0xFF)

    fun rgb(hex: Long): Int = rgb(hex.toInt())
}
