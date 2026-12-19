package io.github.shubhamshrivastava26.motionlab.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.sample
import io.github.shubhamshrivastava26.motionlab.motion.totalMillis
import kotlin.math.max
import kotlin.math.min

/** A tiny sparkline of the spec, so presets can be told apart at a glance. */
@Composable
fun CurveThumbnail(spec: MotionSpec, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    val guide = MaterialTheme.colorScheme.outlineVariant
    val values = remember(spec) { spec.sample(spec.totalMillis.toFloat(), 48) }
    Canvas(modifier.size(width = 56.dp, height = 40.dp)) {
        val low = min(0f, values.min()) - 0.05f
        val high = max(1f, values.max()) + 0.05f
        fun y(v: Float) = size.height - size.height * (v - low) / (high - low)
        drawLine(guide, androidx.compose.ui.geometry.Offset(0f, y(1f)), androidx.compose.ui.geometry.Offset(size.width, y(1f)), 1.dp.toPx())
        val path = Path()
        values.forEachIndexed { i, v ->
            val x = size.width * i / (values.size - 1)
            if (i == 0) path.moveTo(x, y(v)) else path.lineTo(x, y(v))
        }
        drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
}
