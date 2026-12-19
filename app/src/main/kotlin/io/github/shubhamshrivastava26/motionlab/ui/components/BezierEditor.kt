package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.shubhamshrivastava26.motionlab.motion.CubicBezier
import io.github.shubhamshrivastava26.motionlab.motion.ComposeCodeGenerator

private enum class Handle { First, Second }

/** Visible y range: a little room above and below 0..1 for curves that anticipate or overshoot. */
private const val VIEW_LOW = CubicBezier.Y_MIN
private const val VIEW_HIGH = CubicBezier.Y_MAX

/**
 * The tween's easing curve, with its two control points as handles you can drag.
 * A dot rides along the curve in time with the preview.
 */
@Composable
fun BezierEditor(
    easing: CubicBezier,
    onEasingChange: (CubicBezier) -> Unit,
    onDragFinished: () -> Unit,
    playheadFraction: () -> Float,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val currentEasing by rememberUpdatedState(easing)
    val currentOnChange by rememberUpdatedState(onEasingChange)
    val currentOnFinished by rememberUpdatedState(onDragFinished)
    var active by remember { mutableStateOf<Handle?>(null) }

    val description = with(easing) {
        val f = ComposeCodeGenerator::floatLiteral
        "Easing curve with handles at ${f(x1)}, ${f(y1)} and ${f(x2)}, ${f(y2)}. Drag a handle to change it."
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(max = 320.dp)
            .aspectRatio(1.15f)
            .semantics { contentDescription = description }
            .pointerInput(Unit) {
                val pad = 20.dp.toPx()
                fun area() = Size(size.width - pad * 2, size.height - pad * 2)
                fun toScreen(x: Float, y: Float) = Offset(
                    pad + area().width * x,
                    pad + area().height * (1f - (y - VIEW_LOW) / (VIEW_HIGH - VIEW_LOW)),
                )
                fun toCurve(point: Offset): Pair<Float, Float> {
                    val x = (point.x - pad) / area().width
                    val y = VIEW_LOW + (1f - (point.y - pad) / area().height) * (VIEW_HIGH - VIEW_LOW)
                    return x to y
                }
                detectDragGestures(
                    onDragStart = { start ->
                        val e = currentEasing
                        val first = (toScreen(e.x1, e.y1) - start).getDistance()
                        val second = (toScreen(e.x2, e.y2) - start).getDistance()
                        val reach = 44.dp.toPx()
                        active = when {
                            first <= second && first < reach -> Handle.First
                            second < reach -> Handle.Second
                            else -> null
                        }
                        if (active != null) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    },
                    onDragEnd = {
                        if (active != null) currentOnFinished()
                        active = null
                    },
                    onDragCancel = { active = null },
                    onDrag = { change, _ ->
                        val handle = active ?: return@detectDragGestures
                        change.consume()
                        val (x, y) = toCurve(change.position)
                        val e = currentEasing
                        currentOnChange(if (handle == Handle.First) e.withFirst(x, y) else e.withSecond(x, y))
                    },
                )
            },
    ) {
        val pad = 20.dp.toPx()
        val w = size.width - pad * 2
        val h = size.height - pad * 2
        fun point(x: Float, y: Float) = Offset(pad + w * x, pad + h * (1f - (y - VIEW_LOW) / (VIEW_HIGH - VIEW_LOW)))

        // The 0..1 square the curve normally lives in.
        val bandTop = point(0f, 1f)
        val bandBottom = point(1f, 0f)
        drawRect(colors.surfaceContainerHighest, topLeft = bandTop, size = Size(w, bandBottom.y - bandTop.y))
        drawLine(
            colors.outlineVariant,
            point(0f, 0f),
            point(1f, 1f),
            1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
        )

        val start = point(0f, 0f)
        val end = point(1f, 1f)
        val c1 = point(easing.x1, easing.y1)
        val c2 = point(easing.x2, easing.y2)

        drawLine(colors.tertiary.copy(alpha = 0.7f), start, c1, 2.dp.toPx(), cap = StrokeCap.Round)
        drawLine(colors.tertiary.copy(alpha = 0.7f), end, c2, 2.dp.toPx(), cap = StrokeCap.Round)

        val curve = Path().apply {
            moveTo(start.x, start.y)
            cubicTo(c1.x, c1.y, c2.x, c2.y, end.x, end.y)
        }
        drawPath(curve, colors.primary, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))

        listOf(Handle.First to c1, Handle.Second to c2).forEach { (handle, center) ->
            val grabbed = active == handle
            drawCircle(colors.surface, radius = (if (grabbed) 14 else 11).dp.toPx(), center = center)
            drawCircle(colors.tertiary, radius = (if (grabbed) 11 else 8).dp.toPx(), center = center)
        }
        drawCircle(colors.primary, radius = 4.dp.toPx(), center = start)
        drawCircle(colors.primary, radius = 4.dp.toPx(), center = end)

        val fraction = playheadFraction()
        if (fraction in 0f..1f) {
            val dot = point(fraction, easing.transform(fraction))
            drawCircle(colors.surface, radius = 7.dp.toPx(), center = dot)
            drawCircle(colors.primary, radius = 5.dp.toPx(), center = dot)
        }
    }
}
