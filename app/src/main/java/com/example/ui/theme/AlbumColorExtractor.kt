package com.example.ui.theme

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object AlbumColorExtractor {
  private val cache = LruCache<String, Color>(64)

  suspend fun extractDominantColor(context: Context, uri: Uri?): Color? = withContext(Dispatchers.IO) {
    if (uri == null) return@withContext null
    val key = uri.toString()
    cache.get(key)?.let { return@withContext it }

    val color = runCatching {
      val opts = BitmapFactory.Options().apply {
        inSampleSize = 8
        inPreferredConfig = Bitmap.Config.ARGB_8888
      }
      val bitmap = context.contentResolver.openInputStream(uri)?.use { stream ->
        BitmapFactory.decodeStream(stream, null, opts)
      } ?: return@runCatching null

      var rSum = 0L
      var gSum = 0L
      var bSum = 0L
      var count = 0L
      val stepX = (bitmap.width / 12).coerceAtLeast(1)
      val stepY = (bitmap.height / 12).coerceAtLeast(1)
      var y = 0
      while (y < bitmap.height) {
        var x = 0
        while (x < bitmap.width) {
          val pixel = bitmap.getPixel(x, y)
          val r = (pixel shr 16) and 0xFF
          val g = (pixel shr 8) and 0xFF
          val b = pixel and 0xFF
          val maxC = maxOf(r, g, b)
          val minC = minOf(r, g, b)
          val sat = if (maxC == 0) 0f else (maxC - minC).toFloat() / maxC
          if (sat > 0.14f && maxC in 35..235) {
            rSum += r
            gSum += g
            bSum += b
            count++
          }
          x += stepX
        }
        y += stepY
      }
      if (count == 0L) {
        // Fallback average
        var yr = 0
        while (yr < bitmap.height) {
          var xr = 0
          while (xr < bitmap.width) {
            val pixel = bitmap.getPixel(xr, yr)
            rSum += (pixel shr 16) and 0xFF
            gSum += (pixel shr 8) and 0xFF
            bSum += pixel and 0xFF
            count++
            xr += stepX
          }
          yr += stepY
        }
      }
      bitmap.recycle()
      if (count == 0L) null
      else {
        val avgR = (rSum / count).toInt().coerceIn(28, 210)
        val avgG = (gSum / count).toInt().coerceIn(28, 210)
        val avgB = (bSum / count).toInt().coerceIn(28, 210)
        Color(avgR, avgG, avgB)
      }
    }.getOrNull()

    if (color != null) cache.put(key, color)
    color
  }
}
