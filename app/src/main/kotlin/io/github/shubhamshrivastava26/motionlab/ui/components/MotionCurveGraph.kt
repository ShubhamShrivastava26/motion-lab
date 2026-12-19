package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.totalMillis
import io.github.shubhamshrivastava26.motionlab.motion.valueAt
import kotlin.math.max
import kotlin.math.min

/** One line on the graph. */
data class CurveLine(val spec: MotionSpec, val color: Color)

private const val SAMPLES = 180

/**
 * Plots progress over time for one or more specs on a shared time axis, with the target line,
 * the overshoot band and a playhead that follows the running preview.
 */
@Composable
fun MotionCurveGraph(
    lines: List<CurveLine>,
    playheadMillis: () -> Float,
    modifier: Modifier = Modifier,
    height: Dp = 168.dp,
) {
    val colors = MaterialTheme.colorScheme
    val labelStyle = MaterialTheme.typography.labelSmall.copy(color = colors.onSurfaceVariant)
    val measurer = rememberTextMeasurer()

    // Sampling happens once per spec change, not once per frame.
    val plot = remember(lines) {
        val duration = max(200f, lines.maxOf { it.spec.totalMillis }.toFloat() * 1.1f)
        val samples = lines.map { line -> List(SAMPLES) { i -> line.spec.valueAt(duration * i / (SAMPLES - 1)) } }
        val low = min(0f, samples.minOf { it.min() })
        val high = max(1f, samples.maxOf { it.max() })
        Plot(duration, samples, low - 0.06f, high + 0.12f)
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .semantics { contentDescription = "Graph of the animation over ${plot.durationMillis.toInt()} milliseconds" },
    ) {
        val left = 8.dp.toPx()
        val right = size.width - 8.dp.toPx()
        val top = 8.dp.toPx()
        val bottom = size.height - 22.dp.toPx()
        fun x(ms: Float) = left + (right - left) * (ms / plot.durationMillis)
        fun y(value: Float) = bottom - (bottom - top) * ((value - plot.low) / (plot.high - plot.low))

        // The 0..1 band, the start line and the dashed target line.
        drawRect(
            color = colors.surfaceContainerHighest,
            topLeft = Offset(left, y(1f)),
            size = androidx.compose.ui.geometry.Size(right - left, y(0f) - y(1f)),
        )
        drawLine(colors.outlineVariant, Offset(left, y(0f)), Offset(right, y(0f)), 1.dp.toPx())
        drawLine(
            colors.outline,
            Offset(left, y(1f)),
            Offset(right, y(1f)),
            1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
        )

        plot.samples.forEachIndexed { index, values ->
            val color = lines[index].color
            val path = Path()
            values.forEachIndexed { i, value ->
                val px = left + (right - left) * i / (SAMPLES - 1)
                if (i == 0) path.moveTo(px, y(value)) else path.lineTo(px, y(value))
            }
            if (index == 0) {
                val fill = Path().apply {
                    addPath(path)
                    lineTo(right, y(plot.low))
                    lineTo(left, y(plot.low))
                    close()
                }
                drawPath(fill, Brush.verticalGradient(listOf(color.copy(alpha = 0.22f), Color.Transparent)))
            }
            drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }

        drawAxisLabels(measurer, labelStyle, plot.durationMillis, left, right, bottom, y(1f))

        // Reading the playhead here means only this draw pass reruns while the preview plays.
        val playhead = playheadMillis()
        if (playhead in 0f..plot.durationMillis) {
            val px = x(playhead)
            drawLine(colors.onSurfaceVariant.copy(alpha = 0.5f), Offset(px, top), Offset(px, bottom), 1.dp.toPx())
            lines.forEach { line ->
                val py = y(line.spec.valueAt(playhead))
                drawCircle(colors.surface, radius = 7.dp.toPx(), center = Offset(px, py))
                drawCircle(line.color, radius = 5.dp.toPx(), center = Offset(px, py))
            }
        }
    }
}

private data class Plot(val durationMillis: Float, val samples: List<List<Float>>, val low: Float, val high: Float)

private fun DrawScope.drawAxisLabels(
    measurer: TextMeasurer,
    style: androidx.compose.ui.text.TextStyle,
    durationMillis: Float,
    left: Float,
    right: Float,
    bottom: Float,
    targetY: Float,
) {
    val start = measurer.measure("0 ms", style)
    drawText(start, topLeft = Offset(left, bottom + 4.dp.toPx()))
    val end = measurer.measure("${durationMillis.toInt()} ms", style)
    drawText(end, topLeft = Offset(right - end.size.width, bottom + 4.dp.toPx()))
    val target = measurer.measure("target", style)
    drawText(target, topLeft = Offset(right - target.size.width, targetY - target.size.height - 2.dp.toPx()))
}
