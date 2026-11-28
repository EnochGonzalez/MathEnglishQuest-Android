package com.upchiapas.mathenglishquest.utils.imagen

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import java.io.File

/**
 * Carga una foto ya guardada, reducida para la miniatura o la vista grande, usando caché LRU en memoria
 * dimensionada dinámicamente al 12.5 % de la RAM disponible para escalar a cientos de evidencias sin lag ni OOM.
 */
object BitmapLoader {

    private val memoryCache: LruCache<String, Bitmap> by lazy {
        val maxMemoryKb = (Runtime.getRuntime().maxMemory() / 1024L).toInt()
        val cacheSizeKb = (maxMemoryKb / 8).coerceAtLeast(MIN_CACHE_KB)
        object : LruCache<String, Bitmap>(cacheSizeKb) {
            override fun sizeOf(key: String, bitmap: Bitmap): Int =
                (bitmap.allocationByteCount / 1024).coerceAtLeast(1)
        }
    }

    fun decodeSampled(file: File, maxSide: Int): Bitmap? {
        if (!file.exists()) return null
        val cacheKey = buildCacheKey(file, maxSide)
        memoryCache.get(cacheKey)?.takeIf { !it.isRecycled }?.let { return it }

        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val options = BitmapFactory.Options().apply {
                inSampleSize = ImageCompressor.sampleSizeFor(bounds.outWidth, bounds.outHeight, maxSide)
            }
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, options)
            if (bitmap != null) {
                memoryCache.put(cacheKey, bitmap)
            }
            bitmap
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            memoryCache.evictAll()
            null
        }
    }

    fun clearCache() {
        memoryCache.evictAll()
    }

    internal fun buildCacheKey(file: File, maxSide: Int): String =
        "${file.absolutePath}|${file.length()}|${file.lastModified()}|$maxSide"

    private const val MIN_CACHE_KB = 4 * 1024
}
