package com.example.art

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import com.example.art.ArtHelpers.argb
import com.example.art.ArtHelpers.rgb
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal object AnimalsArtPainter {

    private val palettes = listOf(
        Triple(0xFF1E3A5F, 0xFF3E7CB1, 0xFFF4A261),
        Triple(0xFF0A4D68, 0xFF088395, 0xFFFF6B6B),
        Triple(0xFF2D6A4F, 0xFF74C69D, 0xFFFFB703),
        Triple(0xFF3C096C, 0xFF7B2CBF, 0xFF00F5D4),
        Triple(0xFF6B2D5C, 0xFFE07A5F, 0xFFF2CC8F),
    )

    fun draw(canvas: Canvas, w: Float, h: Float, variant: Int, seed: Long) {
        val rng = Random(seed)
        val (bgTop, bgBot, accent) = palettes[variant % palettes.size]
        ArtHelpers.skyGradient(canvas, w, h, intArrayOf(rgb(bgTop), rgb(bgBot)))

        when (variant % 5) {
            0 -> drawSnowyOwl(canvas, w, h, accent, rng)
            1 -> drawKoiLotusPond(canvas, w, h, accent, rng)
            2 -> drawMonarchButterfly(canvas, w, h, accent, rng)
            3 -> drawGlowingFox(canvas, w, h, accent, rng)
            else -> drawPeacockPlumes(canvas, w, h, accent, rng)
        }
        ArtHelpers.drawSoftVignette(canvas, w, h, 38)
    }

    private fun drawSnowyOwl(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawStars(canvas, w, h, rng, 55, 0.7f)
        ArtHelpers.drawRadialGlow(canvas, w * 0.5f, h * 0.44f, w * 0.42f, argb(110, 0xFFF8D6))
        // Branch
        canvas.drawRoundRect(-w * 0.05f, h * 0.78f, w * 1.05f, h * 0.85f, 20f, 20f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x3D2618) })
        // Owl body
        canvas.drawOval(w * 0.25f, h * 0.34f, w * 0.75f, h * 0.88f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xF6F4EE) })
        // Wing curves
        val wingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xDDD6C8) }
        canvas.drawOval(w * 0.20f, h * 0.42f, w * 0.40f, h * 0.82f, wingPaint)
        canvas.drawOval(w * 0.60f, h * 0.42f, w * 0.80f, h * 0.82f, wingPaint)
        // Chest feather speckles
        val specPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x9D8F7F) }
        for (r in 0..4) for (c in 0..3) {
            canvas.drawArc(
                w * (0.34f + c * 0.085f), h * (0.56f + r * 0.055f),
                w * (0.40f + c * 0.085f), h * (0.60f + r * 0.055f),
                0f, 180f, false, specPaint
            )
        }
        // Head + ear tufts
        canvas.drawCircle(w * 0.50f, h * 0.32f, w * 0.19f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFFDF7) })
        // Big glowing golden eyes
        listOf(0.42f, 0.58f).forEach { ex ->
            canvas.drawCircle(w * ex, h * 0.32f, w * 0.068f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xE8DEC8) })
            canvas.drawCircle(w * ex, h * 0.32f, w * 0.050f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
            canvas.drawCircle(w * ex, h * 0.32f, w * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK })
            canvas.drawCircle(w * ex - w * 0.012f, h * 0.305f, w * 0.011f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
        }
        // Beak
        val beak = Path().apply {
            moveTo(w * 0.46f, h * 0.355f)
            lineTo(w * 0.54f, h * 0.355f)
            lineTo(w * 0.50f, h * 0.42f)
            close()
        }
        canvas.drawPath(beak, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x3D352E) })
    }

    private fun drawKoiLotusPond(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        // Water ripple rings
        val ripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.008f; color = argb(65, 0xFFFFFF) }
        repeat(4) {
            canvas.drawCircle(w * 0.50f, h * 0.50f, w * (0.18f + it * 0.11f), ripPaint)
        }
        // Lily pads
        listOf(Triple(0.18f, 0.24f, 0.13f), Triple(0.84f, 0.72f, 0.15f), Triple(0.15f, 0.78f, 0.11f), Triple(0.82f, 0.22f, 0.10f)).forEach { (lx, ly, lr) ->
            canvas.drawArc(w * (lx - lr), h * (ly - lr), w * (lx + lr), h * (ly + lr), 25f, 320f, true, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x2D8A68) })
        }
        // Pair of swirling Koi fish (yin-yang flow)
        listOf(Triple(0.38f, 0.36f, accent) to -35f, Triple(0.62f, 0.64f, 0xFFFFFFL) to 145f).forEach { (info, deg) ->
            val (kx, ky, col) = info
            canvas.save()
            canvas.rotate(deg, w * kx, h * ky)
            // Tail
            val tail = Path().apply {
                moveTo(w * kx, h * (ky + 0.15f))
                lineTo(w * (kx - 0.10f), h * (ky + 0.26f))
                lineTo(w * (kx + 0.10f), h * (ky + 0.26f))
                close()
            }
            canvas.drawPath(tail, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = argb(200, col) })
            // Body
            canvas.drawOval(w * (kx - 0.085f), h * (ky - 0.16f), w * (kx + 0.085f), h * (ky + 0.16f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(col) })
            // Koi spots
            canvas.drawCircle(w * (kx - 0.02f), h * (ky - 0.06f), w * 0.036f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = if (col == 0xFFFFFFL) rgb(accent) else Color.WHITE })
            canvas.drawCircle(w * (kx + 0.02f), h * (ky + 0.04f), w * 0.028f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF5400) })
            canvas.restore()
        }
        // Blooming lotus flower
        val lx = w * 0.80f; val ly = h * 0.22f
        for (p in 0..7) {
            val a = Math.toRadians(p * 45.0)
            canvas.save()
            canvas.translate(ArtHelpers.polarX(lx, w * 0.055f, a), ArtHelpers.polarY(ly, w * 0.055f, a))
            canvas.rotate(p * 45f)
            canvas.drawOval(-w * 0.03f, -w * 0.05f, w * 0.03f, w * 0.05f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFF8FAB) })
            canvas.restore()
        }
        canvas.drawCircle(lx, ly, w * 0.026f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFD166) })
        repeat(10) {
            ArtHelpers.drawRadialGlow(canvas, rng.nextFloat() * w, rng.nextFloat() * h, w * 0.05f, argb(70, 0xFFFFFF))
        }
    }

    private fun drawMonarchButterfly(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.48f, w * 0.46f, argb(145, 0xFFF3B0))
        // Upper wings
        val wingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = w * 0.022f; color = rgb(0x1E1A18) }
        listOf(-1f, 1f).forEach { dir ->
            val upper = Path().apply {
                moveTo(w * 0.50f, h * 0.48f)
                cubicTo(w * (0.50f + dir * 0.16f), h * 0.16f, w * (0.50f + dir * 0.46f), h * 0.16f, w * (0.50f + dir * 0.40f), h * 0.46f)
                quadTo(w * (0.50f + dir * 0.24f), h * 0.54f, w * 0.50f, h * 0.48f)
                close()
            }
            val lower = Path().apply {
                moveTo(w * 0.50f, h * 0.50f)
                cubicTo(w * (0.50f + dir * 0.36f), h * 0.54f, w * (0.50f + dir * 0.34f), h * 0.84f, w * (0.50f + dir * 0.08f), h * 0.78f)
                close()
            }
            canvas.drawPath(upper, wingPaint); canvas.drawPath(upper, borderPaint)
            canvas.drawPath(lower, wingPaint); canvas.drawPath(lower, borderPaint)
            // White wing border dots
            repeat(5) { d ->
                canvas.drawCircle(w * (0.50f + dir * (0.34f - d * 0.045f)), h * (0.28f + d * 0.032f), w * 0.012f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
            }
        }
        // Butterfly body + antennae
        canvas.drawOval(w * 0.475f, h * 0.36f, w * 0.525f, h * 0.72f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1E1A18) })
        val ant = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1E1A18); strokeWidth = w * 0.008f; style = Paint.Style.STROKE }
        canvas.drawLine(w * 0.49f, h * 0.37f, w * 0.43f, h * 0.23f, ant)
        canvas.drawLine(w * 0.51f, h * 0.37f, w * 0.57f, h * 0.23f, ant)

        // Glowing pollen sparkles
        repeat(24) {
            ArtHelpers.drawRadialGlow(canvas, rng.nextFloat() * w, rng.nextFloat() * h, w * 0.035f, argb(120, 0xFFFFD166.toInt()))
        }
    }

    private fun drawGlowingFox(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        ArtHelpers.drawRadialGlow(canvas, w * 0.50f, h * 0.35f, w * 0.42f, argb(150, accent))
        // Crescent moon + forest backdrop
        canvas.drawCircle(w * 0.50f, h * 0.24f, w * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF3C4) })
        ArtHelpers.drawPineTree(canvas, w * 0.12f, h * 0.85f, h * 0.42f, rgb(0x1B1433), rgb(0x2D2052))
        ArtHelpers.drawPineTree(canvas, w * 0.88f, h * 0.85f, h * 0.42f, rgb(0x1B1433), rgb(0x2D2052))

        // Stylized geometric Fox head
        val earL = Path().apply { moveTo(w * 0.30f, h * 0.46f); lineTo(w * 0.28f, h * 0.22f); lineTo(w * 0.46f, h * 0.38f); close() }
        val earR = Path().apply { moveTo(w * 0.70f, h * 0.46f); lineTo(w * 0.72f, h * 0.22f); lineTo(w * 0.54f, h * 0.38f); close() }
        val furPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xE86A33) }
        canvas.drawPath(earL, furPaint); canvas.drawPath(earR, furPaint)
        val face = Path().apply {
            moveTo(w * 0.22f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.36f)
            lineTo(w * 0.78f, h * 0.52f)
            lineTo(w * 0.50f, h * 0.82f)
            close()
        }
        canvas.drawPath(face, furPaint)
        // White cheeks
        val cheekL = Path().apply { moveTo(w * 0.22f, h * 0.52f); lineTo(w * 0.50f, h * 0.64f); lineTo(w * 0.50f, h * 0.82f); close() }
        val cheekR = Path().apply { moveTo(w * 0.78f, h * 0.52f); lineTo(w * 0.50f, h * 0.64f); lineTo(w * 0.50f, h * 0.82f); close() }
        val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0xFFF6E9) }
        canvas.drawPath(cheekL, whitePaint); canvas.drawPath(cheekR, whitePaint)
        // Eyes + Nose
        canvas.drawCircle(w * 0.39f, h * 0.54f, w * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1B1433) })
        canvas.drawCircle(w * 0.61f, h * 0.54f, w * 0.025f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1B1433) })
        canvas.drawCircle(w * 0.50f, h * 0.78f, w * 0.036f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x1B1433) })
        // Fireflies
        repeat(16) {
            ArtHelpers.drawRadialGlow(canvas, rng.nextFloat() * w, h * (0.25f + rng.nextFloat() * 0.65f), w * 0.04f, argb(150, 0xFFFFCA3A.toInt()))
        }
    }

    private fun drawPeacockPlumes(canvas: Canvas, w: Float, h: Float, accent: Long, rng: Random) {
        val cx = w * 0.50f
        val cy = h * 0.80f
        // Radiant fanned feathers
        val count = 13
        for (i in 0 until count) {
            val angleDeg = -162f + i * (144f / (count - 1))
            val a = Math.toRadians(angleDeg.toDouble())
            val len = w * (0.48f + (if (i % 2 == 0) 0.12f else 0.04f))
            val fx = cx + (len * cos(a)).toFloat()
            val fy = cy + (len * sin(a)).toFloat()
            canvas.drawLine(cx, cy, fx, fy, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = rgb(0x00B4A0); strokeWidth = w * 0.024f; strokeCap = Paint.Cap.ROUND
            })
            // Iridescent eye feather tip
            canvas.drawCircle(fx, fy, w * 0.056f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
            canvas.drawCircle(fx, fy, w * 0.034f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x0077B6) })
            canvas.drawCircle(fx, fy, w * 0.018f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x101830) })
        }
        // Peacock body silhouette
        canvas.drawOval(w * 0.42f, h * 0.54f, w * 0.58f, h * 0.92f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(cx, h * 0.50f, cx, h * 0.92f, rgb(0x0077B6), rgb(0x03045E), Shader.TileMode.CLAMP)
        })
        canvas.drawCircle(cx, h * 0.48f, w * 0.068f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(0x0077B6) })
        // Crest
        repeat(3) { c ->
            val dx = (c - 1) * w * 0.032f
            canvas.drawLine(cx, h * 0.43f, cx + dx, h * 0.34f, Paint().apply { color = rgb(accent); strokeWidth = w * 0.008f })
            canvas.drawCircle(cx + dx, h * 0.34f, w * 0.014f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rgb(accent) })
        }
    }
}
