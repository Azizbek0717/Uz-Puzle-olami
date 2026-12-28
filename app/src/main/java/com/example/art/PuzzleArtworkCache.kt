package com.example.art

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import com.example.data.model.PuzzleLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.min

/**
 * Memory + permanent disk cache backed exclusively by real photographs:
 * - Levels 1..4: bundled flagship high-resolution assets
 * - Level 5: user's bundled niece photo
 * - Levels 6..100: real internet photographs fetched via RealPhotoFetcher (NASA & Wikimedia Commons)
 *
 * No procedural/fake drawings are used anywhere.
 */
class PuzzleArtworkCache(private val context: Context) {

    private val photoFetcher = RealPhotoFetcher(context)

    private val thumbCache = object : LruCache<String, Bitmap>(18 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    private val fullCache = object : LruCache<String, Bitmap>(32 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount / 1024
    }

    suspend fun getThumbnail(level: PuzzleLevel, sizePx: Int = 300): Bitmap? {
        val key = "thumb_${level.id}_$sizePx"
        thumbCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            thumbCache.get(key)?.let { return@withContext it }

            val bundledRes = level.bundledDrawableRes
            val bmp = if (bundledRes != null) {
                decodeResourceScaled(bundledRes, sizePx, sizePx)
            } else {
                val file = photoFetcher.getCachedFile(level.id, isThumbnail = true)
                    ?: photoFetcher.fetchAndCache(level, isThumbnail = true)
                file?.let { decodeFileScaled(it, sizePx, sizePx) }
            }
            if (bmp != null) {
                thumbCache.put(key, bmp)
            }
            bmp
        }
    }

    suspend fun getFullBitmap(level: PuzzleLevel, sizePx: Int = 860): Bitmap? {
        val widthPx = if (level.cols > level.rows) maxOf(sizePx, 1000) else sizePx
        val heightPx = if (level.cols != level.rows) {
            (widthPx.toFloat() * level.rows / level.cols).toInt().coerceAtLeast(360)
        } else {
            sizePx
        }
        val key = "full_${level.id}_${widthPx}x${heightPx}"
        fullCache.get(key)?.let { return it }

        return withContext(Dispatchers.IO) {
            fullCache.get(key)?.let { return@withContext it }

            val bundledRes = level.bundledDrawableRes
            val bmp = if (bundledRes != null) {
                decodeResourceScaled(bundledRes, widthPx, heightPx)
            } else {
                val file = photoFetcher.getCachedFile(level.id, isThumbnail = false)
                    ?: photoFetcher.fetchAndCache(level, isThumbnail = false)
                    ?: photoFetcher.getCachedFile(level.id, isThumbnail = true)
                file?.let { decodeFileScaled(it, widthPx, heightPx) }
            }
            if (bmp != null) {
                fullCache.put(key, bmp)
            }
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

    private fun decodeResourceScaled(resId: Int, widthPx: Int, heightPx: Int): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, opts)
            val maxDim = maxOf(widthPx, heightPx)
            var sample = 1
            while (opts.outWidth / (sample * 2) >= maxDim && opts.outHeight / (sample * 2) >= maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = BitmapFactory.decodeResource(context.resources, resId, decodeOpts) ?: return null
            if (widthPx == heightPx) centerCropSquare(decoded, widthPx)
            else centerCropAspect(decoded, widthPx, heightPx)
        } catch (_: Exception) {
            null
        }
    }

    private fun decodeFileScaled(file: File, widthPx: Int, heightPx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                // Corrupt download; delete so next retry fetches cleanly
                file.delete()
                return null
            }
            val maxDim = maxOf(widthPx, heightPx)
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= maxDim && bounds.outHeight / (sample * 2) >= maxDim) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null
            if (widthPx == heightPx) centerCropSquare(decoded, widthPx)
            else centerCropAspect(decoded, widthPx, heightPx)
        } catch (_: Exception) {
            null
        }
    }

    private fun centerCropAspect(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val targetAspect = targetW.toFloat() / targetH
        val srcAspect = source.width.toFloat() / source.height
        val (cropW, cropH) = if (srcAspect > targetAspect) {
            (source.height * targetAspect).toInt() to source.height
        } else {
            source.width to (source.width / targetAspect).toInt()
        }
        val safeW = cropW.coerceIn(1, source.width)
        val safeH = cropH.coerceIn(1, source.height)
        val startX = ((source.width - safeW) / 2).coerceAtLeast(0)
        val startY = ((source.height - safeH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(source, startX, startY, safeW, safeH)
        val scaled = if (cropped.width != targetW || cropped.height != targetH) {
            Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
        } else cropped
        if (cropped !== source && cropped !== scaled) cropped.recycle()
        if (source !== scaled) source.recycle()
        return scaled
    }

    private fun centerCropSquare(source: Bitmap, targetSize: Int): Bitmap {
        val side = min(source.width, source.height).coerceAtLeast(1)
        val startX = ((source.width - side) / 2).coerceAtLeast(0)
        val startY = ((source.height - side) / 2).coerceAtLeast(0)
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
