package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicInteger

/**
 * App-private local storage for compressed thumbnails of scanned items.
 * Stored exclusively in [Context.filesDir] so zero storage permissions are needed.
 */
object LocalScanLogStorage {

    private const val SCAN_LOGS_DIR = "scan_logs"
    private const val MAX_THUMBNAIL_DIMENSION = 480
    private const val JPEG_QUALITY = 80
    private val sequence = AtomicInteger(0)

    suspend fun saveScanThumbnail(context: Context, bitmap: Bitmap?): String {
        if (bitmap == null || bitmap.isRecycled) return ""
        return withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, SCAN_LOGS_DIR)
                if (!dir.exists()) {
                    dir.mkdirs()
                }
                val fileName = "scan_${System.currentTimeMillis()}_${sequence.incrementAndGet()}.jpg"
                val outFile = File(dir, fileName)

                val scaled = scaleBitmapDown(bitmap, MAX_THUMBNAIL_DIMENSION)
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
                }
                if (scaled !== bitmap && !scaled.isRecycled) {
                    scaled.recycle()
                }
                outFile.absolutePath
            } catch (_: Exception) {
                ""
            }
        }
    }

    suspend fun loadScanThumbnail(imagePath: String): Bitmap? {
        if (imagePath.isBlank() || !imagePath.startsWith("/")) return null
        return withContext(Dispatchers.IO) {
            try {
                val file = File(imagePath)
                if (file.exists() && file.canRead()) {
                    BitmapFactory.decodeFile(file.absolutePath)
                } else {
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    suspend fun deleteScanThumbnail(imagePath: String) {
        if (imagePath.isBlank() || !imagePath.startsWith("/")) return
        withContext(Dispatchers.IO) {
            try {
                val file = File(imagePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
        }
    }

    suspend fun clearAllThumbnails(context: Context) {
        withContext(Dispatchers.IO) {
            try {
                val dir = File(context.filesDir, SCAN_LOGS_DIR)
                if (dir.exists() && dir.isDirectory) {
                    dir.listFiles()?.forEach { it.delete() }
                }
            } catch (_: Exception) {
                // Ignore cleanup failure
            }
        }
    }

    private fun scaleBitmapDown(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= 0 || height <= 0) return source
        if (width <= maxDimension && height <= maxDimension) return source

        val scale = if (width >= height) {
            maxDimension.toFloat() / width.toFloat()
        } else {
            maxDimension.toFloat() / height.toFloat()
        }
        val targetW = (width * scale).toInt().coerceAtLeast(1)
        val targetH = (height * scale).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, targetW, targetH, true)
    }
}
