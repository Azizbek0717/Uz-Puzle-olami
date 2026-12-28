package com.example.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.util.LruCache
import com.example.data.model.PuzzleCategory
import com.example.data.model.PuzzleLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.min

class PuzzleArtworkCache(private val context: Context) {

    private val thumbCache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private val fullCache = object : LruCache<String, Bitmap>(28 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    suspend fun getThumbnail(level: PuzzleLevel, sizePx: Int = 280): Bitmap {
        val key = "thumb_${level.id}_$sizePx"
        thumbCache.get(key)?.let { return it }

        return withContext(Dispatchers.Default) {
            thumbCache.get(key)?.let { return@withContext it }
            val bmp = renderLevelBitmap(level, sizePx, sizePx)
            thumbCache.put(key, bmp)
            bmp
        }
    }

    suspend fun getFullBitmap(level: PuzzleLevel, sizePx: Int = 860): Bitmap {
        val widthPx = if (level.cols > level.rows) maxOf(sizePx, 1000) else sizePx
        val heightPx = if (level.cols != level.rows) {
            (widthPx.toFloat() * level.rows / level.cols).toInt().coerceAtLeast(360)
        } else {
            sizePx
        }
        val key = "full_${level.id}_${widthPx}x${heightPx}"
        fullCache.get(key)?.let { return it }

        return withContext(Dispatchers.Default) {
            fullCache.get(key)?.let { return@withContext it }
            val bmp = renderLevelBitmap(level, widthPx, heightPx)
            fullCache.put(key, bmp)
            bmp
        }
    }

    suspend fun decodeCustomUri(uri: Uri, targetSizePx: Int = 860): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            val rawW = bounds.outWidth
            val rawH = bounds.outHeight
            if (rawW <= 0 || rawH <= 0) return@withContext null

            var sample = 1
            while (rawW / (sample * 2) >= targetSizePx && rawH / (sample * 2) >= targetSizePx) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            } ?: return@withContext null

            centerCropSquare(decoded, targetSizePx)
        } catch (_: Exception) {
            null
        }
    }

    private fun renderLevelBitmap(level: PuzzleLevel, widthPx: Int, heightPx: Int): Bitmap {
        val resId = level.bundledDrawableRes
        if (resId != null) {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, opts)
            val maxDim = maxOf(widthPx, heightPx)
            var sample = 1
            while (opts.outWidth / (sample * 2) >= maxDim && opts.outHeight / (sample * 2) >= maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeResource(context.resources, resId, decodeOpts)
            if (decoded != null) {
                return if (widthPx == heightPx) {
                    centerCropSquare(decoded, widthPx)
                } else {
                    centerCropAspect(decoded, widthPx, heightPx)
                }
            }
        }

        val bmp = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()
        when (level.category) {
            PuzzleCategory.NATURE -> NatureArtPainter.draw(canvas, w, h, level.variantIndex, level.seed)
            PuzzleCategory.COSMOS -> CosmosArtPainter.draw(canvas, w, h, level.variantIndex, level.seed)
            PuzzleCategory.CARTOON -> CartoonArtPainter.draw(canvas, w, h, level.variantIndex, level.seed)
            PuzzleCategory.ANIMALS -> AnimalsArtPainter.draw(canvas, w, h, level.variantIndex, level.seed)
            PuzzleCategory.WORLD -> WorldArtPainter.draw(canvas, w, h, level.variantIndex, level.seed)
        }
        return bmp
    }

    private fun centerCropAspect(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val targetAspect = targetW.toFloat() / targetH
        val srcAspect = source.width.toFloat() / source.height
        val (cropW, cropH) = if (srcAspect > targetAspect) {
            (source.height * targetAspect).toInt() to source.height
        } else {
            source.width to (source.width / targetAspect).toInt()
        }
        val startX = ((source.width - cropW) / 2).coerceAtLeast(0)
        val startY = ((source.height - cropH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(source, startX, startY, cropW.coerceAtMost(source.width), cropH.coerceAtMost(source.height))
        val scaled = if (cropped.width != targetW || cropped.height != targetH) {
            Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
        } else cropped
        if (cropped !== source && cropped !== scaled) cropped.recycle()
        if (source !== scaled) source.recycle()
        return scaled
    }

    private fun centerCropSquare(source: Bitmap, targetSize: Int): Bitmap {
        val side = min(source.width, source.height)
        val startX = (source.width - side) / 2
        val startY = (source.height - side) / 2
        val cropped = Bitmap.createBitmap(source, startX, startY, side, side)
        val scaled = if (side != targetSize) {
            Bitmap.createScaledBitmap(cropped, targetSize, targetSize, true)
        } else {
            cropped
        }
        if (cropped !== source && cropped !== scaled) cropped.recycle()
        if (source !== scaled) source.recycle()
        return scaled
    }
}
