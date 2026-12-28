package com.example.engine

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import com.example.data.model.JigsawPiece
import kotlin.random.Random

/**
 * Generates classic interlocking jigsaw piece shapes (Bezier knobs & sockets)
 * and slices a source Bitmap into individual beveled piece Bitmaps.
 */
object JigsawPieceSlicer {

    // Normalized knob overhang relative to a single cell's side length
    const val TAB_MARGIN_RATIO = 0.24f

    fun generatePieces(
        rows: Int,
        cols: Int,
        rotationEnabled: Boolean,
        seed: Long,
    ): List<JigsawPiece> {
        val rng = Random(seed)
        // horizontalEdges[r][c] is the edge between row r-1 and row r (size (rows+1) x cols)
        val horizontalTabs = Array(rows + 1) { r ->
            IntArray(cols) {
                if (r == 0 || r == rows) 0 else if (rng.nextBoolean()) 1 else -1
            }
        }
        // verticalEdges[r][c] is the edge between col c-1 and col c (size rows x (cols+1))
        val verticalTabs = Array(rows) {
            IntArray(cols + 1) { c ->
                if (c == 0 || c == cols) 0 else if (rng.nextBoolean()) 1 else -1
            }
        }

        val pieces = ArrayList<JigsawPiece>(rows * cols)
        val order = (0 until rows * cols).shuffled(rng)
        var idx = 0
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val top = -horizontalTabs[r][c]
                val bottom = horizontalTabs[r + 1][c]
                val left = -verticalTabs[r][c]
                val right = verticalTabs[r][c + 1]
                val initialRot = if (rotationEnabled) rng.nextInt(4) else 0
                pieces.add(
                    JigsawPiece(
                        id = idx,
                        row = r,
                        col = c,
                        topTab = top,
                        rightTab = right,
                        bottomTab = bottom,
                        leftTab = left,
                        boardX = 0f,
                        boardY = 0f,
                        isPlaced = false,
                        isInTray = true,
                        rotationQuarter = initialRot,
                        zOrder = order[idx],
                    )
                )
                idx++
            }
        }
        return pieces.sortedBy { it.zOrder }
    }

    /**
     * Builds the classic interlocking jigsaw path for a single piece inside a padded rect:
     * origin of the piece body is (originX, originY), body dimensions are (cellW, cellH).
     */
    fun buildPiecePath(
        originX: Float,
        originY: Float,
        cellW: Float,
        cellH: Float,
        topTab: Int,
        rightTab: Int,
        bottomTab: Int,
        leftTab: Int,
    ): Path {
        val path = Path()
        val x0 = originX
        val y0 = originY
        val x1 = originX + cellW
        val y1 = originY + cellH

        path.moveTo(x0, y0)
        // Top edge (left -> right): outward normal points UP (dy = -1)
        appendEdge(path, x0, y0, x1, y0, topTab, cellH)
        // Right edge (top -> bottom): outward normal points RIGHT (dx = +1)
        appendEdge(path, x1, y0, x1, y1, rightTab, cellW)
        // Bottom edge (right -> left): outward normal points DOWN (dy = +1)
        appendEdge(path, x1, y1, x0, y1, bottomTab, cellH)
        // Left edge (bottom -> top): outward normal points LEFT (dx = -1)
        appendEdge(path, x0, y1, x0, y0, leftTab, cellW)
        path.close()
        return path
    }

    private fun appendEdge(
        path: Path,
        sx: Float,
        sy: Float,
        ex: Float,
        ey: Float,
        tab: Int,
        perpScale: Float,
    ) {
        if (tab == 0) {
            path.lineTo(ex, ey)
            return
        }
        val dx = ex - sx
        val dy = ey - sy
        val len = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
        // Outward normal for a clockwise screen-space rectangle: (dy / len, -dx / len)
        val nx = (dy / len) * tab * perpScale
        val ny = (-dx / len) * tab * perpScale

        fun pt(t: Float, n: Float): Pair<Float, Float> =
            (sx + dx * t + nx * n) to (sy + dy * t + ny * n)

        val p1 = pt(0.35f, 0.0f)
        val c1 = pt(0.42f, -0.02f)
        val c2 = pt(0.37f, 0.14f)
        val neckL = pt(0.36f, 0.17f)

        val c3 = pt(0.35f, 0.255f)
        val c4 = pt(0.65f, 0.255f)
        val neckR = pt(0.64f, 0.17f)

        val c5 = pt(0.63f, 0.14f)
        val c6 = pt(0.58f, -0.02f)
        val p2 = pt(0.65f, 0.0f)

        path.lineTo(p1.first, p1.second)
        path.cubicTo(c1.first, c1.second, c2.first, c2.second, neckL.first, neckL.second)
        path.cubicTo(c3.first, c3.second, c4.first, c4.second, neckR.first, neckR.second)
        path.cubicTo(c5.first, c5.second, c6.first, c6.second, p2.first, p2.second)
        path.lineTo(ex, ey)
    }

    /**
     * Slices the source bitmap into beveled RGBA bitmaps keyed by piece id.
     */
    fun sliceAllPieces(
        source: Bitmap,
        rows: Int,
        cols: Int,
        pieces: List<JigsawPiece>,
    ): Map<Int, Bitmap> {
        val cellW = source.width.toFloat() / cols
        val cellH = source.height.toFloat() / rows
        val padX = cellW * TAB_MARGIN_RATIO
        val padY = cellH * TAB_MARGIN_RATIO
        val pieceBmpW = kotlin.math.ceil(cellW + padX * 2).toInt().coerceAtLeast(16)
        val pieceBmpH = kotlin.math.ceil(cellH + padY * 2).toInt().coerceAtLeast(16)

        val result = HashMap<Int, Bitmap>(pieces.size)
        val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val srcInPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
            isFilterBitmap = true
        }
        val highlightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(135, 255, 255, 255)
            strokeWidth = (cellW * 0.032f).coerceIn(1.5f, 4f)
        }
        val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.argb(120, 20, 24, 34)
            strokeWidth = (cellW * 0.024f).coerceIn(1.2f, 3.2f)
        }

        for (piece in pieces) {
            val out = Bitmap.createBitmap(pieceBmpW, pieceBmpH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            val path = buildPiecePath(
                originX = padX,
                originY = padY,
                cellW = cellW,
                cellH = cellH,
                topTab = piece.topTab,
                rightTab = piece.rightTab,
                bottomTab = piece.bottomTab,
                leftTab = piece.leftTab,
            )

            // Mask shape
            canvas.drawPath(path, maskPaint)

            // Draw corresponding cropped region of source using SRC_IN
            val srcLeft = (piece.col * cellW - padX)
            val srcTop = (piece.row * cellH - padY)
            val srcRight = srcLeft + pieceBmpW
            val srcBottom = srcTop + pieceBmpH
            val dstRect = Rect(0, 0, pieceBmpW, pieceBmpH)
            canvas.save()
            // Shift bitmap draw by subtracting srcLeft/srcTop so out-of-bounds pixels clamp cleanly
            val srcRect = Rect(
                kotlin.math.floor(srcLeft).toInt(),
                kotlin.math.floor(srcTop).toInt(),
                kotlin.math.floor(srcRight).toInt(),
                kotlin.math.floor(srcBottom).toInt(),
            )
            canvas.drawBitmap(source, srcRect, dstRect, srcInPaint)
            canvas.restore()

            // Crisp bevel highlight + dark outer rim for physical tactile feel
            canvas.save()
            canvas.clipPath(path)
            canvas.translate(1.5f, 1.5f)
            canvas.drawPath(path, highlightPaint)
            canvas.restore()

            canvas.drawPath(path, outlinePaint)
            result[piece.id] = out
        }
        return result
    }
}
