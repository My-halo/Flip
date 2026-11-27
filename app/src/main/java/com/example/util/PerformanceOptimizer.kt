package com.example.util

import android.app.ActivityManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import kotlin.math.max

/**
 * Lightweight runtime performance & memory helper for sluggish or low-RAM Android devices.
 * Reduces heap allocation pressure during camera bitmap decoding and exposes live memory diagnostics.
 */
object PerformanceOptimizer {

    /**
     * Decodes a byte buffer using power-of-two [BitmapFactory.Options.inSampleSize] before allocating
     * full-resolution pixels, using [Bitmap.Config.RGB_565] to cut bitmap RAM usage by ~50%.
     */
    fun decodeSampledBitmap(
        bytes: ByteArray,
        maxDimension: Int,
        preferRgb565: Boolean = true
    ): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val rawWidth = bounds.outWidth
        val rawHeight = bounds.outHeight
        if (rawWidth <= 0 || rawHeight <= 0) {
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }

        val sampleSize = computeInSampleSize(rawWidth, rawHeight, maxDimension)
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = if (preferRgb565) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
    }

    /**
     * Decodes a bundled drawable resource off the main thread with bounded dimensions.
     */
    fun decodeSampledResource(
        context: Context,
        resId: Int,
        maxDimension: Int = 720
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeResource(context.resources, resId, bounds)
        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return BitmapFactory.decodeResource(context.resources, resId, opts)
    }

    fun computeInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var inSampleSize = 1
        val largest = max(width, height)
        if (largest > maxDimension) {
            var halfLargest = largest / 2
            while (halfLargest / inSampleSize >= maxDimension) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    /**
     * Returns true if the device is flagged as low-RAM or currently experiencing memory pressure.
     */
    fun isDeviceLowMemory(context: Context): Boolean {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return false
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return am.isLowRamDevice || info.lowMemory || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && info.availMem < 350L * 1024L * 1024L)
    }

    fun formatAvailableRamMb(context: Context): Int {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager ?: return 0
        val info = ActivityManager.MemoryInfo()
        am.getMemoryInfo(info)
        return (info.availMem / (1024L * 1024L)).toInt()
    }
}
