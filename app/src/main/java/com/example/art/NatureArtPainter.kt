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
import kotlin.math.sin
import kotlin.random.Random

internal object NatureArtPainter {

    private data class Palette(
        val skyTop: Long,
        val skyMid: Long,
        val skyHorizon: Long,
        val sun: Long,
        val mtnFar: Long,
        val mtnNear: Long,
        val waterTop: Long,
        val waterBot: Long,
        val foliage: Long,
        val foliageAccent: Long,
    )

    private val palettes = listOf(
        Palette(0xFF1D4E89, 0xFF5FA8D3, 0xFFFFB58A, 0xFFFFF2B2, 0xFF3E6B89, 0xFF1D4359, 0xFF168AAD, 0xFF0B4F6C, 0xFF1B5E3F, 0xFFE76F51),
        Palette(0xFF3D70B2, 0xFF9AC8EB, 0xFFFFD8E4, 0xFFFFF8E8, 0xFF6B7EB0, 0xFF42527C, 0xFF3A8FB7, 0xFF1E4F7A, 0xFFFF8FAB, 0xFFFFB7C5),
        Palette(0xFF081B33, 0xFF0F3D5E, 0xFF28D8A1, 0xFFD9FFF5, 0xFF14364E, 0xFF0C2233, 0xFF0B2E45, 0xFF071A29, 0xFF0E402D, 0xFF52F2C2),
        Palette(0xFF2B6777, 0xFF66B2B2, 0xFFD8F3DC, 0xFFFFFFFF, 0xFF2D6A4F, 0xFF1B4332, 0xFF168AAD, 0xFF184E77, 0xFF40916C, 0xFF95D5B2),
        Palette(0xFF5B1E31, 0xFFBF4E30, 0xFFF7B267, 0xFFFFF1A8, 0xFF6D2E46, 0xFF3B1A2B, 0xFF9B3D2C, 0xFF3D1924, 0xFFD95D39, 0xFFF4A261),
    )

    fun draw(canvas: Canvas, w: Float, h: Float, variant: Int, seed: Long) {
        val rng = Random(seed)
        val p = palettes[variant % palettes.size]
        when (variant % 5) {
            0 -> drawAlpineLake(canvas, w, h, p, rng, variant)
            1 -> drawSakuraValley(canvas, w, h, p, rng, variant)
            2 -> drawAuroraForest(canvas, w, h, p, rng, variant)
            3 -> drawWaterfallCanyon(canvas, w, h, p, rng, variant)
            else -> drawSunsetCoastOrDesert(canvas, w, h, p, rng, variant)
        }
        ArtHelpers.drawSoftVignette(canvas, w, h, 42)
    }

