package com.example.phsar_agri.ui.screens.market

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Price range chart: shaded band from the low price to the high price each month,
 * with a line through the middle (average). Oldest month on the left. Needs at least 2 months.
 * Tap or slide a finger on the chart to see one month's price range in the label above.
 */
@Composable
fun PriceHistoryChart(
    low: List<Double>,
    high: List<Double>,
    monthLabels: List<String>,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val dotFill = MaterialTheme.colorScheme.surface
    val tipBackground = MaterialTheme.colorScheme.inverseSurface
    val tipText = MaterialTheme.colorScheme.inverseOnSurface
    val mid = low.zip(high) { l, h -> (l + h) / 2 }

    // Which month is chosen (starts on the newest month)
    var selected by remember(low, high) { mutableIntStateOf(mid.lastIndex) }
    var chartWidth by remember { mutableIntStateOf(0) }
    var tipWidth by remember { mutableIntStateOf(0) }

    val insetPx = with(LocalDensity.current) { 8.dp.toPx() }

    // x position (pixels) of month i, and the month closest to a finger position
    fun xOf(i: Int, width: Float): Float = insetPx + (width - insetPx * 2) * i / (mid.size - 1)
    fun indexAt(px: Float, width: Float): Int {
        val w = (width - insetPx * 2).coerceAtLeast(1f)
        return ((px - insetPx) / w * (mid.size - 1)).roundToInt().coerceIn(0, mid.lastIndex)
    }

    Column(modifier) {
        // ----- Label above the chart that follows the chosen month -----
        Box(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Column(
                Modifier
                    .onSizeChanged { tipWidth = it.width }
                    .offset {
                        val center = xOf(selected, chartWidth.toFloat())
                        val maxLeft = (chartWidth - tipWidth).toFloat().coerceAtLeast(0f)
                        val left = (center - tipWidth / 2f).coerceIn(0f, maxLeft)
                        IntOffset(left.roundToInt(), 0)
                    }
                    .clip(RoundedCornerShape(8.dp))
                    .background(tipBackground)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = monthLabels.getOrElse(selected) { "" },
                    style = MaterialTheme.typography.labelSmall,
                    color = tipText.copy(alpha = 0.75f)
                )
                Text(
                    text = "\$%.2f – \$%.2f".format(low[selected], high[selected]),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = tipText
                )
            }
        }

        // ----- The chart -----
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
                .onSizeChanged { chartWidth = it.width }
                .pointerInput(mid.size) {
                    detectTapGestures { pos -> selected = indexAt(pos.x, size.width.toFloat()) }
                }
                .pointerInput(mid.size) {
                    detectHorizontalDragGestures(
                        onDragStart = { pos -> selected = indexAt(pos.x, size.width.toFloat()) }
                    ) { change, _ ->
                        change.consume()
                        selected = indexAt(change.position.x, size.width.toFloat())
                    }
                }
        ) {
            val inset = insetPx
            val w = size.width - inset * 2
            val h = size.height - inset * 2
            val bottom = low.min()
            val top = high.max()
            val flat = top == bottom

            fun x(i: Int): Float = inset + w * i / (mid.size - 1)
            fun y(v: Double): Float =
                if (flat) inset + h / 2
                else inset + h - ((v - bottom) / (top - bottom) * h).toFloat()

            // 3 light guide lines
            for (k in 0..2) {
                val gy = inset + h * k / 2
                drawLine(gridColor, Offset(inset, gy), Offset(inset + w, gy), strokeWidth = 1.dp.toPx())
            }

            // band: along the high prices left → right, back along the low prices right → left
            val band = Path().apply {
                moveTo(x(0), y(high[0]))
                for (i in 1 until high.size) lineTo(x(i), y(high[i]))
                for (i in low.lastIndex downTo 0) lineTo(x(i), y(low[i]))
                close()
            }
            drawPath(band, lineColor.copy(alpha = 0.16f))

            // thin edges of the band
            val edge = Stroke(width = 1.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun linePath(values: List<Double>) = Path().apply {
                moveTo(x(0), y(values[0]))
                for (i in 1 until values.size) lineTo(x(i), y(values[i]))
            }
            drawPath(linePath(high), lineColor.copy(alpha = 0.45f), style = edge)
            drawPath(linePath(low), lineColor.copy(alpha = 0.45f), style = edge)

            // dashed line at the chosen month
            val sx = x(selected)
            drawLine(
                color = lineColor.copy(alpha = 0.5f),
                start = Offset(sx, inset),
                end = Offset(sx, inset + h),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
            )

            // middle (average) line
            drawPath(
                linePath(mid),
                lineColor,
                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // dots on the middle line (the chosen month is a big full dot)
            mid.forEachIndexed { i, v ->
                val c = Offset(x(i), y(v))
                if (i == selected) {
                    drawCircle(lineColor, radius = 6.dp.toPx(), center = c)
                } else {
                    drawCircle(dotFill, radius = 3.5.dp.toPx(), center = c)
                    drawCircle(lineColor, radius = 3.5.dp.toPx(), center = c, style = Stroke(2.dp.toPx()))
                }
            }

            // small dots on the high and low price of the chosen month
            drawCircle(lineColor, radius = 3.dp.toPx(), center = Offset(sx, y(high[selected])))
            drawCircle(lineColor, radius = 3.dp.toPx(), center = Offset(sx, y(low[selected])))
        }

        // month names under the chart (every second one if there are many)
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            monthLabels.forEachIndexed { i, label ->
                val show = monthLabels.size <= 6 || i % 2 == 0 || i == monthLabels.lastIndex
                Text(
                    text = if (show) label else "",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == selected) lineColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (i == selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}