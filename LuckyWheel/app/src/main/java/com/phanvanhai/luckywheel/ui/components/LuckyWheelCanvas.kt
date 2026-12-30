package com.phanvanhai.luckywheel.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.phanvanhai.luckywheel.model.Prize
import com.phanvanhai.luckywheel.ui.theme.AmberGold
import com.phanvanhai.luckywheel.ui.theme.OrangeAccent
import com.phanvanhai.luckywheel.ui.theme.PurplePrimary
import com.phanvanhai.luckywheel.ui.theme.WheelSlicePalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LuckyWheelCanvas(
    prizes: List<Prize>,
    rotationDegrees: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .padding(top = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(10.dp)
        ) {
            val diameter = size.minDimension
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val rimWidth = radius * 0.085f
            val innerRadius = radius - rimWidth

            // Đổ bóng nhẹ phía sau vòng quay
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x385B21B6), Color.Transparent),
                    center = Offset(center.x, center.y + radius * 0.06f),
                    radius = radius * 1.06f
                ),
                radius = radius * 1.06f,
                center = Offset(center.x, center.y + radius * 0.06f)
            )

            // Viền ngoài vòng quay
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(PurplePrimary, OrangeAccent, AmberGold, PurplePrimary),
                    center = center
                ),
                radius = radius,
                center = center
            )

            // Các chấm đèn viền
            val rivetCount = 16
            for (i in 0 until rivetCount) {
                val angleRad = (i * (360.0 / rivetCount)) * PI / 180.0
                val rivetX = center.x + (radius - rimWidth / 2f) * cos(angleRad).toFloat()
                val rivetY = center.y + (radius - rimWidth / 2f) * sin(angleRad).toFloat()
                drawCircle(
                    color = if (i % 2 == 0) Color.White else Color(0xFFFEF08A),
                    radius = rimWidth * 0.22f,
                    center = Offset(rivetX, rivetY)
                )
            }

            if (prizes.isEmpty()) {
                drawCircle(
                    color = Color(0xFFEDE9FE),
                    radius = innerRadius,
                    center = center
                )
                drawContext.canvas.nativeCanvas.apply {
                    val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = PurplePrimary.toArgb()
                        textAlign = Paint.Align.CENTER
                        textSize = innerRadius * 0.14f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    drawText("Chưa có phần thưởng", center.x, center.y, emptyPaint)
                }
                return@Canvas
            }

            val sweepAngle = 360f / prizes.size.toFloat()

            // Vẽ các ô phần thưởng xoay theo rotationDegrees
            rotate(degrees = rotationDegrees, pivot = center) {
                val topLeft = Offset(center.x - innerRadius, center.y - innerRadius)
                val arcSize = Size(innerRadius * 2f, innerRadius * 2f)

                prizes.forEachIndexed { index, prize ->
                    val startAngle = index * sweepAngle
                    val sliceColor = WheelSlicePalette[index % WheelSlicePalette.size]

                    drawArc(
                        color = sliceColor,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize
                    )

                    drawArc(
                        color = Color.White.copy(alpha = 0.72f),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3f)
                    )

                    // Vẽ tên phần thưởng hướng tâm
                    val midAngle = startAngle + sweepAngle / 2f
                    val textColor = if (sliceColor == AmberGold) {
                        Color(0xFF3B1D00).toArgb()
                    } else {
                        Color.White.toArgb()
                    }
                    val fontSize = when {
                        prizes.size <= 4 -> innerRadius * 0.125f
                        prizes.size <= 8 -> innerRadius * 0.10f
                        prizes.size <= 12 -> innerRadius * 0.082f
                        else -> innerRadius * 0.068f
                    }
                    val maxChars = when {
                        prizes.size <= 4 -> 18
                        prizes.size <= 8 -> 15
                        else -> 12
                    }
                    val displayText = if (prize.name.length > maxChars) {
                        prize.name.take(maxChars - 1).trimEnd() + "…"
                    } else {
                        prize.name
                    }

                    rotate(degrees = midAngle, pivot = center) {
                        drawContext.canvas.nativeCanvas.apply {
                            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                                color = textColor
                                textAlign = Paint.Align.RIGHT
                                textSize = fontSize
                                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                            }
                            val metrics = paint.fontMetrics
                            val baselineY = center.y - (metrics.ascent + metrics.descent) / 2f
                            drawText(
                                displayText,
                                center.x + innerRadius * 0.90f,
                                baselineY,
                                paint
                            )
                        }
                    }
                }
            }

            // Vòng tròn tâm
            val hubRadius = innerRadius * 0.19f
            drawCircle(
                color = Color.White,
                radius = hubRadius,
                center = center
            )
            drawCircle(
                color = PurplePrimary,
                radius = hubRadius * 0.78f,
                center = center
            )
            drawCircle(
                color = AmberGold,
                radius = hubRadius * 0.34f,
                center = center
            )
        }

        // Kim chỉ cố định tại vị trí 12 giờ (270°)
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-6).dp)
                .size(width = 44.dp, height = 46.dp)
                .shadow(0.dp)
        ) {
            val pointerPath = Path().apply {
                moveTo(size.width / 2f, size.height)
                lineTo(size.width * 0.10f, size.height * 0.24f)
                quadraticTo(size.width / 2f, 0f, size.width * 0.90f, size.height * 0.24f)
                close()
            }
            drawPath(path = pointerPath, color = OrangeAccent)
            drawPath(path = pointerPath, color = Color.White, style = Stroke(width = 5f))
            drawCircle(
                color = AmberGold,
                radius = size.width * 0.14f,
                center = Offset(size.width / 2f, size.height * 0.28f)
            )
        }
    }
}
