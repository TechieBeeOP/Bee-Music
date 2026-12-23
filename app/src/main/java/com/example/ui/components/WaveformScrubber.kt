package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeId
import com.example.data.model.formatDuration
import com.example.data.model.formatRemaining
import com.example.ui.theme.BeeThemeSpec
import com.example.ui.theme.ScrubberStyle
import com.example.ui.theme.TabularLabelStyle

@Composable
fun TrackScrubber(
  positionMs: Long,
  durationMs: Long,
  waveform: List<Float>,
  spec: BeeThemeSpec,
  onSeekTo: (Long) -> Unit,
  modifier: Modifier = Modifier,
  overrideActiveColor: Color? = null,
  overrideInactiveColor: Color? = null,
  overrideTextColor: Color? = null
) {
  val safeDuration = durationMs.coerceAtLeast(1L)
  var isDragging by remember { mutableStateOf(false) }
  var dragFraction by remember { mutableStateOf(0f) }
  val liveFraction = (positionMs.toFloat() / safeDuration.toFloat()).coerceIn(0f, 1f)
  val shownFraction = if (isDragging) dragFraction else liveFraction
  val activeColor = overrideActiveColor ?: when (spec.id) {
    AppThemeId.DYNAMIC -> Color.White
    AppThemeId.NEON_LIME -> Color(0xFFB5EC16)
    AppThemeId.TEAL_YELLOW -> Color(0xFF009B9E)
    AppThemeId.NAVY_CORAL -> spec.accent
    else -> spec.primary
  }
  val inactiveColor = overrideInactiveColor ?: if (spec.id == AppThemeId.DYNAMIC) {
    Color.White.copy(alpha = 0.28f)
  } else {
    spec.ink.copy(alpha = 0.16f)
  }
  val labelColor = overrideTextColor ?: if (spec.id == AppThemeId.DYNAMIC) {
    Color.White.copy(alpha = 0.78f)
  } else {
    spec.mutedInk
  }

  Column(modifier = modifier.fillMaxWidth()) {
    when (spec.scrubberStyle) {
      ScrubberStyle.WAVEFORM -> {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .pointerInput(safeDuration) {
              detectTapGestures { offset ->
                val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                onSeekTo((f * safeDuration).toLong())
              }
            }
            .pointerInput(safeDuration) {
              detectHorizontalDragGestures(
                onDragStart = { offset ->
                  isDragging = true
                  dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                },
                onDragEnd = {
                  isDragging = false
                  onSeekTo((dragFraction * safeDuration).toLong())
                },
                onDragCancel = { isDragging = false },
                onHorizontalDrag = { change, _ ->
                  change.consume()
                  dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                }
              )
            }
        ) {
          val count = waveform.size.coerceAtLeast(1)
          val step = size.width / count.toFloat()
          val barW = (step * 0.56f).coerceAtLeast(2.dp.toPx())
          val maxH = size.height * 0.84f
          val centerY = size.height / 2f

          waveform.forEachIndexed { idx, amp ->
            val x = idx * step + (step - barW) / 2f
            val h = (amp * maxH).coerceAtLeast(4.dp.toPx())
            val barFrac = idx.toFloat() / count.toFloat()
            val color = if (barFrac <= shownFraction) activeColor else inactiveColor
            drawRoundRect(
              color = color,
              topLeft = Offset(x, centerY - h / 2f),
              size = Size(barW, h),
              cornerRadius = CornerRadius(barW / 2f, barW / 2f)
            )
          }
          val thumbX = shownFraction * size.width
          if (spec.id == AppThemeId.NEON_LIME) {
            drawCircle(color = activeColor.copy(alpha = 0.36f), radius = 14.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = Color.White, radius = 9.5.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = Color(0xFF151916), radius = 6.2.dp.toPx(), center = Offset(thumbX, centerY))
          } else if (spec.id == AppThemeId.TEAL_YELLOW) {
            drawCircle(color = Color(0xFF009B9E).copy(alpha = 0.28f), radius = 14.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = Color.White.copy(alpha = 0.96f), radius = 9.5.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = Color(0xFF007B7F), radius = 5.2.dp.toPx(), center = Offset(thumbX, centerY))
          } else {
            drawCircle(color = activeColor.copy(alpha = 0.30f), radius = 12.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = Color.White, radius = 8.5.dp.toPx(), center = Offset(thumbX, centerY))
            drawCircle(color = activeColor, radius = 5.dp.toPx(), center = Offset(thumbX, centerY))
          }
        }
      }

      ScrubberStyle.THIN_BAR_THUMB -> {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .pointerInput(safeDuration) {
              detectTapGestures { offset ->
                val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                onSeekTo((f * safeDuration).toLong())
              }
            }
            .pointerInput(safeDuration) {
              detectHorizontalDragGestures(
                onDragStart = { offset ->
                  isDragging = true
                  dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                },
                onDragEnd = {
                  isDragging = false
                  onSeekTo((dragFraction * safeDuration).toLong())
                },
                onDragCancel = { isDragging = false },
                onHorizontalDrag = { change, _ ->
                  change.consume()
                  dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                }
              )
            }
        ) {
          val cy = size.height / 2f
          val thumbX = shownFraction * size.width
          drawLine(inactiveColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
          drawLine(activeColor, Offset(0f, cy), Offset(thumbX, cy), strokeWidth = 3.2.dp.toPx(), cap = StrokeCap.Round)
          drawCircle(color = Color.White.copy(alpha = 0.28f), radius = 11.dp.toPx(), center = Offset(thumbX, cy))
          drawCircle(color = activeColor, radius = 6.5.dp.toPx(), center = Offset(thumbX, cy))
        }
      }

      ScrubberStyle.DOT_LINE -> {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .pointerInput(safeDuration) {
              detectTapGestures { offset ->
                val f = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                onSeekTo((f * safeDuration).toLong())
              }
            }
            .pointerInput(safeDuration) {
              detectHorizontalDragGestures(
                onDragStart = { offset ->
                  isDragging = true
                  dragFraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                },
                onDragEnd = {
                  isDragging = false
                  onSeekTo((dragFraction * safeDuration).toLong())
                },
                onDragCancel = { isDragging = false },
                onHorizontalDrag = { change, _ ->
                  change.consume()
                  dragFraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                }
              )
            }
        ) {
          val cy = size.height / 2f
          val thumbX = shownFraction * size.width
          drawLine(inactiveColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
          drawLine(activeColor, Offset(0f, cy), Offset(thumbX, cy), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
          drawCircle(activeColor, radius = 6.dp.toPx(), center = Offset(thumbX, cy))
        }
      }
    }

    Spacer(Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
      val shownMs = (shownFraction * safeDuration).toLong()
      Text(
        text = formatDuration(shownMs),
        style = TabularLabelStyle.copy(fontWeight = FontWeight.SemiBold),
        color = labelColor
      )
      val rightText = when (spec.id) {
        AppThemeId.NEON_LIME, AppThemeId.MINIMAL_WHITE -> formatRemaining(shownMs, durationMs)
        else -> formatDuration(durationMs)
      }
      Text(
        text = rightText,
        style = TabularLabelStyle.copy(fontWeight = FontWeight.SemiBold),
        color = labelColor
      )
    }
  }
}

