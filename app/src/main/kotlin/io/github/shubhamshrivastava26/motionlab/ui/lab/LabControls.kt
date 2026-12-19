package io.github.shubhamshrivastava26.motionlab.ui.lab

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.shubhamshrivastava26.motionlab.R
import io.github.shubhamshrivastava26.motionlab.motion.ComposeCodeGenerator
import io.github.shubhamshrivastava26.motionlab.motion.CubicBezier
import io.github.shubhamshrivastava26.motionlab.motion.MotionSpec
import io.github.shubhamshrivastava26.motionlab.motion.Preset
import io.github.shubhamshrivastava26.motionlab.motion.SpecDescriptions
import io.github.shubhamshrivastava26.motionlab.ui.components.BezierEditor
import io.github.shubhamshrivastava26.motionlab.ui.components.LabeledSlider
import io.github.shubhamshrivastava26.motionlab.ui.theme.CodeTextStyle
import kotlin.math.roundToInt

@Composable
fun SpringControls(
    spec: MotionSpec.Spring,
    stiffnessFraction: Float,
    onDampingChange: (Float) -> Unit,
    onStiffnessFractionChange: (Float) -> Unit,
    onChangeFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LabeledSlider(
            label = stringResource(R.string.label_damping),
            valueText = ComposeCodeGenerator.floatLiteral(spec.dampingRatio),
            description = SpecDescriptions.damping(spec.dampingRatio),
            value = spec.dampingRatio,
            onValueChange = onDampingChange,
            onValueChangeFinished = onChangeFinished,
            valueRange = MotionSpec.Spring.DampingRange,
        )
        LabeledSlider(
            label = stringResource(R.string.label_stiffness),
            valueText = ComposeCodeGenerator.floatLiteral(spec.stiffness),
            description = SpecDescriptions.stiffness(spec.stiffness),
            value = stiffnessFraction,
            onValueChange = onStiffnessFractionChange,
            onValueChangeFinished = onChangeFinished,
        )
    }
}

@Composable
fun TweenControls(
    spec: MotionSpec.Tween,
    onDurationChange: (Int) -> Unit,
    onDelayChange: (Int) -> Unit,
    onEasingChange: (CubicBezier) -> Unit,
    onChangeFinished: () -> Unit,
    playheadFraction: () -> Float,
    modifier: Modifier = Modifier,
    showCurve: Boolean = true,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showCurve) {
            TweenCurveEditor(spec, onEasingChange, onChangeFinished, playheadFraction)
        }
        LabeledSlider(
            label = stringResource(R.string.label_duration),
            valueText = "${spec.durationMillis} ms",
            description = SpecDescriptions.duration(spec.durationMillis),
            value = spec.durationMillis.toFloat(),
            onValueChange = { onDurationChange(((it / 10f).roundToInt() * 10)) },
            onValueChangeFinished = onChangeFinished,
            valueRange = MotionSpec.Tween.DurationRange.first.toFloat()..MotionSpec.Tween.DurationRange.last.toFloat(),
        )
        LabeledSlider(
            label = stringResource(R.string.label_delay),
            valueText = "${spec.delayMillis} ms",
            description = if (spec.delayMillis == 0) "None" else "Waits first",
            value = spec.delayMillis.toFloat(),
            onValueChange = { onDelayChange(((it / 10f).roundToInt() * 10)) },
            onValueChangeFinished = onChangeFinished,
            valueRange = MotionSpec.Tween.DelayRange.first.toFloat()..MotionSpec.Tween.DelayRange.last.toFloat(),
        )
    }
}

/** The draggable curve plus its four numbers, so people can read exactly what they made. */
@Composable
fun TweenCurveEditor(
    spec: MotionSpec.Tween,
    onEasingChange: (CubicBezier) -> Unit,
    onChangeFinished: () -> Unit,
    playheadFraction: () -> Float,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.label_easing), style = MaterialTheme.typography.titleSmall)
        BezierEditor(
            easing = spec.easing,
            onEasingChange = onEasingChange,
            onDragFinished = onChangeFinished,
            playheadFraction = playheadFraction,
        )
        val f = ComposeCodeGenerator::floatLiteral
        Text(
            text = with(spec.easing) { "CubicBezierEasing(${f(x1)}, ${f(y1)}, ${f(x2)}, ${f(y2)})" },
            style = CodeTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** One-tap starting points for the current mode. */
@Composable
fun StarterChips(
    starters: List<Preset>,
    onPick: (Preset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.label_starters), style = MaterialTheme.typography.titleSmall)
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            starters.forEach { preset ->
                AssistChip(onClick = { onPick(preset) }, label = { Text(preset.name) })
            }
        }
    }
}
