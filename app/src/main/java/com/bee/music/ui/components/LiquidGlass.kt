package com.bee.music.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bee.music.ui.theme.LocalLiquidGlass

@Composable
fun Modifier.liquidGlass(
    shape: Shape,
    baseColor: Color = MaterialTheme.colorScheme.surface,
    alpha: Float = 0.62f,
    borderWidth: Dp = 1.dp
): Modifier {
    val isGlass = LocalLiquidGlass.current
    return if (isGlass) {
        val topHighlight = Color.White.copy(alpha = 0.28f)
        val bottomEdge = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        this
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        baseColor.copy(alpha = (alpha + 0.10f).coerceAtMost(0.88f)),
                        baseColor.copy(alpha = alpha)
                    )
                ),
                shape = shape
            )
            .border(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = listOf(topHighlight, bottomEdge, Color.White.copy(alpha = 0.08f))
                ),
                shape = shape
            )
    } else {
        this
            .clip(shape)
            .background(color = baseColor, shape = shape)
    }
}