@Composable
fun ThinVolumeSlider(
  value: Float,
  onValueChange: (Float) -> Unit,
  activeColor: Color,
  inactiveColor: Color,
  thumbColor: Color = activeColor,
  thumbRingColor: Color? = null,
  verticalBarThumb: Boolean = false,
  trackHeight: Dp = 3.dp,
  glowColor: Color? = null,
  modifier: Modifier = Modifier
) {
  Canvas(
    modifier = modifier
      .height(32.dp)
      .pointerInput(Unit) {
        detectTapGestures { offset ->
          onValueChange((offset.x / size.width.toFloat()).coerceIn(0f, 1f))
        }
      }
      .pointerInput(Unit) {
        detectHorizontalDragGestures { change, _ ->
          change.consume()
          onValueChange((change.position.x / size.width.toFloat()).coerceIn(0f, 1f))
        }
      }
  ) {
    val cy = size.height / 2f
    val clamped = value.coerceIn(0f, 1f)
    val thumbX = clamped * size.width
    val trackPx = trackHeight.toPx()
    drawLine(inactiveColor, Offset(0f, cy), Offset(size.width, cy), strokeWidth = trackPx, cap = StrokeCap.Round)
    if (glowColor != null && clamped > 0.01f) {
      drawLine(glowColor, Offset(0f, cy), Offset(thumbX, cy), strokeWidth = trackPx * 2.4f, cap = StrokeCap.Round)
    }
    if (clamped > 0.005f) {
      drawLine(activeColor, Offset(0f, cy), Offset(thumbX, cy), strokeWidth = trackPx, cap = StrokeCap.Round)
    }
    if (verticalBarThumb) {
      drawLine(
        thumbColor,
        Offset(thumbX, cy - 8.dp.toPx()),
        Offset(thumbX, cy + 8.dp.toPx()),
        strokeWidth = 3.dp.toPx(),
        cap = StrokeCap.Round
      )
    } else {
      if (thumbRingColor != null) {
        drawCircle(thumbRingColor, radius = 8.5.dp.toPx(), center = Offset(thumbX, cy))
      }
      drawCircle(thumbColor, radius = 5.5.dp.toPx(), center = Offset(thumbX, cy))
    }
  }
}
