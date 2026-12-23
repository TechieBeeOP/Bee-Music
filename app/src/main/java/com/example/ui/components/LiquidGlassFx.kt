package com.example.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * Real background blur on Android 12 (API 31) and above.
 * On older devices this does nothing, so the gradient-only glass look stays.
 */
fun Modifier.liquidGlassBlur(radius: Float = 48f): Modifier = this.graphicsLayer {
  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    renderEffect = blurEffect(radius)
  }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun blurEffect(radius: Float) = AndroidRenderEffect
  .createBlurEffect(radius, radius, Shader.TileMode.DECAL)
  .asComposeRenderEffect()

/**
 * Water-droplet glass highlights drawn on top of the circular album art:
 * a bright edge refraction, a specular glint at top-left, a tinted reflection
 * at the bottom and a sweep-gradient rim.
 */
@Composable
fun WaterDropGlassOverlay(tint: Color, modifier: Modifier = Modifier) {
  Canvas(modifier = modifier.fillMaxSize()) {
    val r = size.minDimension / 2f
    val c = Offset(size.width / 2f, size.height / 2f)

    // Bright inner edge, like light bending at the rim of a droplet
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.Transparent, Color.Transparent, Color.White.copy(alpha = 0.55f)),
        center = c,
        radius = r
      ),
      radius = r,
      center = c
    )

    // Specular glint, top-left
    val glint = Offset(size.width * 0.30f, size.height * 0.22f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(Color.White.copy(alpha = 0.78f), Color.Transparent),
        center = glint,
        radius = r * 0.55f
      ),
      radius = r * 0.55f,
      center = glint
    )

    // Tinted reflection, bottom-right
    val reflect = Offset(size.width * 0.72f, size.height * 0.90f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(tint.copy(alpha = 0.28f), Color.Transparent),
        center = reflect,
        radius = r * 0.80f
      ),
      radius = r * 0.80f,
      center = reflect
    )

    // Glass rim
    drawCircle(
      brush = Brush.sweepGradient(
        listOf(
          Color.White.copy(alpha = 0.92f),
          tint.copy(alpha = 0.30f),
          Color.White.copy(alpha = 0.70f),
          tint.copy(alpha = 0.30f),
          Color.White.copy(alpha = 0.92f)
        ),
        center = c
      ),
      radius = r - 1.5.dp.toPx(),
      center = c,
      style = Stroke(width = 3.dp.toPx())
    )
  }
}
