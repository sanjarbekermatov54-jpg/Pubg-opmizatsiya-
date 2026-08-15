package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonGreen

@Composable
fun PingWaveGraph(
    history: List<Int>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
    ) {
        if (history.size < 2) return@Canvas

        val maxPing = (history.maxOrNull() ?: 100).coerceAtLeast(80).toFloat()
        val minPing = (history.minOrNull() ?: 20).coerceAtMost(20).toFloat()
        val range = (maxPing - minPing).coerceAtLeast(10f)

        val width = size.width
        val height = size.height
        val stepX = width / (history.size - 1)

        val path = Path()
        val fillPath = Path()

        history.forEachIndexed { index, ping ->
            val x = index * stepX
            val normalizedY = 1f - ((ping - minPing) / range).coerceIn(0f, 1f)
            val y = normalizedY * (height - 16.dp.toPx()) + 8.dp.toPx()

            if (index == 0) {
                path.moveTo(x, y)
                fillPath.moveTo(x, height)
                fillPath.lineTo(x, y)
            } else {
                path.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        fillPath.lineTo((history.size - 1) * stepX, height)
        fillPath.close()

        // Draw Area Fill Gradient
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.35f),
                    NeonGreen.copy(alpha = 0.05f),
                    Color.Transparent
                )
            )
        )

        // Draw Line Path
        drawPath(
            path = path,
            brush = Brush.horizontalGradient(
                colors = listOf(NeonGreen, NeonCyan)
            ),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Draw ping points
        history.forEachIndexed { index, ping ->
            val x = index * stepX
            val normalizedY = 1f - ((ping - minPing) / range).coerceIn(0f, 1f)
            val y = normalizedY * (height - 16.dp.toPx()) + 8.dp.toPx()

            drawCircle(
                color = Color(0xFF0F172A),
                radius = 4.5.dp.toPx(),
                center = Offset(x, y)
            )
            drawCircle(
                color = if (ping < 50) NeonGreen else if (ping < 90) NeonCyan else Color(0xFFFFAB00),
                radius = 3.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
