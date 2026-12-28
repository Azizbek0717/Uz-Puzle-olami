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
import kotlin.random.Random

internal object CartoonArtPainter {

    private val palettes = listOf(
        Triple(0xFF72C9FF, 0xFFEAF8FF, 0xFFFF6B6B),
        Triple(0xFFFFB4A2, 0xFFFFF1E6, 0xFF6A4C93),
        Triple(0xFF80ED99, 0xFFE6FFFA, 0xFFFF9F1C),
        Triple(0xFF5E60CE, 0xFF7400B8, 0xFFFFD166),
        Triple(0xFFFFD670, 0xFFFFF4CC, 0xFF00BBF9),
    )

    fun draw(canvas: Canvas, w: Float, h: Float, variant: Int, seed: Long) {
        val rng = Random(seed)
        val (skyTop, skyBot, accent) = palettes[variant % palettes.size]
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(skyTop), rgb(skyBot)))

        when (variant % 5) {
            0 -> drawBalloonFestival(canvas, w, h, accent, rng)
            1 -> drawMushroomCottage(canvas, w, h, accent, rng)
            2 -> drawCandyCastle(canvas, w, h, accent, rng)
            3 -> drawSmilingRocket(canvas, w, h, accent, rng)
            else -> drawRainbowIsland(canvas, w, h, accent, rng)
        }
        ArtHelpers.drawSoftVignette(canvas, w, h, 28)
    }

    private fun drawBalloonFestival(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawFluffyCloud(canvas, w * 0.22f, h * 0.22f, w * 0.30f, Color.WHITE, argb(70, 0x8EB8E5))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.78f, h * 0.16f, w * 0.26f, Color.WHITE, argb(70, 0x8EB8E5))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.56f, h * 0.42f, w * 0.22f, Color.WHITE, argb(55, 0x8EB8E5))

        // Rolling cheerful hills
        canvas.drawOval(-w * 0.2f, h * 0.68f, w * 0.85f, h * 1.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x52B788) })
        canvas.drawOval(w * 0.28f, h * 0.72f, w * 1.25f, h * 1.25f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x40916C) })

        val balloonColors = intArrayOf(rgb(accent), rgb(0xFFFFCA3A), rgb(0xFF1982C4), rgb(0xFFFF595E), rgb(0xFF8AC926))
        val spots = listOf(
            Triple(0.26f, 0.34f, 0.11f),
            Triple(0.68f, 0.29f, 0.13f),
            Triple(0.47f, 0.53f, 0.085f),
            Triple(0.84f, 0.55f, 0.075f),
            Triple(0.14f, 0.60f, 0.068f),
        )
        spots.forEachIndexed { i, (xf, yf, rf) ->
            val bx = w * xf
            val by = h * yf
            val br = w * rf
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            // Basket ropes + basket
            paint.color = rgb(0x6C4A38)
            paint.strokeWidth = w * 0.005f
            canvas.drawLine(bx - br * 0.28f, by + br * 0.85f, bx - br * 0.20f, by + br * 1.30f, paint)
            canvas.drawLine(bx + br * 0.28f, by + br * 0.85f, bx + br * 0.20f, by + br * 1.30f, paint)
            canvas.drawRoundRect(bx - br * 0.26f, by + br * 1.25f, bx + br * 0.26f, by + br * 1.62f, 8f, 8f, paint)

            // Envelope
            paint.color = balloonColors[(i + rng.nextInt(2)) % balloonColors.size]
            canvas.drawCircle(bx, by, br, paint)
            paint.color = Color.WHITE
            canvas.drawOval(bx - br * 0.52f, by - br * 0.96f, bx + br * 0.52f, by + br * 0.96f, paint)
            paint.color = balloonColors[(i + 2) % balloonColors.size]
            canvas.drawOval(bx - br * 0.24f, by - br * 0.98f, bx + br * 0.24f, by + br * 0.98f, paint)
        }
    }

    private fun drawMushroomCottage(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawFluffyCloud(canvas, w * 0.24f, h * 0.19f, w * 0.28f, Color.WHITE, argb(70, 0xA8C8E8))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.78f, h * 0.23f, w * 0.25f, Color.WHITE, argb(70, 0xA8C8E8))
        // Bright smiling sun
        ArtHelpers.drawRadialGlow(canvas, w * 0.82f, h * 0.14f, w * 0.20f, argb(190, 0xFFE66D))
        canvas.drawCircle(w * 0.82f, h * 0.14f, w * 0.075f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFD166) })

        // Meadow hills
        canvas.drawOval(-w * 0.25f, h * 0.62f, w * 1.25f, h * 1.3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x63C132) })
        // Stone path
        val path = Path().apply {
            moveTo(w * 0.44f, h * 0.76f)
            quadTo(w * 0.36f, h * 0.88f, w * 0.28f, h)
            lineTo(w * 0.68f, h)
            quadTo(w * 0.60f, h * 0.88f, w * 0.56f, h * 0.76f)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xE8D8B5) })

        // Mushroom stalk house
        canvas.drawRoundRect(w * 0.32f, h * 0.46f, w * 0.68f, h * 0.79f, w * 0.08f, w * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = rgb(0xFFF3D6)
        })
        // Cozy wooden door & glowing round windows
        canvas.drawRoundRect(w * 0.44f, h * 0.61f, w * 0.56f, h * 0.79f, w * 0.06f, w * 0.06f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = rgb(0x8D5524)
        })
        canvas.drawCircle(w * 0.39f, h * 0.62f, w * 0.042f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFE066) })
        canvas.drawCircle(w * 0.61f, h * 0.62f, w * 0.042f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFE066) })

        // Big spotted mushroom roof cap
        val capPath = Path().apply {
            moveTo(w * 0.14f, h * 0.50f)
            cubicTo(w * 0.16f, h * 0.19f, w * 0.84f, h * 0.19f, w * 0.86f, h * 0.50f)
            quadTo(w * 0.50f, h * 0.55f, w * 0.14f, h * 0.50f)
            close()
        }
        canvas.drawPath(capPath, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
        // White polka dots
        val dotPositions = listOf(0.30f to 0.38f, 0.48f to 0.31f, 0.67f to 0.36f, 0.56f to 0.44f, 0.38f to 0.46f)
        dotPositions.forEach { (dx, dy) ->
            canvas.drawCircle(w * dx, h * dy, w * (0.032f + rng.nextFloat() * 0.015f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        }

        // Little flowers
        val fColors = intArrayOf(rgb(0xFF5D8F), rgb(0xFFFFCA3A), Color.WHITE, rgb(0xB5179E))
        repeat(16) {
            val fx = rng.nextFloat() * w
            val fy = h * (0.76f + rng.nextFloat() * 0.21f)
            canvas.drawCircle(fx, fy, w * 0.018f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fColors[rng.nextInt(fColors.size)] })
            canvas.drawCircle(fx, fy, w * 0.008f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFB703) })
        }
    }

    private fun drawCandyCastle(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawFluffyCloud(canvas, w * 0.20f, h * 0.20f, w * 0.30f, Color.WHITE, argb(60, 0xFF99CC))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.80f, h * 0.16f, w * 0.26f, Color.WHITE, argb(60, 0xFF99CC))

        // Pastel hills
        canvas.drawOval(-w * 0.1f, h * 0.72f, w * 1.1f, h * 1.2f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF99C8) })

        // Towers
        val towerColor = rgb(0xFFF0F6)
        val roofColor = rgb(accent)
        listOf(0.22f to 0.42f, 0.78f to 0.42f, 0.50f to 0.28f).forEachIndexed { idx, (tx, topY) ->
            val tw = if (idx == 2) w * 0.18f else w * 0.12f
            canvas.drawRoundRect(w * tx - tw / 2, h * topY, w * tx + tw / 2, h * 0.82f, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = towerColor })
            // Pointed cone roof
            val cone = Path().apply {
                moveTo(w * tx, h * (topY - 0.18f))
                lineTo(w * tx - tw * 0.72f, h * (topY + 0.02f))
                lineTo(w * tx + tw * 0.72f, h * (topY + 0.02f))
                close()
            }
            canvas.drawPath(cone, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (idx == 2) rgb(0x00BBF9) else roofColor
            })
            // Pennant flag
            canvas.drawRect(w * tx - w * 0.004f, h * (topY - 0.24f), w * tx + w * 0.004f, h * (topY - 0.17f), Paint().apply { color = rgb(0xFFD166) })
            val flag = Path().apply {
                moveTo(w * tx, h * (topY - 0.24f))
                lineTo(w * tx + w * 0.07f, h * (topY - 0.21f))
                lineTo(w * tx, h * (topY - 0.18f))
                close()
            }
            canvas.drawPath(flag, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFFFCA3A) })
            // Arched window
            canvas.drawRoundRect(w * tx - tw * 0.20f, h * (topY + 0.10f), w * tx + tw * 0.20f, h * (topY + 0.20f), 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x64DFDF) })
        }

        // Main keep wall & gate
        canvas.drawRoundRect(w * 0.26f, h * 0.56f, w * 0.74f, h * 0.84f, 16f, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFE5EC) })
        canvas.drawRoundRect(w * 0.42f, h * 0.65f, w * 0.58f, h * 0.84f, 40f, 40f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x6A4C93) })

        // Floating sparkle hearts/stars
        repeat(10) {
            ArtHelpers.drawStarPolygon(
                canvas, w * (0.08f + rng.nextFloat() * 0.84f), h * (0.08f + rng.nextFloat() * 0.42f),
                w * 0.022f, w * 0.009f, 5, if (it % 2 == 0) rgb(0xFFFFCA3A) else Color.WHITE
            )
        }
    }

    private fun drawSmilingRocket(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawStars(canvas, w, h, rng, 60, 0.9f)
        // Friendly crescent moon in corner
        canvas.drawCircle(w * 0.18f, h * 0.20f, w * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFE66D) })
        canvas.drawCircle(w * 0.22f, h * 0.18f, w * 0.08f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x5E60CE) })

        // Rocket tilted slightly upward-right
        canvas.save()
        canvas.rotate(24f, w * 0.52f, h * 0.50f)
        val cx = w * 0.52f
        val cy = h * 0.50f
        // Exhaust flame
        val flame = Path().apply {
            moveTo(cx - w * 0.07f, cy + h * 0.18f)
            quadTo(cx, cy + h * 0.42f, cx + w * 0.07f, cy + h * 0.18f)
            close()
        }
        canvas.drawPath(flame, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx, cy + h * 0.18f, cx, cy + h * 0.40f, Color.WHITE, rgb(0xFF5400), Shader.TileMode.CLAMP)
        })
        // Fins
        val finL = Path().apply { moveTo(cx - w * 0.11f, cy + h * 0.06f); lineTo(cx - w * 0.22f, cy + h * 0.22f); lineTo(cx - w * 0.08f, cy + h * 0.18f); close() }
        val finR = Path().apply { moveTo(cx + w * 0.11f, cy + h * 0.06f); lineTo(cx + w * 0.22f, cy + h * 0.22f); lineTo(cx + w * 0.08f, cy + h * 0.18f); close() }
        val finPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) }
        canvas.drawPath(finL, finPaint)
        canvas.drawPath(finR, finPaint)
        // Body
        canvas.drawOval(cx - w * 0.12f, cy - h * 0.24f, cx + w * 0.12f, cy + h * 0.22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        // Nose cone
        val nose = Path().apply {
            moveTo(cx, cy - h * 0.27f)
            quadTo(cx - w * 0.10f, cy - h * 0.15f, cx - w * 0.095f, cy - h * 0.09f)
            lineTo(cx + w * 0.095f, cy - h * 0.09f)
            quadTo(cx + w * 0.10f, cy - h * 0.15f, cx, cy - h * 0.27f)
            close()
        }
        canvas.drawPath(nose, finPaint)
        // Cute round porthole window
        canvas.drawCircle(cx, cy - h * 0.01f, w * 0.062f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x48CAE4) })
        canvas.drawCircle(cx, cy - h * 0.01f, w * 0.062f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.012f; color = rgb(accent) })
        canvas.restore()

        // Cute planet bottom-right
        canvas.drawCircle(w * 0.82f, h * 0.80f, w * 0.12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF8FAB) })
        canvas.drawOval(w * 0.66f, h * 0.77f, w * 0.98f, h * 0.85f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = w * 0.018f; color = rgb(0xFFD166)
        })
    }

    private fun drawRainbowIsland(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        // Giant bright rainbow arc
        val rColors = intArrayOf(rgb(0xFF595E), rgb(0xFFFF924C), rgb(0xFFFFCA3A), rgb(0xFF8AC926), rgb(0xFF1982C4), rgb(0xFF6A4C93))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.036f }
        rColors.forEachIndexed { idx, col ->
            paint.color = col
            val inset = idx * w * 0.036f
            canvas.drawArc(RectF(w * 0.04f + inset, h * 0.16f + inset, w * 0.96f - inset, h * 0.98f - inset), 180f, 180f, false, paint)
        }
        // Floating grassy island
        val islandBase = Path().apply {
            moveTo(w * 0.22f, h * 0.60f)
            lineTo(w * 0.78f, h * 0.60f)
            lineTo(w * 0.60f, h * 0.82f)
            lineTo(w * 0.50f, h * 0.89f)
            lineTo(w * 0.36f, h * 0.78f)
            close()
        }
        canvas.drawPath(islandBase, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x8D6E63) })
        canvas.drawOval(w * 0.20f, h * 0.53f, w * 0.80f, h * 0.66f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x52B788) })

        // Cute tiny house + colorful lollipop trees
        canvas.drawRoundRect(w * 0.42f, h * 0.45f, w * 0.58f, h * 0.58f, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF3D6) })
        val roof = Path().apply { moveTo(w * 0.50f, h * 0.37f); lineTo(w * 0.39f, h * 0.46f); lineTo(w * 0.61f, h * 0.46f); close() }
        canvas.drawPath(roof, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })

        listOf(0.30f to 0xFFFF8FAB, 0.70f to 0xFF00BBF9).forEach { (tx, col) ->
            canvas.drawRect(w * tx - w * 0.012f, h * 0.48f, w * tx + w * 0.012f, h * 0.57f, Paint().apply { color = rgb(0x6D4C41) })
            canvas.drawCircle(w * tx, h * 0.45f, w * 0.065f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(col.toInt()) })
        }

        // Fluffy base clouds
        ArtHelpers.drawFluffyCloud(canvas, w * 0.22f, h * 0.88f, w * 0.42f, Color.WHITE, argb(75, 0x90CAF9))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.78f, h * 0.86f, w * 0.40f, Color.WHITE, argb(75, 0x90CAF9))
        repeat(6) {
            ArtHelpers.drawHeart(canvas, w * (0.14f + rng.nextFloat() * 0.72f), h * (0.12f + rng.nextFloat() * 0.22f), w * 0.02f, argb(180, accent))
        }
    }
}
