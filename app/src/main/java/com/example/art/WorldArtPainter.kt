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

internal object WorldArtPainter {

    private val palettes = listOf(
        Triple(0xFF1D4E89, 0xFFFFB770, 0xFF2B2D42),
        Triple(0xFF3A86FF, 0xFFFFBE0B, 0xFFD90429),
        Triple(0xFFFFD6E0, 0xFFFFF3E6, 0xFF4361EE),
        Triple(0xFF0B3954, 0xFF087E8B, 0xFFFF5A5F),
        Triple(0xFF240046, 0xFFE0AAFF, 0xFFFF9E00),
    )

    fun draw(canvas: Canvas, w: Float, h: Float, variant: Int, seed: Long) {
        val rng = Random(seed)
        val (skyTop, skyBot, accent) = palettes[variant % palettes.size]
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(skyTop), rgb(skyBot)))

        when (variant % 5) {
            0 -> drawEiffelSunset(canvas, w, h, accent, rng)
            1 -> drawGoldenTramStreet(canvas, w, h, accent, rng)
            2 -> drawMacaronsBowl(canvas, w, h, rng)
            3 -> drawJapanesePagoda(canvas, w, h, accent, rng)
            else -> drawStainedGlassMandala(canvas, w, h, skyTop, accent)
        }
        ArtHelpers.drawSoftVignette(canvas, w, h, 36)
    }

    private fun drawEiffelSunset(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.58f, w * 0.48f, argb(210, 0xFFE699))
        canvas.drawCircle(w * 0.50f, h * 0.58f, w * 0.16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF3C4) })
        ArtHelpers.drawFluffyCloud(canvas, w * 0.24f, h * 0.22f, w * 0.28f, argb(200, 0xFFE8D6), argb(80, 0xFF9F68))
        ArtHelpers.drawFluffyCloud(canvas, w * 0.78f, h * 0.30f, w * 0.25f, argb(200, 0xFFE8D6), argb(80, 0xFF9F68))

        // Eiffel tower silhouette with layered lattice bars
        val towerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) }
        val tower = Path().apply {
            moveTo(w * 0.50f, h * 0.08f)
            lineTo(w * 0.535f, h * 0.44f)
            lineTo(w * 0.58f, h * 0.63f)
            quadTo(w * 0.63f, h * 0.84f, w * 0.74f, h * 0.94f)
            lineTo(w * 0.60f, h * 0.94f)
            quadTo(w * 0.50f, h * 0.72f, w * 0.40f, h * 0.94f)
            lineTo(w * 0.26f, h * 0.94f)
            quadTo(w * 0.37f, h * 0.84f, w * 0.42f, h * 0.63f)
            lineTo(w * 0.465f, h * 0.44f)
            close()
        }
        canvas.drawPath(tower, towerPaint)
        // Viewing decks
        canvas.drawRect(w * 0.40f, h * 0.61f, w * 0.60f, h * 0.64f, towerPaint)
        canvas.drawRect(w * 0.44f, h * 0.42f, w * 0.56f, h * 0.445f, towerPaint)
        // Sparkling warm lights on tower
        repeat(16) {
            ArtHelpers.drawRadialGlow(
                canvas,
                w * (0.45f + rng.nextFloat() * 0.10f),
                h * (0.28f + rng.nextFloat() * 0.55f),
                w * 0.024f,
                argb(200, 0xFFFFD166.toInt()),
            )
        }
        // Foreground park trees
        canvas.drawOval(-w * 0.12f, h * 0.78f, w * 0.34f, h * 1.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1B3B2B) })
        canvas.drawOval(w * 0.66f, h * 0.76f, w * 1.12f, h * 1.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1B3B2B) })
    }

    private fun drawGoldenTramStreet(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        // Charming colorful European townhouses on left and right
        val houseColors = intArrayOf(rgb(0xFF9F68), rgb(0xFFE66D), rgb(0xFF6B6B), rgb(0x8AC926), rgb(0x72EFDD))
        for (i in 0..2) {
            val lw = w * 0.28f
            canvas.drawRect(0f, h * (0.10f + i * 0.08f), lw - i * w * 0.05f, h * 0.78f, Paint().apply { color = houseColors[i % houseColors.size] })
            canvas.drawRect(w - lw + i * w * 0.05f, h * (0.08f + i * 0.08f), w, h * 0.78f, Paint().apply { color = houseColors[(i + 2) % houseColors.size] })
        }
        // Perspective cobblestone road + tracks
        val road = Path().apply {
            moveTo(w * 0.35f, h * 0.45f)
            lineTo(w * 0.65f, h * 0.45f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(road, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x525B6B) })
        val rail = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xCFD8DC); strokeWidth = w * 0.01f }
        canvas.drawLine(w * 0.44f, h * 0.48f, w * 0.24f, h, rail)
        canvas.drawLine(w * 0.56f, h * 0.48f, w * 0.76f, h, rail)

        // Bright golden-yellow vintage tram in center
        canvas.drawRoundRect(w * 0.26f, h * 0.28f, w * 0.74f, h * 0.80f, w * 0.05f, w * 0.05f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFD166) })
        canvas.drawRoundRect(w * 0.26f, h * 0.52f, w * 0.74f, h * 0.78f, w * 0.03f, w * 0.03f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
        // Windows
        for (col in 0..2) {
            val wx = w * (0.30f + col * 0.14f)
            canvas.drawRoundRect(wx, h * 0.34f, wx + w * 0.11f, h * 0.50f, 10f, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xDFF6FF) })
        }
        // Bright glowing headlight
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.69f, w * 0.15f, argb(200, 0xFFFFF5B8.toInt()))
        canvas.drawCircle(w * 0.50f, h * 0.69f, w * 0.042f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        // Overhead pantograph cable
        canvas.drawLine(0f, h * 0.18f, w, h * 0.18f, Paint().apply { color = rgb(0x2B2D42); strokeWidth = w * 0.008f })
    }

    private fun drawMacaronsBowl(canvas: Canvas, w: Float, h: Float, rng: Random) {
        val macColors = intArrayOf(
            rgb(0xFF4D6D), rgb(0xFFFFCA3A), rgb(0xFF00BBF9),
            rgb(0xFF8AC926), rgb(0xFFFF924C), rgb(0xFFB5179E),
            rgb(0xFF06D6A0), rgb(0xFFF15BB5),
        )
        // Pastel radial table glow
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.50f, w * 0.62f, argb(180, 0xFFFFFF))
        // Wooden bowl rim back
        canvas.drawOval(w * 0.08f, h * 0.36f, w * 0.92f, h * 0.94f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xDDA15E) })
        // Pile of vibrant macarons
        val centers = listOf(
            Triple(0.32f, 0.38f, -18f),
            Triple(0.62f, 0.34f, 15f),
            Triple(0.48f, 0.48f, -6f),
            Triple(0.24f, 0.56f, 22f),
            Triple(0.74f, 0.54f, -24f),
            Triple(0.38f, 0.68f, 10f),
            Triple(0.62f, 0.70f, -14f),
        )
        centers.forEachIndexed { idx, (mx, my, rot) ->
            canvas.save()
            canvas.translate(w * mx, h * my)
            canvas.rotate(rot)
            val col = macColors[(idx + rng.nextInt(2)) % macColors.size]
            val rx = w * 0.145f; val ry = h * 0.068f
            // Cream filling center
            canvas.drawRoundRect(-rx, -ry * 0.25f, rx, ry * 0.25f, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF8E8) })
            // Top & bottom shells
            canvas.drawOval(-rx, -ry * 1.15f, rx, -ry * 0.05f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
            canvas.drawOval(-rx, ry * 0.05f, rx, ry * 1.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = col })
            // Gloss highlight
            canvas.drawOval(-rx * 0.55f, -ry * 0.92f, rx * 0.25f, -ry * 0.58f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(115, 0xFFFFFF) })
            canvas.restore()
        }
        // Subtle bokeh sparkles
        repeat(14) {
            ArtHelpers.drawRadialGlow(canvas, rng.nextFloat() * w, rng.nextFloat() * h, w * 0.05f, argb(75, 0xFFFFFF))
        }
    }

    private fun drawJapanesePagoda(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.30f, w * 0.36f, argb(200, 0xFFE5B4))
        canvas.drawCircle(w * 0.50f, h * 0.30f, w * 0.15f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF5A5F) })
        // Five-story tiered pagoda
        val roofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1E2633) }
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) }
        for (tier in 0..3) {
            val ty = h * (0.26f + tier * 0.13f)
            val tw = w * (0.22f + tier * 0.065f)
            canvas.drawRect(w * 0.5f - tw * 0.42f, ty, w * 0.5f + tw * 0.42f, ty + h * 0.12f, wallPaint)
            val roof = Path().apply {
                moveTo(w * 0.5f - tw * 0.72f, ty + h * 0.03f)
                quadTo(w * 0.5f - tw * 0.45f, ty - h * 0.01f, w * 0.5f, ty - h * 0.03f)
                quadTo(w * 0.5f + tw * 0.45f, ty - h * 0.01f, w * 0.5f + tw * 0.72f, ty + h * 0.03f)
                lineTo(w * 0.5f + tw * 0.56f, ty + h * 0.055f)
                lineTo(w * 0.5f - tw * 0.56f, ty + h * 0.055f)
                close()
            }
            canvas.drawPath(roof, roofPaint)
        }
        // Spire
        canvas.drawRect(w * 0.492f, h * 0.10f, w * 0.508f, h * 0.25f, roofPaint)
        // Curved red bridge foreground
        canvas.drawRect(0f, h * 0.78f, w, h, Paint().apply { color = rgb(0x153B50) })
        val bridge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xD62828); style = Paint.Style.STROKE; strokeWidth = w * 0.032f }
        canvas.drawArc(RectF(w * 0.08f, h * 0.68f, w * 0.92f, h * 1.15f), 200f, 140f, false, bridge)
        // Sakura petals
        repeat(20) {
            canvas.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h, w * 0.012f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(200, 0xFFB7C5) })
        }
    }

    private fun drawStainedGlassMandala(canvas: Canvas, w: Float, h: Float, baseHex: Long, accent: Long) {
        val cx = w * 0.50f
        val cy = h * 0.50f
        val unit = kotlin.math.min(w, h)
        val colors = intArrayOf(rgb(accent), rgb(0xFFFFCA3A), rgb(0xFF00BBF9), rgb(0xFFFF595E), rgb(0xFF8AC926), rgb(baseHex))
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = unit * 0.01f; color = rgb(0x1A1B26) }
        // Decorative glowing corner rosettes for wide 2:1 canvases
        if (w > h * 1.3f) {
            ArtHelpers.drawRadialGlow(canvas, w * 0.16f, cy, unit * 0.45f, argb(140, accent))
            ArtHelpers.drawRadialGlow(canvas, w * 0.84f, cy, unit * 0.45f, argb(140, 0xFFFFCA3A))
            for (side in listOf(0.14f, 0.86f)) {
                val sx = w * side
                for (i in 0 until 12) {
                    val a = 2 * Math.PI * i / 12
                    val px = sx + (unit * 0.24f * cos(a)).toFloat()
                    val py = cy + (unit * 0.24f * sin(a)).toFloat()
                    canvas.save()
                    canvas.translate(px, py)
                    canvas.rotate(Math.toDegrees(a).toFloat() + 90f)
                    val pCol = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors[(i + 1) % colors.size] }
                    canvas.drawOval(-unit * 0.042f, -unit * 0.09f, unit * 0.042f, unit * 0.09f, pCol)
                    canvas.drawOval(-unit * 0.042f, -unit * 0.09f, unit * 0.042f, unit * 0.09f, stroke)
                    canvas.restore()
                }
                canvas.drawCircle(sx, cy, unit * 0.075f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFFFE66D) })
                canvas.drawCircle(sx, cy, unit * 0.075f, stroke)
            }
        }
        // Concentric geometric petals
        for (ring in 5 downTo 1) {
            val r = unit * (0.09f * ring)
            val petals = 8 + ring * 2
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colors[ring % colors.size] }
            for (i in 0 until petals) {
                val a = (2 * Math.PI * i / petals)
                val px = cx + (r * cos(a)).toFloat()
                val py = cy + (r * sin(a)).toFloat()
                canvas.save()
                canvas.translate(px, py)
                canvas.rotate(Math.toDegrees(a).toFloat() + 90f)
                canvas.drawOval(-unit * 0.055f, -unit * 0.11f, unit * 0.055f, unit * 0.11f, fill)
                canvas.drawOval(-unit * 0.055f, -unit * 0.11f, unit * 0.055f, unit * 0.11f, stroke)
                canvas.restore()
            }
        }
        // Central luminous rosette
        canvas.drawCircle(cx, cy, unit * 0.095f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx - 40f, cy - 40f, cx + 40f, cy + 40f, Color.WHITE, rgb(0xFFFFCA3A), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, cy, unit * 0.095f, stroke)
    }
}
