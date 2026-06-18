package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PortfolioViewModel.PlaybackDataPoint
import java.text.NumberFormat
import java.util.*

@Composable
fun HistoricalLineChart(
    points: List<PlaybackDataPoint>,
    selectedMetric: String, // "NAV", "IHSG", "IDR", "BI"
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            Text("No historical playback data loaded.", modifier = Modifier.padding(16.dp))
        }
        return
    }

    var animateProg by remember { mutableStateOf(false) }
    LaunchedEffect(points, selectedMetric) {
        animateProg = true
    }

    val progress by animateFloatAsState(
        targetValue = if (animateProg) 1f else 0f,
        animationSpec = tween(1000)
    )

    // Resolve values to plot based on metric
    val rawValues = points.map { pt ->
        when (selectedMetric) {
            "NAV" -> pt.portfolioNAV
            "IHSG" -> pt.ihsg
            "IDR" -> pt.idrUsd
            "BI" -> pt.biRate
            else -> pt.portfolioNAV
        }
    }

    val minVal = rawValues.minOrNull() ?: 0.0
    val maxVal = rawValues.maxOrNull() ?: 1.0
    val delta = (maxVal - minVal).coerceAtLeast(0.0001)

    val idrFormatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    idrFormatter.maximumFractionDigits = 0

    // Label formatting function
    val formatLabel: (Double) -> String = { valDouble ->
        when (selectedMetric) {
            "NAV" -> {
                // Shorten e.g. 1,000,000,000 to "1.0 Bn"
                if (valDouble >= 1_000_000_000.0) {
                    val bill = valDouble / 1_000_000_000.0
                    "${String.format("%.2f", bill)} B IDR"
                } else if (valDouble >= 1_000_000.0) {
                    val mill = valDouble / 1_000_000.0
                    "${String.format("%.1f", mill)} M IDR"
                } else {
                    idrFormatter.format(valDouble)
                }
            }
            "IHSG" -> "${String.format("%.0f", valDouble)} pts"
            "IDR" -> "${idrFormatter.format(valDouble)}"
            "BI" -> "${String.format("%.2f", valDouble)}%"
            else -> String.format("%.2f", valDouble)
        }
    }

    val themeColor = when (selectedMetric) {
        "NAV" -> MaterialTheme.colorScheme.primary
        "IHSG" -> Color(0xFF00E5FF) // cyan
        "IDR" -> Color(0xFFFFC400) // Amber/Gold
        "BI" -> Color(0xFFD500F9) // Purple/Magenta
        else -> MaterialTheme.colorScheme.primary
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = when (selectedMetric) {
                "NAV" -> "User Portfolio NAV Simulation"
                "IHSG" -> "IHSG Index Movement"
                "IDR" -> "USD/IDR Exchange Rate"
                "BI" -> "BI 7-Day Reverse Repo Rate"
                else -> ""
            },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = themeColor,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
        ) {
            val width = size.width
            val height = size.height
            val paddingLeft = 50.dp.toPx()
            val paddingBottom = 25.dp.toPx()
            val paddingTop = 15.dp.toPx()
            val paddingRight = 15.dp.toPx()

            val chartWidth = width - paddingLeft - paddingRight
            val chartHeight = height - paddingTop - paddingBottom

            // 1. Draw Gridlines & Labels
            val gridCount = 4
            for (i in 0..gridCount) {
                val fraction = i.toFloat() / gridCount
                val gridY = paddingTop + chartHeight * (1f - fraction)
                val gridVal = minVal + delta * fraction

                // Grid line
                drawLine(
                    color = Color.Gray.copy(alpha = 0.15f),
                    start = Offset(paddingLeft, gridY),
                    end = Offset(width - paddingRight, gridY),
                    strokeWidth = 1.dp.toPx()
                )

                // Label on primary axis
                if (i == 0 || i == gridCount / 2 || i == gridCount) {
                    drawContext.canvas.nativeCanvas.drawText(
                        formatLabel(gridVal),
                        10.dp.toPx(),
                        gridY + 4.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 9.sp.toPx()
                            isAntiAlias = true
                        }
                    )
                }
            }

            // 2. Draw Plot Path
            val pointsCount = points.size
            if (pointsCount > 1) {
                val path = Path()
                val fillPath = Path()

                for (i in points.indices) {
                    val value = rawValues[i]
                    val fractionX = i.toFloat() / (pointsCount - 1)
                    val fractionY = ((value - minVal) / delta).coerceIn(0.0..1.0).toFloat()

                    // Apply coordinate scaling and progress animation mapping
                    val cx = paddingLeft + fractionX * chartWidth
                    val cy = paddingTop + chartHeight * (1f - fractionY * progress)

                    if (i == 0) {
                        path.moveTo(cx, cy)
                        fillPath.moveTo(cx, cy)
                    } else {
                        // Compute cubic control points for beautiful smooth bezier curves
                        val prevValue = rawValues[i - 1]
                        val prevFractionX = (i - 1).toFloat() / (pointsCount - 1)
                        val prevFractionY = ((prevValue - minVal) / delta).coerceIn(0.0..1.0).toFloat()
                        val pcx = paddingLeft + prevFractionX * chartWidth
                        val pcy = paddingTop + chartHeight * (1f - prevFractionY * progress)

                        // Control points
                        val cp1x = pcx + (cx - pcx) / 2f
                        val cp1y = pcy
                        val cp2x = pcx + (cx - pcx) / 2f
                        val cp2y = cy

                        path.cubicTo(cp1x, cp1y, cp2x, cp2y, cx, cy)
                        fillPath.cubicTo(cp1x, cp1y, cp2x, cp2y, cx, cy)
                    }

                    // For fill path closing at the bottom of chart
                    if (i == pointsCount - 1) {
                        fillPath.lineTo(cx, paddingTop + chartHeight)
                        fillPath.lineTo(paddingLeft, paddingTop + chartHeight)
                        fillPath.close()
                    }
                }

                // Draw shaded gradient underneath the curve
                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(themeColor.copy(alpha = 0.25f), Color.Transparent),
                        startY = paddingTop,
                        endY = paddingTop + chartHeight
                    )
                )

                // Draw line stroke
                drawPath(
                    path = path,
                    color = themeColor,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // 3. Draw X-axis Timeline dates (start, middle, end)
            val dateIndices = listOf(0, pointsCount / 2, pointsCount - 1)
            dateIndices.forEach { i ->
                if (i < pointsCount) {
                    val fractionX = i.toFloat() / (pointsCount - 1)
                    val cx = paddingLeft + fractionX * chartWidth
                    val xLabel = points[i].label

                    // timeline date string
                    drawContext.canvas.nativeCanvas.drawText(
                        xLabel,
                        cx - 12.dp.toPx(),
                        height - 4.dp.toPx(),
                        android.graphics.Paint().apply {
                            color = android.graphics.Color.GRAY
                            textSize = 9.sp.toPx()
                            isAntiAlias = true
                        }
                    )
                }
            }
        }
    }
}