    private fun drawAlpineLake(canvas: Canvas, w: Float, h: Float, p: Palette, rng: Random, variant: Int) {
        ArtHelpers.skyGradient(canvas, w, h * 0.62f, intArrayOf(rgb(p.skyTop), rgb(p.skyMid), rgb(p.skyHorizon)))
        val sunX = w * (0.28f + (variant % 4) * 0.16f)
        val sunY = h * 0.31f
        ArtHelpers.drawRadialGlow(canvas, sunX, sunY, w * 0.35f, argb(190, p.sun))
        canvas.drawCircle(sunX, sunY, w * 0.085f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.sun) })

        // Clouds
        repeat(4) { i ->
            val cx = w * (0.14f + i * 0.26f) + rng.nextFloat() * w * 0.06f
            val cy = h * (0.14f + rng.nextFloat() * 0.16f)
            ArtHelpers.drawFluffyCloud(canvas, cx, cy, w * (0.22f + rng.nextFloat() * 0.1f), argb(215, 0xFFF3E6), argb(95, p.skyHorizon))
        }

        // Far + near mountains
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.60f, h * 0.28f, 9, rgb(p.mtnFar), rgb(p.skyHorizon), rng, argb(215, 0xFFFFFF))
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.62f, h * 0.22f, 7, rgb(p.mtnNear), rgb(p.mtnFar), rng, argb(240, 0xFFF7F0))

        // Reflective lake
        val waterTop = h * 0.61f
        val waterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, waterTop, 0f, h, rgb(p.waterTop), rgb(p.waterBot), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, waterTop, w, h, waterPaint)
        // Shimmering sun reflection ripples
        val ripPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0..22) {
            val ry = waterTop + i * (h - waterTop) / 22f
            val rw = w * (0.04f + i * 0.014f) * (0.6f + rng.nextFloat() * 0.6f)
            ripPaint.color = argb(150 - i * 4, p.sun)
            canvas.drawRoundRect(sunX - rw, ry, sunX + rw, ry + h * 0.008f, 8f, 8f, ripPaint)
        }

        // Pine shore left and right
        val bankPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.foliage) }
        val bank = Path().apply {
            moveTo(0f, h * 0.66f)
            quadTo(w * 0.28f, h * 0.72f, w * 0.42f, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(bank, bankPaint)
        for (i in 0..6) {
            ArtHelpers.drawPineTree(canvas, w * (0.03f + i * 0.048f), h * (0.68f + (i % 3) * 0.05f), h * (0.14f + rng.nextFloat() * 0.1f), rgb(p.foliage), rgb(p.mtnNear))
        }
        // Foreground wildflowers
        val flowerColors = intArrayOf(rgb(p.foliageAccent), 0xFFFFD166.toInt(), 0xFFC77DFF.toInt(), 0xFFFFFFFF.toInt())
        repeat(26) {
            val fx = rng.nextFloat() * w * 0.95f
            val fy = h * (0.82f + rng.nextFloat() * 0.16f)
            canvas.drawCircle(fx, fy, w * (0.01f + rng.nextFloat() * 0.012f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = flowerColors[rng.nextInt(flowerColors.size)]
            })
        }
    }

    private fun drawSakuraValley(canvas: Canvas, w: Float, h: Float, p: Palette, rng: Random, variant: Int) {
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(p.skyTop), rgb(p.skyMid), rgb(p.skyHorizon)))
        ArtHelpers.drawRadialGlow(canvas, w * 0.72f, h * 0.24f, w * 0.34f, argb(200, p.sun))
        canvas.drawCircle(w * 0.72f, h * 0.24f, w * 0.09f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.sun) })

        // Distant hills & Fuji-like peak
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.62f, h * 0.22f, 8, rgb(p.mtnFar), rgb(p.skyHorizon), rng, argb(225, 0xFFF2F6))

        // Curved winding river
        val riverPath = Path().apply {
            moveTo(w * 0.48f, h * 0.56f)
            cubicTo(w * 0.25f, h * 0.68f, w * 0.75f, h * 0.80f, w * 0.42f, h)
            lineTo(w * 0.78f, h)
            cubicTo(w * 0.92f, h * 0.82f, w * 0.45f, h * 0.68f, w * 0.58f, h * 0.56f)
            close()
        }
        val meadow = Path().apply {
            moveTo(0f, h * 0.57f)
            quadTo(w * 0.5f, h * 0.53f, w, h * 0.59f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        canvas.drawPath(meadow, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x4CA968) })
        canvas.drawPath(riverPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.56f, 0f, h, rgb(p.waterTop), rgb(p.waterBot), Shader.TileMode.CLAMP)
        })

        // Sakura tree trunks & blooming canopies
        val trunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x4B322A); strokeWidth = w * 0.032f; strokeCap = Paint.Cap.ROUND }
        canvas.drawLine(w * 0.10f, h * 0.95f, w * 0.22f, h * 0.42f, trunkPaint)
        canvas.drawLine(w * 0.92f, h * 0.95f, w * 0.78f, h * 0.48f, trunkPaint)
        val pinkShades = intArrayOf(rgb(0xFF7AA2), rgb(0xFFA6C1), rgb(0xFFFFD6E0), rgb(p.foliageAccent))
        repeat(42) {
            val left = it < 24
            val bx = if (left) w * (0.04f + rng.nextFloat() * 0.42f) else w * (0.58f + rng.nextFloat() * 0.40f)
            val by = h * (0.12f + rng.nextFloat() * 0.36f)
            val br = w * (0.055f + rng.nextFloat() * 0.065f)
            canvas.drawCircle(bx, by, br, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pinkShades[rng.nextInt(pinkShades.size)] })
        }
        // Floating petals
        repeat(36) {
            val px = rng.nextFloat() * w
            val py = rng.nextFloat() * h
            canvas.save()
            canvas.rotate(rng.nextFloat() * 180f, px, py)
            canvas.drawOval(px - w * 0.012f, py - h * 0.005f, px + w * 0.012f, py + h * 0.005f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = argb(210, 0xFFD6E0)
            })
            canvas.restore()
        }
    }

    private fun drawAuroraForest(canvas: Canvas, w: Float, h: Float, p: Palette, rng: Random, variant: Int) {
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(0x051024), rgb(p.skyTop), rgb(p.skyMid)))
        ArtHelpers.drawStars(canvas, w, h, rng, 70, 0.58f)

        // Glowing crescent moon
        val mx = w * (0.25f + (variant % 3) * 0.25f)
        val my = h * 0.19f
        ArtHelpers.drawRadialGlow(canvas, mx, my, w * 0.22f, argb(110, 0xD9FFF5))
        canvas.drawCircle(mx, my, w * 0.065f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF6D6) })
        canvas.drawCircle(mx + w * 0.025f, my - h * 0.012f, w * 0.058f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x091A33) })

        // Flowing Aurora ribbons
        val ribbonColors = intArrayOf(argb(145, 0x2AF598), argb(120, 0x00C6FF), argb(110, 0xA855F7))
        for (r in 0..2) {
            val path = Path()
            val yStart = h * (0.20f + r * 0.09f)
            path.moveTo(0f, yStart)
            for (step in 1..12) {
                val x = w * step / 12f
                val y = yStart + sin(step * 0.7f + r * 1.6f + variant) * h * 0.065f
                path.lineTo(x, y)
            }
            for (step in 12 downTo 0) {
                val x = w * step / 12f
                val y = yStart + sin(step * 0.7f + r * 1.6f + variant) * h * 0.065f - h * 0.11f
                path.lineTo(x, y)
            }
            path.close()
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ribbonColors[r % ribbonColors.size] })
        }

        // Snowy mountains + lake + pines
        ArtHelpers.drawMountainRange(canvas, w, h, h * 0.65f, h * 0.23f, 8, rgb(p.mtnFar), rgb(0x0B1E30), rng, argb(180, 0xA8FFF0))
        canvas.drawRect(0f, h * 0.64f, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.64f, 0f, h, argb(255, p.waterTop), argb(255, 0x040E1A), Shader.TileMode.CLAMP)
        })
        // Aurora reflection shimmer
        for (i in 0..16) {
            val rx = w * (0.12f + i * 0.05f)
            val ry = h * (0.68f + rng.nextFloat() * 0.22f)
            canvas.drawRoundRect(rx, ry, rx + w * 0.12f, ry + h * 0.01f, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = argb(85, if (i % 2 == 0) 0x2AF598 else 0x56CCF2)
            })
        }
        // Silhouette pines flanking sides
        for (i in 0..10) {
            val px = if (i < 5) w * (i * 0.065f) else w * (0.72f + (i - 5) * 0.065f)
            ArtHelpers.drawPineTree(canvas, px, h * 0.96f, h * (0.24f + rng.nextFloat() * 0.16f), rgb(0x071A1E), rgb(0x0D3338))
        }
    }

    private fun drawWaterfallCanyon(canvas: Canvas, w: Float, h: Float, p: Palette, rng: Random, variant: Int) {
        ArtHelpers.skyGradient(canvas, w, h * 0.5f, intArrayOf(rgb(p.skyTop), rgb(p.skyMid), rgb(p.skyHorizon)))
        ArtHelpers.drawRadialGlow(canvas, w * 0.5f, h * 0.26f, w * 0.36f, argb(210, p.sun))

        // Canyon cliffs
        val leftCliff = Path().apply {
            moveTo(0f, h * 0.18f); lineTo(w * 0.36f, h * 0.30f); lineTo(w * 0.40f, h); lineTo(0f, h); close()
        }
        val rightCliff = Path().apply {
            moveTo(w, h * 0.14f); lineTo(w * 0.62f, h * 0.29f); lineTo(w * 0.58f, h); lineTo(w, h); close()
        }
        canvas.drawPath(leftCliff, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.mtnNear) })
        canvas.drawPath(rightCliff, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.mtnFar) })

        // Cascading waterfall ribbons
        val fallsPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.29f, 0f, h * 0.78f, Color.WHITE, rgb(0x72EFDD), Shader.TileMode.CLAMP)
        }
        canvas.drawRect(w * 0.37f, h * 0.29f, w * 0.61f, h * 0.78f, fallsPaint)
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(180, 0xFFFFFF); strokeWidth = w * 0.012f }
        for (i in 0..7) {
            val sx = w * (0.39f + i * 0.028f)
            canvas.drawLine(sx, h * 0.30f, sx, h * (0.62f + rng.nextFloat() * 0.16f), streakPaint)
        }

        // Plunge pool & mist
        canvas.drawRect(0f, h * 0.74f, w, h, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.74f, 0f, h, rgb(0x48CAE4), rgb(p.waterBot), Shader.TileMode.CLAMP)
        })
        repeat(10) {
            ArtHelpers.drawRadialGlow(
                canvas,
                w * (0.32f + rng.nextFloat() * 0.36f),
                h * (0.72f + rng.nextFloat() * 0.07f),
                w * 0.12f,
                argb(140, 0xFFFFFF),
            )
        }

        // Rainbow arc over mist
        val rainbowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.016f }
        val rColors = intArrayOf(0x88FF595E.toInt(), 0x88FFCA3A.toInt(), 0x888AC926.toInt(), 0x881982C4.toInt())
        val rect = RectF(w * 0.20f, h * 0.42f, w * 0.80f, h * 0.96f)
        rColors.forEachIndexed { idx, col ->
            rainbowPaint.color = col
            val inset = idx * w * 0.016f
            canvas.drawArc(RectF(rect.left + inset, rect.top + inset, rect.right - inset, rect.bottom - inset), 205f, 130f, false, rainbowPaint)
        }

        // Lush hanging vines
        val foliagePaint = Paint(Paint.ANTI_ALIAS_FLAG)
        repeat(18) {
            val sideLeft = it % 2 == 0
            val fx = if (sideLeft) rng.nextFloat() * w * 0.34f else w * (0.66f + rng.nextFloat() * 0.34f)
            val fy = h * (0.12f + rng.nextFloat() * 0.42f)
            foliagePaint.color = if (it % 3 == 0) rgb(p.foliageAccent) else rgb(p.foliage)
            canvas.drawCircle(fx, fy, w * (0.04f + rng.nextFloat() * 0.05f), foliagePaint)
        }
    }

    private fun drawSunsetCoastOrDesert(canvas: Canvas, w: Float, h: Float, p: Palette, rng: Random, variant: Int) {
        ArtHelpers.skyGradient(canvas, w, h * 0.65f, intArrayOf(rgb(p.skyTop), rgb(p.skyMid), rgb(p.skyHorizon)))
        val sunX = w * 0.5f
        val sunY = h * (0.38f + (variant % 3) * 0.05f)
        ArtHelpers.drawRadialGlow(canvas, sunX, sunY, w * 0.48f, argb(215, p.sun))
        canvas.drawCircle(sunX, sunY, w * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(p.sun) })

        // Layered sweeping dunes / hills
        val duneColors = intArrayOf(rgb(p.foliageAccent), rgb(p.mtnFar), rgb(p.mtnNear), rgb(0x3D1E2E))
        for (layer in 0..3) {
            val yBase = h * (0.58f + layer * 0.10f)
            val path = Path().apply {
                moveTo(0f, h)
                lineTo(0f, yBase)
                cubicTo(
                    w * (0.28f + layer * 0.05f), yBase - h * (0.09f - layer * 0.01f),
                    w * (0.68f - layer * 0.04f), yBase + h * 0.08f,
                    w, yBase - h * 0.03f
                )
                lineTo(w, h)
                close()
            }
            canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = duneColors[layer] })
        }

        // Palm tree silhouettes
        val trunk = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x22101A); strokeWidth = w * 0.024f; strokeCap = Paint.Cap.ROUND }
        val px = w * 0.22f
        val py = h * 0.88f
        val topX = w * 0.30f
        val topY = h * 0.42f
        val stem = Path().apply { moveTo(px, py); quadTo(w * 0.18f, h * 0.62f, topX, topY) }
        trunk.style = Paint.Style.STROKE
        canvas.drawPath(stem, trunk)
        for (a in 0..6) {
            val angle = Math.toRadians((-165 + a * 34).toDouble())
            val lx = topX + kotlin.math.cos(angle).toFloat() * w * 0.18f
            val ly = topY + kotlin.math.sin(angle).toFloat() * h * 0.13f + h * 0.04f
            val leaf = Path().apply {
                moveTo(topX, topY)
                quadTo((topX + lx) / 2f, topY - h * 0.05f, lx, ly)
                quadTo((topX + lx) / 2f, topY + h * 0.01f, topX, topY)
                close()
            }
            canvas.drawPath(leaf, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1F0F18) })
        }

        // Flying birds in golden sky
        val birdPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(200, 0x2B1626); strokeWidth = w * 0.008f; style = Paint.Style.STROKE }
        repeat(5) { i ->
            val bx = w * (0.58f + i * 0.07f)
            val by = h * (0.18f + (i % 2) * 0.06f + rng.nextFloat() * 0.04f)
            val bs = w * 0.022f
            val bird = Path().apply {
                moveTo(bx - bs, by)
                quadTo(bx - bs * 0.4f, by - bs * 0.6f, bx, by)
                quadTo(bx + bs * 0.4f, by - bs * 0.6f, bx + bs, by)
            }
            canvas.drawPath(bird, birdPaint)
        }
    }
}
