package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.model.CrosshairSetting
import com.example.domain.model.CrosshairShape
import com.example.ui.theme.CyberCardBorder

@Composable
fun CrosshairPreview(
    setting: CrosshairSetting,
    boxSize: Dp = 120.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(boxSize)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF070B12))
            .border(1.dp, CyberCardBorder, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Grid background for simulator
        Canvas(modifier = Modifier.size(boxSize)) {
            val step = 15.dp.toPx()
            for (x in 0..(size.width / step).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(x * step, 0f),
                    end = Offset(x * step, size.height),
                    strokeWidth = 1f
                )
            }
            for (y in 0..(size.height / step).toInt()) {
                drawLine(
                    color = Color.White.copy(alpha = 0.05f),
                    start = Offset(0f, y * step),
                    end = Offset(size.width, y * step),
                    strokeWidth = 1f
                )
            }

            // Draw Crosshair
            val center = Offset(size.width / 2f, size.height / 2f)
            val crosshairColor = Color(setting.colorHex).copy(alpha = setting.opacity)
            val strokeW = setting.thicknessDp.dp.toPx()
            val armLen = setting.sizeDp.dp.toPx() / 2f
            val dotR = setting.dotSizeDp.dp.toPx() / 2f

            when (setting.shape) {
                CrosshairShape.CLASSIC_CROSS -> {
                    val gap = 4.dp.toPx()
                    // Top
                    drawLine(crosshairColor, Offset(center.x, center.y - gap), Offset(center.x, center.y - gap - armLen), strokeW, StrokeCap.Round)
                    // Bottom
                    drawLine(crosshairColor, Offset(center.x, center.y + gap), Offset(center.x, center.y + gap + armLen), strokeW, StrokeCap.Round)
                    // Left
                    drawLine(crosshairColor, Offset(center.x - gap, center.y), Offset(center.x - gap - armLen, center.y), strokeW, StrokeCap.Round)
                    // Right
                    drawLine(crosshairColor, Offset(center.x + gap, center.y), Offset(center.x + gap + armLen, center.y), strokeW, StrokeCap.Round)
                    // Dot
                    if (dotR > 0) drawCircle(crosshairColor, dotR, center)
                }
                CrosshairShape.DOT_ONLY -> {
                    drawCircle(crosshairColor, (setting.sizeDp / 3f).dp.toPx(), center)
                }
                CrosshairShape.CIRCLE_DOT -> {
                    drawCircle(crosshairColor, armLen, center, style = Stroke(width = strokeW))
                    drawCircle(crosshairColor, dotR, center)
                }
                CrosshairShape.DIAMOND -> {
                    val path = Path().apply {
                        moveTo(center.x, center.y - armLen)
                        lineTo(center.x + armLen, center.y)
                        lineTo(center.x, center.y + armLen)
                        lineTo(center.x - armLen, center.y)
                        close()
                    }
                    drawPath(path, crosshairColor, style = Stroke(width = strokeW))
                    drawCircle(crosshairColor, dotR, center)
                }
                CrosshairShape.T_SHAPE -> {
                    val gap = 3.dp.toPx()
                    // Top horizontal bar
                    drawLine(crosshairColor, Offset(center.x - armLen, center.y - gap), Offset(center.x + armLen, center.y - gap), strokeW, StrokeCap.Round)
                    // Bottom stem
                    drawLine(crosshairColor, Offset(center.x, center.y - gap), Offset(center.x, center.y + armLen), strokeW, StrokeCap.Round)
                    drawCircle(crosshairColor, dotR, center)
                }
            }
        }
    }
}
